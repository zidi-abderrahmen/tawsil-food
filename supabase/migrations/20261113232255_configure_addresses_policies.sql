-- ADDRESSES

CREATE POLICY "addresses_select"
ON public.addresses
FOR SELECT
TO authenticated
USING (
    user_id = (SELECT auth.uid())

    OR public.is_admin()

    OR EXISTS (
        SELECT 1
        FROM public.orders AS o
        WHERE o.address_id = addresses.id
          AND o.delivery_id = (SELECT auth.uid())
          AND public.is_active_delivery()
    )
);


CREATE POLICY "addresses_insert_own"
ON public.addresses
FOR INSERT
TO authenticated
WITH CHECK (
    user_id = (SELECT auth.uid())
);


CREATE POLICY "addresses_update_own"
ON public.addresses
FOR UPDATE
TO authenticated
USING (
    user_id = (SELECT auth.uid())
)
WITH CHECK (
    user_id = (SELECT auth.uid())
);


CREATE POLICY "addresses_delete_own"
ON public.addresses
FOR DELETE
TO authenticated
USING (
    user_id = (SELECT auth.uid())
);
