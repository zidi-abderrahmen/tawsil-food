SELECT count(*) = 7 AS all_tables_rls FROM pg_tables WHERE schemaname='public' AND rowsecurity;
SELECT count(*) >= 7 AS rpcs_present FROM pg_proc WHERE pronamespace='public'::regnamespace;
