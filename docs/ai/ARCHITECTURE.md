# TawsilFood — Architecture

> This document records architecture details verified from repository configuration and source files inspected on 17 November 2026. It is a concise technical map, not a replacement for the source code, requirements, or roadmap.

## 1. System Overview

TawsilFood is organized as a multi-application system:

- **Web application:** React application with separate Admin and Restaurant Owner areas.
- **Client Android application:** Android application built with Kotlin and Jetpack Compose.
- **Delivery Android application:** separate Android application module.
- **Shared Android authentication module:** `core:auth`, consumed by both Android applications.
- **Backend:** Supabase, with PostgreSQL schema and security changes managed through SQL migrations. Supabase Edge Functions are also present.

The web and Android applications connect to Supabase using the public anon key. Database authorization must be enforced by Supabase RLS and server-side/database authorization, not only by client-side routing or UI checks.

## 2. Repository Map

```text
apps/
  web/
    src/
      admin/             # Admin UI area
      restaurant/        # Restaurant Owner UI area
      lib/               # Shared helpers and Supabase client
  android/
    app/                 # Client Android application (:app)
    app-delivery/        # Delivery Android application (:app-delivery)
    core/
      auth/              # Shared Android authentication module (:core:auth)

docs/
  ai/                    # Persistent AI project memory
  source/                # Requirements and roadmap source documents
  rpc-contracts.md       # RPC contract documentation

supabase/
  migrations/            # PostgreSQL schema, policy, and function migrations
  functions/             # Supabase Edge Functions
  config.toml            # Supabase CLI project configuration
```

This is a simplified map. Consult the repository for the complete file structure.

## 3. Web Application

### 3.1 Verified technology

From `apps/web/package.json`:

- React `19.3.1`
- React DOM `19.3.1`
- TypeScript `~6.0.3`
- Vite `8.3.6`
- Tailwind CSS `4.3.5`
- `@supabase/supabase-js` `^2.119.0`

The project uses Vite for development and production builds. Its scripts include:
- `dev`: start Vite.
- `build`: run TypeScript project build, then Vite build.
- `lint`: run ESLint.
- `test:edge-functions`: run Node's test runner against the `create-restaurant-owner` handler test.
- `preview`: preview the Vite build.

### 3.2 Source organization

Observed source areas:

- `src/admin/`: Admin interface components.
- `src/restaurant/`: Restaurant Owner interface components.
- `src/lib/`: shared Supabase client and helpers for categories, menu items, and restaurant images.
- `src/App.tsx`: application-level authentication, profile loading, role/status handling, and area selection.
- `src/main.tsx`: React entry point; renders `App` inside `StrictMode`.

### 3.3 Authentication and role-based UI flow

The inspected `src/App.tsx` shows this flow:

1. The application creates or reads a Supabase session.
2. It subscribes to Supabase auth state changes and also attempts to retrieve the current session.
3. When a session exists, it queries the `users` table for `nom`, `prenom`, `role`, and `status`.
4. It recognizes these roles: `ADMIN`, `RESTAURANT_OWNER`, `CLIENT`, and `DELIVERY`.
5. It recognizes these statuses: `PENDING`, `ACTIVE`, and `SUSPENDED`.
6. Non-active accounts are shown an access-unavailable message.
7. `ADMIN` users are rendered through `AdminArea`; `RESTAURANT_OWNER` users are rendered through `RestaurantArea`.
8. `CLIENT` and `DELIVERY` users are directed to their Android applications rather than receiving a web workspace.

The app currently handles navigation using the browser History API and `popstate` rather than a routing library in the inspected `App.tsx`.

**Security note:** these role checks and route restrictions are client-side UI behavior. They are not sufficient authorization. Supabase RLS and database/Edge Function authorization must enforce access independently.

### 3.4 Web Supabase configuration

`src/lib/supabase.ts` reads:

- `VITE_SUPABASE_URL`
- `VITE_SUPABASE_ANON_KEY`

It creates a Supabase client only when both values are present. The application displays a configuration screen otherwise.

Only the public anon key belongs in the browser application. Never expose a Supabase service-role key in client-side code.

## 4. Android Applications

### 4.1 Build system and modules

The Android project is configured through Gradle Kotlin DSL and a version catalog at `apps/android/gradle/libs.versions.toml`.

Observed modules in `settings.gradle.kts`:

- `:app` — Client application.
- `:app-delivery` — Delivery application.
- `:core:auth` — shared Android authentication library.

