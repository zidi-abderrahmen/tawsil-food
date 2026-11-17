package com.ia.tawsilfood.ui.cart

import com.ia.tawsilfood.auth.MenuItem
import org.junit.Assert.assertEquals
import org.junit.Test

class ClientCartTest {

    private val dish = MenuItem(
        id = "dish-1",
        nom = "Couscous",
        prix = 18.5,
    )

    @Test
    fun `adding the same dish increments quantity`() {
        var cart = ClientCart().add(
            restaurantId = "restaurant-1",
            restaurantName = "Chez Ali",
            restaurantDeliveryFee = 3.0,
            dish = dish,
            quantity = 1,
        )
        cart = cart.add(
            restaurantId = "restaurant-1",
            restaurantName = "Chez Ali",
            restaurantDeliveryFee = 3.0,
            dish = dish,
            quantity = 2,
        )

        assertEquals(1, cart.items.size)
        assertEquals(3, cart.items.single().quantity)
    }

    @Test
    fun `cart supports items from several restaurants`() {
        val cart = ClientCart()
            .add("restaurant-1", "Chez Ali", 3.0, dish, 1)
            .add(
                "restaurant-2",
                "Pizza Roma",
                2.5,
                dish.copy(id = "dish-2", nom = "Pizza", prix = 12.0),
                2,
            )

        assertEquals(setOf("restaurant-1", "restaurant-2"), cart.items.map {
            it.restaurantId
        }.toSet())
        assertEquals(2, cart.items.count())
    }

    @Test
    fun `quantity update and removal preserve valid cart contents`() {
        var cart = ClientCart().add(
            "restaurant-1",
            "Chez Ali",
            3.0,
            dish,
            1,
        )

        cart = cart.updateQuantity("restaurant-1", "dish-1", 4)
        assertEquals(4, cart.items.single().quantity)

        cart = cart.remove("restaurant-1", "dish-1")
        assertEquals(0, cart.items.size)
    }

    @Test
    fun `grand total includes dishes and one delivery fee per restaurant`() {
        val cart = ClientCart()
            .add("restaurant-1", "Chez Ali", 3.0, dish, 2)
            .add(
                "restaurant-2",
                "Pizza Roma",
                2.5,
                dish.copy(id = "dish-2", nom = "Pizza", prix = 12.0),
                1,
            )

        assertEquals(54.5, cart.grandTotal, 0.0001)
    }
}
