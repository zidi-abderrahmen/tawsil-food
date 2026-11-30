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

    /**
     * [newOrderIds] are the orders that appeared since the previous successful
     * load (empty on the very first load). [lastUpdatedAt] is the wall-clock
     * time of the last successful refresh, used to render the freshness strip.
     */
    data class Content(
        val orders: List<AvailableOrder>,
        val newOrderIds: Set<String> = emptySet(),
        val lastUpdatedAt: Long? = null,
    ) : DeliveryHomeUiState

    data class Error(val message: String) : DeliveryHomeUiState
}

class DeliveryHomeViewModel(
    private val repository: OrderRepository = OrderRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<DeliveryHomeUiState>(DeliveryHomeUiState.Loading)
    val uiState: StateFlow<DeliveryHomeUiState> = _uiState.asStateFlow()

    /** True while a refresh is in flight and content is already on screen. */
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private var knownOrderIds: Set<String> = emptySet()
    private var hasLoadedOnce = false

    init {
        load()
    }

    /**
     * Loads (or refreshes) the available-delivery opportunities.
     *
     * The first load shows the full-screen loading state; subsequent refreshes
     * keep the current content visible and surface progress through
     * [isRefreshing] so the dispatch board never flickers.
     */
    fun load() {
        val hasContent = _uiState.value is DeliveryHomeUiState.Content
        if (hasContent) {
            _isRefreshing.value = true
        } else {
            _uiState.value = DeliveryHomeUiState.Loading
        }

        viewModelScope.launch {
            val next = try {
                if (!repository.isConfigured) {
                    DeliveryHomeUiState.Error(
                        "Le service n’est pas configuré. Vérifiez la configuration Supabase.",
                    )
                } else {
                    val orders = repository.listAvailableForDelivery()
                    val currentIds = orders.mapTo(mutableSetOf()) { it.id }
                    val newIds = if (hasLoadedOnce) currentIds - knownOrderIds else emptySet()
                    knownOrderIds = currentIds
                    hasLoadedOnce = true
                    DeliveryHomeUiState.Content(
                        orders = orders,
                        newOrderIds = newIds,
                        lastUpdatedAt = System.currentTimeMillis(),
                    )
                }
            } catch (_: Exception) {
                DeliveryHomeUiState.Error(
                    "Impossible de charger les commandes disponibles. " +
                        "Vérifiez votre connexion puis réessayez.",
                )
            }

            _uiState.value = next
            _isRefreshing.value = false
        }
    }
}