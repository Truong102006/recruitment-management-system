# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Repository overview

Recruitment Management System (RMS) for the SE113 course project — a recruitment workflow covering job publishing, applications, CV versions, interviews, evaluations, results, notifications, and reporting. The repo is an npm-workspaces monorepo:

- `apps/api` — NestJS 11 API (TypeScript, CommonJS), all domain modules.
- `apps/worker` — NestJS application context that polls the DB and reuses API-domain repositories/rules (outbox dispatch, email delivery, interview-proposal expiry, reservation reconciliation).
- `apps/web` — React 19 + Vite 7 SPA with React Router and TanStack Query.
- `libs/platform` — shared infrastructure only (UnitOfWork/transactions, idempotency, crypto, mail, video, domain errors). Business rules do not belong here.
- `libs/contracts` — cross-module ports/events (`backend/`) and public frontend DTOs (`public/`).
- `prisma/` — schema (25 domain tables), SQL migrations, seed, `prisma/pending/`.
- `contracts/` — OpenAPI fragments, JSON Schemas, event schemas, fixtures.
- `tests/` — Jest integration/API/concurrency/contract suites, Playwright E2E, and Java JUnit 5 automation (`tests/junit/`).
- `progress/README.md` — the single shared progress ledger (Vietnamese). `Docs/project-specification.md` — authoritative spec. `Docs/Bao_Cao_SE113_Final.md` — original report.

## Setup

Requires Node per `.nvmrc` (also `engines` in `package.json`), npm 11, and Docker Compose.

```powershell
Copy-Item .env.example .env
Copy-Item apps/web/.env.example apps/web/.env.local
npm ci
docker compose up -d --wait      # PostgreSQL, MinIO, Mailpit
npm run db:generate
npm run db:migrate:deploy
```

Local services: PostgreSQL `127.0.0.1:5432` (`rms`/`recruitment`), MinIO `127.0.0.1:9000` (console 9001), Mailpit SMTP 1025 / UI 8025, API `http://127.0.0.1:3000`, web `http://127.0.0.1:5173`. Vite proxies `/api` to port 3000.

## Commands

| Task | Command |
| --- | --- |
| Run API / worker / web dev | `npm run dev:api` / `npm run dev:worker` / `npm run dev:web` |
| Typecheck backend + web | `npm run typecheck` |
| Lint (zero warnings allowed) | `npm run lint` |
| Format / check format | `npm run format` / `npm run format:check` |
| Build all workspaces | `npm run build` |
| Validate / generate Prisma | `npm run db:validate` / `npm run db:generate` |
| Migration dev / deploy / studio | `npm run db:migrate:dev` / `db:migrate:deploy` / `db:studio` |
| Seed | `npm run db:seed` |
| Backend unit tests | `npm run test:unit:ci` (Jest + coverage; lines ≥80%, branches ≥70%) |
| Integration/API/concurrency/contract | `npm run test:integration:ci` (runs `tests/integration`, `tests/api`, `tests/concurrency`, `tests/contract`) |
| Contract only | `npm run test:contract:ci` |
| Public contract typecheck | `npm run typecheck:contracts:public` |
| Frontend Vitest | `npm run test:web:ci` (`vitest run --coverage`) |
| E2E Playwright | `npm run test:e2e` (needs running web/API; projects desktop/tablet/mobile) |
| Migration regression check | `npm run verify:migrations` (needs `MIGRATION_TEST_DATABASE_URL` pointing at a disposable local DB) |
| Evidence manifest / verify | `npm run evidence:manifest` / `npm run verify:evidence` |
| Evidence script self-tests | `npm run test:evidence` |
| JUnit 5 automation | `mvn -f tests/junit/pom.xml test` (add `-Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api` for API tests) |

Single-test examples:

```bash
npx jest --config jest.config.cjs apps/api/src/modules/job/tests/salary.rules.spec.ts
npx jest --config jest.config.cjs --runInBand -t "publishes valid draft job"
npx jest --config jest.integration.config.cjs tests/api/be1/auth.spec.ts
npm exec --workspace @rms/web -- vitest run src/features/results/result-publication.test.tsx
npx playwright test tests/e2e/module-d.spec.ts --project=desktop
```

