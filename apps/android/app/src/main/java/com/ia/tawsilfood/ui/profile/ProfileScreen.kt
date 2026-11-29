package com.ia.tawsilfood.ui.profile

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ia.tawsilfood.auth.Address
import com.ia.tawsilfood.auth.OrderSummary
import com.ia.tawsilfood.auth.SignOutConfirmationDialog
import com.ia.tawsilfood.auth.UserProfile
import com.ia.tawsilfood.auth.brandHeroBrush
import com.ia.tawsilfood.auth.brandHeroContentColor

/**
 * Account screen — grounded strictly in the features the platform actually has:
 * editable identity (nom, prénom, téléphone, e-mail read-only), saved delivery
 * addresses (list / add / delete), order history + the latest order, and sign-out.
 *
 * No loyalty, points, coupons, favorites, payments, notifications, preferences,
 * help, security or legal sections are shown because those destinations do not
 * exist in the app. The layout is a focused, card-based hub with the identity
 * hero, a real activity snapshot, the latest order, addresses, and a destructive
 * sign-out pinned at the bottom.
 */
@Composable
fun ProfileScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onProfileUpdated: (UserProfile) -> Unit,
    onAddAddress: () -> Unit,
    onSignOut: () -> Unit,
    onReorder: (String) -> Unit,
    onViewAllOrders: () -> Unit,
    onViewAllAddresses: () -> Unit,
    viewModel: ProfileViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    var showSignOutDialog by remember { mutableStateOf(false) }
    var showEditSheet by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(profile) {
        viewModel.initialize(profile)
        viewModel.loadActivity()
    }

    LaunchedEffect(state.savedProfile) {
        state.savedProfile?.let { updated ->
            onProfileUpdated(updated)
            viewModel.consumeSavedProfile()
        }
    }

    // Reload addresses on resume so an address added on the map appears.
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                viewModel.loadAddresses()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        HeroHeader(
            fullName = fullName(state.prenom, state.nom),
            email = state.email,
            onBack = onBack,
            onEdit = { showEditSheet = true },
        )

        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    ActivitySnapshot(
                        activity = state.activity,
                        onRetry = { viewModel.loadActivity() },
                    )
                }

                item {
                    LatestOrderCard(
                        activity = state.activity,
                        onOpenOrder = { onReorder(it) },
                        onViewAll = onViewAllOrders,
                    )
                }

                item {
                    AddressesCard(
                        state = state,
                        viewModel = viewModel,
                        onAddAddress = onAddAddress,
                        onViewAll = onViewAllAddresses,
                    )
                }

                item {
                    OutlinedButton(
                        onClick = { showSignOutDialog = true },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Se déconnecter", style = MaterialTheme.typography.labelLarge)
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    state.addressPendingDeletion?.let { address ->
        DeleteAddressDialog(
            address = address,
            onConfirm = viewModel::confirmDelete,
            onDismiss = viewModel::cancelDelete,
        )
    }

    if (showSignOutDialog) {
        SignOutConfirmationDialog(
            onConfirm = {
                showSignOutDialog = false
                onSignOut()
            },
            onDismiss = { showSignOutDialog = false },
        )
    }

    if (showEditSheet) {
        ProfileEditSheet(
            state = state,
            onDismiss = { showEditSheet = false },
            onPrenomChange = viewModel::onPrenomChange,
            onNomChange = viewModel::onNomChange,
            onTelephoneChange = viewModel::onTelephoneChange,
            onSave = viewModel::save,
        )
    }
}

// ============================================================================
// HERO
// ============================================================================
@Composable
private fun HeroHeader(
    fullName: String,
    email: String,
    onBack: () -> Unit,
    onEdit: () -> Unit,
) {
    val heroContent = brandHeroContentColor()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(brandHeroBrush())
            .statusBarsPadding()
            .height(96.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.18f),
            contentColor = heroContent,
            modifier = Modifier.size(44.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
            }
        }
        Spacer(Modifier.width(14.dp))
        Surface(
            shape = CircleShape,
            color = heroContent.copy(alpha = 0.18f),
            contentColor = heroContent,
            modifier = Modifier.size(52.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    initials(fullName).ifBlank { "?" },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                fullName.ifBlank { "Mon compte" },
                style = MaterialTheme.typography.titleMedium,
                color = heroContent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Bold,
            )
            Text(
                email.ifBlank { "Espace client" },
                style = MaterialTheme.typography.bodySmall,
                color = heroContent.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Surface(
            onClick = onEdit,
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.18f),
            contentColor = heroContent,
            modifier = Modifier.size(44.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Edit, contentDescription = "Modifier le profil")
            }
        }
    }
}

