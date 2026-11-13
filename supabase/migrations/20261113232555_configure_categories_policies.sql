-- CATEGORIES

-- Keep public catalogue access separate so anon does not need EXECUTE
-- permission on the private is_admin() helper.
CREATE POLICY "categories_select_public"
ON public.categories
FOR SELECT
TO anon
USING (
    EXISTS (
        SELECT 1
        FROM public.restaurants AS r
        WHERE r.id = categories.restaurant_id
          AND r.is_active = true
    )
);

CREATE POLICY "categories_select_authenticated"
ON public.categories
FOR SELECT
TO authenticated
USING (
    EXISTS (
        SELECT 1
        FROM public.restaurants AS r
        WHERE r.id = categories.restaurant_id
          AND (
              r.is_active = true
              OR r.owner_id = (SELECT auth.uid())
              OR (SELECT public.is_admin())
          )
    )
);


CREATE POLICY "categories_insert"
ON public.categories
FOR INSERT
TO authenticated
WITH CHECK (
    public.owns_restaurant(restaurant_id)
    OR (SELECT public.is_admin())
);


CREATE POLICY "categories_update"
ON public.categories
FOR UPDATE
TO authenticated
USING (
    public.owns_restaurant(restaurant_id)
    OR (SELECT public.is_admin())
)
WITH CHECK (
    public.owns_restaurant(restaurant_id)
    OR (SELECT public.is_admin())
);


CREATE POLICY "categories_delete"
ON public.categories
FOR DELETE
TO authenticated
USING (
    public.owns_restaurant(restaurant_id)
    OR (SELECT public.is_admin())
);
