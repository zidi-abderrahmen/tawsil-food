package com.ia.tawsilfood.delivery.ui.active

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.ActiveDeliveryDetail
import com.ia.tawsilfood.auth.DeliveryActionException
import com.ia.tawsilfood.auth.DeliveryActionFailure
import com.ia.tawsilfood.auth.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ActiveDeliveryUiState {
    data object Loading : ActiveDeliveryUiState
    data class Content(val detail: ActiveDeliveryDetail) : ActiveDeliveryUiState
    data object NotFound : ActiveDeliveryUiState
    data class Error(val message: String) : ActiveDeliveryUiState
}

class ActiveDeliveryViewModel(
    private val repository: OrderRepository = OrderRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<ActiveDeliveryUiState>(ActiveDeliveryUiState.Loading)
    val uiState: StateFlow<ActiveDeliveryUiState> = _uiState.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _isActioning = MutableStateFlow(false)
    val isActioning: StateFlow<Boolean> = _isActioning.asStateFlow()

    private var currentOrderId: String? = null

    fun load(orderId: String) {
        currentOrderId = orderId
        _actionError.value = null
        _isActioning.value = false
        _uiState.value = ActiveDeliveryUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                if (!repository.isConfigured) {
                    ActiveDeliveryUiState.Error(
                        "Le service n’est pas configuré. Vérifiez la configuration Supabase.",
                    )
                } else {
                    repository.getActiveDeliveryDetail(orderId)?.let {
                        ActiveDeliveryUiState.Content(it)
                    } ?: ActiveDeliveryUiState.NotFound
                }
            } catch (_: Exception) {
                ActiveDeliveryUiState.Error(
                    "Impossible de charger la livraison. Vérifiez votre connexion puis réessayez.",
                )
            }
        }
    }

    fun markPickedUp(onDone: () -> Unit) = transition("PICKED_UP", onDone)

    fun markDelivered(onDone: () -> Unit) = transition("DELIVERED", onDone)

    private fun transition(newStatus: String, onDone: () -> Unit) {
        val orderId = currentOrderId ?: return
        if (_isActioning.value) return          // prevent double-tap
        _actionError.value = null
        _isActioning.value = true
        viewModelScope.launch {
            try {
                repository.updateDeliveryStatus(orderId, newStatus)
                onDone()
            } catch (error: DeliveryActionException) {
                _actionError.value = when (error.failure) {
                    DeliveryActionFailure.ACCESS_DENIED ->
                        "Vous n’êtes pas autorisé à modifier cette livraison."
                    DeliveryActionFailure.ORDER_NOT_FOUND ->
                        "Cette livraison n’est plus disponible."
                    DeliveryActionFailure.INVALID_TRANSITION ->
                        "Cette action n’est plus possible pour cette livraison."
                    DeliveryActionFailure.INVALID_ARGUMENT ->
                        "Cette action n’est pas valide."
                    DeliveryActionFailure.INVALID_STATUS ->
                        "Le statut actuel ne permet pas cette action."
                    DeliveryActionFailure.AUTH_REQUIRED ->
                        "Votre session a expiré. Reconnectez-vous."
                    DeliveryActionFailure.NOT_CONFIGURED ->
                        "Le service n’est pas configuré."
                    DeliveryActionFailure.UNKNOWN ->
                        "Impossible de mettre à jour la livraison. Réessayez."
                }
            } catch (_: Exception) {
                _actionError.value = "Impossible de mettre à jour la livraison. Réessayez."
            } finally {
                _isActioning.value = false
            }
        }
    }

    fun shareLocation(latitude: Double, longitude: Double) {
        val orderId = currentOrderId ?: return
        viewModelScope.launch {
            runCatching {
                repository.updateDriverLocation(orderId, latitude, longitude)
            }
        }
    }
}