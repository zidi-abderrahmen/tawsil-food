# TawsilFood — AI Project Changelog

This file records significant development changes and AI session handoffs.

## Recording rules

- Record meaningful changes, not every modified file.
- Distinguish implemented, tested, and verified work.
- Never report a feature as complete merely because code was written.
- Include relevant files, verification results, and remaining work.
- Do not expose secrets, tokens, or credentials.
- Keep entries concise. This is a handoff history, not a duplicate project-state document.

## 2026-12-01 — RLS and RPC verification

- **Status:** Verification only. No code changed.
- **Verified:** All seven tables have RLS enabled and all expected RPCs present on local and remote Supabase.
- **Files:** `supabase/tests/smoke.sql`.

---

## 2026-12-01 — CI/CD workflows added

- **Status:** Infrastructure only. No application code changed.
- **Implemented:** Added `.github/workflows/web.yml` and `.github/workflows/android.yml` for web build/lint and Android release APK builds with artifact upload. Documented in root `README.md`.
- **Files:** `.github/workflows/web.yml`, `.github/workflows/android.yml`, `README.md`.
- **Verification:** Workflow YAML reviewed; not yet executed on GitHub.

---

## 2026-11-30 — apps/web/README.md and apps/android/README.md rewritten (per-app professional READMEs)

- **Status:** Documentation only. No application, migration, or Edge Function code changed.
- **Implemented:** Rewrote `apps/web/README.md` (React/Vite/Tailwind/Supabase) and `apps/android/README.md` (Kotlin/Jetpack Compose/Supabase/MapLibre/FCM) with complete structure each: title/slogan/intro, Shields.io badges for actual technologies, table of contents, overview, feature matrix by area/app, tech stack, database summary, security rules, getting-started with environment variable examples (`.env.local` for web with `VITE_SUPABASE_URL`/`VITE_SUPABASE_ANON_KEY`; `local.properties` for Android with `supabase.url`/`supabase.anonKey`), project context (PFE/ISET Tozeur), license.
- **Files:** `apps/web/README.md`, `apps/android/README.md`.
- **Verification:** Content reviewed against `docs/source/CAHIER_DES_CHARGES.md`, `docs/source/DEVELOPMENT_ROADMAP.md`, `docs/ai/PROJECT_STATE.md`, `docs/ai/ARCHITECTURE.md`, `docs/ai/DECISIONS.md`, and inspected `apps/web/.env.example` and `apps/android/local.properties`; only implemented features and actual repository technologies are described.

---

## 2026-11-30 — Root README.md refreshed (professional GitHub README)

- **Status:** Documentation only. No application, migration, or Edge Function code changed.
- **Implemented:** Rewrote the root `README.md` as a complete, project-specific professional README for GitHub: title/slogan, introduction, Shields.io badges for the actual stack (React, TypeScript, Tailwind CSS, Vite, Supabase, PostgreSQL, Kotlin, Jetpack Compose, MapLibre, OpenStreetMap, Firebase Cloud Messaging, Android), live-demo placeholder, table of contents, overview (purpose, business flow, core users, MVP goals), feature matrix grouped by actor (Client, Delivery, Restaurant Dashboard, Administration Dashboard, shared platform capabilities), screenshot placeholders, tech stack, database schema summary, security rules, project context (PFE/ISET Tozeur), getting-started instructions for web and Android, roadmap/status, license, and author.
- **Files:** `README.md` (root).
- **Verification:** Content reviewed against `docs/source/CAHIER_DES_CHARGES.md`, `docs/source/DEVELOPMENT_ROADMAP.md`, `docs/ai/PROJECT_STATE.md`, `docs/ai/ARCHITECTURE.md`, and `docs/ai/DECISIONS.md`; only implemented features and actual repository technologies are described (e.g. MapLibre/OpenFreeMap is listed for maps; Google Maps Platform is not claimed as it was excluded from the MVP).
- **Remaining:** Add actual screenshot images under `docs/screenshots/`; add live demo URLs if deployments are configured.

---

## 2026-11-30 — Root README.md created

- **Status:** Documentation only. No application, migration, or Edge Function code changed.
- **Implemented:** Replaced the minimal root `README.md` with a complete, project-specific
  README for GitHub: title/slogan, introduction, Shields.io badges for the actual stack
  (React, TypeScript, Tailwind CSS, Vite, Supabase, PostgreSQL, Kotlin, Jetpack Compose,
  MapLibre, OpenStreetMap, Firebase Cloud Messaging, Android), live-demo placeholder,
  table of contents, overview (purpose, business flow, core users, MVP goals), feature
  matrix grouped by actor (Client, Delivery, Restaurant Dashboard, Administration
  Dashboard, shared platform capabilities), screenshot placeholders, tech stack, database
  schema summary, security rules, project context (PFE/ISET Tozeur), getting-started
  instructions for web and Android, roadmap/status, license, and author.
- **Files:** `README.md` (root).
- **Verification:** Content reviewed against `docs/source/CAHIER_DES_CHARGES.md`,
  `docs/source/DEVELOPMENT_ROADMAP.md`, `docs/ai/PROJECT_STATE.md`,
  `docs/ai/ARCHITECTURE.md`, and `docs/ai/DECISIONS.md`; only implemented features and
  actual repository technologies are described (e.g. MapLibre/OpenFreeMap is listed for
  maps; Google Maps Platform is not claimed as it was excluded from the MVP).
- **Remaining:** Add actual screenshot images under `docs/screenshots/`; add live demo
  URLs if deployments are configured.

## 2026-11-20 — L-01 Android Delivery start screen (Écran de démarrage)

- **Status:** Implemented in source, build-verified, and owner device-verified on a physical Android phone.
- **Implemented:**
  - Configured Compose navigation and MVVM structure in `app-delivery`.
  - Added `DeliveryApp.kt` with start destination `DeliveryRoute.Splash` and route placeholders for targets (`Login`, `PendingApproval`, `Suspended`, `Home`).
  - Added `DeliverySplashViewModel.kt` to restore session via `SupabaseAuthRepository`, enforce 900 ms minimum splash duration, evaluate `DELIVERY` role and account status via `determineAuthAccess`, and route accordingly (unauthenticated → Login, ACTIVE → Home, PENDING → PendingApproval, SUSPENDED → Suspended, wrong role / unknown status → Blocked).
  - Added `DeliverySplashScreen.kt` rendering the Delivery branded hero (`BrandMark`, "TawsilFood Livreur", "Espace Livreur", animated appearance, loading indicator) and message cards for configuration missing, network retry, and blocked account with sign-out.
- **Files:**
  - Modified: `apps/android/app-delivery/build.gradle.kts`, `apps/android/app-delivery/src/main/java/com/ia/tawsilfood/delivery/MainActivity.kt`.
  - Created: `apps/android/app-delivery/src/main/java/com/ia/tawsilfood/delivery/DeliveryApp.kt`, `apps/android/app-delivery/src/main/java/com/ia/tawsilfood/delivery/ui/splash/DeliverySplashScreen.kt`, `apps/android/app-delivery/src/main/java/com/ia/tawsilfood/delivery/ui/splash/DeliverySplashViewModel.kt`.
- **Verification:**
  - `:app-delivery:assembleDebug` and `:app:assembleDebug` succeeded.
  - `git diff --check` passed.
  - Owner: Verified on a physical Android phone ("tested on Android Phone and it's working great").
- **Next Task:** L-02 Android Delivery sign-in (`Connexion`).

## 2026-11-20 — C-12 + C-13 verified on device; Day 7 complete; migrations remotely pushed

- **Status:** Verified on a physical Android phone by the project owner; Day 7 complete.
- **Implemented:** Unified Client account screen (`ui/profile/ProfileScreen.kt` + `ProfileViewModel.kt`)
  combining editable `nom`/`prenom`/`telephone`, read-only `email`, integrated "Mes adresses"
  section (add via C-08 map, delete with confirmation dialog), and sign-out via shared dialog.
  Home header/account area updated with "Mon profil" entry.
- **Data layer (`:core:auth`):** `UserProfile` carries `email` and `telephone`;
  `SupabaseAuthRepository.updateProfile()` updates editable columns with duplicate-phone (23505)
  mapping. `AddressRepository.delete()` deletes by `id` and `user_id` with foreign-key constraint
  (23503) mapping to preserve order history.
