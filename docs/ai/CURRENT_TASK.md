# TawsilFood — Current AI Task

## 1. Current Task

**C-03 — Android Client restaurant detail and public menu (categories and dishes).**

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 6:
  - Frontend: `C-03 Détail d'un restaurant` with logo, cover, address, categories, and dishes.
  - Database: guests must read only active restaurants and their categories/dishes.
  - Testing: an anonymous visitor consults a restaurant and its menu.
  - Checklist: `C-03 Détail restaurant/menu terminé` (line 1338).
- `docs/source/CAHIER_DES_CHARGES.md` §15.1, screen `C-03`:
  cover image, logo, name, description, address; menu organised by categories;
  "Ajouter" button on each dish; accessible without authentication.

Status: **Not started.**

**Previous task (C-02) is closed** — implemented, merged, build verified, and reported
working by the project owner on a physical Android phone (2026-11-17). See §3.

## 2. Implementation State (2026-11-17)

### 2.1 C-02 delivered baseline

- `core/auth/.../SupabaseClientProvider.kt` — single `internal` Supabase client (Auth + Postgrest).
- `core/auth/.../Restaurant.kt` — `@Serializable` model; `logo_url`/`cover_url` declared but not selected.
- `core/auth/.../RestaurantRepository.kt` — active restaurants only (`is_active = true`), sorted by name.
- `app/.../ui/home/HomeViewModel.kt` — one load, local search by name/address, loading/content/failure.
- `app/.../ui/home/HomeScreen.kt` — search field, text cards (initial avatar, name, address,
  description, delivery fee), empty/error/retry states, guest/sign-in action.
- `app/.../ui/home/.../RestaurantFilterTest.kt` — unit tests for the pure filter function.
- `ClientApp.kt` — unchanged three-screen flow: `Start`, `Home`, `SignIn`.

Known deviations from the `C-02` screen description, deferred by ADR-008:

- Cards show an initial-letter avatar instead of the restaurant logo.
- The home screen exposes only the sign-in action; cart and profile entries belong to
  C-05/C-12 and are not implemented.

### 2.2 C-03 starting point (nothing exists yet)

- No restaurant detail destination: `ClientApp` has no detail screen and
  `HomeScreen` cards are not clickable.
- No navigation library in the version catalog; screen switching is manual sealed-state
  navigation in `ClientApp`.
- No image-loading dependency (no Coil/Glide). ADR-008 deferred images to C-03.
- No `Category` / `MenuItem` model and no repository function for them.
- RLS verified in migrations:
  - `categories_select_public`: `anon` may `SELECT` categories whose restaurant is active.
  - `menu_items_select_public`: `anon` may `SELECT` dishes whose category belongs to an active restaurant.
  - Neither policy filters `menu_items.is_available`.
- Schema (initial migration): `categories(nom)`, `menu_items(nom, description, prix NUMERIC(10,3), image_url, is_available)`.
  There is no explicit display-order column.
- Remote applied status of the category/menu migrations is not independently verified.
  C-02's successful anonymous load only proves the restaurants policy.

## 3. Verification Performed

### C-02 closure (2026-11-17)

- Project owner ran the feature on a physical Android phone and reported the public
  catalogue and search working. **Owner report; not independently reproduced.**
- `./gradlew :app:assembleDebug` → **BUILD SUCCESSFUL** on `main` at `92a9e81` (re-run in this session).
- Git: working tree clean; C-02 merged as `d954b6a` (PR #20).
- Earlier session: `compileDebugUnitTestKotlin` succeeded; `testDebugUnitTest` could not
  load any test class (`ClassNotFoundException`, pre-existing infrastructure issue).
- No C-03 work has been implemented or verified.

## 4. Remaining Work (carry-over)

1. Tick `C-02` in the roadmap's Android Client checklist. The roadmap is left untouched by
   AI sessions; this is a project-owner action.
2. Diagnose the unit-test runtime classpath failure separately. It blocks every JVM test,
   including the pre-existing `ExampleUnitTest`.
3. Confirm the remote project has the category/menu migrations applied and seeded data
   (at least one active restaurant with categories and dishes) before runtime checks.

## 5. Out of Scope

- C-04 dish modal (image, quantity), C-05 cart, and cart persistence.
- C-06/C-07 authentication changes, C-08 to C-13.
- Database schema, migration, RLS policy, or Edge Function changes unless a verified
  defect blocks a correct implementation; report before changing them.
- Web and Delivery application changes.
- Unrelated refactoring or new dependencies without owner approval.

## 6. Constraints

- Clients use only the public anon key. Never place service-role or private credentials in Android code.
- RLS is the authorization boundary; client filters are defense in depth only.
- Follow existing conventions: Gradle Kotlin DSL, version catalog, Compose, MVVM,
  repositories in `:core:auth` (ADR-007), French UI strings, existing brand components.
- Do not read `apps/android/local.properties` or any credential file.
- Do not commit, stage, revert, or discard unrelated work.
- Do not claim runtime success without a recorded device check or an explicit owner report.

## 7. Acceptance Criteria

From the roadmap Day 6 tasks and `CAHIER_DES_CHARGES.md` §15.1 (C-03):

- [ ] Tapping a restaurant card opens a detail screen without requiring login.
- [ ] The detail screen shows cover image, logo, name, description, and address.
- [ ] The menu is grouped by category, with dishes showing name and price.
- [ ] Each dish exposes the "Ajouter" entry point required by the C-03 description
      (cart behaviour itself is C-04/C-05 and must not be invented here).
- [ ] An inactive restaurant and its menu are not reachable publicly; policies remain the boundary.
- [ ] Loading, empty-menu, and error states are handled; back navigation returns to Home.
- [ ] The C-02 catalogue and search still work.
- [ ] `./gradlew :app:assembleDebug` succeeds; runtime verification is recorded with its basis.

## 8. Open Questions

1. **Image loading:** add Coil (or another library) to load cover/logo, or defer images again?
   This is a dependency decision requiring owner approval.
2. **Navigation:** keep manual screen state in `ClientApp` or add `navigation-compose`?
   The latter is a new dependency.
3. **Unavailable dishes:** hide `is_available = false` dishes or show them marked unavailable?
   Not specified in the requirements inspected; confirm before implementing.
4. **Remote data:** are the category/menu migrations applied, and is there test data?
5. **"Ajouter" button:** render it disabled/placeholder until C-04/C-05, or omit it for now?
6. **Unit tests:** fix the classpath problem now or as a standalone task?

## 9. Next Steps

1. Get owner answers to questions 1, 2, 3, and 5.
2. Inspect the web restaurant/menu code for field naming and display parity.
3. Implement the data layer in `:core:auth`, then the detail ViewModel/screen and navigation in `:app`.
4. Build, run on the owner's device, record the verification basis, then update the memory files.
5. After acceptance, tick `C-03` in the roadmap and promote C-04 in this file.
