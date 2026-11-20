package com.ia.tawsilfood.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Address(
    val id: String? = null,
    val label: String,
    val adresse: String,
    val latitude: Double,
    val longitude: Double,
    @SerialName("user_id")
    val userId: String? = null,
)

/** Why a C-13 address deletion could not be completed. */
enum class AddressDeleteFailure {
    NOT_CONFIGURED,
    AUTH_REQUIRED,
    IN_USE,
    NOT_FOUND,
    UNKNOWN,
}

/** Typed C-13 failure so the UI can explain a refused deletion in French. */
class AddressDeleteException(
    val failure: AddressDeleteFailure,
    cause: Throwable? = null,
) : Exception(failure.name, cause)
