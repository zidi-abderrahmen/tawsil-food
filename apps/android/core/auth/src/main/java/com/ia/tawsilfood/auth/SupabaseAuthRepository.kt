package com.ia.tawsilfood.auth

import android.net.Uri
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.parseSessionFromUrl
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Thrown when an auth deep link cannot be used (expired, invalid or incomplete). */
class AuthDeepLinkException(message: String, cause: Throwable? = null) :
    Exception(message, cause)

class SupabaseAuthRepository {
    val isConfigured: Boolean
        get() = supabaseClient != null

    suspend fun restoreProfile(): UserProfile? {
        val client = requireClient()
        // Wait for the persisted session to be loaded before deciding guest/authenticated.
        client.auth.awaitInitialization()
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

    /**
     * Checks whether a phone number already belongs to a profile.
     *
     * This is a user-experience pre-check only: the unique database index on
     * `public.users.telephone` remains the authorization/enforcement boundary.
     */
    suspend fun isPhoneRegistered(phone: String): Boolean {
        val normalized = normalizePhone(phone)
        if (normalized.isBlank()) return false
        return requireClient()
            .postgrest
            .rpc(
                function = "is_phone_registered",
                parameters = buildJsonObject { put("p_phone", normalized) },
            )
            .decodeAs<Boolean>()
    }

    suspend fun signUp(
        email: String,
        password: String,
        lastName: String,
        firstName: String,
        phone: String,
    ): UserProfile? {
        val client = requireClient()
        client.auth.signUpWith(
            Email,
            redirectUrl = authRedirectUrl(),
        ) {
            this.email = email.trim()
            this.password = password
            data = buildJsonObject {
                put("last_name", lastName.trim())
                put("first_name", firstName.trim())
                put("phone", normalizePhone(phone))
                put("signup_role", "CLIENT")
            }
        }

        // With e-mail confirmation enabled Supabase returns no session here; the
        // account becomes usable from the confirmation deep link instead.
        val userId = client.auth.currentUserOrNull()?.id ?: return null
        return loadProfile(userId)
    }

    /**
     * Completes an e-mail confirmation deep link.
     *
     * The implicit flow returns the access and refresh tokens in the URL
     * fragment. The session is imported into the shared Supabase client so the
     * normal repository/RLS path can read the freshly created profile.
     */
    @OptIn(kotlin.time.ExperimentalTime::class)
    suspend fun completeEmailVerification(url: String): UserProfile {
        val client = requireClient()
        val uri = Uri.parse(url)

        val linkError = uri.getQueryParameter("error_description")
            ?: uri.getQueryParameter("error_code")
            ?: uri.getQueryParameter("error")
        val fragment = uri.fragment.orEmpty()
        val fragmentHasError = "error=" in fragment || "error_code=" in fragment
        if (!linkError.isNullOrBlank() || fragmentHasError) {
            throw AuthDeepLinkException(
                "Le lien de confirmation est invalide ou a expiré. " +
                    "Demandez un nouvel e-mail depuis l’écran d’inscription.",
            )
        }

        val session = try {
            client.auth.parseSessionFromUrl(url)
        } catch (error: IllegalArgumentException) {
            throw AuthDeepLinkException(
                "Le lien de confirmation est invalide ou a expiré. " +
                    "Demandez un nouvel e-mail depuis l’écran d’inscription.",
                error,
            )
        }

        val user = client.auth.retrieveUser(session.accessToken)
        // autoRefresh also persists the session, so the next cold start restores it.
        client.auth.importSession(session.copy(user = user), autoRefresh = true)
        return loadProfile(user.id)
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

    /**
     * Always returns an Android deep link, never the Supabase Site URL, so the
     * confirmation e-mail cannot fall back to `localhost` on a physical phone.
     */
    private fun authRedirectUrl(): String =
        BuildConfig.SUPABASE_AUTH_REDIRECT_URL
            .trim()
            .takeIf { it.isNotBlank() }
            ?: TAWSILFOOD_AUTH_REDIRECT_URL
}