// ============================================================================
// ACTIVITY SNAPSHOT (real orders only)
// ============================================================================
@SuppressLint("DefaultLocale")
@Composable
private fun ActivitySnapshot(activity: ActivityState, onRetry: () -> Unit) {
    when (activity) {
        ActivityState.Loading -> SnapshotSkeleton()
        is ActivityState.Failure -> SnapshotError(message = activity.message, onRetry = onRetry)
        is ActivityState.Content -> {
            if (activity.orderCount == 0) {
                EmptyActivity()
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    shape = MaterialTheme.shapes.large,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SnapshotStat(
                            icon = Icons.Outlined.ShoppingBag,
                            value = activity.orderCount.toString(),
                            label = "Commande(s)",
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(36.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant),
                        )
                        SnapshotStat(
                            icon = Icons.Outlined.LocalFireDepartment,
                            value = String.format("%.0f DT", activity.totalSpent),
                            label = "Total dépensé",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SnapshotStat(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
        )
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun EmptyActivity() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = MaterialTheme.shapes.large,
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Outlined.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Aucune commande pour le moment", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Vos commandes apparaîtront ici.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SnapshotSkeleton() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
    )
}

@Composable
private fun SnapshotError(message: String, onRetry: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Icons.Outlined.ErrorOutline, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(message, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            TextButton(onClick = onRetry) {
                Text("Réessayer", color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
    }
}

// ============================================================================
// LATEST ORDER (real)
// ============================================================================
@Composable
private fun LatestOrderCard(
    activity: ActivityState,
    onOpenOrder: (String) -> Unit,
    onViewAll: () -> Unit,
) {
    val latest = (activity as? ActivityState.Content)?.latest
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        Icons.Outlined.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        "Dernière commande",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                TextButton(onClick = onViewAll) {
                    Text("Voir tout", color = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(Modifier.height(12.dp))

            if (latest != null) {
                OrderRow(order = latest, onClick = { onOpenOrder(latest.id) })
            } else {
                Text(
                    "Vous n'avez pas encore de commande.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@SuppressLint("DefaultLocale")
@Composable
private fun OrderRow(
    order: OrderSummary,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    val status = statusLabel(order.status)

    val (statusBackground, statusForeground) = when (status.lowercase()) {
        "livrée", "livré", "delivered", "completed" ->
            colors.tertiaryContainer to colors.onTertiaryContainer

        "annulée", "annulé", "cancelled", "canceled" ->
            colors.errorContainer to colors.onErrorContainer

        "en cours", "processing", "preparing" ->
            colors.secondaryContainer to colors.onSecondaryContainer

        else ->
            colors.surfaceVariant to colors.onSurfaceVariant
    }

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = colors.surface,
        border = BorderStroke(
            1.dp,
            colors.outlineVariant.copy(alpha = 0.6f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Restaurant icon
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                modifier = Modifier.size(48.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Restaurant,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Order information
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = order.restaurantName ?: "Restaurant indisponible",
                    style = typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                // Status badge
                Surface(
                    shape = CircleShape,
                    color = statusBackground,
                ) {
                    Text(
                        text = status,
                        style = typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = statusForeground,
                        modifier = Modifier.padding(
                            horizontal = 9.dp,
                            vertical = 4.dp,
                        ),
                        maxLines = 1,
                    )
                }

                // Date and price
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )

                    Text(
                        text = formatOrderDate(order.createdAt),
                        style = typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = String.format("%.3f DT", order.totalPrice),
                        style = typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Navigation indicator
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = "Voir la commande",
                tint = colors.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

// ============================================================================
// ADDRESSES (real)
// ============================================================================
@Composable
private fun AddressesCard(
    state: ProfileUiState,
    viewModel: ProfileViewModel,
    onAddAddress: () -> Unit,
    onViewAll: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        "Adresses de livraison",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                TextButton(onClick = onViewAll) {
                    Text("Voir toutes", color = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(Modifier.height(12.dp))

            when (val addresses = state.addresses) {
                AddressListState.Loading -> Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    Text(
                        "Chargement…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                is AddressListState.Failure -> InlineError(
                    message = addresses.message,
                    onRetry = viewModel::loadAddresses,
                )
                is AddressListState.Content -> {
                    if (addresses.addresses.isEmpty()) {
                        Text(
                            "Aucune adresse enregistrée.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            addresses.addresses.forEach { address ->
                                AddressRow(
                                    address = address,
                                    isDeleting = state.deletingAddressId == address.id,
                                    onDelete = { viewModel.requestDelete(address) },
                                )
                            }
                        }
                    }
                }
            }

            state.addressErrorMessage?.let { message ->
                Spacer(Modifier.height(8.dp))
                InlineError(message = message, onRetry = viewModel::loadAddresses)
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = onAddAddress,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = MaterialTheme.shapes.medium,
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Ajouter une adresse")
            }
        }
    }
}

@Composable
private fun AddressRow(address: Address, isDeleting: Boolean, onDelete: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Outlined.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    address.label,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    address.adresse,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onDelete, enabled = !isDeleting) {
                if (isDeleting) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                } else {
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = "Supprimer l'adresse ${address.label}",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun InlineError(message: String, onRetry: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Icons.Outlined.ErrorOutline, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(message, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            TextButton(onClick = onRetry) {
                Text("Réessayer", color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
    }
}

// ============================================================================
// EDIT BOTTOM SHEET (real identity fields)
// ============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileEditSheet(
    state: ProfileUiState,
    onDismiss: () -> Unit,
    onPrenomChange: (String) -> Unit,
    onNomChange: (String) -> Unit,
    onTelephoneChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Modifier le profil",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Vos informations personnelles",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = onDismiss) { Text("Fermer") }
            }

            ProfileBanners(successMessage = state.successMessage, errorMessage = state.errorMessage)

            OutlinedTextField(
                value = state.prenom,
                onValueChange = onPrenomChange,
                label = { Text("Prénom") },
                singleLine = true,
                enabled = !state.isSaving,
                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
            )
            OutlinedTextField(
                value = state.nom,
                onValueChange = onNomChange,
                label = { Text("Nom") },
                singleLine = true,
                enabled = !state.isSaving,
                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
            )
            OutlinedTextField(
                value = state.telephone,
                onValueChange = onTelephoneChange,
                label = { Text("Téléphone") },
                singleLine = true,
                enabled = !state.isSaving,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Outlined.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            state.email.ifBlank { "Adresse e-mail indisponible" },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            "L'adresse e-mail ne peut pas être modifiée ici.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Button(
                onClick = onSave,
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.medium,
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Enregistrer les modifications", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

// ============================================================================
// SHARED BITS
// ============================================================================
@Composable
private fun ProfileBanners(successMessage: String?, errorMessage: String?) {
    if (successMessage != null) ProfileBanner(text = successMessage, isError = false)
    if (errorMessage != null) ProfileBanner(text = errorMessage, isError = true)
}

@Composable
private fun ProfileBanner(text: String, isError: Boolean) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (isError) colors.errorContainer else colors.primaryContainer,
        contentColor = if (isError) colors.onErrorContainer else colors.onPrimaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = if (isError) Icons.Outlined.ErrorOutline else Icons.Filled.Check,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun DeleteAddressDialog(address: Address, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Supprimer l'adresse") },
        text = {
            Text(
                "« ${address.label} » sera définitivement supprimée. " +
                    "Cette action est irréversible.",
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Supprimer", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        },
    )
}

private fun initials(fullName: String): String =
    fullName.trim()
        .split(' ')
        .filter(String::isNotBlank)
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }

private fun fullName(prenom: String, nom: String): String =
    listOf(prenom.trim(), nom.trim())
        .filter(String::isNotBlank)
        .joinToString(" ")

private fun statusLabel(status: String): String = when (status) {
    "DELIVERED" -> "Livré"
    "PICKED_UP" -> "Récupéré"
    "ASSIGNED" -> "Assigné"
    "CREATED" -> "Créé"
    "CONFIRMED" -> "Confirmé"
    "CANCELLED" -> "Annulé"
    "REJECTED" -> "Refusé"
    else -> status
}

private fun formatOrderDate(isoDate: String): String {
    return try {
        val formatter = java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME
        val dateTime = java.time.OffsetDateTime.parse(isoDate, formatter)
        val localFormatter = java.time.format.DateTimeFormatter.ofPattern(
            "dd MMM yyyy 'à' HH:mm",
            java.util.Locale.FRENCH,
        )
        dateTime.format(localFormatter)
    } catch (_: Exception) {
        isoDate
    }
}