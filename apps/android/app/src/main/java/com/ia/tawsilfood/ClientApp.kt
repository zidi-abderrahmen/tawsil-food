package com.ia.tawsilfood

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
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
import com.ia.tawsilfood.ui.auth.EmailVerificationScreen
import com.ia.tawsilfood.ui.auth.EmailVerificationUiState
import com.ia.tawsilfood.ui.auth.EmailVerificationViewModel
import com.ia.tawsilfood.ui.address.AddressScreen
import com.ia.tawsilfood.ui.cart.ClientCart
import com.ia.tawsilfood.ui.cart.CartStorage
import com.ia.tawsilfood.ui.cart.CartScreen
import com.ia.tawsilfood.ui.checkout.CheckoutScreen
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import com.ia.tawsilfood.ui.home.ClientBottomBar
import com.ia.tawsilfood.ui.home.HomeScreen
import com.ia.tawsilfood.ui.orders.OrderDetailScreen
import com.ia.tawsilfood.ui.orders.OrdersScreen
import com.ia.tawsilfood.ui.profile.ProfileScreen
import com.ia.tawsilfood.ui.restaurant.RestaurantDetailScreen
import com.ia.tawsilfood.ui.splash.ClientSession
import com.ia.tawsilfood.ui.splash.SplashScreen
import com.ia.tawsilfood.ui.splash.SplashUiState
import com.ia.tawsilfood.ui.splash.SplashViewModel

/** Client application destinations, hosted by Jetpack Navigation Compose. */
private object ClientRoute {
    const val Start = "start"
    const val Home = "home"
    const val Cart = "cart"
    const val Address = "address"
    const val Checkout = "checkout"
    const val Orders = "orders"
    const val Profile = "profile"
    const val SignIn = "signin"
    const val Register = "register"
    const val EmailVerification = "email-verification"

    const val RestaurantIdArg = "restaurantId"
    const val Detail = "detail/{$RestaurantIdArg}"

    const val OrderIdArg = "orderId"
    const val OrderDetail = "orders/{$OrderIdArg}"

    fun detail(restaurantId: String): String = "detail/${Uri.encode(restaurantId)}"

    fun orderDetail(orderId: String): String = "orders/${Uri.encode(orderId)}"
}

