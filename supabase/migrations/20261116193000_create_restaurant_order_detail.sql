CREATE OR REPLACE FUNCTION public.restaurant_order_detail(
    p_order_id uuid
)
RETURNS jsonb
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    result jsonb;
BEGIN
    IF (SELECT auth.uid()) IS NULL
       OR NOT EXISTS (
           SELECT 1
           FROM public.users AS u
           WHERE u.id = (SELECT auth.uid())
             AND u.role = 'RESTAURANT_OWNER'::public.user_role
             AND u.status = 'ACTIVE'::public.user_status
       ) THEN
        RAISE EXCEPTION 'ACCESS_DENIED' USING ERRCODE = '42501';
    END IF;

    SELECT jsonb_build_object(
        'id', o.id,
        'status', o.status,
        'created_at', o.created_at,
        'client_name', concat(u.prenom, ' ', u.nom),
        'items', COALESCE(
            (
                SELECT jsonb_agg(
                    jsonb_build_object(
                        'id', oi.id,
                        'name', mi.nom,
                        'quantity', oi.quantite,
                        'unit_price', oi.prix_unitaire
                    )
                    ORDER BY oi.id
                )
                FROM public.order_items AS oi
                JOIN public.menu_items AS mi ON mi.id = oi.menu_item_id
                WHERE oi.order_id = o.id
            ),
            '[]'::jsonb
        ),
        'subtotal', o.subtotal,
        'delivery_fee', o.delivery_fee,
        'total_price', o.total_price,
        'rejection_reason', o.rejection_reason
    )
    INTO result
    FROM public.orders AS o
    JOIN public.restaurants AS r ON r.id = o.restaurant_id
    JOIN public.users AS u ON u.id = o.client_id
    WHERE o.id = p_order_id
      AND r.owner_id = (SELECT auth.uid());

    IF result IS NULL THEN
        RAISE EXCEPTION 'ORDER_NOT_FOUND' USING ERRCODE = 'P0002';
    END IF;

    RETURN result;
END;
$$;

REVOKE ALL ON FUNCTION public.restaurant_order_detail(uuid)
FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.restaurant_order_detail(uuid)
TO authenticated;
