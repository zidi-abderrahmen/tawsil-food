-- Keep authorization helpers out of the PostgREST-exposed public schema.
CREATE SCHEMA IF NOT EXISTS private;
REVOKE ALL ON SCHEMA private FROM PUBLIC, anon;
GRANT USAGE ON SCHEMA private TO authenticated, service_role;

CREATE OR REPLACE FUNCTION private.is_active_user()
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $$
    SELECT EXISTS (
        SELECT 1
        FROM public.users AS u
        WHERE u.id = (SELECT auth.uid())
          AND u.status = 'ACTIVE'::public.user_status
    );
$$;

CREATE OR REPLACE FUNCTION private.is_admin()
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $$
    SELECT EXISTS (
        SELECT 1
        FROM public.users AS u
        WHERE u.id = (SELECT auth.uid())
          AND u.role = 'ADMIN'::public.user_role
          AND u.status = 'ACTIVE'::public.user_status
    );
$$;

CREATE OR REPLACE FUNCTION private.is_active_delivery()
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $$
    SELECT EXISTS (
        SELECT 1
        FROM public.users AS u
        WHERE u.id = (SELECT auth.uid())
          AND u.role = 'DELIVERY'::public.user_role
          AND u.status = 'ACTIVE'::public.user_status
    );
$$;

CREATE OR REPLACE FUNCTION private.owns_restaurant(
    p_restaurant_id uuid
)
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $$
    SELECT private.is_active_user()
       AND EXISTS (
           SELECT 1
           FROM public.restaurants AS r
           WHERE r.id = p_restaurant_id
             AND r.owner_id = (SELECT auth.uid())
       );
$$;

REVOKE ALL ON FUNCTION private.is_active_user()
FROM PUBLIC, anon;
REVOKE ALL ON FUNCTION private.is_admin()
FROM PUBLIC, anon;
REVOKE ALL ON FUNCTION private.is_active_delivery()
FROM PUBLIC, anon;
REVOKE ALL ON FUNCTION private.owns_restaurant(uuid)
FROM PUBLIC, anon;

GRANT EXECUTE ON FUNCTION private.is_active_user()
TO authenticated, service_role;
GRANT EXECUTE ON FUNCTION private.is_admin()
TO authenticated, service_role;
GRANT EXECUTE ON FUNCTION private.is_active_delivery()
TO authenticated, service_role;
GRANT EXECUTE ON FUNCTION private.owns_restaurant(uuid)
TO authenticated, service_role;

-- These public-schema helpers were callable as RPCs. Policies and triggers now
-- use the private versions instead.
REVOKE ALL ON FUNCTION public.current_user_role()
FROM PUBLIC, anon, authenticated;
REVOKE ALL ON FUNCTION public.is_admin()
FROM PUBLIC, anon, authenticated;
REVOKE ALL ON FUNCTION public.is_active_delivery()
FROM PUBLIC, anon, authenticated;
REVOKE ALL ON FUNCTION public.owns_restaurant(uuid)
FROM PUBLIC, anon, authenticated;

-- Keep pending users able to read their own profile, but not suspended users.
DROP POLICY IF EXISTS "users_select_own_or_admin" ON public.users;
CREATE POLICY "users_select_own_or_admin"
ON public.users
FOR SELECT
TO authenticated
USING (
    (id = (SELECT auth.uid()) AND status <> 'SUSPENDED'::public.user_status)
    OR private.is_admin()
);

DROP POLICY IF EXISTS "users_update_own_or_admin" ON public.users;
CREATE POLICY "users_update_own_or_admin"
ON public.users
FOR UPDATE
TO authenticated
USING (
    (id = (SELECT auth.uid()) AND status <> 'SUSPENDED'::public.user_status)
    OR private.is_admin()
)
WITH CHECK (
    (id = (SELECT auth.uid()) AND status <> 'SUSPENDED'::public.user_status)
    OR private.is_admin()
);

-- Status changes must go through the trusted status-management function.
REVOKE UPDATE (status) ON TABLE public.users FROM anon, authenticated;

CREATE OR REPLACE FUNCTION public.protect_user_role_and_status()
RETURNS trigger
LANGUAGE plpgsql
SECURITY INVOKER
SET search_path = ''
AS $$
BEGIN
    IF NEW.role IS DISTINCT FROM OLD.role THEN
        RAISE EXCEPTION 'Changing user role is forbidden'
            USING ERRCODE = '42501';
    END IF;

    IF NEW.status IS DISTINCT FROM OLD.status
       AND (SELECT auth.role()) IS DISTINCT FROM 'service_role'
       AND NOT private.is_admin() THEN
        RAISE EXCEPTION 'Only an active admin or trusted server can change user status'
            USING ERRCODE = '42501';
    END IF;

    RETURN NEW;
