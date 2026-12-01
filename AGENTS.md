# AGENTS.md — NaviPath AI Engineering Governance

> **Document Status:** `IMPLEMENTED — REVIEW REQUIRED` (Module `M00-CORE-01`)
> **Governance Baseline Date:** 2026-11-29
> **Owner:** Central Architecture and Governance Conversation

This file is the primary operational rulebook for all engineering agents working on **NaviPath AI**. It summarizes mandatory execution rules and references the canonical specifications under `docs/`.

---

## 1. Project Overview

**NaviPath AI** is an AI-powered, multidisciplinary career discovery, career transition, career advancement, and personalized learning platform (**"From Career Confusion to Career Execution"**).

| Property | Value / Canonical Specification |
|---|---|
| Repository | `https://github.com/guptaabhinav1729-tech/NaviPath-AI` |
| Primary Git Branch | `main` |
| Architecture | Full-stack modular monolith (`ADR-001`, `DEC-001`) |
| Operating System | Windows 11 |
| Backend Runtime & API | Eclipse Temurin Java 21 LTS, Spring Boot 4.1.3 (port `9091`, API prefix `/api/v1`, `ADR-002`, `ADR-003`, `DEC-006`, `DEC-009`) |
| Frontend SPA | React + Vite + JavaScript + Tailwind CSS (port `5174`, `T1`, `DEC-002`, `DEC-003`) |
| Database | MySQL Community Server `8.0.45` (`localhost:3306`, schema `navipath_ai`, application user `navipath_app`, `T3`, `ADR-020`, `DEC-007`) |
| AI Integration | Spring AI 2.0.3 + Google Gemini (backend-exclusive, gated to M11, `T4`, `ADR-025`, `DEC-005`) |

Canonical specifications:
- [Product Requirements](docs/PRODUCT_REQUIREMENTS.md)
- [System Architecture](docs/ARCHITECTURE.md)
- [Technology Stack](docs/TECH_STACK.md)
- [API Contract Baseline](docs/API_CONTRACT.md)
- [Execution Plan](docs/EXECUTION_PLAN.md)
- [Decision Log](docs/DECISION_LOG.md)
- [Central Governance Status](docs/progress/CORE_STATUS.md)

---

## 2. Engineering Conversation Structure & Authority

NaviPath AI is governed across **four specialized Antigravity engineering conversations**, operating under final project-owner authority:

| Conversation | Core Responsibility |
|---|---|
| **Central Architecture and Governance** | Product scope alignment, system architecture, standards, execution plan, decision log, baseline API skeleton, cross-contract consistency, acceptance readiness |
| **Database Engineering** | Canonical MySQL schema, Flyway migrations (`backend/src/main/resources/db/migration/`), data dictionary, database verification, isolated test DB (`navipath_ai_test`) |
| **Backend Engineering** | Spring Boot modular monolith, REST endpoints (`/api/v1`), `docs/API_CONTRACT.md` ownership after handoff, security/auth enforcement, deterministic engines, AI provider adapter |
| **Frontend Engineering** | React + Vite SPA, UI/UX design system, accessible user flows, memory-only token client, E2E Playwright tests |

- **Final Authority:** The Project Owner (supported by ChatGPT Central Command) retains final authority over scope, architecture decisions, module authorization, and changes to approved requirements.
- **No Shared Memory Assumption:** Conversations do not share context automatically. Committed and documented repository files under `docs/` and `AGENTS.md` are the shared source of truth.

---

## 3. Source-of-Truth Hierarchy

Every engineering agent must resolve conflicts strictly using this authority order:

