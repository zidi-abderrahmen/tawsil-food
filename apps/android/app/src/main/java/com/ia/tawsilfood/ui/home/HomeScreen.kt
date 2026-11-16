package com.ia.tawsilfood.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ia.tawsilfood.ui.splash.ClientSession

@Composable
fun HomeScreen(
    session: ClientSession,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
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
            Text("TawsilFood Client", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(24.dp))

            when (session) {
                ClientSession.Guest -> {
                    Text("Bienvenue !", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Consultez les restaurants et leurs menus sans créer de compte. " +
                            "La connexion sera demandée au moment de commander.",
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = onSignIn,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Se connecter")
                    }
                }

                is ClientSession.Client -> {
                    val name = listOf(session.profile.prenom, session.profile.nom)
                        .filter(String::isNotBlank)
                        .joinToString(" ")
                    Text(
                        "Bienvenue${if (name.isBlank()) "" else ", $name"}",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Votre espace client sera complété par les prochains écrans " +
                            "(catalogue, panier, commandes).",
                    )
                    Spacer(Modifier.height(24.dp))
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Se déconnecter")
                    }
                }
            }
        }
    }
}
