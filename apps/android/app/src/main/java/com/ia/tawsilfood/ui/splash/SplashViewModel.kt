package com.ia.tawsilfood.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.AuthAccessDecision
import com.ia.tawsilfood.auth.SupabaseAuthRepository
import com.ia.tawsilfood.auth.UserProfile
import com.ia.tawsilfood.auth.determineAuthAccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

const val CLIENT_ROLE = "CLIENT"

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
            _uiState.value = if (!repository.isConfigured) {
                SplashUiState.ConfigurationMissing
            } else {
                readSession()
            }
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
        SplashUiState.VerificationFailed(error.message ?: "Impossible de vérifier la session.")
    }
}

private fun blockedMessage(decision: AuthAccessDecision): String = when (decision) {
    AuthAccessDecision.WRONG_ROLE -> "Ce compte n’a pas le rôle $CLIENT_ROLE requis."
    AuthAccessDecision.PENDING -> "Votre compte est en attente de validation."
    AuthAccessDecision.SUSPENDED -> "Votre compte est suspendu. Contactez un administrateur."
    AuthAccessDecision.UNKNOWN_STATUS -> "Le statut de ce compte ne permet pas l’accès."
    AuthAccessDecision.ALLOWED -> "Ce compte est autorisé."
}
