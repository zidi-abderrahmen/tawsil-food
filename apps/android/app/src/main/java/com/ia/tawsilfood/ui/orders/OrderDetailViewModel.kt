package com.ia.tawsilfood.ui.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.OrderCancellationException
import com.ia.tawsilfood.auth.OrderCancellationFailure
import com.ia.tawsilfood.auth.OrderDetail
import com.ia.tawsilfood.auth.OrderRealtimeEvent
import com.ia.tawsilfood.auth.OrderRealtimeRepository
import com.ia.tawsilfood.auth.OrderRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val POLL_INTERVAL_MS = 15_000L

data class OrderDetailUiState(
    val isLoading: Boolean = true,
    val order: OrderDetail? = null,
    val notFound: Boolean = false,
    val errorMessage: String? = null,
    val isCancelling: Boolean = false,
    val showCancelDialog: Boolean = false,
    val cancellationError: String? = null,
) {
    /** Cancellation is only offered while the database still reports CREATED. */
    val canCancel: Boolean
        get() = order?.status == "CREATED" && !isCancelling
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

    /** Loads [orderId] once; safe to call again on recomposition. */
    fun load(orderId: String) {
        if (this.orderId != orderId) {
            this.orderId = orderId
            startRealtime(orderId)
        }
        fetch()
    }

    /** Reloads the current order, e.g. when the screen resumes. */
    fun reload() {
        fetch()
    }

    fun requestCancel() {
        val order = _uiState.value.order ?: return
        if (order.status != "CREATED" || _uiState.value.isCancelling) return
        _uiState.value = _uiState.value.copy(
            showCancelDialog = true,
            cancellationError = null,
        )
    }

    fun dismissCancelDialog() {
        if (_uiState.value.isCancelling) return
        _uiState.value = _uiState.value.copy(showCancelDialog = false)
    }

    fun confirmCancel() {
        val order = _uiState.value.order ?: return
        if (order.status != "CREATED" || _uiState.value.isCancelling) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isCancelling = true,
                cancellationError = null,
            )
            try {
                val cancelled = repository.cancelOrder(order.id)
                _uiState.value = _uiState.value.copy(
                    isCancelling = false,
                    showCancelDialog = false,
                    order = _uiState.value.order?.copy(status = cancelled.status),
                )
                fetch()
            } catch (error: OrderCancellationException) {
                _uiState.value = _uiState.value.copy(
                    isCancelling = false,
                    showCancelDialog = false,
                    cancellationError = cancellationMessage(error.failure),
                )
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    isCancelling = false,
                    showCancelDialog = false,
                    cancellationError =
                        "La commande n’a pas pu être annulée. Réessayez.",
                )
            }
        }
    }

    private fun fetch() {
        val id = orderId ?: return
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                notFound = false,
                errorMessage = null,
            )
            _uiState.value = try {
                if (!repository.isConfigured) {
                    _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "La configuration Supabase est manquante.",
                    )
                } else {
                    val detail = repository.getDetail(id)
                    if (detail == null) {
                        _uiState.value.copy(
                            isLoading = false,
                            order = null,
                            notFound = true,
                        )
                    } else {
                        _uiState.value.copy(
                            isLoading = false,
                            order = detail,
                            notFound = false,
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Impossible de charger cette commande. Réessayez.",
                )
            }

            syncPolling(_uiState.value.order?.status)
        }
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

                    OrderRealtimeEvent.Changed -> fetch()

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
                delay(POLL_INTERVAL_MS)
                val id = orderId ?: break
                val detail = try {
                    repository.getDetail(id)
                } catch (_: Exception) {
                    null
                } ?: continue
                _uiState.value = _uiState.value.copy(
                    order = detail,
                    notFound = false,
                    errorMessage = null,
                )
                if (detail.status != "ASSIGNED" && detail.status != "PICKED_UP") break
            }
        }
    }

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
                "La configuration Supabase est manquante."

            OrderCancellationFailure.UNKNOWN ->
                "La commande n’a pas pu être annulée. Réessayez."
        }
}