Both application modules declare a dependency on `project(":core:auth")`.

### 4.2 Verified technology and versions

From the Android version catalog and module build files:

- Android Gradle Plugin: `9.4.1`
- Kotlin: `2.2.10`
- Jetpack Compose BOM: `2026.02.01`
- AndroidX Activity Compose: `1.13.0`
- Supabase Kotlin BOM: `3.2.6`
- Ktor: `3.3.1`
- Kotlin serialization: `1.9.0`
- Coil (Client app only): `3.3.0` (`coil-compose`, `coil-network-okhttp`), pinned for Kotlin 2.2.x compatibility (ADR-010)

The application modules enable Compose and include AndroidX Compose UI and Material 3 dependencies.

The two app modules use:
- Namespace/application ID `com.ia.tawsilfood` for Client.
- Namespace/application ID `com.ia.tawsilfood.delivery` for Delivery.
- `minSdk = 29`, `targetSdk = 37`, and `compileSdk = 37` as declared in the inspected Gradle files.

### 4.3 Shared authentication module

The `:core:auth` module is an Android library. Its dependencies include:

- Supabase Auth Kotlin (`auth-kt`)
- Supabase PostgREST Kotlin (`postgrest-kt`)
- Ktor Android client
- Kotlin serialization JSON
- Jetpack Compose UI and Material 3

Observed source files include:

- `AuthAccess.kt`
- `AuthFlow.kt`
- `SupabaseAuthRepository.kt`
- `SupabaseClientProvider.kt`
- `Restaurant.kt`
- `RestaurantRepository.kt`
- `BrandGradient.kt`
- `BrandMark.kt`
- `SharedSplashScreen.kt`

`SharedSplashScreen.kt` provides `TawsilSplashScreen`, the one branded splash presentation used
by both Android apps (gradient hero, loading state, message card, and version footer). Branding
is an explicit `logoRes` parameter: the library defaults to its own `brand_logo`, and the
Delivery app passes `delivery_brand_logo`. Message states pass a `messageTitle` so
configuration, verification-failure, and blocked-account cards keep distinct French headings.
No app module declares a competing `brand_logo` resource.

`SupabaseClientProvider.kt` owns the single Supabase client instance (Auth + Postgrest), created only when both BuildConfig values are present. Repositories in the module use it through `requireSupabaseClient()`; it is `internal` and not exposed to application modules.

The module reads `supabase.url` and `supabase.anonKey` from `apps/android/local.properties` and generates `SUPABASE_URL` and `SUPABASE_ANON_KEY` BuildConfig fields.

Do not put service-role credentials or other private server credentials in this Android configuration.

### 4.4 Current source-tree observations

The inspected Client source tree includes:

- `ClientApp.kt`
- `MainActivity.kt`
- `ui/home/HomeScreen.kt`
- `ui/restaurant/RestaurantDetailScreen.kt`
- `ui/restaurant/RestaurantDetailViewModel.kt`
- `ui/splash/SplashScreen.kt`
- `ui/splash/SplashViewModel.kt`
- UI theme files

Verified Client flow as of 20 November 2026 (from `ClientApp.kt`, `MainActivity.kt`, `HomeScreen.kt`, `HomeViewModel.kt`, `RestaurantDetailScreen.kt`, `RestaurantDetailViewModel.kt`, `ProfileScreen.kt`, `ProfileViewModel.kt`, `SplashViewModel`, and `ui/auth/*` usages):

- `ClientApp` uses Jetpack Navigation Compose with `Start` (splash), `Home`, `Detail`,
  `Cart`, `Checkout`, `Address`, `Orders`, `Profile`, `SignIn`, `Register`, and
  `EmailVerification` destinations.
- `Start` renders `SplashScreen` and moves to `Home` once `SplashViewModel` reaches
  `SplashUiState.Ready`. The branded splash is held for at least 3 seconds so the screen is
  clearly visible and session verification finishes before any transition. Session
  restoration awaits Supabase Auth initialization (`awaitInitialization`) before deciding
  guest/authenticated. It offers a continue-as-guest path for blocked accounts.