1. **Explicit project-owner decisions**
2. **Approved decisions recorded in** [docs/DECISION_LOG.md](docs/DECISION_LOG.md) (`D1–D4`, `T1–T5`, `ADR-001`–`ADR-032`, `DEC-001`–`DEC-011`)
3. **Approved functional requirements in** [docs/PRODUCT_REQUIREMENTS.md](docs/PRODUCT_REQUIREMENTS.md)
4. **System architecture and technical standards** ([docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), [docs/TECH_STACK.md](docs/TECH_STACK.md), [docs/EXECUTION_PLAN.md](docs/EXECUTION_PLAN.md))
5. **Engineering-owned API and database contracts** (`docs/API_CONTRACT.md`, `docs/DATABASE_SCHEMA.md`, `docs/DATA_DICTIONARY.md`, `docs/AI_ARCHITECTURE.md`, `docs/UI_UX_GUIDELINES.md`, `docs/USER_FLOWS.md`)
6. **Module-specific implementation instructions**
7. **Existing implementation**

A lower-level document or source file **must never silently override** a higher-level approved decision.

### Decision Status Vocabulary

- `APPROVED` — Explicitly authorized by the project owner.
- `PROPOSED` — Architectural or product recommendation awaiting project-owner approval.
- `DEFERRED` — Intentionally postponed beyond current baseline/MVP.
- `SUPERSEDED` — Replaced by a newer approved decision.
- `REJECTED` — Considered and declined.

Technical readiness and decision approval are distinct. Never treat a `PROPOSED` decision as `APPROVED` without recorded project-owner consent.

---

## 4. File Ownership Boundaries

Reading across team boundaries is permitted for integration; **writing another team's files without an explicit approved ownership exception is prohibited.**

| Owner | Exclusive Write Paths |
|---|---|
| **Central Architecture & Governance** | `AGENTS.md`, `docs/PRODUCT_REQUIREMENTS.md`, `docs/ARCHITECTURE.md`, `docs/TECH_STACK.md`, `docs/EXECUTION_PLAN.md`, `docs/DECISION_LOG.md`, `docs/progress/CORE_STATUS.md`; initial baseline creation of `docs/API_CONTRACT.md` |
| **Database Engineering** | `database/`, `backend/src/main/resources/db/migration/`, `docs/DATABASE_SCHEMA.md`, `docs/DATA_DICTIONARY.md`, `docs/progress/DATABASE_STATUS.md` |
| **Backend Engineering** | `backend/` (**excluding** `backend/src/main/resources/db/migration/`), `docs/API_CONTRACT.md` *(exclusive ownership after Central baseline handoff)*, `docs/AI_ARCHITECTURE.md`, `docs/progress/BACKEND_STATUS.md` |
| **Frontend Engineering** | `frontend/`, `docs/UI_UX_GUIDELINES.md`, `docs/USER_FLOWS.md`, `docs/progress/FRONTEND_STATUS.md` |
| **Centrally Controlled Root/Shared Files** | `README.md`, `.gitignore`, `.env.example`, `scripts/` |

**Critical Migration Boundary (`ADR-018`, `DEC-007`):** The exclusive canonical location for Flyway SQL migrations is `backend/src/main/resources/db/migration/` (`V1__...`, `V2__...`), owned exclusively by Database Engineering. Backend Engineering preserves all pre-existing database-owned migrations during `M00-BE-01`, reads them for JPA entity alignment (`ddl-auto: validate`), but never authors or modifies them. Zero duplicate migration directories (`database/migrations/` must not exist).

---

## 5. Approved Environment Configuration

Use the verified project-isolated Windows 11 toolchains and caches (see [docs/TECH_STACK.md](docs/TECH_STACK.md) for full details):

| Resource | Path / Value |
|---|---|
| Java 21 LTS (`JAVA_HOME`) | `D:\DevelopmentTools\Java\jdk-21` (Eclipse Temurin `21.0.13.1+2`) |
| Node.js (`24.14.1`) & npm (`11.11.0`) | `D:\DevelopmentTools\Node\node-v24.14.1` |
| MySQL CLI (`8.0.45`) | `D:\MySql\bin\mysql.exe` (Windows Service `MYSQL80`: `Running`) |
| Maven Cache | `D:\DevelopmentCaches\NaviPath-AI\maven` |
| Maven Wrapper Cache (`MAVEN_USER_HOME`) | `D:\DevelopmentCaches\NaviPath-AI\maven-wrapper` |
| npm Cache (`npm_config_cache`) | `D:\DevelopmentCaches\NaviPath-AI\npm` |
| Playwright Cache (`PLAYWRIGHT_BROWSERS_PATH`) | `D:\DevelopmentCaches\NaviPath-AI\playwright` |

