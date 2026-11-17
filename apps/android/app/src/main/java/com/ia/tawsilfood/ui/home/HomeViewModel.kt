package com.ia.tawsilfood.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.Restaurant
import com.ia.tawsilfood.auth.RestaurantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Content(
        val restaurants: List<Restaurant>,
        val query: String = "",
    ) : HomeUiState {
        val visibleRestaurants: List<Restaurant> = filterRestaurants(restaurants, query)
    }

    data class Failure(val message: String) : HomeUiState
}

internal fun filterRestaurants(
    restaurants: List<Restaurant>,
    query: String,
): List<Restaurant> {
    val term = query.trim()
    if (term.isEmpty()) return restaurants

    return restaurants.filter { restaurant ->
        restaurant.nom.contains(term, ignoreCase = true) ||
            restaurant.adresse.contains(term, ignoreCase = true)
    }
}

/**
 * Loads the public catalogue once and filters it locally as the visitor types.
 * The catalogue is expected to stay small; revisit this if the restaurant count
 * grows enough to need server-side search.
 */
class HomeViewModel(
    private val repository: RestaurantRepository = RestaurantRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadRestaurants()
    }

    fun loadRestaurants() {
        _uiState.value = HomeUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                if (repository.isConfigured) {
                    HomeUiState.Content(repository.listActiveRestaurants())
                } else {
                    HomeUiState.Failure("La configuration Supabase est manquante.")
                }
            } catch (error: Exception) {
                HomeUiState.Failure(
                    error.message ?: "Impossible de charger les restaurants.",
                )
            }
        }
    }

    fun onQueryChange(query: String) {
        val current = _uiState.value
        if (current is HomeUiState.Content) {
            _uiState.value = current.copy(query = query)
        }
    }
}
