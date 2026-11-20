-- L-06: a delivery partner accepts an AVAILABLE_FOR_DELIVERY order.
CREATE OR REPLACE FUNCTION public.accept_delivery(
    p_order_id uuid
)
RETURNS TABLE (
    order_id uuid,
    status public.order_status,
    delivery_id uuid
)
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    v_status public.order_status;
    v_delivery_id uuid;
    v_caller uuid := (SELECT auth.uid());
BEGIN
    IF v_caller IS NULL OR NOT private.is_active_delivery() THEN
        RAISE EXCEPTION 'ACCESS_DENIED' USING ERRCODE = '42501';
    END IF;

    SELECT o.status, o.delivery_id
    INTO v_status, v_delivery_id
    FROM public.orders AS o
    WHERE o.id = p_order_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'ORDER_NOT_FOUND' USING ERRCODE = 'P0002';
    END IF;

    IF v_status <> 'AVAILABLE_FOR_DELIVERY'::public.order_status THEN
        RAISE EXCEPTION 'INVALID_TRANSITION' USING ERRCODE = '23514';
    END IF;

    IF v_delivery_id IS NOT NULL THEN
        RAISE EXCEPTION 'ORDER_ALREADY_TAKEN' USING ERRCODE = '23514';
    END IF;

    UPDATE public.orders AS o
    SET delivery_id = v_caller,
        status = 'ASSIGNED'::public.order_status
    WHERE o.id = p_order_id
      AND o.status = 'AVAILABLE_FOR_DELIVERY'::public.order_status
      AND o.delivery_id IS NULL;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'ORDER_ALREADY_TAKEN' USING ERRCODE = '23514';
    END IF;

    RETURN QUERY
    SELECT o.id, o.status, o.delivery_id
    FROM public.orders AS o
    WHERE o.id = p_order_id;
END;
$$;

REVOKE ALL ON FUNCTION public.accept_delivery(uuid) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.accept_delivery(uuid) TO authenticated;