Because Antigravity shell sessions do not persist environment variables across commands, apply environment exports in the same PowerShell invocation:

```powershell
$env:JAVA_HOME = 'D:\DevelopmentTools\Java\jdk-21'
$env:Path = "$env:JAVA_HOME\bin;D:\DevelopmentTools\Node\node-v24.14.1;$env:Path"
$env:MAVEN_USER_HOME = 'D:\DevelopmentCaches\NaviPath-AI\maven-wrapper'
$env:npm_config_cache = 'D:\DevelopmentCaches\NaviPath-AI\npm'
$env:PLAYWRIGHT_BROWSERS_PATH = 'D:\DevelopmentCaches\NaviPath-AI\playwright'
```

- Use `npm.cmd` instead of weakening PowerShell execution policies.
- Use `.\mvnw.cmd "-Dmaven.repo.local=D:\DevelopmentCaches\NaviPath-AI\maven" ...` inside `backend/` once `M00-BE-01` generates the wrapper.
- Keep machine-specific Windows installation paths out of committed `application.yml` or frontend source code.
- Use Spring profiles `local`, `test`, and `prod` in `application.yml`. Spring Boot does not auto-load `.env` files implicitly.

---

## 6. Mandatory Documentation Review

Before writing code, DDL, or configuration for any assigned module, the responsible agent **must** inspect:

1. `AGENTS.md` (this file)
2. `docs/DECISION_LOG.md` (verify approval status of all decisions touching the module)
3. `docs/EXECUTION_PLAN.md` (verify module order, dependencies, and deliverables)
4. `docs/ARCHITECTURE.md` and `docs/TECH_STACK.md`
5. `docs/PRODUCT_REQUIREMENTS.md` (traceable `FR-*` and `NFR-*` requirements)
6. Upstream engineering-owned contracts and status reports (`docs/DATABASE_SCHEMA.md`, `docs/DATA_DICTIONARY.md`, `docs/API_CONTRACT.md`, `docs/progress/*`).

---

## 7. Module Readiness Gate

Before starting any engineering module, verify all 10 criteria:

1. Explicit module authorization exists from the Project Owner / Central Governance.
2. Relevant central governance documents exist and are approved where required.
3. Required product/architecture decisions (`D*`, `T*`, `ADR-*`, `DEC-*`) are `APPROVED`.
4. Required predecessor modules are `ACCEPTED` (or required handoff is centrally reviewed).
5. Required database contracts exist (if applicable).
6. Required API contracts exist, or creating them is explicitly part of the current assignment.
7. Required environment configuration and credentials are available (never fabricated).
8. Required test infrastructure is available, or limitations are explicitly documented.
9. File ownership boundaries are verified.
10. No unresolved critical blocker prevents safe execution.

**Special M00 Rule:** `M00-DB-01`, `M00-BE-01`, and `M00-FE-01` are explicitly authorized to create their own team-owned baseline documents; those self-owned deliverables must not be treated as circular prerequisites.

If any prerequisite fails, **stop immediately**, mark the module `BLOCKED`, identify the missing artifact/owner, and escalate. Never fabricate another team's files to pass a gate.

---

## 8. Module Execution Protocol (10-Step Mandatory Process)

