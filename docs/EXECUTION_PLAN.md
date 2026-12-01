# ENGINEERING EXECUTION PLAN — NAVIPATH AI

> **Document Status:** `IMPLEMENTED — REVIEW REQUIRED` (Module `M00-CORE-01`)
> **Baseline Date:** 2026-11-29
> **Owner:** Central Architecture and Governance Conversation
> **Roadmap Ratification (`DEC-010`):** Reconciles canonical product modules (`M00` through `M15`, 21 execution units) with the staged 31-assignment breakdown mapped as work packages. Foundation sequence and deterministic-before-AI ordering are preserved.

---

## 1. Project Execution Strategy

NaviPath AI executes through phased, contract-first delivery across four specialized Antigravity engineering conversations, anchored by explicit readiness gates, strict file ownership boundaries, deterministic-before-AI module sequencing, and isolated MySQL verification.

Key strategic principles:
1. **Sequential Foundation (`M00`):** Establish governance, schema, backend foundation, and frontend foundation sequentially during `M00` with zero circular prerequisites.
2. **Deterministic Before AI:** Build deterministic domain engines (`M02`–`M06`, `M08`, `M10`) before layering contextual AI explanations (`M11-A`, `M11-B`).
3. **Gated Scope:** Gate scope-sensitive features (`M07` on `D5`, `M09` on `D6`, `M11-A`/`M11-B` on `D7`) behind explicit Project Owner approvals.
4. **Honest Readiness & Verification:** Never bypass readiness gates or testing integrity to meet target schedules.

---

## 2. Engineering Conversation Ownership

| Conversation | Primary Scope | Canonical Contract / Output Responsibility |
|---|---|---|
| **Central Architecture and Governance** | Governance, requirements, system architecture, tech standards, execution order, ADR log, acceptance reviews | `AGENTS.md`, `docs/PRODUCT_REQUIREMENTS.md`, `docs/ARCHITECTURE.md`, `docs/TECH_STACK.md`, `docs/EXECUTION_PLAN.md`, `docs/DECISION_LOG.md`, `docs/progress/CORE_STATUS.md`; initial baseline `docs/API_CONTRACT.md` |
| **Database Engineering** | MySQL verification, normalized relational design, Flyway migrations (`db/migration/`), data dictionary, isolated test DB | `database/`, `backend/src/main/resources/db/migration/`, `docs/DATABASE_SCHEMA.md`, `docs/DATA_DICTIONARY.md`, `docs/progress/DATABASE_STATUS.md` |
| **Backend Engineering** | Spring Boot modular monolith, REST APIs (`/api/v1`), Spring Security/JWT/CSRF, deterministic engines, Spring AI adapter | `backend/` (except `db/migration/`), `docs/API_CONTRACT.md` (exclusive ownership after handoff), `docs/AI_ARCHITECTURE.md`, `docs/progress/BACKEND_STATUS.md` |
| **Frontend Engineering** | React + Vite SPA, Tailwind UI/UX design system, Axios memory-auth client, accessibility, Playwright E2E | `frontend/`, `docs/UI_UX_GUIDELINES.md`, `docs/USER_FLOWS.md`, `docs/progress/FRONTEND_STATUS.md` |

*Final Authority:* The Project Owner (supported by ChatGPT Central Command) holds exclusive authority to approve `PROPOSED` decisions, authorize modules, accept deliverables, and approve contract changes.

---

## 3. Directory and File Ownership Matrix

