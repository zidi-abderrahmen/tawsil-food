package com.ia.tawsilfood.delivery.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.ProfileUpdateException
import com.ia.tawsilfood.auth.ProfileUpdateFailure
import com.ia.tawsilfood.auth.SupabaseAuthRepository
import com.ia.tawsilfood.auth.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DeliveryProfileUiState {
    data object Loading : DeliveryProfileUiState
    data class Content(val profile: UserProfile) : DeliveryProfileUiState
    data class Error(val message: String) : DeliveryProfileUiState
}

/** Operational classification of a courier account, derived from the raw status. */
enum class CourierStatus { Active, Pending, Suspended, Unknown }

/**
 * Maps the raw account status to an operational [CourierStatus] so the UI can
 * frame "what this means / what I can do next" without embedding business
 * rules in the screen.
 */
fun courierStatus(raw: String?): CourierStatus = when (raw?.trim()?.uppercase()) {
    "ACTIVE", "ENABLED", "APPROVED" -> CourierStatus.Active
    "PENDING", "PENDING_APPROVAL", "INACTIVE" -> CourierStatus.Pending
    "SUSPENDED", "BANNED", "DISABLED", "BLOCKED" -> CourierStatus.Suspended
    else -> CourierStatus.Unknown
}

class DeliveryProfileViewModel(
    private val repository: SupabaseAuthRepository = SupabaseAuthRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<DeliveryProfileUiState>(DeliveryProfileUiState.Loading)
    val uiState: StateFlow<DeliveryProfileUiState> = _uiState.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _isError = MutableStateFlow(false)
    val isError: StateFlow<Boolean> = _isError.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    init {
        load()
    }

    fun load() {
        _message.value = null
        _isSaving.value = false
        _uiState.value = DeliveryProfileUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                if (!repository.isConfigured) {
                    DeliveryProfileUiState.Error(
                        "Le service n’est pas configuré. Vérifiez la configuration Supabase.",
                    )
                } else {
                    repository.restoreProfile()?.let {
                        DeliveryProfileUiState.Content(it)
                    } ?: DeliveryProfileUiState.Error(
                        "Aucune session active. Reconnectez-vous.",
                    )
                }
            } catch (_: Exception) {
                DeliveryProfileUiState.Error(
                    "Impossible de charger votre profil. Vérifiez votre connexion puis réessayez.",
                )
            }
        }
    }

    /** Re-runs the last load (used by the retry action). */
    fun retry() = load()

    fun save(nom: String, prenom: String, telephone: String) {
        if (_isSaving.value) return          // prevent double-tap
        if (nom.isBlank() || prenom.isBlank()) {
            _isError.value = true
            _message.value = "Le prénom et le nom sont obligatoires."
            return
        }
        _message.value = null
        _isSaving.value = true
        viewModelScope.launch {
            try {
                val updated = repository.updateProfile(nom, prenom, telephone)
                _isError.value = false
                _message.value = "Profil mis à jour."
                _uiState.value = DeliveryProfileUiState.Content(updated)
            } catch (error: ProfileUpdateException) {
                _isError.value = true
                _message.value = when (error.failure) {
                    ProfileUpdateFailure.DUPLICATE_PHONE ->
                        "Ce numéro de téléphone est déjà utilisé."
                    ProfileUpdateFailure.AUTH_REQUIRED ->
                        "Votre session a expiré. Reconnectez-vous."
                    ProfileUpdateFailure.NOT_FOUND ->
                        "Profil introuvable."
                    ProfileUpdateFailure.NOT_CONFIGURED ->
                        "Le service n’est pas configuré."
                    ProfileUpdateFailure.UNKNOWN ->
                        "Impossible d’enregistrer le profil. Réessayez."
                }
            } catch (_: Exception) {
                _isError.value = true
                _message.value = "Impossible d’enregistrer le profil. Réessayez."
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun signOut(onDone: () -> Unit) {
        viewModelScope.launch {
            runCatching { repository.signOut() }
            onDone()
        }
    }
}