1. **Read Governance & Contracts:** Inspect `AGENTS.md`, `DECISION_LOG.md`, `EXECUTION_PLAN.md`, `PRODUCT_REQUIREMENTS.md`, `ARCHITECTURE.md`, `TECH_STACK.md`, and relevant upstream contracts.
2. **Inspect Workspace & Git State:** Run `git status --short --branch` and `git diff --stat`; verify available RAM and disk space.
3. **Verify Readiness Gate:** Confirm prerequisite modules are `ACCEPTED` and required decisions are `APPROVED`.
4. **Confirm Ownership & Scope:** Edit only files owned by your conversation and within authorized module scope.
5. **Contract First:** Update schemas (`DATABASE_SCHEMA.md`) or API specs (`API_CONTRACT.md`) before writing implementation.
6. **Implement Within Standards:** Enforce modular monolith boundaries, deterministic calculations before AI, and security/privacy rules.
7. **Execute Tests Honestly:** Run unit, security, integration, and E2E tests. Report real outcomes (`PASSED`, `FAILED`, `SKIPPED`, `BLOCKED`, `NOT APPLICABLE`). Never report unexecuted tests as passed.
8. **Update Documentation & Status:** Update team status reports (`docs/progress/*_STATUS.md`).
9. **Validate Cleanliness:** Ensure zero secrets, no unapproved files, no cache artifacts staged.
10. **Submit Standard Handoff Report:** Present the structured handoff report and stop. Await Project Owner acceptance.

---

## 9. Contract Change Procedure

If an inconsistency is discovered between approved requirements, architecture standards, DB contracts, API contracts, or source code:

1. Identify the exact inconsistency and affected artifacts.
2. Identify the responsible contract/decision owner.
3. Record the affected `ADR-*`, `DEC-*`, `D*`, and module IDs.
4. **Stop** the affected implementation immediately.
5. Submit a formal change proposal to Central Architecture and Governance / Project Owner.
6. Wait for explicit central approval before modifying higher-level documents or code.
7. Update the authoritative contracts first, then resume implementation.

---

## 10. Testing and Acceptance Standards

- **Testing Layers:** JUnit 5 / 6 unit tests, Mockito service tests, Spring MVC/Security tests (`MockMvc`), isolated MySQL repository/integration tests (`navipath_ai_test`), Flyway validation against MySQL, React/Vitest component tests, and Playwright E2E tests.
- **No H2 Pretense:** Never treat H2 MySQL compatibility mode as proof that MySQL 8.0 migrations or queries work.
- **Isolated Database Guard (`ADR-023`, `DEC-007`):** Tests must use explicit `test` profile configuration (`TEST_DB_URL`, `TEST_DB_USERNAME`, `TEST_DB_PASSWORD`) targeting `navipath_ai_test` (with user `navipath_test`), reject `navipath_ai`, and never fall back to dev credentials.
- **AI Mocking:** Mock Gemini/AI calls by default in automated builds; do not trigger live external AI API calls in CI/unit tests.
- **Test Status Vocabulary:** `PASSED`, `FAILED`, `SKIPPED`, `BLOCKED`, `NOT APPLICABLE`.
- **Honesty Rule:** Never mark unexecuted or unavailable-DB tests as `PASSED`. Mark DB-dependent tests `BLOCKED` or `SKIPPED` with exact reasons if `navipath_ai_test` is unavailable, and never disable assertions solely to achieve a green build.

---

## 11. Security, Privacy, and Secret Management (`ADR-010`–`ADR-017`, `DEC-006`, `DEC-011`)

