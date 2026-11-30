# TawsilFood — Technical Decisions

This document records important technical and architectural decisions that affect future development.

## Decision recording rules

- Record decisions that have a meaningful impact on architecture, security, data, dependencies, or development conventions.
- Include the rationale and consequences.
- Distinguish confirmed decisions from proposals.
- Do not invent historical decisions.
- Do not silently replace an existing decision. Record a superseding decision and reference the previous one.
- Keep entries concise and actionable.

## Confirmed Decisions

### ADR-011 — Controlled client signup profile creation

- **Status:** Confirmed
- **Date:** 2026-11-17
- **Decision:** Client registration marks Supabase Auth metadata with `signup_role =
  CLIENT`; a security-definer trigger creates the profile with fixed `CLIENT` and
  `ACTIVE` values.
- **Rationale:** `public.users` intentionally has no client INSERT policy, and role/status
  must not be trusted from client input. The explicit marker also avoids interfering with
  admin-created restaurant-owner accounts.
- **Consequence:** The migration must be applied before remote client registration works.
- **Evidence:** `20261113232102_configure_users_and_driver_view.sql`,
  `20261117210000_create_client_signup_profile.sql`, and `SupabaseAuthRepository.signUp`.

> Dates were not recorded for ADR-001 to ADR-004 when they were first written (17 November 2026). Do not invent dates for them.

### ADR-001 — Supabase as the backend platform

- **Status:** Confirmed
- **Decision:** Use Supabase with PostgreSQL as the backend and database platform.
- **Evidence:** Existing repository configuration, Supabase client integrations, SQL migrations, and Edge Functions.
- **Consequences:** Database schema and security changes are managed through migrations. Client access must respect Supabase authorization.

### ADR-002 — Separate applications by user role

- **Status:** Confirmed
- **Decision:** Maintain separate application experiences for Admin, Restaurant Owner, Client, and Delivery users.
- **Evidence:** Existing web application areas and separate Android application modules.
- **Consequences:** Respect application boundaries and role-specific responsibilities when implementing features.

### ADR-003 — Database authorization is a security boundary

- **Status:** Confirmed
- **Decision:** Use Supabase RLS and server-side/database authorization to enforce access. Frontend route guards are not security boundaries.
- **Evidence:** Project README, existing application configuration, and security documentation.
- **Consequences:** Verify database policies and server-side authorization when changing protected functionality.

### ADR-004 — Keep the Client catalogue publicly accessible

- **Status:** Confirmed as a project requirement
- **Decision:** Visitors must be able to consult the restaurant catalogue and menus without authentication, subject to Supabase RLS.
- **Evidence:** `docs/source/DEVELOPMENT_ROADMAP.md`, Day 6, and the Cahier des Charges.
- **Consequences:** Do not introduce mandatory login for public catalogue browsing. Protected operations must still enforce authentication and authorization.

### ADR-005 — Three-layer persistent AI memory with selective loading

- **Status:** Confirmed
- **Date:** 2026-11-17
- **Context:** OpenCode sessions start without prior context. Loading the whole repository, the Cahier des Charges, and the roadmap each session is expensive and dilutes attention.
- **Decision:** Keep permanent rules in `AGENTS.md`, project knowledge in `docs/ai/`, and the active task in `docs/ai/CURRENT_TASK.md`. Read only `AGENTS.md`, `PROJECT_STATE.md`, and `CURRENT_TASK.md` at session start; load architecture, decisions, changelog, requirements, roadmap, RPC contracts, and source files only when the active task needs them.
- **Rationale:** Small, stable context that is always loaded, plus targeted retrieval, keeps sessions accurate without re-reading large documents.
- **Consequences:** Memory files must be kept accurate and non-duplicated. The active task must never be inferred from memory alone; it comes from `CURRENT_TASK.md`. Memory updates are part of task completion.
- **Evidence:** `AGENTS.md` sections 2–6; `docs/ai/CURRENT_TASK.md`; this reconciliation (2026-11-17).

### ADR-006 — Discard the uncommitted C-02 Android work

- **Status:** Confirmed by the project owner
- **Date:** 2026-11-17
- **Context:** An earlier attempt at C-02 (public restaurant browsing) left uncommitted files that were never reviewed or committed, and are no longer present in the working tree.
- **Decision:** Treat that work as abandoned. C-02 is implemented from the current `HEAD` (`c644171`) rather than recovered.
- **Rationale:** The work was unreviewed and never committed; rebuilding on the verified baseline is safer than restoring code of unknown quality.
- **Consequences:** Do not search for or reconstruct the discarded files. Record C-02 progress as starting from zero. If a similar change reappears, review it before building on it.
- **Evidence:** `git log --all` contains no `HomeViewModel.kt`, `Restaurant.kt`, or `RestaurantRepository.kt`; `docs/ai/CURRENT_TASK.md` recorded the not-started baseline.

### ADR-007 — Catalogue data layer lives in `:core:auth`

- **Status:** Confirmed
- **Date:** 2026-11-17
- **Context:** The project has one shared Android library module, `:core:auth`, which owns the single Supabase client, the public URL/anon key BuildConfig fields, PostgREST, Ktor, and the serialization plugin. `:app` has none of these. C-02 needs read-only restaurant data.
- **Decision:** Add `Restaurant` and `RestaurantRepository` to `:core:auth`, extract the Supabase client into an `internal` provider shared by repositories, and keep `HomeViewModel` in `:app` (like `SplashViewModel`).
- **Rationale:** No new dependencies, one client/session, and the same repository pattern already used for authentication. Creating a new data module was deferred as unnecessary for one read-only query.
- **Consequences:** `:core:auth` now contains catalogue code despite its name. If it grows beyond authentication plus a thin data layer, split a `core:data` module then. Application modules must never access the client directly; expose repositories instead.
- **Evidence:** `core/auth/.../SupabaseClientProvider.kt`, `RestaurantRepository.kt`, and `app/.../ui/home/HomeViewModel.kt`.

