package com.ia.tawsilfood.ui.orders

import androidx.compose.runtime.Immutable
import com.ia.tawsilfood.auth.OrderDetail
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.asin
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private val orderDateFormatter =
    DateTimeFormatter.ofPattern("dd MMM yyyy 'à' HH:mm", Locale.FRENCH)

private val orderTimeFormatter =
    DateTimeFormatter.ofPattern("HH:mm", Locale.FRENCH)

/** French label for the database `order_status` value; unknown values remain visible. */
internal fun orderStatusLabel(status: String): String = when (status) {
    "CREATED" -> "En attente"
    "ACCEPTED" -> "Acceptée"
    "AVAILABLE_FOR_DELIVERY" -> "Prête pour livraison"
    "ASSIGNED" -> "Livreur assigné"
    "PICKED_UP" -> "En livraison"
    "DELIVERED" -> "Livrée"
    "REJECTED" -> "Refusée"
    "CANCELLED" -> "Annulée"
    else -> status
}

/** Steps of the normal order lifecycle, in display order. */
private val orderProgressStatuses = listOf(
    "CREATED",
    "ACCEPTED",
    "AVAILABLE_FOR_DELIVERY",
    "ASSIGNED",
    "PICKED_UP",
    "DELIVERED",
)

/** Lifecycle steps shown as a progression; empty for refused/cancelled orders. */
internal fun orderProgressSteps(status: String): List<String> =
    if (status in orderProgressStatuses) orderProgressStatuses else emptyList()

/** Index of the current step in [orderProgressSteps], or -1. */
internal fun orderProgressIndex(status: String): Int =
    orderProgressStatuses.indexOf(status)

/** True when the order follows the normal lifecycle (not refused/cancelled). */
internal fun isRunningOrder(status: String): Boolean =
    status in orderProgressStatuses

/**
 * Formats the PostgREST ISO-8601 `created_at` value in the device timezone.
 * Falls back to the raw value if the timestamp cannot be parsed.
 */
internal fun formatOrderDate(createdAt: String): String = try {
    OffsetDateTime.parse(createdAt)
        .atZoneSameInstant(ZoneId.systemDefault())
        .format(orderDateFormatter)
} catch (_: Exception) {
    createdAt
}

/** "14:32" in the device timezone; falls back to the raw value if unparseable. */
internal fun formatOrderTime(timestamp: String): String = try {
    OffsetDateTime.parse(timestamp)
        .atZoneSameInstant(ZoneId.systemDefault())
        .format(orderTimeFormatter)
} catch (_: Exception) {
    timestamp
}

internal fun formatOrderTotal(value: Double): String =
    String.format(Locale.FRANCE, "%.3f DT", value)

/** Short, human-quotable reference such as "#A1B2C3D4" (for support conversations). */
internal fun orderReference(orderId: String): String =
    "#" + orderId.filter(Char::isLetterOrDigit).take(8).uppercase()

/** "350 m" below one kilometre, "3,2 km" above. */
internal fun formatDistance(km: Double): String =
    if (km < 1.0) {
        "${((km * 100).roundToInt() * 10).coerceAtLeast(10)} m"
    } else {
        String.format(Locale.FRANCE, "%.1f km", km)
    }

// ─────────────────────────────────────────────────────────────────────────────
// Order journey: everything the detail screen needs to answer "where is my order?"
// ─────────────────────────────────────────────────────────────────────────────

enum class JourneyStepState { Done, Current, Upcoming }

/** What the one contextual primary action of the detail screen is for this status. */
enum class OrderAction { Cancel, Reorder, None }

/** Coarse, UI-friendly phase of the order. */
enum class OrderPhase {
    AwaitingRestaurant,
    Preparing,
    FindingDriver,
    DriverAssigned,
    OnTheWay,
    Delivered,
    Refused,
    Cancelled,
    Unknown,
}

