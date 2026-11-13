-- MENU ITEMS

-- Keep public catalogue access separate so anon does not need EXECUTE
-- permission on the private is_admin() helper.
CREATE POLICY "menu_items_select_public"
ON public.menu_items
FOR SELECT
TO anon
USING (
    EXISTS (
        SELECT 1
        FROM public.categories AS c
        JOIN public.restaurants AS r
          ON r.id = c.restaurant_id
        WHERE c.id = menu_items.category_id
          AND r.is_active = true
    )
);

CREATE POLICY "menu_items_select_authenticated"
ON public.menu_items
FOR SELECT
TO authenticated
USING (
    EXISTS (
        SELECT 1
        FROM public.categories AS c
        JOIN public.restaurants AS r
          ON r.id = c.restaurant_id
        WHERE c.id = menu_items.category_id
          AND (
              r.is_active = true
              OR r.owner_id = (SELECT auth.uid())
              OR (SELECT public.is_admin())
          )
    )
);


CREATE POLICY "menu_items_insert"
ON public.menu_items
FOR INSERT
TO authenticated
WITH CHECK (
    EXISTS (
        SELECT 1
        FROM public.categories AS c
        WHERE c.id = menu_items.category_id
          AND (
              public.owns_restaurant(c.restaurant_id)
              OR (SELECT public.is_admin())
          )
    )
);


CREATE POLICY "menu_items_update"
ON public.menu_items
FOR UPDATE
TO authenticated
USING (
    EXISTS (
        SELECT 1
        FROM public.categories AS c
        WHERE c.id = menu_items.category_id
          AND (
              public.owns_restaurant(c.restaurant_id)
              OR (SELECT public.is_admin())
          )
    )
)
WITH CHECK (
    EXISTS (
        SELECT 1
        FROM public.categories AS c
        WHERE c.id = menu_items.category_id
          AND (
              public.owns_restaurant(c.restaurant_id)
              OR (SELECT public.is_admin())
          )
    )
);


CREATE POLICY "menu_items_delete"
ON public.menu_items
FOR DELETE
TO authenticated
USING (
    EXISTS (
        SELECT 1
        FROM public.categories AS c
        WHERE c.id = menu_items.category_id
          AND (
              public.owns_restaurant(c.restaurant_id)
              OR (SELECT public.is_admin())
          )
    )
);