### ADR-008 — Client-side catalogue search and text-only list

- **Status:** Confirmed for C-02
- **Date:** 2026-11-17
- **Context:** C-02 requires a searchable list of active restaurants. The expected catalogue is small, and the project has no image-loading library.
- **Decision:** Load the active restaurants once and filter locally by name or address. Render text-only cards (initial avatar, name, address, description, delivery fee). Defer restaurant images to C-03.
- **Rationale:** Local filtering avoids a query per keystroke and extra failure states. Deferring images avoids adding Coil/Glide purely for the list screen; the roadmap assigns logo/cover rendering to the detail screen.
- **Consequences:** Revisit search if the catalogue grows large or needs server-side ranking. `Restaurant` already declares `logo_url`/`cover_url` so C-03 can select them without a new model. Amounts are formatted as `1,500 DT` to match the web app.
- **Evidence:** `app/.../ui/home/HomeViewModel.kt` (`filterRestaurants`), `app/.../ui/home/HomeScreen.kt`, `Restaurant.kt`.

### ADR-009 — Project-owner device testing counts as runtime verification

- **Status:** Confirmed by the project owner
- **Date:** 2026-11-17
- **Context:** AI sessions have no emulator, AVD, or device, so Android runtime checks stayed pending even when the code built, which left completed features open indefinitely.
- **Decision:** Accept the project owner's report of running a feature on a physical Android device as that feature's runtime verification. Record it explicitly as owner-reported, not independently reproduced.
- **Rationale:** The owner holds the only test device; blocking closure on missing emulator access prevented progress without adding real evidence.
- **Consequences:** Acceptance criteria may be marked verified on the basis of an owner report, but the documentation must state the basis and scope of that report. Do not extend the report to cases the owner did not exercise. Builds and static checks remain the AI session's responsibility.
- **Evidence:** C-02 closure in `docs/ai/CURRENT_TASK.md` §3; `docs/ai/PROJECT_STATE.md` §4.

### ADR-010 — Coil for remote restaurant images

- **Status:** Confirmed by the project owner
- **Date:** 2026-11-17
- **Context:** C-03 requires the restaurant cover, logo, and dish images. ADR-008 had deferred images to avoid a dependency for the text-only C-02 list, but the detail screen cannot meet `CAHIER_DES_CHARGES.md` §15.1 without them.
- **Decision:** Add Coil `3.3.0` (`coil-compose` + `coil-network-okhttp`) to the Client app. Coil is pinned to 3.3.0 because it is the last release built against Kotlin 2.2.x, matching the project's Kotlin 2.2.10.
- **Rationale:** Coil is the standard Compose image loader, handles caching and request cancellation, and needs no custom networking code. The network fetcher registers automatically through its service loader.
- **Consequences:** Image loading is now available app-wide, so Home can render logos later without a new dependency. Do not upgrade Coil independently of the Kotlin version. Image URLs must remain public Storage URLs; never load protected objects from the client.
- **Evidence:** `apps/android/gradle/libs.versions.toml`, `apps/android/app/build.gradle.kts`, `RestaurantDetailScreen.kt`.

### ADR-011 — C-03 stays on manual navigation; "Ajouter" is a disabled placeholder

- **Status:** Superseded for C-04
- **Date:** 2026-11-17
- **Context:** Adding a detail screen required a navigation choice. C-03 also lists an "Ajouter" action, but the cart and its screen belong to C-04/C-05.
- **Decision:** Keep the existing manual sealed-state navigation in `ClientApp` (no `navigation-compose`). Show "Ajouter" as a disabled placeholder, and show unavailable dishes marked "Indisponible" instead of hiding them.
- **Rationale:** The app has four destinations (Start, Home, Detail, SignIn) and no deep links; a navigation library would add a dependency without a current need. A disabled button matches the screen description without inventing cart behaviour.
- **Consequences:** Revisit navigation when deep links, saved state, or many destinations justify a library. C-04 replaced the placeholder with the dish sheet; C-05 owns the cart screen and totals.
- **Evidence:** `ClientApp.kt`, `RestaurantDetailScreen.kt`, `CURRENT_TASK.md` C-03 closure.

### ADR-012 — C-04 uses an app-scoped in-memory cart

- **Status:** Confirmed for C-04
- **Date:** 2026-11-17
- **Context:** C-04 needs guest cart insertion, while C-05 will provide the cart screen
  and grouping. No persistence convention exists in the Client app.
- **Decision:** Keep an immutable `ClientCart` in `ClientApp` for the current app session.
  Cart items retain restaurant identity and may contain dishes from multiple restaurants.
- **Rationale:** This satisfies guest browsing without adding DataStore or backend changes,
  while providing the multi-restaurant structure required by C-05.
- **Consequences:** Cart contents are lost when the app process ends. C-05 must consume
  this state or replace it with an explicitly chosen persistence/lifecycle strategy.
- **Evidence:** `apps/android/app/.../ui/cart/ClientCart.kt`,
  `apps/android/app/.../ClientApp.kt`.

### ADR-013 — C-05 keeps cart state app-scoped and gates ordering through sign-in

