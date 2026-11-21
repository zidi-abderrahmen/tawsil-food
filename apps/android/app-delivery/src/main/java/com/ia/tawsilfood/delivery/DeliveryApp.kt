package com.ia.tawsilfood.delivery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ia.tawsilfood.auth.AuthFlow
import com.ia.tawsilfood.auth.OrderNotificationTarget
import com.ia.tawsilfood.auth.RegistrationFlow
import com.ia.tawsilfood.auth.UserProfile
import com.ia.tawsilfood.auth.determineAuthAccess
import com.ia.tawsilfood.auth.AuthAccessDecision
import com.ia.tawsilfood.delivery.ui.holding.DeliveryAccountViewModel
import com.ia.tawsilfood.delivery.ui.holding.PendingApprovalScreen
import com.ia.tawsilfood.delivery.ui.holding.SuspendedScreen
import com.ia.tawsilfood.delivery.ui.home.DeliveryHomeScreen
import com.ia.tawsilfood.delivery.ui.home.DeliveryHomeViewModel
import com.ia.tawsilfood.delivery.ui.active.ActiveDeliveryScreen
import com.ia.tawsilfood.delivery.ui.orders.DeliveryOrderDetailScreen
import com.ia.tawsilfood.delivery.ui.orders.MyDeliveriesScreen
import com.ia.tawsilfood.delivery.ui.profile.DeliveryProfileScreen
import com.ia.tawsilfood.delivery.ui.splash.DeliverySplashDestination
import com.ia.tawsilfood.delivery.ui.splash.DeliverySplashScreen
import com.ia.tawsilfood.delivery.ui.splash.DeliverySplashUiState
import com.ia.tawsilfood.delivery.ui.splash.DeliverySplashViewModel

object DeliveryRoute {
    const val Splash = "splash"
    const val Login = "login"
    const val Registration = "registration"
    const val PendingApproval = "pending_approval"
    const val Suspended = "suspended"
    const val Home = "home"
    const val OrderDetail = "order_detail/{orderId}"
    const val MyDeliveries = "my_deliveries"
    const val ActiveDelivery = "active_delivery/{orderId}"
    const val Profile = "profile"
}

