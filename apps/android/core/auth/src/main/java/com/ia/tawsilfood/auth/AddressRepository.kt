package com.ia.tawsilfood.auth

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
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

    /**
     * Lists the signed-in client's saved addresses.
     *
     * Authorization is enforced by the `addresses_select` RLS policy, which only
     * exposes rows owned by the caller (plus admin/delivery cases this query
     * never reaches).
     */
    suspend fun listOwned(): List<Address> =
        requireSupabaseClient()
            .from("addresses")
            .select(
                columns = Columns.list(
                    "id",
                    "label",
                    "adresse",
                    "latitude",
                    "longitude",
                ),
            )
            .decodeList<Address>()
            .sortedBy { it.label.lowercase() }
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
