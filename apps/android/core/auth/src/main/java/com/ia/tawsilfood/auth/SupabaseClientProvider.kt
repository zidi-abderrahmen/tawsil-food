package com.ia.tawsilfood.auth

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.FlowType
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime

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
            install(Auth) {
                // Implicit flow: the confirmation link returns the session tokens
                // in the URL fragment, which the app imports from the deep link.
                flowType = FlowType.IMPLICIT
                scheme = TAWSILFOOD_AUTH_SCHEME
                host = TAWSILFOOD_AUTH_HOST
            }
            install(Postgrest)
            install(Realtime)
        }
    } else {
        null
    }

internal fun requireSupabaseClient(): SupabaseClient =
    supabaseClient ?: error("Supabase Android configuration is missing.")