@Composable
fun ClientApp(
    appName: String = "TawsilFood Client",
    authDeepLink: Uri? = null,
    onAuthDeepLinkHandled: () -> Unit = {},
    notificationTarget: OrderNotificationTarget? = null,
    onNotificationHandled: () -> Unit = {},
) {
    val splashViewModel: SplashViewModel = viewModel()
    val splashState by splashViewModel.uiState.collectAsState()
    val verificationViewModel: EmailVerificationViewModel = viewModel()
    val verificationState by verificationViewModel.state.collectAsState()
    val navController = rememberNavController()
    val context = LocalContext.current
    val cartStorage = remember(context) { CartStorage(context) }
    var cart by remember(context) {
        mutableStateOf(cartStorage.load())
    }
    fun updateCart(nextCart: ClientCart) {
        cart = nextCart
        cartStorage.save(nextCart)
    }

    // The session is shared state, not a navigation argument, so every destination
    // reads the same identity and signing out never lingers on a stale screen state.
    var session by remember { mutableStateOf<ClientSession>(ClientSession.Guest) }

    // Once a confirmation deep link is being processed, the splash must not
    // overwrite the restored session or navigate away from the verification screen.
    var emailVerificationStarted by remember { mutableStateOf(false) }

    // A notification tap is held until the restored session is known, so the
    // order detail is only opened for an authenticated client.
    var pendingOrderId by remember { mutableStateOf<String?>(null) }

    fun navigateHomeIfOnStart() {
        if (navController.currentDestination?.route != ClientRoute.Start) return
        navController.navigate(ClientRoute.Home) {
            popUpTo(ClientRoute.Start) { inclusive = true }
            launchSingleTop = true
        }
    }

    LaunchedEffect(authDeepLink) {
        val link = authDeepLink ?: return@LaunchedEffect
        emailVerificationStarted = true
        navController.navigate(ClientRoute.EmailVerification) {
            launchSingleTop = true
        }
        verificationViewModel.verify(link.toString())
        onAuthDeepLinkHandled()
    }

    LaunchedEffect(verificationState) {
        val state = verificationState
        if (state is EmailVerificationUiState.Success) {
            session = ClientSession.Client(state.profile)
            if (navController.currentDestination?.route == ClientRoute.EmailVerification) {
                navController.popBackStack(ClientRoute.EmailVerification, inclusive = true)
                if (navController.currentDestination?.route != ClientRoute.Home) {
                    navController.navigate(ClientRoute.Home) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    LaunchedEffect(splashState) {
        if (emailVerificationStarted) return@LaunchedEffect
        val state = splashState
        if (state is SplashUiState.Ready) {
            session = state.session
            navigateHomeIfOnStart()
        }
    }

    LaunchedEffect(notificationTarget) {
        val target = notificationTarget ?: return@LaunchedEffect
        pendingOrderId = target.orderId
        onNotificationHandled()
    }

    LaunchedEffect(pendingOrderId, splashState) {
        val orderId = pendingOrderId ?: return@LaunchedEffect
        val ready = splashState as? SplashUiState.Ready ?: return@LaunchedEffect
        pendingOrderId = null
        if (ready.session is ClientSession.Client) {
            navController.navigate(ClientRoute.orderDetail(orderId)) {
                launchSingleTop = true
            }
        } else {
            // UX only: order reads stay protected by RLS.
            navController.navigate(ClientRoute.SignIn) {
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = ClientRoute.Start,
    ) {
        composable(ClientRoute.Start) {
            SplashScreen(
                state = splashState,
                onRetry = splashViewModel::verifySession,
                onSignOut = splashViewModel::signOut,
                onContinueAsGuest = {
                    session = ClientSession.Guest
                    navigateHomeIfOnStart()
                },
            )
        }

        composable(ClientRoute.Home) {
            HomeScreen(
                session = session,
                onSignIn = { navController.navigate(ClientRoute.SignIn) },
                onSignOut = {
                    session = ClientSession.Guest
                    splashViewModel.signOut()
                },
                cartItemCount = cart.itemCount,
                onCartClick = { navController.navigate(ClientRoute.Cart) },
                onOrdersClick = {
                    if (session is ClientSession.Client) {
                        navController.navigate(ClientRoute.Orders)
                    } else {
                        navController.navigate(ClientRoute.SignIn)
                    }
                },
                onProfileClick = {
                    if (session is ClientSession.Client) {
                        navController.navigate(ClientRoute.Profile)
                    } else {
                        navController.navigate(ClientRoute.SignIn)
                    }
                },
                onRestaurantClick = { restaurant ->
                    navController.navigate(ClientRoute.detail(restaurant.id))
                },
            )
        }

        composable(
            route = ClientRoute.Detail,
            arguments = listOf(
                navArgument(ClientRoute.RestaurantIdArg) { type = NavType.StringType },
            ),
        ) { entry ->
            RestaurantDetailScreen(
                restaurantId = entry.arguments
                    ?.getString(ClientRoute.RestaurantIdArg)
                    .orEmpty(),
                onBack = { navController.popBackStack() },
                onAddToCart = { restaurant, dish, quantity ->
                    updateCart(cart.add(
                        restaurantId = restaurant.id,
                        restaurantName = restaurant.nom,
                        restaurantDeliveryFee = restaurant.deliveryFee,
                        dish = dish,
                        quantity = quantity,
                    ))
                },
            )
        }

        composable(ClientRoute.Cart) {
            Scaffold(bottomBar = {
                ClientBottomBar(
                    selectedTab = 2,
                    cartItemCount = cart.itemCount,
                    onHomeClick = { navController.navigate(ClientRoute.Home) { launchSingleTop = true } },
                    onOrdersClick = { navController.navigate(ClientRoute.Orders) { launchSingleTop = true } },
                    onCartClick = {},
                    onProfileClick = { navController.navigate(ClientRoute.Profile) { launchSingleTop = true } },
                )
            }) { padding ->
                androidx.compose.foundation.layout.Box(Modifier.padding(padding)) {
                    CartScreen(
                        cart = cart,
                        onBack = { navController.popBackStack() },
                        onUpdateQuantity = { restaurantId, dishId, quantity ->
                            updateCart(cart.updateQuantity(restaurantId, dishId, quantity))
                        },
                        onRemove = { restaurantId, dishId ->
                            updateCart(cart.remove(restaurantId, dishId))
                        },
                        onOrder = {
                            if (session is ClientSession.Guest) {
                                navController.navigate(ClientRoute.SignIn)
                            } else {
                                navController.navigate(ClientRoute.Checkout)
                            }
                        },
                    )
                }
            }
        }

        composable(ClientRoute.Checkout) {
            CheckoutScreen(
                cart = cart,
                onBack = { navController.popBackStack() },
                onAddAddress = { navController.navigate(ClientRoute.Address) },
                onOrderPlaced = { updateCart(ClientCart()) },
                onBackHome = {
                    navController.navigate(ClientRoute.Home) {
                        popUpTo(ClientRoute.Home) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(ClientRoute.Address) {
            AddressScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }

        composable(ClientRoute.Orders) {
            if (session is ClientSession.Client) {
                Scaffold(bottomBar = {
                    ClientBottomBar(
                        selectedTab = 1,
                        cartItemCount = cart.itemCount,
                        onHomeClick = { navController.navigate(ClientRoute.Home) { launchSingleTop = true } },
                        onOrdersClick = {},
                        onCartClick = { navController.navigate(ClientRoute.Cart) { launchSingleTop = true } },
                        onProfileClick = { navController.navigate(ClientRoute.Profile) { launchSingleTop = true } },
                    )
                }) { padding ->
                    androidx.compose.foundation.layout.Box(Modifier.padding(padding)) {
                        OrdersScreen(
                            onBack = { navController.popBackStack() },
                            onOrderClick = { orderId ->
                                navController.navigate(ClientRoute.orderDetail(orderId))
                            },
                        )
                    }
                }
            } else {
                // The guard is UX only: order reads stay protected by RLS.
                LaunchedEffect(Unit) {
                    navController.navigate(ClientRoute.SignIn) {
                        popUpTo(ClientRoute.Orders) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }

        composable(
            route = ClientRoute.OrderDetail,
            arguments = listOf(
                navArgument(ClientRoute.OrderIdArg) { type = NavType.StringType },
            ),
        ) { entry ->
            if (session is ClientSession.Client) {
                OrderDetailScreen(
                    orderId = entry.arguments
                        ?.getString(ClientRoute.OrderIdArg)
                        .orEmpty(),
                    onBack = { navController.popBackStack() },
                )
            } else {
                // The guard is UX only: the detail and the cancel RPC stay
                // protected by RLS and `cancel_order` authorization.
                LaunchedEffect(Unit) {
                    navController.navigate(ClientRoute.SignIn) {
                        popUpTo(ClientRoute.OrderDetail) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }

        composable(ClientRoute.Profile) {
            val current = session
            if (current is ClientSession.Client) {
                Scaffold(bottomBar = {
                    ClientBottomBar(
                        selectedTab = 3,
                        cartItemCount = cart.itemCount,
                        onHomeClick = { navController.navigate(ClientRoute.Home) { launchSingleTop = true } },
                        onOrdersClick = { navController.navigate(ClientRoute.Orders) { launchSingleTop = true } },
                        onCartClick = { navController.navigate(ClientRoute.Cart) { launchSingleTop = true } },
                        onProfileClick = {},
                    )
                }) { padding ->
                    androidx.compose.foundation.layout.Box(Modifier.padding(padding)) {
                        ProfileScreen(
                            profile = current.profile,
                            onBack = { navController.popBackStack() },
                            onProfileUpdated = { updated ->
                                session = ClientSession.Client(updated)
                            },
                            onAddAddress = { navController.navigate(ClientRoute.Address) },
                            onSignOut = {
                                session = ClientSession.Guest
                                splashViewModel.signOut()
                                navController.navigate(ClientRoute.Home) {
                                    popUpTo(ClientRoute.Home) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onReorder = { orderId ->
                                navController.navigate(ClientRoute.orderDetail(orderId))
                            },
                            onViewAllOrders = { navController.navigate(ClientRoute.Orders) },
                            onViewAllAddresses = { navController.navigate(ClientRoute.Address) },
                        )
                    }
                }
            } else {
                // The guard is UX only: profile and address writes stay
                // protected by the users/address RLS policies.
                LaunchedEffect(Unit) {
                    navController.navigate(ClientRoute.SignIn) {
                        popUpTo(ClientRoute.Profile) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }

        composable(ClientRoute.SignIn) {
            AuthFlow(
                appName = appName,
                expectedRole = "CLIENT",
                onBack = { navController.popBackStack() },
                onAuthenticated = { profile: UserProfile ->
                    session = ClientSession.Client(profile)
                    navController.popBackStack()
                },
                onRegister = { navController.navigate(ClientRoute.Register) },
            )
        }

        composable(ClientRoute.Register) {
            RegistrationFlow(
                appName = appName,
                expectedRole = "CLIENT",
                onBack = { navController.popBackStack() },
                onRegistered = { profile ->
                    session = ClientSession.Client(profile)
                    navController.navigate(ClientRoute.Home) {
                        popUpTo(ClientRoute.SignIn) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(ClientRoute.EmailVerification) {
            EmailVerificationScreen(
                state = verificationState,
                onRetry = verificationViewModel::retry,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