END;
$$;

CREATE OR REPLACE FUNCTION public.enforce_admin_restaurant_settings_update()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
BEGIN
    IF (
        NEW.owner_id IS DISTINCT FROM OLD.owner_id
        OR NEW.commission_rate IS DISTINCT FROM OLD.commission_rate
        OR NEW.delivery_fee IS DISTINCT FROM OLD.delivery_fee
    ) AND NOT private.is_admin() THEN
        RAISE EXCEPTION
            'Only an active admin can change restaurant ownership or financial settings'
            USING ERRCODE = '42501';
    END IF;

    RETURN NEW;
END;
$$;

DROP POLICY IF EXISTS "addresses_select" ON public.addresses;
CREATE POLICY "addresses_select"
ON public.addresses
FOR SELECT
TO authenticated
USING (
    private.is_active_user()
    AND (
        user_id = (SELECT auth.uid())
        OR private.is_admin()
        OR EXISTS (
            SELECT 1
            FROM public.orders AS o
            WHERE o.address_id = addresses.id
              AND o.delivery_id = (SELECT auth.uid())
              AND private.is_active_delivery()
        )
    )
);

DROP POLICY IF EXISTS "addresses_insert_own" ON public.addresses;
CREATE POLICY "addresses_insert_own"
ON public.addresses
FOR INSERT
TO authenticated
WITH CHECK (
    private.is_active_user()
    AND user_id = (SELECT auth.uid())
);

DROP POLICY IF EXISTS "addresses_update_own" ON public.addresses;
CREATE POLICY "addresses_update_own"
ON public.addresses
FOR UPDATE
TO authenticated
USING (
    private.is_active_user()
    AND user_id = (SELECT auth.uid())
)
WITH CHECK (
    private.is_active_user()
    AND user_id = (SELECT auth.uid())
);

DROP POLICY IF EXISTS "addresses_delete_own" ON public.addresses;
CREATE POLICY "addresses_delete_own"
ON public.addresses
FOR DELETE
TO authenticated
USING (
    private.is_active_user()
    AND user_id = (SELECT auth.uid())
);

DROP POLICY IF EXISTS "restaurants_select_authenticated" ON public.restaurants;
CREATE POLICY "restaurants_select_authenticated"
ON public.restaurants
FOR SELECT
TO authenticated
USING (
    private.is_active_user()
    AND (
        is_active = true
        OR owner_id = (SELECT auth.uid())
        OR private.is_admin()
    )
);

DROP POLICY IF EXISTS "restaurants_insert" ON public.restaurants;
CREATE POLICY "restaurants_insert"
ON public.restaurants
FOR INSERT
TO authenticated
WITH CHECK (
    private.is_active_user()
    AND private.is_admin()
);

DROP POLICY IF EXISTS "restaurants_update" ON public.restaurants;
CREATE POLICY "restaurants_update"
ON public.restaurants
FOR UPDATE
TO authenticated
USING (
    private.is_active_user()
    AND (
        owner_id = (SELECT auth.uid())
        OR private.is_admin()
    )
)
WITH CHECK (
    private.is_active_user()
    AND (
        owner_id = (SELECT auth.uid())
        OR private.is_admin()
    )
);

DROP POLICY IF EXISTS "restaurants_delete" ON public.restaurants;
CREATE POLICY "restaurants_delete"
ON public.restaurants
FOR DELETE
TO authenticated
USING (
    private.is_active_user()
    AND private.is_admin()
);

DROP POLICY IF EXISTS "categories_select_authenticated" ON public.categories;
CREATE POLICY "categories_select_authenticated"
ON public.categories
FOR SELECT
TO authenticated
USING (
    private.is_active_user()
    AND EXISTS (
        SELECT 1
        FROM public.restaurants AS r
        WHERE r.id = categories.restaurant_id
          AND (
              r.is_active = true
              OR r.owner_id = (SELECT auth.uid())
              OR private.is_admin()
          )
    )
);

DROP POLICY IF EXISTS "categories_insert" ON public.categories;
CREATE POLICY "categories_insert"
ON public.categories
FOR INSERT
TO authenticated
WITH CHECK (
    private.is_active_user()
    AND (
        private.owns_restaurant(restaurant_id)
        OR private.is_admin()
    )
);

DROP POLICY IF EXISTS "categories_update" ON public.categories;
CREATE POLICY "categories_update"
ON public.categories
FOR UPDATE
TO authenticated
USING (
    private.is_active_user()
    AND (
        private.owns_restaurant(restaurant_id)
        OR private.is_admin()
    )
)
WITH CHECK (
    private.is_active_user()
    AND (
        private.owns_restaurant(restaurant_id)
        OR private.is_admin()
    )
);

