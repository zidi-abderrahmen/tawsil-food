-- ORDERS

CREATE POLICY "orders_select_authorized"
ON public.orders
FOR SELECT
TO authenticated
USING (
    -- Customer owns the order
    client_id = (SELECT auth.uid())

    -- Restaurant owner
    OR EXISTS (
        SELECT 1
        FROM public.restaurants AS r
        WHERE r.id = orders.restaurant_id
          AND r.owner_id = (SELECT auth.uid())
    )

    -- Administrator
    OR (SELECT public.is_admin())

    -- Active delivery driver
    OR (
        (SELECT public.is_active_delivery())
        AND (
            status = 'AVAILABLE_FOR_DELIVERY'
            OR delivery_id = (SELECT auth.uid())
        )
    )
);

-- Order writes must go through authorization-checked PostgreSQL functions.
REVOKE INSERT, UPDATE, DELETE
ON public.orders
FROM anon, authenticated;
