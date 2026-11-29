package com.ia.tawsilfood.ui.restaurant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.MenuSection
import com.ia.tawsilfood.auth.Restaurant
import com.ia.tawsilfood.auth.RestaurantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RestaurantDetailUiState {
    data object Loading : RestaurantDetailUiState

    data class Content(
        val restaurant: Restaurant,
        val sections: List<MenuSection>,
    ) : RestaurantDetailUiState

    /**
     * [restaurant] is null when the restaurant itself could not be loaded, and holds
     * the restaurant when only its menu failed.
     */
    data class Failure(
        val restaurant: Restaurant?,
        val message: String,
    ) : RestaurantDetailUiState
}

/**
 * Loads the restaurant opened from the home catalogue, then its public menu.
 * The detail destination only carries the restaurant id, so the restaurant is
 * reloaded here instead of being passed through the navigation arguments.
 *
 * Search and category filtering are pure UI concerns derived from the loaded
 * sections, so they intentionally live in the screen, not here.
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
            _uiState.value = loadRestaurant(restaurantId)
        }
    }

    fun retry() {
        val restaurantId = loadedRestaurantId ?: return
        loadedRestaurantId = null
        load(restaurantId)
    }

    private suspend fun loadRestaurant(restaurantId: String): RestaurantDetailUiState {
        if (!repository.isConfigured) {
            return RestaurantDetailUiState.Failure(
                restaurant = null,
                message = "La configuration Supabase est manquante.",
            )
        }

        val restaurant = try {
            repository.getRestaurant(restaurantId)
        } catch (error: Exception) {
            return RestaurantDetailUiState.Failure(
                restaurant = null,
                message = error.message ?: "Impossible de charger le restaurant.",
            )
        } ?: return RestaurantDetailUiState.Failure(
            restaurant = null,
            message = "Ce restaurant n'est plus disponible.",
        )

        return try {
            RestaurantDetailUiState.Content(
                restaurant = restaurant,
                sections = repository.loadMenu(restaurantId),
            )
        } catch (error: Exception) {
            RestaurantDetailUiState.Failure(
                restaurant = restaurant,
                message = error.message ?: "Impossible de charger le menu.",
            )
        }
    }
}