Test environment notes:
- Jest configs load `scripts/database/test-environment.cjs`, which refuses databases whose host is not localhost (`TEST_DATABASE_URL`/`.env.test`/`.env`). Backend tests require real local PostgreSQL. Nest app tests build the real `AppModule` via `tests/helpers/create-test-api.ts` with explicit port doubles.
- Jest `testMatch`: unit = `apps/api/src/**/*.spec.ts`, `apps/worker/src/**/*.spec.ts`, `libs/**/*.spec.ts`; integration config also covers `tests/{integration,api,concurrency,contract}`.
- Web Vitest includes `src/**/*.test.{ts,tsx}` and `src/**/*.spec.{ts,tsx}`; coverage thresholds are also 80/70.
- No `passWithNoTests`; empty suites fail on purpose. ESLint forbids focused/disabled Jest tests.
- CI (`.github/workflows/ci.yml`) runs: generate → validate → typecheck → lint → build → test-environment self-test → evidence self-test → verify migrations → migrate deploy → unit/integration/contract → evidence manifest → verify evidence. `scripts/evidence/required-suites.json` pins required suite names/files; do not rename suites casually.

## Backend architecture and conventions

**Module layout.** Each business area lives under `apps/api/src/modules/<domain>/` with optional `controllers/`, `services/`, `repositories/`, `policies/`, `rules/`, `dto/`, `mappers/`, `ports/`, `tests/`. Controller receives request/actor/DTO and calls a service; services orchestrate a use case and open transactions; repositories own queries/locking/mapping and take a `TransactionContext`; policies answer authorization; rules hold testable domain conditions; mappers keep internal fields out of candidate-facing DTOs. Never return raw Prisma records.

**Module ownership and wiring.**
- BE1: `identity`, `company`, `job`, `admin` — imports directly in `AppModule`.
- BE2: `candidate`, `cv`, `application` wired through global `Be2Module` (`apps/api/src/modules/be2.module.ts`). It depends on BE1 modules and optional BE3 ports; missing BE3 providers are represented by fail-closed `ServiceUnavailableException` stubs.
- BE3: `interview`, `evaluation`, `notification`, `audit`, `reporting` wired through global `Be3PortsModule`. Cross-domain dependencies use typed port interfaces and DI tokens from `libs/contracts/backend/index.ts` (`PORTS.*`), not direct cross-module imports. Avoid circular imports.

**Transactions.** Use `UNIT_OF_WORK` (`ManagedUnitOfWork` in `libs/platform/database/unit-of-work.ts`). One use case = one transaction. Nested `UnitOfWork.run()` is forbidden; pass the same `TransactionContext` through services, repositories, and cross-module ports. `clientFor(tx)` is for persistence adapters only. Lock ordering is specified in `Docs/project-specification.md` §4.4 (user_account UUID order → company → job_post → application → interview → cv_version). Repositories must not use a global PrismaClient inside an active tx.

**HTTP surface.** All routes use global prefix `/api` (`configure-api.ts`). Global pipeline:
- `OriginGuard` (mutating methods require allowed Origin in production), `SessionGuard` (cookie `recruitment_session` / `__Host-recruitment_session` or Bearer token; `@PublicRoute()` opts out), `CsrfGuard` (`X-CSRF-Token` on mutations when session exists).
- `ValidationPipe({ whitelist: true, forbidNonWhitelisted: true })` — DTO fields must be allowlisted.
- `ResponseInterceptor` wraps plain results as `{ data: ... }` (leaves `{ data, meta }` as-is; 204/null pass through). Errors are mapped by `ApiExceptionFilter` from `DomainError` subclasses (`ValidationError` 400, `UnauthorizedError` 401, `ForbiddenError` 403, `NotFoundError` 404, `ConflictError` 409, `RateLimitExceededError` 429, `ServiceUnavailableError` 503). `X-Trace-Id` is propagated; `Idempotency-Key` is supported via the idempotency store.
- Private-resource access outside the actor's scope returns 404; 403 means the actor knows the resource but lacks the action.

**Events/outbox.** Mutations append domain events to `outbox_event` in the same transaction. Event names/payload schemas are in `libs/contracts/backend/{events,be1-events,be3-events}.ts` and `contracts/events|schemas`. The worker dispatches outbox rows and handles notifications/email with retries and leases.

