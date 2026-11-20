package com.ia.tawsilfood.delivery.ui.holding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ia.tawsilfood.auth.UserProfile

@Composable
fun PendingApprovalScreen(
    profile: UserProfile?,
    onSignOut: () -> Unit,
) {
    DeliveryHoldingScreen(
        title = "Compte en attente de validation",
        message = "Votre compte livreur est en attente de validation par un administrateur. " +
            "Vous serez averti lorsque votre accès sera activé.",
        profile = profile,
        onSignOut = onSignOut,
    )
}

@Composable
fun SuspendedScreen(
    profile: UserProfile?,
    onSignOut: () -> Unit,
) {
    DeliveryHoldingScreen(
        title = "Compte suspendu",
        message = "Votre compte livreur a été suspendu par un administrateur. " +
            "Contactez le support pour plus d’informations.",
        profile = profile,
        onSignOut = onSignOut,
    )
}

@Composable
private fun DeliveryHoldingScreen(
    title: String,
    message: String,
    profile: UserProfile?,
    onSignOut: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp),
            )
            if (profile != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val name = listOf(profile.prenom, profile.nom)
                            .filter(String::isNotBlank)
                            .joinToString(" ")
                        Text(
                            text = if (name.isBlank()) "Compte livreur" else name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = profile.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        Text(
                            text = "Statut : ${profile.status.lowercase().replaceFirstChar { it.uppercase() }}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
            Button(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
            ) {
                Text("Se déconnecter")
            }
        }
    }
}
