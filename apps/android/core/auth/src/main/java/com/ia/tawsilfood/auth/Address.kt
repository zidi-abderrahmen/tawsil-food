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
