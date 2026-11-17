package com.ia.tawsilfood.ui.cart

import com.ia.tawsilfood.auth.MenuItem

data class CartItem(
    val restaurantId: String,
    val restaurantName: String,
    val restaurantDeliveryFee: Double?,
    val dishId: String,
    val dishName: String,
    val imageUrl: String?,
    val unitPrice: Double,
    val quantity: Int,
)

data class ClientCart(
    val items: List<CartItem> = emptyList(),
) {
    val itemCount: Int
        get() = items.sumOf(CartItem::quantity)

    val grandTotal: Double
        get() = items.sumOf { it.unitPrice * it.quantity } +
            items.distinctBy(CartItem::restaurantId).sumOf {
                it.restaurantDeliveryFee ?: 0.0
            }

    fun add(
        restaurantId: String,
        restaurantName: String,
        restaurantDeliveryFee: Double?,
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
                    restaurantDeliveryFee = restaurantDeliveryFee,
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

    fun updateQuantity(
        restaurantId: String,
        dishId: String,
        quantity: Int,
    ): ClientCart {
        val existingIndex = items.indexOfFirst {
            it.restaurantId == restaurantId && it.dishId == dishId
        }
        if (existingIndex < 0) return this
        if (quantity <= 0) return remove(restaurantId, dishId)

        val updatedItems = items.toMutableList()
        updatedItems[existingIndex] = updatedItems[existingIndex].copy(
            quantity = quantity,
        )
        return copy(items = updatedItems)
    }

    fun remove(
        restaurantId: String,
        dishId: String,
    ): ClientCart = copy(
        items = items.filterNot {
            it.restaurantId == restaurantId && it.dishId == dishId
        },
    )
}