- `Home` renders `HomeScreen` with either `ClientSession.Guest` or `ClientSession.Client`, plus sign-in/sign-out callbacks. `HomeScreen` loads the public catalogue through `HomeViewModel`: search field, clickable restaurant cards (initial avatar, name, address, description, delivery fee), loading, empty, and error states. Search filters locally by name or address.
- Tapping a card opens `Detail`, which renders `RestaurantDetailScreen`. The restaurant object comes from the catalogue; `RestaurantDetailViewModel` loads its menu through `RestaurantRepository.loadMenu`, grouping dishes by category (sorted by name).
- The detail screen has a collapsing cover header (190dp, shrinking into a back/logo/name bar), logo, name, address, description, and a menu of dish cards. Unavailable dishes are shown with a badge; tapping a dish opens the C-04 modal sheet.
- `SignIn` renders the shared `AuthFlow` with `expectedRole = "CLIENT"` and links to
  `Register`. Signing out from `AuthFlow` or the Home header opens a shared French
  confirmation dialog before the session is cleared.
- `Register` renders `RegistrationFlow`, now scrollable/IME-safe, with show/hide
  password toggles on both password fields. Supabase Auth metadata marks the request
  as a client signup, and the client-signup migration creates a fixed `CLIENT`/`ACTIVE`
  `public.users` profile without adding a direct insert policy. Registration calls the
  `is_phone_registered` RPC before signup, and the success path runs the same
  `determineAuthAccess` check as sign-in before updating the app session.
- E-mail confirmation uses the custom scheme `tawsilfood://auth/confirm` and the
  implicit flow. `MainActivity` uses `launchMode="singleTask"` and forwards
  `onCreate`/`onNewIntent` URIs to `ClientApp`, which routes to `EmailVerification`,
  imports the returned session (`completeEmailVerification` → `importSession` with
  auto-refresh, so the session is persisted for the next cold start), reads
  the profile through RLS, applies the access check, restores `ClientSession.Client`,
  and returns to `Home`. The app keeps the in-memory cart while the process stays
  alive; single-task delivery avoids activity recreation for background verifications.
- Supabase Auth is configured in `SupabaseClientProvider` with the custom scheme/host
  and `FlowType.IMPLICIT`; `signUp` always sends the Client redirect URL.
- C-04 adds `app/.../ui/cart/ClientCart.kt`, an immutable in-memory cart owned by
  `ClientApp`. Cart items retain restaurant and dish identity, unit price, image, and
  quantity, allowing C-05 to group entries from multiple restaurants. The detail screen
  owns the modal sheet and sends add requests to the app-level cart; no persistence or
  Supabase write is involved.
- C-05 adds `app/.../ui/cart/CartScreen.kt` and a Cart destination. `ClientApp` owns the
  same cart instance across Home, Detail, Cart, SignIn, and Register destinations. The cart screen
  groups items by restaurant, supports quantity updates/removal, and computes per-restaurant
  and overall totals. Guest "Commander" actions route to SignIn; order creation remains
  outside C-05.
- C-08 adds the Client-only `Address`/`AddressRepository` data path in `:core:auth` and
  an address destination reached from an authenticated cart. The screen embeds a
  remembered MapLibre Native Android `MapView` through `AndroidView`, forwards lifecycle
  events, uses the OpenFreeMap Liberty style with visible attribution, and selects a
  location by panning a centered pin or tapping the map. Android `Geocoder` requests
  are asynchronous and debounced; the address remains manually editable when no result
  is available. Address inserts rely on the existing authenticated Supabase client and
  `addresses_insert_own` RLS policy.
- C-08 also uses Android location permissions and `LocationManager` for current-device
  location. The Address screen requests fine/coarse location when needed, handles denial
  and disabled/unavailable providers with French messages, exposes a Material 3
  “Ma position” control, and retains manual map/marker movement independent of GPS.
- `ClientCart` remains owned by `ClientApp`, while `CartStorage` synchronously persists
  and restores its complete item list through Android SharedPreferences. This preserves
  guests and authenticated clients across navigation, backgrounding, app restarts, and
  process recreation without moving cart state to Supabase.
- `TawsilFoodApplication` initializes MapLibre once in `Application.onCreate()` before
  any Client `MapView` is constructed; the Client manifest registers this application
  class.
- C-09 adds a `Checkout` destination between the Cart and order creation. It lists the
  caller's saved addresses (existing `addresses_select` policy), offers the C-08 map to
  add one, shows per-restaurant lines/fees and the total with "Paiement à la livraison",
  then calls the `create_orders` RPC with only `address_id` and
  `{menu_item_id, quantity}` lines. The database computes the authoritative totals; the
  local cart (memory and `CartStorage`) is cleared only after the call succeeds. Guests
  still route from Cart to `SignIn`.
