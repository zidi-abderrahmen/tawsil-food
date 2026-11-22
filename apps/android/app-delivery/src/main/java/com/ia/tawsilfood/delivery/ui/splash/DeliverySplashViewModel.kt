package com.ia.tawsilfood.delivery.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.AuthAccessDecision
import com.ia.tawsilfood.auth.SupabaseAuthRepository
import com.ia.tawsilfood.auth.UserProfile
import com.ia.tawsilfood.auth.authAccessMessage
import com.ia.tawsilfood.auth.determineAuthAccess
import com.ia.tawsilfood.auth.isAuthBanned
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

const val DELIVERY_ROLE = "DELIVERY"

/** Keeps the branded splash visible for three seconds, even when verification is fast. */
private const val MINIMUM_SPLASH_MILLIS = 3_000L

/**
 * Redirection targets after session and account status evaluation.
 */
sealed interface DeliverySplashDestination {
    /** No session exists; redirect to login (L-02). */
    data object Login : DeliverySplashDestination

    /** Authenticated DELIVERY partner in ACTIVE status (L-05). */
    data class Active(val profile: UserProfile) : DeliverySplashDestination

    /** Authenticated DELIVERY partner waiting for admin validation (L-04). */
    data class Pending(val profile: UserProfile) : DeliverySplashDestination

    /** Authenticated DELIVERY partner whose account is suspended (L-04). */
    data class Suspended(val profile: UserProfile? = null) : DeliverySplashDestination
}

sealed interface DeliverySplashUiState {
    data object Verifying : DeliverySplashUiState
    data object ConfigurationMissing : DeliverySplashUiState
    data class Blocked(val message: String) : DeliverySplashUiState
    data class VerificationFailed(val message: String) : DeliverySplashUiState
    data class NavigateTo(val destination: DeliverySplashDestination) : DeliverySplashUiState
}

class DeliverySplashViewModel(
    private val repository: SupabaseAuthRepository = SupabaseAuthRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<DeliverySplashUiState>(DeliverySplashUiState.Verifying)
    val uiState: StateFlow<DeliverySplashUiState> = _uiState.asStateFlow()

    init {
        verifySession()
    }

    fun verifySession() {
        _uiState.value = DeliverySplashUiState.Verifying
        viewModelScope.launch {
            val startedAt = System.currentTimeMillis()
            val state = if (!repository.isConfigured) {
                DeliverySplashUiState.ConfigurationMissing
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
                // Ignore failure during local session clearing
            }
            _uiState.value = DeliverySplashUiState.NavigateTo(DeliverySplashDestination.Login)
        }
    }

    private suspend fun readSession(): DeliverySplashUiState = try {
        when (val profile = repository.restoreProfile()) {
            null -> DeliverySplashUiState.NavigateTo(DeliverySplashDestination.Login)
            else -> {
                when (val decision = determineAuthAccess(profile, DELIVERY_ROLE)) {
                    AuthAccessDecision.ALLOWED ->
                        DeliverySplashUiState.NavigateTo(DeliverySplashDestination.Active(profile))

                    AuthAccessDecision.PENDING ->
                        DeliverySplashUiState.NavigateTo(DeliverySplashDestination.Pending(profile))

                    AuthAccessDecision.SUSPENDED ->
                        DeliverySplashUiState.NavigateTo(DeliverySplashDestination.Suspended(profile))

                    AuthAccessDecision.WRONG_ROLE ->
                        DeliverySplashUiState.Blocked(authAccessMessage(decision, DELIVERY_ROLE))

                    AuthAccessDecision.UNKNOWN_STATUS ->
                        DeliverySplashUiState.Blocked(authAccessMessage(decision, DELIVERY_ROLE))
                }
            }
        }
    } catch (error: Exception) {
        if (isAuthBanned(error)) {
            runCatching { repository.signOut() }
            DeliverySplashUiState.NavigateTo(DeliverySplashDestination.Suspended())
        } else {
            DeliverySplashUiState.VerificationFailed(
                "Impossible de vérifier votre session. " +
                    "Vérifiez votre connexion puis réessayez.",
            )
        }
    }

    private suspend fun awaitMinimumSplashDuration(startedAt: Long) {
        val elapsed = System.currentTimeMillis() - startedAt
        if (elapsed < MINIMUM_SPLASH_MILLIS) {
            delay(MINIMUM_SPLASH_MILLIS - elapsed)
        }
    }
}
