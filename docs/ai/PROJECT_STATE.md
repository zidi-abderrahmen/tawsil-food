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
- **C-02 (home: active restaurants + search):** Implemented in source. Build verified with `./gradlew :app:assembleDebug`. Runtime not verified: no emulator or device was available.
- **Day 6 overall completion:** Not verified. C-02 still needs runtime testing; no other Day 6 item has a recorded test result.

The cumulative percentage must not be interpreted as the completion percentage of Day 6 or as proof that individual features passed testing.

Consult `docs/source/DEVELOPMENT_ROADMAP.md` for the complete milestone scope.

## 5. Current Git Situation

- **Branch:** `feature/web-enhancement`
- **HEAD:** `c644171 chore: untrack Android build artifacts`
- **Modified:** `apps/android/app/.../ui/home/HomeScreen.kt`, `apps/android/core/auth/.../SupabaseAuthRepository.kt`
- **New (uncommitted):** `HomeViewModel.kt`, `RestaurantFilterTest.kt`, `Restaurant.kt`, `RestaurantRepository.kt`, `SupabaseClientProvider.kt`
- **Untracked docs:** `AGENTS.md`, `docs/ai/`, `docs/source/`

The uncommitted C-02 Android work described in earlier notes is no longer present. It was never committed, and the project owner confirmed it was intentionally discarded. The current C-02 implementation is a new implementation on top of `HEAD`.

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

Finish C-02: the implementation builds, and runtime verification against Supabase is still pending. The full task definition is in `docs/ai/CURRENT_TASK.md`.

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