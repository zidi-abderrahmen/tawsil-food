-- Day 10: order notification webhook.
--
-- Sends committed order changes to the `notify-order-status` Edge Function with
-- pg_net. The function URL and the shared secret are read from Supabase Vault at
-- runtime, so no credential is stored in this migration or in the repository.
--
-- pg_net requests are asynchronous: a notification failure can never roll back
-- or alter an order transaction.

CREATE EXTENSION IF NOT EXISTS pg_net WITH SCHEMA extensions;

CREATE OR REPLACE FUNCTION private.notify_order_status_webhook()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    v_url text;
    v_secret text;
    v_payload jsonb;
BEGIN
    SELECT decrypted_secret
    INTO v_url
    FROM vault.decrypted_secrets
    WHERE name = 'fcm_webhook_url'
    LIMIT 1;

    SELECT decrypted_secret
    INTO v_secret
    FROM vault.decrypted_secrets
    WHERE name = 'fcm_webhook_secret'
    LIMIT 1;

    IF v_url IS NULL OR v_secret IS NULL THEN
        RAISE WARNING 'Order notification webhook is not configured (missing Vault secrets).';
        RETURN NEW;
    END IF;

    v_payload := jsonb_build_object(
        'type', TG_OP,
        'record', jsonb_build_object(
            'id', NEW.id,
            'status', NEW.status,
            'client_id', NEW.client_id,
            'delivery_id', NEW.delivery_id,
            'restaurant_id', NEW.restaurant_id,
            'rejection_reason', NEW.rejection_reason,
            'total_price', NEW.total_price
        ),
        'old_record', CASE
            WHEN TG_OP = 'UPDATE' THEN jsonb_build_object('status', OLD.status)
            ELSE NULL
        END
    );

    PERFORM net.http_post(
        url := v_url,
        body := v_payload,
        headers := jsonb_build_object(
            'Content-Type', 'application/json',
            'x-webhook-secret', v_secret
        ),
        timeout_milliseconds := 5000
    );

    RETURN NEW;
END;
$$;

REVOKE ALL ON FUNCTION private.notify_order_status_webhook()
FROM PUBLIC, anon, authenticated;

-- A newly created order notifies the client.
CREATE TRIGGER notify_order_created
AFTER INSERT ON public.orders
FOR EACH ROW
EXECUTE FUNCTION private.notify_order_status_webhook();

-- Status changes notify the client or the active delivery partners.
CREATE TRIGGER notify_order_status_changed
AFTER UPDATE OF status ON public.orders
FOR EACH ROW
WHEN (OLD.status IS DISTINCT FROM NEW.status)
EXECUTE FUNCTION private.notify_order_status_webhook();
