package com.ia.tawsilfood.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Public dish of an active restaurant.
 *
 * Anonymous reads are authorized by the `menu_items_select_public` RLS policy,
 * which only exposes dishes whose category belongs to an active restaurant.
 * `category_id` is nullable in the schema, so rows without a category are
 * ignored when the menu is grouped.
 */
@Serializable
data class MenuItem(
    val id: String,
    @SerialName("category_id")
    val categoryId: String? = null,
    val nom: String,
    val description: String? = null,
    val prix: Double? = null,
    @SerialName("image_url")
    val imageUrl: String? = null,
    @SerialName("is_available")
    val isAvailable: Boolean = true,
)

/** A menu category with its dishes, ready to render. */
data class MenuSection(
    val category: Category,
    val items: List<MenuItem>,
)