- **Status:** Superseded by C-08 persistence correction
- **Date:** 2026-11-17
- **Context:** C-05 requires cart navigation, grouping, quantity editing, totals, and an
  order entry point. C-09 checkout and C-06/C-07 account flows are not implemented in this task.
- **Decision:** Keep the app-scoped `ClientCart` as the current Compose state, but persist
  its exact restaurant/dish items synchronously through Android SharedPreferences-backed
  `CartStorage`. Restore the cart synchronously when `ClientApp` is recreated so the Cart
  screen never first shows an incorrect empty state.
- **Rationale:** This preserves guest browsing and app navigation while surviving
  backgrounding, app restart, and Android process recreation without moving cart data to
  Supabase or requiring authentication.
- **Consequences:** Cart contents are retained locally for both guests and authenticated
  clients. Multi-restaurant grouping, quantities, delivery fees, removals, subtotals, and
  totals continue to use `ClientCart`. The storage contains only local cart data and is not
  an authorization or checkout source.
- **Evidence:** `ClientApp.kt`, `CartScreen.kt`, `ClientCart.kt`, `CartStorage.kt`.

### ADR-014 — C-06 success updates the app session and returns to the caller

- **Status:** Confirmed
- **Date:** 2026-11-17
- **Context:** C-06 requires successful sign-in to restore the `CLIENT` session while
  preserving guest navigation and the app-scoped cart.
- **Decision:** Add an optional successful-authentication callback to the shared
  `AuthFlow`; invoke it only when the profile resolves to `AuthAccessDecision.ALLOWED`.
  `ClientApp` changes its session to `ClientSession.Client(profile)` and pops SignIn back
  to the caller. Human-readable login failures are mapped in the shared auth UI.
- **Rationale:** This reuses the existing Supabase repository and role/status checks,
  avoids duplicating authentication state, and preserves the cart because `ClientCart`
  remains owned by `ClientApp`.
- **Consequences:** The Delivery app can keep using `AuthFlow` without the callback.
  C-07 must follow the same shared flow and role/status boundaries. Authentication
  success must not bypass RLS or backend authorization.
- **Evidence:** `core/auth/.../AuthFlow.kt`, `app/.../ClientApp.kt`,
  `core/auth/.../AuthAccess.kt`.

### ADR-015 — E-mail confirmation returns through an Android deep link

- **Status:** Confirmed — verified end-to-end by the project owner on a physical Android
  phone (2026-11-18)
- **Date:** 2026-11-18
- **Context:** C-07 registration uses Supabase e-mail confirmation. The default
  confirmation link returned to `http://localhost:3000`, unusable on a physical
  Android phone. The flow must return to the app, restore the authenticated session,
  keep the guest cart, and must not disable e-mail confirmation or weaken RLS.
- **Decision:** Use the custom scheme `tawsilfood://auth/confirm` with the Supabase
  **implicit** flow. Configure the Auth plugin with that scheme/host and
  `FlowType.IMPLICIT`; always send the Client redirect URL at signup; declare a VIEW
  intent-filter in the Client manifest; use `launchMode="singleTask"`; forward
  `onCreate`/`onNewIntent` URIs to `ClientApp`; parse the fragment, retrieve the user,
  import the session, load the profile through RLS, apply `determineAuthAccess`, then
  restore `ClientSession.Client` and return to Home.
- **Rationale:** supabase-kt supports implicit-flow fragment parsing and session
  import directly; single-task delivery delivers the callback to the running activity,
  preserving the in-memory cart; registration is never accepted without the shared
  role/status check; e-mail confirmation stays enabled and the trigger remains the only
  writer of `public.users`.
- **Consequences:** The remote Supabase project allowlists
  `tawsilfood://auth/confirm` (owner-applied, owner-reported; the Site URL value was
  not verified and does not matter while `signUp` sends an explicit `redirect_to`). The
  flow is Android-specific. If Android kills the
  app process before the link is opened, the in-memory cart is lost (existing cart
  limitation, not new). Expired or malformed links are handled by a French retry/back
  screen. The imported session uses auto-refresh so it is persisted for the next cold
  start.
- **Evidence:** `app/src/main/AndroidManifest.xml`, `MainActivity.kt`, `ClientApp.kt`,
  `ui/auth/EmailVerificationViewModel.kt`, `ui/auth/EmailVerificationScreen.kt`,
  `core/auth/.../SupabaseAuthRepository.kt`, `core/auth/.../SupabaseClientProvider.kt`.

### ADR-016 — Phone uniqueness is enforced by the database, e-mail existence is not disclosed

- **Status:** Confirmed — owner-verified on a physical Android phone (2026-11-18);
  remote migration assumed applied from that successful test
- **Date:** 2026-11-18
- **Context:** Supabase Auth stores the client phone only as user metadata, so GoTrue
  accepted duplicate phone numbers and sent a confirmation e-mail. Duplicate e-mail
  handling must respect Supabase's e-mail enumeration protection, and the client must
  not be the only check.
- **Decision:** Normalize phones to digits (`normalizePhone` / `public.normalize_phone`).
  Add a unique index on the normalized phone in `public.users` as the enforcement
  boundary, and a minimal `SECURITY DEFINER` boolean RPC `is_phone_registered` for a
  friendly pre-signup message. Keep e-mail duplicate messages neutral and never state
  that an address exists.
- **Rationale:** The unique index covers concurrent signups and rollback of the auth
  user, while the RPC avoids a generic database error in the normal case. No direct
  insert policy is added to `public.users`; the signup trigger still owns profile
  creation. Neutral e-mail messaging avoids enabling account enumeration.