| Owner | Exclusive Files / Directories |
|---|---|
| **Central Architecture & Governance** | `AGENTS.md`, `docs/PRODUCT_REQUIREMENTS.md`, `docs/ARCHITECTURE.md`, `docs/TECH_STACK.md`, `docs/EXECUTION_PLAN.md`, `docs/DECISION_LOG.md`, `docs/progress/CORE_STATUS.md`; initial creation of `docs/API_CONTRACT.md` |
| **Database Engineering** | `database/`, `backend/src/main/resources/db/migration/`, `docs/DATABASE_SCHEMA.md`, `docs/DATA_DICTIONARY.md`, `docs/progress/DATABASE_STATUS.md` |
| **Backend Engineering** | `backend/` (**excluding** `backend/src/main/resources/db/migration/`), `docs/API_CONTRACT.md` *(exclusive ownership after baseline handoff)*, `docs/AI_ARCHITECTURE.md`, `docs/progress/BACKEND_STATUS.md` |
| **Frontend Engineering** | `frontend/`, `docs/UI_UX_GUIDELINES.md`, `docs/USER_FLOWS.md`, `docs/progress/FRONTEND_STATUS.md` |
| **Centrally Controlled Root/Shared** | `README.md`, `.gitignore`, `.env.example`, `scripts/` |

---

## 4. Current Readiness Status

Baseline status at completion of `M00-CORE-01` documentation implementation (`2026-11-29`):

| Conversation / Module | Current Status | Rationale & Remaining Gates |
|---|---|---|
| **Central Governance (`M00-CORE-01`)** | `IMPLEMENTED — REVIEW REQUIRED` | All 8 canonical governance documents reconciled and installed; awaiting Project Owner review and acceptance. |
| **Database Engineering (`M00-DB-01`)** | `READY` (Pending Central Review) | Unblocks immediately upon Project Owner acceptance of `M00-CORE-01`. Requires authenticated verification of `navipath_app` grants, charset, collation, timezone, and `navipath_ai_test` provisioning readiness. |
| **Backend Engineering (`M00-BE-01`)** | `BLOCKED` | Blocked on: (1) `M00-CORE-01` acceptance, (2) `M00-DB-01` schema handoff. Ready with ratified Spring Boot 4.1.3 + Spring AI 2.0.3 baseline. |
| **Frontend Engineering (`M00-FE-01`)** | `BLOCKED` | Blocked on: (1) `M00-CORE-01` acceptance, (2) `M00-BE-01` baseline contract handoff. Ready with ratified React/Vite/Tailwind stack. |

---

## 5. Accelerated Foundation Execution (`M00`)

Under the **Accelerated Execution Authorization (Final Submission Day)**, the foundation sequence transitions from strictly sequential to coordinated parallel foundation bring-up:

```text
M00-CORE-01 (ACCEPTED)
  ├── Database Engineering: M00-DB-01 (DB verification, schema docs & Flyway baseline in db/migration/)
  ├── Backend Engineering:  M00-BE-01 (Spring Boot 4.1.3 skeleton, wrapper, security & infrastructure in parallel)
  └── Frontend Engineering: M00-FE-01..03 (React 19, Vite 8, Tailwind v4, design system, layouts in parallel)
       └── Coordinated Smoke Integration: M00-INT-01 (FE 5174 <-> BE 9091 <-> MySQL 3306)
```

---

## 6. Authoritative Module Inventory (`21 Execution Units`)

NaviPath AI decomposes delivery into **21 execution units** spanning product modules `M00` through `M15`:

