package com.ia.tawsilfood.auth

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

/**
 * Creates the client's orders through the `create_orders` RPC, reads their
 * order history and detail, and cancels a still-pending order through
 * `cancel_order`.
 *
 * Only the address id and the menu item ids/quantities are sent to
 * `create_orders`; prices, delivery fees, commissions and totals are computed
 * by the database.
 */
class OrderRepository {

    val isConfigured: Boolean
        get() = supabaseClient != null

    suspend fun createOrders(
        addressId: String,
        lines: List<OrderLine>,
        idempotencyKey: String? = null,
    ): List<CreatedOrder> {
        require(lines.isNotEmpty()) { "Le panier est vide." }

        return requireSupabaseClient()
            .postgrest
            .rpc(
                function = "create_orders",
                parameters = buildJsonObject {
                    put("p_address_id", addressId)
                    put("p_idempotency_key", idempotencyKey)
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

    /**
     * Lists the orders currently available for a delivery partner to accept,
     * newest first.
     *
     * Authorization is enforced by `orders_select_authorized`, which exposes
     * `AVAILABLE_FOR_DELIVERY` orders to active delivery users. The explicit
     * status filter is defense in depth. Restaurant names are resolved in a
     * second query; deactivated restaurants keep a null name.
     */
    suspend fun listAvailableForDelivery(): List<AvailableOrder> {
        val client = requireSupabaseClient()

        val orders = client.from("orders")
            .select(
                columns = Columns.list(
                    "id",
                    "restaurant_id",
                    "total_price",
                    "created_at",
                ),
            ) {
                filter {
                    eq("status", "AVAILABLE_FOR_DELIVERY")
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<AvailableOrderRow>()

        if (orders.isEmpty()) return emptyList()

        val restaurantNames = client.from("restaurants")
            .select(columns = Columns.list("id", "nom")) {
                filter {
                    isIn("id", orders.map(AvailableOrderRow::restaurantId).distinct())
                }
            }
            .decodeList<RestaurantName>()
            .associate { it.id to it.nom }

        return orders.map { order ->
            AvailableOrder(
                id = order.id,
                restaurantId = order.restaurantId,
                restaurantName = restaurantNames[order.restaurantId],
                totalPrice = order.totalPrice,
                createdAt = order.createdAt,
            )
        }
    }

    /**
     * Loads one of the caller's orders with its item lines, restaurant name and
     * delivery address. Returns null when the order does not exist or is not
     * visible to the caller through `orders_select_authorized`.
     *
     * Restaurant and dish names may be missing because RLS hides deactivated
     * restaurants and their dishes; those parts stay null so the detail is still
     * shown instead of being dropped.
     */
    suspend fun getDetail(orderId: String): OrderDetail? {
        val client = requireSupabaseClient()
        val userId = client.auth.currentUserOrNull()?.id
            ?: error("Une session client est nécessaire pour consulter cette commande.")

        val order = client.from("orders")
            .select(
                columns = Columns.list(
                    "id",
                    "restaurant_id",
                    "address_id",
                    "status",
                    "subtotal",
                    "delivery_fee",
                    "total_price",
                    "created_at",
                    "rejection_reason",
                    "driver_latitude",
                    "driver_longitude",
                    "driver_location_updated_at",
                ),
            ) {
                filter {
                    eq("id", orderId)
                    eq("client_id", userId)
                }
            }
            .decodeSingleOrNull<OrderRow>()
            ?: return null

        val items = client.from("order_items")
            .select(
                columns = Columns.list(
                    "id",
                    "menu_item_id",
                    "quantite",
                    "prix_unitaire",
                ),
            ) {
                filter {
                    eq("order_id", order.id)
                }
                order("id", Order.ASCENDING)
            }
            .decodeList<OrderItemRow>()

        val dishNames = if (items.isEmpty()) {
            emptyMap()
        } else {
            client.from("menu_items")
                .select(columns = Columns.list("id", "nom")) {
                    filter {
                        isIn("id", items.map(OrderItemRow::menuItemId).distinct())
                    }
                }
                .decodeList<MenuItemName>()
                .associate { it.id to it.nom }
        }

        val restaurantName = client.from("restaurants")
            .select(columns = Columns.list("id", "nom")) {
                filter {
                    eq("id", order.restaurantId)
                }
            }
            .decodeSingleOrNull<RestaurantName>()
            ?.nom

        val address = client.from("addresses")
            .select(columns = Columns.list("id", "label", "adresse", "latitude", "longitude")) {
                filter {
                    eq("id", order.addressId)
                }
            }
            .decodeSingleOrNull<OrderAddressRow>()

        return OrderDetail(
            id = order.id,
            restaurantName = restaurantName,
            status = order.status,
            subtotal = order.subtotal,
            deliveryFee = order.deliveryFee,
            totalPrice = order.totalPrice,
            createdAt = order.createdAt,
            rejectionReason = order.rejectionReason,
            address = address?.let {
                OrderAddressDetail(
                    label = it.label,
                    adresse = it.adresse,
                    latitude = it.latitude,
                    longitude = it.longitude,
                )
            },
            driverLatitude = order.driverLatitude,
            driverLongitude = order.driverLongitude,
            driverLocationUpdatedAt = order.driverLocationUpdatedAt,
            items = items.map { item ->
                OrderItemDetail(
                    id = item.id,
                    menuItemId = item.menuItemId,
                    name = dishNames[item.menuItemId],
                    quantity = item.quantity,
                    unitPrice = item.unitPrice,
                )
            },
        )
    }

    /**
     * Lists the orders assigned to the signed-in delivery partner, newest first.
     *
     * Authorization is enforced by `orders_select_authorized`, which exposes
     * `delivery_id = auth.uid()` to active delivery users. The explicit
     * `delivery_id` filter is defense in depth. Restaurant names are resolved in
     * a second query; deactivated restaurants keep a null name.
     */
    suspend fun listAssignedToDelivery(): List<AssignedOrder> {
        val client = requireSupabaseClient()
        val userId = client.auth.currentUserOrNull()?.id
            ?: error("Une session livreur est nécessaire pour consulter vos livraisons.")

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
                    eq("delivery_id", userId)
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<AssignedOrderRow>()

        if (orders.isEmpty()) return emptyList()

        val restaurantNames = client.from("restaurants")
            .select(columns = Columns.list("id", "nom")) {
                filter {
                    isIn("id", orders.map(AssignedOrderRow::restaurantId).distinct())
                }
            }
            .decodeList<RestaurantName>()
            .associate { it.id to it.nom }

        return orders.map { order ->
            AssignedOrder(
                id = order.id,
                restaurantId = order.restaurantId,
                restaurantName = restaurantNames[order.restaurantId],
                status = order.status,
                totalPrice = order.totalPrice,
                createdAt = order.createdAt,
            )
        }
    }

    /**
     * Loads one available order with its item lines, restaurant name and
     * delivery address, without a client filter. Authorization is enforced by
     * `orders_select_authorized`, which exposes available orders to active
     * delivery users. Returns null when the order is not visible.
     *
     * The delivery address is only readable once the order is assigned to the
     * caller (`addresses_select`); before assignment it stays null.
     */
    suspend fun getAvailableDetail(orderId: String): AvailableOrderDetail? {
        val client = requireSupabaseClient()

        val order = client.from("orders")
            .select(
                columns = Columns.list(
                    "id",
                    "restaurant_id",
                    "address_id",
                    "status",
                    "subtotal",
                    "delivery_fee",
                    "total_price",
                    "created_at",
                ),
            ) {
                filter {
                    eq("id", orderId)
                }
            }
            .decodeSingleOrNull<OrderRow>()
            ?: return null

        val items = client.from("order_items")
            .select(
                columns = Columns.list(
                    "id",
                    "menu_item_id",
                    "quantite",
                    "prix_unitaire",
                ),
            ) {
                filter {
                    eq("order_id", order.id)
                }
                order("id", Order.ASCENDING)
            }
            .decodeList<OrderItemRow>()

        val dishNames = if (items.isEmpty()) {
            emptyMap()
        } else {
            client.from("menu_items")
                .select(columns = Columns.list("id", "nom")) {
                    filter {
                        isIn("id", items.map(OrderItemRow::menuItemId).distinct())
                    }
                }
                .decodeList<MenuItemName>()
                .associate { it.id to it.nom }
        }

        val restaurantName = client.from("restaurants")
            .select(columns = Columns.list("id", "nom")) {
                filter {
                    eq("id", order.restaurantId)
                }
            }
            .decodeSingleOrNull<RestaurantName>()
            ?.nom

        val address = client.from("addresses")
            .select(columns = Columns.list("id", "label", "adresse")) {
                filter {
                    eq("id", order.addressId)
                }
            }
            .decodeSingleOrNull<OrderAddressRow>()

        return AvailableOrderDetail(
            id = order.id,
            restaurantName = restaurantName,
            status = order.status,
            subtotal = order.subtotal,
            deliveryFee = order.deliveryFee,
            totalPrice = order.totalPrice,
            createdAt = order.createdAt,
            address = address?.let { OrderAddressDetail(it.label, it.adresse) },
            items = items.map { item ->
                OrderItemDetail(
                    id = item.id,
                    menuItemId = item.menuItemId,
                    name = dishNames[item.menuItemId],
                    quantity = item.quantity,
                    unitPrice = item.unitPrice,
                )
            },
        )
    }

    /**
     * Accepts an available order for the signed-in delivery partner through the
     * `accept_delivery` RPC. Failures are surfaced as [DeliveryOrderException].
     */
    suspend fun acceptDelivery(orderId: String): AcceptedDelivery {
        val client = supabaseClient
            ?: throw DeliveryOrderException(DeliveryOrderFailure.NOT_CONFIGURED)
        if (client.auth.currentUserOrNull() == null) {
            throw DeliveryOrderException(DeliveryOrderFailure.AUTH_REQUIRED)
        }

        return try {
            client.postgrest
                .rpc(
                    function = "accept_delivery",
                    parameters = buildJsonObject {
                        put("p_order_id", orderId)
                    },
                )
                .decodeList<AcceptedDelivery>()
                .firstOrNull()
                ?: throw DeliveryOrderException(DeliveryOrderFailure.UNKNOWN)
        } catch (error: DeliveryOrderException) {
            throw error
        } catch (error: Exception) {
            throw DeliveryOrderException(classifyDeliveryOrder(error), error)
        }
    }

    /**
     * Loads the active-delivery detail of an assigned order: restaurant, delivery
     * address with coordinates, and authorized client information. Returns null
     * when the order is not visible through RLS.
     */
    suspend fun getActiveDeliveryDetail(orderId: String): ActiveDeliveryDetail? {
        val client = requireSupabaseClient()

        val order = client.from("orders")
            .select(
                columns = Columns.list(
                    "id",
                    "restaurant_id",
                    "address_id",
                    "client_id",
                    "status",
                    "total_price",
                ),
            ) {
                filter {
                    eq("id", orderId)
                }
            }
            .decodeSingleOrNull<ActiveOrderRow>()
            ?: return null

        val restaurantName = client.from("restaurants")
            .select(columns = Columns.list("id", "nom")) {
                filter {
                    eq("id", order.restaurantId)
                }
            }
            .decodeSingleOrNull<RestaurantName>()
            ?.nom

        val address = client.from("addresses")
            .select(
                columns = Columns.list(
                    "id",
                    "label",
                    "adresse",
                    "latitude",
                    "longitude",
                ),
            ) {
                filter {
                    eq("id", order.addressId)
                }
            }
            .decodeSingleOrNull<DeliveryAddressRow>()

        val customer = client.from("driver_customer_details")
            .select(
                columns = Columns.list(
                    "id",
                    "nom",
                    "prenom",
                    "telephone",
                ),
            ) {
                filter {
                    eq("id", order.clientId)
                }
            }
            .decodeSingleOrNull<DeliveryClientRow>()

        return ActiveDeliveryDetail(
            id = order.id,
            restaurantName = restaurantName,
            status = order.status,
            totalPrice = order.totalPrice,
            address = address?.let {
                DeliveryAddressDetail(
                    label = it.label,
                    adresse = it.adresse,
                    latitude = it.latitude,
                    longitude = it.longitude,
                )
            },
            client = customer?.let {
                DeliveryClientDetail(
                    nom = it.nom,
                    prenom = it.prenom,
                    telephone = it.telephone,
                )
            },
        )
    }

    /** Transitions an assigned order through `update_delivery_status`. */
    suspend fun updateDeliveryStatus(orderId: String, newStatus: String): DeliveryStatusUpdate {
        return callDeliveryAction("update_delivery_status") {
            put("p_order_id", orderId)
            put("p_new_status", newStatus)
        }
    }

    /** Shares the driver's current location through `update_driver_location`. */
    suspend fun updateDriverLocation(
        orderId: String,
        latitude: Double,
        longitude: Double,
    ): DriverLocationUpdate {
        return callDeliveryAction("update_driver_location") {
            put("p_order_id", orderId)
            put("p_latitude", latitude)
            put("p_longitude", longitude)
        }
    }

    private suspend inline fun <reified T : Any> callDeliveryAction(
        function: String,
        parameters: kotlinx.serialization.json.JsonObjectBuilder.() -> Unit,
    ): T {
        val client = supabaseClient
            ?: throw DeliveryActionException(DeliveryActionFailure.NOT_CONFIGURED)
        if (client.auth.currentUserOrNull() == null) {
            throw DeliveryActionException(DeliveryActionFailure.AUTH_REQUIRED)
        }

        return try {
            client.postgrest
                .rpc(
                    function = function,
                    parameters = buildJsonObject(parameters),
                )
                .decodeList<T>()
                .firstOrNull()
                ?: throw DeliveryActionException(DeliveryActionFailure.UNKNOWN)
        } catch (error: DeliveryActionException) {
            throw error
        } catch (error: Exception) {
            throw DeliveryActionException(classifyDeliveryAction(error), error)
        }
    }

    private fun classifyDeliveryAction(error: Throwable): DeliveryActionFailure {
        val details = generateSequence(error) { it.cause }
            .mapNotNull { it.message }
            .joinToString(" ")

        return when {
            "AUTH_REQUIRED" in details -> DeliveryActionFailure.AUTH_REQUIRED
            "ACCESS_DENIED" in details -> DeliveryActionFailure.ACCESS_DENIED
            "ORDER_NOT_FOUND" in details -> DeliveryActionFailure.ORDER_NOT_FOUND
            "INVALID_TRANSITION" in details -> DeliveryActionFailure.INVALID_TRANSITION
            "INVALID_ARGUMENT" in details -> DeliveryActionFailure.INVALID_ARGUMENT
            "INVALID_STATUS" in details -> DeliveryActionFailure.INVALID_STATUS
            else -> DeliveryActionFailure.UNKNOWN
        }
    }

    private fun classifyDeliveryOrder(error: Throwable): DeliveryOrderFailure {
        val details = generateSequence(error) { it.cause }
            .mapNotNull { it.message }
            .joinToString(" ")

        return when {
            "AUTH_REQUIRED" in details -> DeliveryOrderFailure.AUTH_REQUIRED
            "ACCESS_DENIED" in details -> DeliveryOrderFailure.ACCESS_DENIED
            "ORDER_NOT_FOUND" in details -> DeliveryOrderFailure.ORDER_NOT_FOUND
            "ORDER_ALREADY_TAKEN" in details -> DeliveryOrderFailure.ORDER_ALREADY_TAKEN
            "INVALID_TRANSITION" in details -> DeliveryOrderFailure.INVALID_TRANSITION
            else -> DeliveryOrderFailure.UNKNOWN
        }
    }

    /**
     * Cancels one of the caller's orders through the `cancel_order` RPC.
     *
     * The database is the security boundary: it derives the caller from
     * `auth.uid()` and only accepts a `CREATED -> CANCELLED` transition for the
     * owner. Failures are surfaced as [OrderCancellationException] so the UI can
     * explain the reason without exposing raw backend messages.
     */
    suspend fun cancelOrder(orderId: String): CancelledOrder {
        val client = supabaseClient
            ?: throw OrderCancellationException(OrderCancellationFailure.NOT_CONFIGURED)
        if (client.auth.currentUserOrNull() == null) {
            throw OrderCancellationException(OrderCancellationFailure.AUTH_REQUIRED)
        }

        return try {
            client.postgrest
                .rpc(
                    function = "cancel_order",
                    parameters = buildJsonObject {
                        put("p_order_id", orderId)
                    },
                )
                .decodeList<CancelledOrder>()
                .firstOrNull()
                ?: throw OrderCancellationException(OrderCancellationFailure.UNKNOWN)
        } catch (error: OrderCancellationException) {
            throw error
        } catch (error: Exception) {
            throw OrderCancellationException(classifyCancellation(error), error)
        }
    }

    private fun classifyCancellation(error: Throwable): OrderCancellationFailure {
        val details = generateSequence(error) { it.cause }
            .mapNotNull { it.message }
            .joinToString(" ")

        return when {
            "AUTH_REQUIRED" in details -> OrderCancellationFailure.AUTH_REQUIRED
            "ACCESS_DENIED" in details -> OrderCancellationFailure.ACCESS_DENIED
            "ORDER_NOT_FOUND" in details -> OrderCancellationFailure.ORDER_NOT_FOUND
            "INVALID_TRANSITION" in details -> OrderCancellationFailure.INVALID_TRANSITION
            else -> OrderCancellationFailure.UNKNOWN
        }
    }
}

/** Order columns read for the C-11 detail. */
@Serializable
private data class OrderRow(
    val id: String,
    @SerialName("restaurant_id")
    val restaurantId: String,
    @SerialName("address_id")
    val addressId: String,
    val status: String,
    val subtotal: Double,
    @SerialName("delivery_fee")
    val deliveryFee: Double,
    @SerialName("total_price")
    val totalPrice: Double,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("rejection_reason")
    val rejectionReason: String? = null,
    @SerialName("driver_latitude")
    val driverLatitude: Double? = null,
    @SerialName("driver_longitude")
    val driverLongitude: Double? = null,
    @SerialName("driver_location_updated_at")
    val driverLocationUpdatedAt: String? = null,
)

/** One `order_items` row of the C-11 detail. */
@Serializable
private data class OrderItemRow(
    val id: String,
    @SerialName("menu_item_id")
    val menuItemId: String,
    @SerialName("quantite")
    val quantity: Int,
    @SerialName("prix_unitaire")
    val unitPrice: Double,
)

/** Minimal dish projection used to label order lines. */
@Serializable
private data class MenuItemName(
    val id: String,
    val nom: String,
)

/** Minimal address projection used by the detail screen. */
@Serializable
private data class OrderAddressRow(
    val id: String,
    val label: String,
    val adresse: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

/** Minimal restaurant projection used to label history rows. */
@Serializable
private data class RestaurantName(
    val id: String,
    val nom: String,
)

/** One `orders` row of the L-08 active-delivery detail. */
@Serializable
private data class ActiveOrderRow(
    val id: String,
    @SerialName("restaurant_id")
    val restaurantId: String,
    @SerialName("address_id")
    val addressId: String,
    @SerialName("client_id")
    val clientId: String,
    val status: String,
    @SerialName("total_price")
    val totalPrice: Double,
)

/** One `addresses` row of the L-08 active-delivery detail. */
@Serializable
private data class DeliveryAddressRow(
    val id: String,
    val label: String,
    val adresse: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

/** One `driver_customer_details` row of the L-08 active-delivery detail. */
@Serializable
private data class DeliveryClientRow(
    val id: String,
    val nom: String,
    val prenom: String,
    val telephone: String? = null,
)

/** One `orders` row of the L-07 assigned-orders list. */
@Serializable
private data class AssignedOrderRow(
    val id: String,
    @SerialName("restaurant_id")
    val restaurantId: String,
    val status: String,
    @SerialName("total_price")
    val totalPrice: Double,
    @SerialName("created_at")
    val createdAt: String,
)

/** One `orders` row of the L-05 available-orders list. */
@Serializable
private data class AvailableOrderRow(
    val id: String,
    @SerialName("restaurant_id")
    val restaurantId: String,
    @SerialName("total_price")
    val totalPrice: Double,
    @SerialName("created_at")
    val createdAt: String,
)
