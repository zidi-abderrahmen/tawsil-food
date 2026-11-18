package com.ia.tawsilfood.auth

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val nom: String,
    val prenom: String,
    val role: String,
    val status: String,
)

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