**Worker.** `apps/worker/src/main.ts` loops every `pollIntervalMs` running: `OutboxDispatcherJob` (claims outbox batch, calls `EventConsumerRegistry`, retries via `DeliveryRetryRules`, marks done/failed), `EmailDeliveryJob` (claims `email_delivery` batch, sends via `MAIL_PORT` outside the tx), `ExpireProposalsJob` (expires `PROPOSED` interviews past `expires_at`), and `ReservationReconciliation`. It reuses API-domain repositories from `apps/api/src/modules/...`, so changing shared repository/rules signatures affects the worker.

**Database.** Prisma schema at `prisma/schema.prisma`; migrations are SQL under `prisma/migrations/<timestamp>_<name>/`. Some constraints (CHECK/UNIQUE/FK names) are asserted by `scripts/database/verify-migrations.mjs`; keep those names if modifying migrations. `prisma/pending/` contains not-yet-applied SQL — check progress before using it.

## Frontend architecture

- `apps/web/src/app/` — `router.tsx` defines public routes, candidate shell (`CANDIDATE`), recruiter shell (`RECRUITER`), admin shell (`ADMIN`), and shared `/notifications`. Routes are guarded by `ProtectedRoute`/`PublicOnlyRoute`; layouts are in `app/layouts/`.
- `apps/web/src/features/<feature>/` — pages, API modules, contexts, and co-located `__tests__` (auth, jobs, applications, companies, interviews, evaluations, results, statistics, admin, profile, cv, saved-jobs, notifications, tools, blog).
- `apps/web/src/lib/http/api-client.ts` — fetch wrapper: prefixes `/api`, sends `credentials: 'include'`, attaches `X-CSRF-Token` on mutations and `Idempotency-Key` when provided, throws `ApiException` matching the backend error envelope.
- `apps/web/src/app/providers.tsx` — TanStack Query, AuthProvider, CompanyProvider, LanguageProvider (VI/EN i18n), ErrorBoundary.
- Shared types come from `@rms/contracts/public` (path alias configured in Vite/Vitest/tsconfig). `VITE_ENABLE_DEMO_MOCKS` is opt-in only; keep it false for auth/permission tests.

**`contracts/` and `libs/contracts/`.** Backend ports/events live in `libs/contracts/backend`; frontend-facing DTOs in `libs/contracts/public` (checked by `typecheck:contracts:public`). Wire contracts and fixtures in `contracts/` are validated by `tests/contract/`. Changing API/DTO/permission/schema/event requires updating the spec, contracts/OpenAPI schemas, and tests together.

## Project rules that override defaults

- Before work, read `Docs/project-specification.md` and `progress/README.md`; do not treat sample SQL, designed endpoints, or paper test cases as implemented/verified.
- **Progress ledger is mandatory.** Before coding, mark the relevant item `IN_PROGRESS` in `progress/README.md`; before ending any turn that changed files (including docs/config/tests), update the overview tables, coordination notes, and prepend a journal entry using the exact template at the top of that file (unique ID `YYYYMMDD-HHmm-ROLE-topic`, Asia/Saigon time, real commands/results, never fabricate SHAs/CI/coverage). Only use `DONE` with evidence; otherwise `IN_PROGRESS`/`BLOCKED`. Do not delete others' entries. `Docs/agent-progress.md` is historical only.
- If schema/constraints/business rules/endpoints/DTOs/permissions/contracts change, update `Docs/project-specification.md` and related contract docs/tests in the same change.
- Lab result routing: never edit shared `Docs/Docs&Guides&Tasks_latest/03_Labs/*.xlsx|*.docx`; write executed results/reviews/defects to `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_X/result_template.md` (this repo uses `Module_D_HoDinhPhuocThinh` for module D). Automated tests go in `tests/junit/` (Java JUnit 5) and `tests/e2e/module-x.spec.ts` (Playwright).
- Do not commit/push/deploy just to update progress. Keep branch integration status separate from task status, and distinguish personal-branch results from merged `main`.
- Evidence must come from actually executed commands; never invent pass results, coverage numbers, or report paths.