| Order | Module ID | Name | Mandatory Dependencies | Status |
|---:|---|---|---|---|
| 1 | `M00-CORE-01` | Central Governance & Architecture | Environment preparation | `IMPLEMENTED — REVIEW REQUIRED` |
| 2 | `M00-DB-01` | Database Foundation | `M00-CORE-01` `ACCEPTED`, `DEC-007` | `READY` (pending central review) |
| 3 | `M00-BE-01` | Backend Foundation | `M00-CORE-01` & `M00-DB-01` handoff, `DEC-006`, `DEC-009` | `BLOCKED` |
| 4 | `M00-FE-01` | Frontend Foundation | `M00-CORE-01` & `M00-BE-01` contract handoff, `DEC-002` | `BLOCKED` |
| 5 | `M00-INT-01` | Foundation Integration | `M00-DB-01`, `M00-BE-01`, `M00-FE-01` | `NOT STARTED` |
| 6 | `M01` | Authentication & Session Management | `M00-INT-01` integration gate, `DEC-006` | `NOT STARTED` |
| 7 | `M02` | User Profiles & Onboarding | `M01`, `D1`, `D2`, `DEC-008` | `NOT STARTED` |
| 8 | `M03` | Career Assessment Engine (RIASEC) | `M02`, `D2` | `NOT STARTED` |
| 9 | `M04` | Career Knowledge Base | `M00-DB-01`, `D4`, `DEC-008` | `NOT STARTED` |
| 10 | `M05` | Career Discovery and Matching | `M02`, `M03`, `M04`, `D2`, `D4` | `NOT STARTED` |
| 11 | `M06` | Career Transition and Advancement | `M02`, `M04`, `D1`, `D2`, `D4` | `NOT STARTED` |
| 12 | `M07` | Career Goal Management | `M05`, `M06`, **`D5` approval** | `NOT STARTED` |
| 13 | `M11-A` | AI Foundation & Career Explanations | `M05`, `M06`, **`D7` approval**, `DEC-005` | `NOT STARTED` |
| 14 | `M08` | Learning Hub | `M04`, `M06`, `D3`, `DEC-008` | `NOT STARTED` |
| 15 | `M09` | Adaptive Roadmaps | `M06`, `M07`, `M08`, **`D6` approval** | `NOT STARTED` |
| 16 | `M10` | Progress and Career Passport | `M07`, `M08`, `M09`, `DEC-008` | `NOT STARTED` |
| 17 | `M11-B` | Roadmap & Learning AI Workflows | `M08`, `M09`, `M10`, **`D7` approval**, `DEC-005` | `NOT STARTED` |
| 18 | `M12` | Dashboard and UX Integration | `M01`–`M11-B` | `NOT STARTED` |
| 19 | `M13` | Mentorship Coming Soon | `M00-FE-01`, `DEC-008` | `NOT STARTED` |
| 20 | `M14` | Integration, Testing and Security | `M01`–`M13`, `DEC-011` | `NOT STARTED` |
| 21 | `M15` | Documentation & Deployment Preparation | `M14` acceptance gate, `DEC-011` | `NOT STARTED` |

---

## 7. Master Dependency Graph

```mermaid
flowchart TD
    CORE["M00-CORE-01 (Central Governance)"] --> DB["M00-DB-01 (Database Foundation)"]
    DB --> BE["M00-BE-01 (Backend Foundation)"]
    BE --> FE["M00-FE-01 (Frontend Foundation)"]
    DB --> M04["M04 (Career Knowledge Base)"]
    FE --> M13["M13 (Mentorship Coming Soon)"]
    DB --> INT["M00-INT-01 (Foundation Integration)"]
    BE --> INT
    FE --> INT

    INT --> M01["M01 (Authentication)"]
    M01 --> M02["M02 (Profiles & Onboarding)"]
    M02 --> M03["M03 (RIASEC Assessment)"]
    M02 --> M05["M05 (Career Discovery)"]
    M03 --> M05
    M04 --> M05
    M02 --> M06["M06 (Transition & Advancement)"]
    M04 --> M06

    M05 --> M07["M07 (Goal Management, D5 Gate)"]
    M06 --> M07
    M05 --> M11A["M11-A (AI Career Explanations, D7 Gate)"]
    M06 --> M11A

    M04 --> M08["M08 (Learning Hub)"]
    M06 --> M08

    M06 --> M09["M09 (Adaptive Roadmaps, D6 Gate)"]
    M07 --> M09
    M08 --> M09

    M07 --> M10["M10 (Progress & Career Passport)"]
    M08 --> M10
    M09 --> M10

    M08 --> M11B["M11-B (AI Roadmap & Learning, D7 Gate)"]
    M09 --> M11B
    M10 --> M11B

    M07 --> M12["M12 (Dashboard & UX Integration)"]
    M10 --> M12
    M11A --> M12
    M11B --> M12

    M12 --> M14["M14 (Integration, Testing & Security)"]
    M13 --> M14
    M14 --> M15["M15 (Docs & Deployment Prep)"]
```

