-- ORDER ITEMS

CREATE POLICY "order_items_select_authorized"
ON public.order_items
FOR SELECT
TO authenticated
USING (
    EXISTS (
        SELECT 1
        FROM public.orders AS o
        WHERE o.id = order_items.order_id
          AND (
              o.client_id = (SELECT auth.uid())

              OR EXISTS (
                  SELECT 1
                  FROM public.restaurants AS r
                  WHERE r.id = o.restaurant_id
                    AND r.owner_id = (SELECT auth.uid())
              )

              OR (SELECT public.is_admin())

              OR (
                  (SELECT public.is_active_delivery())
                  AND (
                      o.status = 'AVAILABLE_FOR_DELIVERY'
                      OR o.delivery_id = (SELECT auth.uid())
                  )
              )
          )
    )
);

-- Only create_orders() should create order items; all other writes must be
-- routed through authorization-checked PostgreSQL functions.
REVOKE INSERT, UPDATE, DELETE
ON public.order_items
FROM anon, authenticated;
