-- C-11: client cancel a not-yet-accepted order.
--
-- The caller must be an authenticated, active CLIENT who owns the order, and
-- the order must still be CREATED when the update is applied. The conditional
-- update makes a concurrent restaurant acceptance win cleanly instead of being
-- overwritten by a late cancellation.
--
-- See docs/rpc-contracts.md for the contract.

CREATE OR REPLACE FUNCTION public.cancel_order(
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
    v_client_id uuid := (SELECT auth.uid());
    v_owner_id uuid;
    v_status public.order_status;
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

    SELECT o.client_id, o.status
    INTO v_owner_id, v_status
    FROM public.orders AS o
    WHERE o.id = p_order_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'ORDER_NOT_FOUND' USING ERRCODE = 'P0002';
    END IF;

    IF v_owner_id <> v_client_id THEN
        RAISE EXCEPTION 'ACCESS_DENIED' USING ERRCODE = '42501';
    END IF;

    IF v_status <> 'CREATED'::public.order_status THEN
        RAISE EXCEPTION 'INVALID_TRANSITION' USING ERRCODE = '23514';
    END IF;

    -- Re-check the status in the UPDATE so a restaurant acceptance committed
    -- between the read above and this statement is never overwritten.
    UPDATE public.orders AS o
    SET status = 'CANCELLED'::public.order_status
    WHERE o.id = p_order_id
      AND o.client_id = v_client_id
      AND o.status = 'CREATED'::public.order_status;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'INVALID_TRANSITION' USING ERRCODE = '23514';
    END IF;

    RETURN QUERY
    SELECT o.id, o.status
    FROM public.orders AS o
    WHERE o.id = p_order_id;
END;
$$;

REVOKE ALL ON FUNCTION public.cancel_order(uuid)
FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.cancel_order(uuid)
TO authenticated;