internal fun orderPhase(status: String): OrderPhase = when (status) {
    "CREATED" -> OrderPhase.AwaitingRestaurant
    "ACCEPTED" -> OrderPhase.Preparing
    "AVAILABLE_FOR_DELIVERY" -> OrderPhase.FindingDriver
    "ASSIGNED" -> OrderPhase.DriverAssigned
    "PICKED_UP" -> OrderPhase.OnTheWay
    "DELIVERED" -> OrderPhase.Delivered
    "REJECTED" -> OrderPhase.Refused
    "CANCELLED" -> OrderPhase.Cancelled
    else -> OrderPhase.Unknown
}

/** Big, human summary of the current status. */
@Immutable
data class OrderHeadline(
    val emoji: String,
    val title: String,
    val subtitle: String,
)

/**
 * One milestone of the timeline.
 *
 * @property isNegative true for terminal failures (refused / cancelled).
 * @property timeLabel "14:32" when the moment is known (only the creation step today).
 */
@Immutable
data class JourneyStep(
    val status: String,
    val title: String,
    val description: String,
    val state: JourneyStepState,
    val isNegative: Boolean = false,
    val timeLabel: String? = null,
)

/**
 * Live data for the map hero.
 *
 * @property distanceKm straight-line distance courier → customer, only while `PICKED_UP`.
 * @property etaMinutes rough estimate derived from [distanceKm]; null when unknown.
 */
@Immutable
data class LiveTracking(
    val driverLatitude: Double?,
    val driverLongitude: Double?,
    val destinationLatitude: Double?,
    val destinationLongitude: Double?,
    val distanceKm: Double?,
    val etaMinutes: Int?,
    val lastUpdateAt: String?,
) {
    val hasDriver: Boolean
        get() = driverLatitude != null && driverLongitude != null

    /** The map is centred on the courier when known, otherwise on the destination. */
    val focusLatitude: Double?
        get() = if (hasDriver) driverLatitude else destinationLatitude

    val focusLongitude: Double?
        get() = if (hasDriver) driverLongitude else destinationLongitude
}

enum class RouteRole { Restaurant, Courier, Destination }

/** One stop of the restaurant → courier → customer route card. */
@Immutable
data class RouteStop(
    val role: RouteRole,
    val title: String,
    val subtitle: String,
    val state: JourneyStepState,
)

@Immutable
data class SummaryLine(
    val quantityLabel: String,
    val name: String,
    val unitPriceLabel: String,
    val totalLabel: String,
)

/** Items and pricing, already formatted for display. */
@Immutable
data class OrderSummary(
    val itemCountLabel: String,
    val itemsPreview: String,
    val lines: List<SummaryLine>,
    val subtotalLabel: String,
    val deliveryFeeLabel: String,
    val totalLabel: String,
    val paymentLabel: String,
)

/**
 * Presentation model of an order's journey, derived purely from [OrderDetail].
 *
 * @property showsProgress true when a segmented progress bar makes sense.
 * @property tracking non-null when the live map can be the hero.
 * @property isTerminal true once nothing more will happen (delivered/refused/cancelled).
 * @property isNegative true for refused or cancelled orders.
 * @property supportHint contextual sentence shown in the help sheet.
 */
@Immutable
data class OrderJourney(
    val phase: OrderPhase,
    val reference: String,
    val placedAtLabel: String,
    val restaurantName: String?,
    val headline: OrderHeadline,
    val steps: List<JourneyStep>,
    val showsProgress: Boolean,
    val stepLabel: String?,
    val tracking: LiveTracking?,
    val route: List<RouteStop>,
    val summary: OrderSummary,
    val isTerminal: Boolean,
    val isNegative: Boolean,
    val action: OrderAction,
    val supportHint: String,
) {
    val tracksOnMap: Boolean
        get() = tracking != null

    /** Steps already reached, including the current one. */
    val reachedCount: Int
        get() = steps.count { it.state != JourneyStepState.Upcoming }

    /** Index of the step in progress, or -1 when nothing is in progress. */
    val currentIndex: Int
        get() = steps.indexOfFirst { it.state == JourneyStepState.Current }

    val currentStep: JourneyStep?
        get() = steps.firstOrNull { it.state == JourneyStepState.Current }

    val nextStep: JourneyStep?
        get() = steps.firstOrNull { it.state == JourneyStepState.Upcoming }
}

