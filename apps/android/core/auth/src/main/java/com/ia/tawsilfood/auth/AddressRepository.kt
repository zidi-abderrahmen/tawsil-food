package com.ia.tawsilfood.auth

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class AddressRepository {

    val isConfigured: Boolean
        get() = supabaseClient != null

    suspend fun insert(
        label: String,
        adresse: String,
        latitude: Double,
        longitude: Double,
    ) {
        val client = requireSupabaseClient()
        val userId = client.auth.currentUserOrNull()?.id
            ?: error("Une session client est nécessaire pour enregistrer l’adresse.")

        client.from("addresses").insert(
            AddressInsert(
                label = label,
                adresse = adresse,
                latitude = latitude,
                longitude = longitude,
                userId = userId,
            ),
        )
    }
}

@Serializable
private data class AddressInsert(
    val label: String,
    val adresse: String,
    val latitude: Double,
    val longitude: Double,
    @SerialName("user_id")
    val userId: String,
)
