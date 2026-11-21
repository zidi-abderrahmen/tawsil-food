package com.ia.tawsilfood.delivery

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ia.tawsilfood.auth.OrderNotificationContract
import com.ia.tawsilfood.auth.OrderNotificationTarget
import com.ia.tawsilfood.delivery.ui.theme.TawsilFoodTheme
import org.maplibre.android.MapLibre

class MainActivity : ComponentActivity() {

    private var notificationTarget by mutableStateOf<OrderNotificationTarget?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            handleNotificationIntent(intent)
        }
        setContent {
            TawsilFoodTheme {
                DeliveryApp(
                    notificationTarget = notificationTarget,
                    onNotificationHandled = { notificationTarget = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val extras = intent?.extras ?: return
        val data = buildMap {
            listOf(
                OrderNotificationContract.EXTRA_TYPE,
                OrderNotificationContract.EXTRA_ORDER_ID,
                OrderNotificationContract.EXTRA_STATUS,
            ).forEach { key ->
                extras.getString(key)?.let { value -> put(key, value) }
            }
        }
        notificationTarget = OrderNotificationContract.targetFrom(data)
    }
}
