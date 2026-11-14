CREATE OR REPLACE FUNCTION public.admin_dashboard_summary()
RETURNS jsonb
LANGUAGE plpgsql
STABLE
SECURITY INVOKER
SET search_path = ''
AS $$
DECLARE
    order_counts jsonb;
    user_counts jsonb;
    active_restaurants bigint;
    pending_delivery_accounts bigint;
    platform_profit_total text;
    recent_orders jsonb;
BEGIN
    IF NOT private.is_admin() THEN
        RAISE EXCEPTION 'An active admin account is required'
            USING ERRCODE = '42501';
    END IF;

    SELECT jsonb_object_agg(status::text, total)
    INTO order_counts
    FROM (
        SELECT statuses.status, count(o.id) AS total
        FROM unnest(enum_range(NULL::public.order_status)) AS statuses(status)
        LEFT JOIN public.orders AS o ON o.status = statuses.status
        GROUP BY statuses.status
    ) AS order_totals;

    SELECT jsonb_object_agg(role::text, statuses)
    INTO user_counts
    FROM (
        SELECT role, jsonb_object_agg(status::text, total) AS statuses
        FROM (
            SELECT roles.role, statuses.status, count(u.id) AS total
            FROM unnest(enum_range(NULL::public.user_role)) AS roles(role)
            CROSS JOIN unnest(enum_range(NULL::public.user_status)) AS statuses(status)
            LEFT JOIN public.users AS u
                ON u.role = roles.role
               AND u.status = statuses.status
            GROUP BY roles.role, statuses.status
        ) AS user_status_totals
        GROUP BY role
    ) AS user_role_totals;

    SELECT count(*)
    INTO active_restaurants
    FROM public.restaurants
    WHERE is_active IS TRUE;

    SELECT count(*)
    INTO pending_delivery_accounts
    FROM public.users
    WHERE role = 'DELIVERY'::public.user_role
      AND status = 'PENDING'::public.user_status;

    SELECT COALESCE(sum(o.platform_profit)::text, '0.000')
    INTO platform_profit_total
    FROM public.orders AS o;

    SELECT COALESCE(
        jsonb_agg(
            jsonb_build_object(
                'id', recent.id,
                'status', recent.status,
                'created_at', recent.created_at,
                'total_price', recent.total_price,
                'restaurant_name', recent.restaurant_name,
                'client_name', recent.client_name
            )
            ORDER BY recent.created_at DESC NULLS LAST, recent.id DESC
        ),
        '[]'::jsonb
    )
    INTO recent_orders
    FROM (
        SELECT
            o.id,
            o.status::text AS status,
            o.created_at,
            o.total_price::text AS total_price,
            r.nom AS restaurant_name,
            concat_ws(' ', u.prenom, u.nom) AS client_name
        FROM public.orders AS o
        JOIN public.restaurants AS r ON r.id = o.restaurant_id
        JOIN public.users AS u ON u.id = o.client_id
        ORDER BY o.created_at DESC NULLS LAST, o.id DESC
        LIMIT 5
    ) AS recent;

    RETURN jsonb_build_object(
        'order_counts', order_counts,
        'user_counts', user_counts,
        'active_restaurants', active_restaurants,
        'pending_delivery_accounts', pending_delivery_accounts,
        'platform_profit', platform_profit_total,
        'recent_orders', recent_orders
    );
END;
$$;

REVOKE ALL ON FUNCTION public.admin_dashboard_summary()
FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.admin_dashboard_summary()
TO authenticated;
