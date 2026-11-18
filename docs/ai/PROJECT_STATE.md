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

- **Recorded milestone:** Day 6 — Android Client public browsing and authentication.
- **Roadmap date:** Wednesday, 18 November 2026.
- **Recorded cumulative project completion:** 59%, according to the roadmap.
- **C-01 (splash/session):** Reported completed by the user. Source exists (`SplashScreen`, `SplashViewModel`, `ClientSession`), but the roadmap's Android Client checklist still shows `C-01` unchecked.
- **C-02 (home: active restaurants + search):** Implemented, merged, build verified, and reported working by the project owner on a physical Android phone on 2026-11-17. Not independently reproduced by an AI session.
- **C-03 (restaurant detail + public menu):** Implemented, merged into `main`, build verified,
  and reported working by the project owner on a physical Android phone on 2026-11-17.
  Not independently reproduced by an AI session.
- **C-04 (dish sheet + quantity):** Implemented, debug build verified, and reported working
  by the project owner on a physical Android phone on 2026-11-17. Not independently
  reproduced by an AI session.
- **C-05 (cart):** Implemented, debug build and test-source compilation verified, and
  reported working with its final cart/Home UI on a physical Android phone on
  2026-11-17. Not independently reproduced by an AI session.
- **C-06 (sign-in):** Implemented, debug-build verified, owner-reported working on a
  physical Android phone, and merged into `main` through PR #25 (`c096727`).
- **C-07 (registration):** Implemented, debug-build verified, and owner-verified
  end-to-end on a physical Android phone on 2026-11-18, after the owner applied both
  C-07 migrations and allowlisted the `tawsilfood://auth/confirm` redirect URL in
  Supabase Auth. Verified:
  registration → confirmation e-mail → authenticated Home, duplicate phone/e-mail
  handling, session restoration, and guest cart preservation. Committed on
  `feature/client-registration`; `main` was not updated. The owner report is the
  verification basis; no AI session ran the app or inspected the remote project.
- **Day 6 overall completion:** C-01 to C-07 are owner-reported working on a physical
  Android phone.
<<<<<<< HEAD
- **Next milestone:** Day 7 — order flow. C-08 is implemented, build-verified, and
  owner-verified on a physical Android phone on 2026-11-18 using MapLibre +
  OpenFreeMap/OpenStreetMap, Android Geocoder, native location support, Material 3
  controls, and local cart persistence. The next task is C-09 checkout/review planning.
  Definition and acceptance criteria are in `docs/ai/CURRENT_TASK.md` §9.3.
=======
- **Next milestone:** Day 7 — order flow. C-08 source implementation is present and
  build-verified using MapLibre + OpenFreeMap/OpenStreetMap, Android Geocoder, native
  location support, Material 3 controls, and local cart persistence. The exact next
  task is project-owner physical-device verification; C-08 is not complete until that
  pass succeeds. Definition and acceptance criteria are in
  `docs/ai/CURRENT_TASK.md` §9.3.
>>>>>>> 2713fee480610ba26f080d71fa6e53225ffd70c7

The cumulative percentage must not be interpreted as the completion percentage of Day 6 or as proof that individual features passed testing.

Consult `docs/source/DEVELOPMENT_ROADMAP.md` for the complete milestone scope.

## 5. Current Git Situation

- **Code branch:** C-08 handoff changes are being committed on a dedicated address-picker
  branch branched from the current `main`.
- **C-03:** Merged implementation.
- **C-04:** Committed implementation.
- **C-05:** Implemented and reported working on a physical Android phone.
- **C-06:** Merged into `main` through PR #25 (`c096727`).
- **C-07:** Implemented, owner-verified on a physical Android phone, committed on
  `feature/client-registration`, and pushed. `main` was not updated.
- **Working tree:** C-08 changes are ready for handoff commit and push. A pre-existing
<<<<<<< HEAD
  local `apps/android/gradle.properties` change is intentionally excluded. C-08 runtime
  verification is based on the project-owner device report; no AI device run was
  performed.
=======
  local `apps/android/gradle.properties` change is intentionally excluded.
>>>>>>> 2713fee480610ba26f080d71fa6e53225ffd70c7
- C-02 was committed as `d954b6a feat(client): add public restaurant catalogue with search` and merged through PR #20.
- Earlier notes about branch `feature/web-enhancement`, HEAD `c644171`, and uncommitted C-02 files are obsolete. The discarded work (ADR-006) was never committed; the current C-02 implementation is the merged one.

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

C-02 through C-07 runtime behaviour rests on project-owner device reports
(`CURRENT_TASK.md` §3). No AI session has run the Android app against Supabase, and no
AI session has inspected the remote Supabase project configuration.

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

C-06 and C-07 are complete and owner-verified on a physical Android device. C-07
registration includes the 2026-11-18 fixes for splash/session restoration, password
visibility, sign-out confirmation, duplicate phone handling, and the
`tawsilfood://auth/confirm` e-mail confirmation deep link; it is committed on
`feature/client-registration` and pushed, without updating `main`.

The current task is C-08 (delivery address picker on a map). Its implementation includes
MapLibre + OpenFreeMap/OpenStreetMap, Android Geocoder, native current-location support,
Material 3 address controls, and persistent guest/authenticated cart storage. Android
debug builds and test-source compilation pass, but physical-device verification is still
pending. The project owner must test it before C-08 is marked complete. Details are in
`docs/ai/CURRENT_TASK.md`.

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