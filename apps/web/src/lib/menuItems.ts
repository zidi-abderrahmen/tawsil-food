import { requireSupabase } from './supabase';

export type MenuItem = {
  id: string;
  category_id: string;
  categoryName: string;
  nom: string;
  description: string | null;
  prix: number;
  image_url: string | null;
  is_available: boolean;
};

export type MenuItemInput = {
  category_id: string;
  nom: string;
  description: string;
  prix: number;
  image_url: string | null;
  is_available: boolean;
};

type CategoryRef = { nom: string; restaurant_id: string };

type MenuItemRow = {
  id: string;
  category_id: string;
  nom: string;
  description: string | null;
  prix: number | string;
  image_url: string | null;
  is_available: boolean;
  // PostgREST returns an object for this relation, but the inferred type is an array
  categories: CategoryRef | CategoryRef[] | null;
};

export const DISH_ORDERED_MESSAGE =
  'Ce plat a déjà été commandé : il ne peut pas être supprimé. Marquez-le comme indisponible.';

function categoryName(ref: MenuItemRow['categories']): string {
  const category = Array.isArray(ref) ? ref[0] : ref;
  return category?.nom ?? '';
}

function validate(input: MenuItemInput) {
  const nom = input.nom.trim();
  if (!nom) throw new Error('Le nom du plat est obligatoire.');
  if (!input.category_id) throw new Error('Choisissez une catégorie.');
  if (!Number.isFinite(input.prix) || input.prix < 0) {
    throw new Error('Le prix doit être un nombre supérieur ou égal à 0.');
  }
  return {
    category_id: input.category_id,
    nom,
    description: input.description.trim() || null,
    prix: Math.round(input.prix * 1000) / 1000, // numeric(10,3)
    image_url: input.image_url,
    is_available: input.is_available,
  };
}

export async function listMenuItems(restaurantId: string): Promise<MenuItem[]> {
  const { data, error } = await requireSupabase()
    .from('menu_items')
    .select(
      'id, category_id, nom, description, prix, image_url, is_available, categories!inner(nom, restaurant_id)',
    )
    .eq('categories.restaurant_id', restaurantId)
    .order('nom');
    if (error) throw error;

    return ((data ?? []) as unknown as MenuItemRow[]).map((row) => ({
        id: row.id,
        category_id: row.category_id,
        categoryName: categoryName(row.categories),
        nom: row.nom,
        description: row.description,
        prix: Number(row.prix),
        image_url: row.image_url,
        is_available: row.is_available,
    }));
}

export async function createMenuItem(input: MenuItemInput): Promise<void> {
  const { error } = await requireSupabase().from('menu_items').insert(validate(input));
  if (error) throw error;
}

export async function updateMenuItem(id: string, input: MenuItemInput): Promise<void> {
  const { error } = await requireSupabase()
    .from('menu_items')
    .update(validate(input))
    .eq('id', id);
  if (error) throw error;
}

export async function setMenuItemAvailability(id: string, isAvailable: boolean): Promise<void> {
  const { error } = await requireSupabase()
    .from('menu_items')
    .update({ is_available: isAvailable })
    .eq('id', id);
  if (error) throw error;
}

export async function deleteMenuItem(id: string): Promise<void> {
  const { error } = await requireSupabase().from('menu_items').delete().eq('id', id);
  if (error) {
    // 23503 = foreign key violation: the dish appears in an order
    if (error.code === '23503') throw new Error(DISH_ORDERED_MESSAGE);
    throw error;
  }
}