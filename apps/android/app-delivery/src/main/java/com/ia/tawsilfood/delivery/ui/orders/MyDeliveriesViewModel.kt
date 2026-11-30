package com.ia.tawsilfood.delivery.ui.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.AssignedOrder
import com.ia.tawsilfood.auth.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface MyDeliveriesUiState {
    data object Loading : MyDeliveriesUiState
    data class Content(
        val orders: List<AssignedOrder>,
        val lastUpdatedAt: Long? = null,
    ) : MyDeliveriesUiState
    data class Error(val message: String) : MyDeliveriesUiState
}

class MyDeliveriesViewModel(
    private val repository: OrderRepository = OrderRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<MyDeliveriesUiState>(MyDeliveriesUiState.Loading)
    val uiState: StateFlow<MyDeliveriesUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        load()
    }

    /** Initial load / retry — swaps to the skeleton while fetching. */
    fun load() {
        _uiState.value = MyDeliveriesUiState.Loading
        viewModelScope.launch {
            _uiState.value = fetchState()
        }
    }

    /**
     * Pull-to-refresh — keeps the current content on screen while fetching so
     * the pull indicator can overlay the list instead of replacing it.
     */
    fun refresh() {
        if (_isRefreshing.value) return
        if (_uiState.value is MyDeliveriesUiState.Loading) return
        _isRefreshing.value = true
        viewModelScope.launch {
            try {
                _uiState.value = fetchState()
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    private suspend fun fetchState(): MyDeliveriesUiState = try {
        if (!repository.isConfigured) {
            MyDeliveriesUiState.Error(
                "Le service n’est pas configuré. Vérifiez la configuration Supabase.",
            )
        } else {
            MyDeliveriesUiState.Content(
                orders = repository.listAssignedToDelivery(),
                lastUpdatedAt = System.currentTimeMillis(),
            )
        }
    } catch (_: Exception) {
        MyDeliveriesUiState.Error(
            "Impossible de charger vos livraisons. " +
                "Vérifiez votre connexion puis réessayez.",
        )
    }
}