CREATE OR REPLACE FUNCTION public.create_orders(
    p_address_id UUID,
    p_items JSONB
)
RETURNS TABLE (
    order_id UUID,
    restaurant_id UUID,
    status public.order_status,
    subtotal NUMERIC(10,3),
    delivery_fee NUMERIC(10,3),
    total_price NUMERIC(10,3),
    platform_profit NUMERIC(10,3)
)
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    v_client_id UUID := auth.uid();
    v_order_id UUID;
    v_restaurant RECORD;
BEGIN
    IF v_client_id IS NULL THEN
        RAISE EXCEPTION 'AUTH_REQUIRED' USING ERRCODE = '28000';
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM public.users AS u
        WHERE u.id = v_client_id
          AND u.role = 'CLIENT'::public.user_role
          AND u.status = 'ACTIVE'::public.user_status
    ) THEN
        RAISE EXCEPTION 'ACCESS_DENIED' USING ERRCODE = '42501';
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM public.addresses AS a
        WHERE a.id = p_address_id
          AND a.user_id = v_client_id
    ) THEN
        RAISE EXCEPTION 'ADDRESS_NOT_OWNED' USING ERRCODE = '42501';
    END IF;

    IF jsonb_typeof(p_items) IS DISTINCT FROM 'array'
       OR jsonb_array_length(p_items) = 0 THEN
        RAISE EXCEPTION 'INVALID_ARGUMENT' USING ERRCODE = '22023';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM jsonb_to_recordset(p_items) AS line(menu_item_id TEXT, quantity INTEGER)
        WHERE line.menu_item_id IS NULL
           OR line.quantity IS NULL
           OR line.quantity <= 0
    ) THEN
        RAISE EXCEPTION 'INVALID_ARGUMENT' USING ERRCODE = '22023';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM jsonb_to_recordset(p_items) AS line(menu_item_id TEXT, quantity INTEGER)
        LEFT JOIN public.menu_items AS mi
            ON mi.id = line.menu_item_id::UUID
        LEFT JOIN public.categories AS c
            ON c.id = mi.category_id
        LEFT JOIN public.restaurants AS r
            ON r.id = c.restaurant_id
        WHERE mi.id IS NULL
           OR mi.is_available IS NOT TRUE
           OR r.id IS NULL
           OR r.is_active IS NOT TRUE
    ) THEN
        RAISE EXCEPTION 'MENU_ITEM_UNAVAILABLE' USING ERRCODE = 'P0001';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM jsonb_to_recordset(p_items) AS line(menu_item_id TEXT, quantity INTEGER)
        JOIN public.menu_items AS mi
            ON mi.id = line.menu_item_id::UUID
        JOIN public.categories AS c
            ON c.id = mi.category_id
        JOIN public.restaurants AS r
            ON r.id = c.restaurant_id
        WHERE mi.prix IS NULL
           OR r.commission_rate IS NULL
           OR r.delivery_fee IS NULL
    ) THEN
        RAISE EXCEPTION 'PRICING_NOT_CONFIGURED' USING ERRCODE = 'P0001';
    END IF;

    FOR v_restaurant IN
        WITH parsed AS (
            SELECT
                line.menu_item_id::UUID AS menu_item_id,
                line.quantity
            FROM jsonb_to_recordset(p_items)
                AS line(menu_item_id TEXT, quantity INTEGER)
        )
        SELECT
            r.id,
            r.delivery_fee,
            r.commission_rate,
            SUM(parsed.quantity * mi.prix)::NUMERIC(10,3) AS subtotal,
            SUM(parsed.quantity * mi.prix * r.commission_rate)::NUMERIC(10,3)
                AS platform_profit
        FROM parsed
        JOIN public.menu_items AS mi ON mi.id = parsed.menu_item_id
        JOIN public.categories AS c ON c.id = mi.category_id
        JOIN public.restaurants AS r ON r.id = c.restaurant_id
        GROUP BY r.id, r.delivery_fee, r.commission_rate
    LOOP
        INSERT INTO public.orders (
            client_id,
            restaurant_id,
            address_id,
            status,
            total_price,
            subtotal,
            delivery_fee,
            platform_profit
        )
        VALUES (
            v_client_id,
            v_restaurant.id,
            p_address_id,
            'CREATED'::public.order_status,
            (v_restaurant.subtotal + v_restaurant.delivery_fee)::NUMERIC(10,3),
            v_restaurant.subtotal,
            v_restaurant.delivery_fee,
            v_restaurant.platform_profit
        )
        RETURNING id INTO v_order_id;

        INSERT INTO public.order_items (
            order_id,
            menu_item_id,
            quantite,
            prix_unitaire,
            commission_amount
        )
        SELECT
            v_order_id,
            parsed.menu_item_id,
            parsed.quantity,
            mi.prix,
            (parsed.quantity * mi.prix * v_restaurant.commission_rate)::NUMERIC(10,3)
        FROM (
            SELECT
                line.menu_item_id::UUID AS menu_item_id,
                SUM(line.quantity)::INTEGER AS quantity
            FROM jsonb_to_recordset(p_items)
                AS line(menu_item_id TEXT, quantity INTEGER)
            GROUP BY line.menu_item_id
        ) AS parsed
        JOIN public.menu_items AS mi ON mi.id = parsed.menu_item_id
        JOIN public.categories AS c ON c.id = mi.category_id
        WHERE c.restaurant_id = v_restaurant.id;

        order_id := v_order_id;
        restaurant_id := v_restaurant.id;
        status := 'CREATED'::public.order_status;
        subtotal := v_restaurant.subtotal;
        delivery_fee := v_restaurant.delivery_fee;
        total_price := (v_restaurant.subtotal + v_restaurant.delivery_fee)::NUMERIC(10,3);
        platform_profit := v_restaurant.platform_profit;
        RETURN NEXT;
    END LOOP;
END;
$$;

REVOKE EXECUTE ON FUNCTION public.create_orders(UUID, JSONB)
FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.create_orders(UUID, JSONB)
TO authenticated;
