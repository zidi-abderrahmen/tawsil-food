package com.ia.tawsilfood.ui.splash

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.ia.tawsilfood.auth.TawsilSplashScreen

@Composable
fun SplashScreen(
    state: SplashUiState,
    onRetry: () -> Unit,
    onSignOut: () -> Unit,
    onContinueAsGuest: () -> Unit,
) {
    val title = "TawsilFood"
    val subtitle = "La livraison qui vous régale"

    when (state) {
        SplashUiState.Verifying -> TawsilSplashScreen(
            title = title,
            subtitle = subtitle,
            isLoading = true,
        )

        SplashUiState.ConfigurationMissing -> TawsilSplashScreen(
            title = title,
            subtitle = subtitle,
            isLoading = false,
            messageTitle = "Configuration Supabase requise",
            message = "Ajoutez supabase.url et supabase.anonKey dans apps/android/local.properties, puis reconstruisez l’application. Utilisez uniquement la clé publique anon.",
        )

        is SplashUiState.VerificationFailed -> TawsilSplashScreen(
            title = title,
            subtitle = subtitle,
            isLoading = false,
            messageTitle = "Vérification impossible",
            message = state.message,
            isError = true,
            actions = {
                Button(onClick = onRetry) {
                    Text("Réessayer")
                }
            },
        )

        is SplashUiState.Blocked -> TawsilSplashScreen(
            title = title,
            subtitle = subtitle,
            isLoading = false,
            messageTitle = "Accès non autorisé",
            message = state.message,
            actions = {
                Button(onClick = onContinueAsGuest) {
                    Text("Continuer en tant que visiteur")
                }
                OutlinedButton(onClick = onSignOut) {
                    Text("Se déconnecter de ce compte")
                }
            },
        )

        is SplashUiState.Ready -> Unit
    }
}
