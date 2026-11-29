package com.ia.tawsilfood.ui.orders

import android.annotation.SuppressLint
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.OrderCancellationException
import com.ia.tawsilfood.auth.OrderCancellationFailure
import com.ia.tawsilfood.auth.OrderDetail
import com.ia.tawsilfood.auth.OrderRealtimeEvent
import com.ia.tawsilfood.auth.OrderRealtimeRepository
import com.ia.tawsilfood.auth.OrderRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private const val POLL_INTERVAL_MS = 15_000L

private const val LOAD_ERROR = "Impossible de charger cette commande. Réessayez."
private const val CONFIG_ERROR = "La configuration Supabase est manquante."
private const val CANCEL_ERROR = "La commande n’a pas pu être annulée. Réessayez."

/** What the screen body shows. Replaces the old isLoading / notFound / errorMessage flags. */
sealed interface OrderLoadState {
    object Loading : OrderLoadState
    object NotFound : OrderLoadState
    data class Error(val message: String) : OrderLoadState

    /** [journey] is derived from [order] once, here, so the UI only renders. */
    data class Loaded(
        val order: OrderDetail,
        val journey: OrderJourney,
    ) : OrderLoadState
}

/** Cancellation flow as a single state machine instead of three booleans/strings. */
sealed interface CancellationState {
    object Idle : CancellationState
    object Confirming : CancellationState
    object InProgress : CancellationState
    data class Failed(val message: String) : CancellationState
}

data class OrderDetailUiState(
    val content: OrderLoadState = OrderLoadState.Loading,
    val cancellation: CancellationState = CancellationState.Idle,
    /** True when a refresh failed but an older order is still displayed. */
    val connectionIssue: Boolean = false,
) {
    val order: OrderDetail?
        get() = (content as? OrderLoadState.Loaded)?.order

    /** Cancellation is only offered while the database still reports CREATED. */
    val canCancel: Boolean
        get() {
            val loaded = content as? OrderLoadState.Loaded ?: return false
            return loaded.journey.action == OrderAction.Cancel &&
                    cancellation !is CancellationState.InProgress
        }

    val isCancelling: Boolean
        get() = cancellation is CancellationState.InProgress

    val showCancelDialog: Boolean
        get() = cancellation is CancellationState.Confirming ||
                cancellation is CancellationState.InProgress
}

/**
 * Loads one of the signed-in client's orders and cancels it while it is still
 * `CREATED`.
 *
 * Reads and cancellation both go through [OrderRepository]; RLS and the
 * `cancel_order` RPC remain the authorization boundary.
 */
