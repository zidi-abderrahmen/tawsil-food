-- C-09: client checkout.
--
-- Creates one CREATED order per restaurant in the caller's cart, with the
-- corresponding order_items, in a single transaction. Prices, delivery fees,
-- commissions and totals are derived from database records only; nothing
-- monetary is accepted from the client.
--
-- See docs/rpc-contracts.md for the contract.

CREATE OR REPLACE FUNCTION public.create_orders(
    p_address_id uuid,
    p_items jsonb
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

    IF p_items IS NULL
       OR jsonb_typeof(p_items) IS DISTINCT FROM 'array'
       OR jsonb_array_length(p_items) = 0 THEN
        RAISE EXCEPTION 'INVALID_ARGUMENT' USING ERRCODE = '22023';
    END IF;

    -- Shape validation happens before any cast so malformed payloads never
    -- surface a raw PostgreSQL cast error to the client.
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

    -- Duplicate lines for the same dish are summed into a single line.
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

    -- An unknown dish, an unavailable dish, or a dish without a price cannot
    -- be ordered.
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
            platform_profit
        )
        VALUES (
            v_client_id,
            v_restaurant.restaurant_id,
            p_address_id,
            'CREATED'::public.order_status,
            (v_restaurant.subtotal + v_restaurant.delivery_fee)::numeric(10,3),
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

REVOKE ALL ON FUNCTION public.create_orders(uuid, jsonb)
FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.create_orders(uuid, jsonb)
TO authenticated;
