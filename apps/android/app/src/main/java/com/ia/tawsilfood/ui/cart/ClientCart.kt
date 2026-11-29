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

/**
 * One restaurant's slice of the cart, with its own item count and subtotal.
 *
 * Grouping lives in the model so the UI does not recompute it on every
 * recomposition and so the collapsed/expanded restaurant headers can show a
 * per-restaurant subtotal without duplicating the aggregation logic.
 */
data class CartRestaurantGroup(
    val restaurantId: String,
    val restaurantName: String,
    val deliveryFee: Double,
    val items: List<CartItem>,
) {
    val itemCount: Int
        get() = items.sumOf(CartItem::quantity)

    val subtotal: Double
        get() = items.sumOf { it.unitPrice * it.quantity }
}

data class ClientCart(
    val items: List<CartItem> = emptyList(),
) {
    val itemCount: Int
        get() = items.sumOf(CartItem::quantity)

    /** Number of distinct restaurants in the cart. */
    val restaurantCount: Int
        get() = items.distinctBy(CartItem::restaurantId).size

    /** Sum of line totals before delivery fees. */
    val subtotal: Double
        get() = items.sumOf { it.unitPrice * it.quantity }

    /** One delivery fee per distinct restaurant. */
    val deliveryFees: Double
        get() = items.distinctBy(CartItem::restaurantId).sumOf {
            it.restaurantDeliveryFee ?: 0.0
        }

    val grandTotal: Double
        get() = subtotal + deliveryFees

    /** Items grouped by restaurant, preserving first-seen order. */
    val restaurants: List<CartRestaurantGroup>
        get() = items
            .groupBy(CartItem::restaurantId)
            .map { (restaurantId, groupItems) ->
                val first = groupItems.first()
                CartRestaurantGroup(
                    restaurantId = restaurantId,
                    restaurantName = first.restaurantName,
                    deliveryFee = first.restaurantDeliveryFee ?: 0.0,
                    items = groupItems,
                )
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