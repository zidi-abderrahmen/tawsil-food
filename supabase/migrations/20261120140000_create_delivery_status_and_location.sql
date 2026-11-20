-- L-08: delivery status transitions and driver location sharing.
CREATE OR REPLACE FUNCTION public.update_delivery_status(
    p_order_id uuid,
    p_new_status public.order_status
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
    v_caller uuid := (SELECT auth.uid());
    v_status public.order_status;
    v_delivery_id uuid;
BEGIN
    IF v_caller IS NULL OR NOT private.is_active_delivery() THEN
        RAISE EXCEPTION 'ACCESS_DENIED' USING ERRCODE = '42501';
    END IF;

    IF p_new_status NOT IN ('PICKED_UP'::public.order_status, 'DELIVERED'::public.order_status) THEN
        RAISE EXCEPTION 'INVALID_ARGUMENT' USING ERRCODE = '22023';
    END IF;

    SELECT o.status, o.delivery_id
    INTO v_status, v_delivery_id
    FROM public.orders AS o
    WHERE o.id = p_order_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'ORDER_NOT_FOUND' USING ERRCODE = 'P0002';
    END IF;

    IF v_delivery_id IS DISTINCT FROM v_caller THEN
        RAISE EXCEPTION 'ACCESS_DENIED' USING ERRCODE = '42501';
    END IF;

    IF NOT (
        (v_status = 'ASSIGNED'::public.order_status AND p_new_status = 'PICKED_UP'::public.order_status)
        OR (v_status = 'PICKED_UP'::public.order_status AND p_new_status = 'DELIVERED'::public.order_status)
    ) THEN
        RAISE EXCEPTION 'INVALID_TRANSITION' USING ERRCODE = '23514';
    END IF;

    UPDATE public.orders AS o
    SET status = p_new_status
    WHERE o.id = p_order_id
      AND o.delivery_id = v_caller
      AND o.status = v_status;

    RETURN QUERY
    SELECT o.id, o.status
    FROM public.orders AS o
    WHERE o.id = p_order_id;
END;
$$;

CREATE OR REPLACE FUNCTION public.update_driver_location(
    p_order_id uuid,
    p_latitude double precision,
    p_longitude double precision
)
RETURNS TABLE (
    order_id uuid,
    driver_location_updated_at timestamptz
)
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    v_caller uuid := (SELECT auth.uid());
    v_status public.order_status;
    v_delivery_id uuid;
    v_updated_at timestamptz;
BEGIN
    IF v_caller IS NULL OR NOT private.is_active_delivery() THEN
        RAISE EXCEPTION 'ACCESS_DENIED' USING ERRCODE = '42501';
    END IF;

    IF p_latitude < -90 OR p_latitude > 90
       OR p_longitude < -180 OR p_longitude > 180 THEN
        RAISE EXCEPTION 'INVALID_ARGUMENT' USING ERRCODE = '22023';
    END IF;

    SELECT o.status, o.delivery_id
    INTO v_status, v_delivery_id
    FROM public.orders AS o
    WHERE o.id = p_order_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'ORDER_NOT_FOUND' USING ERRCODE = 'P0002';
    END IF;

    IF v_delivery_id IS DISTINCT FROM v_caller THEN
        RAISE EXCEPTION 'ACCESS_DENIED' USING ERRCODE = '42501';
    END IF;

    IF v_status NOT IN ('ASSIGNED'::public.order_status, 'PICKED_UP'::public.order_status) THEN
        RAISE EXCEPTION 'INVALID_STATUS' USING ERRCODE = '23514';
    END IF;

    v_updated_at := now();

    UPDATE public.orders AS o
    SET driver_latitude = p_latitude,
        driver_longitude = p_longitude,
        driver_location_updated_at = v_updated_at
    WHERE o.id = p_order_id
      AND o.delivery_id = v_caller
      AND o.status IN ('ASSIGNED'::public.order_status, 'PICKED_UP'::public.order_status);

    RETURN QUERY SELECT p_order_id, v_updated_at;
END;
$$;

REVOKE ALL ON FUNCTION public.update_delivery_status(uuid, public.order_status) FROM PUBLIC, anon;
REVOKE ALL ON FUNCTION public.update_driver_location(uuid, double precision, double precision) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.update_delivery_status(uuid, public.order_status) TO authenticated;
GRANT EXECUTE ON FUNCTION public.update_driver_location(uuid, double precision, double precision) TO authenticated;
