package com.ia.tawsilfood.ui.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.Address
import com.ia.tawsilfood.auth.AddressRepository
import com.ia.tawsilfood.auth.CreatedOrder
import com.ia.tawsilfood.auth.OrderLine
import com.ia.tawsilfood.auth.OrderRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class CheckoutUiState(
    val addresses: List<Address> = emptyList(),
    val selectedAddressId: String? = null,
    val isLoadingAddresses: Boolean = true,
    val isSubmitting: Boolean = false,
    val createdOrders: List<CreatedOrder> = emptyList(),
    val errorMessage: String? = null,
) {
    /** The server has created at least one order; the cart can be cleared. */
    val succeeded: Boolean
        get() = createdOrders.isNotEmpty()

    /** The currently selected address, resolved for the delivery hero. */
    val selectedAddress: Address?
        get() = addresses.firstOrNull { it.id == selectedAddressId }

    /** True when the shopper can place the order right now. */
    val canConfirm: Boolean
        get() = selectedAddressId != null && !isLoadingAddresses && !isSubmitting
}

class CheckoutViewModel(
    private val addressRepository: AddressRepository = AddressRepository(),
    private val orderRepository: OrderRepository = OrderRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadAddresses()
    }

    /**
     * Loads the caller's saved addresses. Called again whenever the checkout
     * screen resumes, so an address added on the C-08 map appears on return.
     */
    fun loadAddresses() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoadingAddresses = true,
                errorMessage = null,
            )
            _uiState.value = try {
                val addresses = addressRepository.listOwned()
                val selected = _uiState.value.selectedAddressId
                    ?.takeIf { id -> addresses.any { it.id == id } }
                    ?: addresses.firstOrNull()?.id
                _uiState.value.copy(
                    addresses = addresses,
                    selectedAddressId = selected,
                    isLoadingAddresses = false,
                )
            } catch (_: Exception) {
                _uiState.value.copy(
                    isLoadingAddresses = false,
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
        if (state.isSubmitting || state.succeeded) return

        val addressId = state.selectedAddressId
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
        if (!orderRepository.isConfigured) {
            _uiState.value = state.copy(
                errorMessage = "La configuration Supabase est manquante.",
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSubmitting = true,
                errorMessage = null,
            )
            val createdOrders = try {
                orderRepository.createOrders(addressId, lines, UUID.randomUUID().toString())
            } catch (error: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    errorMessage = confirmationErrorMessage(error),
                )
                return@launch
            }

            _uiState.value = if (createdOrders.isEmpty()) {
                _uiState.value.copy(
                    isSubmitting = false,
                    errorMessage = "La commande n’a pas pu être confirmée. " +
                            "Vérifiez votre panier et réessayez.",
                )
            } else {
                _uiState.value.copy(
                    isSubmitting = false,
                    createdOrders = createdOrders,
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
                "Le restaurant n’a pas encore configuré ses frais de livraison " +
                        "et sa commission."
            "MENU_ITEM_UNAVAILABLE" in details ->
                "Un article du panier n’est plus disponible. Modifiez votre panier."
            "RESTAURANT_INACTIVE" in details ->
                "Un restaurant du panier n’est plus disponible. " +
                        "Modifiez votre panier."
            "ADDRESS_NOT_OWNED" in details ->
                "Cette adresse n’est plus accessible. Choisissez une autre adresse."
            "AUTH_REQUIRED" in details || "ACCESS_DENIED" in details ->
                "Votre session n’est plus valide. Reconnectez-vous pour commander."
            else ->
                "La commande n’a pas pu être confirmée. " +
                        "Vérifiez votre panier et réessayez."
        }
    }
}