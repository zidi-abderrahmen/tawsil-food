CREATE OR REPLACE FUNCTION public.handle_new_user_profile()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
BEGIN
    IF (NEW.raw_user_meta_data ->> 'signup_role') = 'CLIENT' THEN
        INSERT INTO public.users (id, nom, prenom, email, telephone, role, status)
        VALUES (
            NEW.id,
            COALESCE(NULLIF(TRIM(NEW.raw_user_meta_data ->> 'last_name'), ''), 'Client'),
            COALESCE(NULLIF(TRIM(NEW.raw_user_meta_data ->> 'first_name'), ''), 'Client'),
            NEW.email,
            NULLIF(TRIM(NEW.raw_user_meta_data ->> 'phone'), ''),
            'CLIENT',
            'ACTIVE'
        )
        ON CONFLICT (id) DO NOTHING;
    ELSIF (NEW.raw_user_meta_data ->> 'signup_role') = 'DELIVERY' THEN
        INSERT INTO public.users (id, nom, prenom, email, telephone, role, status)
        VALUES (
            NEW.id,
            COALESCE(NULLIF(TRIM(NEW.raw_user_meta_data ->> 'last_name'), ''), 'Livreur'),
            COALESCE(NULLIF(TRIM(NEW.raw_user_meta_data ->> 'first_name'), ''), 'Livreur'),
            NEW.email,
            NULLIF(TRIM(NEW.raw_user_meta_data ->> 'phone'), ''),
            'DELIVERY',
            'PENDING'
        )
        ON CONFLICT (id) DO NOTHING;
    END IF;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS on_auth_user_created_client_profile ON auth.users;
DROP TRIGGER IF EXISTS on_auth_user_created_user_profile ON auth.users;

CREATE TRIGGER on_auth_user_created_user_profile
AFTER INSERT ON auth.users
FOR EACH ROW
EXECUTE FUNCTION public.handle_new_user_profile();
