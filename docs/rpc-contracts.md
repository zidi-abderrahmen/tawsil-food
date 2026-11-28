# Order RPC Contracts

These are contracts, not implementations. They follow the TawsilFood Cahier des Charges, especially sections 6.5 and 9.2–9.8. The database transition and `updated_at` triggers remain authoritative for all order updates.

## Shared security and behavior

- Derive the caller from `auth.uid()`; never accept a caller/user ID as an authorization input.
- Require the caller's `public.users` record to have the expected role and `status = 'ACTIVE'`. Delivery operations require an active `DELIVERY` account.
- The Cahier grants order mutations to the customer, the owning restaurant, or the assigned active driver as described below. `ADMIN` can read all orders but has no order-mutation RPC permission specified.
- Use `SECURITY DEFINER` only where needed to perform writes despite revoked direct DML. Set `search_path = ''`, schema-qualify every object, and explicitly check role, account status, row ownership, and current order status inside each function.
- Revoke execution from `PUBLIC` and `anon`; grant `EXECUTE` to `authenticated`. Do not expose a generic write function.
- Use transactions for multi-row changes. Return minimal results (IDs, resulting status, and relevant totals), not unrestricted table rows.
- Suggested stable errors: `28000 AUTH_REQUIRED`; `42501 ACCESS_DENIED`; `P0002 ORDER_NOT_FOUND`; `22023 INVALID_ARGUMENT`; `23514 INVALID_TRANSITION`; and `P0001` for named business conflicts such as `ORDER_ALREADY_TAKEN` or `MENU_ITEM_UNAVAILABLE`.
- Status changes must follow section 9.2. The database transition trigger rejects invalid changes; RPCs must additionally validate the caller and operation-specific rules.
- Realtime and push notifications are downstream effects of committed database changes; notification delivery must not cause the order transaction to partially commit.

## Contracts

### `restaurant_accept_order`

- **Parameters:** `p_order_id uuid`
- **Caller:** Authenticated, active `RESTAURANT_OWNER` who owns the order's restaurant.
- **Validations:** Order exists, belongs to the caller's restaurant, and is `CREATED`.
- **Database changes:** In one transaction, update `CREATED → ACCEPTED → AVAILABLE_FOR_DELIVERY` using two sequential status updates so both section 9.2 transitions are checked. The `updated_at` trigger updates the timestamp.
- **Returns:** Order ID and final status (`AVAILABLE_FOR_DELIVERY`).
- **Errors:** `AUTH_REQUIRED`, `ACCESS_DENIED`, `ORDER_NOT_FOUND`, `INVALID_TRANSITION`.

### `restaurant_reject_order`

- **Parameters:** `p_order_id uuid`, `p_reason text`
- **Caller:** Authenticated, active `RESTAURANT_OWNER` who owns the order's restaurant.
- **Validations:** Reason is not blank after trimming; order exists, belongs to the caller's restaurant, and is `CREATED`.
- **Database changes:** Set `rejection_reason` and transition `CREATED → REJECTED`. The table constraint also requires a nonblank rejection reason.
- **Returns:** Order ID, `REJECTED` status, and stored rejection reason.
- **Errors:** `AUTH_REQUIRED`, `ACCESS_DENIED`, `ORDER_NOT_FOUND`, `INVALID_ARGUMENT`, `INVALID_TRANSITION`.

### `create_orders`

- **Parameters:** `p_address_id uuid`, `p_items jsonb` — a non-empty array of `{ "menu_item_id": uuid, "quantity": positive_integer }`, and optional `p_idempotency_key text` — a client-generated key that makes the call idempotent. No caller ID, prices, fees, commissions, or status are accepted.
- **Caller:** Authenticated, active `CLIENT`.
- **Validations:** Address belongs to the caller; every item exists, is available, and belongs to an active restaurant; quantity is a positive integer; all required restaurant pricing settings are configured. Validate the entire cart before committing. When `p_idempotency_key` is provided and orders with that key already exist for the caller, those existing orders are returned and no new orders are created.
- **Database changes:** Group items by restaurant and create one `CREATED` order per restaurant, all using the selected address, plus the corresponding `order_items`, in one transaction. Each created order stores `idempotency_key`. If any restaurant group fails, create none.
- **Pricing:** Snapshot current menu prices. For each line, `commission_amount = quantity × unit price × commission_rate`; `subtotal = sum(quantity × unit price)`; `total_price = subtotal + delivery_fee`; `platform_profit = sum(commission_amount)`. Monetary values use three decimal places. Prices and totals are calculated by the database, never trusted from the client.
- **Returns:** One result per created order with order ID, restaurant ID, status, subtotal, delivery fee, total, and platform profit.
- **Errors:** `AUTH_REQUIRED`, `ACCESS_DENIED`, `ADDRESS_NOT_OWNED`, `INVALID_ARGUMENT`, `MENU_ITEM_UNAVAILABLE`, `RESTAURANT_INACTIVE`, `PRICING_NOT_CONFIGURED`. Any error rolls back all orders and items.

