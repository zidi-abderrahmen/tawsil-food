package com.ia.tawsilfood.auth

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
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

    /**
     * C-13: deletes one of the caller's saved addresses.
     *
     * `addresses_delete_own` is the authorization boundary; the explicit
     * `user_id` filter is defense in depth. `orders.address_id` references
     * addresses without a cascade, so an address used by an order raises a
     * foreign-key violation (23503) turned into
     * [AddressDeleteFailure.IN_USE] instead of rewriting order history.
     */
    suspend fun delete(addressId: String) {
        val client = supabaseClient
            ?: throw AddressDeleteException(AddressDeleteFailure.NOT_CONFIGURED)
        val userId = client.auth.currentUserOrNull()?.id
            ?: throw AddressDeleteException(AddressDeleteFailure.AUTH_REQUIRED)

        try {
            val deleted = client.from("addresses").delete {
                select(Columns.list("id"))
                filter {
                    eq("id", addressId)
                    eq("user_id", userId)
                }
            }.decodeList<DeletedAddressRow>()

            // A suspended session or an already-removed row makes RLS match no
            // row; surface that instead of pretending the delete succeeded.
            if (deleted.isEmpty()) {
                throw AddressDeleteException(AddressDeleteFailure.NOT_FOUND)
            }
        } catch (error: AddressDeleteException) {
            throw error
        } catch (error: Exception) {
            throw AddressDeleteException(classifyAddressDelete(error), error)
        }
    }

    private fun classifyAddressDelete(error: Throwable): AddressDeleteFailure {
        val restError = generateSequence(error) { it.cause }
            .filterIsInstance<PostgrestRestException>()
            .firstOrNull()
        val details = generateSequence(error) { it.cause }
            .mapNotNull { it.message }
            .joinToString(" ")

        return when {
            restError?.code == "23503" -> AddressDeleteFailure.IN_USE
            "violates foreign key constraint" in details -> AddressDeleteFailure.IN_USE
            else -> AddressDeleteFailure.UNKNOWN
        }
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

/** Minimal projection returned after a C-13 address deletion. */
@Serializable
private data class DeletedAddressRow(
    val id: String,
)