---

## 8. Reconciliation Mapping: Canonical Modules vs Staged Work Packages (`DEC-010`)

The 31 assignments in the staged breakdown map cleanly into the canonical 16 product modules (`M00`–`M15`):

| Canonical Product Module | Canonical Execution Units | Staged Work Package IDs | Scope Description |
|---|---|---|---|
| `M00` — Foundation | `M00-CORE-01`, `M00-DB-01`, `M00-BE-01`, `M00-FE-01`, `M00-INT-01` | `M00-CORE-01`, `M00-DB-01`, `M00-BE-01`, `M00-FE-01`, `M00-FE-02`, `M00-FE-03` | Central governance, DB verification/Flyway baseline, Spring Boot 4.1.3 skeleton, React/Vite scaffold, UI design system, application shell, smoke integration |
| `M01` — Authentication | `M01` | `M01-DB-01`, `M01-BE-01`, `M01-FE-01` | User registration, login, JWT in memory, `NAVIPATH_REFRESH` cookie, CSRF `NAVIPATH_XSRF`, single-flight refresh |
| `M02` — Profiles & Onboarding | `M02` | `M02-DB-01`, `M02-BE-01`, `M02-FE-01` | Journey selection, student & professional profiling, explicit `0–4` skill inventory |
| `M03` — Assessment Engine | `M03` | `M03-DB-01`, `M03-BE-01`, `M03-FE-01` | 60-question RIASEC test, progress saving, deterministic scoring, top-3 Holland Code |
| `M04` — Career Knowledge Base | `M04` | `M04-DB-01` | Career Sector → Domain → Role → Skills taxonomy, support tiers, provenance tracking |
| `M05` — Career Discovery | `M05` | `M04-BE-01`, `M04-FE-01` | Deterministic career matching (Interest Compatibility, Skill Readiness, Pathway Feasibility), 3-role comparison |
| `M06` — Career Transition | `M06` | `M04-BE-02`, `M04-FE-02` | Transferable, improvable, and missing skills gap analysis, prerequisite ordering, readiness indicator |
| `M07` — Career Goal Management | `M07` | `M04-BE-01` (goals), `M04-FE-01` (goals) | Active goal setting, saved alternatives, goal switching with progress preservation (`D5` gated) |
| `M11-A` — AI Career Guidance | `M11-A` | `M04-BE-03` | Backend-only Spring AI 2.0.3 adapter, structured JSON explanations, catalog validation, fallbacks (`D7` gated) |
| `M08` — Learning Hub | `M08` | `M05-DB-01` (part), `M05-BE-01` (part), `M05-FE-01` (part) | Curated verified course/institute catalog, deterministic filtering, bookmarks, manual completions |
| `M09` — Adaptive Roadmaps | `M09` | `M05-DB-01` (part), `M05-BE-01` (part), `M05-FE-01` (part) | Phased roadmap generation, milestones, projects, safe adaptation (`D6` gated) |
| `M10` — Progress & Passport | `M10` | `M06-DB-01` (part), `M06-BE-01` (part), `M06-FE-01` (part) | Milestone tracking, Career Passport, self-reported vs completed vs project competence distinction |
| `M11-B` — AI Roadmap Workflows | `M11-B` | `M05-BE-01` (AI part) | Contextual roadmap and resource study explanations via Gemini (`D7` gated) |
| `M12` — Dashboard & UX | `M12` | `M06-BE-01` (dash), `M06-FE-01` (dash) | Aggregated journey-aware execution dashboard |
| `M13` — Mentorship Coming Soon | `M13` | `M07-FE-01` (preview part) | Informational Coming Soon view, safeguarding principles |
| `M14` — Integration & Security | `M14` | `M07-BE-01`, `M07-DB-01`, `M07-INT-01` | Account deletion (`NFR-PRIV-004`), security audit, WCAG a11y testing, Playwright E2E, MySQL test DB validation |
| `M15` — Deployment Preparation | `M15` | `M07-INT-01` (release gate) | Production HTTPS reverse proxy configuration, operational runbooks, final release sign-off |