- **Secrets:** Zero committed passwords, JWT secrets, API keys, `.env` files, or `application-local.*` files. No default secret fallbacks in `application.yml`. Never place secrets in `VITE_*` variables or frontend code.
- **Authentication & Tokens:** Stateless short-lived JWT access tokens (`Authorization: Bearer`, 15m TTL, held in **frontend memory only** — never `localStorage`/`sessionStorage`/JS-readable cookies).
- **Refresh Cookie (`NAVIPATH_REFRESH`):** `HttpOnly; SameSite=Lax; Path=/api/v1/auth` cookie (`Secure=true` in production, `false` allowed only in localhost dev profile), 7-day TTL, rotated atomically on `/api/v1/auth/refresh`, cryptographic hash stored in MySQL, reuse-family revocation on theft detection, and explicit logout revocation.
- **CSRF & CORS:** Cookie-dependent auth POST endpoints (`register`, `login`, `refresh`, `logout`) require SPA CSRF protection (`GET /api/v1/auth/csrf`, cookie `NAVIPATH_XSRF`, header `X-XSRF-TOKEN`). Explicit CORS origin (`http://localhost:5174` in dev), no wildcard origins with credentials.
- **Single-Flight Refresh:** Frontend Axios interceptor synchronizes concurrent `401` calls behind a single refresh lock.
- **Error Responses:** RFC 9457 `application/problem+json` (`type`, `title`, `status`, `detail`, `instance`, `code`, `traceId`, `errors[]`), **never wrapped in `{success, data}`** and never leaking stack traces, SQL, credentials, or secrets.
- **Success Responses:** `{ "success": true, "data": ..., "message": null, "meta": ..., "requestId": "..." }`.
- **Health Endpoint:** Expose only Spring Boot Actuator minimal `GET /actuator/health` (`show-details: never`, `show-components: never`, `probes.enabled: false`). Do not expose `/actuator/*` publicly, do not create duplicate `/api/v1/health`, and never call Gemini from health checks.
- **Precision:** Serialize MySQL `BIGINT` IDs as decimal strings in JSON to protect JavaScript 53-bit integer precision.
- **Timestamps:** ISO 8601 UTC (`YYYY-MM-DDTHH:mm:ssZ`).
- **Privacy & Safeguarding (`DEC-011`):** Enforce data minimization, informed consent notices, age-appropriate design (no public directories, no social feeds), PII stripping on Gemini prompts, defined data retention, and authenticated account-deletion workflows (`M07`).
- **Content Integrity (`DEC-008`):** Zero fabricated user profiles, mentor profiles, testimonials, placement statistics, salary forecasts, job guarantees, unverified URLs/fees, or skills inferred solely from job titles. Mentorship is strictly Coming Soon in v1.

---

## 12. Database Migration Restrictions (`ADR-018`–`ADR-023`, `DEC-007`)

- Only **Database Engineering** may create or modify files in `backend/src/main/resources/db/migration/` (`V1__...`, `V2__...`).
- **Flyway is the sole schema migration mechanism.** No `schema.sql`, no manual DDL drift, and Hibernate must enforce `spring.jpa.hibernate.ddl-auto: validate`.
- Never edit already-applied versioned migrations; create a new versioned migration instead.
- Disable Flyway `clean`; do not auto-repair migrations; do not enable `baseline-on-migrate` to mask unexpected schema state.
- Never drop, truncate, or reset `navipath_ai` without explicit project-owner authorization.
- Do not create database users or modify grants without explicit project-owner authorization.

---

## 13. Git Governance (`ADR-026`)

- Inspect repository state before starting work:
  ```powershell
  git status --short --branch
  git diff --stat
  ```
- **Never** run destructive Git commands (`reset --hard`, `clean -fd`, `push --force`, `checkout --`).
- **Never** use `git add .` indiscriminately. Stage only reviewed, owned, authorized files.
- **Never** stage, commit, push, pull, rebase, or switch branches without explicit authorization.
- **Commit Message Format:** `<type>(<module-id>): <description>` (e.g., `docs(m00-core-01): finalize central architectural governance`).
- Preserve existing uncommitted work from other teams; never commit caches, `target/`, `node_modules/`, secrets, or real user data.

---

## 14. Parallel Development Permissions (`ADR-028`, `DEC-010`)

