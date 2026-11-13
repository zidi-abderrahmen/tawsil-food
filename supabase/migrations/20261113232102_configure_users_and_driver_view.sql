-- USERS

CREATE POLICY "users_select_own_or_admin"
ON public.users
FOR SELECT
TO authenticated
USING (
    id = (SELECT auth.uid())
    OR public.is_admin()
);

CREATE POLICY "users_update_own_or_admin"
ON public.users
FOR UPDATE
TO authenticated
USING (
    id = (SELECT auth.uid())
    OR public.is_admin()
)
WITH CHECK (
    id = (SELECT auth.uid())
    OR public.is_admin()
);

-- Remove broad update permission
REVOKE UPDATE ON public.users FROM anon, authenticated;

-- Users can update their personal information.
GRANT UPDATE (
    nom,
    prenom,
    telephone,
    fcm_token
)
ON public.users TO authenticated;

-- The trigger below restricts status changes to active admins.
GRANT UPDATE (status)
ON public.users TO authenticated;

CREATE OR REPLACE FUNCTION public.enforce_admin_user_status_update()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
BEGIN
    IF NEW.status IS DISTINCT FROM OLD.status
       AND NOT public.is_admin() THEN
        RAISE EXCEPTION 'Only an active admin can change user status'
            USING ERRCODE = '42501';
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER enforce_admin_user_status_update
BEFORE UPDATE OF status ON public.users
FOR EACH ROW
EXECUTE FUNCTION public.enforce_admin_user_status_update();

-- Account creation is handled through controlled signup or server-side flows.
-- No INSERT policy is created for public.users.

-- Drivers can see only the limited details of customers on their assigned orders.
CREATE OR REPLACE VIEW public.driver_customer_details
WITH (security_barrier = true)
AS
SELECT
    u.id,
    u.nom,
    u.prenom,
    u.telephone
FROM public.users AS u
WHERE EXISTS (
    SELECT 1
    FROM public.orders AS o
    WHERE o.client_id = u.id
      AND o.delivery_id = (SELECT auth.uid())
);

-- This view intentionally uses its trusted owner's permissions for the underlying
-- users/orders lookups; its WHERE clause limits rows to the caller's assigned orders.
ALTER VIEW public.driver_customer_details OWNER TO postgres;

GRANT SELECT ON public.driver_customer_details
TO authenticated;
