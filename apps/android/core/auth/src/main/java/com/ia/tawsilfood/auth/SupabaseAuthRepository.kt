package com.ia.tawsilfood.auth

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

class SupabaseAuthRepository {
    val isConfigured: Boolean
        get() = supabaseClient != null

    suspend fun restoreProfile(): UserProfile? {
        val client = requireClient()
        val user = client.auth.currentUserOrNull() ?: return null
        return loadProfile(user.id)
    }

    suspend fun signIn(email: String, password: String): UserProfile {
        val client = requireClient()
        client.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }

        val userId = client.auth.currentUserOrNull()?.id
            ?: error("Sign-in completed without an authenticated user.")
        return loadProfile(userId)
    }

    suspend fun signOut() {
        requireClient().auth.signOut()
    }

    private suspend fun loadProfile(userId: String): UserProfile {
        val profiles = requireClient()
            .from("users")
            .select(columns = Columns.list("nom", "prenom", "role", "status")) {
                filter {
                    eq("id", userId)
                }
            }
            .decodeList<UserProfile>()

        return profiles.singleOrNull()
            ?: error("No unique public profile is associated with this account.")
    }

    private fun requireClient() = requireSupabaseClient()
}
