package com.ia.tawsilfood.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.AuthAccessDecision
import com.ia.tawsilfood.auth.AuthDeepLinkException
import com.ia.tawsilfood.auth.SupabaseAuthRepository
import com.ia.tawsilfood.auth.UserProfile
import com.ia.tawsilfood.auth.authAccessMessage
import com.ia.tawsilfood.auth.determineAuthAccess
import com.ia.tawsilfood.ui.splash.CLIENT_ROLE
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

sealed interface EmailVerificationUiState {
    data object Verifying : EmailVerificationUiState
    data class Success(val profile: UserProfile) : EmailVerificationUiState
    data class Failure(
        val message: String,
        val canRetry: Boolean = true,
    ) : EmailVerificationUiState
}

/**
 * Imports the Supabase session carried by the e-mail confirmation deep link and
 * resolves the resulting `public.users` profile through the normal access check.
 */
class EmailVerificationViewModel(
    private val repository: SupabaseAuthRepository = SupabaseAuthRepository(),
) : ViewModel() {

    private val _state = MutableStateFlow<EmailVerificationUiState>(
        EmailVerificationUiState.Verifying,
    )
    val state: StateFlow<EmailVerificationUiState> = _state.asStateFlow()

    private var lastUrl: String? = null

    fun verify(url: String) {
        lastUrl = url
        _state.value = EmailVerificationUiState.Verifying
        viewModelScope.launch {
            _state.value = try {
                val profile = repository.completeEmailVerification(url)
                val decision = determineAuthAccess(profile, CLIENT_ROLE)
                if (decision == AuthAccessDecision.ALLOWED) {
                    EmailVerificationUiState.Success(profile)
                } else {
                    runCatching { repository.signOut() }
                    EmailVerificationUiState.Failure(
                        message = authAccessMessage(decision, CLIENT_ROLE),
                        canRetry = false,
                    )
                }
            } catch (error: AuthDeepLinkException) {
                EmailVerificationUiState.Failure(
                    message = error.message
                        ?: "Le lien de confirmation est invalide ou a expiré.",
                    canRetry = false,
                )
            } catch (error: Exception) {
                EmailVerificationUiState.Failure(emailVerificationErrorMessage(error))
            }
        }
    }

    fun retry() {
        lastUrl?.let(::verify)
    }
}

private fun emailVerificationErrorMessage(error: Throwable): String {
    val detail = generateSequence(error) { it.cause }
        .mapNotNull { it.message }
        .joinToString(" ")
        .lowercase(Locale.ROOT)

    return when {
        "network" in detail ||
            "timeout" in detail ||
            "unable to resolve host" in detail ||
            "failed to connect" in detail ->
            "Connexion au service impossible. Vérifiez votre connexion puis réessayez."
        "no unique public profile" in detail ->
            "Votre compte est en cours de création. Réessayez dans quelques instants."
        else ->
            "La vérification de votre adresse e-mail a échoué. " +
                "Réessayez depuis l’application."
    }
}
