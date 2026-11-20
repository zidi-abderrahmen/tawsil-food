package com.ia.tawsilfood.delivery.ui.holding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.SupabaseAuthRepository
import kotlinx.coroutines.launch

class DeliveryAccountViewModel : ViewModel() {
    private val repository = SupabaseAuthRepository()

    fun signOut(onDone: () -> Unit) {
        viewModelScope.launch {
            runCatching { repository.signOut() }
            onDone()
        }
    }
}
