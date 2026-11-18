# TawsilFood — Current AI Task

## 1. Current Task

**C-10 — Android Client order history.**

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 7: `C-10 Mes commandes`.
- `docs/source/CAHIER_DES_CHARGES.md` §15.1, screen C-10: authenticated order history
  with restaurant, date, total, and status.

Status: **Not started.** C-09 is complete and its closure details are recorded in §9.4.
The next implementation must use the existing Android/Supabase architecture and
preserve client-only order visibility through RLS.

The previous task (C-08) is complete and owner-verified on a physical Android device
on 2026-11-18. Its closure details remain in §9.3.

**Previous task (C-07) is complete** — implemented, debug-build verified, and verified
end-to-end by the project owner on a physical Android phone on 2026-11-18
(registration, duplicate phone/e-mail, confirmation e-mail deep link, session
restoration, guest cart preserved). Committed on `feature/client-registration` and
pushed; `main` was not updated. See §2.4, §3, and §9.1–§9.2.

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

## 4. Remaining Work (carry-over)

1. Tick `C-02` through `C-07` in the roadmap's Android Client checklist. The roadmap is
   left untouched by AI sessions; this is a project-owner action.
2. Diagnose the unit-test runtime classpath failure separately. It blocks every JVM test,
   including the pre-existing `ExampleUnitTest`.
3. Fix the same dark-theme issue that was corrected in C-03 in `HomeScreen.kt`: the
   empty-catalogue and error headings have no explicit color and stay black on dark backgrounds.
4. Optional: resend-confirmation-email UI for the awaiting-confirmation state; not
   implemented (the user returns to sign-in instead).
5. Optional: Home restaurant cards still show initial-letter avatars instead of logos
   (C-02 deviation under ADR-008).

## 5. Out of Scope

- C-09 to C-13.
- Backend order creation (`create_orders`, `cancel_order`) and checkout/payment details.
- Adding Google Maps, Google Cloud billing, or a paid geocoding provider.
- Database schema, migration, RLS policy, or Edge Function changes unless a verified defect
  blocks a correct implementation; report before changing them.
- Web and Delivery application changes.
- Unrelated refactoring or new dependencies without owner approval.

## 6. Constraints

- Clients use only the public anon key. Never place service-role or private credentials in Android code.
- RLS is the authorization boundary; client filters are defense in depth only.
- Adding to the cart must stay available without authentication; login is required only to order.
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

## 8. Resolved C-04 Decisions and C-05 Questions

1. Cart is in memory for the current app session; no DataStore persistence was added.
2. Multiple restaurants are allowed in the cart.
3. Unavailable dishes open the sheet but keep "Ajouter" disabled.
4. Quantity has a minimum of 1 and no maximum.
5. The pre-existing unit-test classpath issue remains a separate task.
6. C-06 sign-in must preserve the existing app-scoped cart and return to the caller flow.
7. C-07 registration follows C-06.

## 9. C-07 Closure and Next Task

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

### 9.3 C-08 closure — delivery address picker on a map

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

Owner physical-device verification completed on 2026-11-18. The owner confirmed the
complete C-08 flow is working, including location handling, map interaction,
reverse-geocoding fallback, theme readability, cart persistence, navigation, and
address saving. C-09 checkout/review planning is now the next task.

Acceptance criteria:

- [x] A `CLIENT` can open the map, move the marker, see the resolved address, enter a
  label, and save.
- [x] With location permission granted, the map can center on the device location and
  the “Ma position” control recenters it; permission denial, disabled GPS, and
  retrieval failure remain non-fatal and preserve manual selection.
- [x] Address fields, header, map control, labels, borders, hints, and buttons are
  readable in both light and dark themes using the Material 3 color scheme.
- [x] The guest and authenticated cart survives navigation, backgrounding, app restart,
  and Android process recreation without losing quantities or totals.
- [x] The saved row belongs to the signed-in user; RLS blocks reads/writes for other
  users.
