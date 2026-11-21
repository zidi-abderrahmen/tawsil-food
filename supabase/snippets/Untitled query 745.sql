SELECT
    id,
    role,
    status,
    CASE
        WHEN fcm_token IS NOT NULL
         AND btrim(fcm_token) <> ''
        THEN true
        ELSE false
    END AS has_fcm_token
FROM public.users
WHERE role = 'DELIVERY'
ORDER BY created_at DESC;