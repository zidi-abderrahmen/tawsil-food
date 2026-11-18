package com.ia.tawsilfood.ui.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.AddressRepository
import com.ia.tawsilfood.auth.OrderLine
import com.ia.tawsilfood.auth.OrderRepository
import com.ia.tawsilfood.auth.SavedAddress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CheckoutUiState(
    val addresses: List<SavedAddress> = emptyList(),
    val selectedAddressId: String? = null,
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val succeeded: Boolean = false,
    val errorMessage: String? = null,
)

class CheckoutViewModel(
    private val addressRepository: AddressRepository = AddressRepository(),
    private val orderRepository: OrderRepository = OrderRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    init {
        loadAddresses()
    }

    fun loadAddresses() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            _uiState.value = try {
                val addresses = addressRepository.listOwned()
                val selected = _uiState.value.selectedAddressId
                    ?.takeIf { id -> addresses.any { it.id == id } }
                    ?: addresses.firstOrNull()?.id
                _uiState.value.copy(
                    addresses = addresses,
                    selectedAddressId = selected,
                    isLoading = false,
                )
            } catch (_: Exception) {
                _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Impossible de charger vos adresses. Réessayez.",
                )
            }
        }
    }

    fun selectAddress(addressId: String) {
        _uiState.value = _uiState.value.copy(
            selectedAddressId = addressId,
            errorMessage = null,
        )
    }

    fun confirm(lines: List<OrderLine>) {
        val state = _uiState.value
        val addressId = state.selectedAddressId
        if (state.isSubmitting || state.succeeded) return
        if (addressId == null) {
            _uiState.value = state.copy(
                errorMessage = "Veuillez choisir une adresse de livraison.",
            )
            return
        }
        if (lines.isEmpty()) {
            _uiState.value = state.copy(errorMessage = "Votre panier est vide.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSubmitting = true,
                errorMessage = null,
            )
            val orderError = try {
                orderRepository.createOrders(addressId, lines)
                null
            } catch (error: Exception) {
                error
            }
            _uiState.value = if (orderError == null) {
                _uiState.value.copy(isSubmitting = false, succeeded = true)
            } else {
                _uiState.value.copy(
                    isSubmitting = false,
                    errorMessage = confirmationErrorMessage(orderError),
                )
            }
        }
    }

    private fun confirmationErrorMessage(error: Throwable?): String {
        val details = generateSequence(error) { it.cause }
            .mapNotNull { it.message }
            .joinToString(" ")

        return when {
            "PRICING_NOT_CONFIGURED" in details ->
                "Le restaurant n’a pas encore configuré ses frais de livraison et sa commission."
            "MENU_ITEM_UNAVAILABLE" in details ->
                "Un article du panier n’est plus disponible. Modifiez votre panier."
            "ADDRESS_NOT_OWNED" in details ->
                "Cette adresse n’est plus accessible. Choisissez une autre adresse."
            "AUTH_REQUIRED" in details || "ACCESS_DENIED" in details ->
                "Votre session n’est plus valide. Reconnectez-vous pour commander."
            else ->
                "La commande n’a pas pu être confirmée. Vérifiez votre panier et réessayez."
        }
    }
}
