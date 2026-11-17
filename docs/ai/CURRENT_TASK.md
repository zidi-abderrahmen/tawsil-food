# TawsilFood — Current AI Task

## 1. Current Task

**C-05 — Android Client cart screen (grouping, quantities, totals, order entry point).**

Source:
- `docs/source/DEVELOPMENT_ROADMAP.md`, Day 6: C-05 cart screen.
- `docs/source/CAHIER_DES_CHARGES.md` §15.1, screen `C-05`: cart grouped by
  restaurant, editable quantities, totals, and order entry point.

Status: **Not started.**

**Previous task (C-04) is complete** — implemented, build verified, and reported working by
the project owner on a physical Android phone (2026-11-17). See §3.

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

### 2.3 C-05 starting point

- The cart model exists in `app/.../ui/cart/ClientCart.kt`, but there is no cart screen,
  cart navigation entry point, quantity editing UI, restaurant grouping UI, or checkout
  action.
- C-04 stores cart state in `ClientApp` for the current app session. C-05 must consume that
  state without assuming persistence.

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

## 4. Remaining Work (carry-over)

1. Tick `C-02` and `C-03` in the roadmap's Android Client checklist. The roadmap is left
   untouched by AI sessions; this is a project-owner action.
2. Diagnose the unit-test runtime classpath failure separately. It blocks every JVM test,
   including the pre-existing `ExampleUnitTest`.
3. Fix the same dark-theme issue that was corrected in C-03 in `HomeScreen.kt`: the
   empty-catalogue and error headings have no explicit color and stay black on dark backgrounds.
4. Implement C-05 using the existing app-scoped cart state.

## 5. Out of Scope

- C-06/C-07 authentication changes, C-08 to C-13.
- Backend order creation and checkout details beyond the C-05 order entry point.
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

For C-05:

- [ ] A cart entry point opens the cart screen from the Client flow.
- [ ] Items are grouped by restaurant.
- [ ] Each item's quantity can be increased, decreased, and kept at a valid minimum.
- [ ] Item subtotals and the cart total are displayed correctly.
- [ ] Multiple restaurants remain represented independently.
- [ ] The order action is visible and does not bypass the existing authentication/security boundary.
- [ ] Existing C-04 add-to-cart behavior remains available to guests.
- [ ] `./gradlew :app:assembleDebug` succeeds.
- [ ] Runtime verification is recorded with its basis (owner report or device check).

## 8. Resolved C-04 Decisions and C-05 Questions

1. Cart is in memory for the current app session; no DataStore persistence was added.
2. Multiple restaurants are allowed in the cart.
3. Unavailable dishes open the sheet but keep "Ajouter" disabled.
4. Quantity has a minimum of 1 and no maximum.
5. The pre-existing unit-test classpath issue remains a separate task.
6. C-05 order-button behavior and authentication handoff must be confirmed before
   implementing the order action.

## 9. Next Steps

1. Decide the C-05 order-button behavior and authentication handoff before implementation.
2. Add a cart entry point and screen consuming the existing `ClientCart`.
3. Implement restaurant grouping, quantity editing, subtotals, and total calculation.
4. Build and run the Client app on the owner's device, then record verification.
