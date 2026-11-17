package com.ia.tawsilfood

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ia.tawsilfood.auth.AuthFlow
import com.ia.tawsilfood.ui.home.HomeScreen
import com.ia.tawsilfood.ui.restaurant.RestaurantDetailScreen
import com.ia.tawsilfood.ui.splash.ClientSession
import com.ia.tawsilfood.ui.splash.SplashScreen
import com.ia.tawsilfood.ui.splash.SplashUiState
import com.ia.tawsilfood.ui.splash.SplashViewModel

/** Client application destinations, hosted by Jetpack Navigation Compose. */
private object ClientRoute {
    const val Start = "start"
    const val Home = "home"
    const val SignIn = "signin"

    const val RestaurantIdArg = "restaurantId"
    const val Detail = "detail/{$RestaurantIdArg}"

    fun detail(restaurantId: String): String = "detail/${Uri.encode(restaurantId)}"
}

@Composable
fun ClientApp(appName: String = "TawsilFood Client") {
    val splashViewModel: SplashViewModel = viewModel()
    val splashState by splashViewModel.uiState.collectAsState()
    val navController = rememberNavController()

    // The session is shared state, not a navigation argument, so every destination
    // reads the same identity and signing out never lingers on a stale screen state.
    var session by remember { mutableStateOf<ClientSession>(ClientSession.Guest) }

    fun navigateHomeIfOnStart() {
        if (navController.currentDestination?.route != ClientRoute.Start) return
        navController.navigate(ClientRoute.Home) {
            popUpTo(ClientRoute.Start) { inclusive = true }
            launchSingleTop = true
        }
    }

    LaunchedEffect(splashState) {
        val state = splashState
        if (state is SplashUiState.Ready) {
            session = state.session
            navigateHomeIfOnStart()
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
            )
        }

        composable(ClientRoute.SignIn) {
            AuthFlow(
                appName = appName,
                expectedRole = "CLIENT",
                onBack = { navController.popBackStack() },
            )
        }
    }
}