DROP POLICY IF EXISTS "categories_delete" ON public.categories;
CREATE POLICY "categories_delete"
ON public.categories
FOR DELETE
TO authenticated
USING (
    private.is_active_user()
    AND (
        private.owns_restaurant(restaurant_id)
        OR private.is_admin()
    )
);

DROP POLICY IF EXISTS "menu_items_select_authenticated" ON public.menu_items;
CREATE POLICY "menu_items_select_authenticated"
ON public.menu_items
FOR SELECT
TO authenticated
USING (
    private.is_active_user()
    AND EXISTS (
        SELECT 1
        FROM public.categories AS c
        JOIN public.restaurants AS r ON r.id = c.restaurant_id
        WHERE c.id = menu_items.category_id
          AND (
              r.is_active = true
              OR r.owner_id = (SELECT auth.uid())
              OR private.is_admin()
          )
    )
);

DROP POLICY IF EXISTS "menu_items_insert" ON public.menu_items;
CREATE POLICY "menu_items_insert"
ON public.menu_items
FOR INSERT
TO authenticated
WITH CHECK (
    private.is_active_user()
    AND EXISTS (
        SELECT 1
        FROM public.categories AS c
        WHERE c.id = menu_items.category_id
          AND (
              private.owns_restaurant(c.restaurant_id)
              OR private.is_admin()
          )
    )
);

DROP POLICY IF EXISTS "menu_items_update" ON public.menu_items;
CREATE POLICY "menu_items_update"
ON public.menu_items
FOR UPDATE
TO authenticated
USING (
    private.is_active_user()
    AND EXISTS (
        SELECT 1
        FROM public.categories AS c
        WHERE c.id = menu_items.category_id
          AND (
              private.owns_restaurant(c.restaurant_id)
              OR private.is_admin()
          )
    )
)
WITH CHECK (
    private.is_active_user()
    AND EXISTS (
        SELECT 1
        FROM public.categories AS c
        WHERE c.id = menu_items.category_id
          AND (
              private.owns_restaurant(c.restaurant_id)
              OR private.is_admin()
          )
    )
);

DROP POLICY IF EXISTS "menu_items_delete" ON public.menu_items;
CREATE POLICY "menu_items_delete"
ON public.menu_items
FOR DELETE
TO authenticated
USING (
    private.is_active_user()
    AND EXISTS (
        SELECT 1
        FROM public.categories AS c
        WHERE c.id = menu_items.category_id
          AND (
              private.owns_restaurant(c.restaurant_id)
              OR private.is_admin()
          )
    )
);

DROP POLICY IF EXISTS "orders_select_authorized" ON public.orders;
CREATE POLICY "orders_select_authorized"
ON public.orders
FOR SELECT
TO authenticated
USING (
    private.is_active_user()
    AND (
        client_id = (SELECT auth.uid())
        OR EXISTS (
            SELECT 1
            FROM public.restaurants AS r
            WHERE r.id = orders.restaurant_id
              AND r.owner_id = (SELECT auth.uid())
        )
        OR private.is_admin()
        OR (
            private.is_active_delivery()
            AND (
                status = 'AVAILABLE_FOR_DELIVERY'::public.order_status
                OR delivery_id = (SELECT auth.uid())
            )
        )
    )
);

DROP POLICY IF EXISTS "order_items_select_authorized" ON public.order_items;
CREATE POLICY "order_items_select_authorized"
ON public.order_items
FOR SELECT
TO authenticated
USING (
    private.is_active_user()
    AND EXISTS (
        SELECT 1
        FROM public.orders AS o
        WHERE o.id = order_items.order_id
          AND (
              o.client_id = (SELECT auth.uid())
              OR EXISTS (
                  SELECT 1
                  FROM public.restaurants AS r
                  WHERE r.id = o.restaurant_id
                    AND r.owner_id = (SELECT auth.uid())
              )
              OR private.is_admin()
              OR (
                  private.is_active_delivery()
                  AND (
                      o.status = 'AVAILABLE_FOR_DELIVERY'::public.order_status
                      OR o.delivery_id = (SELECT auth.uid())
                  )
              )
          )
    )
);

CREATE OR REPLACE VIEW public.driver_customer_details
WITH (security_barrier = true)
AS
SELECT
    u.id,
    u.nom,
    u.prenom,
    u.telephone
FROM public.users AS u
WHERE private.is_active_delivery()
  AND EXISTS (
      SELECT 1
      FROM public.orders AS o
      WHERE o.client_id = u.id
        AND o.delivery_id = (SELECT auth.uid())
  );

ALTER VIEW public.driver_customer_details OWNER TO postgres;
GRANT SELECT ON public.driver_customer_details TO authenticated;
