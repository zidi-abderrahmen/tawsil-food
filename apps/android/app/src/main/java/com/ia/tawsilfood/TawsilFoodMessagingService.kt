package com.ia.tawsilfood

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ia.tawsilfood.auth.OrderNotificationContract
import com.ia.tawsilfood.auth.SupabaseAuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Receives FCM messages for the client application.
 *
 * Messages carry both a `notification` and a `data` block: the system displays
 * them in the background, and this service displays them in the foreground.
 * [onMessageReceived] therefore never runs for a message the system already
 * displayed, which prevents duplicate notifications.
 */
class TawsilFoodMessagingService : FirebaseMessagingService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Deprecated("Deprecated in Java")
    override fun onNewToken(token: String) {
        scope.launch {
            // Re-registers the fresh token for the signed-in client. Restoring
            // the profile already performs the token sync.
            runCatching { SupabaseAuthRepository().restoreProfile() }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val notification = message.notification ?: return
        val title = notification.title.orEmpty().ifBlank { "TawsilFood" }
        val body = notification.body.orEmpty()
        if (body.isBlank()) return

        OrderNotificationContract.show(
            context = this,
            title = title,
            body = body,
            data = message.data,
        )
    }
}
