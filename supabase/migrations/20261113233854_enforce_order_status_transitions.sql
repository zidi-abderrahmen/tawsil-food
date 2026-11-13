-- Enforce the order lifecycle.
-- Actor authorization remains the responsibility of the order RPC functions.

CREATE OR REPLACE FUNCTION public.enforce_order_status_transition()
RETURNS trigger
LANGUAGE plpgsql
SECURITY INVOKER
SET search_path = ''
AS $$
BEGIN
    IF NEW.status IS NOT DISTINCT FROM OLD.status THEN
        RETURN NEW;
    END IF;

    IF NOT (
        (
            OLD.status = 'CREATED'::public.order_status
            AND NEW.status IN (
                'ACCEPTED'::public.order_status,
                'REJECTED'::public.order_status,
                'CANCELLED'::public.order_status
            )
        )
        OR (
            OLD.status = 'ACCEPTED'::public.order_status
            AND NEW.status = 'AVAILABLE_FOR_DELIVERY'::public.order_status
        )
        OR (
            OLD.status = 'AVAILABLE_FOR_DELIVERY'::public.order_status
            AND NEW.status = 'ASSIGNED'::public.order_status
        )
        OR (
            OLD.status = 'ASSIGNED'::public.order_status
            AND NEW.status = 'PICKED_UP'::public.order_status
        )
        OR (
            OLD.status = 'PICKED_UP'::public.order_status
            AND NEW.status = 'DELIVERED'::public.order_status
        )
    ) THEN
        RAISE EXCEPTION 'Invalid order status transition: % -> %',
            OLD.status,
            NEW.status
            USING ERRCODE = '23514';
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER enforce_order_status_transition
BEFORE UPDATE OF status ON public.orders
FOR EACH ROW
EXECUTE FUNCTION public.enforce_order_status_transition();
