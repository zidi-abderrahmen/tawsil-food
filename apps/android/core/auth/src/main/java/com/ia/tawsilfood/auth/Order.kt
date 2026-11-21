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

/**
 * One order in the client's history.
 *
 * [restaurantName] is resolved separately from `public.restaurants` because
 * `restaurants_select_authenticated` hides deactivated restaurants from clients.
 * It stays null in that case so the order is still shown instead of being dropped.
 */
@Serializable
data class OrderSummary(
    val id: String,
    @SerialName("restaurant_id")
    val restaurantId: String,
    val restaurantName: String? = null,
    val status: String,
    @SerialName("total_price")
    val totalPrice: Double,
    @SerialName("created_at")
    val createdAt: String,
)

/**
 * One dish line of an order detail.
 *
 * [name] is resolved separately from `public.menu_items` because
 * `menu_items_select_authenticated` hides dishes of deactivated restaurants.
 * It stays null in that case so the line is still shown with a fallback label.
 */
data class OrderItemDetail(
    val id: String,
    val menuItemId: String,
    val name: String?,
    val quantity: Int,
    val unitPrice: Double,
) {
    val lineTotal: Double
        get() = quantity * unitPrice
}

/** Delivery address snapshot of an order, when the caller can still read it. */
data class OrderAddressDetail(
    val label: String,
    val adresse: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

/** Delivery address with coordinates, used by the active-delivery map (L-08). */
data class DeliveryAddressDetail(
    val label: String,
    val adresse: String,
    val latitude: Double?,
    val longitude: Double?,
)

/** Authorized client information for an active delivery (L-08). */
data class DeliveryClientDetail(
    val nom: String,
    val prenom: String,
    val telephone: String?,
)

/** Full detail of an assigned order for the active-delivery screen (L-08). */
data class ActiveDeliveryDetail(
    val id: String,
    val restaurantName: String?,
    val status: String,
    val totalPrice: Double,
    val address: DeliveryAddressDetail?,
    val client: DeliveryClientDetail?,
)

/** Result of the `update_delivery_status` RPC. */
@Serializable
data class DeliveryStatusUpdate(
    @SerialName("order_id")
    val orderId: String,
    val status: String,
)

/** Result of the `update_driver_location` RPC. */
@Serializable
data class DriverLocationUpdate(
    @SerialName("order_id")
    val orderId: String,
    @SerialName("driver_location_updated_at")
    val driverLocationUpdatedAt: String,
)

/** Why a delivery status/location action was refused. */
enum class DeliveryActionFailure {
    NOT_CONFIGURED,
    AUTH_REQUIRED,
    ACCESS_DENIED,
    ORDER_NOT_FOUND,
    INVALID_TRANSITION,
    INVALID_ARGUMENT,
    INVALID_STATUS,
    UNKNOWN,
}

class DeliveryActionException(
    val failure: DeliveryActionFailure,
    cause: Throwable? = null,
) : Exception(failure.name, cause)

/**
 * Full C-11 detail of one client order.
 *
 * [restaurantName], [address] and item [OrderItemDetail.name] may be null
 * because RLS hides deactivated restaurants, their dishes, and deleted
 * addresses. The detail screen falls back instead of dropping the order.
 */
data class OrderDetail(
    val id: String,
    val restaurantName: String?,
    val status: String,
    val subtotal: Double,
    val deliveryFee: Double,
    val totalPrice: Double,
    val createdAt: String,
    val rejectionReason: String?,
    val address: OrderAddressDetail?,
    val driverLatitude: Double? = null,
    val driverLongitude: Double? = null,
    val driverLocationUpdatedAt: String? = null,
    val items: List<OrderItemDetail>,
)

/** One order assigned to the signed-in delivery partner (L-07). */
@Serializable
data class AssignedOrder(
    val id: String,
    @SerialName("restaurant_id")
    val restaurantId: String,
    val restaurantName: String? = null,
    val status: String,
    @SerialName("total_price")
    val totalPrice: Double,
    @SerialName("created_at")
    val createdAt: String,
)

/** Full detail of one available order for a delivery partner (L-06). */
data class AvailableOrderDetail(
    val id: String,
    val restaurantName: String?,
    val status: String,
    val subtotal: Double,
    val deliveryFee: Double,
    val totalPrice: Double,
    val createdAt: String,
    val address: OrderAddressDetail?,
    val items: List<OrderItemDetail>,
)

/** Result of the `accept_delivery` RPC. */
@Serializable
data class AcceptedDelivery(
    @SerialName("order_id")
    val orderId: String,
    val status: String,
    @SerialName("delivery_id")
    val deliveryId: String,
)

/** Why a delivery order action was refused. */
enum class DeliveryOrderFailure {
    NOT_CONFIGURED,
    AUTH_REQUIRED,
    ACCESS_DENIED,
    ORDER_NOT_FOUND,
    ORDER_ALREADY_TAKEN,
    INVALID_TRANSITION,
    UNKNOWN,
}

class DeliveryOrderException(
    val failure: DeliveryOrderFailure,
    cause: Throwable? = null,
) : Exception(failure.name, cause)

/** One order available for a delivery partner to accept (L-05). */
@Serializable
data class AvailableOrder(
    val id: String,
    @SerialName("restaurant_id")
    val restaurantId: String,
    val restaurantName: String? = null,
    @SerialName("total_price")
    val totalPrice: Double,
    @SerialName("created_at")
    val createdAt: String,
)

/** Result of the `cancel_order` RPC. */
@Serializable
data class CancelledOrder(
    @SerialName("order_id")
    val orderId: String,
    val status: String,
)

/** Why the `cancel_order` RPC refused the cancellation. */
enum class OrderCancellationFailure {
    NOT_CONFIGURED,
    AUTH_REQUIRED,
    ACCESS_DENIED,
    ORDER_NOT_FOUND,
    INVALID_TRANSITION,
    UNKNOWN,
}

class OrderCancellationException(
    val failure: OrderCancellationFailure,
    cause: Throwable? = null,
) : Exception(failure.name, cause)