- **Consequences:** The RPC reveals only whether a phone number is in use (explicit
  product requirement); it must not be expanded to return profile data. The migration
  fails if duplicate phones already exist; the owner resolved those duplicates before
  applying it. Phone normalization only strips non-digits, so equivalent international
  formats (`+212…` vs `0…`) are not deduplicated.
- **Evidence:** `supabase/migrations/20261118120000_client_signup_phone_guard.sql`,
  `core/auth/.../AuthDeepLink.kt`, `core/auth/.../SupabaseAuthRepository.kt`,
  `core/auth/.../AuthFlow.kt`.

### ADR-018 — C-09 checkout is server-authoritative and RPC-only

- **Status:** Confirmed — owner-verified on a physical Android phone (2026-11-19); the
  owner applied the migration to the remote project (not inspected by an AI session)
- **Date:** 2026-11-19
- **Context:** Checkout must create one order per restaurant atomically for a
  multi-restaurant cart, compute prices/fees/commissions, and keep `orders` and
  `order_items` free of direct client writes. The client already owns a local cart whose
  prices are display-only, and C-08 provides saved addresses.
- **Decision:** All order creation goes through `public.create_orders(p_address_id,
  p_items)` as a `SECURITY DEFINER` function with `search_path = ''`. The client sends
  only the address id and `{menu_item_id, quantity}` lines; the database validates an
  active `CLIENT`, address ownership, item availability, restaurant activity, and
  configured pricing, then snapshots prices, computes totals, and inserts one `CREATED`
  order per restaurant plus its items in one transaction. `EXECUTE` is granted only to
  `authenticated`; no INSERT policy is added. Checkout reads the caller's addresses
  through `addresses_select` and adds new ones through the C-08 map. The local cart is
  cleared (memory and `CartStorage`) immediately after the database confirms.
- **Rationale:** This follows `docs/rpc-contracts.md`, prevents price tampering, avoids
  partial multi-restaurant orders, and keeps RLS/database authorization as the boundary
  rather than UI checks. Clearing the cart on confirmation rather than on acknowledgement
  prevents re-ordering the same cart after process death.
- **Consequences:** Checkout depends on the migration being applied remotely. Error
  handling depends on the stable contract error names. There is no idempotency key, so a
  lost response after commit can lead to duplicate orders on retry; treat this as a
  known limitation until a verified design exists. Address management remains C-13, and
  order history (C-10) must stay read-only.
- **Evidence:** `supabase/migrations/20261119120000_create_orders.sql`,
  `core/auth/.../OrderRepository.kt`, `core/auth/.../AddressRepository.kt`,
  `app/.../ui/checkout/`, `app/.../ClientApp.kt`, `docs/rpc-contracts.md`.

### ADR-019 — C-10 order history is a read-only, RLS-filtered projection

- **Status:** Implemented, build-verified, and owner device-verified (2026-11-19)
- **Date:** 2026-11-19
- **Context:** C-10 must list the signed-in client's orders with restaurant, date, total,
  and status. `orders_select_authorized` is the authorization boundary, and
  `restaurants_select_authenticated` hides deactivated restaurants from clients.
- **Decision:** `OrderRepository.listMine()` reads `orders` with only the required columns,
  an explicit `client_id = auth.uid()` filter (defense in depth), and `created_at`
  descending. Restaurant names are resolved in a second `restaurants` query; an order
  whose restaurant is not visible keeps a null name and the UI shows
  "Restaurant indisponible". The list is not paginated for the MVP. The Home entry point
  is a `Mes commandes` account row shown only to signed-in clients; the route redirects
  guests to sign-in as UX, not as security.
- **Rationale:** Two simple projections reuse the repository style already used for
  addresses/restaurants, avoid embedded-resource decoding, and gracefully handle the RLS
  visibility gap for inactive restaurants. Keeping `client_id` in the query makes intent
  explicit even though RLS already enforces it.
- **Consequences:** The history costs two requests for non-empty lists. A suspended
  session returns no rows and looks like an empty history. Detail, tracking, cancellation,
  and pagination remain outside C-10.
- **Evidence:** `core/auth/.../{Order,OrderRepository}.kt`,
  `app/.../ui/orders/{OrdersScreen,OrdersViewModel,OrderPresentation}.kt`,
  `app/.../ClientApp.kt`, `app/.../ui/home/HomeScreen.kt`.

### ADR-020 — C-11 splits Day 7 tracking from Day 8 live map, and cancels only via an RPC

- **Status:** Confirmed; implemented, build-verified, local SQL verified, and owner
  verified on device (2026-11-19); remote migration confirmed applied.
- **Date:** 2026-11-19
- **Context:** The roadmap lists C-11 in Day 7 (status, detail, rejection reason,
  `Annuler` only while `CREATED`) and again in Day 8 (map with restaurant, address, and
  driver position plus a Realtime subscription). The cancellation contract already exists
  in `docs/rpc-contracts.md`, but no `cancel_order` function or migration exists in the
  repository.
- **Decision:** Implement Day 7 C-11 first: order detail reads and `cancel_order` only.
  Defer the map, Realtime subscription, driver GPS sharing, and the
  `update_delivery_status`/`update_driver_location` RPCs to Day 8. Cancellation is a
  `SECURITY DEFINER` RPC that derives the caller from `auth.uid()`, requires an active
  `CLIENT` owner, and performs a conditional `CREATED → CANCELLED` update; clients get no
  direct `UPDATE` policy on `orders`.
