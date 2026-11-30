# TawsilFood — Project State

## 1. Project Overview

TawsilFood is a food delivery platform.

The repository contains:
- A web application for Admin and Restaurant Owner interfaces.
- An Android application for Clients.
- An Android application for Delivery users.
- A Supabase/PostgreSQL backend managed through SQL migrations and Edge Functions.

Authoritative project documents:
- `docs/source/CAHIER_DES_CHARGES.md` — functional and non-functional requirements.
- `docs/source/DEVELOPMENT_ROADMAP.md` — development phases, tasks, and progress.
- `docs/rpc-contracts.md` — RPC contracts.

## 2. Repository Structure

```text
apps/
  web/
  android/
    app/
    app-delivery/
    core/
      auth/
docs/
  ai/
  source/
  rpc-contracts.md
supabase/
  migrations/
  functions/
```

This is a simplified structure, not a complete directory listing.

## 3. Confirmed Technology Overview

Based on repository configuration and inspected documentation:

- Web: React, TypeScript, Vite, Tailwind CSS.
- Android: Kotlin and Jetpack Compose.
- Shared Android module: `core:auth`.
- Backend/database: Supabase and PostgreSQL.
- Server-side functions: Supabase Edge Functions.
- Database changes: SQL migrations.

For detailed versions and implementation structure, consult `ARCHITECTURE.md`.

## 4. Current Roadmap Position

- **Recorded milestone:** Day 10 complete — FCM push notifications and four-app integration.
  Days 7–10 are complete and owner device-verified on physical Android phones; remote
  migrations and backend secrets are owner-managed. The next milestone is Day 11: final
  integration review (feature freeze, acceptance testing, demo data).
- **Recorded cumulative project completion:** 94% according to the roadmap (Day 10 scope
  complete; Day 11 targets 100% of the targeted development scope).
- **C-01 (splash/session):** Reported completed by the user. Source exists
  (`SplashScreen`, `SplashViewModel`, `ClientSession`); the roadmap checklist still shows
  C-01 unchecked.
- **C-02 to C-07:** Implemented and owner-reported working on a physical Android phone.
  C-02 was merged via PR #20, C-06 via PR #25, C-07 via PR #26. Runtime evidence is
  owner-reported, not AI-reproduced. See §6 and `CURRENT_TASK.md` §2–§3.
- **C-08 (delivery address picker):** Implemented with MapLibre + OpenFreeMap and Android
  Geocoder, and merged into `main` through PR #27 (`ceaabcf`). The C-09 device pass used
  the address selection/creation path; C-08's remaining checklist items (GPS recentering,
  dark-theme readability, cart persistence across process death) were not separately
  enumerated in that report.
- **C-09 (order review / checkout):** Implemented, Android build-verified, and
  SQL-verified against a local rollback transaction. The project owner pushed
  `20261119120000_create_orders.sql` to the remote Supabase project and verified checkout
  end-to-end on a physical Android phone on 2026-11-19. **Owner report; the remote
  project was not inspected by an AI session.** The C-09 source and migration were merged
  into `main` through PR #28 (`1294dff`).
- **C-10 (client order history `Mes commandes`):** Implemented in source,
  Android build-verified, and verified by the project owner on a physical Android phone
  on 2026-11-19. Read-only through the existing `orders_select_authorized` policy; no
  backend change. **Owner report; not independently reproduced by an AI session.** Merged
  into `main` through PR #29 (`b660d0b`).
- **C-11 (client order tracking `Suivi d'une commande`, Day 7):** Implemented in source
  and Android build-verified. The new `cancel_order` RPC was executed against the local
  Supabase Postgres in a rolled-back transaction. The project owner confirmed remote
  migration application and verified the C-11 flow on a physical Android phone on
  2026-11-19. Merged into `main` through PR #30 (`5cf7261`). **Owner report; not
  independently reproduced by an AI session.**
- **C-12 + C-13 (client profile + saved addresses, Day 7):** Implemented, merged into
  `main` through PR #31 (`94d83e3`), and verified on a physical Android phone by the
  project owner on 2026-11-20.