- **Backend:** No new migrations. Existing `users_update_own_or_admin`, column grants,
  normalized-phone unique index, `protect_user_role_and_status`, and `addresses_delete_own`
  remain the security boundary. Project owner confirmed all migrations are remotely pushed.
- **Verification:**
  - AI: `:app:assembleDebug` and `:app-delivery:assembleDebug` succeeded; `git diff --check` passed;
    policy and constraint behaviors verified in local Supabase rolled-back transaction.
  - Owner: Reviewed code and verified full runtime behavior on a physical Android phone ("everything
    is working great, the migrations are remotely pushed").
- **Files modified/created:**
  - Modified: `apps/android/app/src/main/java/com/ia/tawsilfood/ClientApp.kt`,
    `apps/android/app/src/main/java/com/ia/tawsilfood/ui/home/HomeScreen.kt`,
    `apps/android/core/auth/src/main/java/com/ia/tawsilfood/auth/Address.kt`,
    `apps/android/core/auth/src/main/java/com/ia/tawsilfood/auth/AddressRepository.kt`,
    `apps/android/core/auth/src/main/java/com/ia/tawsilfood/auth/AuthAccess.kt`,
    `apps/android/core/auth/src/main/java/com/ia/tawsilfood/auth/SupabaseAuthRepository.kt`.
  - Created: `apps/android/app/src/main/java/com/ia/tawsilfood/ui/profile/ProfileScreen.kt`,
    `apps/android/app/src/main/java/com/ia/tawsilfood/ui/profile/ProfileViewModel.kt`.
  - Docs: `docs/ai/PROJECT_STATE.md`, `docs/ai/CURRENT_TASK.md`, `docs/ai/ARCHITECTURE.md`,
    `docs/ai/DECISIONS.md`, `docs/ai/CHANGELOG.md`.
- **Remaining / Carry-over:**
  - Pre-existing unit test JVM classpath failure (`:app:testDebugUnitTest`).
  - Owner action: tick completed tasks (C-01 to C-13) in roadmap.
- **Next Task:** Day 8 — Android Delivery application foundation (`:app-delivery`): L-01 to L-04.

## 2026-11-19 — C-11 owner device-verified

- **Owner report:** The project owner installed the debug build on a physical Android
  phone, exercised the C-11 order-tracking flow, and reported it working. **Not
  independently reproduced by an AI session**, and the owner did not itemize the
  rejection-reason, guest-redirect, post-acceptance, or deactivated-restaurant branches.
- **Still pending:** explicit confirmation that
  `20261119130000_create_cancel_order.sql` is applied to the remote Supabase project, and
  the roadmap `C-11` tick.
- **Source:** no change in this entry. Documentation updated in `CURRENT_TASK.md`,
  `PROJECT_STATE.md`, and `DECISIONS.md` (ADR-020 status).

## 2026-11-19 — C-11 handoff; C-12 + C-13 combined

- **Documentation only.** `CURRENT_TASK.md` records C-11 as implemented, build-verified,
  and local-SQL verified, but not device-verified and not applied remotely at that time.
  A new §9.7 defines the next task as the combined C-12 profile + C-13 saved-addresses
  delivery. *(Superseded: the owner device-verified C-11 afterwards; see the entry above.)*
- **Next task scope:** edit `nom`/`prenom`/`telephone` only (e-mail, role, and status
  read-only), sign out through the existing flow, and manage saved addresses with
  list/add/delete. E-mail and password changes stay outside the app. Existing
  users/address RLS policies are reused; no backend change is planned. Deleting an address
  referenced by an order is refused rather than cascaded.
- **Decisions:** ADR-021 (combined account area and narrow profile boundary) and ADR-022
  (non-cascading address deletion).
- **Source:** no source change in this handoff entry.

## 2026-11-19 — C-11 client order tracking implemented

- **Status:** Implemented in source, Android build-verified, and `cancel_order` verified
  against local Postgres in a rolled-back transaction. Not device-verified, and the
  migration is not applied to the remote project. Source is uncommitted.
- **Backend:** Added `supabase/migrations/20261119130000_create_cancel_order.sql` —
  `SECURITY DEFINER` `public.cancel_order(p_order_id uuid)` with `search_path = ''`.
  Requires an active `CLIENT` owner and a conditional `CREATED → CANCELLED` update, so a
  concurrent acceptance is never overwritten. `PUBLIC`/`anon` cannot execute it; no write
  policy was added.
- **Data layer:** Added `OrderDetail`, `OrderItemDetail`, `OrderAddressDetail`,
  `CancelledOrder`, and typed cancellation failures. `OrderRepository.getDetail()` reads
  the caller's order, items, restaurant, and address with null fallbacks for RLS-hidden
  rows; `cancelOrder()` calls the RPC and classifies its errors.
- **UI:** History rows now open `orders/{orderId}`. The detail screen shows a French
  status progression, rejection reason, restaurant/date, address, item lines, and
  subtotal/delivery fee/total, with loading/not-found/error states. `Annuler` appears only
  while `CREATED` and uses a confirmation dialog; success refreshes the detail and the
  history.
- **Verified:** `:app:assembleDebug`, `:app-delivery:assembleDebug`, `git diff --check`.
  Local SQL: owner cancellation, invalid transitions, missing order, non-owner,
  suspended/wrong-role, anonymous, function flags, and grants. Rolled back.
- **Not verified:** Kotlin/PostgREST detail reads, the RPC call, on-device UI, the remote
  migration, and automated tests (`:app:testDebugUnitTest` still fails).
- **Handoff:** Updated `CURRENT_TASK.md` (§2.7, §3, §9.6, new §9.7), `PROJECT_STATE.md`,
  `ARCHITECTURE.md`, `DECISIONS.md` (ADR-020; new ADR-021/ADR-022), and this changelog.
  The next implementation task combines C-12 profile and C-13 saved addresses.
- **Next:** owner applies the migration and device-verifies C-11. Then implement the
  combined C-12 + C-13 task; Day 8 map/Realtime/driver position remains a later task.

## 2026-11-19 — C-10 owner device-verified; C-11 defined

- **Status:** C-10 complete after project-owner verification on a physical Android
  phone; the report was "everything is working great and well". The source remains
  uncommitted. **Owner report; not reproduced by an AI session.** The owner did not
  itemize the empty, error, or deactivated-restaurant branches.
- **Documentation:** Updated `CURRENT_TASK.md` (C-10 closure, C-11 as the active task with
  prerequisites and acceptance criteria), `PROJECT_STATE.md` (C-10 owner-verified, next
  milestone), `DECISIONS.md` (ADR-019 status; new ADR-020), and this changelog. The C-09
  "uncommitted" statements were corrected to show the PR #28 merge.
- **C-11 definition:** Day 7 scope only — order detail, French status progression, item
  and total detail, rejection reason, and `Annuler` while `CREATED`. The Day 8 map,
  Realtime subscription, driver GPS sharing, and Delivery RPCs are excluded. Cancellation
  requires a new `cancel_order` migration/RPC; none exists yet.
- **Next:** implement C-11 per `CURRENT_TASK.md` §9.6.

## 2026-11-19 — C-10 client order history implemented

- **Status:** Implemented in source, Android build-verified, and later owner
  device-verified (see the entry above). Source is uncommitted.
- **Changes:** Added `OrderSummary` and `OrderRepository.listMine()` (caller's orders only,
  newest first, restaurant names resolved separately with a null fallback for
  RLS-hidden restaurants). Added the `ui/orders/` package: ViewModel with
  loading/content/failure states and reload on resume, screen with restaurant/date/total/
  French status rows, loading/empty/error/retry states, and presentation helpers. Added
  the `Orders` route with a guest redirect and a "Mes commandes" account row above the
  Home search field for signed-in clients. No backend, RLS, schema, RPC, or Edge Function
  change.
- **Decisions:** ADR-019 (read-only, two-query projection). Date format is
  `19 nov. 2026 à 14:05`; the header shows an `N commande(s)` count; no pagination.
- **Files:** `apps/android/core/auth/.../{Order,OrderRepository}.kt`,
  `apps/android/app/.../ui/orders/{OrdersScreen,OrdersViewModel,OrderPresentation}.kt`,
  `apps/android/app/.../ui/home/HomeScreen.kt`, `apps/android/app/.../ClientApp.kt`.
- **Verification:** `:app:assembleDebug` and `:app-delivery:assembleDebug` succeeded;
  `git diff --check` passed. The build needed a full JDK with `jlink` because the Gradle
  daemon criteria auto-detected the VS Code JRE 25, which has no `jlink`.
  `:app:testDebugUnitTest` was not run; the pre-existing classpath failure still blocks
  every JVM test. No AI device/emulator run and no live PostgREST read.
- **Limitations:** No detail/tracking/cancellation (C-11), no pagination, and a client
  suspended mid-session sees an empty list because RLS stops returning rows.
- **Next:** C-11 order tracking (`Suivi d'une commande`); see the entry above.

## 2026-11-19 — C-09 checkout implemented and owner-verified

- **Status:** Implemented, build-verified, locally SQL-verified, and owner-verified
  end-to-end on a physical Android phone. Source is uncommitted.
- **Changes:** Added `create_orders` (atomic multi-restaurant order creation with
  database-computed amounts and validated payloads), `Order`/`OrderRepository` in
  `:core:auth`, `AddressRepository.listOwned()`, the checkout screen/ViewModel (saved
  address choice, per-restaurant review, COD notice, confirmation), Cart → Checkout
  navigation, and immediate cart clearing on confirmed success. Guests still go to
  sign-in.
- **Files:** `supabase/migrations/20261119120000_create_orders.sql`,
  `apps/android/core/auth/.../{Order,OrderRepository}.kt`,
  `apps/android/core/auth/.../AddressRepository.kt`,
  `apps/android/app/.../ui/checkout/{CheckoutScreen,CheckoutViewModel}.kt`,
  `apps/android/app/.../ClientApp.kt`.
- **Verification:** `:app:assembleDebug` and `:app-delivery:assembleDebug` passed with
  JDK 21 (`jlink`); `git diff --check` passed. The RPC was executed against the local
  Supabase Postgres inside a `BEGIN … ROLLBACK` transaction: multi-restaurant split,
  correct totals and commission sums, duplicate-line merging, all documented error
  codes, and no partial orders. `:app:testDebugUnitTest` remains blocked before
  assertion execution by the pre-existing classpath failure.
- **Owner verification:** The project owner pushed the migration to the remote Supabase
  project and tested checkout on a physical Android phone on 2026-11-19, reporting it
  working. AI did not inspect the remote project or run the app.
- **Limitations:** No idempotency key for `create_orders`; address management and order
  history are still C-13/C-10.
- **Follow-up:** The project owner merged the C-09 source and migration into `main`
  through PR #28 (`1294dff`). The "uncommitted" note reflects the implementation session
  only.
- **Next:** C-10 `Mes commandes` client order history.

## 2026-11-18 — C-08 map-stack decision corrected

- **Status:** Decision record; implementation followed in this session.
- **Decision:** Replace the obsolete Google Maps proposal with native MapLibre Android
  SDK `13.7.1`, OpenFreeMap's Liberty style backed by OpenStreetMap, and asynchronous
  Android `Geocoder`. No Google Maps SDK, Google Cloud billing, API key, paid geocoder,
  or Edge Function is part of the MVP.
- **Constraints:** Keep visible attribution, follow OpenFreeMap's interactive-use policy,
  allow manual address entry when Geocoder has no result, and use existing
  `addresses_insert_own` RLS.
- **Files:** `docs/ai/CURRENT_TASK.md`, `docs/ai/DECISIONS.md`,
  `docs/ai/PROJECT_STATE.md`.
- **Verification:** OpenFreeMap Quick Start and Terms were reviewed; `git diff --check`
  passed. Implementation followed in the same session.

## 2026-11-18 — C-08 implementation

- **Status:** Implemented and build-verified; physical-device verification pending.
- **Changes:** Added MapLibre Native Android `13.7.1`, OpenFreeMap Liberty map
  rendering with lifecycle-managed `MapView`, camera-idle coordinate selection,
  debounced asynchronous Android Geocoder lookup, editable address fallback, address
  persistence through Supabase RLS, and authenticated Cart navigation.
- **Verification:** `:app:assembleDebug`, `:app-delivery:assembleDebug`,
  `:app:compileDebugUnitTestKotlin`, and `git diff --check` passed. No device test was
  performed.

## 2026-11-18 — C-08 MapLibre initialization fix

- **Root cause:** `MapView` was created before MapLibre had been initialized, causing
  `MapLibreConfigurationException` during the Commander → Address flow.
- **Fix:** Added `TawsilFoodApplication.onCreate()` with one
  `MapLibre.getInstance(this)` call and registered it in the Client manifest.
- **Verification:** `:app:assembleDebug`, `:app-delivery:assembleDebug`, and
  `git diff --check` passed. Physical-device retest remains pending.

## 2026-11-18 — C-08 location, theme, and cart persistence fixes

- **Status:** Implemented and build-verified; physical-device retest pending.
- **Changes:** Added Android fine/coarse location permissions, native
  `LocationManager` current-location retrieval, permission/GPS/failure handling, a
  Material 3 “Ma position” control, map-field theme consistency, and synchronous
  SharedPreferences cart persistence through `CartStorage`.
- **Constraints:** C-08 remains pending another project-owner physical-device test.

## 2026-11-18 — C-08 handoff

- **Status:** Ready for project-owner verification; not complete.
- **Owner report:** The MapLibre initialization crash was fixed and the map became
  visible. The owner then identified current-location, theme-consistency, and cart
  persistence gaps; the corresponding source fixes are now implemented.
- **Verification:** `:app:assembleDebug`, `:app-delivery:assembleDebug`,
  `:app:compileDebugUnitTestKotlin`, and `git diff --check` passed. No AI-run device
  test was performed.
- **Next:** Owner retests location permissions/recentering, light/dark UI, cart
  persistence, guest/authenticated navigation, and address saving before C-08 closure.

## 2026-11-17 — C-07 Android Client registration implemented

- **Status:** Implemented and Android debug-build verified; runtime verification remains
  pending.
- **Changes:** Added French registration fields and validation, Supabase Auth signup
  metadata, a restricted client-profile trigger, and registration navigation preserving
  the app-scoped cart.
- **Files:** `apps/android/core/auth/.../AuthFlow.kt`,
  `apps/android/core/auth/.../SupabaseAuthRepository.kt`,
  `apps/android/app/.../ClientApp.kt`,
  `supabase/migrations/20261117210000_create_client_signup_profile.sql`.
- **Verification:** Android compile tasks, `:app:assembleDebug`, and `git diff --check`
  passed. No device or remote Supabase runtime verification was performed.

## 2026-11-17 — C-07 registration corrections

- Added migration backfill for existing explicitly marked client Auth users.
- Added strong-password requirements and visible password-strength checks.
- Split registration into two steps and added elevated auth-screen presentation.
- Added configurable Supabase email-verification redirect URL.
- Made the redirect optional so an unconfigured or non-allowlisted URL cannot break
  Supabase Auth requests.
- **Remaining operational step:** apply the migration and allow the redirect URL in
  Supabase Auth URL configuration.

## 2026-11-17 — C-06 implemented (Android Client sign-in handoff)

- **Status:** Implemented, Android debug build verified, and owner-reported working.
- **Changes:**
  - Added email-format and password validation to the shared `AuthFlow`.
  - Added an optional successful-authentication callback to `AuthFlow`.
  - Updated `ClientApp` to create a `ClientSession.Client` and return to the originating
    Home or Cart destination after successful `CLIENT` sign-in.
  - Preserved the app-scoped in-memory cart and existing role/status blocking behavior.
  - Replaced raw authentication and HTTP exception text with concise French messages.
- **Files:** `apps/android/core/auth/.../AuthFlow.kt`,
  `apps/android/app/.../ClientApp.kt`.
- **Verification:** `cd apps/android && ./gradlew :app:assembleDebug` → BUILD SUCCESSFUL;
  `git diff --check` → PASS. No device/emulator or Supabase runtime verification performed.
- **Remaining work:** C-07 registration.

## 2026-11-17 — C-06 handoff closed

- **Status:** C-06 complete from the project-owner verification basis.
- **Completed:** Updated project state and acceptance criteria, recorded the C-06
  authentication handoff decision, and reconciled runtime verification as
  owner-reported rather than AI-device-tested.
- **Files:** `docs/ai/PROJECT_STATE.md`, `docs/ai/CURRENT_TASK.md`,
  `docs/ai/DECISIONS.md`, `docs/ai/CHANGELOG.md`.
- **Verification:** Android `:app:assembleDebug` BUILD SUCCESSFUL; `git diff --check` PASS.
- **Next task:** C-07 Android Client registration.

## 2026-11-17 — Persistent AI memory system setup

- **Status:** In progress
- **Objective:** Establish a three-layer persistent memory system for OpenCode.
- **Completed:**
  - Created `AGENTS.md`.
  - Created `docs/ai/PROJECT_STATE.md`.
  - Created `docs/ai/ARCHITECTURE.md`.
  - Created `docs/ai/CURRENT_TASK.md`.
  - Created `docs/ai/DECISIONS.md`.
  - Created `docs/ai/CHANGELOG.md`.
  - Inspected the Day 6 roadmap section and relevant Git status.
- **Pending:**
  - Reconcile and revise the memory documents.
  - Define selective context-loading rules.
  - Validate the instructions with OpenCode.
- **Important repository state:**
  - Two tracked Android files were modified.
  - Three Android Kotlin files were untracked.
  - These changes were unreviewed at the time.
  - **Correction (recorded later the same day):** those five files are no longer present in the working tree and were never committed. The project owner confirmed the work was intentionally discarded (see ADR-006).
- **Verification:** File creation and documentation inspection confirmed. The memory system was not validated in that session.

---

## 2026-11-17 — Memory system reconciled and validated; C-02 baselined

- **Status:** Memory system validated (single session). C-02 not started.
- **Changes:**
  - Reconciled `PROJECT_STATE.md` with actual Git state and removed the false "git status is clean" claim.
  - Rewrote `CURRENT_TASK.md` for C-02 (Android Client home: active restaurants + search), with verified starting state, scope, constraints, and roadmap-derived acceptance criteria.
  - Recorded the verified Client app flow and the public `restaurants_select_public` policy in `ARCHITECTURE.md`.
  - Added ADR-005 (three-layer memory with selective loading) and ADR-006 (discard uncommitted C-02 work) to `DECISIONS.md`.
  - Corrected the stale repository-state note in the previous changelog entry.
- **Files:** `docs/ai/*.md` (memory only). No application, migration, or Edge Function code changed.
- **Verification:**
  - Confirmed via `git status` that only `AGENTS.md`, `docs/ai/`, and `docs/source/` are untracked, and tracked files are clean.
  - Confirmed via `git log --all` that the discarded C-02 files were never committed.
  - Cross-checked `ARCHITECTURE.md` version claims against `apps/web/package.json` and `apps/android/gradle/libs.versions.toml`; confirmed 21 migrations, two Edge Functions, and three Android modules.
  - Read `ClientApp.kt` and `HomeScreen.kt` to establish that no catalogue UI or data layer exists.
  - No Android build, web build, or device test was run.
- **Remaining work:** Implement C-02. Open questions are listed in `CURRENT_TASK.md` section 6, including whether the catalogue migrations are applied to the active Supabase project.

---

## 2026-11-17 — C-02 implemented (Android Client public catalogue)

- **Status:** Implemented; build verified. Runtime not verified.
- **Changes:**
  - Extracted the Supabase client into `core/auth/.../SupabaseClientProvider.kt` (internal, single instance).
  - Added `Restaurant` and `RestaurantRepository` (active restaurants only, `is_active = true` as defense in depth).
  - Added `HomeViewModel`: one catalogue load, local filter by name/address, loading/content/failure states.
  - Replaced the placeholder `HomeScreen` with the catalogue UI: search field, restaurant cards, empty and error states, guest/sign-in action.
  - Added `RestaurantFilterTest` for the filter logic. `ClientApp.kt` unchanged.
- **Files:** `apps/android/core/auth/.../{SupabaseClientProvider,Restaurant,RestaurantRepository}.kt`, `apps/android/core/auth/.../SupabaseAuthRepository.kt`, `apps/android/app/.../ui/home/{HomeViewModel,HomeScreen}.kt`, `apps/android/app/src/test/.../RestaurantFilterTest.kt`.
- **Verification:**
  - `./gradlew :app:assembleDebug` → BUILD SUCCESSFUL.
  - `./gradlew :app:compileDebugUnitTestKotlin` → BUILD SUCCESSFUL.
  - `./gradlew :app:testDebugUnitTest` fails to load any test class, including the pre-existing `ExampleUnitTest` (`ClassNotFoundException`); the test-runtime classpath is broken in this environment. Not caused by this change.
  - No emulator or device available; no runtime or Supabase round-trip verification.
- **Remaining work:** Runtime verification on a device/emulator, confirmation that migrations are applied remotely, and separate diagnosis of the unit-test classpath issue. Roadmap checkbox not changed.

---

## 2026-11-17 — C-02 closed after device test; C-03 defined

- **Status:** C-02 complete (owner-reported device test). C-03 not started.
- **Changes:**
  - Closed C-02 in the memory files: implemented, merged, build verified, and reported working by the project owner on a physical Android phone.
  - Corrected `PROJECT_STATE.md` git facts: branch `main`, HEAD `92a9e81`, clean tree; C-02 merged as `d954b6a` (PR #20), memory files via PR #21.
  - Defined C-03 (restaurant detail + public menu) as the active task in `CURRENT_TASK.md`, with source requirements, RLS/schema findings, scope, open questions, and acceptance criteria.
  - Added ADR-009 (project-owner device testing counts as runtime verification).
  - Recorded the known C-02 deviations from the screen specification: initial-letter avatars instead of logos; no cart/profile entries on Home.
- **Files:** `docs/ai/PROJECT_STATE.md`, `docs/ai/CURRENT_TASK.md`, `docs/ai/DECISIONS.md`, `docs/ai/CHANGELOG.md`. No application, migration, or Edge Function code changed.
- **Verification:**
  - Owner report: C-02 public catalogue and search work on a physical Android phone. Not independently reproduced.
  - `./gradlew :app:assembleDebug` → BUILD SUCCESSFUL on `main` at `92a9e81`.
  - `git status` clean; `git log` confirms the C-02 merge.
  - No C-03 code or runtime check performed.
- **Remaining work:**
  - Tick `C-02` in the roadmap checklist (project-owner action).
  - Diagnose the unit-test runtime classpath failure (blocks all JVM tests).
  - C-03 open questions: image library, navigation approach, unavailable-dish behaviour, remote migration/data status, and the "Ajouter" entry point scope.

---

## 2026-11-17 — C-03 implemented and verified on device

- **Status:** C-03 complete per the project owner's device test. Branch pushed, not merged into `main`. C-04 not started.
- **Changes:**
  - Added `Category`/`MenuItem` models and `RestaurantRepository.loadMenu` (categories, dishes by category, grouped by name; empty categories dropped). `listActiveRestaurants()` now also selects `logo_url`/`cover_url`.
  - Added the restaurant detail screen and ViewModel: cover, logo, name, address, description, menu by category, dish cards, unavailable badge, loading/empty/error/retry, system back.
  - Added manual `Detail(restaurant)` navigation; home cards open it and preserve the session/search.
  - Added Coil `3.3.0` (ADR-010) for cover, logo, and dish images.
  - Post-test refinements requested by the owner: collapsing cover header (back/logo/name bar), back-button background fading out when collapsed, compact "Indisponible" badge moved above the price row, explicit theme colors so text stays visible in dark mode.
  - Provided (in session, not committed) idempotent demo seed SQL for a restaurant, categories, dishes, and one unavailable dish.
- **Files:** `apps/android/core/auth/.../{Category,MenuItem}.kt`, `RestaurantRepository.kt`, `apps/android/app/.../ui/restaurant/{RestaurantDetailScreen,RestaurantDetailViewModel}.kt`, `ClientApp.kt`, `ui/home/HomeScreen.kt`, `app/build.gradle.kts`, `gradle/libs.versions.toml`.
- **Verification:**
  - `./gradlew :app:assembleDebug` → BUILD SUCCESSFUL after the initial implementation and after the UI refinements.
  - `./gradlew :app:compileDebugUnitTestKotlin` → BUILD SUCCESSFUL (earlier in the session).
  - Owner report: detail screen, menu, collapsing header, badge, and dark-theme fixes work on a physical Android phone. Not independently reproduced.
  - No JVM test executed (`testDebugUnitTest` remains broken), no automated UI test, no AI-run device check.
  - Git: `feature/client-restaurant-detail` committed as `5f6893d` and pushed; `main` unchanged.
- **Remaining work:**
  - Tick `C-02` and `C-03` in the roadmap checklist (project-owner action).
  - Diagnose the unit-test runtime classpath failure.
  - Apply the same dark-theme color fix to `HomeScreen.kt` empty/error headings.
  - Merge the feature branch and the docs branch.
  - C-04 open questions: cart persistence, multi-restaurant cart scope, unavailable-dish sheet behavior, quantity limit.

---

## 2026-11-17 — C-04 dish sheet and local cart implemented

- **Status:** Implemented; Android debug build verified. Runtime pending owner/device verification.
- **Changes:** Added the app-scoped in-memory multi-restaurant cart, dish modal sheet,
  quantity controls, computed total, and guest-compatible add action. Unavailable dishes
  remain visible but cannot be added.
- **Files:** `apps/android/app/.../ClientApp.kt`,
  `apps/android/app/.../ui/cart/ClientCart.kt`,
  `apps/android/app/.../ui/restaurant/RestaurantDetailScreen.kt`, and related AI memory files.
- **Verification:** `./gradlew :app:compileDebugKotlin`, `./gradlew :app:assembleDebug`,
  and `git diff --check` passed. No device/emulator test was run.
- **Remaining work:** Owner runtime verification; C-05 cart screen remains out of scope.

## 2026-11-17 — C-04 runtime verification and C-05 handoff

- **Status:** C-04 verified by the project owner; C-05 promoted as the next task.
- **Changes:** Recorded the owner’s physical-device verification of the dish sheet,
  quantity selection, add-to-cart behavior, and unavailable-dish handling. Defined C-05
  acceptance criteria for the cart entry point, restaurant grouping, quantity editing,
  totals, and authenticated order entry.
- **Verification:** Owner reported the C-04 flow working on an Android phone. Earlier
  `:app:assembleDebug` and `git diff --check` results remain recorded above.
- **Remaining work:** Implement C-05; no cart screen or cart entry point exists yet.

## 2026-11-17 — C-05 cart screen implemented

- **Status:** Implemented; debug build and test-source compilation verified. Owner runtime
  verification completed for the C-05 flow and final UI.
- **Changes:** Added the Cart destination and Home cart entry point, grouped restaurant
  sections, quantity controls, removal, per-restaurant subtotals/delivery fees/totals,
  overall total, and guest sign-in routing for "Commander".
- **Files:** `apps/android/app/.../ui/cart/CartScreen.kt`,
  `apps/android/app/.../ui/cart/ClientCart.kt`,
  `apps/android/app/.../ClientApp.kt`,
  `apps/android/app/.../ui/home/HomeScreen.kt`, and
  `apps/android/app/src/test/.../ui/cart/ClientCartTest.kt`.
- **Verification:** `:app:compileDebugKotlin`, `:app:compileDebugUnitTestKotlin`,
  `:app:assembleDebug`, and `git diff --check` passed.
  `:app:testDebugUnitTest` failed before test execution under the existing test-process
  classpath problem.
- **Remaining work:** Separate diagnosis of unit-test
  execution. C-06/C-07 and C-09 order checkout remain out of scope.

## 2026-11-17 — C-05 cart and header UI enhancements

- **Status:** Implemented; Android debug build verified.
- **Changes:** Stabilized the Home header layout, added a cart icon with a green item-count
  badge, and restyled the Cart screen header and surfaces for clearer back navigation,
  grouped sections, and footer emphasis.
- **Files:** `apps/android/app/.../ui/home/HomeScreen.kt` and
  `apps/android/app/.../ui/cart/CartScreen.kt`.
- **Verification:** `./gradlew :app:compileDebugKotlin` and
  `./gradlew :app:assembleDebug` passed.
- **Remaining work:** Separate unit-test
  runtime diagnosis.

## 2026-11-17 — C-05 owner verification and C-06 handoff

- **Status:** C-05 complete; C-06 sign-in promoted as the next task.
- **Changes:** Recorded owner verification of the complete C-05 cart flow and final
  Home/Cart UI refinements. Updated project state, architecture, current task, and
  handoff acceptance criteria for C-06.
- **Files:** `docs/ai/PROJECT_STATE.md`, `docs/ai/CURRENT_TASK.md`,
  `docs/ai/ARCHITECTURE.md`, and `docs/ai/CHANGELOG.md`.
- **Verification:** C-05 owner device report, debug build, test-source compilation,
  and `git diff --check` results remain recorded. Unit-test execution remains blocked
  by the pre-existing test-process issue.
- **Remaining work:** Implement C-06 sign-in, preserve the cart across authentication,
  verify it on a device, then continue with C-07 registration.

## 2026-11-18 — C-07 registration hardening and e-mail confirmation deep link

- **Status:** Implemented; debug build and test-source compilation verified.
- **Changes:** Made registration scrollable/IME-safe and gated the session update
  behind `determineAuthAccess`. Added a 900 ms minimum branded splash and awaited
  Supabase Auth initialization before restoring a session. Added show/hide password
  toggles, shared French sign-out confirmation, duplicate-phone pre-check (RPC) plus a
  database unique index, neutral duplicate-e-mail messaging, and a full
  `tawsilfood://auth/confirm` implicit-flow deep link (manifest, single-task delivery,
  session import, access check, Home restoration, French verification screen).
- **Files:** `apps/android/core/auth/.../AuthFlow.kt`,
  `SupabaseAuthRepository.kt`, `SupabaseClientProvider.kt`, `AuthAccess.kt`,
  `AuthDeepLink.kt`, `SignOutDialog.kt`, `core/auth/src/main/res/drawable/*`,
  `app/.../MainActivity.kt`, `ClientApp.kt`, `ui/auth/EmailVerification*`,
  `ui/home/HomeScreen.kt`, `ui/splash/SplashViewModel.kt`,
  `app/src/main/AndroidManifest.xml`, `supabase/config.toml`,
  `supabase/migrations/20261118120000_client_signup_phone_guard.sql`,
  `apps/android/README.md`, and `docs/ai/*`.
- **Verification:** `:app:assembleDebug`, `:app:compileDebugUnitTestKotlin`, and
  `:app-delivery:assembleDebug` succeeded with a JDK that provides `jlink`;
  `git diff --check` passed. No device/emulator run by the AI.
- **Remaining work:** None for C-07. Owner actions and the device verification that
  closed it are recorded in `docs/ai/CURRENT_TASK.md` §9.1–§9.2.

## 2026-11-18 — C-07 closed: owner-verified on a physical Android phone

- **Status:** Verified on device by the project owner; committed and pushed on
  `feature/client-registration`. `main` was not updated.
- **Completed:** The owner resolved duplicate phone numbers, applied both C-07
  migrations, allowlisted the `tawsilfood://auth/confirm` redirect in Supabase Auth, and
  confirmed the full flow on a physical Android phone: splash, sign-in, password toggles, sign-out confirmation, registration
  validation, duplicate phone/e-mail handling, successful registration, the confirmation
  e-mail opening the app on the verification screen, one `CLIENT`/`ACTIVE` profile,
  session restoration after relaunch, and the guest cart preserved.
- **Verification basis:** project-owner device report. No AI session ran the app, and
  the remote Supabase configuration was not independently inspected.
- **Files (implementation, committed here):** `apps/android/core/auth/.../AuthFlow.kt`,
  `AuthDeepLink.kt`, `AuthAccess.kt`, `SignOutDialog.kt`,
  `SupabaseAuthRepository.kt`, `SupabaseClientProvider.kt`,
  `core/auth/src/main/res/drawable/ic_visibility*.xml`, `core/auth/build.gradle.kts`,
  `app/.../MainActivity.kt`, `ClientApp.kt`, `ui/auth/EmailVerificationViewModel.kt`,
  `ui/auth/EmailVerificationScreen.kt`, `ui/home/HomeScreen.kt`,
  `ui/splash/SplashViewModel.kt`, `app/src/main/AndroidManifest.xml`,
  `supabase/config.toml`, `supabase/migrations/20261118120000_client_signup_phone_guard.sql`,
  `apps/android/README.md`, `docs/ai/*`.
- **Next:** C-08 delivery address picker on a map using the confirmed MapLibre +
  OpenFreeMap/OpenStreetMap + Android Geocoder stack. See `docs/ai/CURRENT_TASK.md` §9.3.

## Entry template

### YYYY-MM-DD — Short description

- **Status:** In progress / Implemented / Tested / Verified
- **Changes:** What changed?
- **Files:** Relevant paths.
- **Verification:** Commands, tests, or checks actually performed.
- **Remaining work:** Known incomplete items or blockers.

## 2026-11-20 — L-02 Android Delivery sign-in (`Connexion`)

- **Status:** Implemented in source, build-verified, and owner device-verified on a physical
  Android phone.
- **Implemented:**
  - Extended shared `AuthFlow` with optional `onPending`/`onSuspended` callbacks.
  - Wired `DeliveryRoute.Login` to `AuthFlow` with `expectedRole = "DELIVERY"`, routing
    ACTIVE → Home, PENDING → PendingApproval, SUSPENDED → Suspended.
  - Added a `DeliveryRoute.Registration` placeholder route for the registration link.
- **Files:** `apps/android/core/auth/.../AuthFlow.kt`,
  `apps/android/app-delivery/.../DeliveryApp.kt`.
- **Verification:** `:app-delivery:assembleDebug` and `:app:assembleDebug` succeeded;
  `git diff --check` passed. Owner device-tested PENDING, ACTIVE, and SUSPENDED flows on a
  physical Android phone on 2026-11-20.
- **Remaining:** L-03 registration not implemented; `:app:testDebugUnitTest` still broken.

## 2026-11-20 — L-03 Android Delivery registration (`Inscription`)

- **Status:** Implemented in source, build-verified, and owner device-verified on a physical
  Android phone.
- **Implemented:**
  - `signUp` now accepts an optional `signupRole` (default `CLIENT`).
  - `RegistrationFlow` passes `expectedRole` as the signup role.
  - `DeliveryRoute.Registration` renders `RegistrationFlow` with `expectedRole = "DELIVERY"`.
  - Added migration `20261120120000_delivery_signup_profile.sql` creating `DELIVERY`/`PENDING`
    profiles for delivery signups (clients remain `ACTIVE`).
- **Files:** `apps/android/core/auth/.../{SupabaseAuthRepository,AuthFlow}.kt`,
  `apps/android/app-delivery/.../DeliveryApp.kt`,
  `supabase/migrations/20261120120000_delivery_signup_profile.sql`.
- **Verification:** `:app-delivery:assembleDebug` and `:app:assembleDebug` succeeded;
  `git diff --check` passed. Owner device-verified registration and PENDING routing on a
  physical Android phone on 2026-11-20.
- **Remaining:** L-04 holding screens not implemented; `:app:testDebugUnitTest` still broken.

## 2026-11-20 — L-04 Android Delivery holding screens and banned-account handling

- **Status:** Implemented in source, build-verified, and owner device-verified on a physical
  Android phone.
- **Implemented:**
  - Added `PendingApprovalScreen` and `SuspendedScreen` with account identity/status and sign-out.
  - Added `DeliveryAccountViewModel` for sign-out.
  - Wired `PendingApproval`/`Suspended` routes to the new screens.
  - Added `isAuthBanned()` and `onBanned` handling so banned (suspended) accounts reach the
    suspended screen from both sign-in and splash verification.
  - `DeliverySplashDestination.Suspended` now accepts a nullable profile.
- **Files:** `apps/android/app-delivery/.../ui/holding/{DeliveryAccountViewModel,DeliveryHoldingScreens}.kt`,
  `apps/android/app-delivery/.../DeliveryApp.kt`,
  `apps/android/app-delivery/.../ui/splash/DeliverySplashViewModel.kt`,
  `apps/android/core/auth/.../{AuthAccess,AuthFlow}.kt`.
- **Verification:** `:app-delivery:assembleDebug` and `:app:assembleDebug` succeeded;
  `git diff --check` passed. Owner device-verified PENDING, SUSPENDED, sign-out, and banned-account
  flows on a physical Android phone on 2026-11-20.
- **Remaining:** L-05 delivery home not implemented; `:app:testDebugUnitTest` still broken.

## 2026-11-20 — L-05 Android Delivery available orders (`Commandes disponibles`)

- **Status:** Implemented in source, build-verified, and owner device-verified on a physical
  Android phone.
- **Implemented:**
  - Added `AvailableOrder` and `OrderRepository.listAvailableForDelivery()` reading
    `AVAILABLE_FOR_DELIVERY` orders through existing RLS.
  - Added `DeliveryHomeViewModel` and `DeliveryHomeScreen` with loading, empty, and error/retry
    states and sign-out.
  - Wired the `Home` route to the new screen.
- **Files:** `apps/android/core/auth/.../{Order,OrderRepository}.kt`,
  `apps/android/app-delivery/.../ui/home/{DeliveryHomeViewModel,DeliveryHomeScreen}.kt`,
  `apps/android/app-delivery/.../DeliveryApp.kt`.
- **Verification:** `:app-delivery:assembleDebug` and `:app:assembleDebug` succeeded;
  `git diff --check` passed. Owner verified the list against the database and device on
  2026-11-20.
- **Remaining:** L-06 order detail not implemented; `:app:testDebugUnitTest` still broken.

## 2026-11-20 — L-06 Android Delivery available-order detail and acceptance

- **Status:** Implemented in source, build-verified, and owner device-verified on a physical
  Android phone.
- **Implemented:**
  - Added `accept_delivery` migration (atomic `AVAILABLE_FOR_DELIVERY → ASSIGNED`).
  - Added `AvailableOrderDetail`, `AcceptedDelivery`, and typed delivery failures.
  - Added `OrderRepository.getAvailableDetail()` and `acceptDelivery()`.
  - Added `DeliveryOrderDetailViewModel` and `DeliveryOrderDetailScreen`; home cards open the
    detail with an "Accepter" action.
  - Added `order_detail/{orderId}` navigation and home refresh after acceptance.
- **Files:** `supabase/migrations/20261120130000_create_accept_delivery.sql`,
  `apps/android/core/auth/.../{Order,OrderRepository}.kt`,
  `apps/android/app-delivery/.../ui/orders/{DeliveryOrderDetailViewModel,DeliveryOrderDetailScreen}.kt`,
  `apps/android/app-delivery/.../ui/home/DeliveryHomeScreen.kt`,
  `apps/android/app-delivery/.../DeliveryApp.kt`.
- **Verification:** `:app-delivery:assembleDebug` and `:app:assembleDebug` succeeded;
  `git diff --check` passed. Owner device-verified detail and acceptance on a physical Android
  phone on 2026-11-20.
- **Remaining:** L-07 Mes livraisons not implemented; `:app:testDebugUnitTest` still broken.

## 2026-11-20 — L-07 Android Delivery my deliveries (`Mes livraisons`)

- **Status:** Implemented in source, build-verified, and owner device-verified on a physical
  Android phone.
- **Implemented:**
  - Added `AssignedOrder` and `OrderRepository.listAssignedToDelivery()` (RLS-scoped).
  - Added `MyDeliveriesViewModel` and `MyDeliveriesScreen` with loading, empty, and error/retry
    states.
  - Added a "Mes livraisons" action to the delivery home and a `my_deliveries` route.
- **Files:** `apps/android/core/auth/.../{Order,OrderRepository}.kt`,
  `apps/android/app-delivery/.../ui/orders/{MyDeliveriesViewModel,MyDeliveriesScreen}.kt`,
  `apps/android/app-delivery/.../ui/home/DeliveryHomeScreen.kt`,
  `apps/android/app-delivery/.../DeliveryApp.kt`.
- **Verification:** `:app-delivery:assembleDebug` and `:app:assembleDebug` succeeded;
  `git diff --check` passed. Owner device-verified on a physical Android phone on 2026-11-20.
- **Remaining:** L-08 active delivery not implemented; `:app:testDebugUnitTest` still broken.

## 2026-11-20 — L-08 Android Delivery active delivery (`Livraison en cours`)

- **Status:** Implemented in source, build-verified, and owner device-verified on a physical
  Android phone.
- **Implemented:**
  - Added `update_delivery_status` and `update_driver_location` migration.
  - Added active-delivery models and repository reads/actions.
  - Added `ActiveDeliveryViewModel` and `ActiveDeliveryScreen` with MapLibre map, address, client
    info, status buttons, location permission, and periodic GPS sharing.
  - Added `active_delivery/{orderId}` navigation from "Mes livraisons".
  - Added MapLibre to `:app-delivery` and location permissions.
- **Files:** `supabase/migrations/20261120140000_create_delivery_status_and_location.sql`,
  `apps/android/core/auth/.../{Order,OrderRepository}.kt`,
  `apps/android/app-delivery/.../ui/active/{ActiveDeliveryViewModel,ActiveDeliveryScreen}.kt`,
  `apps/android/app-delivery/build.gradle.kts`, `MainActivity.kt`, `AndroidManifest.xml`,
  `apps/android/app-delivery/.../DeliveryApp.kt`.
- **Verification:** `:app-delivery:assembleDebug` and `:app:assembleDebug` succeeded;
  `git diff --check` passed. Owner device-verified on a physical Android phone on 2026-11-20.
- **Remaining:** L-09 profile not implemented; `:app:testDebugUnitTest` still broken.

## 2026-11-21 — L-09 Android Delivery profile (`Profil`)

- **Status:** Implemented in source, build-verified, and owner device-verified on a physical
  Android phone.
- **Implemented:**
  - Added `DeliveryProfileViewModel` (load, save, sign-out).
  - Added `DeliveryProfileScreen` with editable identity fields, read-only e-mail, save, and
    sign-out confirmation.
  - Added a "Profil" action to the delivery home and a `profile` route.
- **Files:** `apps/android/app-delivery/.../ui/profile/{DeliveryProfileViewModel,DeliveryProfileScreen}.kt`,
  `apps/android/app-delivery/.../ui/home/DeliveryHomeScreen.kt`,
  `apps/android/app-delivery/.../DeliveryApp.kt`.
- **Verification:** `:app-delivery:assembleDebug` and `:app:assembleDebug` succeeded;
  `git diff --check` passed. Owner device-verified on a physical Android phone on 2026-11-21.
- **Remaining:** Day 9 C-11 client tracking (map, Realtime, driver position) not implemented;
  `:app:testDebugUnitTest` still broken.

## 2026-11-21 — C-11 client tracking completion (map, polling, driver position)

- **Status:** Implemented in source, build-verified, and owner device-verified on a physical
  Android phone.
- **Implemented:**
  - Extended `OrderDetail`/`OrderAddressDetail` with driver and address coordinates.
  - `getDetail()` now reads driver location and address coordinates.
  - Added a 15 s silent poll in `OrderDetailViewModel` while `ASSIGNED`/`PICKED_UP`.
  - Added a live MapLibre tracking section to the client order detail.
- **Files:** `apps/android/core/auth/.../{Order,OrderRepository}.kt`,
  `apps/android/app/.../ui/orders/{OrderDetailViewModel,OrderDetailScreen}.kt`.
- **Verification:** `:app:assembleDebug` and `:app-delivery:assembleDebug` succeeded;
  `git diff --check` passed. Owner device-verified on a physical Android phone on 2026-11-21.
- **Remaining:** Day 10 FCM push notifications and Realtime integration not implemented;
  `:app:testDebugUnitTest` still broken.

## 2026-11-21 — Day 10 FCM push notifications + four-app integration

- **Status:** Implemented in source, build-verified, and owner device-verified on physical
  Android phones.
- **Implemented:** Vault-backed `pg_net` order webhook, `notify-order-status` Edge Function with
  FCM HTTP v1, Android FCM registration/sign-out handling, Realtime subscriptions with polling
  fallback, and notification tap navigation in both apps.
- **Files:** `supabase/migrations/20261121120000_create_order_notification_webhook.sql`,
  `supabase/functions/notify-order-status/*`,
  `apps/android/core/auth/.../{SupabaseAuthRepository,OrderRealtimeRepository}.kt`,
  `apps/android/app/.../{TawsilFoodMessagingService,ClientApp,OrderDetailViewModel}.kt`,
  `apps/android/app-delivery/.../{DeliveryMessagingService,DeliveryApp}.kt`.
- **Verification:** `:app:assembleDebug` and `:app-delivery:assembleDebug` succeeded;
  `git diff --check` passed. Owner device-verified on physical Android phones on 2026-11-21.
- **Remaining:** `:app:testDebugUnitTest` still broken; roadmap checklist ticks remain.

## 2026-11-22 — Shared splash screen extracted to `:core:auth`

- **Status:** Implemented in source and build-verified; owner device check pending.
- **Implemented:** New `TawsilSplashScreen` in `:core:auth` owns the branded hero, loading
  state, message card, and version footer. The Client and Delivery splash screens are now thin
  state→UI maps. Message cards regained their specific headings ("Configuration Supabase
  requise", "Vérification impossible", "Accès non autorisé"). Package-version lookup happens
  once in the shared composable (API 33+ `PackageInfoFlags`, deprecated overload below).
  Delivery branding is an explicit `logoRes` parameter (`delivery_brand_logo`) instead of
  shadowing the library's `brand_logo`.
- **Splash timing:** both splash view models now hold the branded screen for a minimum of
  3 seconds and apply the hold to every outcome, so the session/status check always completes
  before navigation. A failed check shows the French retry card and never navigates.
- **Brand visibility:** the splash hero shows only the logo (220dp) plus the tagline — the
  duplicate application-title text was removed because the artwork contains the wordmark;
  message-card logos are 120dp.
- **Files:** `apps/android/core/auth/.../SharedSplashScreen.kt`,
  `apps/android/app/.../ui/splash/SplashScreen.kt`,
  `apps/android/app-delivery/.../ui/splash/DeliverySplashScreen.kt`,
  `apps/android/app-delivery/src/main/res/drawable/delivery_brand_logo.xml` (renamed).
  Removed the unreferenced `logo.xml` files and the duplicate Client `brand_logo.xml`.
- **Verification:** `:app:assembleDebug`, `:app-delivery:assembleDebug`,
  `:app:mergeDebugResources`, and `:app-delivery:mergeDebugResources` succeeded with the
  documented full-JDK workaround; `git diff --check` passed. No device check by an AI session.
- **Remaining:** owner device check of both splash flows (guest/signed-in/blocked/
  configuration-missing, delivery ACTIVE/PENDING/SUSPENDED/wrong role), light/dark readability,
  and confirmation that the delivery logo is the intended courier artwork.

## 2026-11-22 — Shared splash screen

- **Status:** Implemented in source, build-verified, and owner device-verified.
- **Implemented:** Shared `TawsilSplashScreen` in `:core:auth` (brand logo + app version) and
  migration of both apps' splash screens to it.
- **Files:** `apps/android/core/auth/.../SharedSplashScreen.kt`,
  `apps/android/core/auth/src/main/res/drawable/brand_logo.xml`,
  `apps/android/app/.../ui/splash/SplashScreen.kt`,
  `apps/android/app-delivery/.../ui/splash/DeliverySplashScreen.kt`.
- **Verification:** `:app:assembleDebug` and `:app-delivery:assembleDebug` succeeded.
- **Remaining:** Roadmap checklist ticks and unit-test runtime repair.

## 2026-11-30 — Full 14-step jury demo rehearsal passed

- **Status:** Owner-verified end to end (all 14 steps) with no blocking errors, after the
  multi-restaurant checkout fix (ADR-028) and the production-grade dataset seed.
- **Scope validated:** admin dashboard, guest catalogue, client multi-restaurant cart →
  address → confirm (2 `CREATED` orders), DB amounts, Restaurant A accept / Restaurant B
  reject with reason, client status + cancel gating, PENDING vs ACTIVE driver, atomic
  assignment + concurrency "commande déjà prise", PICKED_UP → GPS sharing → DELIVERED, and
  admin final reflection.
- **Remaining (non-blocking):** optional restaurant/dish images; `:app:testDebugUnitTest`
  classpath diagnosis (pre-existing). No code changes required by the rehearsal.

## 2026-11-30 — Fix: multi-restaurant checkout blocked by idempotency index

- **Status:** Fixed; migrations applied to local and remote; verified via REST on both.
- **Symptom:** Step 5 checkout failed with the generic "La commande n'a pas pu être confirmée…" because `create_orders` threw an unmapped error.
- **Root cause (two defects from ADR-026):**
  1. `23505` — the partial unique index on `orders.idempotency_key` alone rejected the 2nd restaurant's insert (one order per restaurant shares the per-checkout key), rolling back the whole transaction. Single-restaurant carts were unaffected, which masked it.
  2. `42702` — the idempotency replay `RETURN QUERY` selected `restaurant_id` unqualified, ambiguous with the output column.
- **Fix (migrations `20261130120000`, `20261130130000`):** widened the unique index to `(idempotency_key, restaurant_id)` (still partial) and qualified the replay columns with a table alias. Idempotency preserved (replay returns existing orders, no duplicates).
- **Files:** `supabase/migrations/20261130120000_fix_idempotency_index_multi_restaurant.sql`, `supabase/migrations/20261130130000_fix_create_orders_idempotency_replay.sql`, `docs/ai/DECISIONS.md` (ADR-028), `docs/ai/PROJECT_STATE.md`.
- **Verification:** local + remote `create_orders` with two restaurants → 2 `CREATED` orders, HTTP 200; replay with same key → same orders, HTTP 200. Datasets reseeded clean afterwards (9 DELIVERED / 2 REJECTED / 1 CANCELLED, no leftover test orders).
- **Remaining:** none for this fix. Run the full 14-step demo to validate end to end.

## 2026-11-30 — Production-grade demo dataset seeded (local + remote)

- **Status:** Done and verified on local and remote (data integrity + logins). Owner-approved.
- **Tooling:** Added `apps/web/scripts/seed-demo.mjs` — an idempotent, service-role seeder
  that wipes the existing dataset (FK-safe order) and recreates a realistic set. Flags:
  `--dry-run`, `--no-wipe`. Works identically local/remote via `SUPABASE_URL` +
  `SUPABASE_SERVICE_ROLE_KEY`.
- **Dataset (production feel, not dev fixtures):** 1 ADMIN (`s.gharbi@tawsilfood.tn`),
  4 RESTAURANT_OWNERs, 5 CLIENTs, 2 ACTIVE + 1 PENDING DELIVERY (realistic Tunisian names,
  `@gmail.com` addresses, `+216` phones). 4 active restaurants across Grand Tunis
  (Dar Fatma, La Table de Carthage, Trattoria Roma, Pâtisserie Nour) with 12 categories /
  30 menu items in DT (one item marked unavailable). 6 client addresses. 12 historical
  orders (9 DELIVERED, 2 REJECTED with reasons, 1 CANCELLED) with amounts computed exactly
  like `create_orders`. No CREATED/AVAILABLE/ASSIGNED orders, so the live jury scenario
  starts clean. All accounts password `Demo@12345`.
- **Verification:**
  - Migrations: `supabase migration list --remote` shows all 32 local = remote, including
    idempotency `20261128120000`/`20261128130000`.
  - Local + remote integrity: `badTotal=0`, `badProfit=0`, `rejectedNoReason=0`; role
    counts correct.
  - Logins: ADMIN/owner/client/active-driver/pending-driver all HTTP 200 on local and remote.
- **Note:** remote wipe replaced the previous 5 remote auth users (the old messy set).
  Restaurant/menu images are left null (owners can upload via the Restaurant web app);
  no image files were seeded.
- **Remaining:** none for the dataset. Optional: add restaurant/dish images; final jury
  rehearsal; `:app:testDebugUnitTest` classpath diagnosis (pre-existing).

## 2026-11-30 — Documentation accuracy pass (assessment preparation track)

- **Status:** Documentation only. No application, migration, or Edge Function code changed.
- **Context:** Implements step 4 of the project assessment report handoff
  (`.kilo/plans/1796061908400-project-assessment-report.md`): align memory docs with the
  merged repository state before the presentation.
- **Verified repository state:** branch `main`, clean tree (only untracked `.kilo/`), HEAD at
  PR #52 (`6557e54`). The 2026-11-28 hardening is merged: idempotency migrations
  `20261128120000`/`20261128130000` (PR #49, `9f7f7a8`), resend-email + restaurant logos
  (PR #51/#52). Shared splash on `main`.
- **Roadmap checklist:** C-01, C-06, C-07 were already ticked `[x]` in
  `DEVELOPMENT_ROADMAP.md` (lines 1336/1341/1342); the report's "unchecked" claim was stale.
  No change required.
- **Files:** `docs/ai/PROJECT_STATE.md` (§5 Git Situation rewritten to show merged hardening;
  §8 Current AI mission refreshed to the preparation track), `docs/ai/CHANGELOG.md`.
- **Remaining (owner actions, not AI-verified):** confirm remote Supabase migration state
  (incl. idempotency); prepare demo dataset + one full jury rehearsal; optional
  `:app:testDebugUnitTest` classpath diagnosis. No new features/refactors before the defence.

## 2026-11-28 — Post-Day-10 hardening (dark theme, idempotency, resend email, restaurant logos)

- **Status:** Implemented in source, build-verified; not device-verified by an AI session. User reported dark-theme headings verified on a physical Android phone.
- **Implemented:**
  - Fixed dark-theme headings in `HomeScreen.kt`: empty-catalogue and error headings now use `color = MaterialTheme.colorScheme.onSurface` so they are readable on dark backgrounds (carry-over from C-03).
  - Added an optional `p_idempotency_key text` parameter to `create_orders` via two new migrations (column + partial unique index; RPC replacement with existing-order lookup on replay). Client generates `UUID.randomUUID()` per checkout attempt.
  - Added resend-confirmation-email UI: `SupabaseAuthRepository.resendConfirmation(email)` re-invokes `signUpWith`; `AuthFlow` sign-in screen and `RegistrationFlow` awaiting-confirmation state show a "Renvoyer l'e-mail de confirmation" button. Both are gated on `CLIENT` role (Delivery accounts are admin-activated).
  - Home restaurant cards now render `logo_url` via Coil `AsyncImage` (`clip(CircleShape)`, `ContentScale.Crop`), falling back to the initial-letter avatar when `logo_url` is null/blank. Resolves the C-02 deviation noted in ADR-008.
- **Files:**
  - Modified: `apps/android/app/src/main/java/com/ia/tawsilfood/ui/home/HomeScreen.kt`,
    `apps/android/app/src/main/java/com/ia/tawsilfood/ui/checkout/CheckoutViewModel.kt`,
    `apps/android/core/auth/src/main/java/com/ia/tawsilfood/auth/AuthFlow.kt`,
    `apps/android/core/auth/src/main/java/com/ia/tawsilfood/auth/OrderRepository.kt`,
    `apps/android/core/auth/src/main/java/com/ia/tawsilfood/auth/SupabaseAuthRepository.kt`,
    `docs/rpc-contracts.md`.
  - Created: `supabase/migrations/20261128120000_add_idempotency_key_to_orders.sql`,
    `supabase/migrations/20261128130000_add_idempotency_to_create_orders.sql`.
- **Verification:**
  - `:app:assembleDebug` and `:app-delivery:assembleDebug` succeeded with JDK 21 (`jlink`).
  - `:app:compileDebugKotlin` and `:app-delivery:compileDebugKotlin` succeeded.
  - `git diff --check` passed.
  - User device-tested the dark-theme headings on dark mode and reported them readable.
  - Not device-verified: idempotency key (requires remote migration), resend confirmation email flow, restaurant logo rendering.
- **Remaining:** Roadmap checklist ticks (project-owner action); `:app:testDebugUnitTest` classpath failure (pre-existing); remote migration application for the idempotency key.
- **Next:** None assigned; no new active task.