/** The live map is offered while a driver is assigned/en route and a position is known. */
internal fun isTrackingAvailable(order: OrderDetail): Boolean {
    if (order.status != "ASSIGNED" && order.status != "PICKED_UP") return false
    val hasDriver = order.driverLatitude != null && order.driverLongitude != null
    val hasAddress = order.address?.latitude != null && order.address?.longitude != null
    return hasDriver || hasAddress
}

private const val EARTH_RADIUS_KM = 6371.0
private const val ROAD_DETOUR_FACTOR = 1.3
private const val AVERAGE_COURIER_SPEED_KMH = 20.0

/** Great-circle distance in kilometres. */
internal fun distanceKm(
    fromLat: Double,
    fromLon: Double,
    toLat: Double,
    toLon: Double,
): Double {
    val dLat = Math.toRadians(toLat - fromLat)
    val dLon = Math.toRadians(toLon - fromLon)
    val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(fromLat)) * cos(Math.toRadians(toLat)) * sin(dLon / 2).pow(2)
    return 2 * EARTH_RADIUS_KM * asin(min(1.0, sqrt(a)))
}

/**
 * The backend exposes no ETA, so a rough one is derived from the remaining distance.
 * Only computed while the courier carries the order (`PICKED_UP`); the UI labels it "≈".
 */
private fun buildTracking(order: OrderDetail): LiveTracking? {
    if (!isTrackingAvailable(order)) return null

    val driverLat = order.driverLatitude
    val driverLon = order.driverLongitude
    val destLat = order.address?.latitude
    val destLon = order.address?.longitude

    val distance = if (
        order.status == "PICKED_UP" &&
        driverLat != null && driverLon != null &&
        destLat != null && destLon != null
    ) {
        distanceKm(driverLat, driverLon, destLat, destLon)
    } else {
        null
    }
    val eta = distance?.let {
        max(1, ceil(it * ROAD_DETOUR_FACTOR / AVERAGE_COURIER_SPEED_KMH * 60).toInt())
    }

    return LiveTracking(
        driverLatitude = driverLat,
        driverLongitude = driverLon,
        destinationLatitude = destLat,
        destinationLongitude = destLon,
        distanceKm = distance,
        etaMinutes = eta,
        lastUpdateAt = order.driverLocationUpdatedAt,
    )
}

private fun buildRoute(order: OrderDetail): List<RouteStop> {
    val status = order.status
    val stops = mutableListOf<RouteStop>()

    stops += RouteStop(
        role = RouteRole.Restaurant,
        title = order.restaurantName?.takeIf { it.isNotBlank() } ?: "Restaurant indisponible",
        subtitle = when (status) {
            "CREATED" -> "Doit confirmer votre commande"
            "ACCEPTED" -> "Prépare votre commande"
            "AVAILABLE_FOR_DELIVERY" -> "Commande prête, en attente d’un livreur"
            "ASSIGNED" -> "Le livreur vient récupérer la commande"
            "PICKED_UP", "DELIVERED" -> "Commande récupérée"
            "REJECTED" -> "A refusé la commande"
            "CANCELLED" -> "Commande annulée"
            else -> ""
        },
        state = when (status) {
            "PICKED_UP", "DELIVERED" -> JourneyStepState.Done
            "REJECTED", "CANCELLED" -> JourneyStepState.Upcoming
            else -> JourneyStepState.Current
        },
    )

    if (status == "ASSIGNED" || status == "PICKED_UP") {
        stops += RouteStop(
            role = RouteRole.Courier,
            title = "Votre livreur",
            subtitle = if (status == "ASSIGNED") "Se rend au restaurant" else "En route vers vous",
            state = JourneyStepState.Current,
        )
    }

    stops += RouteStop(
        role = RouteRole.Destination,
        title = order.address?.label?.takeIf { it.isNotBlank() } ?: "Adresse indisponible",
        subtitle = order.address?.adresse.orEmpty(),
        state = if (status == "DELIVERED") JourneyStepState.Done else JourneyStepState.Upcoming,
    )
    return stops
}

