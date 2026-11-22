package com.ia.tawsilfood.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.AuthAccessDecision
import com.ia.tawsilfood.auth.SupabaseAuthRepository
import com.ia.tawsilfood.auth.UserProfile
import com.ia.tawsilfood.auth.authAccessMessage
import com.ia.tawsilfood.auth.determineAuthAccess
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

const val CLIENT_ROLE = "CLIENT"

/** Keeps the branded splash visible for three seconds, even when verification is fast. */
private const val MINIMUM_SPLASH_MILLIS = 3_000L

sealed interface ClientSession {
    data object Guest : ClientSession
    data class Client(val profile: UserProfile) : ClientSession
}

sealed interface SplashUiState {
    data object Verifying : SplashUiState
    data object ConfigurationMissing : SplashUiState
    data class Ready(val session: ClientSession) : SplashUiState
    data class Blocked(val message: String) : SplashUiState
    data class VerificationFailed(val message: String) : SplashUiState
}

class SplashViewModel(
    private val repository: SupabaseAuthRepository = SupabaseAuthRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<SplashUiState>(SplashUiState.Verifying)
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        verifySession()
    }

    fun verifySession() {
        _uiState.value = SplashUiState.Verifying
        viewModelScope.launch {
            val startedAt = System.currentTimeMillis()
            val state = if (!repository.isConfigured) {
                SplashUiState.ConfigurationMissing
            } else {
                readSession()
            }
            awaitMinimumSplashDuration(startedAt)
            _uiState.value = state
        }
    }

    fun signOut() {
        viewModelScope.launch {
            try {
                repository.signOut()
            } catch (error: Exception) {
                // La consultation publique reste accessible même si la déconnexion échoue.
            }
            _uiState.value = SplashUiState.Ready(ClientSession.Guest)
        }
    }

    private suspend fun readSession(): SplashUiState = try {
        when (val profile = repository.restoreProfile()) {
            null -> SplashUiState.Ready(ClientSession.Guest)
            else -> {
                val decision = determineAuthAccess(profile, CLIENT_ROLE)
                if (decision == AuthAccessDecision.ALLOWED) {
                    SplashUiState.Ready(ClientSession.Client(profile))
                } else {
                    SplashUiState.Blocked(blockedMessage(decision))
                }
            }
        }
    } catch (error: Exception) {
        SplashUiState.VerificationFailed(
            "Impossible de vérifier votre session. " +
                "Vérifiez votre connexion puis réessayez.",
        )
    }

    private suspend fun awaitMinimumSplashDuration(startedAt: Long) {
        val elapsed = System.currentTimeMillis() - startedAt
        if (elapsed < MINIMUM_SPLASH_MILLIS) {
            delay(MINIMUM_SPLASH_MILLIS - elapsed)
        }
    }
}

private fun blockedMessage(decision: AuthAccessDecision): String =
    authAccessMessage(decision, CLIENT_ROLE)
