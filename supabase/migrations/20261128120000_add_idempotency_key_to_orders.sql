-- C-09 hardening: idempotency key for create_orders.
--
-- Prevents duplicate orders when the HTTP response is lost after the
-- transaction commits and the client retries the same call. The client
-- generates a unique key per checkout attempt and passes it to create_orders;
-- the function returns the existing orders if the key was already used.

ALTER TABLE public.orders
    ADD COLUMN idempotency_key text;

CREATE UNIQUE INDEX orders_idempotency_key_unique_idx
    ON public.orders (idempotency_key)
    WHERE idempotency_key IS NOT NULL;
