package com.ia.tawsilfood.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ia.tawsilfood.auth.BrandMark
import com.ia.tawsilfood.auth.EyebrowLabel
import com.ia.tawsilfood.auth.brandHeroBrush
import com.ia.tawsilfood.auth.brandHeroContentColor
import com.ia.tawsilfood.ui.splash.ClientSession

@Composable
fun HomeScreen(
    session: ClientSession,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
) {
    val heroContent = brandHeroContentColor()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Gradient hero with the brand and a contextual greeting.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(brandHeroBrush()),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 20.dp, bottom = 40.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BrandMark(
                    size = 56.dp,
                    containerColor = Color.White,
                    contentColor = MaterialTheme.colorScheme.primary,
                    shadowElevation = 12.dp,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    "TawsilFood",
                    style = MaterialTheme.typography.titleLarge,
                    color = heroContent,
                )
                Spacer(Modifier.height(20.dp))
                when (session) {
                    ClientSession.Guest -> {
                        Text(
                            "Bienvenue !",
                            style = MaterialTheme.typography.headlineMedium,
                            color = heroContent,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Commandez vos plats préférés, livrés chez vous.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = heroContent.copy(alpha = 0.85f),
                        )
                    }

                    is ClientSession.Client -> {
                        val name = listOf(session.profile.prenom, session.profile.nom)
                            .filter(String::isNotBlank)
                            .joinToString(" ")
                        Text(
                            "Bienvenue${if (name.isBlank()) "" else ", $name"} !",
                            style = MaterialTheme.typography.headlineMedium,
                            color = heroContent,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Votre espace client prend vie, écran par écran.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = heroContent.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        }

        // Rounded content sheet overlapping the hero.
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
            ) {
                EyebrowLabel("Bientôt dans votre application")
                Spacer(Modifier.height(16.dp))

                FeatureRow(
                    emoji = "🍽️",
                    title = "Catalogue des restaurants",
                    caption = "Menus, prix et disponibilité à jour",
                )
                FeatureRow(
                    emoji = "🛒",
                    title = "Commande à la livraison",
                    caption = "Panier multi-restaurants, paiement à la livraison",
                )
                FeatureRow(
                    emoji = "🛵",
                    title = "Suivi en temps réel",
                    caption = "Statut de la commande et position du livreur",
                )

                Spacer(Modifier.height(28.dp))

                when (session) {
                    ClientSession.Guest -> {
                        Button(
                            onClick = onSignIn,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Text("Se connecter")
                        }
                    }

                    is ClientSession.Client -> {
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Text("Se déconnecter")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureRow(
    emoji: String,
    title: String,
    caption: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(emoji, fontSize = 20.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(2.dp))
            Text(
                caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
