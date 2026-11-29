package com.ia.tawsilfood.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.Address
import com.ia.tawsilfood.auth.AddressDeleteException
import com.ia.tawsilfood.auth.AddressDeleteFailure
import com.ia.tawsilfood.auth.AddressRepository
import com.ia.tawsilfood.auth.OrderRepository
import com.ia.tawsilfood.auth.OrderSummary
import com.ia.tawsilfood.auth.ProfileUpdateException
import com.ia.tawsilfood.auth.ProfileUpdateFailure
import com.ia.tawsilfood.auth.SupabaseAuthRepository
import com.ia.tawsilfood.auth.UserProfile
import com.ia.tawsilfood.auth.normalizePhone
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Lifecycle of the saved-address list. */
sealed interface AddressListState {
    data object Loading : AddressListState
    data class Content(val addresses: List<Address>) : AddressListState
    data class Failure(val message: String) : AddressListState
}

/**
 * Real activity snapshot derived only from the caller's existing orders
 * (`OrderRepository.listMine`). No loyalty, points, coupons, or cuisine
 * figures are invented here — those features do not exist in the platform.
 */
sealed interface ActivityState {
    data object Loading : ActivityState
    data class Content(
        val orderCount: Int,
        val totalSpent: Double,
        val latest: OrderSummary?,
    ) : ActivityState
    data class Failure(val message: String) : ActivityState
}

/**
 * Top-level shortcuts. Kept as a public enum because `ClientApp` imports it for
 * the `onQuickAction` callback; the entries are part of the stable public
 * surface and must not be removed.
 */
enum class QuickActionType {
    REORDER,
    ADDRESSES,
    COUPONS,
    FAVORITES,
    PAYMENTS,
    NOTIFICATIONS,
}

/**
 * Single immutable state for the account screen.
 *
 * The screen surfaces only real platform features: editable identity, saved
 * addresses, order history / latest order, and sign-out.
 */
data class ProfileUiState(
    val prenom: String = "",
    val nom: String = "",
    val telephone: String = "",
    val email: String = "",
    val isSaving: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null,
    val savedProfile: UserProfile? = null,
    val addresses: AddressListState = AddressListState.Loading,
    val addressPendingDeletion: Address? = null,
    val deletingAddressId: String? = null,
    val addressErrorMessage: String? = null,
    val activity: ActivityState = ActivityState.Loading,
)

/**
 * Account ViewModel.
 *
 * Responsibilities stay split by data source:
 * - profile reads/writes via [SupabaseAuthRepository.updateProfile]
 *   (nom, prenom, telephone only; e-mail is read-only);
 * - addresses via [AddressRepository] (owner-scoped by RLS);
 * - the activity snapshot via [OrderRepository.listMine] (real orders only).
 */
