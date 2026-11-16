import { requireSupabase } from './supabase';

export type Category = {
  id: string;
  restaurant_id: string;
  nom: string;
  dishCount: number;
};

export const CATEGORY_IN_USE_MESSAGE =
  'Cette catégorie contient des plats déjà commandés. Marquez ces plats comme indisponibles au lieu de supprimer la catégorie.';

function cleanName(nom: string): string {
  const value = nom.trim();
  if (!value) throw new Error('Le nom de la catégorie est obligatoire.');
  return value;
}

export async function listCategories(restaurantId: string): Promise<Category[]> {
  const { data, error } = await requireSupabase()
    .from('categories')
    .select('id, restaurant_id, nom, menu_items(count)')
    .eq('restaurant_id', restaurantId)
    .order('nom');
  if (error) throw error;

  return (data ?? []).map((row) => ({
    id: row.id,
    restaurant_id: row.restaurant_id,
    nom: row.nom,
    dishCount: row.menu_items?.[0]?.count ?? 0,
  }));
}

export async function createCategory(restaurantId: string, nom: string): Promise<void> {
  const { error } = await requireSupabase()
    .from('categories')
    .insert({ restaurant_id: restaurantId, nom: cleanName(nom) });
  if (error) throw error;
}

export async function renameCategory(id: string, nom: string): Promise<void> {
  const { error } = await requireSupabase()
    .from('categories')
    .update({ nom: cleanName(nom) })
    .eq('id', id);
  if (error) throw error;
}

export async function deleteCategory(id: string): Promise<void> {
  const { error } = await requireSupabase().from('categories').delete().eq('id', id);
  if (error) {
    // 23503 = foreign key violation: a dish of this category appears in an order
    if (error.code === '23503') throw new Error(CATEGORY_IN_USE_MESSAGE);
    throw error;
  }
}