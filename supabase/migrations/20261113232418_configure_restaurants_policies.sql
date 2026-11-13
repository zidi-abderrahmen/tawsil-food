-- RESTAURANTS

-- Keep the public catalogue policy separate so anon does not need EXECUTE
-- permission on the private is_admin() helper.
CREATE POLICY "restaurants_select_public"
ON public.restaurants
FOR SELECT
TO anon
USING (
    is_active = true
);

CREATE POLICY "restaurants_select_authenticated"
ON public.restaurants
FOR SELECT
TO authenticated
USING (
    is_active = true
    OR owner_id = (SELECT auth.uid())
    OR (SELECT public.is_admin())
);

-- Restaurant ownership is assigned through the controlled admin workflow.
CREATE POLICY "restaurants_insert"
ON public.restaurants
FOR INSERT
TO authenticated
WITH CHECK (
    (SELECT public.is_admin())
);

CREATE POLICY "restaurants_update"
ON public.restaurants
FOR UPDATE
TO authenticated
USING (
    owner_id = (SELECT auth.uid())
    OR (SELECT public.is_admin())
)
WITH CHECK (
    owner_id = (SELECT auth.uid())
    OR (SELECT public.is_admin())
);

CREATE POLICY "restaurants_delete"
ON public.restaurants
FOR DELETE
TO authenticated
USING (
    (SELECT public.is_admin())
);

-- Restrict updates to mutable columns; the trigger below makes ownership and
-- financial changes admin-only.
REVOKE UPDATE ON public.restaurants FROM anon, authenticated;

GRANT UPDATE (
    nom,
    description,
    adresse,
    logo_url,
    cover_url,
    owner_id,
    latitude,
    longitude,
    commission_rate,
    delivery_fee,
    is_active
)
ON public.restaurants TO authenticated;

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
    ) AND NOT public.is_admin() THEN
        RAISE EXCEPTION
            'Only an active admin can change restaurant ownership or financial settings'
            USING ERRCODE = '42501';
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER enforce_admin_restaurant_settings_update
BEFORE UPDATE OF owner_id, commission_rate, delivery_fee
ON public.restaurants
FOR EACH ROW
EXECUTE FUNCTION public.enforce_admin_restaurant_settings_update();
