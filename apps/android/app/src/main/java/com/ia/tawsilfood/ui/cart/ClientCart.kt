package com.ia.tawsilfood.ui.cart

import com.ia.tawsilfood.auth.MenuItem

data class CartItem(
    val restaurantId: String,
    val restaurantName: String,
    val dishId: String,
    val dishName: String,
    val imageUrl: String?,
    val unitPrice: Double,
    val quantity: Int,
)

data class ClientCart(
    val items: List<CartItem> = emptyList(),
) {
    fun add(
        restaurantId: String,
        restaurantName: String,
        dish: MenuItem,
        quantity: Int,
    ): ClientCart {
        val price = dish.prix ?: return this
        val safeQuantity = quantity.coerceAtLeast(1)
        val existingIndex = items.indexOfFirst {
            it.restaurantId == restaurantId && it.dishId == dish.id
        }

        if (existingIndex < 0) {
            return copy(
                items = items + CartItem(
                    restaurantId = restaurantId,
                    restaurantName = restaurantName,
                    dishId = dish.id,
                    dishName = dish.nom,
                    imageUrl = dish.imageUrl,
                    unitPrice = price,
                    quantity = safeQuantity,
                ),
            )
        }

        val updatedItems = items.toMutableList()
        val existing = updatedItems[existingIndex]
        updatedItems[existingIndex] = existing.copy(
            quantity = existing.quantity + safeQuantity,
        )
        return copy(items = updatedItems)
    }
}