private fun buildSummary(order: OrderDetail): OrderSummary {
    val count = order.items.sumOf { it.quantity }
    val names = order.items.take(2).joinToString(", ") {
        "${it.quantity}× ${it.name?.takeIf { name -> name.isNotBlank() } ?: "Plat"}"
    }
    val extra = order.items.size - 2
    return OrderSummary(
        itemCountLabel = when (count) {
            0 -> "Aucun article"
            1 -> "1 article"
            else -> "$count articles"
        },
        itemsPreview = if (extra > 0) "$names +$extra" else names,
        lines = order.items.map {
            SummaryLine(
                quantityLabel = "${it.quantity}×",
                name = it.name?.takeIf { name -> name.isNotBlank() } ?: "Plat indisponible",
                unitPriceLabel = "${formatOrderTotal(it.unitPrice)} l’unité",
                totalLabel = formatOrderTotal(it.lineTotal),
            )
        },
        subtotalLabel = formatOrderTotal(order.subtotal),
        deliveryFeeLabel = if (order.deliveryFee <= 0.0) "Offerte" else formatOrderTotal(order.deliveryFee),
        totalLabel = formatOrderTotal(order.totalPrice),
        paymentLabel = "Paiement à la livraison",
    )
}

private fun supportHint(phase: OrderPhase): String = when (phase) {
    OrderPhase.AwaitingRestaurant ->
        "Le restaurant n’a pas encore confirmé. Vous pouvez annuler tant qu’il n’a pas accepté."

    OrderPhase.Preparing ->
        "Le restaurant prépare votre repas. L’annulation n’est plus possible à ce stade."

    OrderPhase.FindingDriver ->
        "Nous cherchons le livreur le plus proche. Cela prend généralement peu de temps."

    OrderPhase.DriverAssigned,
    OrderPhase.OnTheWay ->
        "Votre livreur est en chemin. Gardez votre téléphone à portée de main."

    OrderPhase.Delivered ->
        "Un problème avec votre commande ? Communiquez cette référence au support."

    OrderPhase.Refused,
    OrderPhase.Cancelled ->
        "Vous pouvez commander à nouveau en un geste depuis cet écran."

    OrderPhase.Unknown ->
        "Communiquez cette référence au support pour toute question."
}