- C-10 adds the read-only `Orders` destination (`app/.../ui/orders/`). A Home account row
  visible to signed-in clients opens it; guests are redirected to `SignIn` as UX only.
  `OrderRepository.listMine()` selects the caller's `orders` with an explicit
  `client_id = auth.uid()` filter and `created_at` descending, relying on
  `orders_select_authorized` as the authorization boundary, then resolves restaurant
  names with a second `restaurants` query. Because `restaurants_select_authenticated`
  hides deactivated restaurants, an order keeps a null name and renders
  "Restaurant indisponible". The screen has loading, empty, and error/retry states,
  reloads on resume, and shows French status labels and device-timezone dates
  (`dd MMM yyyy 'à' HH:mm`) with `%.3f DT` totals. No detail, tracking, or cancellation is
  part of C-10.
- C-11 adds the `orders/{orderId}` destination. History rows open
  `OrderDetailScreen`, which reads the caller's order, `order_items`, dish names,
  restaurant name, and delivery address through `OrderRepository.getDetail()`. The
  existing `orders_select_authorized`/`order_items_select_authorized` policies remain the
  authorization boundary; an explicit `client_id` filter is defense in depth. Missing
  restaurant/dish/address rows render fallbacks, so a deactivated restaurant does not drop
  the order. The screen shows a French status progression, the rejection reason when
  `REJECTED`, item/total detail, and `Annuler` only while `CREATED`. Cancellation calls
  the `cancel_order` RPC (never a client `UPDATE`), with a confirmation dialog and a
  detail/history refresh afterwards. The Day 8 map, Realtime subscription, driver
  position, and Delivery RPCs are not implemented.
- C-12 + C-13 add the `Profile` destination (`app/.../ui/profile/`), reached from a
  "Mon profil" Home account row. One screen holds the editable `nom`/`prenom`/`telephone`
  fields, a read-only e-mail, the caller's address list (add via the existing C-08
  `Address` screen, delete with confirmation), and sign-out through the shared dialog.
  `SupabaseAuthRepository.updateProfile()` writes only those three columns and
  `AddressRepository.delete()` adds an explicit `user_id` filter plus `select("id")`;
  the existing users/address policies and grants remain the authorization boundary, and
  an order-linked address is refused by its foreign key instead of cascading. Address
  reads reload on resume so an address added on the map appears on return. Guest access
  redirects to `SignIn` as UX only. E-mail, password, role, and status stay immutable.

C-02 through C-05 are implemented in source. `:app:assembleDebug` succeeded on
17 November 2026 for C-02 through C-05 builds. Runtime behavior for C-02 through C-05
was reported by the project owner on a physical device, not reproduced by an AI session.

The inspected Delivery source tree (`:app-delivery`) includes:

- `MainActivity.kt`
- `DeliveryApp.kt` (Jetpack Navigation Compose host with `Splash`, `Login`, `PendingApproval`, `Suspended`, and `Home` routes)
- `ui/splash/DeliverySplashScreen.kt` and `ui/splash/DeliverySplashViewModel.kt` (L-01 start screen, 3-second minimum hold, session restoration, and role/status evaluation; the screen maps state to the shared `TawsilSplashScreen` with `delivery_brand_logo`)
- UI theme files (`Color.kt`, `Theme.kt`, `Type.kt`)

This is only a source-tree and flow observation. It does not establish build success, runtime behavior, or the complete implementation status of either app. Inspect the relevant source files before describing detailed screens, navigation, repositories, or business functionality.

## 5. Supabase Backend

### 5.1 Database migrations

At the time of inspection, `supabase/migrations/` contains 24 SQL migration files.

Their names indicate database work for:
- Initial schema.
- RLS and authorization helper functions.
- User, driver, address, restaurant, category, menu item, order, and order-item policies.
- User role/status protection.
- Order status transitions and `updated_at` handling.
- Query indexes.
- Active account access enforcement.
- Admin dashboard summary.
- Orders realtime.
- Restaurant order actions and order details.
- Restaurant image storage bucket and policies.

Migration filenames describe intended database changes. They do not prove that migrations have been applied to a remote project or that every policy has been tested.

One policy verified by reading the migration body: `20261113232418_configure_restaurants_policies.sql` defines `restaurants_select_public` granting `SELECT` on `public.restaurants` to `anon` where `is_active = true`. Category and menu-item policies in the same batch restrict public reads to active restaurants. `RestaurantRepository` repeats `is_active = true` in its query as defense in depth; the policy remains the security boundary.