### `cancel_order`

- **Parameters:** `p_order_id uuid`
- **Caller:** Authenticated, active `CLIENT` who owns the order.
- **Validations:** Order exists, belongs to the caller, and remains `CREATED` when the update is applied.
- **Database changes:** Transition `CREATED → CANCELLED`. Use a conditional update or row lock so a concurrent restaurant acceptance wins cleanly; do not cancel an already accepted order.
- **Returns:** Order ID and `CANCELLED` status.
- **Errors:** `AUTH_REQUIRED`, `ACCESS_DENIED`, `ORDER_NOT_FOUND`, `INVALID_TRANSITION`.

### `accept_delivery`

- **Parameters:** `p_order_id uuid`
- **Caller:** Authenticated, active `DELIVERY`.
- **Validations:** Order is `AVAILABLE_FOR_DELIVERY` and `delivery_id IS NULL` at the time of assignment.
- **Database changes:** Perform an atomic conditional update setting `delivery_id = auth.uid()` and `status = 'ASSIGNED'`. Exactly one concurrent driver may succeed. The transition and `updated_at` triggers apply.
- **Returns:** Order ID, `ASSIGNED` status, and assigned delivery ID.
- **Errors:** `AUTH_REQUIRED`, `ACCESS_DENIED`, `ORDER_NOT_FOUND`, `ORDER_ALREADY_TAKEN`, `INVALID_TRANSITION`.

### `update_delivery_status`

- **Parameters:** `p_order_id uuid`, `p_new_status public.order_status`
- **Caller:** Authenticated, active `DELIVERY` assigned to the order.
- **Validations:** The caller is the order's `delivery_id`. Only `PICKED_UP` from `ASSIGNED`, or `DELIVERED` from `PICKED_UP`, is accepted. The caller cannot set `ASSIGNED`, `ACCEPTED`, or another status through this RPC.
- **Database changes:** Update the status in one conditional statement. The transition trigger and `updated_at` trigger apply. GPS sharing should stop after `DELIVERED`.
- **Returns:** Order ID and resulting status.
- **Errors:** `AUTH_REQUIRED`, `ACCESS_DENIED`, `ORDER_NOT_FOUND`, `INVALID_ARGUMENT`, `INVALID_TRANSITION`.

### `update_driver_location`

- **Parameters:** `p_order_id uuid`, `p_latitude double precision`, `p_longitude double precision`
- **Caller:** Authenticated, active `DELIVERY` assigned to the order.
- **Validations:** Caller matches `delivery_id`; status is `ASSIGNED` or `PICKED_UP`; latitude is between `-90` and `90`, and longitude between `-180` and `180`. The application requests location only with the driver's consent and during an active delivery.
- **Database changes:** Set `driver_latitude`, `driver_longitude`, and `driver_location_updated_at` on the order. Do not change order status.
- **Returns:** Order ID and location timestamp; return coordinates only if needed by the calling driver.
- **Errors:** `AUTH_REQUIRED`, `ACCESS_DENIED`, `ORDER_NOT_FOUND`, `INVALID_ARGUMENT`, `INVALID_STATUS`.

## Implementation checks

1. Implement each function in its own reviewed migration; preserve these signatures unless the clients are updated with the contract.
2. Verify privileges (`PUBLIC`/`anon` revoked, intended authenticated grants only) and verify each security-definer function's owner and fixed search path.
3. Test every allowed transition, an invalid transition, wrong-role and inactive accounts, cross-owner IDs, missing rows, and concurrent calls to `accept_delivery`.
4. Test that a mixed-restaurant `create_orders` call commits all grouped orders or none, and that all prices are derived from database records.
