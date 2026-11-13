-- Authorization helper functions

CREATE OR REPLACE FUNCTION public.current_user_role()
RETURNS public.user_role
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $$
    SELECT u.role
    FROM public.users AS u
    WHERE u.id = (SELECT auth.uid())
    LIMIT 1;
$$;


CREATE OR REPLACE FUNCTION public.is_admin()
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


CREATE OR REPLACE FUNCTION public.is_active_delivery()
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


CREATE OR REPLACE FUNCTION public.owns_restaurant(
    p_restaurant_id uuid
)
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $$
    SELECT EXISTS (
        SELECT 1
        FROM public.restaurants AS r
        WHERE r.id = p_restaurant_id
          AND r.owner_id = (SELECT auth.uid())
    );
$$;


-- Do not expose these helpers as general-purpose public RPCs.
REVOKE ALL ON FUNCTION public.current_user_role()
FROM PUBLIC, anon;

REVOKE ALL ON FUNCTION public.is_admin()
FROM PUBLIC, anon;

REVOKE ALL ON FUNCTION public.is_active_delivery()
FROM PUBLIC, anon;

REVOKE ALL ON FUNCTION public.owns_restaurant(uuid)
FROM PUBLIC, anon;

GRANT EXECUTE ON FUNCTION public.current_user_role()
TO authenticated;

GRANT EXECUTE ON FUNCTION public.is_admin()
TO authenticated;

GRANT EXECUTE ON FUNCTION public.is_active_delivery()
TO authenticated;

GRANT EXECUTE ON FUNCTION public.owns_restaurant(uuid)
TO authenticated;
