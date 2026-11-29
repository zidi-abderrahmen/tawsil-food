package com.ia.tawsilfood.ui.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.RamenDining
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.SetMeal
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.Restaurant
import com.ia.tawsilfood.auth.RestaurantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Cuisine-style categories inferred from the restaurant's name/description.
 * Categories with zero matches are hidden by the UI, so no extra data is
 * required on the backend.
 */
enum class RestaurantCategory(
    val icon: ImageVector,
    val title: String,
    val keywords: List<String>,
) {
    All(Icons.Filled.RestaurantMenu, "Tous", emptyList()),
    Pizza(Icons.Filled.LocalPizza, "Pizza", listOf("pizza", "pizzeria")),
    Burger(Icons.Filled.Fastfood, "Burger", listOf("burger", "burgers", "hamburger")),
    Tacos(Icons.Filled.Fastfood, "Tacos", listOf("tacos", "taco")),
    Sushi(Icons.Filled.RamenDining, "Sushi", listOf("sushi", "asiatique", "japonais", "maki")),
    Poulet(Icons.Filled.SetMeal, "Poulet", listOf("poulet", "chicken", "grill", "grillé", "rôti", "roti")),
    Pâtes(Icons.Filled.DinnerDining, "Pâtes", listOf("pâtes", "pasta", "italien", "spaghetti", "lasagne")),
    Sandwich(Icons.Filled.Fastfood, "Sandwich", listOf("sandwich", "kebab", "shawarma", "panini")),
    Dessert(Icons.Filled.Icecream, "Dessert", listOf("dessert", "glace", "patisserie", "pâtisserie", "crêpe", "café"));

    /** Emoji + title, kept for callers that want a single string. */
    val label: String get() = title
}

/** A horizontal "shelf" of restaurants sharing a cuisine. */
data class CategoryShelf(
    val category: RestaurantCategory,
    val restaurants: List<Restaurant>,
)

/**
 * Everything the browse mode needs, derived from the catalogue only
 * (no extra backend data required).
 *
 * @property spotlight hero carousel items: free-delivery restaurants first.
 * @property spotlightIsPromo true when [spotlight] really are promotions.
 * @property lowFeeShelf cheapest (non-free) delivery fees, ascending.
 * @property categoryShelves the most populated cuisines.
 * @property all the full catalogue for the main feed.
 */
data class DiscoverFeed(
    val spotlight: List<Restaurant>,
    val spotlightIsPromo: Boolean,
    val lowFeeShelf: List<Restaurant>,
    val categoryShelves: List<CategoryShelf>,
    val all: List<Restaurant>,
)

internal const val SPOTLIGHT_LIMIT = 5
internal const val SHELF_LIMIT = 10
internal const val MAX_CATEGORY_SHELVES = 4
internal const val MIN_LOW_FEE_SHELF = 3

/** Below this size, shelves would only repeat the same few restaurants. */
internal const val SHELVES_MIN_CATALOGUE = 6

internal val Restaurant.hasFreeDelivery: Boolean
    get() = deliveryFee == 0.0

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Content(
        val restaurants: List<Restaurant>,
        val query: String = "",
        val category: RestaurantCategory = RestaurantCategory.All,
    ) : HomeUiState {

        /** Browse mode shows discovery modules; otherwise we are in search mode. */
        val isBrowsing: Boolean
            get() = query.isBlank() && category == RestaurantCategory.All

        val availableCategories: List<RestaurantCategory> by lazy(LazyThreadSafetyMode.NONE) {
            RestaurantCategory.entries.filter { candidate ->
                candidate == RestaurantCategory.All ||
                        restaurants.any { matchesCategory(it, candidate) }
            }
        }

        val visibleRestaurants: List<Restaurant> by lazy(LazyThreadSafetyMode.NONE) {
            filterRestaurants(restaurants, query, category)
        }

        val feed: DiscoverFeed by lazy(LazyThreadSafetyMode.NONE) {
            buildDiscoverFeed(restaurants)
        }
    }

    data class Failure(val message: String) : HomeUiState
}

internal fun buildDiscoverFeed(restaurants: List<Restaurant>): DiscoverFeed {
    val free = restaurants.filter { it.hasFreeDelivery }
    val spotlightIsPromo = free.isNotEmpty()
    val spotlight = (if (spotlightIsPromo) free else restaurants).take(SPOTLIGHT_LIMIT)

    if (restaurants.size < SHELVES_MIN_CATALOGUE) {
        return DiscoverFeed(
            spotlight = spotlight,
            spotlightIsPromo = spotlightIsPromo,
            lowFeeShelf = emptyList(),
            categoryShelves = emptyList(),
            all = restaurants,
        )
    }

    val lowFee = restaurants
        .mapNotNull { restaurant ->
            restaurant.deliveryFee?.takeIf { it > 0.0 }?.let { fee -> restaurant to fee }
        }
        .sortedBy { it.second }
        .take(SHELF_LIMIT)
        .map { it.first }
        .takeIf { it.size >= MIN_LOW_FEE_SHELF }
        .orEmpty()

    val shelves = RestaurantCategory.entries
        .asSequence()
        .filter { it != RestaurantCategory.All }
        .map { category ->
            CategoryShelf(
                category = category,
                restaurants = restaurants
                    .filter { matchesCategory(it, category) }
                    .take(SHELF_LIMIT),
            )
        }
        .filter { it.restaurants.isNotEmpty() }
        .sortedByDescending { it.restaurants.size }
        .take(MAX_CATEGORY_SHELVES)
        .toList()

    return DiscoverFeed(
        spotlight = spotlight,
        spotlightIsPromo = spotlightIsPromo,
        lowFeeShelf = lowFee,
        categoryShelves = shelves,
        all = restaurants,
    )
}

internal fun filterRestaurants(
    restaurants: List<Restaurant>,
    query: String,
    category: RestaurantCategory = RestaurantCategory.All,
): List<Restaurant> {
    val term = query.trim()
    return restaurants.filter { restaurant ->
        val matchesCategory = category == RestaurantCategory.All ||
                matchesCategory(restaurant, category)
        val matchesQuery = term.isEmpty() ||
                restaurant.nom.contains(term, ignoreCase = true) ||
                restaurant.adresse.contains(term, ignoreCase = true) ||
                restaurant.description?.contains(term, ignoreCase = true) == true
        matchesCategory && matchesQuery
    }
}

private fun matchesCategory(
    restaurant: Restaurant,
    category: RestaurantCategory,
): Boolean {
    if (category == RestaurantCategory.All) return true
    val haystack = buildString {
        append(restaurant.nom)
        restaurant.description?.let { append(' ').append(it) }
    }.lowercase()
    return category.keywords.any(haystack::contains)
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

    fun onCategoryChange(category: RestaurantCategory) {
        val current = _uiState.value
        if (current is HomeUiState.Content) {
            _uiState.value = current.copy(category = category)
        }
    }

    /** Leaves search mode and returns to the discovery feed. */
    fun onClearFilters() {
        val current = _uiState.value
        if (current is HomeUiState.Content) {
            _uiState.value = current.copy(
                query = "",
                category = RestaurantCategory.All,
            )
        }
    }
}