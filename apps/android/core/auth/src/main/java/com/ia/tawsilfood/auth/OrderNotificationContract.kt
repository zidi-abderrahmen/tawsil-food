package com.ia.tawsilfood.auth

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/**
 * Shared notification contract between the Edge Function payload and both
 * Android applications.
 *
 * The Edge Function sends a `notification` + `data` message. Android displays
 * the notification itself while the app is in the background; the messaging
 * service builds it from the same payload in the foreground, so a message is
 * never displayed twice.
 */
object OrderNotificationContract {
    const val CHANNEL_ID = "order_updates"

    const val EXTRA_TYPE = "type"
    const val EXTRA_ORDER_ID = "order_id"
    const val EXTRA_STATUS = "status"

    const val TYPE_ORDER_STATUS = "order_status"
    const val TYPE_AVAILABLE_ORDER = "available_order"

    /** Reads the tap target from FCM data, ignoring incomplete payloads. */
    fun targetFrom(data: Map<String, String>): OrderNotificationTarget? {
        val orderId = data[EXTRA_ORDER_ID]?.trim().orEmpty()
        if (orderId.isEmpty()) return null
        val type = data[EXTRA_TYPE]?.trim().orEmpty()
        if (type != TYPE_ORDER_STATUS && type != TYPE_AVAILABLE_ORDER) return null
        return OrderNotificationTarget(
            orderId = orderId,
            type = type,
            status = data[EXTRA_STATUS]?.trim()?.takeIf { it.isNotEmpty() },
        )
    }

    /**
     * Displays one order notification and replaces any previous notification for
     * the same order. The launch intent carries the data payload so the activity
     * can route to the matching screen.
     */
    fun show(
        context: Context,
        title: String,
        body: String,
        data: Map<String, String>,
    ) {
        val target = targetFrom(data)
        ensureOrderChannel(context)

        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
            ?.apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                data.forEach { (key, value) -> putExtra(key, value) }
            }

        val notificationId = target?.orderId?.hashCode() ?: title.hashCode()
        val pendingIntent = launchIntent?.let {
            PendingIntent.getActivity(
                context,
                notificationId,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_order_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .apply { if (pendingIntent != null) setContentIntent(pendingIntent) }
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS was denied: the app stays usable and Realtime
            // still updates the visible screens.
        }
    }
}

/** Where a notification tap should navigate. */
data class OrderNotificationTarget(
    val orderId: String,
    val type: String,
    val status: String?,
) {
    val isAvailableOrder: Boolean
        get() = type == OrderNotificationContract.TYPE_AVAILABLE_ORDER
}