internal fun buildOrderJourney(order: OrderDetail): OrderJourney {
    val status = order.status
    val phase = orderPhase(status)
    val progressIndex = orderProgressIndex(status)
    val negative = status == "REJECTED" || status == "CANCELLED"
    val placedTime = formatOrderTime(order.createdAt)

    val steps = when {
        progressIndex >= 0 -> orderProgressStatuses.mapIndexed { index, step ->
            JourneyStep(
                status = step,
                title = journeyTitle(step),
                description = journeyDescription(step),
                state = when {
                    index < progressIndex -> JourneyStepState.Done
                    index == progressIndex ->
                        if (status == "DELIVERED") JourneyStepState.Done
                        else JourneyStepState.Current

                    else -> JourneyStepState.Upcoming
                },
                timeLabel = if (step == "CREATED") placedTime else null,
            )
        }

        negative -> listOf(
            JourneyStep(
                status = "CREATED",
                title = journeyTitle("CREATED"),
                description = "",
                state = JourneyStepState.Done,
                timeLabel = placedTime,
            ),
            JourneyStep(
                status = status,
                title = if (status == "REJECTED") "Refusée par le restaurant"
                else "Commande annulée",
                description = if (status == "REJECTED") {
                    order.rejectionReason?.takeIf { it.isNotBlank() }
                        ?: "Le restaurant n’a pas communiqué de motif."
                } else {
                    "Cette commande a été annulée."
                },
                state = JourneyStepState.Current,
                isNegative = true,
            ),
        )

        else -> listOf(
            JourneyStep(
                status = status,
                title = orderStatusLabel(status),
                description = "",
                state = JourneyStepState.Current,
            ),
        )
    }

    return OrderJourney(
        phase = phase,
        reference = orderReference(order.id),
        placedAtLabel = formatOrderDate(order.createdAt),
        restaurantName = order.restaurantName?.takeIf { it.isNotBlank() },
        headline = orderHeadline(status),
        steps = steps,
        showsProgress = progressIndex >= 0,
        stepLabel = when {
            progressIndex < 0 -> null
            status == "DELIVERED" -> "Livraison terminée"
            else -> "Étape ${progressIndex + 1} sur ${orderProgressStatuses.size}"
        },
        tracking = buildTracking(order),
        route = buildRoute(order),
        summary = buildSummary(order),
        isTerminal = status == "DELIVERED" || negative,
        isNegative = negative,
        action = when (status) {
            "CREATED" -> OrderAction.Cancel
            "DELIVERED", "REJECTED", "CANCELLED" -> OrderAction.Reorder
            else -> OrderAction.None
        },
        supportHint = supportHint(phase),
    )
}

private fun orderHeadline(status: String): OrderHeadline = when (status) {
    "CREATED" -> OrderHeadline(
        "⏳",
        "En attente du restaurant",
        "Il doit confirmer votre commande. Vous pouvez encore l’annuler.",
    )

    "ACCEPTED" -> OrderHeadline(
        "👨‍🍳",
        "Votre repas se prépare",
        "Le restaurant a accepté votre commande.",
    )

    "AVAILABLE_FOR_DELIVERY" -> OrderHeadline(
        "📦",
        "Prête, un livreur arrive bientôt",
        "Nous cherchons le livreur le plus proche.",
    )

    "ASSIGNED" -> OrderHeadline(
        "🛵",
        "Votre livreur est assigné",
        "Il va récupérer votre commande au restaurant.",
    )

    "PICKED_UP" -> OrderHeadline(
        "🚀",
        "Votre commande est en route",
        "Le livreur se dirige vers votre adresse.",
    )

    "DELIVERED" -> OrderHeadline("✅", "Commande livrée", "Bon appétit !")

    "REJECTED" -> OrderHeadline(
        "😕",
        "Commande refusée",
        "Le restaurant n’a pas pu l’accepter.",
    )

    "CANCELLED" -> OrderHeadline(
        "🚫",
        "Commande annulée",
        "Cette commande a été annulée.",
    )

    else -> OrderHeadline("🧾", orderStatusLabel(status), "")
}

private fun journeyTitle(status: String): String = when (status) {
    "CREATED" -> "Commande envoyée"
    "ACCEPTED" -> "Acceptée par le restaurant"
    "AVAILABLE_FOR_DELIVERY" -> "Prête pour la livraison"
    "ASSIGNED" -> "Livreur assigné"
    "PICKED_UP" -> "En route vers vous"
    "DELIVERED" -> "Livrée"
    else -> orderStatusLabel(status)
}

private fun journeyDescription(status: String): String = when (status) {
    "CREATED" -> "En attente de la confirmation du restaurant."
    "ACCEPTED" -> "Votre repas est en préparation."
    "AVAILABLE_FOR_DELIVERY" -> "Nous cherchons un livreur."
    "ASSIGNED" -> "Il se rend au restaurant."
    "PICKED_UP" -> "Le livreur a récupéré votre commande."
    "DELIVERED" -> "Bon appétit !"
    else -> ""
}