- **Rationale:** Status/detail/cancellation are independently testable and unblock the
  Client order journey, while the live map depends on Delivery-side RPCs and location
  sharing that do not exist yet. Keeping cancellation in a checked RPC preserves RLS as
  the authorization boundary and prevents a client from writing arbitrary order fields.
- **Consequences:** C-11 requires a new migration and a remote push by the project owner.
  The detail screen inherits the RLS visibility gap for deactivated restaurants: the
  restaurant name and dish names may be unavailable, so the UI must fall back rather than
  drop the order. The live tracking experience remains incomplete until Day 8.
- **Evidence:** `docs/source/DEVELOPMENT_ROADMAP.md` Day 7/Day 8,
  `docs/rpc-contracts.md` `cancel_order`,
  `supabase/migrations/20261113233854_enforce_order_status_transitions.sql`,
  `supabase/migrations/20261119130000_create_cancel_order.sql`,
  `docs/ai/CURRENT_TASK.md` §2.7 and §9.6.

### ADR-021 — C-12 + C-13 ship together with a narrow self-service profile boundary

- **Status:** Confirmed and verified on physical device by project owner (2026-11-20).
- **Date:** 2026-11-19
- **Context:** The roadmap leaves `C-12 Profil` and `C-13 Mes adresses` as the last two
  Client Day 7 screens. `public.users` stores `nom`, `prenom`, `email`, `telephone`,
  `role`, and `status`; `users_update_own_or_admin` allows an owner update, while
  `protect_user_role_and_status` and the column grant keep role/status immutable. E-mail
  and password are owned by Supabase Auth.
- **Decision:** Deliver C-12 and C-13 as one Client account screen. Only `nom`, `prenom`,
  and `telephone` are editable; e-mail is displayed read-only, and role/status remain
  immutable server-side. Use the existing users/address policies with no new migration.
  "Mes adresses" is a section of the profile screen; adding an address opens the existing
  C-08 map screen. Home gains a "Mon profil" entry for signed-in clients.
- **Rationale:** One account area avoids two overlapping entry points and keeps
  authentication identity (e-mail/password) out of a screen that only updates profile
  data. Reusing the existing RLS policy preserves the authorization boundary.
- **Consequences:** A duplicate phone update must map the unique-index failure to a French
  message, and the app session must refresh after a successful save so Home shows the new
  name. E-mail/password changes remain out of scope. The single screen was chosen over a
  separate "Mes adresses" destination at the project owner's request.
- **Evidence:** `docs/source/CAHIER_DES_CHARGES.md` C-12/C-13,
  `supabase/migrations/20261114150000_enforce_active_account_access.sql`,
  `supabase/migrations/20261113233025_protect_user_role_and_status.sql`,
  `supabase/migrations/20261118120000_client_signup_phone_guard.sql`,
  `apps/android/app/src/main/java/com/ia/tawsilfood/ui/profile/`,
  `docs/ai/CURRENT_TASK.md` §2.8 and §9.7.

### ADR-022 — Address deletion never cascades into order history

- **Status:** Confirmed and verified on physical device by project owner (2026-11-20).
- **Date:** 2026-11-19
- **Context:** `addresses_delete_own` lets a client delete their own address, but
  `orders.address_id` is a `NOT NULL` foreign key with no `ON DELETE` action. An address
  used by a past order is part of that order's delivery record.
- **Decision:** Delete addresses with a direct RLS-scoped `DELETE`. If an order references
  the address, let the foreign key reject the delete, keep the row visible, and show a
  French explanation that the address is tied to order history. Do not add a cascade,
  soft-delete column, or schema migration for this task.
- **Rationale:** Preserving the address referenced by an order protects history and avoids
  a destructive schema change for a convenience feature. RLS remains the delete boundary.
- **Consequences:** A client cannot remove an address that was used by any order. The
  repository adds an explicit `user_id` filter and a `select("id")` so a delete that
  matches no row (already removed, not visible, or not permitted) is reported instead of
  treated as success. If archival becomes a requirement, a separate reviewed migration
  would be needed.
- **Evidence:** `supabase/migrations/20261113213152_initial_schema.sql` (orders/addresses
  foreign key), `supabase/migrations/20261114150000_enforce_active_account_access.sql`
  (`addresses_delete_own`), `apps/android/core/auth/src/main/java/com/ia/tawsilfood/auth/AddressRepository.kt`,
  `docs/ai/CURRENT_TASK.md` §2.8, §3, and §9.7.

### ADR-023 — Android Delivery app navigation and status-based splash routing (L-01)

- **Status:** Confirmed and verified on physical device by project owner (2026-11-20).
- **Date:** 2026-11-20
- **Context:** Day 8 requires building the Delivery application (`:app-delivery`), starting
  with `L-01 Écran de démarrage`. Unlike the Client app, delivery partners have no guest
  browsing mode; they must be strictly authenticated and routed according to their `DELIVERY`
  account status (`ACTIVE`, `PENDING`, `SUSPENDED`).
- **Decision:** Establish Jetpack Navigation Compose in `app-delivery` with a `DeliveryApp`
  navigation host. `L-01 DeliverySplashScreen` queries `restoreProfile()` and uses
  `determineAuthAccess(profile, "DELIVERY")`:
  - No session routes to `Login` (L-02).
  - Role `DELIVERY` + status `ACTIVE` routes to delivery home (L-05).
  - Role `DELIVERY` + status `PENDING` routes to waiting screen (L-04).
  - Role `DELIVERY` + status `SUSPENDED` routes to suspension screen (L-04).
  - Non-DELIVERY role or unrecognized status is blocked with an explanation and sign-out action.
  The splash holds presentation for a minimum of 900 ms to ensure visual continuity.
