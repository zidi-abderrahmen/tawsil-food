package com.ia.tawsilfood.ui.cart

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class CartStorage(context: Context) {

    private val preferences = context.applicationContext.getSharedPreferences(
        "tawsilfood_cart",
        Context.MODE_PRIVATE,
    )

    fun load(): ClientCart {
        val raw = preferences.getString(CART_KEY, null) ?: return ClientCart()
        return try {
            val items = JSONArray(raw)
            val restored = buildList {
                for (index in 0 until items.length()) {
                    val item = items.getJSONObject(index)
                    val quantity = item.optInt("quantity", 0)
                    if (quantity <= 0) continue
                    add(
                        CartItem(
                            restaurantId = item.getString("restaurantId"),
                            restaurantName = item.getString("restaurantName"),
                            restaurantDeliveryFee =
                                if (item.isNull("restaurantDeliveryFee")) {
                                    null
                                } else {
                                    item.getDouble("restaurantDeliveryFee")
                                },
                            dishId = item.getString("dishId"),
                            dishName = item.getString("dishName"),
                            imageUrl =
                                if (item.isNull("imageUrl")) {
                                    null
                                } else {
                                    item.getString("imageUrl")
                                },
                            unitPrice = item.getDouble("unitPrice"),
                            quantity = quantity,
                        ),
                    )
                }
            }
            ClientCart(restored)
        } catch (_: Exception) {
            ClientCart()
        }
    }

    fun save(cart: ClientCart) {
        val items = JSONArray()
        cart.items.forEach { item ->
            items.put(
                JSONObject()
                    .put("restaurantId", item.restaurantId)
                    .put("restaurantName", item.restaurantName)
                    .put(
                        "restaurantDeliveryFee",
                        item.restaurantDeliveryFee ?: JSONObject.NULL,
                    )
                    .put("dishId", item.dishId)
                    .put("dishName", item.dishName)
                    .put("imageUrl", item.imageUrl ?: JSONObject.NULL)
                    .put("unitPrice", item.unitPrice)
                    .put("quantity", item.quantity),
            )
        }
        preferences.edit()
            .putString(CART_KEY, items.toString())
            .commit()
    }

    companion object {
        private const val CART_KEY = "items"
    }
}
