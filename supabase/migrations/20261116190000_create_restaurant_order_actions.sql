CREATE OR REPLACE FUNCTION public.restaurant_accept_order(
    p_order_id uuid
)
RETURNS TABLE (
    order_id uuid,
    status public.order_status
)
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    v_status public.order_status;
    v_owner_id uuid;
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

    SELECT o.status, r.owner_id
    INTO v_status, v_owner_id
    FROM public.orders AS o
    JOIN public.restaurants AS r ON r.id = o.restaurant_id
    WHERE o.id = p_order_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'ORDER_NOT_FOUND' USING ERRCODE = 'P0002';
    END IF;

    IF v_owner_id <> (SELECT auth.uid()) THEN
        RAISE EXCEPTION 'ACCESS_DENIED' USING ERRCODE = '42501';
    END IF;

    IF v_status <> 'CREATED'::public.order_status THEN
        RAISE EXCEPTION 'INVALID_TRANSITION' USING ERRCODE = '23514';
    END IF;

    UPDATE public.orders
    SET status = 'ACCEPTED'::public.order_status
    WHERE id = p_order_id;

    UPDATE public.orders
    SET status = 'AVAILABLE_FOR_DELIVERY'::public.order_status
    WHERE id = p_order_id;

    RETURN QUERY
    SELECT o.id, o.status
    FROM public.orders AS o
    WHERE o.id = p_order_id;
END;
$$;

CREATE OR REPLACE FUNCTION public.restaurant_reject_order(
    p_order_id uuid,
    p_reason text
)
RETURNS TABLE (
    order_id uuid,
    status public.order_status,
    rejection_reason text
)
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    v_status public.order_status;
    v_owner_id uuid;
    v_reason text := NULLIF(BTRIM(p_reason), '');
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

    IF v_reason IS NULL THEN
        RAISE EXCEPTION 'INVALID_ARGUMENT' USING ERRCODE = '22023';
    END IF;

    SELECT o.status, r.owner_id
    INTO v_status, v_owner_id
    FROM public.orders AS o
    JOIN public.restaurants AS r ON r.id = o.restaurant_id
    WHERE o.id = p_order_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'ORDER_NOT_FOUND' USING ERRCODE = 'P0002';
    END IF;

    IF v_owner_id <> (SELECT auth.uid()) THEN
        RAISE EXCEPTION 'ACCESS_DENIED' USING ERRCODE = '42501';
    END IF;

    IF v_status <> 'CREATED'::public.order_status THEN
        RAISE EXCEPTION 'INVALID_TRANSITION' USING ERRCODE = '23514';
    END IF;

    UPDATE public.orders
    SET status = 'REJECTED'::public.order_status,
        rejection_reason = v_reason
    WHERE id = p_order_id;

    RETURN QUERY
    SELECT o.id, o.status, o.rejection_reason
    FROM public.orders AS o
    WHERE o.id = p_order_id;
END;
$$;

REVOKE ALL ON FUNCTION public.restaurant_accept_order(uuid)
FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.restaurant_accept_order(uuid)
TO authenticated;

REVOKE ALL ON FUNCTION public.restaurant_reject_order(uuid, text)
FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.restaurant_reject_order(uuid, text)
TO authenticated;