- **Rationale:** Ensures delivery order endpoints and actions cannot be accessed by
  unauthenticated, wrong-role, or non-active accounts even at the UI level, reinforcing
  backend RLS security.
- **Consequences:** Subsequent Day 8 screens (`L-02` through `L-05`) connect directly into
  this navigation graph at their respective routes.
- **Evidence:** `docs/source/DEVELOPMENT_ROADMAP.md` Day 8,
  `docs/source/CAHIER_DES_CHARGES.md` §15.2,
  `apps/android/app-delivery/src/main/java/com/ia/tawsilfood/delivery/`,
  `docs/ai/CURRENT_TASK.md` §2.9 and §9.8.

### ADR-024 — Splash UI is shared in `:core:auth` with explicit per-app branding

- **Status:** Implemented and build-verified (2026-11-22); owner device check pending.
- **Date:** 2026-11-22
- **Context:** The Client and Delivery splash screens duplicated the same hero, message-card,
  and version-footer composables in two app modules, so every copy changed independently.
  Extracting them exposed a second problem: `:core:auth` and the app modules can both declare
  a resource named `brand_logo`, and the app copy silently shadows the library copy after
  resource merging.
- **Decision:** Move the splash presentation to
  `:core:auth` → `TawsilSplashScreen(title, subtitle, isLoading, message, messageTitle,
  isError, logoRes, actions)`. The shared composable owns the brand gradient, animated hero,
  spinner, message card, and version footer (version resolved once via `PackageManager`).
  Branding is an explicit `logoRes` parameter defaulting to the library's `brand_logo`; the
  Delivery app passes its own `delivery_brand_logo`. App modules no longer declare a
  `brand_logo` resource.
- **Rationale:** One implementation keeps both apps visually consistent, and an explicit
  parameter is safer and easier to read than relying on resource-shadowing order.
- **Splash timing:** both splash view models hold the screen for a minimum of 3 seconds
  (`MINIMUM_SPLASH_MILLIS = 3_000L`) and apply the hold to every terminal state. This
  supersedes the 900 ms hold recorded in ADR-023. The effective duration is
  `max(3 s, verification time)`, so a slow or offline check keeps the splash visible rather
  than navigating; failures stay on the retry card.
- **Consequences:** New splash states only need a new call site in the app module; a new brand
  variant must be passed as `logoRes` instead of overriding a library resource name. Message
  states keep their own headings (`messageTitle`) so configuration, verification-failure, and
  blocked-account cards remain distinguishable from the brand hero.
- **Evidence:** `apps/android/core/auth/src/main/java/com/ia/tawsilfood/auth/SharedSplashScreen.kt`,
  `apps/android/app/src/main/java/com/ia/tawsilfood/ui/splash/SplashScreen.kt`,
  `apps/android/app-delivery/src/main/java/com/ia/tawsilfood/delivery/ui/splash/DeliverySplashScreen.kt`,
  `docs/ai/CURRENT_TASK.md` §9.20.

## Proposed or Unverified Decisions

Record proposals here until their implementation and approval are verified.

### ADR-017 — C-08 address picker uses MapLibre, OpenFreeMap, and Android Geocoder

- **Status:** Confirmed by the project owner
- **Date:** 2026-11-18
- **Context:** C-08 requires a map with a draggable marker, reverse geocoding, and stored
  coordinates. The project cannot activate Google Cloud billing, so Google Maps and
  paid geocoding services are excluded from the MVP.
- **Decision:** Use the native MapLibre Android SDK
  (`org.maplibre.gl:android-sdk:13.7.1`) embedded in Compose with `AndroidView`.
  Render the OpenFreeMap Liberty style
  (`https://tiles.openfreemap.org/styles/liberty`), which is based on OpenStreetMap
  data. Use Android's asynchronous `Geocoder`; never add Google Geocoding, Places,
  an Edge Function, or a paid geocoding provider for this MVP. Persist addresses
  through the existing Supabase client and `addresses_insert_own`.
- **Rationale:** This avoids Google Cloud billing and client/API-key management while
  using an open map stack compatible with the current Android application. The native
  SDK avoids coupling the project to the newer Kotlin/Compose requirements of the
  `maplibre-compose` wrapper; `AndroidView` keeps the integration local to the Client
  screen. Android Geocoder satisfies the MVP without a service credential, while manual
  address editing handles devices with no geocoder result.
- **Consequences:** OpenFreeMap attribution must remain visible and the app must comply
  with its public-instance policy: normal interactive viewport requests only, no bulk
  tile scraping or unapproved offline downloads, and no assumption of an SLA. The
  public style requires no API key or registration, but its availability and terms are
  external dependencies. MapLibre style/network failures and Geocoder failures must
  produce French UI errors without crashing, and the address field must remain manually
  editable.
- **Evidence:** `docs/source/DEVELOPMENT_ROADMAP.md` Day 7,
  `docs/source/CAHIER_DES_CHARGES.md` §15.1 C-08,
  `supabase/migrations/20261113232255_configure_addresses_policies.sql`,
  `supabase/migrations/20261114150000_enforce_active_account_access.sql`,
  OpenFreeMap Quick Start and Terms of Service:
  `https://openfreemap.org/quick_start/`, `https://openfreemap.org/tos/`.

---

## Future entries

Use this format:

### ADR-XXX — Decision title

- **Status:** Proposed / Confirmed / Superseded
- **Date:** YYYY-MM-DD
- **Context:** What problem or constraint required a decision?
- **Decision:** What was selected?
- **Rationale:** Why was it selected?
- **Consequences:** What must future development respect?
- **Evidence:** Relevant source files, documentation, or tests.

