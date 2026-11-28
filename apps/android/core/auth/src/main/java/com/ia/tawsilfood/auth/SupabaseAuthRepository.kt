package com.ia.tawsilfood.auth

import android.net.Uri
import com.google.firebase.messaging.FirebaseMessaging
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.parseSessionFromUrl
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.coroutines.resume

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
        val profile = loadProfile(user.id)
        syncFcmTokenForCurrentUser(profile)
        return profile
    }

    suspend fun signIn(email: String, password: String): UserProfile {
        val client = requireClient()
        client.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }

        val userId = client.auth.currentUserOrNull()?.id
            ?: error("Sign-in completed without an authenticated user.")
        val profile = loadProfile(userId)
        syncFcmTokenForCurrentUser(profile)
        return profile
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

    /**
     * Re-sends the e-mail confirmation link to an existing but unconfirmed
     * account. Calling `signUpWith` again with the same address triggers
     * Supabase to send a new confirmation e-mail when the user exists but has
     * not yet confirmed. Best-effort: failures are surfaced to the caller as an
     * exception.
     */
    suspend fun resendConfirmation(email: String) {
        val client = requireClient()
        client.auth.signUpWith(
            Email,
            redirectUrl = authRedirectUrl(),
        ) {
            this.email = email.trim()
        }
    }

    suspend fun signUp(
    email: String,
    password: String,
    lastName: String,
    firstName: String,
    phone: String,
    signupRole: String = "CLIENT",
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
                put("signup_role", signupRole)
            }
        }

        // With e-mail confirmation enabled Supabase returns no session here; the
        // account becomes usable from the confirmation deep link instead.
        val userId = client.auth.currentUserOrNull()?.id ?: return null
        val profile = loadProfile(userId)
        syncFcmTokenForCurrentUser(profile)
        return profile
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
        val profile = loadProfile(user.id)
        syncFcmTokenForCurrentUser(profile)
        return profile
    }

    suspend fun signOut() {
        val client = requireClient()
        // Detach the device token before the session disappears, so the account
        // stops receiving pushes on this device. Failures must never block
        // signing out.
        val userId = client.auth.currentUserOrNull()?.id
        if (userId != null) {
            runCatching {
                client.from("users").update(
                    update = { setToNull("fcm_token") },
                ) {
                    filter { eq("id", userId) }
                }
            }
        }
        client.auth.signOut()
    }

    /**
     * Stores the current Firebase registration token on the caller's profile.
     *
     * Best-effort: notification setup must never block sign-in or session
     * restoration. The `fcm_token` column has a column-level UPDATE grant and
     * `users_update_own_or_admin` scopes the write to the caller.
     */
    suspend fun syncFcmTokenForCurrentUser(profile: UserProfile): Boolean {
        val client = supabaseClient ?: return false
        val userId = client.auth.currentUserOrNull()?.id ?: return false
        val token = currentFcmToken() ?: return false
        if (token == profile.fcmToken) return true

        return runCatching {
            client.from("users").update(
                update = { set("fcm_token", token) },
            ) {
                filter { eq("id", userId) }
            }
            true
        }.getOrDefault(false)
    }

    /** Resolves the Firebase token without letting a missing Firebase app crash auth. */
    private suspend fun currentFcmToken(): String? = withTimeoutOrNull(4_000) {
        suspendCancellableCoroutine { continuation ->
            try {
                FirebaseMessaging.getInstance().getToken()
                    .addOnCompleteListener { task ->
                        continuation.resume(task.result.takeIf { task.isSuccessful })
                    }
            } catch (_: IllegalStateException) {
                continuation.resume(null)
            }
        }
    }

    /**
     * C-12: updates the caller's editable profile columns.
     *
     * Only `nom`, `prenom` and `telephone` are sent. `users_update_own_or_admin`
     * scopes the update to the caller, the column grants reject any other
     * writable field, and the e-mail stays owned by Supabase Auth. The unique
     * normalized-phone index is the duplicate boundary; a 23505 violation is
     * surfaced as [ProfileUpdateFailure.DUPLICATE_PHONE].
     */
    suspend fun updateProfile(
        nom: String,
        prenom: String,
        telephone: String,
    ): UserProfile {
        val client = supabaseClient
            ?: throw ProfileUpdateException(ProfileUpdateFailure.NOT_CONFIGURED)
        val userId = client.auth.currentUserOrNull()?.id
            ?: throw ProfileUpdateException(ProfileUpdateFailure.AUTH_REQUIRED)
        val normalizedPhone = normalizePhone(telephone).ifBlank { null }

        val profiles = try {
            client.from("users").update(
                update = {
                    set("nom", nom.trim())
                    set("prenom", prenom.trim())
                    if (normalizedPhone == null) {
                        setToNull("telephone")
                    } else {
                        set("telephone", normalizedPhone)
                    }
                },
            ) {
                select(Columns.list("nom", "prenom", "email", "telephone", "role", "status", "fcm_token"))
                filter {
                    eq("id", userId)
                }
            }.decodeList<UserProfile>()
        } catch (error: Exception) {
            throw ProfileUpdateException(classifyProfileUpdate(error), error)
        }

        return profiles.singleOrNull()
            ?: throw ProfileUpdateException(ProfileUpdateFailure.NOT_FOUND)
    }

    private fun classifyProfileUpdate(error: Throwable): ProfileUpdateFailure {
        val restError = generateSequence(error) { it.cause }
            .filterIsInstance<PostgrestRestException>()
            .firstOrNull()
        val details = generateSequence(error) { it.cause }
            .mapNotNull { it.message }
            .joinToString(" ")

        return when {
            restError?.code == "23505" -> ProfileUpdateFailure.DUPLICATE_PHONE
            "duplicate key" in details -> ProfileUpdateFailure.DUPLICATE_PHONE
            "AUTH_REQUIRED" in details || "JWT" in details ->
                ProfileUpdateFailure.AUTH_REQUIRED
            else -> ProfileUpdateFailure.UNKNOWN
        }
    }

    private suspend fun loadProfile(userId: String): UserProfile {
        val profiles = requireClient()
            .from("users")
            .select(
                columns = Columns.list(
                    "nom",
                    "prenom",
                    "email",
                    "telephone",
                    "role",
                    "status",
                    "fcm_token",
                ),
            ) {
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
