package com.ia.tawsilfood.ui.restaurant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.MenuSection
import com.ia.tawsilfood.auth.RestaurantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RestaurantDetailUiState {
    data object Loading : RestaurantDetailUiState

    data class Content(val sections: List<MenuSection>) : RestaurantDetailUiState

    data class Failure(val message: String) : RestaurantDetailUiState
}

/**
 * Loads the public menu of the restaurant opened from the home catalogue.
 * The catalogue is cached by the home screen, so only the menu is fetched here.
 */
class RestaurantDetailViewModel(
    private val repository: RestaurantRepository = RestaurantRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<RestaurantDetailUiState>(RestaurantDetailUiState.Loading)
    val uiState: StateFlow<RestaurantDetailUiState> = _uiState.asStateFlow()

    private var loadedRestaurantId: String? = null

    fun load(restaurantId: String) {
        if (loadedRestaurantId == restaurantId && _uiState.value !is RestaurantDetailUiState.Failure) {
            return
        }
        loadedRestaurantId = restaurantId
        _uiState.value = RestaurantDetailUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                if (repository.isConfigured) {
                    RestaurantDetailUiState.Content(repository.loadMenu(restaurantId))
                } else {
                    RestaurantDetailUiState.Failure("La configuration Supabase est manquante.")
                }
            } catch (error: Exception) {
                RestaurantDetailUiState.Failure(
                    error.message ?: "Impossible de charger le menu.",
                )
            }
        }
    }

    fun retry() {
        val restaurantId = loadedRestaurantId ?: return
        loadedRestaurantId = null
        load(restaurantId)
    }
}
