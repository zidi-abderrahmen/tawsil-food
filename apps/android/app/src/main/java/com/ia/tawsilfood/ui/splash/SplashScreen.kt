package com.ia.tawsilfood.ui.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SplashScreen(
    state: SplashUiState,
    onRetry: () -> Unit,
    onSignOut: () -> Unit,
    onContinueAsGuest: () -> Unit,
) {
    Scaffold { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("TawsilFood", style = MaterialTheme.typography.headlineMedium)
            Text("Client", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(32.dp))

            when (state) {
                SplashUiState.Verifying -> {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text("Vérification de la session…")
                }

                SplashUiState.ConfigurationMissing -> {
                    Text(
                        "Configuration Supabase requise",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Ajoutez supabase.url et supabase.anonKey dans " +
                            "apps/android/local.properties, puis reconstruisez l’application. " +
                            "Utilisez uniquement la clé publique anon.",
                    )
                }

                is SplashUiState.VerificationFailed -> {
                    Text(
                        "Vérification de la session impossible",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = onRetry) {
                        Text("Réessayer")
                    }
                }

                is SplashUiState.Blocked -> {
                    Text("Accès non autorisé", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    Text(state.message)
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = onContinueAsGuest) {
                        Text("Continuer en tant que visiteur")
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = onSignOut) {
                        Text("Se déconnecter de ce compte")
                    }
                }

                is SplashUiState.Ready -> Unit // Routé vers l’accueil par ClientApp.
            }
        }
    }
}
