package com.ia.tawsilfood.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SavedAddress(
    val id: String,
    val label: String,
    val adresse: String,
    val latitude: Double,
    val longitude: Double,
)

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

@Serializable
data class OrderLine(
    @SerialName("menu_item_id")
    val menuItemId: String,
    val quantity: Int,
)