### ADR-012 — AuthFlow extended with optional pending/suspended callbacks for Delivery

- **Status:** Confirmed
- **Date:** 2026-11-20
- **Decision:** The shared `AuthFlow` gains optional `onPending` and `onSuspended` callbacks
  invoked for the corresponding `AuthAccessDecision`. Existing callers (Client) leave them null
  and retain the denial-message behavior.
- **Rationale:** Delivery partners may legitimately be PENDING/SUSPENDED and must be routed to
  holding screens on sign-in, whereas the client flow treats those states as access denial.
  Adding optional callbacks avoids duplicating AuthFlow or weakening the client behavior.
- **Consequences:** AuthFlow remains the single shared entry point; new Delivery flows reuse it
  without role-specific forks.

### ADR-013 — Delivery signup creates a PENDING delivery profile

- **Status:** Confirmed
- **Date:** 2026-11-20
- **Decision:** Delivery registration sends `signup_role = DELIVERY` in Supabase Auth metadata,
  and the shared signup trigger creates a `DELIVERY` profile with `status = PENDING`.
- **Rationale:** Delivery partners must be validated by an admin before they can operate, unlike
  clients who are created `ACTIVE`. The shared `RegistrationFlow` therefore routes PENDING
  deliveries to the pending holding screen.
- **Consequences:** The shared `signUp` accepts an optional `signupRole` (default `CLIENT`); the
  client flow is unchanged. Delivery accounts require admin approval before reaching the active
  delivery home.

### ADR-014 — Suspended delivery accounts are detected via Supabase Auth ban

- **Status:** Confirmed
- **Date:** 2026-11-20
- **Decision:** A `SUSPENDED` account is banned at Supabase Auth (`set-user-status`), so it cannot
  sign in or restore a session. The Delivery app detects `user_banned` (`isAuthBanned`) in both
  sign-in and splash verification and routes to the suspended screen, signing out any stale
  local session.
- **Rationale:** Without this, banned accounts surface as generic "verification failed" or
  "connection failed" errors and can never reach the suspended holding screen.
- **Consequences:** The suspended screen is reachable with a null profile; sign-out remains
  available. No RLS or schema change.

### ADR-015 — Delivery available orders read through existing RLS

- **Status:** Confirmed
- **Date:** 2026-11-20
- **Decision:** The delivery home lists `AVAILABLE_FOR_DELIVERY` orders using the existing
  `orders_select_authorized` policy (which exposes available orders to active delivery users) and
  resolves restaurant names through `restaurants_select_authenticated`. No new policy, RPC, or
  write path was added.
- **Rationale:** RLS is the security boundary; delivery order reads are already authorized for
  available orders. Keeping L-05 read-only avoids weakening policies or adding untested write
  flows.
- **Consequences:** Order acceptance (L-06) and status transitions require a verified backend
  path and must be reported before changing the backend.

### ADR-016 — Delivery order acceptance via a SECURITY DEFINER RPC

- **Status:** Confirmed
- **Date:** 2026-11-20
- **Decision:** Delivery partners accept an available order through the new `accept_delivery`
  RPC (`SECURITY DEFINER`, `search_path = ''`) rather than a client `UPDATE`. It atomically
  transitions `AVAILABLE_FOR_DELIVERY → ASSIGNED` and sets `delivery_id = auth.uid()` only when
  the order is still available and unassigned.
- **Rationale:** RLS alone cannot guarantee a single winner among concurrent drivers; the
  conditional update enforces exactly one successful acceptance. Client-side updates are not an
  authorization boundary.
- **Consequences:** `EXECUTE` is granted to `authenticated` only; no write policy was added.
  Order status progression (L-08) still requires a verified RPC path.

### ADR-017 — Delivery status and location updates via SECURITY DEFINER RPCs

- **Status:** Confirmed
- **Date:** 2026-11-20
- **Decision:** Delivery status transitions and GPS sharing go through `update_delivery_status`
  and `update_driver_location` RPCs (`SECURITY DEFINER`, `search_path = ''`), not client
  `UPDATE`s. Each derives the caller from `auth.uid()`, requires an active `DELIVERY` who owns the
  order, and enforces the allowed transition/status/coordinate rules.
- **Rationale:** RLS alone cannot enforce allowed transitions or coordinate bounds, and client
  updates are not an authorization boundary. The RPCs also guarantee a concurrent driver cannot
  overwrite another's status.
- **Consequences:** `EXECUTE` is granted to `authenticated` only; no write policy was added. GPS
  sharing is limited to `ASSIGNED`/`PICKED_UP` by the database.

### ADR-018 — Client tracking uses periodic polling instead of Realtime

- **Status:** Confirmed
- **Date:** 2026-11-21
- **Decision:** The Client order-tracking screen updates status and driver position by polling
  `getDetail()` every 15 seconds while the order is `ASSIGNED`/`PICKED_UP`, rather than a Supabase
  Realtime subscription.
- **Rationale:** The roadmap explicitly allows periodic position refresh as a fallback to
  Realtime. Polling is simpler, needs no new client dependency, and respects the existing RLS read
  path. Polling stops automatically for any non-active status.
- **Consequences:** Updates lag by up to ~15 seconds. A future task may add Realtime without
  changing the read model.

### ADR-019 — Day 10 notifications use a Vault-backed pg_net webhook and FCM HTTP v1

