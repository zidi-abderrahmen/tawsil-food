# TawsilFood

TawsilFood is a food delivery platform.

## Applications

- Web: one React + Tailwind CSS application with role-separated interfaces:
  - `/admin/*` for active `ADMIN` accounts
  - `/restaurant/*` for active `RESTAURANT_OWNER` accounts
- Client: Kotlin + Jetpack Compose
- Delivery: Kotlin + Jetpack Compose

The web application uses a shared authentication flow and routes users to the
interface matching their role. Route guards are a UI convenience only; Supabase
RLS policies and authorization checks in PostgreSQL functions remain the
security boundary.

## Backend

- Supabase
- PostgreSQL
- SQL migrations
