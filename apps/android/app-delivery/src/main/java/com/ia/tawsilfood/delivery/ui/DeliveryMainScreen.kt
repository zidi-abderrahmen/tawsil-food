package com.ia.tawsilfood.delivery.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ia.tawsilfood.auth.AvailableOrder
import com.ia.tawsilfood.delivery.ui.home.DeliveryHomeScreen
import com.ia.tawsilfood.delivery.ui.home.DeliveryHomeViewModel
import com.ia.tawsilfood.delivery.ui.orders.MyDeliveriesScreen
import com.ia.tawsilfood.delivery.ui.profile.DeliveryProfileScreen

/** Top-level tabs of the delivery app, sharing one bottom navigation bar. */
enum class DeliveryTab { Home, Deliveries, Profile }

/**
 * Hosts the Home, My deliveries and Profile screens behind a single shared
 * bottom navigation bar so the driver moves between them without the bar
 * ever disappearing.
 */
@Composable
fun DeliveryMainScreen(
    onSignOut: () -> Unit,
    onOrderClick: (AvailableOrder) -> Unit = {},
    onActiveDelivery: (String) -> Unit = {},
    homeViewModel: DeliveryHomeViewModel = viewModel(),
) {
    var currentTab by rememberSaveable { mutableStateOf(DeliveryTab.Home) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            SharedBottomBar(
                currentTab = currentTab,
                onTabSelected = { currentTab = it },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (currentTab) {
                DeliveryTab.Home -> DeliveryHomeScreen(
                    onOrderClick = onOrderClick,
                    viewModel = homeViewModel,
                )

                DeliveryTab.Deliveries -> MyDeliveriesScreen(
                    onBack = { currentTab = DeliveryTab.Home },
                    onOrderClick = { onActiveDelivery(it.id) },
                )

                DeliveryTab.Profile -> DeliveryProfileScreen(
                    onBack = { currentTab = DeliveryTab.Home },
                    onSignedOut = onSignOut,
                )
            }
        }
    }
}

@Composable
private fun SharedBottomBar(
    currentTab: DeliveryTab,
    onTabSelected: (DeliveryTab) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TabItem(
                icon = Icons.Default.Home,
                label = "Accueil",
                selected = currentTab == DeliveryTab.Home,
                onClick = { onTabSelected(DeliveryTab.Home) },
                modifier = Modifier.weight(1f),
            )
            TabItem(
                icon = Icons.Default.ListAlt,
                label = "Livraisons",
                selected = currentTab == DeliveryTab.Deliveries,
                onClick = { onTabSelected(DeliveryTab.Deliveries) },
                modifier = Modifier.weight(1f),
            )
            TabItem(
                icon = Icons.Default.Person,
                label = "Profil",
                selected = currentTab == DeliveryTab.Profile,
                onClick = { onTabSelected(DeliveryTab.Profile) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TabItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = if (selected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = tint,
            maxLines = 1,
        )
    }
}