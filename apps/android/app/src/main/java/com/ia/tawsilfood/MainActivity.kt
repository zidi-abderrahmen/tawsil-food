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
import com.ia.tawsilfood.auth.TAWSILFOOD_AUTH_HOST
import com.ia.tawsilfood.auth.TAWSILFOOD_AUTH_SCHEME
import com.ia.tawsilfood.ui.theme.TawsilFoodTheme

class MainActivity : ComponentActivity() {

    private var authDeepLink by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Only consume the launch intent on a fresh start: after a configuration
        // change the persisted intent would replay an already-handled link.
        if (savedInstanceState == null) {
            handleAuthDeepLink(intent)
        }
        setContent {
            TawsilFoodTheme {
                ClientApp(
                    appName = "TawsilFood Client",
                    authDeepLink = authDeepLink,
                    onAuthDeepLinkHandled = { authDeepLink = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAuthDeepLink(intent)
    }

    private fun handleAuthDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme != TAWSILFOOD_AUTH_SCHEME || data.host != TAWSILFOOD_AUTH_HOST) return
        authDeepLink = data
    }
}
