# TawsilFood — Current AI Task

## 1. Current Task

**C-02 — Android Client home: public list and search of active restaurants.**

Source: `docs/source/DEVELOPMENT_ROADMAP.md`, Day 6:
- Frontend task: `C-02 Accueil – restaurants` with search and active-restaurant list.
- Android Client checklist: `C-02 Accueil/recherche publique terminé`.

Status: **Implemented; build verified; runtime verification pending.**

## 2. Implementation State (2026-11-17)

- `core/auth/.../SupabaseClientProvider.kt` — new `internal` provider owning the single Supabase client (Auth + Postgrest). `SupabaseAuthRepository` now uses it; its behavior is unchanged.
- `core/auth/.../Restaurant.kt` — `@Serializable` model with `id`, `nom`, `adresse`, `description`, optional image URLs, and `delivery_fee`.
- `core/auth/.../RestaurantRepository.kt` — `listActiveRestaurants()` selects `id, nom, adresse, description, delivery_fee`, filters `is_active = true`, and sorts by name.
- `app/.../ui/home/HomeViewModel.kt` — loads the catalogue once and filters locally by name or address; exposes `Loading`, `Content(restaurants, query)`, and `Failure`.
- `app/.../ui/home/HomeScreen.kt` — brand hero with guest/account action, search field, restaurant cards, empty/error states, retry. `ClientApp.kt` was not modified.
- `app/src/test/.../RestaurantFilterTest.kt` — unit tests for the filter logic.
- Backend: `restaurants_select_public` already grants `anon` `SELECT` on active restaurants. Applied status on the remote project remains unverified.

Design choices are recorded as ADR-007 (data layer in `:core:auth`) and ADR-008 (client-side search, text-only list) in `DECISIONS.md`.

## 3. Verification Performed

- `./gradlew :app:assembleDebug` → **BUILD SUCCESSFUL**.
- `./gradlew :app:compileDebugUnitTestKotlin` → **BUILD SUCCESSFUL** (test classes compile).
- `./gradlew :app:testDebugUnitTest` → **cannot execute tests**: the runner fails with `ClassNotFoundException` for `RestaurantFilterTest` *and* the pre-existing `ExampleUnitTest`. The compiled classes exist but are not on the test runtime classpath, which points to an AGP 9.4.1 / Kotlin `built_in_kotlinc` layout issue, not to C-02 code.
- No emulator or device is available (`adb devices` empty, no AVDs), so the catalogue has not been exercised against Supabase.
- No web build, migration, or Edge Function change was made.

## 4. Remaining Work

1. Run the app on a device or emulator and verify the catalogue against the real project.
2. Confirm the catalogue migrations are applied remotely and that at least one active restaurant exists.
3. Resolve the unit-test classpath problem separately (affects existing tests too).
4. Only after runtime verification: tick `C-02` in the roadmap and here.

## 5. Out of Scope

- C-03 restaurant detail, C-04 dish sheet, C-05 cart, C-06/C-07 authentication changes, C-08/C-09/C-10.
- Database schema, migration, RLS policy, or Edge Function changes.
- Web application and Delivery application changes.
- Unrelated refactoring or new dependencies.

## 6. Constraints

- Clients use only the public anon key. Never place service-role keys or private credentials in Android code.
- RLS is the authorization boundary; the client-side `is_active` filter is defense in depth only.
- Follow existing conventions: Gradle Kotlin DSL, version catalog, Jetpack Compose, MVVM, repositories in `:core:auth`.
- Do not read `apps/android/local.properties` or any credential file.
- Do not commit, stage, revert, or discard unrelated work.

## 7. Acceptance Criteria

From the roadmap Day 6 testing tasks and Android Client checklist:

- [ ] Opening the app without signing in lists active restaurants. *(needs runtime check)*
- [ ] Search narrows the visible restaurants. *(logic implemented and unit-test source compiles; test runner blocked)*
- [ ] An inactive restaurant is not visible to unauthenticated users. *(policy verified in migration; remote unverified)*
- [ ] The catalogue loads through RLS-authorized reads without login. *(source verified; runtime unverified)*
- [ ] Loading, empty, and error states are handled. *(implemented; not visually verified)*
- [ ] The existing splash/session flow and CLIENT sign-in still work. *(compiles; runtime unverified)*
- [x] Build verified: `./gradlew :app:assembleDebug`.

## 8. Open Questions

1. Are the catalogue migrations applied to the active Supabase project?
2. Does the project contain active restaurants with addresses and delivery fees suitable for visual verification?
3. Should the broken unit-test classpath be fixed as a separate task? It currently blocks any JVM test, not just C-02.

## 9. Next Steps

1. Start an emulator or connect a device and run `:app`.
2. Open the app as a guest, confirm the list, search, empty, and error paths.
3. If no data or a policy error appears, check the remote migrations/seed data before changing client code.
4. After verification, update `CURRENT_TASK.md`, `PROJECT_STATE.md`, `ARCHITECTURE.md`, and `CHANGELOG.md`.
