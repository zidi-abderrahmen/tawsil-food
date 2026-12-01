# TawsilFood — Current AI Task

## 1. Current Task

**Task: Presentation preparation track (feature-freeze; no new development).**

Source: `.kilo/plans/1796061908400-project-assessment-report.md` (project assessment report,
2026-11-30). The MVP is feature-complete and feature-frozen; all 35 screens are implemented
and owner device-verified, and the tree is clean and merged to `main` (through PR #52).

Active preparation items (see the report's handoff):
1. **Owner:** confirm remote Supabase migration state, including the two idempotency
   migrations `20261128120000`/`20261128130000`; apply if missing.
2. **Owner:** prepare the demo dataset (2 restaurants + menus, 2 owners, admin, 1 ACTIVE +
   1 PENDING driver) and run the 14-step demo scenario end-to-end once. **DONE 2026-11-30** —
   production-grade dataset seeded (local + remote) and all 14 steps owner-verified passing.
3. **Docs (done 2026-11-30):** tick C-01/C-06/C-07 (already `[x]`), refresh
   `PROJECT_STATE.md` to the merged state, add a `CHANGELOG.md` entry, refresh
   the root `README.md` as a complete professional GitHub README, and rewrite
   `apps/web/README.md` and `apps/android/README.md` with per-app structure
   including environment examples. **DONE** — root README rewritten (title/slogan,
   badges, live-demo placeholder, table of contents, overview, feature matrix by
   actor, screenshot placeholders, tech stack, database, security, project
   context, getting started, roadmap, license, author); `apps/web/README.md`
   (overview, Admin/Restaurant features, tech stack, security, getting started
   with `.env.local` example); `apps/android/README.md` (overview, Client/Delivery
   features, tech stack, security, getting started with `local.properties`
   example). Only implemented features and actual repository technologies are
   described.
4. **Optional, only if time remains:** diagnose `:app:testDebugUnitTest` classpath failure.
   Do not change product code.
5. **Out of scope until after the defence:** new features, UI redesign, `AdminArea.tsx`
   refactor, `:core:auth` split.

The historical Day 10 task and per-screen completion records below are retained for context.

---

**Task (historical): Day 10 — FCM push notifications and four-application integration.**

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 10: FCM token registration, status-change push
  notifications, Realtime for restaurant and available deliveries, four-app verification.
- `docs/source/CAHIER_DES_CHARGES.md`.

Status: **Complete and owner device-verified on physical Android phones (2026-11-21).**

**Post-Day-10 hardening (2026-11-22): shared splash screen extracted to `:core:auth`.**
Implemented in source and build-verified; owner device check pending. The Client and Delivery
splash screens now delegate to one composable, message cards keep their specific headings, and
Delivery branding is an explicit `logoRes` parameter. Details are in §9.20.

**C-11 client tracking is complete and owner device-verified.** Implemented in source,
build-verified, and verified on a physical Android phone by the project owner on 2026-11-21. The
client order detail now shows a live tracking map and polls status/driver position while active.
Details are in §2.18 and §9.17.

**L-09 is complete and owner device-verified.** Details are in §2.17 and §9.16.

**L-08 is complete and owner device-verified.** Details are in §2.16 and §9.15.

**L-07 is complete and owner device-verified.** Details are in §2.15 and §9.14.

**L-06 is complete and owner device-verified.** Details are in §2.14 and §9.13.

**L-05 is complete and owner device-verified.** Details are in §2.13 and §9.12.

**L-04 is complete and owner device-verified.** Details are in §2.12 and §9.11.

**L-03 is complete and owner device-verified.** Details are in §2.11 and §9.10.

**L-02 is complete and owner device-verified.** Details are in §2.10, §3, and §9.9.

**L-01 is complete and owner device-verified.** Details are in §2.9, §3, and §9.8.

**Day 7 tasks (C-12 + C-13) are complete.** The combined profile and saved addresses
screen was implemented in source, Android build-verified, verified against local Supabase
policies in a rolled-back transaction, and verified end-to-end on a physical Android phone
by the project owner on 2026-11-20 ("everything is working great, the migrations are
remotely pushed"). **Owner report; not independently reproduced by an AI session.**
Details are in §2.8, §3, and §9.7.

**C-11 is complete and merged.** Source and the `cancel_order` migration were committed
and merged through PR #30 (`5cf7261`); the project owner confirmed remote migration
application and device-tested the flow on a physical Android phone. Details are in §2.7,
§3, and §9.6.

**C-10 is complete and merged.** Implemented in source, Android build-verified, and
verified by the project owner on a physical Android phone on 2026-11-19 (PR #29, `b660d0b`).
Details are in §2.6, §3, and §9.5.

**C-09 is complete and merged.** Checkout was implemented, build-verified, SQL-verified
against a local rollback transaction, and owner-verified on a physical Android phone on
2026-11-19 after the remote migration was pushed (PR #28, `1294dff`). Details are in §2.5,
§3, and §9.4.

**C-08** is implemented and merged into `main` through PR #27 (`ceaabcf`).

**Earlier tasks:** C-01 to C-07 are owner-reported working on a physical Android phone.

## 2. Implementation State

### 2.1 C-03 delivered

- `core/auth/.../Category.kt` — `@Serializable` category (`id`, `nom`).
- `core/auth/.../MenuItem.kt` — `@Serializable` dish (`category_id`, `nom`, `description`,
  `prix`, `image_url`, `is_available`) plus `MenuSection`.
- `core/auth/.../RestaurantRepository.kt` — adds `loadMenu(restaurantId)` (categories then
  dishes by `category_id in (...)`, grouped by category, empty categories dropped) and now
  selects `logo_url`/`cover_url` in `listActiveRestaurants()`.
- `app/.../ui/restaurant/RestaurantDetailViewModel.kt` — loads one restaurant menu, retry,
  loading/content/failure states, missing-configuration message.
- `app/.../ui/restaurant/RestaurantDetailScreen.kt` — detail screen: collapsing cover header
  (190dp → 56dp bar with back, logo, name), logo/name/address/description, menu grouped by
  category, dish cards (image, name, description, price, unavailable badge), disabled
  "Ajouter" placeholder, loading/empty/error/retry states, system back.
- `app/.../ClientApp.kt` — manual sealed-state navigation gains `Detail(session, restaurant)`;
  Home → Detail and back preserve the session.
- `app/.../ui/home/HomeScreen.kt` — restaurant cards are clickable; search/catalogue behaviour
  unchanged.
- `gradle/libs.versions.toml` + `app/build.gradle.kts` — Coil `3.3.0` (`coil-compose`,
  `coil-network-okhttp`). 3.3.0 is pinned for Kotlin 2.2.x compatibility (ADR-010).

Verified RLS (migrations, unchanged): `categories_select_public` and
`menu_items_select_public` only expose rows belonging to an active restaurant. RLS remains
the authorization boundary; repository filters are defense in depth.

Known limitations:

- Home cards still use initial-letter avatars instead of restaurant logos (C-02 deviation
  under ADR-008; the query now includes the URLs but Home does not render them).
- Dish cards now open the C-04 sheet; available dishes can be added to the local cart.
- Categories and dishes are sorted by name; the schema has no display-order column.
- Categories without dishes are hidden; the empty-menu state is shown when none remain.
- The menu is fetched when the detail screen opens; the restaurant itself is passed from Home.

### 2.2 C-04 delivered

- `app/.../ui/cart/ClientCart.kt` — immutable in-memory cart with restaurant-aware
  `CartItem` entries; adding the same dish increments its quantity.
- `app/.../ClientApp.kt` — owns the cart for the current client app session and passes
  the add callback to the restaurant detail screen.
- `app/.../ui/restaurant/RestaurantDetailScreen.kt` — dish cards open a Material 3
  modal sheet with image, description, price, quantity controls, computed total, and
  add action. Unavailable dishes remain viewable but cannot be added.
- Cart insertion is guest-compatible and does not add persistence or backend dependencies.

### 2.3 C-05 delivered

- `app/.../ui/cart/CartScreen.kt` — restaurant-grouped cart with item images or initials,
  quantity controls, removal, per-restaurant subtotal/delivery fee/total, and overall
  cart total.
- `app/.../ui/cart/ClientCart.kt` — adds quantity updates, removal, item count, restaurant
  delivery fees, and grand-total calculation.
- `app/.../ClientApp.kt` — adds the Cart destination and keeps the app-level cart across
  Home, Detail, Cart, and SignIn navigation.
- `app/.../ui/home/HomeScreen.kt` — adds a "Panier" entry point with the current item count.
- `app/src/test/.../ui/cart/ClientCartTest.kt` — focused cart-model tests for merging,
  multi-restaurant support, quantity/removal, and totals.
- The Home header now has a stable brand row and a green cart item-count badge.
- The Cart header has a visible back button and a more structured elevated layout.

### 2.4 C-07 registration screen delivered (2026-11-18)

Registration experience:

- `core/auth/.../AuthFlow.kt` — `RegistrationFlow` body is now scrollable and
  IME-aware (`verticalScroll` + `imePadding`), so step 2 stays reachable on small
  screens with the keyboard open. Registration success now runs through
  `determineAuthAccess(profile, expectedRole)` exactly like sign-in; a session is only
  accepted when the decision is `ALLOWED`, otherwise the app signs out and shows the
  shared French denial message.
- `core/auth/.../AuthDeepLink.kt` — shared `tawsilfood://auth/confirm` deep link
  constants and `normalizePhone()`.
- `core/auth/.../AuthAccess.kt` — shared `authAccessMessage()` helper (also used by
  the Client splash and verification flows).
- Duplicate phone handling: the screen calls the `is_phone_registered` RPC before
  `signUp`. A French message asks the user to sign in or use another number. The
  backend unique index remains the enforcement boundary (see §9).
- Duplicate e-mail handling: the message is neutral ("Si cette adresse e-mail n’est
  pas déjà utilisée…") to preserve Supabase’s e-mail enumeration protection.
- Password fields (sign-in, registration password, registration confirmation) now
  have show/hide toggles (`ic_visibility`/`ic_visibility_off` vector drawables in
  `core/auth/src/main/res/drawable`). The typed value is preserved.

Splash and session restoration:

- `SplashViewModel` enforces a 900 ms minimum branded splash, so a fast session
  check no longer skips the splash on fast devices.
- `SplashViewModel.verifySession()` maps unexpected errors to a French message.
- `SupabaseAuthRepository.restoreProfile()` now awaits Supabase Auth initialization
  (`awaitInitialization()`) before reading the persisted session, so startup no
  longer races session restoration from storage.

Sign-out:

- `core/auth/.../SignOutDialog.kt` — shared `SignOutConfirmationDialog` with the
  French title/message/actions (`Annuler`, `Se déconnecter`).
- Used by the shared `AuthFlow` account screen and the Client Home header. The user
  stays signed in when `Annuler` is chosen. The splash "blocked account" recovery
  action still signs out directly, so a suspended account is not trapped.

E-mail confirmation deep link:

- `app/src/main/AndroidManifest.xml` — `MainActivity` uses `launchMode="singleTask"`
  and declares the `tawsilfood://auth/confirm` VIEW intent-filter (scheme, host,
  path prefix). Single-task delivery preserves the in-memory cart when the app is
  already running in the background.
- `MainActivity` forwards the callback URI from `onCreate`/`onNewIntent` to
  `ClientApp`.
- `ClientApp` routes to a new `email-verification` destination, imports the session
  through `SupabaseAuthRepository.completeEmailVerification()` (with auto-refresh, so
  the restored session is persisted for the next cold start), applies
  `determineAuthAccess`, restores the `CLIENT` session, and returns to Home. The
  splash cannot overwrite this session while verification is running.
- `ui/auth/EmailVerificationViewModel.kt` + `EmailVerificationScreen.kt` — French
  "Vérification de l’adresse e-mail" states: verifying, success, failure with
  retry/back, and share the app brand.
- `SupabaseClientProvider` configures the Auth plugin with the custom scheme/host
  and the implicit flow (tokens arrive in the URL fragment).
- `SupabaseAuthRepository.signUp()` now always sends the Client redirect URL
  (`supabase.authRedirectUrl` override, otherwise `tawsilfood://auth/confirm`),
  so confirmation e-mails no longer fall back to `localhost:3000`.
- `supabase/config.toml` adds `tawsilfood://auth/confirm` to the local redirect
  allowlist. The remote project was configured by the owner before the successful
  device test (§9.1).

Backend (applied by the project owner before the device test):

- `supabase/migrations/20261118120000_client_signup_phone_guard.sql` —
  `public.normalize_phone()`, a unique index on the normalized phone
  (`users_telephone_unique`), and the `SECURITY DEFINER` boolean RPC
  `public.is_phone_registered(text)` granted to `anon`/`authenticated`.
  The migration fails with an explicit message if duplicate phones already exist.

### 2.5 C-09 checkout delivered (2026-11-19)

Backend:

- `supabase/migrations/20261119120000_create_orders.sql` —
  `public.create_orders(p_address_id uuid, p_items jsonb)`, `SECURITY DEFINER` with
  `SET search_path = ''`. Requires an authenticated active `CLIENT`, an address owned by
  the caller, a non-empty array of `{menu_item_id, quantity}`, positive integer
  quantities, available dishes, active restaurants, and configured
  `commission_rate`/`delivery_fee`.
- Creates one `CREATED` order per restaurant plus its `order_items` in a single
  transaction. Duplicate dish lines are summed. `prix_unitaire` is snapshotted,
  `commission_amount` is computed per line, and `subtotal`, `delivery_fee`,
  `total_price`, and `platform_profit` are derived by the database; no monetary value is
  accepted from the client.
- Stable errors: `AUTH_REQUIRED`, `ACCESS_DENIED`, `ADDRESS_NOT_OWNED`,
  `INVALID_ARGUMENT`, `MENU_ITEM_UNAVAILABLE`, `RESTAURANT_INACTIVE`,
  `PRICING_NOT_CONFIGURED`. `EXECUTE` is granted to `authenticated` only.
- No RLS policy was added or weakened. `orders`/`order_items` remain write-restricted to
  authorized functions.

Android data layer (`:core:auth`):

- `Order.kt` — `OrderLine`, `CreatedOrder`.
- `OrderRepository.kt` — calls `create_orders` with only the address id and
  `(menu_item_id, quantity)` lines.
- `AddressRepository.listOwned()` — selects the caller's addresses through the existing
  `addresses_select` RLS policy and sorts them by label.

Android UI/navigation:

- `app/.../ui/checkout/CheckoutViewModel.kt` and `CheckoutScreen.kt` — saved-address
  chooser, "Ajouter une adresse" entry to the C-08 map, per-restaurant lines with
  subtotal and delivery fee, total to pay, "Paiement à la livraison", confirm action,
  French loading/error states, and a confirmation screen with the number of created
  orders and the database total.
- `app/.../ClientApp.kt` — new `Checkout` destination. Authenticated Cart "Commander"
  opens checkout; guests keep the sign-in redirect and the cart. The cart (memory and
  `CartStorage`) is cleared immediately when the database confirms, so a process death
  on the confirmation screen cannot reorder the same cart. Confirmation returns Home.
- Backend refusals keep the cart and show a French message, except cart-clearing on
  success.

Known limitations:

- `create_orders` has no idempotency key: if the response is lost after the transaction
  commits, a retry can create a second set of orders.
- Checkout lists saved addresses and adds new ones; address listing/deletion management
  remains C-13.
- The cart summary uses local prices for review; only the database totals are
  authoritative.

### 2.6 C-10 client order history delivered (2026-11-19)

Data layer (`:core:auth`):

- `Order.kt` — adds `OrderSummary` (`id`, `restaurant_id`, `restaurantName`, `status`,
  `total_price`, `created_at`). `restaurantName` is nullable and resolved separately.
- `OrderRepository.listMine()` — selects only `id`, `restaurant_id`, `status`,
  `total_price`, and `created_at` from `orders`, filters `client_id = auth.uid()`, and
  orders by `created_at` descending. Restaurant names are resolved with a second
  `restaurants` query (`id`, `nom`); a restaurant hidden by RLS (for example a
  deactivated one) leaves the name null instead of dropping the order. The explicit
  `client_id` filter is defense in depth; `orders_select_authorized` remains the
  authorization boundary.

Android UI/navigation:

- `app/.../ui/orders/OrdersViewModel.kt` — loading/content/failure state, retry, and a
  guarded reload that runs on init and whenever the screen resumes.
- `app/.../ui/orders/OrdersScreen.kt` — brand header with back and order count,
  newest-first list rows with restaurant initial/name, French date, `%.3f DT` total, and
  a French status badge; loading, empty ("Aucune commande" + browse action), and
  error/retry states. Rows are not clickable (C-11 detail/tracking is out of scope).
- `app/.../ui/orders/OrderPresentation.kt` — `orderStatusLabel`,
  `formatOrderDate` (`dd MMM yyyy 'à' HH:mm`, device timezone), and price formatting.
- `app/.../ui/home/HomeScreen.kt` — a "Mes commandes" account row above the search field,
  shown only to signed-in `CLIENT` users.
- `app/.../ClientApp.kt` — `Orders` destination, Home callback, and a defensive guest
  redirect to sign-in. The redirect is UX only; RLS still protects the data.

Resolved choices:

- Entry point: account row above the Home search field (signed-in clients only).
- Date: `19 nov. 2026 à 14:05`.
- No pagination; a single newest-first query with an `N commande(s)` header label.

Known limitations:

- A client whose account becomes suspended while the app is open sees an empty list,
  because `orders_select_authorized` stops returning rows; the UI cannot distinguish this
  from "no orders" without a new server check.
- No pagination: the MVP history is expected to be small.
- The build environment needed an explicit daemon/toolchain JDK because the auto-detected
  VS Code JRE 25 has no `jlink`; see §3.

### 2.7 C-11 client order tracking delivered in source (2026-11-19)

Backend:

- `supabase/migrations/20261119130000_create_cancel_order.sql` — `SECURITY DEFINER` RPC
  `public.cancel_order(p_order_id uuid)` with `search_path = ''`. Requires an active
  `CLIENT` (`AUTH_REQUIRED`/`ACCESS_DENIED`), an existing order (`ORDER_NOT_FOUND`), the
  caller as owner (`ACCESS_DENIED`), and a `CREATED` status (`INVALID_TRANSITION`). The
  conditional `UPDATE … WHERE status = 'CREATED'` re-checks the state so a concurrent
  restaurant acceptance is never overwritten. `EXECUTE` is revoked from `PUBLIC`/`anon`
  and granted to `authenticated`; no write policy was added. Its remote application was
  not explicitly confirmed (the owner's device pass suggests the RPC was reachable).

Data layer (`:core:auth`):

- `Order.kt` — adds `OrderDetail`, `OrderItemDetail`, `OrderAddressDetail`,
  `CancelledOrder`, and `OrderCancellationException` with an `OrderCancellationFailure`
  enum.
- `OrderRepository.getDetail(orderId)` — reads the caller's order (`id`, restaurant,
  address, status, amounts, dates, rejection reason), its `order_items`, dish names, the
  restaurant name, and the delivery address. The explicit `client_id` filter is defense
  in depth; `orders_select_authorized` and `order_items_select_authorized` remain the
  authorization boundary. Missing restaurant/dish/address rows stay null so a deactivated
  restaurant does not drop the order.
- `OrderRepository.cancelOrder(orderId)` — calls `cancel_order` and maps backend failures
  to typed reasons.

Android UI/navigation:

- `app/.../ui/orders/OrderDetailViewModel.kt` — loading, content, not-found, and failure
  states; reload on resume; cancellation dialog state and French error mapping.
- `app/.../ui/orders/OrderDetailScreen.kt` — brand header, French status badge and
  lifecycle progression, rejection reason when `REJECTED`, restaurant/date, delivery
  address, item lines with quantities/prices, subtotal/delivery fee/total in `%.3f DT`,
  and `Annuler` only while `CREATED` with a confirmation dialog. Missing restaurant,
  dish, or address names fall back instead of hiding the order.
- `app/.../ui/orders/OrdersScreen.kt` — history rows are now clickable and open the
  detail; the status badge is shared with the detail.
- `app/.../ui/orders/OrderPresentation.kt` — lifecycle step helpers.
- `app/.../ClientApp.kt` — `orders/{orderId}` destination with the same defensive guest
  redirect as the history.

Known limitations:

- Day 8 is not implemented: no map, Realtime subscription, driver position, or Delivery
  RPCs.
- No automated test covers the detail or cancellation; `:app:testDebugUnitTest` still
  fails before assertions (§4).
- The project owner reported the flow working on a physical Android phone; no AI session
  reproduced it. The remote migration application and cross-user isolation were not
  independently checked.

### 2.8 C-12 + C-13 client profile and saved addresses delivered in source (2026-11-20)

Backend:

- No schema, migration, RLS, RPC, or Edge Function change. The screen reuses
  `users_update_own_or_admin`, the existing column grants (`nom`, `prenom`, `telephone`),
  `addresses_select`/`addresses_delete_own`, the normalized-phone unique index, the
  `protect_user_role_and_status` trigger, and the `orders.address_id` foreign key.

Data layer (`:core:auth`):

- `AuthAccess.kt` — `UserProfile` now carries `email` and `telephone`. Added
  `ProfileUpdateFailure`/`ProfileUpdateException` for typed French messages.
- `SupabaseAuthRepository.loadProfile()` — selects `nom`, `prenom`, `email`,
  `telephone`, `role`, and `status`.
- `SupabaseAuthRepository.updateProfile(nom, prenom, telephone)` — updates only those
  three columns, filtered by the caller's id, and reads the updated row back with
  `select()`. A duplicate normalized phone (23505) becomes `DUPLICATE_PHONE`.
- `Address.kt` — added `AddressDeleteFailure`/`AddressDeleteException`.
- `AddressRepository.delete(addressId)` — deletes with an explicit `id` + `user_id`
  filter and `select("id")`; an empty result means the row was already gone or is not
  visible, and a foreign-key violation (23503) becomes `IN_USE`.

Android UI/navigation:

- `app/.../ui/profile/ProfileViewModel.kt` — profile form state, validation, save,
  session-profile event, address loading/refresh, delete confirmation, and typed French
  errors. Addresses reload on resume and when returning from the map.
- `app/.../ui/profile/ProfileScreen.kt` — one destination that shows the identity summary,
  editable `Prénom`/`Nom`/`Téléphone`, read-only e-mail, save button and banners, then
  the "Mes adresses" section (list, empty state, add through the C-08 map, delete with a
  confirmation dialog), and a sign-out action using the shared dialog.
- `app/.../ui/home/HomeScreen.kt` — a "Mon profil" account row above "Mes commandes"
  for signed-in clients; the existing direct sign-out action is kept.
- `app/.../ClientApp.kt` — `profile` destination with the same defensive guest redirect
  as the other signed-in screens; a successful save refreshes the shared session so the
  Home greeting updates; sign-out returns Home and clears the stack.
- All strings are French and the existing brand components/theme are reused.

Known limitations:

- No address editing, default address, or soft deletion; an address referenced by an
  order cannot be deleted.
- E-mail, password, role, and status are not editable; e-mail and identity remain in
  Supabase Auth.
- No automated test covers the screen, and `:app:testDebugUnitTest` still fails before
  assertions (§4).
- Runtime behaviour, the live PostgREST update/delete calls, and the address-add return
  were not executed by an AI session; device verification is pending.

### 2.9 L-01 Delivery start screen (`Écran de démarrage`) delivered in source (2026-11-20)

- `apps/android/app-delivery/build.gradle.kts`: added `libs.androidx.lifecycle.viewmodel.compose`
  and `libs.androidx.navigation.compose`.
- `apps/android/app-delivery/.../ui/splash/DeliverySplashViewModel.kt`:
  - Session verification via `SupabaseAuthRepository.restoreProfile()`.
  - Role check (`DELIVERY`) and status check via `determineAuthAccess`.
  - Evaluates redirection destination:
    - No session → `DeliverySplashDestination.Login` (L-02 target)
    - `DELIVERY` + `ACTIVE` → `DeliverySplashDestination.Active` (L-05 target)
    - `DELIVERY` + `PENDING` → `DeliverySplashDestination.Pending` (L-04 target)
    - `DELIVERY` + `SUSPENDED` → `DeliverySplashDestination.Suspended` (L-04 target)
    - Non-DELIVERY or unrecognized status → `DeliverySplashUiState.Blocked` with explanation and sign-out.
  - Configuration missing and verification failed (network retry) handling.
  - 900 ms minimum branded splash duration to avoid jarring flash on fast devices.
- `apps/android/app-delivery/.../ui/splash/DeliverySplashScreen.kt`:
  - Branded presentation: `BrandMark`, "TawsilFood Livreur", "Espace Livreur", animated appearance,
    spinner "Vérification de la session…".
  - Cards for error/retry, missing configuration, and blocked account with sign-out.
- `apps/android/app-delivery/.../DeliveryApp.kt`:
  - `NavHost` with `DeliveryRoute.Splash` as start destination and minimal destination
    placeholders (`Login`, `PendingApproval`, `Suspended`, `Home`) so L-01 redirection
    can navigate without implementing out-of-scope logic.
- `apps/android/app-delivery/.../MainActivity.kt`:
  - Renders `TawsilFoodTheme { DeliveryApp() }`.

### 2.10 L-02 Delivery sign-in (`Connexion`) delivered in source (2026-11-20)

- `apps/android/core/auth/.../AuthFlow.kt`: added optional `onPending` and `onSuspended`
  callbacks (backward-compatible); invoked for the corresponding `AuthAccessDecision` in both
  the restore-profile and submit-credentials paths.
- `apps/android/app-delivery/.../DeliveryApp.kt`: `DeliveryRoute.Login` now renders `AuthFlow`
  with `expectedRole = "DELIVERY"`, routing ACTIVE → Home, PENDING → PendingApproval,
  SUSPENDED → Suspended, and a registration link to a new `DeliveryRoute.Registration`
  placeholder.

### 2.11 L-03 Delivery registration (`Inscription`) delivered in source (2026-11-20)

- `apps/android/core/auth/.../SupabaseAuthRepository.kt`: `signUp` now accepts an optional
  `signupRole: String = "CLIENT"` and writes it to the Supabase Auth metadata.
- `apps/android/core/auth/.../AuthFlow.kt`: `RegistrationFlow` passes
  `signupRole = expectedRole` to `signUp`.
- `apps/android/app-delivery/.../DeliveryApp.kt`: `DeliveryRoute.Registration` now renders
  `RegistrationFlow` with `expectedRole = "DELIVERY"`, routing by status (ACTIVE → Home,
  PENDING → PendingApproval, SUSPENDED → Suspended) and returning to Login for any other
  outcome.
- `supabase/migrations/20261120120000_delivery_signup_profile.sql`: replaces the client-only
  signup trigger with `handle_new_user_profile()`, which creates a `CLIENT`/`ACTIVE` profile for
  client signups and a `DELIVERY`/`PENDING` profile for delivery signups. No RLS or column
  grants changed.

### 2.12 L-04 Delivery holding screens (`Compte en attente de validation` / `suspendu`) delivered in source (2026-11-20)

- `apps/android/app-delivery/.../ui/holding/DeliveryAccountViewModel.kt` (new): signs out through
  `SupabaseAuthRepository` and reports completion.
- `apps/android/app-delivery/.../ui/holding/DeliveryHoldingScreens.kt` (new):
  `PendingApprovalScreen` and `SuspendedScreen` share a holding layout with title, explanation,
  account identity/status card, and a "Se déconnecter" button.
- `apps/android/app-delivery/.../DeliveryApp.kt`: `PendingApproval` and `Suspended` routes render
  the new screens with sign-out returning to Login.
- `apps/android/core/auth/.../AuthAccess.kt`: added `isAuthBanned(error)` detecting Supabase
  `user_banned` failures.
- `apps/android/core/auth/.../AuthFlow.kt`: added optional `onBanned` callback; sign-in and
  restore catch banned accounts and route to the suspended screen instead of a generic error.
- `apps/android/app-delivery/.../ui/splash/DeliverySplashViewModel.kt`: banned session
  verification signs out and routes to `Suspended` (nullable profile).
- `apps/android/app-delivery/.../DeliveryApp.kt`: `DeliverySplashDestination.Suspended` now
  accepts a nullable profile.

### 2.13 L-05 Delivery available orders (`Commandes disponibles`) delivered in source (2026-11-20)

- `apps/android/core/auth/.../Order.kt`: added `AvailableOrder`.
- `apps/android/core/auth/.../OrderRepository.kt`: added `listAvailableForDelivery()` selecting
  `AVAILABLE_FOR_DELIVERY` orders newest first and resolving restaurant names; RLS
  (`orders_select_authorized`, `restaurants_select_authenticated`) remains the boundary.
- `apps/android/app-delivery/.../ui/home/DeliveryHomeViewModel.kt` (new): loading/content/error
  state with retry.
- `apps/android/app-delivery/.../ui/home/DeliveryHomeScreen.kt` (new): header with sign-out,
  order cards (restaurant, French date, `%.3f DT` total, "Prête pour livraison"), and loading,
  empty, and error/retry states.
- `apps/android/app-delivery/.../DeliveryApp.kt`: `Home` route renders `DeliveryHomeScreen`;
  sign-out returns to Login.
- No schema, RLS, RPC, or Edge Function change.

### 2.14 L-06 Delivery available-order detail (`Détail d'une commande disponible`) delivered in source (2026-11-20)

- `supabase/migrations/20261120130000_create_accept_delivery.sql` (new): `SECURITY DEFINER`
  `accept_delivery(p_order_id uuid)` with `search_path = ''`. Requires an active `DELIVERY`
  (`private.is_active_delivery()`), an existing `AVAILABLE_FOR_DELIVERY` order with
  `delivery_id IS NULL`, and performs a conditional update to `ASSIGNED` with
  `delivery_id = auth.uid()`. Errors: `AUTH_REQUIRED`, `ACCESS_DENIED`, `ORDER_NOT_FOUND`,
  `INVALID_TRANSITION`, `ORDER_ALREADY_TAKEN`. `EXECUTE` granted to `authenticated` only.
- `apps/android/core/auth/.../Order.kt`: added `AvailableOrderDetail`, `AcceptedDelivery`,
  `DeliveryOrderFailure`, and `DeliveryOrderException`.
- `apps/android/core/auth/.../OrderRepository.kt`: added `getAvailableDetail()` (no client
  filter; RLS boundary) and `acceptDelivery()` with typed failures.
- `apps/android/app-delivery/.../ui/orders/DeliveryOrderDetailViewModel.kt` (new): loading/
  content/not-found/error states, accept action, and French error mapping.
- `apps/android/app-delivery/.../ui/orders/DeliveryOrderDetailScreen.kt` (new): restaurant,
  date, status, delivery address (when readable), item lines, subtotal/delivery fee/total, and
  "Accepter".
- `apps/android/app-delivery/.../ui/home/DeliveryHomeScreen.kt`: order cards open the detail.
- `apps/android/app-delivery/.../DeliveryApp.kt`: new `order_detail/{orderId}` route; home
  reloads after acceptance.
- No RLS policy change; the new RPC is the only backend change.

### 2.15 L-07 Delivery my deliveries (`Mes livraisons`) delivered in source (2026-11-20)

- `apps/android/core/auth/.../Order.kt`: added `AssignedOrder`.
- `apps/android/core/auth/.../OrderRepository.kt`: added `listAssignedToDelivery()` selecting
  `delivery_id = auth.uid()` orders newest first and resolving restaurant names; RLS
  (`orders_select_authorized`, `restaurants_select_authenticated`) remains the boundary.
- `apps/android/app-delivery/.../ui/orders/MyDeliveriesViewModel.kt` (new): loading/content/
  error state with retry.
- `apps/android/app-delivery/.../ui/orders/MyDeliveriesScreen.kt` (new): assigned-order cards
  (restaurant, French date, French status label, total), loading, empty, and error/retry states.
- `apps/android/app-delivery/.../ui/home/DeliveryHomeScreen.kt`: added a "Mes livraisons" top
  bar action.
- `apps/android/app-delivery/.../DeliveryApp.kt`: added `my_deliveries` route.
- No schema, RLS, RPC, or Edge Function change.

### 2.16 L-08 Delivery active delivery (`Livraison en cours`) delivered in source (2026-11-20)

- `supabase/migrations/20261120140000_create_delivery_status_and_location.sql` (new):
  `SECURITY DEFINER` `update_delivery_status(p_order_id, p_new_status)` enforcing caller-owned
  `ASSIGNED → PICKED_UP` and `PICKED_UP → DELIVERED` transitions, and
  `update_driver_location(p_order_id, p_latitude, p_longitude)` validating caller, status, and
  coordinate ranges. `EXECUTE` granted to `authenticated` only.
- `apps/android/core/auth/.../Order.kt`: added `DeliveryAddressDetail`,
  `DeliveryClientDetail`, `ActiveDeliveryDetail`, `DeliveryStatusUpdate`,
  `DriverLocationUpdate`, `DeliveryActionFailure`, `DeliveryActionException`.
- `apps/android/core/auth/.../OrderRepository.kt`: added `getActiveDeliveryDetail()` (order,
  restaurant, address with coordinates, `driver_customer_details` client),
  `updateDeliveryStatus()`, `updateDriverLocation()`, and typed failure mapping.
- `apps/android/app-delivery/.../ui/active/ActiveDeliveryViewModel.kt` (new): loading/content/
  not-found/error states, status transitions, and location sharing.
- `apps/android/app-delivery/.../ui/active/ActiveDeliveryScreen.kt` (new): MapLibre map, address,
  client info, "Commande récupérée"/"Commande livrée" actions, location permission request, and
  periodic GPS sharing while `ASSIGNED`/`PICKED_UP`.
- `apps/android/app-delivery/build.gradle.kts`: added MapLibre. `MainActivity` initializes
  MapLibre. Manifest adds location permissions.
- `apps/android/app-delivery/.../DeliveryApp.kt`: added `active_delivery/{orderId}` route;
  "Mes livraisons" rows open it.

### 2.17 L-09 Delivery profile (`Profil`) delivered in source (2026-11-21)

- `apps/android/app-delivery/.../ui/profile/DeliveryProfileViewModel.kt` (new): loads the profile
  via `SupabaseAuthRepository.restoreProfile()`, saves editable fields via `updateProfile`,
  maps duplicate-phone and other failures to French messages, and signs out.
- `apps/android/app-delivery/.../ui/profile/DeliveryProfileScreen.kt` (new): identity card,
  editable `Prénom`/`Nom`/`Téléphone`, read-only e-mail, save, and sign-out with confirmation.
- `apps/android/app-delivery/.../ui/home/DeliveryHomeScreen.kt`: added a "Profil" top bar action.
- `apps/android/app-delivery/.../DeliveryApp.kt`: added `profile` route; sign-out returns to
  Login.
- No schema, RLS, RPC, or Edge Function change; reuses existing `users_update_own_or_admin`.

### 2.18 C-11 client tracking completion (Day 9) delivered in source (2026-11-21)

- `apps/android/core/auth/.../Order.kt`: `OrderDetail` gained `driverLatitude`,
  `driverLongitude`, `driverLocationUpdatedAt`; `OrderAddressDetail` gained `latitude`/`longitude`.
- `apps/android/core/auth/.../OrderRepository.kt`: `getDetail()` now selects the driver location
  columns and address coordinates.
- `apps/android/app/.../ui/orders/OrderDetailViewModel.kt`: added a 15 s silent poll while the
  order is `ASSIGNED`/`PICKED_UP`; stops for any other status.
- `apps/android/app/.../ui/orders/OrderDetailScreen.kt`: added a `TrackingSection` with a
  MapLibre map centered on the driver (or delivery address) that follows updates, plus a
  last-update timestamp and a fallback message when no driver position is available.
- No schema, RLS, RPC, or Edge Function change. Uses the roadmap's periodic-refresh fallback
  instead of a Realtime subscription.

## 3. Verification Performed

### L-01 implementation (2026-11-20)

- `:app-delivery:assembleDebug` → **BUILD SUCCESSFUL**.
- `:app:assembleDebug` → **BUILD SUCCESSFUL** (Client app remains completely operational).
- `git diff --check` → **PASS**.
- **Owner device verification (2026-11-20):** the project owner tested the L-01 splash flow
  on a physical Android phone and reported that "it's working great". **Owner report; not
  independently reproduced by an AI session.**

### C-03 closure (2026-11-17)

- Project owner ran the detail screen on a physical Android phone and reported everything
  working, including the collapsing header, the unavailable badge, and the dark-theme text
  fixes. **Owner report; not independently reproduced.**
- `./gradlew :app:assembleDebug` → **BUILD SUCCESSFUL** after the initial implementation and
  again after the UI refinements.
- `./gradlew :app:compileDebugUnitTestKotlin` → **BUILD SUCCESSFUL** earlier in the session.
- No unit test was executed (`testDebugUnitTest` remains broken, §4), no automated UI test and
  no AI-run device/emulator check.
- The owner seeded a demo restaurant with categories, dishes, an unavailable dish, and images
  through the Supabase SQL Editor (seed SQL was provided in session, not committed).
- Git: `feature/client-restaurant-detail` committed (`5f6893d`) and pushed. `main` was not updated.

### C-04 implementation (2026-11-17)

- `./gradlew :app:compileDebugKotlin` → **BUILD SUCCESSFUL**.
- `./gradlew :app:assembleDebug` → **BUILD SUCCESSFUL**.
- `git diff --check` → **PASS**.
- Project owner tested the dish sheet, quantity selection, add-to-cart behavior, and
  unavailable-dish handling on a physical Android phone and reported everything working.
  **Owner report; not independently reproduced.**

### C-05 implementation (2026-11-17)

- `./gradlew :app:compileDebugKotlin` → **BUILD SUCCESSFUL**.
- `./gradlew :app:compileDebugUnitTestKotlin` → **BUILD SUCCESSFUL**.
- `./gradlew :app:assembleDebug` → **BUILD SUCCESSFUL**.
- `git diff --check` → **PASS**.
- `./gradlew :app:testDebugUnitTest` → **FAILED before test execution** because the Android
  test process encountered an unexpected problem, including `ExampleUnitTest`,
  `ClientCartTest`, and `RestaurantFilterTest`. This is part of the existing test-runtime
  classpath issue documented above; no unit test assertions were executed.
- No device/emulator verification was performed for C-05.
- UI refinements were applied to the Home header and Cart screen: a compact cart icon
  with a green item-count badge, a stable Home header layout, a visible cart back button,
  elevated restaurant sections, and a rounded total footer.
- Project owner later verified the complete C-05 flow and final header/cart UI on a
  physical Android phone. **Owner report; not independently reproduced.**

### C-07 hardening (2026-11-18)

- `./gradlew :app:assembleDebug` → **BUILD SUCCESSFUL** (three times: after the code
  changes, after adding Auth initialization waiting, and after the final redirect-URL
  helper + session auto-refresh fix).
- `./gradlew :app:compileDebugUnitTestKotlin` → **BUILD SUCCESSFUL** (twice).
- `./gradlew :app-delivery:assembleDebug` → **BUILD SUCCESSFUL** (shared `:core:auth`
  changes do not break the Delivery app).
- `git diff --check` → **PASS**.
- The build required a full JDK with `jlink`: the default environment picked the
  VS Code JRE 25 (no `jlink`) and failed the Android JDK image transform. The build
  was run with `JAVA_HOME=/usr/lib/jvm/jdk-21.0.10-oracle-x64`. This is an
  environment issue, not a project defect.
- `:app:testDebugUnitTest` was not run; the pre-existing test-process failure is
  still open (§4).
- No device/emulator run by the AI during the implementation session; the remote
  Supabase project was not reconfigured and the new migrations were not applied by the
  AI. Those remain owner actions (§9.1).
- The implementation session left the C-07 work uncommitted in the working tree.

### C-07 closure (2026-11-18)

- Project owner applied both migrations and allowlisted the
  `tawsilfood://auth/confirm` redirect in Supabase Auth, then
  ran the full checklist (§9.2) on a physical Android phone and reported the complete
  flow working: splash, sign-in, password visibility toggles, sign-out confirmation,
  registration validation, duplicate phone rejection, neutral duplicate e-mail
  handling, successful registration, the confirmation e-mail opening the app through
  `tawsilfood://auth/confirm`, a single `CLIENT`/`ACTIVE` profile, session restoration
  after relaunch, and the guest cart preserved.
  **Owner report; not independently reproduced by an AI session.**
- Implied by that test but not independently inspected: both migrations are applied
  remotely, `users_telephone_unique` and `is_phone_registered` exist, and
  `tawsilfood://auth/confirm` is allowlisted in the remote Auth URL configuration.
- Git: committed on `feature/client-registration` and pushed. `main` was not updated.

### C-09 implementation and closure (2026-11-19)

AI checks:

- `JAVA_HOME=/usr/lib/jvm/jdk-21.0.10-oracle-x64 ./gradlew :app:assembleDebug` →
  **BUILD SUCCESSFUL**.
- `:app-delivery:assembleDebug` → **BUILD SUCCESSFUL**.
- `git diff --check` → **PASS**.
- `create_orders` was executed against the local Supabase Postgres inside a
  `BEGIN … ROLLBACK` transaction; no row or function was persisted. Verified:
  - a two-restaurant cart produced two `CREATED` orders with matching
    `subtotal`/`delivery_fee`/`total_price`/`platform_profit`, and the
    `order_items.commission_amount` sum equalled `platform_profit`;
  - duplicate lines for one dish were merged into a single item row;
  - `AUTH_REQUIRED`, `ADDRESS_NOT_OWNED`, `INVALID_ARGUMENT` (empty array and fractional
    quantity), `MENU_ITEM_UNAVAILABLE`, `RESTAURANT_INACTIVE`, and
    `PRICING_NOT_CONFIGURED` were raised as expected;
  - failed attempts in a mixed cart created no orders (atomicity).
- `:app:testDebugUnitTest` was not executed. The pre-existing test-process classpath
  failure still blocks every JVM test (§4).
- No AI-run device/emulator check, no AI decoding of the RPC response on-device, and no
  inspection of the remote Supabase project.

Project-owner verification:

- The owner pushed `20261119120000_create_orders.sql` to the remote Supabase project and
  tested C-09 end-to-end on a physical Android phone on 2026-11-19, reporting the flow
  working.
- **Owner report; not independently reproduced.** The remote migration state and the
  HTTP/decoding path are therefore owner-verified, not AI-verified.

### C-10 implementation (2026-11-19)

- `:app:assembleDebug` → **BUILD SUCCESSFUL**.
- `:app-delivery:assembleDebug` → **BUILD SUCCESSFUL** (shared `:core:auth` read method
  does not break the Delivery app).
- `git diff --check` → **PASS**.
- Build environment: the auto-detected VS Code JRE 25 has no `jlink`, so the build used a
  full JDK 25/21 installation through the Gradle daemon/toolchain properties. This is an
  environment issue, not a project change. Exact command is recorded in §9.5.
- `:app:testDebugUnitTest` was not executed; the pre-existing test-process classpath
  failure still blocks every JVM test (§4).
- No AI device/emulator run and no AI inspection of the remote Supabase project. No
  backend, schema, RLS, RPC, or Edge Function change was made.
- **Owner device verification (2026-11-19):** the project owner installed the debug build
  on a physical Android phone, exercised the flow, and reported "everything is working
  great and well". **Owner report; not independently reproduced by an AI session.** The
  owner did not report per-item results (empty state, error path, deactivated-restaurant
  fallback), so those specific branches remain unexercised on-device unless later
  reported.

### C-11 implementation (2026-11-19)

- `:app:assembleDebug` → **BUILD SUCCESSFUL**.
- `:app-delivery:assembleDebug` → **BUILD SUCCESSFUL** (the shared `:core:auth` changes do
  not break the Delivery app).
- `git diff --check` → **PASS**.
- `cancel_order` was executed against the local Supabase Postgres inside a
  `BEGIN … ROLLBACK` transaction. Verified: owner `CREATED → CANCELLED`; second call and
  an already `ACCEPTED` order raise `INVALID_TRANSITION`; unknown id raises
  `ORDER_NOT_FOUND`; non-owner, suspended client, and restaurant-owner roles raise
  `ACCESS_DENIED`; anonymous raises `AUTH_REQUIRED`; `SECURITY DEFINER`, pinned
  `search_path`, `anon` denied, and `authenticated` allowed. Fixtures were rolled back.
- Not executed: the Kotlin detail reads and the RPC call against a live PostgREST
  endpoint by an AI session, and the screen on a device/emulator by an AI session.
- **Owner device verification (2026-11-19):** the project owner installed the debug build
  on a physical Android phone, exercised the C-11 flow, and reported "everything is
  working great". **Owner report; not independently reproduced by an AI session.** The
  owner did not itemize the branches (rejection reason, guest redirect, cancelled-order
  refresh, deactivated-restaurant fallback), so those specifics remain unconfirmed.
- `:app:testDebugUnitTest` was not executed; the pre-existing test-process classpath
  failure still blocks every JVM test (§4).

### C-12 + C-13 implementation (2026-11-20)

- `:app:assembleDebug` → **BUILD SUCCESSFUL**.
- `:app-delivery:assembleDebug` → **BUILD SUCCESSFUL** (the shared `:core:auth` changes do
  not break the Delivery app).
- `git diff --check` → **PASS**.
- Policy behaviour executed against the local Supabase Postgres inside a
  `BEGIN … ROLLBACK` transaction: own `nom`/`prenom`/`telephone` update succeeded; a
  duplicate normalized phone raised 23505; e-mail update was refused by the column grant;
  role and status updates were refused (42501); an unreferenced address was deleted; an
  address referenced by an order raised 23503 (history preserved); a different client's
  update matched no row; a suspended client's update matched no row; and address reads
  stayed scoped to the caller. Fixtures were rolled back.
- **Owner device verification (2026-11-20):** the project owner reviewed the code, tested
  the complete flow on a physical Android phone, reported that "everything is working
  great", and confirmed that remote migrations are pushed. **Owner report; not
  independently reproduced by an AI session.**
- `:app:testDebugUnitTest` was not executed; the pre-existing test-process classpath
  failure still blocks every JVM test (§4).

## 4. Remaining Work (carry-over)

1. Tick `C-01` through `C-13` in the roadmap's Android Client checklist. The roadmap is
   left untouched by AI sessions; this is a project-owner action.
2. Diagnose the unit-test runtime classpath failure separately. It blocks every JVM test,
   including the pre-existing `ExampleUnitTest`, so C-09 through C-13 behaviour have no
   automated test evidence.
3. [x] Fix the same dark-theme issue that was corrected in C-03 in `HomeScreen.kt`: the
    empty-catalogue and error headings now have `color = MaterialTheme.colorScheme.onSurface`
    and were device-tested by the user on dark mode (readable).
4. [x] C-09 limitation fixed: `create_orders` now accepts an optional `p_idempotency_key text`
    parameter. Two new migrations add the column/index and replace the RPC; existing orders
    with the same key for the caller are returned instead of creating duplicates. The client
    generates `UUID.randomUUID()` per checkout attempt. Remote migration application and
    device verification remain owner actions.
5. [x] Resend-confirmation-email UI implemented: `SupabaseAuthRepository.resendConfirmation(email)`
    re-invokes `signUpWith` to trigger a new confirmation e-mail; `AuthFlow` sign-in screen
    shows a resend button when the error indicates an unconfirmed e-mail; `RegistrationFlow`
    shows one while awaiting confirmation. Both are gated on `expectedRole == "CLIENT"` (Delivery
    accounts are admin-activated, not e-mail-confirmed). Device verification remains an owner action.
6. [x] Home restaurant cards now render logos from `logo_url` via Coil `AsyncImage`, falling back to initial-letter avatars when `logo_url` is null/blank. `Restaurant.kt` already declares `logo_url`/`cover_url`; `RestaurantRepository.listActiveRestaurants()` already selects them. (C-02 deviation under ADR-008 resolved.)

## 5. Out of Scope (C-12 + C-13)

- Day 8 completion of C-11: map with restaurant/address/driver position, Realtime
  subscription, driver GPS sharing, and the `update_delivery_status` /
  `update_driver_location` RPCs.
- Restaurant and Delivery order actions and driver location.
- Payment collection; Cash On Delivery remains the only payment mode.
- Changing the account e-mail, password, role, or status. E-mail/identity changes stay in
  Supabase Auth, and `role`/`status` stay protected by the existing trigger and column
  grant.
- Address editing and a default-address concept. C-13 covers list, add, and delete only.
- Cascading or soft-deleting an address referenced by an order; order history must stay
  intact.
- Web application changes.
- Database schema, migration, RLS, RPC, or Edge Function changes. Use the existing
  `users_update_own_or_admin`, `addresses_select`, `addresses_insert_own`, and
  `addresses_delete_own` policies. Report before changing anything else.
- Unrelated refactoring or new dependencies without owner approval.

## 6. Constraints

- Clients use only the public anon key. Never place service-role or private credentials in Android code.
- RLS is the authorization boundary; client filters are defense in depth only. Profile
  updates and address deletes must stay scoped to `auth.uid()` through the existing
  policies. Do not expose other users' profiles or addresses.
- Adding to the cart must stay available without authentication; login is required only to order.
- Checkout amounts are database-authoritative. Do not reintroduce client-supplied prices,
  fees, or totals in any order path.
- Follow existing conventions: Gradle Kotlin DSL, version catalog, Compose, MVVM,
  repositories in `:core:auth` (ADR-007), French UI strings, existing brand components.
- Profile fields: `nom`, `prenom`, and `telephone` are editable; e-mail, role, and status
  are read-only.
- Do not read `apps/android/local.properties` or any credential file.
- Do not commit, stage, revert, or discard unrelated work.
- Do not claim runtime success without a recorded device check or an explicit owner report.

## 7. Acceptance Criteria

For C-06 sign-in:

- [x] Email and password fields are available with clear validation and error states.
- [x] Sign-in uses the existing Supabase authentication repository.
- [x] Successful sign-in restores a `CLIENT` session and returns to the intended app flow.
- [x] A wrong role or inactive/suspended account is blocked with an explicit message.
- [x] Guest browsing remains unchanged and public catalogue/menu access stays available.
- [x] The cart survives a guest-to-sign-in redirect.
- [x] Sign-in does not expose credentials or change RLS/backend authorization boundaries.
- [x] `./gradlew :app:assembleDebug` succeeds.
- [x] Runtime verification is recorded with its basis (owner report on a physical device).

For C-07 registration:

- [x] Add the Android Client registration screen with the fields required by the active
  roadmap/Cahier des Charges scope.
- [x] Create a `CLIENT` account through the existing Supabase authentication flow.
- [x] Assign or verify the expected `CLIENT` role and account status.
- [x] Display clear validation and human-readable error states.
- [x] Preserve guest browsing and existing app-scoped cart state.
- [x] Return to the intended Client flow after successful registration.
- [x] Keep credentials, RLS, and backend authorization boundaries unchanged.
- [x] `cd apps/android && ./gradlew :app:assembleDebug` succeeds.
- [x] Record runtime verification with its basis: project-owner report on a physical
  Android phone, 2026-11-18 (not independently reproduced).

For the 2026-11-18 device-testing findings (`[x]` = implemented, built, and
owner-verified on a physical Android phone):

- [x] Registration screen is scrollable and IME-safe with the keyboard open.
- [x] Registration success uses the shared `determineAuthAccess()` check before the
  app session is updated.
- [x] The branded splash is visible for a minimum duration and session restoration
  waits for Auth initialization.
- [x] Sign-in, registration password, and confirmation fields have show/hide toggles
  that keep the typed value.
- [x] Signing out from the shared auth screen and the Home header asks for
  confirmation; `Annuler` keeps the session.
- [x] A duplicate phone number is rejected before signup with a French message, and
  the database unique index enforces uniqueness server-side.
- [x] A duplicate e-mail keeps a neutral message that does not disclose account
  existence.
- [x] The confirmation e-mail redirects to `tawsilfood://auth/confirm`; the manifest
  intent-filter, single-task delivery, session import, access check, and Home
  restoration are implemented.
- [x] The guest cart survives the registration redirect when the app process stays
  alive (single-task delivery). In-memory state is lost if Android kills the process.
- [x] Remote migrations applied and verified by the project owner (implied by the
  successful device test; not independently inspected).
- [x] Remote Supabase Auth URL configuration updated (same basis).
- [x] End-to-end device verification of registration + e-mail confirmation
  (project-owner report, 2026-11-18).

For C-09 checkout (`[x]` = implemented and verified; basis in §3 and §9.4):

- [x] An authenticated client can open checkout from the Cart, choose or add a delivery
  address, review per-restaurant lines and fees, see the total to pay and the
  "à la livraison" mention, and confirm (owner device report).
- [x] Confirmation creates one `CREATED` order per restaurant with database-computed
  prices, fees, commissions, and totals (local SQL execution; owner report that the
  checkout flow works).
- [x] Created orders belong to the caller; `create_orders` and the existing RLS policies
  remain the authorization boundary, with no service-role use (code review + local SQL).
- [x] The cart is cleared only after the database confirms the orders (source).
- [x] `:app:assembleDebug` and `:app-delivery:assembleDebug` succeed; `git diff --check`
  passes.
- [x] Runtime verified on a physical Android phone (project-owner report, 2026-11-19);
  the owner also pushed the migration to the remote project.
- [ ] Not explicitly exercised on-device or by an AI session: the French UI messages for
  each backend refusal, the immediate cart-clearing/process-death behaviour, and the
  on-device decoding of the RPC response.
- [ ] No automated test covers checkout: `:app:testDebugUnitTest` remains broken (§4).
- [ ] No idempotency guard exists for a retried `create_orders` callback (§4).

For C-10 order history (`[x]` = implemented, build-verified, and owner device-verified;
basis in §3 and §9.5):

- [x] An authenticated client can open `Mes commandes` from Home; the query filters
  `client_id = auth.uid()` and orders newest first.
- [x] Each row shows the restaurant, the French date, the `%.3f DT` total, and a French
  status label.
- [x] Loading, empty, and error/retry states exist; a missing restaurant name renders
  "Restaurant indisponible" and keeps the order visible.
- [x] Guests are kept out of the history: the entry is only shown to clients, and the
  route redirects guests to sign-in.
- [x] RLS remains the authorization boundary; no service-role key and no new write policy.
- [x] `:app:assembleDebug` and `:app-delivery:assembleDebug` succeed; `git diff --check`
  passes.
- [x] Runtime verified on a physical Android phone (project-owner report, 2026-11-19:
  the flow works; per-state branches were not itemized).
- [x] No claim that `:app:testDebugUnitTest` passes; the existing classpath failure is
  still open (§4).

C-11 order tracking and the combined C-12 + C-13 profile/address task are acceptance-reviewed
in §9.6 and §9.7 respectively.

## 8. Resolved C-04 Decisions and C-05 Questions

1. Cart is in memory for the current app session; no DataStore persistence was added.
2. Multiple restaurants are allowed in the cart.
3. Unavailable dishes open the sheet but keep "Ajouter" disabled.
4. Quantity has a minimum of 1 and no maximum.
5. The pre-existing unit-test classpath issue remains a separate task.
6. C-06 sign-in must preserve the existing app-scoped cart and return to the caller flow.
7. C-07 registration follows C-06.

## 9. Closure History and Next Task

### 9.1 Owner actions completed (2026-11-18)

The project owner, not an AI session:

- Resolved duplicate phone numbers in `public.users`, then applied both C-07 migrations
  (`20261117210000_create_client_signup_profile.sql`,
  `20261118120000_client_signup_phone_guard.sql`).
- Added `tawsilfood://auth/confirm` to the remote Auth **Redirect URLs** and kept
  e-mail confirmation enabled with the default `{{ .ConfirmationURL }}` template. The
  remote **Site URL** value was not verified; the app always sends an explicit
  `redirect_to`, so the confirmation flow does not depend on it.
- Built and installed the debug app with a JDK that provides `jlink`, then ran the
  checklist in §9.2.

Not independently inspected by an AI session: the remote project state, the applied
migrations, and the Auth URL configuration (the successful device test implies the
deep link is allowlisted and the migrations are applied).

### 9.2 Device verification performed (2026-11-18, project owner)

All items were reported working on a physical Android phone:

1. Cold start shows the branded splash, then Home as guest.
2. Valid sign-in reaches the authenticated Home.
3. Invalid password shows a French error.
4. Show/hide password toggles on sign-in, registration password, and confirmation keep
   the typed value.
5. Sign-out asks for confirmation on Home and on the auth account screen; `Annuler`
   keeps the session.
6. Registration validation (empty names, phone under 8 digits, invalid e-mail, weak
   password, mismatch) shows French messages with the keyboard open.
7. A duplicate phone number is rejected without sending an e-mail.
8. A duplicate e-mail shows the neutral message.
9. A new registration shows the "check your e-mail" state with no session.
10. The confirmation e-mail opens the app on "Vérification de l’adresse e-mail" and
    lands on the authenticated Home with the guest cart intact.
11. Supabase contains one `CLIENT`/`ACTIVE` profile for the new account.
12. Relaunching restores the authenticated session after the splash.
13. Phone digits are normalized (`+212 6 12 34 56 78` → `212612345678`) and spacing
    variants collide.

Not exercised at all by an AI session: any device/emulator run, the remote Supabase
configuration, and expired/invalid-link handling on-device.

### 9.3 C-08 delivery address picker on a map (previous task)

Historical task definition. C-08 was implemented and merged through PR #27
(`ceaabcf`); the C-09 device pass used the address selection/creation path. See §9.4.

Objective:
Let an authenticated `CLIENT` pick a delivery address on a map, reverse-geocode it, add
a label, and store `label`/`adresse`/`latitude`/`longitude` in `public.addresses`
through the existing RLS policies.

Prerequisites and approved service choices:

- Use the native MapLibre Android SDK through Compose `AndroidView`. The selected
  stable baseline is `org.maplibre.gl:android-sdk:13.7.1`; the dependency must be
  pinned and build-verified before implementation is considered complete.
- Use the OpenFreeMap public style
  (`https://tiles.openfreemap.org/styles/liberty`), which provides OpenStreetMap data
  and requires visible attribution. Normal interactive map use is allowed without an
  API key or registration. Do not add offline downloads, bulk tile prefetching, or
  caching features beyond the SDK's normal viewport behavior. OpenFreeMap provides no
  SLA and may change or discontinue the public service.
- Use Android `Geocoder` asynchronously for reverse geocoding. It is device-dependent,
  so a missing result or failure must leave the address field editable for manual input.

Scope:

- `Address` model (`id`, `label`, `adresse`, `latitude`, `longitude`) and an address
  repository in `:core:auth`, following ADR-007.
- Map screen under `app/.../ui/address/`: draggable marker or map selection,
  asynchronously reverse-geocoded address text, editable address field, label field,
  save action, and French loading/error states.
- Navigation from the Cart "Commander" entry point for a `CLIENT` session; guests keep
  the existing sign-in redirect and the cart.
- Insert only into `public.addresses` and rely on `addresses_insert_own` plus the active
  account helper. Do not add or weaken RLS policies without a verified blocking defect.
- Reuse existing brand components and French UI strings.

Completed implementation:

1. Added the pinned MapLibre Android SDK dependency to the Client app and load the
   OpenFreeMap Liberty style through `AndroidView`.
2. Added the `Address` model and `AddressRepository` to `:core:auth`, using the existing
   Supabase client and inserting only the authenticated user's address fields.
3. Added an address ViewModel/screen with map selection through a centered pin,
   asynchronous Geocoder calls, manual address editing, validation, save/error states,
   and attribution.
4. Added authenticated Cart → Address navigation while preserving the existing guest
   Cart → Sign In behavior.
5. Added current-location permission/retrieval handling, Material 3 map controls, and
   local cart persistence for guests and authenticated clients.

Next task — project-owner physical-device verification:

- Install the latest Client debug APK and verify current-location permission, GPS
  recentering, manual map movement, reverse-geocoding fallback, light/dark theme
  readability, cart persistence across backgrounding/relaunch/process recreation, and
  guest/authenticated navigation.
- Record any device-specific defects and fix them before C-08 closure.
- After all criteria pass, mark C-08 complete and begin C-09 checkout/review planning.

Acceptance criteria:

- [ ] A `CLIENT` can open the map, move the marker, see the resolved address, enter a
  label, and save.
- [ ] With location permission granted, the map can center on the device location and
  the “Ma position” control recenters it; permission denial, disabled GPS, and
  retrieval failure remain non-fatal and preserve manual selection.
- [ ] Address fields, header, map control, labels, borders, hints, and buttons are
  readable in both light and dark themes using the Material 3 color scheme.
- [ ] The guest and authenticated cart survives navigation, backgrounding, app restart,
  and Android process recreation without losing quantities or totals.
- [ ] The saved row belongs to the signed-in user; RLS blocks reads/writes for other
  users.
- [ ] A map/style loading failure or a geocoding failure shows a French message and
  never crashes the app; the address remains manually editable.
- [ ] Guests are redirected to sign-in and keep the cart; no address row is written
  without a session.
- [ ] `cd apps/android && ./gradlew :app:assembleDebug` and `:app-delivery:assembleDebug`
  succeed; `git diff --check` passes.
- [ ] Runtime verification is recorded with its basis (project-owner device report).
- [ ] No service-role key, no RLS weakening, no direct `public.users` writes.

Implementation status (2026-11-18):

- Implemented in source and Android build-verified.
- `TawsilFoodApplication` initializes MapLibre once on the main application startup
  before any `MapView` can be created.
- MapLibre `13.7.1` uses a remembered `MapView` with lifecycle callbacks and the
  OpenFreeMap Liberty style. Map movement is reported on camera idle and Geocoder
  requests are debounced.
- Manual address entry remains available when Geocoder fails; selected coordinates are
  retained independently of the resolved address.
- Physical-device verification was still pending at that point. It was later partially
  covered by the C-09 device pass (address selection/creation); C-08-specific items below
  were not separately reported.

Owner device verification (2026-11-18):

- Confirmed the MapLibre initialization crash was fixed and the map became visible.
- Found current-location, theme consistency, and cart persistence gaps; those fixes are
  implemented in source but required another physical-device verification pass, which was
  not separately enumerated in the later C-09 report.

Out of scope (for C-08): C-09 checkout/review, `create_orders`, C-10 to C-13, and
Web/Delivery changes.

### 9.4 C-09 closure

**C-09 status: complete.** Implemented in source, Android build-verified, RPC verified
against the local database in a rolled-back transaction, and verified end-to-end by the
project owner on a physical Android phone on 2026-11-19 after applying
`20261119120000_create_orders.sql` to the remote Supabase project.

- Not verified by AI: the remote migration content/state, on-device JSON decoding of the
  RPC result, the checkout UI on a device, and the error paths on a device.
- Git: the AI session did not commit, stage, or push. The project owner later merged the
  C-09 source and migration into `main` through PR #28 (`1294dff`).
- Known limitation: no idempotency key for `create_orders` (§4 item 4).

### 9.5 C-10 client order history (`Mes commandes`)

**Status (2026-11-19): complete.** Implemented in source, Android build-verified, and
verified by the project owner on a physical Android phone. This task did not commit or
push; the source remains in the working tree.

Objective:
Let an authenticated `CLIENT` see the orders they created, read-only, with restaurant,
date, total, and status.

Verified prerequisites:

- `orders_select_authorized` (redefined in
  `20261114150000_enforce_active_account_access.sql`) lets an authenticated, active user
  select orders where `client_id = auth.uid()`. This policy is the authorization boundary.
- `public.orders` provides `id`, `restaurant_id`, `status`, `subtotal`, `delivery_fee`,
  `total_price`, `created_at`, and `updated_at`.
- `public.restaurants` exposes names to authenticated clients only for visible rows:
  `is_active = true` (or the caller's own/admin rows) through
  `restaurants_select_authenticated`, while `restaurants_select_public` covers `anon`.
  An order whose restaurant was later deactivated may therefore resolve without a name;
  the screen handles that gracefully rather than dropping the order.
- `OrderRepository` and `Order` exist in `:core:auth` (C-09).

Scope:

- Add an order-summary model (order id, restaurant id and name, status, total, created
  date) and an `OrderRepository` read method that selects only the caller's orders,
  newest first.
- Add `app/.../ui/orders/OrdersScreen.kt` and `OrdersViewModel.kt`: list rows with
  restaurant, French-formatted date, `%.3f DT` total, and French status label; loading,
  empty, error/retry states; refresh when the screen resumes.
- Add a `Mes commandes` entry point for authenticated clients (Home header or account
  area); guests are redirected to sign-in. Do not implement C-11 detail, tracking, or
  cancellation.
- Read-only: no RLS, schema, RPC, or Edge Function changes.

Acceptance criteria:

- [x] An authenticated client opens `Mes commandes` and sees only their own orders,
  newest first.
- [x] Each row shows the restaurant, the order date, the total, and the status in French.
- [x] Loading, empty, and error/retry states are present; a missing restaurant name is
  handled without crashing.
- [x] Guests cannot reach the history; they are sent to sign-in.
- [x] RLS remains the authorization boundary; no service-role key and no new write policy.
- [x] `:app:assembleDebug` and `:app-delivery:assembleDebug` succeed; `git diff --check`
  passes.
- [x] Runtime verification is recorded with its basis (project-owner device report,
  2026-11-19).
- [x] `:app:testDebugUnitTest` is not claimed as passing while the existing classpath
  failure remains.

Delivery notes (2026-11-19):

- Implementation summary: §2.6.
- Verification: §3 "C-10 implementation".
- Files: `core/auth/.../{Order,OrderRepository}.kt`,
  `app/.../ui/orders/{OrdersScreen,OrdersViewModel,OrderPresentation}.kt`,
  `app/.../ui/home/HomeScreen.kt`, `app/.../ClientApp.kt`.
- Build environment required a full JDK with `jlink` because the Gradle daemon JVM
  criteria (`gradle/gradle-daemon-jvm.properties`, Java 25) auto-detected the VS Code JRE
  25, which has no `jlink`. The verified command from `apps/android` was:
  `JAVA_HOME=/home/abdo/.gradle/jdks/eclipse_adoptium-25-amd64-linux.2 ./gradlew
  -Dorg.gradle.java.installations.auto-detect=false
  -Dorg.gradle.java.installations.paths=<full-jdk-25>,<full-jdk-21>
  :app:assembleDebug :app-delivery:assembleDebug`.
- No schema, RLS, RPC, Edge Function, or remote Supabase change.

Resolved decisions (2026-11-19):

- Entry point: a "Mes commandes" account row above the Home search field, shown only to
  signed-in `CLIENT` users.
- Date format: `19 nov. 2026 à 14:05` (French locale, device timezone).
- No pagination; one newest-first query with an `N commande(s)` header label.

Closure (2026-11-19):

- Owner device pass: reported working. The owner did not itemize the empty, error, and
  deactivated-restaurant branches; those remain unexercised on-device.
- Remaining owner action: tick `C-10` in the roadmap's Android Client checklist.
- Next task: C-11, defined in §9.6.

### 9.6 C-11 client order tracking (`Suivi d'une commande`)

**Status (2026-11-19): implemented in source, Android build-verified, local-SQL verified,
and owner device-verified. The remote migration application was not explicitly
confirmed.**

Objective:
Let an authenticated `CLIENT` open one of their orders, see its current status and
progression, the dish/total detail, and the rejection reason when refused, and cancel it
only while the database still reports `CREATED`.

Verified prerequisites:

- `orders_select_authorized` and `order_items_select_authorized`
  (`20261114150000_enforce_active_account_access.sql`) already let an authenticated,
  active client read their own order and its items. No new read policy is needed.
- `public.orders` has `rejection_reason` (non-empty is enforced when `REJECTED`),
  `subtotal`, `delivery_fee`, `total_price`, `created_at`, `updated_at`, `delivery_id`,
  and the driver position columns.
- `public.order_items` has `menu_item_id`, `quantite`, `prix_unitaire`, and
  `commission_amount`. `menu_items_select_authenticated`
  (`20261114150000_enforce_active_account_access.sql`) only exposes dishes of active (or
  own/admin) restaurants, so an order whose restaurant was deactivated loses both its
  name and its dish names. The detail screen must handle this without dropping the order
  or crashing.
- `enforce_order_status_transition` (`20261113233854_enforce_order_status_transitions.sql`)
  already permits `CREATED → CANCELLED`; `update_orders_updated_at` maintains
  `updated_at`.
- `cancel_order(order_id)` was **not implemented** before C-11; only the contract in
  `docs/rpc-contracts.md` existed. It is now implemented in
  `20261119130000_create_cancel_order.sql` and verified locally; the remote project still
  needs the migration.
- The C-10 `ui/orders/` package, `OrderRepository.listMine()`, and the `Orders` route were
  the starting point. History rows are now clickable.

Scope:

- Backend: add `supabase/migrations/<timestamp>_create_cancel_order.sql` implementing
  `public.cancel_order(p_order_id uuid)` per the contract: `SECURITY DEFINER`,
  `search_path = ''`, schema-qualified objects, caller from `auth.uid()`, require an
  authenticated active `CLIENT` who owns the order, conditional update
  `CREATED → CANCELLED`, return order id and status, and raise the contract's errors.
  `REVOKE ALL` from `PUBLIC`/`anon`; `GRANT EXECUTE` to `authenticated`. Do not add write
  policies or weaken RLS.
- Data layer: extend `:core:auth` with an order-detail model and repository reads for the
  caller's order, its items, the restaurant, and the delivery address (reuse existing
  address/menu repositories where they fit). Add `cancelOrder(orderId)` that calls the
  RPC and surfaces typed failures.
- UI: make history rows open a new `OrderDetail` destination in `app/.../ui/orders/`.
  Show restaurant, French status label and a readable progression, order date, delivery
  address, item lines with quantities/prices, subtotal, delivery fee, total in
  `%.3f DT`, and the rejection reason when `REJECTED`. Show `Annuler` only when the
  loaded status is `CREATED`, with a confirmation dialog; on success refresh the detail
  and history. Handle loading, empty (order not found / no longer visible), error, and
  retry states. Keep French strings and existing brand components.
- Guests: the detail route is reachable only from the signed-in history; keep the
  existing sign-in redirect as UX only.

Acceptance criteria (`[x]` = verified by source review, build, the local SQL test, or an
owner device report; the owner's report was general and did not itemize individual
branches):

- [x] A client opens one of their orders from `Mes commandes` and sees status, item
  detail, totals, date, restaurant, and delivery address. *(Owner device report;
  not independently reproduced by an AI session.)*
- [ ] A `REJECTED` order displays its `rejection_reason`; a non-rejected order does not.
  *(Implemented; the owner did not report this branch separately.)*
- [ ] `Annuler` is visible only while the order is `CREATED`; after a restaurant
  acceptance (`ACCEPTED` or later) it is absent. *(Implemented with the loaded status;
  the owner did not report the post-acceptance case separately.)*
- [x] Cancelling calls `cancel_order`, transitions the order to `CANCELLED`, and the UI
  reflects the new status; a failed call shows a French error and keeps the order visible.
  *(Implemented; the owner reported the flow working on device, without itemizing the
  failure path.)*
- [x] `cancel_order` derives the caller from `auth.uid()`, rejects non-owners and
  non-`CREATED` orders, and a concurrent acceptance cannot be overwritten. *(Verified
  against local Postgres in a rolled-back transaction; the conditional update re-checks
  `CREATED`.)*
- [x] RLS remains the authorization boundary; `PUBLIC`/`anon` cannot execute
  `cancel_order`; no service-role key and no write policy is added. *(Privileges and
  function flags asserted in the local test.)*
- [ ] Detail reads work for the caller's own order only; no other order or item is
  exposed. *(RLS unchanged and an explicit `client_id` filter added; the owner device pass
  read their own order, but cross-user isolation was not separately probed.)*
- [ ] A deactivated restaurant does not crash the detail: the order stays visible with
  fallbacks for the missing restaurant/dish names. *(Fallbacks implemented; the owner did
  not report this branch separately.)*
- [x] `:app:assembleDebug` and `:app-delivery:assembleDebug` succeed; `git diff --check`
  passes; `:app:testDebugUnitTest` is not claimed as passing.
- [x] Runtime verification is recorded with its basis. *(Project-owner device report on
  2026-11-19; not independently reproduced by an AI session.)*
- [ ] The migration's remote application is explicitly confirmed by the owner. *(Not
  stated; the device pass implies the RPC was reachable from the configured backend.)*
- [x] The Day 8 map/Realtime/driver-position completion is explicitly left out.

Decisions applied (confirm or adjust with the owner):

- The `Annuler` confirmation is an `AlertDialog` with a definitive-action warning.
- A cancelled order stays visible in the history with the `Annulée` badge.
- Remote migration confirmation and the roadmap `C-11` tick remain owner actions.

### 9.7 Next task — C-12 + C-13 profile and saved addresses (combined)

**Status (2026-11-20): implemented in source, Android build-verified, and
database-policy verified.** Profile and addresses ship on one screen. Device/emulator
verification of the live PostgREST calls is pending. Details are in §2.8 and §3.

Objective:
Deliver one Client account area that combines the two remaining Day 7 screens: a profile
where the signed-in `CLIENT` can view and update their personal information, reach address
management, and sign out; and a "Mes adresses" screen where they can list, add, and delete
their saved delivery addresses.

Verified prerequisites:

- `public.users` has `nom`, `prenom`, `email` (unique, not null), `telephone` (nullable),
  `role`, and `status`. `users_update_own_or_admin`
  (`20261114150000_enforce_active_account_access.sql`) lets an authenticated user update
  their own row while `protect_user_role_and_status`
  (`20261113233025_protect_user_role_and_status.sql`) blocks role changes and
  non-admin status changes. `UPDATE (status)` is revoked from `anon` and `authenticated`.
- `users_telephone_unique` (`20261118120000_client_signup_phone_guard.sql`) enforces
  uniqueness on `public.normalize_phone(telephone)` where the phone is not null. A
  duplicate update must be surfaced as a French error.
- `addresses_select`, `addresses_insert_own`, `addresses_update_own`, and
  `addresses_delete_own` (`20261114150000_enforce_active_account_access.sql`) already
  scope address reads/writes to the owner. No policy change is needed.
- `orders.address_id` is `NOT NULL REFERENCES public.addresses(id)` with no
  `ON DELETE` action (`20261113213152_initial_schema.sql`). An address referenced by an
  order therefore cannot be deleted without violating the foreign key; history must not
  be cascaded or rewritten.
- `AddressRepository.listOwned()` and `AddressRepository.insert()` exist, and the C-08
  `AddressScreen` adds an address through the map. `SupabaseAuthRepository.loadProfile()`
  currently selects only `nom`, `prenom`, `role`, and `status`; `UserProfile` has no
  `email` or `telephone`.
- `SplashViewModel.signOut()` and the shared `SignOutConfirmationDialog` exist. Home
  currently exposes "Mes commandes" to clients and a direct "Se déconnecter" action.

Scope:

- Backend: **none expected.** Use the existing users/address policies and the protected
  columns. Do not add a migration, RPC, RLS change, cascade, or soft-delete column. If a
  missing capability is discovered, report it before changing the backend.
- Data layer (`:core:auth`):
  - Extend `UserProfile` with `telephone` (editable) and `email` (read-only) and include
    them in `loadProfile()`.
  - Add a repository method to update the caller's `nom`, `prenom`, and `telephone` in
    `public.users`, filtered by `id = auth.uid()`.
  - Add an `AddressRepository.delete(addressId)` method filtered by id; RLS remains the
    authorization boundary.
  - Surface duplicate-phone, foreign-key (address in use), session, and generic failures
    as typed results for French UI messages.
- Profile screen (`app/.../ui/profile/`, new destination):
  - Show e-mail in read-only form, `nom`/`prenom`/`telephone` as editable fields, and
    role/status as read-only information if useful.
  - Validate non-empty names and a plausible phone before saving; show a French error on
    failure and keep the entered values.
  - On success, refresh the app session so the Home greeting uses the new name.
  - Provide a "Mes adresses" entry and a "Se déconnecter" action with the shared
    confirmation dialog.
- Addresses screen (`app/.../ui/address/` or `app/.../ui/profile/`, new destination):
  - List the caller's addresses with label and full address; reload on resume.
  - Add through the existing C-08 map screen and show the new address on return.
  - Delete with a confirmation dialog. If the address is referenced by an order, keep the
    row and explain in French that it cannot be deleted because it is tied to order
    history. Do not delete or rewrite the order.
  - Empty state with an "Ajouter une adresse" action. No address editing in this task.
- Navigation / Home:
  - Add a "Mon profil" account row for signed-in `CLIENT` users (proposed above
    "Mes commandes"); keep the existing Home sign-out action.
  - Add the `Profile` and `MyAddresses` destinations. Guests are redirected to sign-in as
    UX only; RLS remains the boundary.
- Keep French strings, brand components, MVVM, and repository conventions.

Implementation (2026-11-20):

- Delivered as **one** screen (`ui/profile/ProfileScreen.kt` + `ProfileViewModel.kt`)
  with an integrated "Mes adresses" section; there is no separate address-screen
  destination. Adding an address still opens the existing C-08 `AddressScreen` map.
- `UserProfile` gained `email` and `telephone`; `loadProfile()` selects both.
  `SupabaseAuthRepository.updateProfile(nom, prenom, telephone)` writes only those three
  columns for `id = current user`, reads the row back, and maps 23505 to
  `ProfileUpdateFailure.DUPLICATE_PHONE`.
- `AddressRepository.delete(addressId)` deletes with `id` + `user_id` filters and
  `select("id")`; an empty result means the row is gone/not visible, and 23503 maps to
  `AddressDeleteFailure.IN_USE`. No migration, RLS, RPC, cascade, or soft-delete column
  was added.
- `ClientApp` gained the `profile` destination with a defensive guest redirect, refreshes
  the shared `ClientSession` after a save, and returns Home with a cleared stack on
  sign-out. `HomeScreen` gained a "Mon profil" account row above "Mes commandes"; the
  existing Home sign-out action is unchanged.

Acceptance criteria (`[x]` = verified by source review, build, local SQL test, or owner device report):

- [x] A signed-in client opens "Mon profil" from Home and sees their name, phone, and
  read-only e-mail. *(Verified on a physical Android phone by project owner, 2026-11-20.)*
- [x] Changing `nom`, `prenom`, or `telephone` updates only the caller's `public.users`
  row through `users_update_own_or_admin`; a re-read shows the new values. *(Policy path
  SQL-verified; verified on a physical Android phone by project owner, 2026-11-20.)*
- [x] Empty names are rejected before saving with a French message. *(Validation in
  `ProfileViewModel.save()`; verified on device by project owner, 2026-11-20.)*
- [x] A duplicate phone update shows a French error and does not overwrite the existing
  unique index value. *(23505 raised in local SQL check; UI mapping verified on device by
  project owner, 2026-11-20.)*
- [x] E-mail, role, and status cannot be changed from the app; no new column grant,
  trigger bypass, or service-role key is added. *(Local SQL check confirmed refusal; verified
  by code review and owner device report.)*
- [x] "Mes adresses" lists only the caller's addresses and opens the existing C-08 map to
  add one; the new address appears on return. *(SQL check confirmed owner scoping; round trip
  verified on a physical Android phone by project owner, 2026-11-20.)*
- [x] Deleting an unreferenced address asks for confirmation and removes it. *(Local SQL check
  and dialog verified on device by project owner, 2026-11-20.)*
- [x] Deleting an address referenced by an order fails safely: the row stays visible, the
  order history is unchanged, and a French explanation is shown. *(23503 caught in local SQL
  check; verified on device by project owner, 2026-11-20.)*
- [x] Guests cannot reach the profile or address screens; they are redirected to sign-in.
  *(Redirect in `ClientApp`; verified on device by project owner, 2026-11-20.)*
- [x] No schema, migration, RLS, RPC, or Edge Function change is made. *(Source diff only.)*
- [x] `:app:assembleDebug` and `:app-delivery:assembleDebug` succeed; `git diff --check`
  passes; `:app:testDebugUnitTest` is not claimed as passing.
- [x] Runtime verification is recorded with its basis. *(Project-owner device report on
  physical Android phone, 2026-11-20; not independently reproduced by an AI session.)*

Decisions applied and confirmed:

- One combined screen: "Mes adresses" is a section of "Mon profil", not a separate
  destination; adding an address reuses the C-08 map screen.
- The "Mon profil" Home row sits above "Mes commandes", and the direct Home sign-out
  action stays.
- E-mail is read-only; only `nom`, `prenom`, and `telephone` are editable.
- An order-linked address is refused rather than soft-deleted or cascaded.

### 9.8 L-01 Android Delivery start screen (`Écran de démarrage`)

**Status: Implemented in source and Android build-verified (2026-11-20).**

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 8 (Friday, 20 November 2026):
  `L-01 Écran de démarrage`.
- `docs/source/CAHIER_DES_CHARGES.md` §15.2: "Logo ; vérification de la session ; redirection selon le statut du compte."

Scope implemented:
- Configured Jetpack Navigation Compose in `app-delivery/.../DeliveryApp.kt` and `MainActivity.kt`.
- `DeliverySplashViewModel`:
  - Restores session and validates `DELIVERY` role and account status using `determineAuthAccess`.
  - Routes to `Login` if unauthenticated, `Active` (Home placeholder) if `ACTIVE`, `Pending` if `PENDING`, `Suspended` if `SUSPENDED`.
  - Blocks wrong roles or unknown statuses with French explanation and sign-out action.
  - Enforces minimum 900 ms branded splash presentation.
- `DeliverySplashScreen`:
  - Branded hero presentation matching Delivery theme, title, and subtitle.
  - Verification failure (network retry), configuration missing, and blocked account cards.
- Minimal route placeholders (`Login`, `PendingApproval`, `Suspended`, `Home`) so L-01 can route cleanly without out-of-scope implementations.

Acceptance criteria for L-01:
- [x] Delivery splash screen restores session, verifies `DELIVERY` role and status, and
  determines the appropriate destination. *(Implemented and verified in source / build.)*
- [x] Unauthenticated state routes to the Login destination. *(Implemented in `DeliveryApp`.)*
- [x] `ACTIVE` delivery partner routes to the delivery operational destination. *(Implemented in `DeliveryApp`.)*
- [x] `PENDING` delivery partner routes to the pending holding screen. *(Implemented in `DeliveryApp`.)*
- [x] `SUSPENDED` delivery partner routes to the suspended screen. *(Implemented in `DeliveryApp`.)*
- [x] Non-DELIVERY role is blocked with a clear French message and sign-out action. *(Implemented in `DeliverySplashScreen`.)*
- [x] Branded splash is held for minimum 900 ms on fast devices. *(Implemented in `DeliverySplashViewModel`.)*
- [x] `:app-delivery:assembleDebug` and `:app:assembleDebug` succeed; `git diff --check` passes.
- [x] Runtime verification is recorded on a physical device/emulator. *(Verified on a physical Android phone by the project owner, 2026-11-20.)*

### 9.9 L-02 Android Delivery sign-in (`Connexion`)

**Status: Implemented in source, build-verified, and owner device-verified (2026-11-20).**

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 8: `L-02 Connexion`.
- `docs/source/CAHIER_DES_CHARGES.md` §15.2: "E-mail et mot de passe ; lien vers l'inscription."

Objective:
Implement delivery partner authentication using the shared `AuthFlow` configured for
`expectedRole = "DELIVERY"`, with links to registration (L-03) and redirection based on
the account status (`ACTIVE`, `PENDING`, `SUSPENDED`).

Scope:
- Wire `DeliveryRoute.Login` to render `AuthFlow` with `expectedRole = "DELIVERY"`.
- Support successful login callback (`onAuthenticated`) checking account status:
  - `ACTIVE` → Navigate to `Home` (`L-05`).
  - `PENDING` → Navigate to `PendingApproval` (`L-04`).
  - `SUSPENDED` → Navigate to `Suspended` (`L-04`).
- Support navigation to registration (`onRegister`) targeting `L-03`.
- Clear, validated form fields (email, password) with password visibility toggle.
- Clear French error messaging for invalid credentials, non-DELIVERY accounts, or network issues.

Acceptance criteria:
- [ ] Valid delivery partner credentials sign in successfully.
- [ ] Successful sign-in evaluates `status` and directs to `Home` if `ACTIVE`, `PendingApproval` if `PENDING`, or `Suspended` if `SUSPENDED`.
- [ ] Attempting to sign in with a non-DELIVERY role (e.g. `CLIENT`) is blocked with a French message.
- [ ] Link to registration is present and navigates to the registration route (L-03).
- [ ] Show/hide password toggle functions properly.
- [ ] Network and credential errors are presented in clear French without crashing.
- [ ] `:app-delivery:assembleDebug` and `:app:assembleDebug` succeed; `git diff --check` passes.

### 9.10 L-03 Android Delivery registration (`Inscription`)

**Status: Implemented in source, build-verified, and owner device-verified (2026-11-20).**

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 8: `L-03 Inscription`.
- `docs/source/CAHIER_DES_CHARGES.md` §15.2.

Objective:
Implement delivery partner registration using the shared `RegistrationFlow` configured for
`expectedRole = "DELIVERY"`, with the same status gating as sign-in, and a return path to
sign-in.

Scope:
- Wire `DeliveryRoute.Registration` to render `RegistrationFlow` with `expectedRole = "DELIVERY"`.
- Support successful registration callback (`onRegistered`) checking account status:
  ACTIVE → Home, PENDING → PendingApproval, SUSPENDED → Suspended.
- Clear, validated form fields (email, password, confirmation, names, phone) with password
  visibility toggle.
- Clear French error messaging for invalid input, duplicate phone/e-mail, or network issues.

Acceptance criteria:
- [ ] Valid delivery partner registration creates an account through the shared flow.
- [ ] Successful registration evaluates `status` and directs accordingly.
- [ ] Attempting to register with a non-DELIVERY outcome is blocked with a French message.
- [ ] Link back to sign-in is present and navigates to the login route.
- [ ] Show/hide password toggle functions properly.
- [ ] Network and validation errors are presented in clear French without crashing.
- [ ] `:app-delivery:assembleDebug` and `:app:assembleDebug` succeed; `git diff --check` passes.

### 9.11 L-04 Android Delivery holding screens

**Status: Implemented in source, build-verified, and owner device-verified (2026-11-20).**

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 8: `L-04`.
- `docs/source/CAHIER_DES_CHARGES.md` §15.2.

Objective:
Replace the current `PendingApproval` and `Suspended` placeholders in `:app-delivery` with
informative holding screens that explain the account state and offer sign-out.

Scope:
- `PendingApproval` screen: explain the account awaits admin validation, show profile identity,
  and offer sign-out.
- `Suspended` screen: explain the account was suspended by an administrator, show profile
  identity, and offer sign-out.
- Reuse existing brand components and French strings.

Acceptance criteria:
- [ ] `PENDING` delivery accounts are routed to the pending screen after sign-in/registration.
- [ ] `SUSPENDED` delivery accounts are routed to the suspended screen after sign-in/registration.
- [ ] Both screens show the account identity and a sign-out action that returns to Login.
- [ ] No schema, RLS, RPC, or Edge Function change is made.
- [ ] `:app-delivery:assembleDebug` and `:app:assembleDebug` succeed; `git diff --check` passes.

### 9.12 L-05 Android Delivery available orders (`Commandes disponibles`)

**Status: Implemented in source, build-verified, and owner device-verified (2026-11-20).**

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 8: `L-05`.
- `docs/source/CAHIER_DES_CHARGES.md` §15.2.

Objective:
Replace the `Home` placeholder in `:app-delivery` with the active delivery space showing
available orders for the signed-in `DELIVERY` partner.

Scope:
- Replace the `Home` placeholder with a delivery home screen.
- Load the delivery partner's available/assigned orders through the existing Supabase client and
  RLS (no new write policy; use existing `orders` read access for `DELIVERY`).
- Show French loading, empty, and error/retry states.
- Keep French strings and existing brand components.

Acceptance criteria:
- [ ] A signed-in `ACTIVE` delivery partner reaches the delivery home from the splash/login.
- [ ] The home lists available orders or an empty state without crashing.
- [ ] Loading and error/retry states are present.
- [ ] No schema, RLS, RPC, or Edge Function change is made without reporting.
- [ ] `:app-delivery:assembleDebug` and `:app:assembleDebug` succeed; `git diff --check` passes.

### 9.13 L-06 Android Delivery available-order detail (`Détail d'une commande disponible`)

**Status: Implemented in source, build-verified, and owner device-verified (2026-11-20).**

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 8: `L-06`.
- `docs/source/CAHIER_DES_CHARGES.md` §15.2.

Objective:
Open a `AVAILABLE_FOR_DELIVERY` order from the delivery home and show its restaurant, delivery
address, dishes, and total to collect, plus an "Accepter" action.

Scope:
- Add an `OrderDetail` delivery route/screen for an available order.
- Read the order, its `order_items`, restaurant, and delivery address through existing RLS
  (`orders_select_authorized`, `order_items_select_authorized`, `restaurants_select_authenticated`,
  `addresses_select`).
- Show restaurant, French status, date, delivery address, item lines with quantities, subtotal,
  delivery fee, and total in `%.3f DT`.
- Add an "Accepter" button that claims the order (only if a verified RPC/policy exists); if not
  available, report before changing the backend.
- Handle loading, empty (not found/no longer visible), error/retry states.
- Keep French strings and existing brand components.

Acceptance criteria:
- [ ] An available order opens from the home list and shows restaurant, address, items, and total.
- [ ] Loading, empty, and error/retry states are present.
- [ ] "Accepter" is present only when a verified backend path exists; otherwise it is reported.
- [ ] No schema, RLS, RPC, or Edge Function change without reporting.
- [ ] `:app-delivery:assembleDebug` and `:app:assembleDebug` succeed; `git diff --check` passes.

### 9.14 L-07 Android Delivery my deliveries (`Mes livraisons`)

**Status: Implemented in source, build-verified, and owner device-verified (2026-11-20).**

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 8: `L-07`.
- `docs/source/CAHIER_DES_CHARGES.md` §15.2.

Objective:
Show the signed-in delivery partner's assigned orders (`delivery_id = auth.uid()`), including
status and progression toward `PICKED_UP`/`DELIVERED`.

Scope:
- Add a "Mes livraisons" destination reachable from the delivery home.
- Read the caller's assigned orders through existing RLS (`orders_select_authorized` exposes
  `delivery_id = auth.uid()`).
- Show restaurant, French status, date, and total; loading, empty, and error/retry states.
- Keep French strings and existing brand components.

Acceptance criteria:
- [ ] A signed-in delivery partner can open "Mes livraisons" and see only their assigned orders.
- [ ] Each row shows restaurant, French status, date, and total.
- [ ] Loading, empty, and error/retry states are present.
- [ ] No schema, RLS, RPC, or Edge Function change is made without reporting.
- [ ] `:app-delivery:assembleDebug` and `:app:assembleDebug` succeed; `git diff --check` passes.

### 9.15 L-08 Android Delivery active delivery (`Livraison en cours`)

**Status: Implemented in source, build-verified, and owner device-verified (2026-11-20).**

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 8: `L-08`.
- `docs/source/CAHIER_DES_CHARGES.md` §15.2.

Objective:
Complete the active delivery flow for a `DELIVERY` partner: map, restaurant, client address,
authorized client information, and the "Commande récupérée" and "Commande livrée" actions.

Scope:
- Add an active-delivery screen for an assigned order (`ASSIGNED` or `PICKED_UP`).
- Show the restaurant, delivery address, and authorized client information.
- Add "Commande récupérée" (`ASSIGNED → PICKED_UP`) and "Commande livrée" (`PICKED_UP →
  DELIVERED`) actions through a verified RPC path (`update_delivery_status`).
- Handle loading, error/retry, and already-delivered states.
- Keep French strings and existing brand components.

Acceptance criteria:
- [ ] A delivery partner can open an assigned order and see restaurant, address, and authorized
  client information.
- [ ] "Commande récupérée" transitions `ASSIGNED → PICKED_UP`.
- [ ] "Commande livrée" transitions `PICKED_UP → DELIVERED`.
- [ ] Status transitions are enforced by the database, not only the UI.
- [ ] No schema, RLS, RPC, or Edge Function change is made without reporting.
- [ ] `:app-delivery:assembleDebug` and `:app:assembleDebug` succeed; `git diff --check` passes.

### 9.16 L-09 Android Delivery profile (`Profil`)

**Status: Implemented in source, build-verified, and owner device-verified (2026-11-21).**

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 8: `L-09`.
- `docs/source/CAHIER_DES_CHARGES.md` §15.2.

Objective:
Give the signed-in delivery partner a profile screen showing their identity and allowing them to
update editable fields, with sign-out.

Scope:
- Add a "Profil" destination reachable from the delivery home.
- Show `nom`, `prenom`, `telephone`, and read-only e-mail.
- Update only the caller's editable fields through existing `users_update_own_or_admin`.
- Provide sign-out through a confirmation dialog.
- Keep French strings and existing brand components.

Acceptance criteria:
- [ ] A signed-in delivery partner can open "Profil" and see their identity.
- [ ] Editing `nom`, `prenom`, or `telephone` updates only the caller's `public.users` row.
- [ ] E-mail, role, and status remain read-only.
- [ ] Sign-out returns to Login.
- [ ] No schema, RLS, RPC, or Edge Function change is made without reporting.
- [ ] `:app-delivery:assembleDebug` and `:app:assembleDebug` succeed; `git diff --check` passes.

### 9.17 C-11 client tracking completion (map, polling, driver position)

**Status: Implemented in source, build-verified, and owner device-verified (2026-11-21).**

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 9: client tracking via Realtime, map with restaurant,
  address, and driver position.
- `docs/source/CAHIER_DES_CHARGES.md` §15.

Objective:
Complete the client order-tracking screen so the client sees the restaurant, delivery address,
current status, and the driver's live position on a map during an active delivery.

Scope:
- Extend the Client `OrderDetail` screen with a map (MapLibre) centered on the delivery address.
- Subscribe to Realtime changes on the order (status) and the driver location columns, or poll
  periodically where Realtime is not configured.
- Show driver position only while `ASSIGNED`/`PICKED_UP`; stop updating after `DELIVERED`.
- Handle loading, missing location, permission, and error states with French messages.

Acceptance criteria:
- [ ] A client can see the restaurant, address, status, and driver position for an active order.
- [ ] Status and driver position update without a manual refresh.
- [ ] Driver position is shown only while the order is `ASSIGNED`/`PICKED_UP`.
- [ ] Missing or denied location does not crash the screen.
- [ ] No schema, RLS, RPC, or Edge Function change is made without reporting.
- [ ] `:app:assembleDebug` and `:app-delivery:assembleDebug` succeed; `git diff --check` passes.

### 9.18 Current task — Day 10: FCM push notifications and four-application integration

**Status: Backend complete and locally verified; Android implementation in progress.**

Backend progress (2026-11-21):
- [x] `20261121120000_create_order_notification_webhook.sql` enables `pg_net`, reads
  `fcm_webhook_url`/`fcm_webhook_secret` from Vault, and adds `AFTER INSERT` plus
  `AFTER UPDATE OF status` triggers on `public.orders`.
- [x] `supabase/functions/notify-order-status/` maps order events to recipients and French
  messages, sends FCM HTTP v1 with the service account, and clears unregistered tokens.
- [x] `handler.test.mjs`: 15 tests pass (`node --test`).
- [x] Migration applied locally; both triggers present; Vault secrets set locally; a test order
  INSERT reached the function through `pg_net` and returned
  `{"sent":0,"failed":1,"skipped":0}` for a fake token.
- [x] FCM HTTP v1 verified enabled: OAuth exchange returned 200 and `validate_only` returned
  `400 INVALID_ARGUMENT` for the placeholder token (not `SERVICE_DISABLED`).
- [ ] Android token registration, messaging services, notification routing, Realtime subscriptions.
- [ ] Owner device verification and remote deployment (function secret, Vault secrets, migration).

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 10.
- `docs/source/CAHIER_DES_CHARGES.md`.

Objective:
Enable push notifications for order status changes and verify the three applications integrate
against the same Supabase project.

Scope:
- Register the FCM device token and store it for the signed-in user.
- Trigger notifications on the defined order events (created, accepted, rejected with reason,
  available for delivery, assigned, picked up, delivered).
- Notify active delivery partners when an order becomes `AVAILABLE_FOR_DELIVERY`.
- Add Realtime subscriptions for restaurant orders and available delivery orders.
- Verify notification recipients match role/status rules.
- Keep Firebase and Supabase server keys in server secrets only.

Acceptance criteria:
- [ ] A device registers its FCM token for the signed-in user.
- [ ] Order status changes trigger the expected notifications to the right recipients.
- [ ] `PENDING`/`SUSPENDED` delivery partners do not receive available-order notifications.
- [ ] Restaurant and client receive Realtime updates even without a visible push.
- [ ] No server key or private credential is placed in a client application.
- [ ] `:app:assembleDebug` and `:app-delivery:assembleDebug` succeed; `git diff --check` passes.

### 2.19 Day 10 (FCM push notifications + four-app integration) delivered in source (2026-11-21)

- `supabase/migrations/20261121120000_create_order_notification_webhook.sql`: `pg_net` webhook
  triggers on order insert/status change, reading the function URL and secret from Vault.
- `supabase/functions/notify-order-status/`: Deno Edge Function with Google OAuth/JWT, FCM HTTP
  v1 sending, recipient resolution, token cleanup, and webhook-secret validation.
- `apps/android/core/auth/.../SupabaseAuthRepository.kt`: syncs the current FCM token on sign-in/
  session restore and clears it on sign-out.
- `apps/android/core/auth/.../OrderRealtimeRepository.kt`: Realtime subscriptions for one order and
  available orders, with polling fallback.
- `apps/android/app/.../TawsilFoodMessagingService.kt` and
  `apps/android/app-delivery/.../DeliveryMessagingService.kt`: foreground display and token
  refresh.
- `apps/android/app/.../ClientApp.kt` and `.../DeliveryApp.kt`: notification tap navigation.
- `OrderDetailViewModel.kt`: Realtime primary path plus 15 s polling fallback.

## 3. Verification Performed (Day 10)

- `:app:assembleDebug` and `:app-delivery:assembleDebug` succeeded.
- `git diff --check` passed.
- Owner device-verified the client and delivery apps on physical Android phones on 2026-11-21.
- `:app:testDebugUnitTest` remains broken (pre-existing; not part of Day 10 verification).

## 9.19 Day 10 closure

**Status: complete.** Implemented in source, Android build-verified, and owner device-verified on
physical Android phones on 2026-11-21. Remote Vault secrets, FCM service-account secrets, and
migration application are owner-managed and were reported working by the owner.

Remaining: roadmap checklist ticks, unit-test runtime repair, and final integration review.

### 9.20 Shared splash screen extracted to `:core:auth`

**Status: Implemented in source and build-verified (2026-11-22); owner device check pending.**

Source: post-Day-10 hardening found while reconciling project memory; `CURRENT_TASK.md` §1.

Problem:

- The Client and Delivery splash screens duplicated the same hero, message-card, and version
  composables. Both also declared a `brand_logo` drawable, so an app copy silently shadowed the
  `:core:auth` copy at resource-merge time. `logo.xml` existed in both apps but was referenced
  nowhere.

Implemented:

- `apps/android/core/auth/.../SharedSplashScreen.kt` — `TawsilSplashScreen(title, subtitle,
  isLoading, message, messageTitle, isError, logoRes, actions)`. Owns the brand gradient,
  animated hero, spinner, message card, and version footer. `messageTitle` falls back to
  `title`; message states pass their own French heading. The hero shows the logo alone at
  220dp (the artwork already contains the wordmark, so no duplicate title text) with the
  tagline beneath it; message-card logos render at 120dp. Version name is resolved once inside
  the composable (`PackageInfoFlags` on API 33+, deprecated overload below, `runCatching`
  fallback) and the footer is hidden when blank.
- `apps/android/app/.../ui/splash/SplashScreen.kt` and
  `apps/android/app-delivery/.../ui/splash/DeliverySplashScreen.kt` — now thin state→UI maps
  using explicit `Button`/`OutlinedButton`/`Text` imports. Cards read "Configuration Supabase
  requise", "Vérification impossible", and "Accès non autorisé" as before.
- Resources: added `core/auth/src/main/res/drawable/brand_logo.xml` as the default Client logo;
  renamed the Delivery override to `app-delivery/src/main/res/drawable/delivery_brand_logo.xml`
  (passed via `logoRes`); removed the duplicate Client `brand_logo.xml` and both unused
  `logo.xml` files.
- No backend, schema, RLS, RPC, Edge Function, or dependency change. No new credentials.
- Splash timing: both splash view models now hold the branded hero for a minimum of
  **3 seconds** (`MINIMUM_SPLASH_MILLIS = 3_000L`) and apply that hold to every outcome
  (success, blocked, configuration-missing, verification failure). Total splash time is
  `max(3 s, verification time)`, so a slow or offline check keeps the splash visible
  instead of navigating; a failed check lands on the French error card with "Réessayer"
  and never reaches Home/Login.
- Brand visibility: the hero renders the logo at 220dp and message cards at 120dp; the
  duplicate application-title text under the logo was removed because the artwork carries
  the wordmark. The tagline remains.

Verification (AI):

- `:app:assembleDebug`, `:app-delivery:assembleDebug`, `:app:mergeDebugResources`, and
  `:app-delivery:mergeDebugResources` → **BUILD SUCCESSFUL** (see the JDK note in §9.5).
- `git diff --check` → **PASS**.
- Merged delivery resources contain `drawable_delivery_brand_logo`; no app-level `brand_logo`
  remains to shadow the library resource.
- Not run: `:app:testDebugUnitTest` (pre-existing classpath failure, §4) and any device/emulator
  pass.

Remaining owner actions:

- Install both debug builds and check the Client splash as guest, signed-in, blocked, and
  configuration-missing; the Delivery splash for `ACTIVE`, `PENDING`, `SUSPENDED`, and a
  non-`DELIVERY` role; the version footer; and light/dark readability.
- Confirm the Delivery logo is the intended courier artwork.
- Commit/merge and tick the roadmap if the change is accepted.

### 2.20 Shared splash screen (2026-11-22)

- `apps/android/core/auth/.../SharedSplashScreen.kt` (new): shared `TawsilSplashScreen` with
  brand logo and app version at the bottom, reusable by both apps.
- `apps/android/app/.../ui/splash/SplashScreen.kt` and
  `apps/android/app-delivery/.../ui/splash/DeliverySplashScreen.kt`: migrated to the shared
  composable.
- `apps/android/core/auth/src/main/res/drawable/brand_logo.xml`: shared brand asset.

## 9.20 Shared splash closure

**Status: complete.** Implemented in source and Android build-verified. Owner device-verified
on 2026-11-22.

## 10. Completed Hardening Tasks (2026-11-28)

All carry-over items from §4 are complete:

| # | Task | Status | Basis |
|---|------|--------|-------|
| 3 | Dark-theme headings in `HomeScreen.kt` | Complete | User device-tested on dark mode; headings are readable |
| 4 | Idempotency key for `create_orders` | Complete in source, build-verified | Two migrations, RPC replacement, client updated; remote migration and device verification pending owner action |
| 5 | Resend confirmation email UI | Complete in source, build-verified | `SupabaseAuthRepository.resendConfirmation`, `AuthFlow` resend button, `RegistrationFlow` resend button; CLIENT-only gating; device verification pending owner action |

**Next task:** None assigned. Remaining carry-over items: roadmap checklist ticks (project-owner action) and unit-test classpath diagnosis (§4).