---

## 9. Seven-Day Development Target

| Day | Target Scope |
|---|---|
| Day 1 | `M00` (`CORE-01`, `DB-01`, `BE-01`, `FE-01`, `INT-01`) and `M01` (Authentication) |
| Day 2 | `M02` (Profiles & Onboarding) and `M03` (RIASEC Assessment) |
| Day 3 | `M04` (Career KB), `M05` (Discovery), and `M06` (Transition & Advancement) |
| Day 4 | `M07` (Goal Management) and `M11-A` (AI Career Explanations) |
| Day 5 | `M08` (Learning Hub), `M09` (Roadmaps), `M10` (Passport), `M11-B` (AI Roadmaps) |
| Day 6 | `M12` (Dashboard), `M13` (Mentorship Coming Soon), cross-module integration |
| Day 7 | `M14` (Security, Testing, Account Deletion) and `M15` (Deployment Readiness) |

**Governance Rule:** The 7-day target is a **planning horizon, not a release guarantee**. Never waive acceptance criteria, security checks, or isolated tests to hit a daily target.

---

## 10. Database-Backend-Frontend Execution Workflow

For every standard feature module (`M01`–`M13`), follow this sequence:

```text
Central Requirement Approval
  → Database Design Proposal
  → Backend API Contract Proposal
  → Cross-Contract Consistency Review
  → Approved Database Migration (backend/src/main/resources/db/migration/)
  → Backend Implementation & Service Tests
  → Frontend Implementation & Component Tests
  → Integration Testing (Playwright / MockMvc)
  → Handoff Review
  → Central Acceptance
```

---

## 11. Accelerated Parallel Development Permissions (`Final Submission Day Authorized`)

### Authorized Accelerated Parallel Work
- **Database Engineering:** Authorized to begin foundation and schema design (`M00-DB-01`, `M01-DB-01`, `M04-DB-01`) immediately upon central governance acceptance.
- **Backend Engineering:** Authorized to initialize its application structure, approved dependencies (Spring Boot 4.1.3 + Spring AI 2.0.3), Maven wrapper, and core security/infrastructure (`M00-BE-01`) in parallel with database design, without inventing database schemas or modifying database-owned migrations (`backend/src/main/resources/db/migration/`).
- **Frontend Engineering:** Authorized to initialize React, Vite, Tailwind CSS, the design system, landing page, navigation, and page layouts (`M00-FE-01` through `FE-03`) in parallel, without waiting for every backend endpoint to be implemented.
- **Frontend Integration Rule:** Frontend feature integration must strictly conform to approved API contracts (`docs/API_CONTRACT.md`). Any temporary mock data must be clearly identified and must never be presented as real integrated functionality.
- **Resource Coordination:** Database migration execution and resource-intensive builds (Maven compile, Playwright suites) must remain coordinated to protect local Windows 11 memory.

### Deadline MVP Priorities
Prioritize delivery in this sequence:
1. Authentication (`M01`).
2. Student and professional onboarding (`M02`).
3. RIASEC career assessment (`M03`).
4. Career discovery & matching (`M04`/`M05`).
5. Career transition and advancement skill-gap analysis (`M06`).
6. Gemini AI explanations with deterministic fallback (`M11-A`, `M11-B`).
7. Personalized adaptive roadmaps (`M09`).
8. Verified learning resources catalog (`M08`).
9. Dashboard and basic progress tracking (`M10`, `M12`).
10. Mentorship Coming Soon preview (`M13`).

*Deferred Scope Policy:* Advanced non-essential capabilities (e.g. multi-semester planning, complex external analytics, custom institute scraping) are deferred where necessary to guarantee an end-to-end working MVP. Approved requirements are not removed; deferred items are recorded with traceability.

