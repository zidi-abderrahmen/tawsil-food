package com.ia.tawsilfood.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Public restaurant data used by the Client catalogue.
 *
 * Only columns selected by the repository are read for the C-02 list. Optional
 * image fields are declared so the same model can serve the restaurant detail
 * screen without a second DTO; they default to null when not selected.
 */
@Serializable
data class Restaurant(
    val id: String,
    val nom: String,
    val adresse: String,
    val description: String? = null,
    @SerialName("logo_url")
    val logoUrl: String? = null,
    @SerialName("cover_url")
    val coverUrl: String? = null,
    @SerialName("delivery_fee")
    val deliveryFee: Double? = null,
)
