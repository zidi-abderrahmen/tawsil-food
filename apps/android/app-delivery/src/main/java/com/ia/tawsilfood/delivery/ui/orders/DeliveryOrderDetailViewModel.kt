package com.ia.tawsilfood.delivery.ui.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.AvailableOrderDetail
import com.ia.tawsilfood.auth.DeliveryOrderException
import com.ia.tawsilfood.auth.DeliveryOrderFailure
import com.ia.tawsilfood.auth.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DeliveryOrderDetailUiState {
    data object Loading : DeliveryOrderDetailUiState
    data class Content(val order: AvailableOrderDetail) : DeliveryOrderDetailUiState
    data object NotFound : DeliveryOrderDetailUiState
    data class Error(val message: String) : DeliveryOrderDetailUiState
}

class DeliveryOrderDetailViewModel(
    private val repository: OrderRepository = OrderRepository(),
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<DeliveryOrderDetailUiState>(DeliveryOrderDetailUiState.Loading)
    val uiState: StateFlow<DeliveryOrderDetailUiState> = _uiState.asStateFlow()

    private val _acceptError = MutableStateFlow<String?>(null)
    val acceptError: StateFlow<String?> = _acceptError.asStateFlow()

    private val _isAccepting = MutableStateFlow(false)
    val isAccepting: StateFlow<Boolean> = _isAccepting.asStateFlow()

    /** True while a swipe-to-refresh is in flight and content is on screen. */
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private var currentOrderId: String? = null

    fun load(orderId: String) {
        currentOrderId = orderId
        _acceptError.value = null
        _uiState.value = DeliveryOrderDetailUiState.Loading
        viewModelScope.launch {
            _uiState.value = fetchState(orderId)
        }
    }

    /**
     * Swipe-to-refresh — keeps the current offer on screen while re-fetching so
     * the pull indicator overlays the content instead of replacing it. Errors
     * during a refresh are ignored so the driver keeps the last good offer.
     */
    fun refresh() {
        val orderId = currentOrderId ?: return
        if (_isRefreshing.value) return
        if (_uiState.value !is DeliveryOrderDetailUiState.Content) return
        _isRefreshing.value = true
        viewModelScope.launch {
            try {
                val result = fetchState(orderId)
                if (result is DeliveryOrderDetailUiState.Content) {
                    _uiState.value = result
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    private suspend fun fetchState(orderId: String): DeliveryOrderDetailUiState = try {
        if (!repository.isConfigured) {
            DeliveryOrderDetailUiState.Error(
                "Le service n’est pas configuré. Vérifiez la configuration Supabase.",
            )
        } else {
            repository.getAvailableDetail(orderId)?.let {
                DeliveryOrderDetailUiState.Content(it)
            } ?: DeliveryOrderDetailUiState.NotFound
        }
    } catch (_: Exception) {
        DeliveryOrderDetailUiState.Error(
            "Impossible de charger la commande. Vérifiez votre connexion puis réessayez.",
        )
    }

    fun accept(onAccepted: () -> Unit) {
        val orderId = currentOrderId ?: return
        if (_isAccepting.value) return          // prevent double-tap
        _acceptError.value = null
        _isAccepting.value = true
        viewModelScope.launch {
            try {
                repository.acceptDelivery(orderId)
                onAccepted()
            } catch (error: DeliveryOrderException) {
                _acceptError.value = when (error.failure) {
                    DeliveryOrderFailure.ACCESS_DENIED ->
                        "Vous n'êtes pas autorisé à accepter cette commande."
                    DeliveryOrderFailure.ORDER_NOT_FOUND ->
                        "Cette commande n'est plus disponible."
                    DeliveryOrderFailure.ORDER_ALREADY_TAKEN ->
                        "Cette commande a déjà été acceptée par un autre livreur."
                    DeliveryOrderFailure.INVALID_TRANSITION ->
                        "Cette commande ne peut plus être acceptée."
                    DeliveryOrderFailure.AUTH_REQUIRED ->
                        "Votre session a expiré. Reconnectez-vous."
                    DeliveryOrderFailure.NOT_CONFIGURED ->
                        "Le service n'est pas configuré."
                    DeliveryOrderFailure.UNKNOWN ->
                        "Impossible d'accepter la commande. Réessayez."
                }
            } catch (_: Exception) {
                _acceptError.value = "Impossible d'accepter la commande. Réessayez."
            } finally {
                _isAccepting.value = false
            }
        }
    }
}