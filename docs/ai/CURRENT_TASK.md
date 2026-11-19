# TawsilFood — Current AI Task

## 1. Current Task

**Next task: C-11 — Android Client order tracking (`Suivi d'une commande`).**

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 7: `C-11 Suivi d'une commande` (status,
  detail, rejection reason, `Annuler` only while `CREATED`) and its Backend task
  `cancel_order(order_id)`.
- `docs/source/CAHIER_DES_CHARGES.md` §15.1, screen C-11; §9.5 cancellation rule.
- `docs/rpc-contracts.md` — `cancel_order` contract.

Status: **Not started.** Definition, verified prerequisites, and acceptance criteria are
in §9.6. The Day 8 completion of C-11 (map with restaurant/address/driver position and
Realtime subscription) is a later task, not this one.

**C-10 is complete.** Implemented in source, Android build-verified, and verified by the
project owner on a physical Android phone on 2026-11-19. Source is uncommitted in the
working tree. Details are in §2.6, §3, and §9.5.

**Previous task (C-09) is complete.** Checkout was implemented, build-verified,
SQL-verified against a local rollback transaction, and verified end-to-end by the project
owner on a physical Android phone on 2026-11-19, after the owner pushed
`20261119120000_create_orders.sql` to the remote Supabase project. The C-09 source and
migration were merged into `main` by the project owner through PR #28 (`1294dff`).
See §2.5, §3, and §9.4.

**C-08** is implemented and merged into `main` through PR #27 (`ceaabcf`). The C-09
device pass exercised the address selection/creation path; C-08-specific items (GPS
recentering, dark-theme readability, cart persistence across process death) were not
separately reported in that pass.

**Earlier tasks:** C-01 to C-07 are owner-reported working on a physical Android phone.
C-07 closure details remain in §2.4, §3, and §9.1–§9.2.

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
- No order detail, tracking, or cancellation (C-11). No pagination: the MVP history is
  expected to be small.
- The build environment needed an explicit daemon/toolchain JDK because the auto-detected
  VS Code JRE 25 has no `jlink`; see §3.

## 3. Verification Performed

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

## 4. Remaining Work (carry-over)

1. Tick `C-02` through `C-10` in the roadmap's Android Client checklist. The roadmap is
   left untouched by AI sessions; this is a project-owner action. C-08-specific checklist
   items (GPS recentering, dark theme, cart persistence) were not separately reported
   after their fixes.
2. Diagnose the unit-test runtime classpath failure separately. It blocks every JVM test,
   including the pre-existing `ExampleUnitTest`, so C-09 and C-10 behaviour have no
   automated test evidence.
3. Fix the same dark-theme issue that was corrected in C-03 in `HomeScreen.kt`: the
   empty-catalogue and error headings have no explicit color and stay black on dark backgrounds.
4. C-09 limitation: `create_orders` has no idempotency key. A lost HTTP response after
   commit can lead to duplicated orders if the user retries. Fix belongs to a future
   hardening task with a verified design.
5. Optional: resend-confirmation-email UI for the awaiting-confirmation state; not
   implemented (the user returns to sign-in instead).
6. Optional: Home restaurant cards still show initial-letter avatars instead of logos
   (C-02 deviation under ADR-008).
7. C-11: implement and apply the `cancel_order` RPC before wiring the `Annuler` action
   (§9.6). The client-facing detail/tracking screen depends on it for cancellation.

## 5. Out of Scope (C-11)

- C-12 profile and C-13 addresses.
- Day 8 completion of C-11: map with restaurant/address/driver position, Realtime
  subscription, driver GPS sharing, and the `update_delivery_status` /
  `update_driver_location` RPCs. Day 7 covers status, detail, rejection reason, and
  cancellation only.
- Restaurant and Delivery order actions (`accept_order`, `reject_order`,
  `accept_delivery`), order assignment, and driver location.
- Payment collection; Cash On Delivery remains the only payment mode.
- Web application changes.
- Any backend change other than the `cancel_order` RPC and its grants/revokes. No schema
  change to `orders`/`order_items`, no RLS weakening, no new read policy; report before
  changing anything else.
- Unrelated refactoring or new dependencies without owner approval.

## 6. Constraints

- Clients use only the public anon key. Never place service-role or private credentials in Android code.
- RLS is the authorization boundary; client filters are defense in depth only. C-11 may
  read the caller's own orders/order items through the existing policies, and
  cancellation must go through the `cancel_order` RPC. Do not expose other users' orders.
- Adding to the cart must stay available without authentication; login is required only to order.
- Checkout amounts are database-authoritative. Do not reintroduce client-supplied prices,
  fees, or totals in any order path.
- Follow existing conventions: Gradle Kotlin DSL, version catalog, Compose, MVVM,
  repositories in `:core:auth` (ADR-007), French UI strings, existing brand components.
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

### 9.6 Next task — C-11 client order tracking (`Suivi d'une commande`)

**Status (2026-11-19): not started.**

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
- `cancel_order(order_id)` is **not implemented** in `supabase/migrations`; only the
  contract in `docs/rpc-contracts.md` exists. C-11 must add it.
- The C-10 `ui/orders/` package, `OrderRepository.listMine()`, and the `Orders` route are
  the starting point. History rows are currently non-clickable.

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

Acceptance criteria:

- [ ] A client opens one of their orders from `Mes commandes` and sees status, item
  detail, totals, date, restaurant, and delivery address.
- [ ] A `REJECTED` order displays its `rejection_reason`; a non-rejected order does not.
- [ ] `Annuler` is visible only while the order is `CREATED`; after a restaurant
  acceptance (`ACCEPTED` or later) it is absent.
- [ ] Cancelling calls `cancel_order`, transitions the order to `CANCELLED`, and the UI
  reflects the new status; a failed call shows a French error and keeps the order visible.
- [ ] `cancel_order` derives the caller from `auth.uid()`, rejects non-owners and
  non-`CREATED` orders, and a concurrent acceptance cannot be overwritten.
- [ ] RLS remains the authorization boundary; `PUBLIC`/`anon` cannot execute
  `cancel_order`; no service-role key and no write policy is added.
- [ ] Detail reads work for the caller's own order only; no other order or item is
  exposed.
- [ ] A deactivated restaurant does not crash the detail: the order stays visible with
  fallbacks for the missing restaurant/dish names.
- [ ] `:app:assembleDebug` and `:app-delivery:assembleDebug` succeed; `git diff --check`
  passes; `:app:testDebugUnitTest` is not claimed as passing.
- [ ] Runtime verification is recorded with its basis (project-owner device report) and
  the migration's remote application is reported by the owner.
- [ ] The Day 8 map/Realtime/driver-position completion is explicitly left out.

Open questions for the owner:

- Confirm whether the `Annuler` confirmation should be a dialog (proposed) or an inline
  action.
- Confirm that a cancelled order stays visible in history with the `Annulée` badge
  (proposed).
- Confirm the migration may be pushed to the remote Supabase project, as with C-09.
