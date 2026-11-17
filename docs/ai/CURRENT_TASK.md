# TawsilFood — Current AI Task

## 1. Current Task

**C-04 — Android Client dish sheet (image, description, price, quantity, add to cart).**

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 6:
  - Frontend: `C-04 Fiche plat` as a modal sheet with quantity and add to cart.
  - Checklist: `C-04 Fiche plat terminée` (line 1339).
- `docs/source/CAHIER_DES_CHARGES.md` §15.1, screen `C-04`:
  modal sheet with image, description, price, quantity choice, and add to cart.

Status: **Not started.**

**Previous task (C-03) is complete** — implemented on branch
`feature/client-restaurant-detail` (`5f6893d`), build verified, and reported working by the
project owner on a physical Android phone (2026-11-17). See §3.

## 2. Implementation State (2026-11-17)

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
- "Ajouter" on dishes is disabled until the cart exists.
- Categories and dishes are sorted by name; the schema has no display-order column.
- Categories without dishes are hidden; the empty-menu state is shown when none remain.
- The menu is fetched when the detail screen opens; the restaurant itself is passed from Home.

### 2.2 C-04 starting point (nothing exists yet)

- No cart model, cart state, or persistence layer anywhere in `:app` or `:core:auth`.
- No `ModalBottomSheet` usage yet; Material 3 is already available.
- `DishCard` receives a `MenuItem`; its "Ajouter" button is `enabled = false` with `onClick = {}`.
- No DataStore/SharedPreferences dependency; no cart persistence convention yet.
- Guest browsing works end to end; adding to the cart must not require login (ADR-004).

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

## 4. Remaining Work (carry-over)

1. Tick `C-02` and `C-03` in the roadmap's Android Client checklist. The roadmap is left
   untouched by AI sessions; this is a project-owner action.
2. Diagnose the unit-test runtime classpath failure separately. It blocks every JVM test,
   including the pre-existing `ExampleUnitTest`.
3. Fix the same dark-theme issue that was corrected in C-03 in `HomeScreen.kt`: the
   empty-catalogue and error headings have no explicit color and stay black on dark backgrounds.
4. Merge `feature/client-restaurant-detail` into `main` and open/merge the docs branch.

## 5. Out of Scope

- C-05 cart screen (grouping, quantities, totals, order button) and checkout.
- C-06/C-07 authentication changes, C-08 to C-13.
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

From the roadmap Day 6 tasks and `CAHIER_DES_CHARGES.md` §15.1 (C-04):

- [ ] Tapping a dish opens a modal sheet with image, name, description, and price.
- [ ] A quantity control is available (minimum 1) and the displayed total follows it.
- [ ] "Ajouter" records the dish and chosen quantity in a local cart and closes the sheet.
- [ ] The cart structure can hold items from several restaurants (C-05 groups them; no cart UI here).
- [ ] An unavailable dish cannot be added.
- [ ] The cart action works for guests without login.
- [ ] Closing the sheet without adding leaves the cart unchanged.
- [ ] C-02 and C-03 flows still work; `./gradlew :app:assembleDebug` succeeds.
- [ ] Runtime verification is recorded with its basis (owner report or device check).

## 8. Open Questions

1. **Cart persistence:** keep the cart in memory, or persist it on the device (DataStore)?
   The roadmap says the cart is kept on the device; this needs a decision before C-04 storage.
2. **Cart scope:** C-05 requires grouping per restaurant, so the C-04 model must already allow
   several restaurants. Confirm that multiple-restaurant carts are allowed.
3. **Unavailable dishes:** should the sheet be unreachable, or open with "Ajouter" disabled?
4. **Quantity limit:** is there a maximum per dish, or only a minimum of 1?
5. **Unit tests:** fix the classpath problem now or as a standalone task?

## 9. Next Steps

1. Get owner answers to questions 1 to 4.
2. Add the cart model (and persistence, if approved), then the C-04 bottom sheet and quantity control.
3. Replace the disabled "Ajouter" button with the sheet trigger; keep unavailable dishes blocked.
4. Build, run on the owner's device, record the verification basis, then update the memory files.
5. After acceptance, tick `C-04` in the roadmap and promote C-05 in this file.
