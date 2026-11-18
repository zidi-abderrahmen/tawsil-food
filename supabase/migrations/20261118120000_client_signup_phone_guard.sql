-- C-07: prevent duplicate phone numbers at client signup.
--
-- The Client app calls `is_phone_registered` before creating the auth user to
-- show a clear French message. That pre-check is a user-experience helper only:
-- the unique index below is the enforcement boundary, so a concurrent signup
-- cannot create two profiles with the same number.
--
-- The migration intentionally fails when existing profiles already share a phone
-- number. Resolve them first with the query documented in
-- docs/ai/CURRENT_TASK.md (list duplicates, then delete/fix the test accounts).

-- Normalizes numbers to digits so client input, the trigger and the unique
-- index all compare the same value.
CREATE OR REPLACE FUNCTION public.normalize_phone(p_phone TEXT)
RETURNS TEXT
LANGUAGE sql
IMMUTABLE
SET search_path = public
AS $$
    SELECT NULLIF(regexp_replace(COALESCE(p_phone, ''), '[^0-9]', '', 'g'), '');
$$;

-- Pure, side-effect-free helper. It stays executable by every role because the
-- unique index expression below invokes it while rows are written (including by
-- backend/service-role maintenance).

DO $$
DECLARE
    duplicate_count INTEGER;
BEGIN
    SELECT count(*)
    INTO duplicate_count
    FROM (
        SELECT public.normalize_phone(telephone)
        FROM public.users
        WHERE telephone IS NOT NULL
        GROUP BY 1
        HAVING count(*) > 1
    ) duplicates;

    IF duplicate_count > 0 THEN
        RAISE EXCEPTION
            'Cannot create the unique phone index: % duplicate phone number(s) already exist in public.users. Resolve them first.',
            duplicate_count;
    END IF;
END;
$$;

CREATE UNIQUE INDEX IF NOT EXISTS users_telephone_unique
    ON public.users (public.normalize_phone(telephone))
    WHERE telephone IS NOT NULL;

-- Backend duplicate check used by the registration screen before signup.
-- Returns only a boolean and never exposes profile rows.
CREATE OR REPLACE FUNCTION public.is_phone_registered(p_phone TEXT)
RETURNS BOOLEAN
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public
AS $$
    SELECT EXISTS (
        SELECT 1
        FROM public.users
        WHERE public.normalize_phone(telephone)
            = public.normalize_phone(p_phone)
    );
$$;

REVOKE ALL ON FUNCTION public.is_phone_registered(TEXT) FROM public;
GRANT EXECUTE ON FUNCTION public.is_phone_registered(TEXT) TO anon, authenticated;

COMMENT ON FUNCTION public.is_phone_registered(TEXT) IS
    'C-07: tells the Client registration screen whether a phone number already belongs to a profile. The users_telephone_unique index remains the enforcement boundary.';
