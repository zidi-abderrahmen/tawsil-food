package com.ia.tawsilfood.ui.home

import com.ia.tawsilfood.auth.Restaurant
import org.junit.Assert.assertEquals
import org.junit.Test

class RestaurantFilterTest {

    private val restaurants = listOf(
        Restaurant(
            id = "1",
            nom = "Chez Ali",
            adresse = "Rue de Marseille, Tunis",
            description = "Cuisine tunisienne",
        ),
        Restaurant(
            id = "2",
            nom = "Pizza Roma",
            adresse = "Avenue Habib Bourguiba, Sfax",
            description = null,
        ),
        Restaurant(
            id = "3",
            nom = "Sushi Zen",
            adresse = "Rue de Marseille, Tunis",
            description = "Japonais",
        ),
    )

    @Test
    fun `blank query returns every restaurant`() {
        assertEquals(restaurants, filterRestaurants(restaurants, ""))
        assertEquals(restaurants, filterRestaurants(restaurants, "   "))
    }

    @Test
    fun `query matches restaurant name ignoring case`() {
        assertEquals(
            listOf("1"),
            filterRestaurants(restaurants, "chez").map(Restaurant::id),
        )
    }

    @Test
    fun `query matches address`() {
        assertEquals(
            listOf("1", "3"),
            filterRestaurants(restaurants, "marseille").map(Restaurant::id),
        )
    }

    @Test
    fun `query is trimmed and returns empty when nothing matches`() {
        assertEquals(
            emptyList<Restaurant>(),
            filterRestaurants(restaurants, "  burger  "),
        )
    }
}
