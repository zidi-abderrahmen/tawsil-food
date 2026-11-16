import { supabase } from './supabase';

const BUCKET = 'restaurant-images';
const MAX_SIZE = 2 * 1024 * 1024; // 2 MB
const EXTENSIONS: Record<string, string> = {
  'image/jpeg': 'jpg',
  'image/png': 'png',
};

export type ImageKind = 'logo' | 'cover' | 'dish';

function getClient() {
  if (!supabase) {
    throw new Error('Supabase n’est pas configuré (variables VITE_SUPABASE_*).');
  }
  return supabase;
}

/** Returns an error message, or null if the file is valid. */
export function validateImage(file: File): string | null {
  if (!EXTENSIONS[file.type]) return 'Format non autorisé : JPEG ou PNG uniquement.';
  if (file.size > MAX_SIZE) return 'Image trop lourde : 2 Mo maximum.';
  return null;
}

/** Uploads the image and returns its public URL (the only thing to store in the DB). */
export async function uploadRestaurantImage(
  restaurantId: string,
  kind: ImageKind,
  file: File,
): Promise<string> {
  const error = validateImage(file);
  if (error) throw new Error(error);

  const client = getClient();
  const ext = EXTENSIONS[file.type];
  const folder = kind === 'dish' ? `${restaurantId}/dishes` : restaurantId;
  const path = `${folder}/${kind}-${crypto.randomUUID()}.${ext}`;

  const { error: uploadError } = await client.storage
    .from(BUCKET)
    .upload(path, file, { contentType: file.type, cacheControl: '3600' });
  if (uploadError) throw uploadError;

  return client.storage.from(BUCKET).getPublicUrl(path).data.publicUrl;
}

/** Best-effort cleanup of a previous image after it has been replaced. */
export async function removeRestaurantImage(url: string | null): Promise<void> {
  if (!url) return;
  const marker = `/object/public/${BUCKET}/`;
  const index = url.indexOf(marker);
  if (index === -1) return;
  await getClient().storage.from(BUCKET).remove([url.slice(index + marker.length)]);
}