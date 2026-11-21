package com.ia.tawsilfood

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ia.tawsilfood.auth.OrderNotificationContract
import com.ia.tawsilfood.auth.OrderNotificationTarget
import com.ia.tawsilfood.auth.TAWSILFOOD_AUTH_HOST
import com.ia.tawsilfood.auth.TAWSILFOOD_AUTH_SCHEME
import com.ia.tawsilfood.ui.theme.TawsilFoodTheme

class MainActivity : ComponentActivity() {

    private var authDeepLink by mutableStateOf<Uri?>(null)
    private var notificationTarget by mutableStateOf<OrderNotificationTarget?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Only consume the launch intent on a fresh start: after a configuration
        // change the persisted intent would replay an already-handled link.
        if (savedInstanceState == null) {
            handleAuthDeepLink(intent)
            handleNotificationIntent(intent)
        }
        setContent {
            TawsilFoodTheme {
                ClientApp(
                    appName = "TawsilFood Client",
                    authDeepLink = authDeepLink,
                    onAuthDeepLinkHandled = { authDeepLink = null },
                    notificationTarget = notificationTarget,
                    onNotificationHandled = { notificationTarget = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAuthDeepLink(intent)
        handleNotificationIntent(intent)
    }

    private fun handleAuthDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme != TAWSILFOOD_AUTH_SCHEME || data.host != TAWSILFOOD_AUTH_HOST) return
        authDeepLink = data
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