- **Status:** Confirmed
- **Date:** 2026-11-21
- **Decision:** Order notifications are triggered by database triggers that call an Edge Function
  through `pg_net`, with the function URL and shared secret stored in Supabase Vault. The Edge
  Function authenticates to FCM using the FCM HTTP v1 API and a service-account JWT. The existing
  `users.fcm_token` column is reused for device tokens.
- **Rationale:** Keeps all Firebase service-account and webhook secrets server-side, avoids
  client-side notification triggers, and reuses the existing token column and RLS boundaries.
- **Consequences:** Notification delivery depends on Vault secrets and the Edge Function being
  deployed; pg_net requests are asynchronous and cannot roll back order transactions.

### ADR-020 — Shared splash screen lives in `:core:auth`

- **Status:** Confirmed
- **Date:** 2026-11-22
- **Decision:** The splash UI is implemented once in `:core:auth` as `TawsilSplashScreen` and
  reused by both Android apps, with the brand logo and app version at the bottom.
- **Rationale:** Avoids duplicated splash implementations and keeps the brand presentation
  consistent across the client and delivery apps.
- **Consequences:** `:core:auth` now carries the shared brand drawable and splash composable.

### ADR-026 — Idempotency key for `create_orders`

- **Status:** Confirmed — implemented in source, build-verified, not yet remotely applied or device-verified.
- **Date:** 2026-11-28
- **Context:** `create_orders` had no idempotency key (ADR-018 acknowledged this as a known limitation). A lost HTTP response after commit could lead to duplicate orders when the user retries checkout.
- **Decision:** Add an optional `p_idempotency_key text` parameter to `create_orders`. The function checks whether orders with that key already exist for the caller and returns them instead of creating duplicates. A partial unique index on `orders.idempotency_key` (where not null) enforces uniqueness at the database level. The client generates `UUID.randomUUID()` per checkout attempt.
- **Rationale:** Prevents duplicate orders without weakening the security boundary (`SECURITY DEFINER`, `search_path = ''`, `EXECUTE` to `authenticated` only). The key is client-generated and opaque; the database never trusts caller-supplied prices, status, or IDs.
- **Consequences:** Two new migrations must be applied to the remote Supabase project before this takes effect. `:app:testDebugUnitTest` still fails (pre-existing classpath issue), so there is no automated test coverage. Not device-verified by an AI session.
- **Evidence:** `supabase/migrations/20261128120000_add_idempotency_key_to_orders.sql`, `supabase/migrations/20261128130000_add_idempotency_to_create_orders.sql`, `core/auth/.../OrderRepository.kt`, `app/.../ui/checkout/CheckoutViewModel.kt`, `docs/rpc-contracts.md`.

### ADR-027 — Resend confirmation email is CLIENT-only

- **Status:** Confirmed — implemented in source, build-verified, not device-verified.
- **Date:** 2026-11-28
- **Context:** `RegistrationFlow` already showed an awaiting-confirmation state after signup with no way to re-send the confirmation e-mail. `AuthFlow` sign-in surfaces the "e-mail not confirmed" error with no recovery path.
- **Decision:** Add `SupabaseAuthRepository.resendConfirmation(email)`, which re-invokes `signUpWith` so Supabase sends a new confirmation link. `AuthFlow` shows a "Renvoyer l'e-mail de confirmation" button when the sign-in error mentions confirmation; `RegistrationFlow` shows one while awaiting confirmation. Both are gated on `expectedRole == "CLIENT"`; Delivery accounts are admin-activated (PENDING → ACTIVE by admin), not e-mail-confirmed, so they never see the button.
- **Rationale:** Delivery partners do not require e-mail confirmation; their accounts are validated by an administrator. Gating prevents Delivery users from seeing an irrelevant action.
- **Consequences:** No backend, migration, RLS, or schema change. `signUpWith` is idempotent for re-sending. Device verification remains an owner action.
- **Evidence:** `core/auth/.../SupabaseAuthRepository.kt`, `core/auth/.../AuthFlow.kt`.

### ADR-028 — Idempotency index is composite (key + restaurant) to allow multi-restaurant checkout

- **Status:** Confirmed — fix applied to local and remote (2026-11-30); multi-restaurant checkout and replay verified via REST on both.
- **Date:** 2026-11-30
- **Context:** ADR-026's partial unique index on `orders.idempotency_key` alone blocked multi-restaurant checkout. `create_orders` inserts one order per restaurant sharing the single per-checkout key, so the second restaurant's insert raised `23505` and rolled back the whole transaction. Single-restaurant carts worked, which masked the defect. The replay branch also raised `42702` (ambiguous `restaurant_id`) because its `RETURN QUERY` selected columns unqualified.
- **Decision:** Widen the unique index to `(idempotency_key, restaurant_id)` (still partial `WHERE idempotency_key IS NOT NULL`) and qualify the replay `RETURN QUERY` columns with a table alias. Idempotency is preserved: a retry with the same key returns the existing orders (one per restaurant) without creating duplicates.
- **Rationale:** One key per checkout attempt must map to N orders (one per restaurant); uniqueness belongs at the (key, restaurant) grain. No security boundary changes (`SECURITY DEFINER`, `search_path = ''`, `EXECUTE` to `authenticated` only).
- **Consequences:** Two new migrations (`20261130120000`, `20261130130000`) applied locally and remotely. Historical seeded orders have `idempotency_key = NULL` and are unaffected. No automated test (pre-existing `:app:testDebugUnitTest` classpath failure); verified by direct REST calls on local and remote.
- **Evidence:** `supabase/migrations/20261130120000_fix_idempotency_index_multi_restaurant.sql`, `supabase/migrations/20261130130000_fix_create_orders_idempotency_replay.sql`.

