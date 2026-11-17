# TawsilFood — AI Project Instructions

## 1. Project Context

TawsilFood is a food delivery platform.
The repository contains multiple applications, Supabase backend resources,
project documentation, and development assets.

Before making changes, understand the current task and the relevant
application or backend component.

## 2. Sources of Truth

The following documents are authoritative:

- `docs/source/CAHIER_DES_CHARGES.md`
  - Functional and non-functional requirements.
  - Treat this as the primary requirements source.

- `docs/source/DEVELOPMENT_ROADMAP.md`
  - Development phases, tasks, progress, and acceptance criteria.
  - Treat checked items as recorded progress, not automatic proof of testing.

Do not silently modify, reinterpret, or contradict these documents.
If implementation and documentation disagree, report the discrepancy.

## 3. Persistent AI Memory

Use these files to maintain project context:

- `docs/ai/PROJECT_STATE.md`
  - Overall implementation status and current project situation.

- `docs/ai/ARCHITECTURE.md`
  - Verified architecture, technologies, application boundaries,
    backend structure, and important technical conventions.

- `docs/ai/CURRENT_TASK.md`
  - The current task, objective, scope, constraints, and next steps.

- `docs/ai/DECISIONS.md`
  - Important technical and architectural decisions with their rationale.

- `docs/ai/CHANGELOG.md`
  - Concise history of significant completed work.

At the beginning of a new session:
1. Read `docs/ai/PROJECT_STATE.md`.
2. Read `docs/ai/CURRENT_TASK.md`.
3. Read `docs/ai/ARCHITECTURE.md` only when relevant to the task.
4. Inspect only the source files needed for the current task.

If a memory file does not exist, do not invent its contents.

## 4. Development Rules

- Understand the existing implementation before changing it.
- Follow the project's established conventions and architecture.
- Prefer small, focused changes over unnecessary refactoring.
- Do not introduce dependencies without a clear reason.
- Do not claim that something works unless it has been verified.
- Run relevant tests, linting, or builds when possible.
- Report what was changed, what was verified, and what remains.

## 5. Security Rules

- Never expose secrets, access tokens, passwords, or private keys.
- Never place Supabase service-role keys or private Firebase credentials
  in client-side applications.
- Treat database authorization, RLS policies, and server-side checks
  as security boundaries.
- Never rely exclusively on frontend route guards for authorization.
- Do not weaken security policies to make a feature work.

## 6. Task Completion and Handoff

When a task is completed:

1. Update `docs/ai/CURRENT_TASK.md` with the latest status and next task.
2. Update `docs/ai/PROJECT_STATE.md` if the overall project status changed.
3. Update `docs/ai/ARCHITECTURE.md` if verified architectural details changed.
4. Record significant decisions in `docs/ai/DECISIONS.md`.
5. Add a concise entry to `docs/ai/CHANGELOG.md`.

Keep these files concise, accurate, and useful for the next session.
Do not reread the entire repository just to update project memory.

If the task is unfinished, preserve the exact remaining work and blockers
so another session can continue without guessing.