@Composable
fun DeliveryApp(
    splashViewModel: DeliverySplashViewModel = viewModel(),
    notificationTarget: OrderNotificationTarget? = null,
    onNotificationHandled: () -> Unit = {},
) {
    val navController = rememberNavController()
    val splashState by splashViewModel.uiState.collectAsState()
    var currentProfile by remember { mutableStateOf<UserProfile?>(null) }
    var pendingTarget by remember { mutableStateOf<OrderNotificationTarget?>(null) }
    val homeViewModel: DeliveryHomeViewModel = viewModel()

    LaunchedEffect(notificationTarget) {
        val target = notificationTarget ?: return@LaunchedEffect
        pendingTarget = target
        onNotificationHandled()
    }

    // A tapped notification is opened only once an active delivery profile is
    // known; pending, suspended and signed-out accounts keep their normal route.
    LaunchedEffect(pendingTarget, currentProfile) {
        val target = pendingTarget ?: return@LaunchedEffect
        val profile = currentProfile ?: return@LaunchedEffect
        if (determineAuthAccess(profile, "DELIVERY") != AuthAccessDecision.ALLOWED) {
            pendingTarget = null
            return@LaunchedEffect
        }
        pendingTarget = null
        val route = if (target.isAvailableOrder) {
            "order_detail/${target.orderId}"
        } else {
            "active_delivery/${target.orderId}"
        }
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = DeliveryRoute.Splash,
    ) {
        composable(DeliveryRoute.Splash) {
            LaunchedEffect(splashState) {
                when (val state = splashState) {
                    is DeliverySplashUiState.NavigateTo -> {
                        val destination = when (state.destination) {
                            DeliverySplashDestination.Login -> {
                                currentProfile = null
                                DeliveryRoute.Login
                            }
                            is DeliverySplashDestination.Active -> {
                                currentProfile = state.destination.profile
                                DeliveryRoute.Home
                            }
                            is DeliverySplashDestination.Pending -> {
                                currentProfile = state.destination.profile
                                DeliveryRoute.PendingApproval
                            }
                            is DeliverySplashDestination.Suspended -> {
                                currentProfile = state.destination.profile
                                DeliveryRoute.Suspended
                            }
                        }
                        navController.navigate(destination) {
                            popUpTo(DeliveryRoute.Splash) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                    else -> Unit
                }
            }

            DeliverySplashScreen(
                state = splashState,
                onRetry = { splashViewModel.verifySession() },
                onSignOut = { splashViewModel.signOut() },
            )
        }

        // L-02 (Connexion)
        composable(DeliveryRoute.Login) {
            AuthFlow(
                appName = "TawsilFood Livreur",
                expectedRole = "DELIVERY",
                onAuthenticated = { profile: UserProfile ->
                    currentProfile = profile
                    navController.navigate(DeliveryRoute.Home) {
                        popUpTo(DeliveryRoute.Login) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onPending = { profile: UserProfile ->
                    currentProfile = profile
                    navController.navigate(DeliveryRoute.PendingApproval) {
                        popUpTo(DeliveryRoute.Login) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onSuspended = { profile: UserProfile ->
                    currentProfile = profile
                    navController.navigate(DeliveryRoute.Suspended) {
                        popUpTo(DeliveryRoute.Login) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onBanned = {
                    currentProfile = null
                    navController.navigate(DeliveryRoute.Suspended) {
                        popUpTo(DeliveryRoute.Login) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onRegister = { navController.navigate(DeliveryRoute.Registration) },
            )
        }

        // L-03 (Inscription)
        composable(DeliveryRoute.Registration) {
            RegistrationFlow(
                appName = "TawsilFood Livreur",
                expectedRole = "DELIVERY",
                onBack = { navController.popBackStack() },
                onRegistered = { profile: UserProfile ->
                    currentProfile = profile
                    val destination = when (determineAuthAccess(profile, "DELIVERY")) {
                        AuthAccessDecision.ALLOWED -> DeliveryRoute.Home
                        AuthAccessDecision.PENDING -> DeliveryRoute.PendingApproval
                        AuthAccessDecision.SUSPENDED -> DeliveryRoute.Suspended
                        else -> DeliveryRoute.Login
                    }
                    navController.navigate(destination) {
                        popUpTo(DeliveryRoute.Registration) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        // L-07 (Mes livraisons)
        composable(DeliveryRoute.MyDeliveries) {
            MyDeliveriesScreen(
                onBack = { navController.popBackStack() },
                onOrderClick = { order ->
                    navController.navigate("active_delivery/${order.id}")
                },
            )
        }

        // L-08 (Livraison en cours)
        composable(
            route = DeliveryRoute.ActiveDelivery,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId").orEmpty()
            ActiveDeliveryScreen(
                orderId = orderId,
                onBack = { navController.popBackStack() },
            )
        }

        // L-09 (Profil)
        composable(DeliveryRoute.Profile) {
            DeliveryProfileScreen(
                onBack = { navController.popBackStack() },
                onSignedOut = {
                    currentProfile = null
                    homeViewModel.load()
                    navController.navigate(DeliveryRoute.Login) {
                        popUpTo(DeliveryRoute.Profile) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        // L-04 (Compte en attente de validation)
        composable(DeliveryRoute.PendingApproval) {
            val accountViewModel: DeliveryAccountViewModel = viewModel()
            PendingApprovalScreen(
                profile = currentProfile,
                onSignOut = {
                    accountViewModel.signOut {
                        currentProfile = null
                        navController.navigate(DeliveryRoute.Login) {
                            popUpTo(DeliveryRoute.PendingApproval) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
            )
        }

        // L-04 (Compte suspendu)
        composable(DeliveryRoute.Suspended) {
            val accountViewModel: DeliveryAccountViewModel = viewModel()
            SuspendedScreen(
                profile = currentProfile,
                onSignOut = {
                    accountViewModel.signOut {
                        currentProfile = null
                        navController.navigate(DeliveryRoute.Login) {
                            popUpTo(DeliveryRoute.Suspended) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
            )
        }

        // L-05 (Commandes disponibles / Espace Livreur actif)
        composable(DeliveryRoute.Home) {
            val accountViewModel: DeliveryAccountViewModel = viewModel()
            DeliveryHomeScreen(
                onSignOut = {
                    accountViewModel.signOut {
                        currentProfile = null
                        navController.navigate(DeliveryRoute.Login) {
                            popUpTo(DeliveryRoute.Home) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                onOrderClick = { order ->
                    navController.navigate("order_detail/${order.id}")
                },
                onMyDeliveries = { navController.navigate(DeliveryRoute.MyDeliveries) },
                onProfile = { navController.navigate(DeliveryRoute.Profile) },
                viewModel = homeViewModel,
            )
        }

        // L-06 (Détail d'une commande disponible)
        composable(
            route = DeliveryRoute.OrderDetail,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId").orEmpty()
            DeliveryOrderDetailScreen(
                orderId = orderId,
                onBack = { navController.popBackStack() },
                onAccepted = {
                homeViewModel.load()
                navController.popBackStack()
            },
            )
        }
    }
}

@Composable
private fun DeliveryPlaceholderScreen(
    title: String,
    subtitle: String,
    user: UserProfile? = null,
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
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )
            if (user != null) {
                Text(
                    text = "${user.prenom} ${user.nom} (${user.role} - ${user.status})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
        }
    }
}
