-- Fix: idempotency unique index blocked multi-restaurant checkouts.
--
-- create_orders inserts one order per restaurant, all sharing the single
-- idempotency key generated per checkout attempt. The original unique index
-- on (idempotency_key) alone rejected the second restaurant's insert with
-- 23505, rolling back the whole transaction. A multi-restaurant cart could
-- therefore never be confirmed.
--
-- The index is widened to (idempotency_key, restaurant_id): it still
-- guarantees at most one order per restaurant for a given key (idempotent
-- replay returns the existing orders), while allowing one order per
-- restaurant within the same multi-restaurant checkout.

DROP INDEX IF EXISTS public.orders_idempotency_key_unique_idx;

CREATE UNIQUE INDEX orders_idempotency_key_restaurant_unique_idx
    ON public.orders (idempotency_key, restaurant_id)
    WHERE idempotency_key IS NOT NULL;