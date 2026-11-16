package com.ia.tawsilfood

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ia.tawsilfood.auth.AuthFlow
import com.ia.tawsilfood.ui.home.HomeScreen
import com.ia.tawsilfood.ui.splash.ClientSession
import com.ia.tawsilfood.ui.splash.SplashScreen
import com.ia.tawsilfood.ui.splash.SplashUiState
import com.ia.tawsilfood.ui.splash.SplashViewModel

private sealed interface ClientScreen {
    data object Start : ClientScreen
    data class Home(val session: ClientSession) : ClientScreen
    data object SignIn : ClientScreen
}

@Composable
fun ClientApp(appName: String = "TawsilFood Client") {
    val splashViewModel: SplashViewModel = viewModel()
    val splashState by splashViewModel.uiState.collectAsState()
    var screen by remember { mutableStateOf<ClientScreen>(ClientScreen.Start) }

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
        )

        ClientScreen.SignIn -> SignInScreen(
            appName = appName,
            onBack = { screen = ClientScreen.Home(ClientSession.Guest) },
        )
    }
}

@Composable
private fun SignInScreen(
    appName: String,
    onBack: () -> Unit,
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { contentPadding ->
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        ) {
            TextButton(
                onClick = onBack,
                modifier = Modifier.padding(start = 8.dp, top = 8.dp),
            ) {
                Text("← Retour")
            }
            AuthFlow(appName = appName, expectedRole = "CLIENT")
        }
    }
}
