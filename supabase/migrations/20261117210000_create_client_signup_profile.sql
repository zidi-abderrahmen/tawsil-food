CREATE OR REPLACE FUNCTION public.handle_new_client_user()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
BEGIN
    IF (NEW.raw_user_meta_data ->> 'signup_role') IS DISTINCT FROM 'CLIENT' THEN
        RETURN NEW;
    END IF;

    INSERT INTO public.users (
        id,
        nom,
        prenom,
        email,
        telephone,
        role,
        status
    )
    VALUES (
        NEW.id,
        COALESCE(NULLIF(TRIM(NEW.raw_user_meta_data ->> 'last_name'), ''), 'Client'),
        COALESCE(NULLIF(TRIM(NEW.raw_user_meta_data ->> 'first_name'), ''), 'Client'),
        NEW.email,
        NULLIF(TRIM(NEW.raw_user_meta_data ->> 'phone'), ''),
        'CLIENT',
        'ACTIVE'
    );

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS on_auth_user_created_client_profile ON auth.users;

CREATE TRIGGER on_auth_user_created_client_profile
AFTER INSERT ON auth.users
FOR EACH ROW
EXECUTE FUNCTION public.handle_new_client_user();

INSERT INTO public.users (
    id,
    nom,
    prenom,
    email,
    telephone,
    role,
    status
)
SELECT
    au.id,
    COALESCE(NULLIF(TRIM(au.raw_user_meta_data ->> 'last_name'), ''), 'Client'),
    COALESCE(NULLIF(TRIM(au.raw_user_meta_data ->> 'first_name'), ''), 'Client'),
    au.email,
    NULLIF(TRIM(au.raw_user_meta_data ->> 'phone'), ''),
    'CLIENT',
    'ACTIVE'
FROM auth.users AS au
WHERE au.raw_user_meta_data ->> 'signup_role' = 'CLIENT'
ON CONFLICT (id) DO NOTHING;
