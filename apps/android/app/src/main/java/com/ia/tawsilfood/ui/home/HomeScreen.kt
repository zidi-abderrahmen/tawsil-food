package com.ia.tawsilfood.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ia.tawsilfood.auth.BrandMark
import com.ia.tawsilfood.auth.EyebrowLabel
import com.ia.tawsilfood.auth.NotificationPermissionBanner
import com.ia.tawsilfood.auth.RequestNotificationPermissionOnce
import com.ia.tawsilfood.auth.Restaurant
import com.ia.tawsilfood.auth.SignOutConfirmationDialog
import com.ia.tawsilfood.auth.brandHeroBrush
import com.ia.tawsilfood.auth.brandHeroContentColor
import com.ia.tawsilfood.ui.splash.ClientSession
import java.util.Locale

@Composable
fun HomeScreen(
    session: ClientSession,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onRestaurantClick: (Restaurant) -> Unit,
    cartItemCount: Int,
    onCartClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onProfileClick: () -> Unit,
    homeViewModel: HomeViewModel = viewModel(),
) {
    val state by homeViewModel.uiState.collectAsState()
    var showSignOutDialog by remember { mutableStateOf(false) }
    var notificationsDenied by rememberSaveable { mutableStateOf(false) }

    if (session is ClientSession.Client) {
        RequestNotificationPermissionOnce { granted ->
            notificationsDenied = !granted
        }
    }

    HomeContent(
        session = session,
        state = state,
        onQueryChange = homeViewModel::onQueryChange,
        onRetry = homeViewModel::loadRestaurants,
        onSignIn = onSignIn,
        onSignOut = { showSignOutDialog = true },
        notificationsDenied = notificationsDenied,
        onRestaurantClick = onRestaurantClick,
        cartItemCount = cartItemCount,
        onCartClick = onCartClick,
        onOrdersClick = onOrdersClick,
        onProfileClick = onProfileClick,
    )

    if (showSignOutDialog) {
        SignOutConfirmationDialog(
            onConfirm = {
                showSignOutDialog = false
                onSignOut()
            },
            onDismiss = { showSignOutDialog = false },
        )
    }
}

@Composable
private fun HomeContent(
    session: ClientSession,
    state: HomeUiState,
    onQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    notificationsDenied: Boolean,
    onRestaurantClick: (Restaurant) -> Unit,
    cartItemCount: Int,
    onCartClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onProfileClick: () -> Unit,
) {
    val heroContent = brandHeroContentColor()
    val query = (state as? HomeUiState.Content)?.query.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(brandHeroBrush())
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 22.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandMark(
                    size = 42.dp,
                    containerColor = Color.White,
                    contentColor = MaterialTheme.colorScheme.primary,
                    shadowElevation = 8.dp,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    "TawsilFood",
                    style = MaterialTheme.typography.headlineMedium,
                    color = heroContent,
                    maxLines = 1,
                )
            }

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        greeting(session),
                        style = MaterialTheme.typography.titleMedium,
                        color = heroContent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Trouvez votre restaurant",
                        style = MaterialTheme.typography.bodyMedium,
                        color = heroContent.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    onClick = if (session is ClientSession.Client) onSignOut else onSignIn,
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    contentColor = heroContent,
                ) {
                    Text(
                        if (session is ClientSession.Client) "Se déconnecter" else "Connexion",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 8.dp,
                        ),
                    )
                }
                Spacer(Modifier.width(8.dp))
                CartAction(
                    itemCount = cartItemCount,
                    onClick = onCartClick,
                )
            }
        }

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
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            ) {
                if (session is ClientSession.Client) {
                    AccountShortcut(
                        icon = Icons.Outlined.Person,
                        title = "Mon profil",
                        subtitle = "Gérez vos informations et adresses",
                        onClick = onProfileClick,
                    )
                    Spacer(Modifier.height(12.dp))
                    AccountShortcut(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        title = "Mes commandes",
                        subtitle = "Retrouvez vos commandes passées",
                        onClick = onOrdersClick,
                    )
                    Spacer(Modifier.height(12.dp))
                    if (notificationsDenied) {
                        NotificationPermissionBanner()
                        Spacer(Modifier.height(12.dp))
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = state is HomeUiState.Content,
                    label = { Text("Rechercher") },
                    placeholder = { Text("Nom ou adresse du restaurant") },
                    shape = MaterialTheme.shapes.small,
                )

                Spacer(Modifier.height(16.dp))

                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    when (state) {
                        HomeUiState.Loading -> Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        }

                        is HomeUiState.Failure -> CatalogueError(
                            message = state.message,
                            onRetry = onRetry,
                        )

                        is HomeUiState.Content -> Catalogue(state, onRestaurantClick)
                    }
                }
            }
        }
    }
}

@Composable
private fun Catalogue(
    state: HomeUiState.Content,
    onRestaurantClick: (Restaurant) -> Unit,
) {
    val restaurants = state.visibleRestaurants

    if (restaurants.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    if (state.query.isBlank()) {
                        "Aucun restaurant disponible pour le moment."
                    } else {
                        "Aucun restaurant ne correspond à « ${state.query.trim()} »."
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (state.query.isBlank()) {
                        "Les restaurants actifs apparaîtront ici dès leur publication."
                    } else {
                        "Essayez un autre nom ou une autre adresse."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 12.dp),
    ) {
        item {
            EyebrowLabel(
                if (restaurants.size == 1) {
                    "1 restaurant"
                } else {
                    "${restaurants.size} restaurants"
                },
            )
        }
        items(restaurants, key = { it.id }) { restaurant ->
            RestaurantCard(
                restaurant = restaurant,
                onClick = { onRestaurantClick(restaurant) },
            )
        }
    }
}

@Composable
private fun RestaurantCard(
    restaurant: Restaurant,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    restaurant.nom.trim().take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    restaurant.nom,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    restaurant.adresse,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                restaurant.description?.takeIf { it.isNotBlank() }?.let { description ->
                    Spacer(Modifier.height(6.dp))
                    Text(
                        description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                restaurant.deliveryFee?.let { fee ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Livraison ${formatDeliveryFee(fee)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun CatalogueError(
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "Catalogue indisponible",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text("Réessayer")
        }
    }
}

@Composable
private fun AccountShortcut(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = colors.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = colors.primary,
                contentColor = colors.onPrimary,
                modifier = Modifier.size(36.dp),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 1,
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CartAction(
    itemCount: Int,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier.size(44.dp),
        contentAlignment = Alignment.TopEnd,
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = Color.White,
            modifier = Modifier
                .size(40.dp)
                .align(Alignment.BottomStart),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "🛒",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        if (itemCount > 0) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF2EB872),
                contentColor = Color.White,
                modifier = Modifier
                    .size(20.dp)
                    .align(Alignment.TopEnd),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (itemCount > 99) "99+" else itemCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

private fun greeting(session: ClientSession): String = when (session) {
    ClientSession.Guest -> "Bienvenue !"
    is ClientSession.Client -> {
        val name = listOf(session.profile.prenom, session.profile.nom)
            .filter(String::isNotBlank)
            .joinToString(" ")
        "Bienvenue${if (name.isBlank()) "" else ", $name"} !"
    }
}

private fun formatDeliveryFee(value: Double): String =
    String.format(Locale.FRANCE, "%.3f DT", value)
