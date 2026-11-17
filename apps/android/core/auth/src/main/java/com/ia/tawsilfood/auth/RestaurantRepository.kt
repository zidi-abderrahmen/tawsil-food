package com.ia.tawsilfood.auth

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

/**
 * Read-only access to the public restaurant catalogue.
 *
 * Public visitors are authorized by the `restaurants_select_public` RLS policy,
 * which only exposes rows with `is_active = true`. The explicit filter here is
 * defense in depth, not the security boundary.
 */
class RestaurantRepository {

    val isConfigured: Boolean
        get() = supabaseClient != null

    suspend fun listActiveRestaurants(): List<Restaurant> =
        requireSupabaseClient()
            .from("restaurants")
            .select(
                columns = Columns.list("id", "nom", "adresse", "description", "delivery_fee"),
            ) {
                filter {
                    eq("is_active", true)
                }
            }
            .decodeList<Restaurant>()
            .sortedBy { it.nom.lowercase() }
}
