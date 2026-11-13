-- Protect user roles and statuses

-- Replace the status-only guard from the users migration with a guard that
-- also forbids role changes.
DROP TRIGGER IF EXISTS enforce_admin_user_status_update
ON public.users;

DROP FUNCTION IF EXISTS public.enforce_admin_user_status_update();

CREATE OR REPLACE FUNCTION public.protect_user_role_and_status()
RETURNS trigger
LANGUAGE plpgsql
SECURITY INVOKER
SET search_path = ''
AS $$
BEGIN
    IF NEW.role IS DISTINCT FROM OLD.role THEN
        RAISE EXCEPTION 'Changing user role is forbidden';
    END IF;

    IF NEW.status IS DISTINCT FROM OLD.status
       AND NOT public.is_admin() THEN
        RAISE EXCEPTION 'Only ADMIN can change user status';
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER protect_user_role_and_status
BEFORE UPDATE ON public.users
FOR EACH ROW
EXECUTE FUNCTION public.protect_user_role_and_status();
