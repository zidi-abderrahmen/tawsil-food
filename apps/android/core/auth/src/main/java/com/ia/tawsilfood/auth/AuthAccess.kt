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
