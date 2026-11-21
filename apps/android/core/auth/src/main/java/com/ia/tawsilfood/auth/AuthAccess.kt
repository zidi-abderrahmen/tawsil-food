package com.ia.tawsilfood.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val nom: String,
    val prenom: String,
    val email: String = "",
    val telephone: String? = null,
    val role: String,
    val status: String,
    @SerialName("fcm_token")
    val fcmToken: String? = null,
)

/** Why a C-12 profile update could not be saved. */
enum class ProfileUpdateFailure {
    NOT_CONFIGURED,
    AUTH_REQUIRED,
    DUPLICATE_PHONE,
    NOT_FOUND,
    UNKNOWN,
}

/** Typed C-12 failure so the UI can show a French message without raw errors. */
class ProfileUpdateException(
    val failure: ProfileUpdateFailure,
    cause: Throwable? = null,
) : Exception(failure.name, cause)

enum class AuthAccessDecision {
    ALLOWED,
    WRONG_ROLE,
    PENDING,
    SUSPENDED,
    UNKNOWN_STATUS,
}

fun determineAuthAccess(
    profile: UserProfile,
    expectedRole: String,
): AuthAccessDecision {
    if (profile.role != expectedRole) return AuthAccessDecision.WRONG_ROLE

    return when (profile.status) {
        "ACTIVE" -> AuthAccessDecision.ALLOWED
        "PENDING" -> AuthAccessDecision.PENDING
        "SUSPENDED" -> AuthAccessDecision.SUSPENDED
        else -> AuthAccessDecision.UNKNOWN_STATUS
    }
}

/**
 * Whether a failed Supabase Auth call was rejected because the account is banned.
 * A suspended account is banned at the Supabase Auth level, so it cannot sign in.
 */
fun isAuthBanned(error: Throwable): Boolean {
    val message = error.message?.lowercase().orEmpty()
    return "user_banned" in message || "user is banned" in message
}

/**
 * Human-readable French explanation for a denied authorization decision.
 * Returns an empty string for [AuthAccessDecision.ALLOWED].
 */
fun authAccessMessage(
    decision: AuthAccessDecision,
    expectedRole: String,
): String = when (decision) {
    AuthAccessDecision.ALLOWED -> ""
    AuthAccessDecision.WRONG_ROLE -> "Ce compte n’a pas le rôle $expectedRole requis."
    AuthAccessDecision.PENDING -> "Votre compte est en attente de validation."
    AuthAccessDecision.SUSPENDED -> "Votre compte est suspendu. Contactez un administrateur."
    AuthAccessDecision.UNKNOWN_STATUS -> "Le statut de ce compte ne permet pas l’accès."
}
