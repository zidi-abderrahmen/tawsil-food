-- Fix: ambiguous column reference in create_orders idempotency replay.
--
-- The replay branch (RETURN QUERY ... WHERE idempotency_key = ...) selected
-- columns unqualified, so "restaurant_id" was ambiguous between the PL/pgSQL
-- output variable and the table column (SQLSTATE 42702). Qualify every column
-- with the table alias so a retry after a lost response returns the existing
-- orders instead of failing.

CREATE OR REPLACE FUNCTION public.create_orders(
    p_address_id uuid,
    p_items jsonb,
    p_idempotency_key text DEFAULT NULL
)
RETURNS TABLE (
    order_id uuid,
    restaurant_id uuid,
    status public.order_status,
    subtotal numeric(10,3),
    delivery_fee numeric(10,3),
    total_price numeric(10,3),
    platform_profit numeric(10,3)
)
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    v_client_id uuid := (SELECT auth.uid());
    v_order_id uuid;
    v_restaurant record;
    v_existing_order_id uuid;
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

    -- Idempotency: if a previous call with this key already created orders
    -- for this client, return them instead of creating duplicates.
    IF p_idempotency_key IS NOT NULL THEN
        SELECT o.id INTO v_existing_order_id
        FROM public.orders AS o
        WHERE o.idempotency_key = p_idempotency_key
          AND o.client_id = v_client_id
        LIMIT 1;

        IF v_existing_order_id IS NOT NULL THEN
            RETURN QUERY
            SELECT
                o.id,
                o.restaurant_id,
                o.status,
                o.subtotal,
                o.delivery_fee,
                o.total_price,
                o.platform_profit
            FROM public.orders AS o
            WHERE o.idempotency_key = p_idempotency_key
              AND o.client_id = v_client_id;
            RETURN;
        END IF;
    END IF;

    IF p_items IS NULL
       OR jsonb_typeof(p_items) IS DISTINCT FROM 'array'
       OR jsonb_array_length(p_items) = 0 THEN
        RAISE EXCEPTION 'INVALID_ARGUMENT' USING ERRCODE = '22023';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM jsonb_array_elements(p_items) AS element
        WHERE jsonb_typeof(element) IS DISTINCT FROM 'object'
           OR NOT (element ? 'menu_item_id')
           OR NOT (element ? 'quantity')
           OR jsonb_typeof(element -> 'quantity') IS DISTINCT FROM 'number'
           OR (element ->> 'quantity')::numeric <= 0
           OR (element ->> 'quantity')::numeric
                <> trunc((element ->> 'quantity')::numeric)
           OR (element ->> 'quantity')::numeric > 2147483647
    ) THEN
        RAISE EXCEPTION 'INVALID_ARGUMENT' USING ERRCODE = '22023';
    END IF;

    IF to_regclass('pg_temp.c09_lines') IS NOT NULL THEN
        DROP TABLE pg_temp.c09_lines;
    END IF;
    CREATE TEMP TABLE c09_lines (
        menu_item_id uuid PRIMARY KEY,
        quantity integer NOT NULL,
        restaurant_id uuid,
        prix_unitaire numeric(10,3),
        commission_rate numeric(4,3),
        delivery_fee numeric(10,3),
        is_available boolean,
        restaurant_active boolean
    ) ON COMMIT DROP;

    BEGIN
        INSERT INTO pg_temp.c09_lines (menu_item_id, quantity)
        SELECT
            (element ->> 'menu_item_id')::uuid,
            SUM((element ->> 'quantity')::bigint)::integer
        FROM jsonb_array_elements(p_items) AS element
        GROUP BY (element ->> 'menu_item_id')::uuid;
    EXCEPTION
        WHEN others THEN
            RAISE EXCEPTION 'INVALID_ARGUMENT' USING ERRCODE = '22023';
    END;

    IF EXISTS (SELECT 1 FROM pg_temp.c09_lines AS l WHERE l.quantity <= 0) THEN
        RAISE EXCEPTION 'INVALID_ARGUMENT' USING ERRCODE = '22023';
    END IF;

    UPDATE pg_temp.c09_lines AS l
    SET restaurant_id = r.id,
        prix_unitaire = mi.prix,
        commission_rate = r.commission_rate,
        delivery_fee = r.delivery_fee,
        is_available = mi.is_available,
        restaurant_active = r.is_active
    FROM public.menu_items AS mi
    JOIN public.categories AS c ON c.id = mi.category_id
    JOIN public.restaurants AS r ON r.id = c.restaurant_id
    WHERE mi.id = l.menu_item_id;

    IF EXISTS (
        SELECT 1
        FROM pg_temp.c09_lines AS l
        WHERE l.restaurant_id IS NULL
           OR l.is_available IS NOT TRUE
           OR l.prix_unitaire IS NULL
    ) THEN
        RAISE EXCEPTION 'MENU_ITEM_UNAVAILABLE' USING ERRCODE = 'P0001';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM pg_temp.c09_lines AS l
        WHERE l.restaurant_active IS NOT TRUE
    ) THEN
        RAISE EXCEPTION 'RESTAURANT_INACTIVE' USING ERRCODE = 'P0001';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM pg_temp.c09_lines AS l
        WHERE l.commission_rate IS NULL
           OR l.delivery_fee IS NULL
    ) THEN
        RAISE EXCEPTION 'PRICING_NOT_CONFIGURED' USING ERRCODE = 'P0001';
    END IF;

    FOR v_restaurant IN
        SELECT
            l.restaurant_id,
            MAX(l.delivery_fee)::numeric(10,3) AS delivery_fee,
            SUM(l.quantity * l.prix_unitaire)::numeric(10,3) AS subtotal,
            SUM(
                ROUND(l.quantity * l.prix_unitaire * l.commission_rate, 3)
            )::numeric(10,3) AS platform_profit
        FROM pg_temp.c09_lines AS l
        GROUP BY l.restaurant_id
        ORDER BY l.restaurant_id
    LOOP
        INSERT INTO public.orders (
            client_id,
            restaurant_id,
            address_id,
            status,
            total_price,
            subtotal,
            delivery_fee,
            platform_profit,
            idempotency_key
        )
        VALUES (
            v_client_id,
            v_restaurant.restaurant_id,
            p_address_id,
            'CREATED'::public.order_status,
            (v_restaurant.subtotal + v_restaurant.delivery_fee)::numeric(10,3),
            v_restaurant.subtotal,
            v_restaurant.delivery_fee,
            v_restaurant.platform_profit,
            p_idempotency_key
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
            l.menu_item_id,
            l.quantity,
            l.prix_unitaire,
            ROUND(l.quantity * l.prix_unitaire * l.commission_rate, 3)
        FROM pg_temp.c09_lines AS l
        WHERE l.restaurant_id = v_restaurant.restaurant_id;

        order_id := v_order_id;
        restaurant_id := v_restaurant.restaurant_id;
        status := 'CREATED'::public.order_status;
        subtotal := v_restaurant.subtotal;
        delivery_fee := v_restaurant.delivery_fee;
        total_price :=
            (v_restaurant.subtotal + v_restaurant.delivery_fee)::numeric(10,3);
        platform_profit := v_restaurant.platform_profit;
        RETURN NEXT;
    END LOOP;
END;
$$;

REVOKE ALL ON FUNCTION public.create_orders(uuid, jsonb, text)
FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.create_orders(uuid, jsonb, text)
TO authenticated;