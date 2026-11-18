package com.ia.tawsilfood.auth

import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

class OrderRepository {

    val isConfigured: Boolean
        get() = supabaseClient != null

    suspend fun createOrders(
        addressId: String,
        lines: List<OrderLine>,
    ): List<CreatedOrder> {
        require(lines.isNotEmpty()) { "Le panier est vide." }

        return requireSupabaseClient()
            .postgrest
            .rpc(
                function = "create_orders",
                parameters = buildJsonObject {
                    put("p_address_id", addressId)
                    putJsonArray("p_items") {
                        lines.forEach { line ->
                            add(
                                buildJsonObject {
                                    put("menu_item_id", line.menuItemId)
                                    put("quantity", line.quantity)
                                },
                            )
                        }
                    }
                },
            )
            .decodeList<CreatedOrder>()
    }
}
