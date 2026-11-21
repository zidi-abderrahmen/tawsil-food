package com.ia.tawsilfood.auth

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

/** Creates the single high-importance channel used by both applications. */
fun ensureOrderChannel(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

    val manager = context.getSystemService(NotificationManager::class.java) ?: return
    if (manager.getNotificationChannel(OrderNotificationContract.CHANNEL_ID) != null) return

    val channel = NotificationChannel(
        OrderNotificationContract.CHANNEL_ID,
        "Mises à jour des commandes",
        NotificationManager.IMPORTANCE_HIGH,
    ).apply {
        description = "Nouvelles commandes et changements de statut"
        enableVibration(true)
    }
    manager.createNotificationChannel(channel)
}