class ProfileViewModel(
    private val authRepository: SupabaseAuthRepository = SupabaseAuthRepository(),
    private val addressRepository: AddressRepository = AddressRepository(),
    private val orderRepository: OrderRepository = OrderRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var addressJob: Job? = null
    private var activityJob: Job? = null
    private var seeded = false

    /** Seeds the form from the shared session the first time the screen opens. */
    fun initialize(profile: UserProfile) {
        if (seeded) return
        val hasData = profile.prenom.isNotBlank() ||
                profile.nom.isNotBlank() ||
                profile.email.isNotBlank() ||
                !profile.telephone.isNullOrBlank()
        if (!hasData) return
        seeded = true
        _uiState.value = _uiState.value.copy(
            prenom = profile.prenom,
            nom = profile.nom,
            telephone = profile.telephone.orEmpty(),
            email = profile.email,
        )
    }

    /** Loads the real activity snapshot (order count, total spent, latest order). */
    fun loadActivity() {
        if (activityJob?.isActive == true) return
        activityJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(activity = ActivityState.Loading)
            try {
                if (!orderRepository.isConfigured) {
                    _uiState.value = _uiState.value.copy(
                        activity = ActivityState.Failure("Configuration manquante."),
                    )
                    return@launch
                }
                val orders = orderRepository.listMine()
                _uiState.value = _uiState.value.copy(
                    activity = ActivityState.Content(
                        orderCount = orders.size,
                        totalSpent = orders.sumOf { it.totalPrice },
                        latest = orders.firstOrNull(),
                    ),
                )
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    activity = ActivityState.Failure(
                        "Impossible de charger votre activité. Réessayez.",
                    ),
                )
            }
        }
    }

    fun onPrenomChange(value: String) {
        _uiState.value = _uiState.value.copy(
            prenom = value,
            errorMessage = null,
            successMessage = null,
        )
    }

    fun onNomChange(value: String) {
        _uiState.value = _uiState.value.copy(
            nom = value,
            errorMessage = null,
            successMessage = null,
        )
    }

    fun onTelephoneChange(value: String) {
        _uiState.value = _uiState.value.copy(
            telephone = value,
            errorMessage = null,
            successMessage = null,
        )
    }

    fun consumeSavedProfile() {
        _uiState.value = _uiState.value.copy(savedProfile = null)
    }

    fun save() {
        val current = _uiState.value
        if (current.isSaving) return

        val validationError = when {
            current.prenom.isBlank() -> "Saisissez votre prénom."
            current.nom.isBlank() -> "Saisissez votre nom."
            current.telephone.isNotBlank() &&
                    normalizePhone(current.telephone).length !in 8..15 ->
                "Saisissez un numéro de téléphone valide."
            else -> null
        }
        if (validationError != null) {
            _uiState.value = current.copy(errorMessage = validationError, successMessage = null)
            return
        }

        _uiState.value = current.copy(isSaving = true, errorMessage = null, successMessage = null)
        viewModelScope.launch {
            val state = _uiState.value
            _uiState.value = try {
                if (!authRepository.isConfigured) {
                    throw ProfileUpdateException(ProfileUpdateFailure.NOT_CONFIGURED)
                }
                val updated = authRepository.updateProfile(
                    nom = state.nom,
                    prenom = state.prenom,
                    telephone = state.telephone,
                )
                state.copy(
                    prenom = updated.prenom,
                    nom = updated.nom,
                    telephone = updated.telephone.orEmpty(),
                    email = updated.email,
                    isSaving = false,
                    successMessage = "Profil mis à jour.",
                    errorMessage = null,
                    savedProfile = updated,
                )
            } catch (error: ProfileUpdateException) {
                state.copy(isSaving = false, errorMessage = profileErrorMessage(error.failure))
            } catch (_: Exception) {
                state.copy(
                    isSaving = false,
                    errorMessage = "Impossible d'enregistrer le profil. Vérifiez votre connexion et réessayez.",
                )
            }
        }
    }

    /** Loads the caller's addresses; also used when the screen resumes. */
    fun loadAddresses() {
        if (addressJob?.isActive == true) return
        addressJob = viewModelScope.launch {
            val previous = _uiState.value.addresses as? AddressListState.Content
            if (previous == null) {
                _uiState.value = _uiState.value.copy(
                    addresses = AddressListState.Loading,
                    addressErrorMessage = null,
                )
            }
            try {
                if (!addressRepository.isConfigured) {
                    _uiState.value = _uiState.value.copy(
                        addresses = previous ?: AddressListState.Failure(
                            "La configuration Supabase est manquante.",
                        ),
                        addressErrorMessage = if (previous == null) {
                            null
                        } else {
                            "La configuration Supabase est manquante."
                        },
                    )
                } else {
                    val loaded = addressRepository.listOwned()
                    _uiState.value = _uiState.value.copy(
                        addresses = AddressListState.Content(loaded),
                        addressErrorMessage = null,
                    )
                }
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    addresses = previous ?: AddressListState.Failure(
                        "Impossible de charger vos adresses. Réessayez.",
                    ),
                    addressErrorMessage = if (previous == null) {
                        null
                    } else {
                        "Impossible d'actualiser vos adresses. Réessayez."
                    },
                )
            }
        }
    }

    fun requestDelete(address: Address) {
        _uiState.value = _uiState.value.copy(
            addressPendingDeletion = address,
            addressErrorMessage = null,
        )
    }

    fun cancelDelete() {
        _uiState.value = _uiState.value.copy(addressPendingDeletion = null)
    }

    fun confirmDelete() {
        val state = _uiState.value
        val address = state.addressPendingDeletion ?: return
        val addressId = address.id ?: return
        if (state.deletingAddressId != null) return

        _uiState.value = state.copy(
            addressPendingDeletion = null,
            deletingAddressId = addressId,
            addressErrorMessage = null,
        )
        viewModelScope.launch {
            val current = _uiState.value
            _uiState.value = try {
                addressRepository.delete(addressId)
                current.copy(
                    deletingAddressId = null,
                    addresses = current.withoutAddress(addressId),
                )
            } catch (error: AddressDeleteException) {
                if (error.failure == AddressDeleteFailure.NOT_FOUND) {
                    current.copy(
                        deletingAddressId = null,
                        addresses = current.withoutAddress(addressId),
                    )
                } else {
                    current.copy(
                        deletingAddressId = null,
                        addressErrorMessage = addressDeleteMessage(error.failure),
                    )
                }
            } catch (_: Exception) {
                current.copy(
                    deletingAddressId = null,
                    addressErrorMessage = "Impossible de supprimer l'adresse. Vérifiez votre connexion et réessayez.",
                )
            }
        }
    }
}

private fun ProfileUiState.withoutAddress(addressId: String): AddressListState {
    val content = addresses as? AddressListState.Content ?: return addresses
    return content.copy(addresses = content.addresses.filterNot { it.id == addressId })
}

private fun profileErrorMessage(failure: ProfileUpdateFailure): String = when (failure) {
    ProfileUpdateFailure.NOT_CONFIGURED -> "La configuration Supabase est manquante."
    ProfileUpdateFailure.AUTH_REQUIRED ->
        "Votre session a expiré. Reconnectez-vous pour modifier votre profil."
    ProfileUpdateFailure.DUPLICATE_PHONE ->
        "Ce numéro de téléphone est déjà utilisé par un autre compte."
    ProfileUpdateFailure.NOT_FOUND ->
        "Votre profil est introuvable. Reconnectez-vous pour réessayer."
    ProfileUpdateFailure.UNKNOWN ->
        "Impossible d'enregistrer le profil. Vérifiez votre connexion et réessayez."
}

private fun addressDeleteMessage(failure: AddressDeleteFailure): String = when (failure) {
    AddressDeleteFailure.NOT_CONFIGURED -> "La configuration Supabase est manquante."
    AddressDeleteFailure.AUTH_REQUIRED ->
        "Votre session a expiré. Reconnectez-vous pour gérer vos adresses."
    AddressDeleteFailure.IN_USE ->
        "Cette adresse est liée à une commande et ne peut pas être supprimée."
    AddressDeleteFailure.NOT_FOUND ->
        "Cette adresse n'existe déjà plus. La liste a été actualisée."
    AddressDeleteFailure.UNKNOWN ->
        "Impossible de supprimer l'adresse. Vérifiez votre connexion et réessayez."
}