class OrderDetailViewModel(
    private val repository: OrderRepository = OrderRepository(),
    private val realtimeRepository: OrderRealtimeRepository = OrderRealtimeRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderDetailUiState())
    val uiState: StateFlow<OrderDetailUiState> = _uiState.asStateFlow()

    private var orderId: String? = null
    private var loadJob: Job? = null
    private var pollJob: Job? = null
    private var realtimeJob: Job? = null
    private var realtimeConnected = false
    private var refetchRequested = false

    /** Loads [orderId] once; safe to call again on recomposition. */
    fun load(orderId: String) {
        if (this.orderId != orderId) {
            this.orderId = orderId
            loadJob?.cancel()
            pollJob?.cancel()
            pollJob = null
            _uiState.value = OrderDetailUiState()
            startRealtime(orderId)
        }
        fetch()
    }

    /** Reloads the current order, e.g. when the screen resumes or on retry. */
    fun reload() {
        fetch()
    }

    fun requestCancel() {
        if (!_uiState.value.canCancel) return
        _uiState.update { it.copy(cancellation = CancellationState.Confirming) }
    }

    fun dismissCancelDialog() {
        if (_uiState.value.isCancelling) return
        _uiState.update { it.copy(cancellation = CancellationState.Idle) }
    }

    fun dismissCancellationError() {
        _uiState.update {
            if (it.cancellation is CancellationState.Failed) {
                it.copy(cancellation = CancellationState.Idle)
            } else {
                it
            }
        }
    }

    fun confirmCancel() {
        val order = _uiState.value.order ?: return
        if (!_uiState.value.canCancel) return

        viewModelScope.launch {
            _uiState.update { it.copy(cancellation = CancellationState.InProgress) }
            try {
                val cancelled = repository.cancelOrder(order.id)
                _uiState.update { state ->
                    val current = (state.content as? OrderLoadState.Loaded)?.order
                    state.copy(
                        content = if (current != null) {
                            loaded(current.copy(status = cancelled.status))
                        } else {
                            state.content
                        },
                        cancellation = CancellationState.Idle,
                    )
                }
                fetch(queueIfBusy = true)
            } catch (error: OrderCancellationException) {
                _uiState.update {
                    it.copy(
                        cancellation = CancellationState.Failed(
                            cancellationMessage(error.failure),
                        ),
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(cancellation = CancellationState.Failed(CANCEL_ERROR))
                }
            }
        }
    }

    /**
     * Fetches the order. A plain call is dropped while a fetch is running;
     * [queueIfBusy] (Realtime events, post-cancel) instead schedules one more
     * fetch right after, so no change is ever missed.
     */
    private fun fetch(queueIfBusy: Boolean = false) {
        val id = orderId ?: return
        if (loadJob?.isActive == true) {
            if (queueIfBusy) refetchRequested = true
            return
        }

        loadJob = viewModelScope.launch {
            do {
                refetchRequested = false
                refresh(id)
            } while (refetchRequested)

            syncPolling(_uiState.value.order?.status)
        }
    }

    private suspend fun refresh(id: String) {
        // Keep showing the current order during silent refreshes; only a blank or
        // failed screen goes back to Loading.
        _uiState.update {
            if (it.content is OrderLoadState.Loaded) it
            else it.copy(content = OrderLoadState.Loading)
        }

        if (!repository.isConfigured) {
            _uiState.update {
                if (it.content is OrderLoadState.Loaded) it
                else it.copy(content = OrderLoadState.Error(CONFIG_ERROR))
            }
            return
        }

        val result = attempt { repository.getDetail(id) }
        result
            .onSuccess { detail ->
                if (detail == null) {
                    _uiState.update {
                        it.copy(content = OrderLoadState.NotFound, connectionIssue = false)
                    }
                } else {
                    applyDetail(detail)
                }
            }
            .onFailure {
                _uiState.update {
                    if (it.content is OrderLoadState.Loaded) {
                        it.copy(connectionIssue = true)
                    } else {
                        it.copy(content = OrderLoadState.Error(LOAD_ERROR))
                    }
                }
            }
    }

    private fun applyDetail(detail: OrderDetail) {
        _uiState.update {
            it.copy(content = loaded(detail), connectionIssue = false)
        }
    }

    private fun loaded(order: OrderDetail): OrderLoadState.Loaded =
        OrderLoadState.Loaded(order = order, journey = buildOrderJourney(order))

    private suspend fun <T> attempt(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }

    /**
     * Subscribes to row changes for the order and reloads the detail on each
     * change. Realtime is the primary path; [syncPolling] remains the fallback
     * when the channel cannot connect.
     */
    private fun startRealtime(orderId: String) {
        realtimeJob?.cancel()
        realtimeConnected = false
        realtimeJob = viewModelScope.launch {
            realtimeRepository.observeOrder(orderId).collect { event ->
                when (event) {
                    OrderRealtimeEvent.Connected -> {
                        realtimeConnected = true
                        pollJob?.cancel()
                        pollJob = null
                    }

                    OrderRealtimeEvent.Changed -> fetch(queueIfBusy = true)

                    is OrderRealtimeEvent.Failed -> {
                        realtimeConnected = false
                        syncPolling(_uiState.value.order?.status)
                    }
                }
            }
        }
    }

    /**
     * Starts or stops periodic silent refreshes. While the order is `ASSIGNED` or
     * `PICKED_UP`, the driver position and status are polled so the map and
     * progression update without a manual refresh (the roadmap's fallback to
     * Realtime). Stops for any other status and while Realtime is connected.
     */
    private fun syncPolling(status: String?) {
        val active = !realtimeConnected &&
                (status == "ASSIGNED" || status == "PICKED_UP")
        if (!active) {
            pollJob?.cancel()
            pollJob = null
            return
        }
        if (pollJob?.isActive == true) return

        pollJob = viewModelScope.launch {
            while (true) {
                delay(POLL_INTERVAL_MS.milliseconds)
                val id = orderId ?: break
                val detail = attempt { repository.getDetail(id) }.getOrNull() ?: continue
                applyDetail(detail)
                if (detail.status != "ASSIGNED" && detail.status != "PICKED_UP") break
            }
        }
    }

    @SuppressLint("EmptySuperCall")
    override fun onCleared() {
        realtimeJob?.cancel()
        pollJob?.cancel()
        loadJob?.cancel()
        super.onCleared()
    }

    private fun cancellationMessage(failure: OrderCancellationFailure): String =
        when (failure) {
            OrderCancellationFailure.AUTH_REQUIRED,
            OrderCancellationFailure.ACCESS_DENIED ->
                "Votre session n’est plus valide. Reconnectez-vous pour annuler."

            OrderCancellationFailure.ORDER_NOT_FOUND ->
                "Cette commande n’est plus accessible."

            OrderCancellationFailure.INVALID_TRANSITION ->
                "Cette commande a déjà été acceptée ou annulée. " +
                        "Elle ne peut plus être annulée."

            OrderCancellationFailure.NOT_CONFIGURED ->
                CONFIG_ERROR

            OrderCancellationFailure.UNKNOWN ->
                CANCEL_ERROR
        }
}