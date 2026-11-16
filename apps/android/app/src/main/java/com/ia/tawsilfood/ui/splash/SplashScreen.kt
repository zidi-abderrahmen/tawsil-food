package com.ia.tawsilfood.ui.splash

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ia.tawsilfood.auth.BrandMark
import com.ia.tawsilfood.auth.EyebrowLabel

@Composable
fun SplashScreen(
    state: SplashUiState,
    onRetry: () -> Unit,
    onSignOut: () -> Unit,
    onContinueAsGuest: () -> Unit,
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = 20.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            BrandMark(size = 64.dp)
            Spacer(Modifier.height(16.dp))
            Text("TawsilFood", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))
            EyebrowLabel("Client")
            Spacer(Modifier.height(28.dp))

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    when (state) {
                        SplashUiState.Verifying -> {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Vérification de la session…",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        SplashUiState.ConfigurationMissing -> {
                            Text(
                                "Configuration Supabase requise",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Ajoutez supabase.url et supabase.anonKey dans " +
                                    "apps/android/local.properties, puis reconstruisez " +
                                    "l’application. Utilisez uniquement la clé publique anon.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                            Button(
                                onClick = onRetry,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Réessayer")
                            }
                        }

                        is SplashUiState.Blocked -> {
                            Text(
                                "Accès non autorisé",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                state.message,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(20.dp))
                            Button(
                                onClick = onContinueAsGuest,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Continuer en tant que visiteur")
                            }
                            Spacer(Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Se déconnecter de ce compte")
                            }
                        }

                        is SplashUiState.Ready -> Unit // Routé vers l’accueil par ClientApp.
                    }
                }
            }
        }
    }
}
