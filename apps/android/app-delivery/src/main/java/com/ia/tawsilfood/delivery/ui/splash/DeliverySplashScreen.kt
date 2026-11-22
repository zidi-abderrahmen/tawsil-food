package com.ia.tawsilfood.delivery.ui.splash

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.ia.tawsilfood.auth.TawsilSplashScreen
import com.ia.tawsilfood.delivery.R

@Composable
fun DeliverySplashScreen(
    state: DeliverySplashUiState,
    onRetry: () -> Unit,
    onSignOut: () -> Unit,
) {
    val title = "TawsilFood Livreur"
    val subtitle = "Espace Livreur"

    when (state) {
        DeliverySplashUiState.Verifying,
        is DeliverySplashUiState.NavigateTo -> TawsilSplashScreen(
            title = title,
            subtitle = subtitle,
            isLoading = true,
            logoRes = R.drawable.delivery_brand_logo,
        )

        DeliverySplashUiState.ConfigurationMissing -> TawsilSplashScreen(
            title = title,
            subtitle = subtitle,
            isLoading = false,
            messageTitle = "Configuration Supabase requise",
            message = "Ajoutez supabase.url et supabase.anonKey dans apps/android/local.properties, puis reconstruisez l’application. Utilisez uniquement la clé publique anon.",
            logoRes = R.drawable.delivery_brand_logo,
        )

        is DeliverySplashUiState.VerificationFailed -> TawsilSplashScreen(
            title = title,
            subtitle = subtitle,
            isLoading = false,
            messageTitle = "Vérification impossible",
            message = state.message,
            isError = true,
            logoRes = R.drawable.delivery_brand_logo,
            actions = {
                Button(onClick = onRetry) {
                    Text("Réessayer")
                }
            },
        )

        is DeliverySplashUiState.Blocked -> TawsilSplashScreen(
            title = title,
            subtitle = subtitle,
            isLoading = false,
            messageTitle = "Accès non autorisé",
            message = state.message,
            logoRes = R.drawable.delivery_brand_logo,
            actions = {
                OutlinedButton(onClick = onSignOut) {
                    Text("Se déconnecter de ce compte")
                }
            },
        )
    }
}
