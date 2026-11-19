package com.ia.tawsilfood.ui.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.OrderRepository
import com.ia.tawsilfood.auth.OrderSummary
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface OrdersUiState {
    data object Loading : OrdersUiState

    data class Content(val orders: List<OrderSummary>) : OrdersUiState

    data class Failure(val message: String) : OrdersUiState
}

/**
 * Loads the signed-in client's order history, newest first.
 *
 * The list is read-only and loaded through `OrderRepository.listMine()`, whose
 * RLS boundary keeps the history limited to the caller's orders.
 */
class OrdersViewModel(
    private val repository: OrderRepository = OrderRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<OrdersUiState>(OrdersUiState.Loading)
    val uiState: StateFlow<OrdersUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadOrders()
    }

    /**
     * Reloads the history. Called again whenever the screen resumes so an order
     * created after checkout appears on return.
     */
    fun loadOrders() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            _uiState.value = OrdersUiState.Loading
            _uiState.value = try {
                if (repository.isConfigured) {
                    OrdersUiState.Content(repository.listMine())
                } else {
                    OrdersUiState.Failure("La configuration Supabase est manquante.")
                }
            } catch (_: Exception) {
                OrdersUiState.Failure(
                    "Impossible de charger vos commandes. Réessayez.",
                )
            }
        }
    }
}
