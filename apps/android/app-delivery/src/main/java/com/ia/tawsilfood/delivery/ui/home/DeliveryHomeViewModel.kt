package com.ia.tawsilfood.delivery.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.AvailableOrder
import com.ia.tawsilfood.auth.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DeliveryHomeUiState {
    data object Loading : DeliveryHomeUiState
    data class Content(val orders: List<AvailableOrder>) : DeliveryHomeUiState
    data class Error(val message: String) : DeliveryHomeUiState
}

class DeliveryHomeViewModel(
    private val repository: OrderRepository = OrderRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<DeliveryHomeUiState>(DeliveryHomeUiState.Loading)
    val uiState: StateFlow<DeliveryHomeUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = DeliveryHomeUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                if (!repository.isConfigured) {
                    DeliveryHomeUiState.Error(
                        "Le service n’est pas configuré. Vérifiez la configuration Supabase.",
                    )
                } else {
                    DeliveryHomeUiState.Content(repository.listAvailableForDelivery())
                }
            } catch (error: Exception) {
                DeliveryHomeUiState.Error(
                    "Impossible de charger les commandes disponibles. " +
                        "Vérifiez votre connexion puis réessayez.",
                )
            }
        }
    }
}
