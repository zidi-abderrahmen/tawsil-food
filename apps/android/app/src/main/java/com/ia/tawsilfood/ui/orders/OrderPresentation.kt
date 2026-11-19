package com.ia.tawsilfood.ui.orders

import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val orderDateFormatter =
    DateTimeFormatter.ofPattern("dd MMM yyyy 'à' HH:mm", Locale.FRENCH)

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

internal fun formatOrderTotal(value: Double): String =
    String.format(Locale.FRANCE, "%.3f DT", value)
