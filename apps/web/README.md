# TawsilFood Web

The Web app contains the role-specific `ADMIN` and `RESTAURANT_OWNER`
interfaces. Both roles use the same Supabase sign-in page and are routed to
`/admin` or `/restaurant` after their active profile is verified.

## Local setup

1. Copy `.env.example` to `.env.local`.
2. Set `VITE_SUPABASE_URL` and `VITE_SUPABASE_ANON_KEY` to the URL and public
   anon key for the project.
3. Install dependencies with `npm install`, then start the app with `npm run dev`.

The Web app reads the signed-in user's `role` and `status` from `public.users`.
Only `ACTIVE` Admin and Restaurant Owner accounts can access their respective
Web areas. Client and Delivery accounts use the Android apps.

Never put a Supabase `service_role` key in a `VITE_*` variable or in this app.
The public anon key is intended for client use; database RLS remains the
authorization boundary.
