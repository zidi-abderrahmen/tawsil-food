package com.ia.tawsilfood.auth

import kotlinx.serialization.Serializable

/**
 * Public menu category of an active restaurant.
 *
 * Anonymous reads are authorized by the `categories_select_public` RLS policy,
 * which only exposes categories belonging to an active restaurant.
 */
@Serializable
data class Category(
    val id: String,
    val nom: String,
)