- **Accelerated Engineering Permissions (Final Submission Day Authorized):**
  - **Database Engineering:** Authorized to begin foundation and schema design (`M00-DB-01`, `M01-DB-01`, `M04-DB-01`) immediately upon central governance acceptance.
  - **Backend Engineering:** Authorized to initialize its application structure, approved dependencies (Spring Boot 4.1.3 + Spring AI 2.0.3), Maven wrapper, and core security/infrastructure (`M00-BE-01`) in parallel with database design, without inventing database schemas or modifying database-owned migrations (`backend/src/main/resources/db/migration/`).
  - **Frontend Engineering:** Authorized to initialize React, Vite, Tailwind CSS, the design system, landing page, navigation, and page layouts (`M00-FE-01` through `FE-03`) in parallel, without waiting for every backend endpoint to be implemented.
  - **Frontend Integration Rule:** Frontend feature integration must strictly conform to approved API contracts (`docs/API_CONTRACT.md`). Any temporary mock data must be clearly identified and must never be presented as real integrated functionality.
  - **Resource Coordination:** Database migration execution and resource-intensive builds (Maven compile, Playwright suites) must remain coordinated to protect local Windows 11 memory.

- **Prohibited Parallel Work:** Concurrent writes to the same file, independent API contract edits, concurrent Flyway runs against `navipath_ai`, concurrent Git commits across overlapping changes, or unapproved stack upgrades.

---

## 15. Handoff Requirements

Every engineering module must conclude with a handoff report using the **24 mandatory fields** in [docs/EXECUTION_PLAN.md](docs/EXECUTION_PLAN.md#15-handoff-requirements) (`Module ID`, `Module Name`, `Responsible Conversation`, `Status`, `Governance Version`, `Approved Decision References`, `Prerequisites`, `Scope Implemented`, `Files Created`, `Files Modified`, `Database Changes`, `Migration Versions`, `API Contract Changes`, `Frontend Changes`, `Configuration Changes`, `Dependencies Added`, `Commands Executed`, `Tests Executed`, `Actual Test Results`, `Security Considerations`, `Known Issues`, `Remaining Blockers`, `Downstream Dependencies`, `Recommended Next Assignment`, plus DB/BE/FE specifics).

**Module Status Vocabulary:** `NOT STARTED` | `READY` | `IN PROGRESS` | `BLOCKED` | `IMPLEMENTED — REVIEW REQUIRED` | `ACCEPTED` | `DEFERRED`.

Only the Project Owner / Central Command may transition a module from `IMPLEMENTED — REVIEW REQUIRED` to `ACCEPTED`.

---

## 16. Stop Conditions

Stop immediately and report to the Project Owner / Central Governance if any of the following occurs:

- Any mandatory readiness-gate prerequisite or required `D*` / `ADR-*` / `DEC-*` approval is missing.
- An inconsistency exists between code, contracts, and central governance.
- Required database verification (`navipath_app` grants, charset/collation, timezone) fails or credentials are unavailable.
- Test execution risks targeting `navipath_ai` instead of `navipath_ai_test`.
- A dependency requires an unapproved major version upgrade or unsupported/EOL risk acceptance.
- Available RAM/disk is insufficient for safe builds.
- An external dataset, resource URL, institute claim, or AI integration lacks verification or provenance.

---

## 17. Explicitly Prohibited Actions

- Implementing features outside the currently authorized module or outside MVP scope (no payments, mentor marketplace/fake mentors, native mobile, employer recruiting, ML training, unsupported salary/placement predictions, scraping, or unrestricted chatbot).
- Creating or altering another conversation's owned files (including `backend/src/main/resources/db/migration/` by non-DB agents).
- Returning HTTP `200` for business errors, nesting RFC 9457 Problem Details inside `{success, data}`, or exposing JPA entities directly in REST responses.
- Storing JWT access tokens in `localStorage`/`sessionStorage`, exposing HttpOnly refresh cookies to JS, or disabling CSRF globally without cookie-safe architecture.
- Using `ddl-auto: update`/`create`/`create-drop` or bypassing Flyway.
- Fabricating dependency versions, test results, URLs, course fees, institutes, accreditations, skills from job titles alone, or approval dates.
- Modifying global Windows, Java, Node.js, Git, or MySQL system settings.