### Prohibited Parallel Work
- Concurrent edits to the same file or `API_CONTRACT.md`.
- Concurrent Flyway migrations against `navipath_ai`.
- Concurrent Git commits or unapproved stack upgrades.
- Modifying database-owned migrations by non-database agents.

---

## 12. Mandatory Readiness Gates (10 Criteria)

Every conversation must verify all 10 conditions before starting any assigned module:
1. Explicit module authorization from the Project Owner / Central Command.
2. Required central governance documents exist and are approved.
3. Required product/architecture decisions (`D*`, `T*`, `ADR-*`, `DEC-*`) are `APPROVED`.
4. Mandatory predecessor modules have reached `ACCEPTED` (or cleared handoff).
5. Required database contracts exist (where DB applies).
6. Required API contracts exist, or authoring them is part of the assignment.
7. Required environment configuration and credentials are verified.
8. Required test infrastructure is verified (or `BLOCKED`/`SKIPPED` boundaries documented).
9. File ownership boundaries are verified.
10. No unresolved critical blocker prevents safe execution.

**Special M00 Exception:** Self-owned deliverables (`M00-DB-01` creating `DATABASE_SCHEMA.md`, `M00-BE-01` creating initial backend configs, `M00-FE-01` creating frontend configs) must not be treated as circular prerequisites.

---

## 13. Module-Specific Deliverables

