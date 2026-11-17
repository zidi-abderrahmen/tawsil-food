package com.ia.tawsilfood.auth

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

/**
 * Read-only access to the public restaurant catalogue.
 *
 * Public visitors are authorized by the `restaurants_select_public` RLS policy,
 * which only exposes rows with `is_active = true`. Category and dish reads are
 * authorized by `categories_select_public` and `menu_items_select_public`, which
 * only expose rows belonging to an active restaurant. The explicit filters here
 * are defense in depth, not the security boundary.
 */
class RestaurantRepository {

    val isConfigured: Boolean
        get() = supabaseClient != null

    suspend fun listActiveRestaurants(): List<Restaurant> =
        requireSupabaseClient()
            .from("restaurants")
            .select(columns = restaurantColumns) {
                filter {
                    eq("is_active", true)
                }
            }
            .decodeList<Restaurant>()
            .sortedBy { it.nom.lowercase() }

    /**
     * Loads one active restaurant by id. Returns null when the id does not match an
     * active restaurant, which is also what a visitor sees for a restaurant filtered
     * out by `restaurants_select_public`.
     */
    suspend fun getRestaurant(restaurantId: String): Restaurant? =
        requireSupabaseClient()
            .from("restaurants")
            .select(columns = restaurantColumns) {
                filter {
                    eq("id", restaurantId)
                    eq("is_active", true)
                }
            }
            .decodeSingleOrNull<Restaurant>()

    /**
     * Loads the public menu of one restaurant, grouped by category in name order.
     * Categories without dishes are omitted; dishes without a category cannot be
     * reached from the grouped menu and are ignored.
     */
    suspend fun loadMenu(restaurantId: String): List<MenuSection> {
        val categories = listCategories(restaurantId)
        if (categories.isEmpty()) return emptyList()

        val itemsByCategory = listMenuItems(categories.map(Category::id))
            .filter { it.categoryId != null }
            .groupBy { it.categoryId }

        return categories.mapNotNull { category ->
            val items = itemsByCategory[category.id].orEmpty()
            if (items.isEmpty()) null else MenuSection(category, items)
        }
    }

    private suspend fun listCategories(restaurantId: String): List<Category> =
        requireSupabaseClient()
            .from("categories")
            .select(columns = Columns.list("id", "nom")) {
                filter {
                    eq("restaurant_id", restaurantId)
                }
            }
            .decodeList<Category>()
            .sortedBy { it.nom.lowercase() }

    private suspend fun listMenuItems(categoryIds: List<String>): List<MenuItem> =
        requireSupabaseClient()
            .from("menu_items")
            .select(
                columns = Columns.list(
                    "id",
                    "category_id",
                    "nom",
                    "description",
                    "prix",
                    "image_url",
                    "is_available",
                ),
            ) {
                filter {
                    isIn("category_id", categoryIds)
                }
            }
            .decodeList<MenuItem>()
            .sortedBy { it.nom.lowercase() }
}

private val restaurantColumns = Columns.list(
    "id",
    "nom",
    "adresse",
    "description",
    "logo_url",
    "cover_url",
    "delivery_fee",
)
