-- Owner can upload into their own restaurant folder
drop policy if exists "restaurant_images_owner_insert" on storage.objects;
create policy "restaurant_images_owner_insert"
on storage.objects for insert to authenticated
with check (
  bucket_id = 'restaurant-images'
  and exists (
    select 1 from public.restaurants r
    where r.id::text = (storage.foldername(name))[1]
      and r.owner_id = (select auth.uid())
  )
);

-- Owner can replace files in their own folder
drop policy if exists "restaurant_images_owner_update" on storage.objects;
create policy "restaurant_images_owner_update"
on storage.objects for update to authenticated
using (
  bucket_id = 'restaurant-images'
  and exists (
    select 1 from public.restaurants r
    where r.id::text = (storage.foldername(name))[1]
      and r.owner_id = (select auth.uid())
  )
)
with check (
  bucket_id = 'restaurant-images'
  and exists (
    select 1 from public.restaurants r
    where r.id::text = (storage.foldername(name))[1]
      and r.owner_id = (select auth.uid())
  )
);

-- Owner can delete files in their own folder
drop policy if exists "restaurant_images_owner_delete" on storage.objects;
create policy "restaurant_images_owner_delete"
on storage.objects for delete to authenticated
using (
  bucket_id = 'restaurant-images'
  and exists (
    select 1 from public.restaurants r
    where r.id::text = (storage.foldername(name))[1]
      and r.owner_id = (select auth.uid())
  )
);

-- Owner can read their own files through the API (needed for upsert/replace)
drop policy if exists "restaurant_images_owner_select" on storage.objects;
create policy "restaurant_images_owner_select"
on storage.objects for select to authenticated
using (
  bucket_id = 'restaurant-images'
  and exists (
    select 1 from public.restaurants r
    where r.id::text = (storage.foldername(name))[1]
      and r.owner_id = (select auth.uid())
  )
);