- [x] A map/style loading failure or a geocoding failure shows a French message and
  never crashes the app; the address remains manually editable.
- [x] Guests are redirected to sign-in and keep the cart; no address row is written
  without a session.
- [x] `cd apps/android && ./gradlew :app:assembleDebug` and `:app-delivery:assembleDebug`
  succeed; `git diff --check` passes.
- [x] Runtime verification is recorded with its basis (project-owner device report).
- [x] No service-role key, no RLS weakening, no direct `public.users` writes.

Implementation status (2026-11-18):

- Implemented in source and Android build-verified.
- `TawsilFoodApplication` initializes MapLibre once on the main application startup
  before any `MapView` can be created.
- MapLibre `13.7.1` uses a remembered `MapView` with lifecycle callbacks and the
  OpenFreeMap Liberty style. Map movement is reported on camera idle and Geocoder
  requests are debounced.
- Manual address entry remains available when Geocoder fails; selected coordinates are
  retained independently of the resolved address.
- Physical-device verification completed successfully on an Android phone, based on
  the project-owner report dated 2026-11-18.

Owner device verification (2026-11-18):

- Confirmed the MapLibre initialization crash was fixed and the map became visible.
- Found current-location, theme consistency, and cart persistence gaps; those fixes
  were implemented and confirmed working during the owner’s verification pass.

Next task: C-09 checkout/review. Out of scope for C-08: `create_orders`, C-10 to C-13,
and Web/Delivery changes.

## 9.4 Current task — C-09 order summary and confirmation

Scope:

- Add a Client checkout screen with saved-address selection and an add-address path.
- Show cart lines grouped by restaurant, delivery fees, total, and cash-on-delivery text.
- Add the authenticated `create_orders(p_address_id, p_items)` RPC.
- Validate the active Client, owned address, active restaurant, available menu items,
  configured pricing, and positive quantities in PostgreSQL.
- Create one `CREATED` order per restaurant and corresponding frozen-price order items
  atomically; calculate totals and commission in the database.
- Clear the local cart only after the RPC succeeds and show a confirmation state.

Implementation status:

- Implemented in [ClientApp.kt](../../apps/android/app/src/main/java/com/ia/tawsilfood/ClientApp.kt),
  `ui/checkout`, `AddressRepository`, `OrderRepository`, and `Order.kt`.
- Added migration `20261118210000_create_client_orders.sql`.
- `:app:assembleDebug`, `:app-delivery:assembleDebug`, and test-source compilation pass.
- `supabase db lint --local` reports no schema errors.
- Remote migration application and restaurant pricing configuration were completed
  before the owner’s successful checkout verification.

Acceptance criteria:

- [x] An authenticated Client can select or add an address and review the complete order.
- [x] The confirmation uses cash on delivery and sends only address ID and item quantities.
- [x] PostgreSQL creates grouped orders atomically and calculates all monetary values.
- [x] A failed confirmation leaves the cart intact; success clears it and shows confirmation.
- [x] Unavailable items, inactive restaurants, invalid ownership, and invalid pricing are
  rejected without partial orders.
- [x] Client and Delivery debug builds plus test-source compilation pass.
- [x] Runtime verification is recorded from a project-owner device report.

## 9.5 Next task — C-10 Android Client order history

Expected outcome: authenticated Clients can view their own orders with restaurant,
date, total, and status; Supabase RLS must prevent access to other users’ orders.

Acceptance criteria:

- [ ] An authenticated Client can open an order-history destination from the Client app.
- [ ] The history loads the Client’s orders with restaurant name, creation date, total,
  and current status.
- [ ] Loading, empty, configuration, and network error states are shown in French.
- [ ] The repository queries only the authenticated Client’s orders; no client-side
  filtering is treated as an authorization boundary.
- [ ] Guest users are directed to sign-in without losing their local cart.
- [ ] Client and Delivery debug builds plus focused test-source compilation pass.
- [ ] Runtime verification is recorded with its basis.
