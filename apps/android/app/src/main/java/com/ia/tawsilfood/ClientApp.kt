package com.ia.tawsilfood

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ia.tawsilfood.auth.AuthFlow
import com.ia.tawsilfood.auth.Restaurant
import com.ia.tawsilfood.ui.cart.ClientCart
import com.ia.tawsilfood.ui.cart.CartScreen
import com.ia.tawsilfood.ui.home.HomeScreen
import com.ia.tawsilfood.ui.restaurant.RestaurantDetailScreen
import com.ia.tawsilfood.ui.splash.ClientSession
import com.ia.tawsilfood.ui.splash.SplashScreen
import com.ia.tawsilfood.ui.splash.SplashUiState
import com.ia.tawsilfood.ui.splash.SplashViewModel

private sealed interface ClientScreen {
    data object Start : ClientScreen
    data class Home(val session: ClientSession) : ClientScreen
    data class Detail(val session: ClientSession, val restaurant: Restaurant) : ClientScreen
    data class Cart(val session: ClientSession) : ClientScreen
    data object SignIn : ClientScreen
}

@Composable
fun ClientApp(appName: String = "TawsilFood Client") {
    val splashViewModel: SplashViewModel = viewModel()
    val splashState by splashViewModel.uiState.collectAsState()
    var screen by remember { mutableStateOf<ClientScreen>(ClientScreen.Start) }
    var cart by remember { mutableStateOf(ClientCart()) }

    LaunchedEffect(splashState) {
        val state = splashState
        if (screen is ClientScreen.Start && state is SplashUiState.Ready) {
            screen = ClientScreen.Home(state.session)
        }
    }

    when (val current = screen) {
        ClientScreen.Start -> SplashScreen(
            state = splashState,
            onRetry = splashViewModel::verifySession,
            onSignOut = splashViewModel::signOut,
            onContinueAsGuest = { screen = ClientScreen.Home(ClientSession.Guest) },
        )

        is ClientScreen.Home -> HomeScreen(
            session = current.session,
            onSignIn = { screen = ClientScreen.SignIn },
            onSignOut = {
                screen = ClientScreen.Home(ClientSession.Guest)
                splashViewModel.signOut()
            },
            onRestaurantClick = { restaurant ->
                screen = ClientScreen.Detail(current.session, restaurant)
            },
            cartItemCount = cart.itemCount,
            onCartClick = { screen = ClientScreen.Cart(current.session) },
        )

        is ClientScreen.Detail -> RestaurantDetailScreen(
            restaurant = current.restaurant,
            onBack = { screen = ClientScreen.Home(current.session) },
            onAddToCart = { dish, quantity ->
                cart = cart.add(
                    restaurantId = current.restaurant.id,
                    restaurantName = current.restaurant.nom,
                    restaurantDeliveryFee = current.restaurant.deliveryFee,
                    dish = dish,
                    quantity = quantity,
                )
            },
        )

        is ClientScreen.Cart -> CartScreen(
            cart = cart,
            onBack = { screen = ClientScreen.Home(current.session) },
            onUpdateQuantity = { restaurantId, dishId, quantity ->
                cart = cart.updateQuantity(restaurantId, dishId, quantity)
            },
            onRemove = { restaurantId, dishId ->
                cart = cart.remove(restaurantId, dishId)
            },
            onOrder = {
                if (current.session is ClientSession.Guest) {
                    screen = ClientScreen.SignIn
                }
            },
        )

        ClientScreen.SignIn -> AuthFlow(
            appName = appName,
            expectedRole = "CLIENT",
            onBack = { screen = ClientScreen.Home(ClientSession.Guest) },
        )
    }
}
