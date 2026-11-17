package com.ia.tawsilfood.auth

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

/**
 * Single Supabase client shared by the shared module repositories.
 *
 * The client is created only when both public configuration values are present.
 * Only the public anon key is generated into BuildConfig; never add private
 * credentials here.
 */
internal val supabaseClient: SupabaseClient? =
    if (
        BuildConfig.SUPABASE_URL.isNotBlank() &&
        BuildConfig.SUPABASE_ANON_KEY.isNotBlank()
    ) {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY,
        ) {
            install(Auth)
            install(Postgrest)
        }
    } else {
        null
    }

internal fun requireSupabaseClient(): SupabaseClient =
    supabaseClient ?: error("Supabase Android configuration is missing.")