- **L-01 (Delivery splash / session check, Day 8):** Implemented in source, build-verified,
  and verified on a physical Android phone by the project owner on 2026-11-20 ("tested on
  Android Phone and it's working great"). Navigation Compose and MVVM established for
  `:app-delivery`; session restoration and role/status checks determine redirection to `Login`
  (L-02), holding screens (L-04), or active home (L-05), with minimum branded splash duration.
- **L-02 (Delivery sign-in `Connexion`, Day 8):** Implemented in source and build-verified.
  `DeliveryRoute.Login` now renders the shared `AuthFlow` with `expectedRole = "DELIVERY"`,
  routing ACTIVE → Home, PENDING → PendingApproval, SUSPENDED → Suspended. AuthFlow was
  extended with optional `onPending`/`onSuspended` callbacks (backward-compatible). A
  registration placeholder route (L-03) was added. Owner device-tested on a physical Android
  phone (PENDING and ACTIVE and SUSPENDED flows) on 2026-11-20. **Owner report; not
  independently reproduced by an AI session.**
- **L-03 (Delivery registration `Inscription`, Day 8):** Implemented in source, build-verified,
  and owner device-verified on a physical Android phone on 2026-11-20. `DeliveryRoute.Registration`
  now renders the shared `RegistrationFlow` with `expectedRole = "DELIVERY"` and routes by
  status. Shared `signUp` gained an optional `signupRole` (default `CLIENT`); the new migration
  `20261120120000_delivery_signup_profile.sql` makes the auth trigger create a `DELIVERY`/`PENDING`
  profile for delivery signups. **Owner report; not independently reproduced by an AI session.**
- **L-04 (Delivery holding screens, Day 8):** Implemented in source, build-verified, and owner
  device-verified on a physical Android phone on 2026-11-20. `PendingApprovalScreen` and
  `SuspendedScreen` show account identity/status and offer sign-out. Suspended accounts are
  banned at Supabase Auth, so `isAuthBanned()` detection routes banned sign-ins and splash
  verifications to the suspended screen. **Owner report; not independently reproduced by an AI
  session.**
- **L-05 (Delivery available orders, Day 8):** Implemented in source, build-verified, and owner
  device-verified on a physical Android phone on 2026-11-20. `DeliveryHomeScreen` lists
  `AVAILABLE_FOR_DELIVERY` orders (restaurant, date, total) via the existing
  `orders_select_authorized` RLS, with loading, empty, and error/retry states, plus sign-out.
  Read-only; no schema, RLS, RPC, or Edge Function change. **Owner report; not independently
  reproduced by an AI session.**
- **L-06 (Delivery available-order detail, Day 8):** Implemented in source, build-verified, and
  owner device-verified on a physical Android phone on 2026-11-20. Available-order cards open a
  detail screen (restaurant, address when readable, items, totals) with an "Accepter" action
  backed by the new `accept_delivery` RPC migration
  `20261120130000_create_accept_delivery.sql` (atomic `AVAILABLE_FOR_DELIVERY → ASSIGNED`,
  delivery_id = auth.uid()). **Owner report; not independently reproduced by an AI session.**
- **L-07 (Delivery my deliveries, Day 8):** Implemented in source, build-verified, and owner
  device-verified on a physical Android phone on 2026-11-20. A "Mes livraisons" action opens a
  list of the caller's assigned orders (`delivery_id = auth.uid()`) with restaurant, French
  status, date, and total, plus loading, empty, and error/retry states. Read-only through
  existing RLS; no backend change. **Owner report; not independently reproduced by an AI
  session.**
- **L-08 (Delivery active delivery `Livraison en cours`, Day 8):** Implemented in source,
  build-verified, and owner device-verified on a physical Android phone on 2026-11-20. Assigned
  orders open an active-delivery screen with a MapLibre map, delivery address, authorized client
  info, and "Commande récupérée"/"Commande livrée" actions backed by the new
  `update_delivery_status` RPC; periodic GPS sharing uses `update_driver_location`. New migration
  `20261120140000_create_delivery_status_and_location.sql`. **Owner report; not independently
  reproduced by an AI session.**
- **L-09 (Delivery profile `Profil`, Day 8):** Implemented in source, build-verified, and owner
  device-verified on a physical Android phone on 2026-11-21. A "Profil" action opens a screen with
  editable `nom`/`prenom`/`telephone`, read-only e-mail, save through the existing
  `updateProfile`, and sign-out. No backend change. **Owner report; not independently reproduced
  by an AI session.**
- **C-11 client tracking completion (Day 9):** Implemented in source, build-verified, and owner
  device-verified on a physical Android phone on 2026-11-21. The client order detail now shows a
  live MapLibre tracking section (centered on the driver or delivery address), reads driver
  coordinates and address coordinates, and polls every 15 s while `ASSIGNED`/`PICKED_UP`.
  Read-only through existing RLS; no backend change. **Owner report; not independently reproduced
  by an AI session.**
- **Day 10 (FCM push notifications + four-app integration):** Implemented in source, build-verified,
  and owner device-verified on physical Android phones on 2026-11-21. The SQL webhook migration,
  `notify-order-status` Edge Function, Android FCM registration/sign-out handling, Realtime
  subscriptions with polling fallback, and notification tap navigation are complete. No server
  credentials are stored client-side. **Owner report; not independently reproduced by an AI
  session.**
- **Post-Day-10 hardening (2026-11-22):** the Client and Delivery splash screens were
  extracted into one `TawsilSplashScreen` in `:core:auth`, with per-app branding passed
  explicitly. Implemented in source and build-verified; owner device check pending
  (`CURRENT_TASK.md` §9.20).
- **Shared splash (2026-11-22):** Implemented a shared `TawsilSplashScreen` in `:core:auth`
  (brand logo + app version) and migrated both apps to it. Both apps build successfully.
  **Owner report; not independently reproduced by an AI session.**
- **Next milestone:** Project completion / final integration review.
- **Remote migrations confirmed (2026-11-30):** `supabase migration list --remote` shows all
  migrations applied remotely, including the two idempotency migrations
  `20261128120000`/`20261128130000` and the multi-restaurant idempotency fix
  `20261130120000`/`20261130130000` (34 total).
- **Multi-restaurant checkout fix (2026-11-30):** the idempotency unique index was widened to
  `(idempotency_key, restaurant_id)` and the `create_orders` replay query qualified, so a
  two-restaurant checkout now succeeds (was `23505`/`42702`). Verified via REST on local and
  remote. See ADR-028.
- **Full demo rehearsal passed (2026-11-30):** the owner ran all 14 jury demo steps end to end
  with no blocking errors. The preparation track's rehearsal item is complete.
- **Demo dataset seeded (2026-11-30):** `apps/web/scripts/seed-demo.mjs` (idempotent,
  service-role) wiped the old messy data and installed a production-grade set on local and
  remote: 1 ADMIN, 4 owners, 5 clients, 2 ACTIVE + 1 PENDING driver, 4 restaurants with 30
  menu items, 6 addresses, 12 consistent historical orders. All accounts password
  `Demo@12345`; login verified (HTTP 200) on local and remote. No live-state orders seeded."

The cumulative percentage must not be interpreted as the completion percentage of Day 7
or as proof that individual features passed testing.

Consult `docs/source/DEVELOPMENT_ROADMAP.md` for the complete milestone scope.

## 5. Current Git Situation

- **Branch:** `main`, tracking `origin/main`, clean working tree (only the untracked
  `.kilo/` planning directory remains), at the Day 10 + post-Day-10 hardening merge
  (PR #52, `6557e54`).
- **Post-Day-10 hardening (2026-11-28) — now merged:** the dark-theme heading fix in
  `HomeScreen.kt`; the idempotency key for `create_orders` (migrations
  `20261128120000_add_idempotency_key_to_orders.sql` and
  `20261128130000_add_idempotency_to_create_orders.sql`, plus `OrderRepository`,
  `CheckoutViewModel`, `rpc-contracts.md`) merged through PR #49 (`9f7f7a8`); the
  resend-confirmation-email UI and restaurant logo rendering on Home catalogue cards
  merged through PR #51/#52 (`4c9213f`, `60107d7`). These are no longer uncommitted.
- **Shared splash (2026-11-22):** the shared `TawsilSplashScreen` refactor is on `main`
  (splash experience finalized in PR #52, `60107d7`).
- **C-12 + C-13:** Merged into `main` through PR #31.
- **C-11:** Merged into `main` through PR #30 (`5cf7261`).
- **C-10:** Merged into `main` through PR #29 (`b660d0b`).
- **C-09:** Merged into `main` through PR #28 (`1294dff`).
- **C-08:** Merged into `main` through PR #27 (`ceaabcf`).
- **C-07:** Merged into `main` through PR #26.
- **C-06:** Merged into `main` through PR #25 (`c096727`).
- **C-02:** Merged via PR #20 (`d954b6a`).
- **Remote Supabase:** The project owner confirmed applying all required migrations remotely
  (including C-09 `create_orders.sql` and C-11 `create_cancel_order.sql`). L-01 requires no
  backend changes.
- The AI session that implemented C-09 did not commit, stage, or push; the project owner
  later merged it through PR #28. The C-10 session also did not commit, stage, or push;
  the owner merged it through PR #29. The C-11 session did not commit, stage, or push;
  the owner merged it through PR #30. The C-12 + C-13 session did not commit, stage, or push.

## 6. Implementation and Verification Status

A complete feature-by-feature implementation audit has not been performed.

Do not assume that:
- Every roadmap item is implemented.
- Every roadmap completion estimate is independently verified.
- Every migration has been applied to the active Supabase project.
- Every application module builds successfully.
- Every security policy has been tested.
- Every uncommitted source change is correct.

Distinguish clearly between:
- Reported by the user.
- Present in the repository.
- Implemented in source code.
- Tested successfully.
- Independently verified.

C-02 through C-13 and L-01 runtime behaviour rests on project-owner device reports
(`CURRENT_TASK.md` §3). No AI session has run the Android app against Supabase, and no
AI session has inspected the remote Supabase project configuration.

C-09 AI verification covers source review, `:app:assembleDebug`,
`:app-delivery:assembleDebug`, `git diff --check`, and `create_orders` executed against
the local Supabase Postgres inside a `BEGIN … ROLLBACK` transaction. The RPC response was
not decoded on a device by an AI session, and `:app:testDebugUnitTest` still fails before
running assertions.

C-10 AI verification covers source review, `:app:assembleDebug`,
`:app-delivery:assembleDebug`, and `git diff --check`. The `listMine()` PostgREST read was
not executed against a live database by an AI session, the screen was not run on a
device/emulator, and no automated test covers it because the test process still fails
before assertions. The project owner then verified the flow on a physical Android phone
on 2026-11-19 and reported it working; the report did not itemize the empty, error, and
deactivated-restaurant branches.

C-11 AI verification covers source review, `:app:assembleDebug`,
`:app-delivery:assembleDebug`, `git diff --check`, and `cancel_order` executed against the
local Supabase Postgres inside a `BEGIN … ROLLBACK` transaction (authorization,
transitions, errors, function flags, and grants). The Kotlin detail reads, the RPC call,
and the screen were not executed against a live PostgREST endpoint or a device by an AI
session. The project owner then verified the C-11 flow on a physical Android phone on
2026-11-19 and confirmed remote migration application. **Owner report; not independently
reproduced by an AI session.**

C-12 + C-13 AI verification covers source review, `:app:assembleDebug`,
`:app-delivery:assembleDebug`, `git diff --check`, and policy/constraint execution against
local Supabase in a rolled-back transaction (own update, duplicate phone 23505,
e-mail/role/status refusal, unreferenced address delete, order-linked delete 23503, and
cross-user isolation). The project owner reviewed the code and verified the complete
flow on a physical Android phone on 2026-11-20, reporting everything working great.
**Owner report; not independently reproduced by an AI session.** `:app:testDebugUnitTest`
still fails before assertions.

L-01 AI verification covers source review, `:app-delivery:assembleDebug`,
`:app:assembleDebug`, and `git diff --check`. Navigation Compose and session routing
logic were compiled and verified. The project owner verified the flow on a physical
Android phone on 2026-11-20 and reported it working great. **Owner report; not
independently reproduced by an AI session.**

Day 10 AI verification (as recorded) covers source review, both `assembleDebug` tasks, and
`git diff --check`; the Edge Function handler tests passed under `node --test`, and the
webhook was exercised locally. Owner device verification on 2026-11-21 is the runtime basis.
**Owner report; not independently reproduced by an AI session.**

Shared splash refactor (2026-11-22) AI verification covers source review,
`:app:assembleDebug`, `:app-delivery:assembleDebug`, both `mergeDebugResources` tasks, and
`git diff --check`. No AI device/emulator run; the owner device check is pending.

Dark-theme headings (C-03 carry-over) AI verification covers source review and
`:app:compileDebugKotlin`. The user device-tested the empty-catalogue and error headings on
dark mode and reported them readable.

C-09 create_orders idempotency key AI verification covers source review,
`:app:assembleDebug`, `:app-delivery:assembleDebug`, and `git diff --check`. Two new migrations
add `idempotency_key` to `orders` (partial unique index) and replace `create_orders` to accept
`p_idempotency_key` and return existing orders on replay. The remote migration is not applied by
an AI session and is not device-verified.

Resend confirmation email AI verification covers source review, `:app:assembleDebug`,
`:app-delivery:assembleDebug`, and `git diff --check`. The resend button appears only for
`CLIENT` role accounts (not Delivery, which is admin-activated). Device verification of the
resend flow remains an owner action.

Home restaurant logo rendering AI verification covers source review,
`:app:compileDebugKotlin`, and `:app:assembleDebug`. Restaurant cards on Home now load
`logo_url` via Coil `AsyncImage` (`clip(CircleShape)`, `ContentScale.Crop`) with fallback to
the initial-letter avatar when `logo_url` is null/blank. Device verification remains an owner
action.

## 7. Security Principles

- Browser and Android clients must not contain Supabase service-role credentials.
- Frontend route guards are not security boundaries.
- Supabase RLS and server-side/database authorization enforce protected access.
- Inspect relevant database policies and server-side authorization when changing protected functionality.
- Never expose secrets from local configuration or environment files.

Consult `ARCHITECTURE.md` and `AGENTS.md` for more detail.

## 8. Persistent AI Memory System

The three-layer memory system is established for OpenCode.

Current files:

- `AGENTS.md` — permanent project instructions and memory-loading rules.
- `docs/ai/PROJECT_STATE.md` — overall project state.
- `docs/ai/ARCHITECTURE.md` — technical architecture.
- `docs/ai/CURRENT_TASK.md` — exact task OpenCode should execute.
- `docs/ai/DECISIONS.md` — important technical decisions and rationale.
- `docs/ai/CHANGELOG.md` — significant changes and session handoffs.

Status: reconciled on 17 November 2026. A first controlled session loaded only the three default files, identified the active task from memory, and confirmed the main repository claims through targeted inspection. Validation is limited to that single session; there is no automated consistency check.

### Current AI mission

The MVP is feature-complete and feature-frozen. All 35 screens (A-01..A-07, R-01..R-06,
C-01..C-13, L-01..L-09) are implemented in source and owner device-verified; the roadmap
records Day 10 (94%) complete and Day 11–12 as freeze/rehearsal/closure only. The working
tree is clean and merged to `main` (through PR #52). Post-Day-10 hardening (dark-theme
headings, `create_orders` idempotency key, resend-confirmation-email UI, restaurant logos)
is merged.

Per the project assessment report (`.kilo/plans/1796061908400-project-assessment-report.md`),
the active track is **preparation, not new development**: (1) owner confirms remote Supabase
migration state (including the two idempotency migrations); (2) owner prepares the demo
dataset and runs one full jury rehearsal; (3) documentation accuracy (this refresh). No new
features, UI redesign, `AdminArea.tsx` refactor, or `:core:auth` split until after the
defence. Remaining non-blocking debt: `:app:testDebugUnitTest` classpath failure (pre-existing).

Do not implement features from a remembered or assumed task. Always take the active task from `CURRENT_TASK.md` and confirm it is still current.

## 9. Context-Loading Principle

Do not load the entire repository or every documentation file at the start of every task.

Default session reading:
1. `AGENTS.md`
2. `docs/ai/PROJECT_STATE.md`
3. `docs/ai/CURRENT_TASK.md`

Load architecture, decisions, changelog, requirements, roadmap, RPC contracts, and source code only when relevant to the assigned task.

Prefer targeted file sections and focused source inspection over loading large documents unnecessarily.

## 10. Update Rules

After meaningful work:
- Update `CURRENT_TASK.md` when the active task or its progress changes.
- Update `PROJECT_STATE.md` when overall project status changes.
- Update `ARCHITECTURE.md` only when verified architecture changes.
- Record important decisions in `DECISIONS.md`.
- Record significant changes and handoffs in `CHANGELOG.md`.

Never turn assumptions into confirmed facts. Record uncertainty explicitly.