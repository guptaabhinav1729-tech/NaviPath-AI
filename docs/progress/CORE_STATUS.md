# CENTRAL GOVERNANCE STATUS REPORT — `M00-CORE-01`

> **Module ID:** `M00-CORE-01` (Governance Reconciliation, Ratification, and Installation)
> **Status:** `IMPLEMENTED — REVIEW REQUIRED` *(Installed in `D:\Projects\NaviPath-AI\`; Awaiting Central Acceptance)*
> **Baseline Date:** 2026-11-29
> **Owning Conversation:** Central Architecture and Governance

---

## 1. Executive Summary

Module `M00-CORE-01` has reconciled the original repository governance baseline (`D:\Projects\NaviPath-AI\`, 6 documents) and the revised staged governance baseline (`D:\Projects\NaviPath-AI-Governance\`, 8 documents), incorporated all project-owner architectural ratifications (`DEC-006` through `DEC-011`), upgraded the backend framework to **Spring Boot 4.1.3 + Spring AI 2.0.3**, completed a non-destructive SHA-256 verified backup, authored candidate documents, and installed an authoritative 8-file governance baseline into `D:\Projects\NaviPath-AI\`.

No application code, database migrations, credentials, or Git commits were executed.

---

## 2. Reconciled Governance Files Installed (`D:\Projects\NaviPath-AI\`)

| File Path | Description | Lines | Status |
|---|---|---:|---|
| `AGENTS.md` | Primary operational rulebook across all 4 engineering conversations | ~290 | `IMPLEMENTED — REVIEW REQUIRED` |
| `docs/PRODUCT_REQUIREMENTS.md` | Canonical PRD (`FR-*`, `NFR-*`, privacy, a11y, anti-fabrication, acceptance) | ~390 | `IMPLEMENTED — REVIEW REQUIRED` |
| `docs/ARCHITECTURE.md` | Modular monolith architecture, auth/CSRF/CORS, Flyway, AI isolation, diagrams | ~550 | `IMPLEMENTED — REVIEW REQUIRED` |
| `docs/TECH_STACK.md` | Technology stack, verified runtimes, Spring Boot 4.1.3 + Spring AI 2.0.3 matrix | ~320 | `IMPLEMENTED — REVIEW REQUIRED` |
| `docs/API_CONTRACT.md` | Authoritative REST API contract skeleton handed off to Backend Engineering | ~170 | `IMPLEMENTED — REVIEW REQUIRED` |
| `docs/EXECUTION_PLAN.md` | Authoritative execution roadmap reconciling 21 execution units & 31 work packages | ~420 | `IMPLEMENTED — REVIEW REQUIRED` |
| `docs/DECISION_LOG.md` | Canonical decision register (`ADR-001`..`033`, `D1`..`D7`, `T1`..`T5`, `DEC-001`..`011`) | ~700 | `IMPLEMENTED — REVIEW REQUIRED` |
| `docs/progress/CORE_STATUS.md` | This central governance tracking report | ~110 | `IMPLEMENTED — REVIEW REQUIRED` |

---

## 3. Key Architectural Decisions Ratified

1. **`DEC-006` (API & Security):** REST prefix `/api/v1`, success envelope with `requestId`, RFC 9457 Problem Details (`application/problem+json`), Spring Boot Actuator `/actuator/health` (minimal, unwrapped), memory-only JWT access tokens (15m TTL), `NAVIPATH_REFRESH` HttpOnly cookie (7d TTL, Lax, Path=/api/v1/auth, Secure=true in prod), `NAVIPATH_XSRF` CSRF cookie + header `X-XSRF-TOKEN`, single-flight refresh interceptor, explicit dev CORS `http://localhost:5174`, production same-origin reverse proxy.
2. **`DEC-007` (Flyway Ownership & Location):** Exclusive canonical path `backend/src/main/resources/db/migration/` owned exclusively by Database Engineering. Zero duplicate migration directories. `ddl-auto: validate`. Test DB `navipath_ai_test` with user `navipath_test` approved architecture.
3. **`DEC-008` (Content Integrity):** Zero fabricated user/mentor profiles, placement stats, salary claims, course fees, or job-title-only skill inference. Mentorship strictly Coming Soon in v1.
4. **`DEC-009` (Technology Compatibility):** Approved upgrade to **Spring Boot 4.1.3 + Spring AI 2.0.3** (OSS support through 2027-07-31). Spring Boot 3.5.16 marked `SUPERSEDED`. Full dependency matrix verified directly via Maven Central.
5. **`DEC-010` (Module Roadmap Reconciliation):** Canonical product module IDs `M00` through `M15` preserved; staged 31-assignment breakdown mapped as work packages.
6. **`DEC-011` (Privacy, Consent & Production):** Privacy notices, age-appropriate design, PII stripping on AI prompts, data retention, and account-deletion workflows embedded throughout.

---

## 4. Downstream Engineering Readiness

| Engineering Conversation | Status | Unblock Prerequisites |
|---|---|---|
| **Database Engineering (`M00-DB-01`)** | `READY` (Pending Central Review) | Unblocks immediately upon Project Owner acceptance of `M00-CORE-01`. Must perform authenticated check of `navipath_app` grants, charset, collation, timezone, and report `navipath_ai_test` readiness. |
| **Backend Engineering (`M00-BE-01`)** | `BLOCKED` | Blocked on: (1) `M00-CORE-01` acceptance, (2) `M00-DB-01` schema handoff. Ready with ratified Spring Boot 4.1.3 + Spring AI 2.0.3 baseline. |
| **Frontend Engineering (`M00-FE-01`)** | `BLOCKED` | Blocked on: (1) `M00-CORE-01` acceptance, (2) `M00-BE-01` baseline contract handoff. Ready with ratified React/Vite/Tailwind stack. |
