# TawsilFood — AI Project Changelog

This file records significant development changes and AI session handoffs.

## Recording rules

- Record meaningful changes, not every modified file.
- Distinguish implemented, tested, and verified work.
- Never report a feature as complete merely because code was written.
- Include relevant files, verification results, and remaining work.
- Do not expose secrets, tokens, or credentials.
- Keep entries concise. This is a handoff history, not a duplicate project-state document.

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

## Entry template

### YYYY-MM-DD — Short description

- **Status:** In progress / Implemented / Tested / Verified
- **Changes:** What changed?
- **Files:** Relevant paths.
- **Verification:** Commands, tests, or checks actually performed.
- **Remaining work:** Known incomplete items or blockers.
