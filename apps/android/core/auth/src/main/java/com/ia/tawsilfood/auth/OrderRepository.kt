package com.ia.tawsilfood.auth

import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

/**
 * Creates the client's orders through the `create_orders` RPC.
 *
 * Only the address id and the menu item ids/quantities are sent; prices,
 * delivery fees, commissions and totals are computed by the database.
 */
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
