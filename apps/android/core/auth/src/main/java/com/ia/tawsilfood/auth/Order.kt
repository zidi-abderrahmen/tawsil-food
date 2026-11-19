package com.ia.tawsilfood.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One cart line sent to the `create_orders` RPC. Only identity and quantity. */
@Serializable
data class OrderLine(
    @SerialName("menu_item_id")
    val menuItemId: String,
    val quantity: Int,
)

/** One order created by `create_orders`, with amounts computed by the database. */
@Serializable
data class CreatedOrder(
    @SerialName("order_id")
    val orderId: String,
    @SerialName("restaurant_id")
    val restaurantId: String,
    val status: String,
    val subtotal: Double,
    @SerialName("delivery_fee")
    val deliveryFee: Double,
    @SerialName("total_price")
    val totalPrice: Double,
    @SerialName("platform_profit")
    val platformProfit: Double,
)
