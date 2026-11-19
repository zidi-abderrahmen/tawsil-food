package com.ia.tawsilfood.auth

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

/**
 * Creates the client's orders through the `create_orders` RPC and reads their
 * order history.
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

    /**
     * Lists the signed-in client's orders, newest first.
     *
     * Authorization is enforced by the `orders_select_authorized` RLS policy,
     * which only exposes the caller's orders (among other authorized roles this
     * query never requests). The explicit `client_id` filter is defense in depth.
     *
     * Restaurant names are resolved in a second query because
     * `restaurants_select_authenticated` hides deactivated restaurants from
     * clients. Orders whose restaurant is no longer visible keep a null name
     * rather than disappearing from the history.
     */
    suspend fun listMine(): List<OrderSummary> {
        val client = requireSupabaseClient()
        val userId = client.auth.currentUserOrNull()?.id
            ?: error("Une session client est nécessaire pour consulter vos commandes.")

        val orders = client.from("orders")
            .select(
                columns = Columns.list(
                    "id",
                    "restaurant_id",
                    "status",
                    "total_price",
                    "created_at",
                ),
            ) {
                filter {
                    eq("client_id", userId)
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<OrderSummary>()

        if (orders.isEmpty()) return emptyList()

        val restaurantNames = client.from("restaurants")
            .select(columns = Columns.list("id", "nom")) {
                filter {
                    isIn("id", orders.map(OrderSummary::restaurantId).distinct())
                }
            }
            .decodeList<RestaurantName>()
            .associate { it.id to it.nom }

        return orders.map { order ->
            order.copy(restaurantName = restaurantNames[order.restaurantId])
        }
    }
}

/** Minimal restaurant projection used to label history rows. */
@Serializable
private data class RestaurantName(
    val id: String,
    val nom: String,
)