C-07 backend pieces (source only; remote application unconfirmed):

- `20261117210000_create_client_signup_profile.sql` — `SECURITY DEFINER` trigger on
  `auth.users` creating a fixed `CLIENT`/`ACTIVE` profile from signup metadata, plus an
  idempotent backfill. No direct insert policy is added to `public.users`.
- `20261118120000_client_signup_phone_guard.sql` — `public.normalize_phone(text)`, a
  unique index on the normalized phone (`users_telephone_unique`), and the
  `SECURITY DEFINER` boolean RPC `public.is_phone_registered(text)` callable by
  `anon`/`authenticated`. The RPC is a UX pre-check; the unique index is the
  enforcement boundary and also covers concurrent signups. The migration aborts if
  existing profiles already share a phone number.

C-09 backend (source only; remote application is owner-reported, not inspected):

- `20261119120000_create_orders.sql` — `SECURITY DEFINER` RPC
  `public.create_orders(p_address_id uuid, p_items jsonb)` with `search_path = ''`.
  Requires an active `CLIENT`, an address owned by the caller, positive integer
  quantities, available dishes, active restaurants, and configured pricing. Inserts one
  `CREATED` order per restaurant plus `order_items` in one transaction; prices,
  commissions, subtotal, delivery fee, total, and platform profit come from database
  records. `EXECUTE` is granted only to `authenticated`; no insert policy is added to
  `orders` or `order_items`.

C-11 backend (source only; remote application pending):

- `20261119130000_create_cancel_order.sql` — `SECURITY DEFINER` RPC
  `public.cancel_order(p_order_id uuid)` with `search_path = ''`. Derives the caller from
  `auth.uid()`, requires an active `CLIENT` owner, and applies a conditional
  `CREATED → CANCELLED` update so a concurrent restaurant acceptance is not overwritten.
  Raises `AUTH_REQUIRED`, `ACCESS_DENIED`, `ORDER_NOT_FOUND`, or `INVALID_TRANSITION`.
  `EXECUTE` is revoked from `PUBLIC`/`anon` and granted only to `authenticated`; no update
  policy is added to `orders`.

### 5.2 Supabase configuration

The repository contains `supabase/config.toml` and a `supabase/seed/create_admin.sql.example` file.

Local Supabase CLI metadata also exists under `supabase/.temp/`. Do not copy machine-specific temporary metadata into architecture documentation or expose project identifiers unnecessarily.

### 5.3 Edge Functions

The inspected Edge Function tree contains:

- `create-restaurant-owner/`
  - `handler.ts`
  - `handler.test.mjs`
  - `index.ts`
- `set-user-status/`
  - `index.ts`

The web package defines a Node test command for the `create-restaurant-owner` handler test. The presence of a test file does not, by itself, establish that tests currently pass.

## 6. Data and Security Boundaries

The README and inspected client code establish these architectural principles:

- Browser and Android clients use public Supabase anon credentials.
- Frontend role checks and route guards are UI-level controls only.
- Supabase RLS policies and server-side/database authorization are the security boundaries.
- Sensitive administrative operations must not rely only on restrictions in the UI.
- Never put Supabase service-role keys or private credentials in client applications.

When implementing or changing a feature, inspect the corresponding RLS policies, database functions, and Edge Function authorization—not just the UI.

## 7. Related Technical Documentation

- `docs/source/CAHIER_DES_CHARGES.md` — functional and non-functional requirements.
- `docs/source/DEVELOPMENT_ROADMAP.md` — development phases, tasks, and acceptance criteria.
- `docs/rpc-contracts.md` — RPC contracts.
- `docs/ai/PROJECT_STATE.md` — current project status and repository snapshot.

The requirements and roadmap remain the project's authoritative scope and planning documents. This architecture document summarizes verified technical structure and must be updated when that structure changes.

## 8. Verification Notes

This document was assembled from inspected package manifests, Gradle configuration, selected application source files, directory listings, the README, and migration filenames.

Not established by this inspection:
- Whether every migration has been applied to the active Supabase project.
- Whether every RLS policy and Edge Function has passed security testing.
- Whether all Android and web modules currently build.
- Whether every planned screen or business workflow is implemented.
- The detailed internal behavior of Android authentication classes.

Verify these points before making claims about completion or production readiness.