| Module | Mandatory Deliverables |
|---|---|
| `M00-CORE-01` | `AGENTS.md`, `docs/PRODUCT_REQUIREMENTS.md`, `docs/ARCHITECTURE.md`, `docs/TECH_STACK.md`, `docs/API_CONTRACT.md` (baseline skeleton), `docs/EXECUTION_PLAN.md`, `docs/DECISION_LOG.md`, `docs/progress/CORE_STATUS.md` |
| `M00-DB-01` | Authenticated check of `navipath_app` grants/charset/collation/timezone; test DB readiness (`navipath_ai_test`); `docs/DATABASE_SCHEMA.md`, `docs/DATA_DICTIONARY.md`, `docs/progress/DATABASE_STATUS.md`; Flyway baseline in `backend/src/main/resources/db/migration/` |
| `M00-BE-01` | Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/`), `backend/pom.xml` (Spring Boot 4.1.3), `NaviPathApplication.java`, `config/`, `security/`, `common/`, `application.yml`, Actuator `/actuator/health`, exclusive ownership of `docs/API_CONTRACT.md`, `docs/AI_ARCHITECTURE.md` (baseline), `docs/progress/BACKEND_STATUS.md` |
| `M00-FE-01` | `frontend/package.json` + `package-lock.json`, Vite proxy (`/api` → `9091`), Tailwind setup, Axios memory-token/CSRF/single-flight client, `docs/UI_UX_GUIDELINES.md`, `docs/USER_FLOWS.md`, `docs/progress/FRONTEND_STATUS.md` |
| `M00-INT-01` | End-to-end local connectivity verification (FE `5174` ↔ BE `9091` ↔ MySQL `3306` health/CORS/CSRF smoke suite) |
| `M01`–`M13` | Coordinated DB Flyway migration (`Vn__*.sql`) + schema docs, Backend feature module (`controller/service/repository/entity/dto/mapper`) + `API_CONTRACT.md` updates + tests, Frontend routes/pages/components + `USER_FLOWS.md` updates + tests |
| `M14` | Full integration, account deletion workflow (`NFR-PRIV-004`), security audit, WCAG a11y audit, Playwright E2E suite, MySQL test DB migration validation |
| `M15` | Production HTTPS reverse proxy configuration, operational runbooks, deployment checklist, release sign-off |

---

## 14. Testing Requirements

1. **Test Layers:**
   - JUnit Jupiter unit tests (no DB).
   - Mockito service unit tests.
   - Spring MVC Test (`MockMvc` for CSRF, CORS, JWT, ownership, RFC 9457).
   - Real isolated MySQL `8.0.45` tests (`navipath_ai_test` with user `navipath_test`).
   - Flyway migration validation against `navipath_ai_test`.
   - React component tests (Vitest + RTL).
   - Playwright end-to-end tests.
2. **Test Status Vocabulary:** `PASSED`, `FAILED`, `SKIPPED`, `BLOCKED`, `NOT APPLICABLE`.
3. **Guardrails:** Never run destructive tests against `navipath_ai`. Never cite H2 as proof of MySQL migration validity. Mock AI calls by default in automated builds.

---

## 15. Handoff Requirements

Every completed or blocked module assignment must emit a structured handoff report using **all 24 mandatory fields**:

```text
Module ID:
Module Name:
Responsible Conversation:
Status:
Governance Version:
Approved Decision References:
Prerequisites:
Scope Implemented:
Files Created:
Files Modified:
Database Changes:
Migration Versions:
API Contract Changes:
Frontend Changes:
Configuration Changes:
Dependencies Added:
Commands Executed:
Tests Executed:
Actual Test Results:
Security Considerations:
Known Issues:
Remaining Blockers:
Downstream Dependencies:
Recommended Next Assignment:
```

Plus team-specific details (exact schema DDL/JPA mappings for DB; endpoints/DTOs/RFC 9457 codes for BE; routes/components/a11y for FE).

---

## 16. Central Acceptance Process

1. Engineering conversation completes deliverables and submits Standard Handoff Report with status `IMPLEMENTED — REVIEW REQUIRED`.
2. Central Architecture & Governance (and Project Owner) reviews cross-document consistency, ownership boundaries, security posture, and test evidence.
3. Only upon explicit Project Owner approval does module status transition to `ACCEPTED`.
4. Downstream modules remain blocked until predecessor acceptance.

---

## 17. Git Checkpoint Strategy (`ADR-026`)

- Inspect `git status --short --branch` and `git diff --stat` before work.
- Never stage, commit, push, pull, or switch branches without explicit authorization.
- Never use `git add .` blindly; stage only reviewed files belonging to the authorized module.
- **Commit Format:** `<type>(<module-id>): <description>` (e.g., `docs(m00-core-01): finalize central architectural governance`).

---

## 18. Resource Management

- Hardware baseline: Windows 11, `2.20 GB` free RAM observed, `16.19 GB` free on `C:`, `107.68 GB` free on `D:`.
- Reverify free RAM before heavy builds.
- Execute Maven, Vite, and Playwright builds **sequentially**.
- Keep all tool caches on `D:\DevelopmentCaches\NaviPath-AI\`.

---

## 19. Module Status Vocabulary

- `NOT STARTED`
- `READY`
- `IN PROGRESS`
- `BLOCKED`
- `IMPLEMENTED — REVIEW REQUIRED`
- `ACCEPTED`
- `DEFERRED`

**Current Status of `M00-CORE-01`:** **`IMPLEMENTED — REVIEW REQUIRED`** (awaiting Project Owner review and acceptance; not self-marked `ACCEPTED`).

---

## 20. Recommended Next Assignment

1. **Immediate Project Owner Action:** Review and accept `M00-CORE-01` reconciled governance deliverables.
2. **Next Authorized Engineering Module:**
   - Assign **`M00-DB-01` (Database Foundation)** to **Database Engineering**:
     - Perform authenticated check of `navipath_ai` (`navipath_app` grants, charset `utf8mb4`, collation, UTC timezone).
     - Report isolated test DB readiness (`navipath_ai_test`).
     - Publish `docs/DATABASE_SCHEMA.md`, `docs/DATA_DICTIONARY.md`, `docs/progress/DATABASE_STATUS.md`, and Flyway baseline in `backend/src/main/resources/db/migration/`.
3. **Keep `M00-BE-01` and `M00-FE-01` Blocked** until `M00-DB-01` handoff and `M00-BE-01` contract handoff are satisfied.
