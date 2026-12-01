# ARCHITECTURE & PRODUCT DECISION LOG — NAVIPATH AI

> **Document Status:** `IMPLEMENTED — REVIEW REQUIRED` (Module `M00-CORE-01`)
> **Baseline Date:** 2026-11-29
> **Owner:** Central Architecture and Governance Conversation
> **Governance Rule:** Only decisions explicitly authorized by the Project Owner may be marked `APPROVED`. Historical approval dates are never fabricated. Architectural decisions `DEC-006` through `DEC-011` and `ADR-001` through `ADR-032` have been ratified by the Project Owner and are recorded as `APPROVED`. `ADR-033` remains `DEFERRED`. Proposed product behaviors `D5–D7` remain `PROPOSED` (gated).

---

## 1. Decision Status Legend

| Status | Meaning |
|---|---|
| `APPROVED` | Explicitly authorized by the Project Owner |
| `PROPOSED` | Candidate architecture or product decision awaiting Project Owner approval |
| `DEFERRED` | Intentionally postponed beyond current baseline or MVP |
| `SUPERSEDED` | Replaced by a newer approved decision |
| `REJECTED` | Considered and declined |

---

## 2. Decision Summary Index

### 2.1 Product Decisions (`D1–D7`)

| ID | Title | Status | Affected Modules | Summary |
|---|---|---|---|---|
| `D1` | User Segmentation and Platform Entry Points | `APPROVED` | `M01`, `M02`, `M05`, `M06`, `M12` | Unified account for Discover, Switch, and Advance journeys |
| `D2` | User Profiling and Assessment Architecture | `APPROVED` | `M02`, `M03`, `M05`, `M06` | Six profile dimensions, RIASEC discovery test, 0–4 skill scale |
| `D3` | Learning Hub and Resource Intelligence | `APPROVED` | `M08`, `M11-B` | Verified curated MySQL catalog, deterministic ranking, no live web search in MVP |
| `D4` | Multidisciplinary Career Coverage | `APPROVED` | `M04`, `M05`, `M06`, `M08` | Coverage across 9 broad sectors beyond software/IT |
| `D5` | Career Goal Management and Comparison | `PROPOSED` | `M07`, `M09`, `M10`, `M12` | Active goal, saved alternatives, 3-career comparison (gated) |
| `D6` | Adaptive Roadmap Architecture | `PROPOSED` | `M09`, `M10`, `M11-B` | Phased roadmaps, milestones, safe adaptation (gated) |
| `D7` | AI Interaction and Intelligence Architecture | `PROPOSED` | `M11-A`, `M11-B`, `M12` | Contextual structured explanations, no general chatbot (gated) |

### 2.2 Technology Decisions (`T1–T5`)

| ID | Title | Status | Affected Modules | Summary |
|---|---|---|---|---|
| `T1` | Frontend Stack Baseline | `APPROVED` (`DEC-002`) | `M00-FE-01`..`M15` | React, Vite, JavaScript, HTML5, CSS3, Tailwind CSS, React Router, Context API, Axios, Chart.js, Lucide, Playwright |
| `T2` | Backend Runtime & Framework | `APPROVED` (`DEC-009`) | `M00-BE-01`..`M15` | Eclipse Temurin Java 21 LTS + Spring Boot 4.1.3 (upgraded from 3.5.16 per `ADR-003`) |
| `T3` | Database & Migration Baseline | `APPROVED` (`DEC-007`) | `M00-DB-01`..`M15` | MySQL Community Server 8.0.45, MySQL Connector/J 26.10.0, Flyway 12.4.0 in `db/migration/` |
| `T4` | AI Integration Baseline | `APPROVED` (`DEC-005`) | `M11-A`, `M11-B` | Spring AI 2.0.3 + Google Gemini (backend-exclusive) |
| `T5` | Authentication Crypto & QA Baseline | `APPROVED` (`DEC-006`) | `M00`–`M15` | BCrypt, Spring Security JWT / Nimbus JOSE 10.9.1, JUnit 6, Mockito 5, Playwright |

### 2.3 Architectural Decision Records (`ADR-001` through `ADR-033`)

| ID | Title | Status | Category | Cross-Ref Alias |
|---|---|---|---|---|
| `ADR-001` | Modular monolith architecture | `APPROVED` | System Structure | `DEC-001` |
| `ADR-002` | Java 21 LTS runtime | `APPROVED` | Runtime | `DEC-004`, `DEC-009` |
| `ADR-003` | Spring Boot 4.1.3 upgrade (3.5.16 SUPERSEDED) | `APPROVED` | Framework / Risk | `DEC-009` |
| `ADR-004` | Maven Wrapper and Apache Maven 3.9.16 | `APPROVED` | Build Tooling | `DEC-004` |
| `ADR-005` | Maven group ID (`com.navipath`) | `APPROVED` | Identity | — |
| `ADR-006` | Maven artifact ID (`navipath-backend`) | `APPROVED` | Identity | — |
| `ADR-007` | Java base package (`com.navipath.ai`) | `APPROVED` | Code Structure | — |
| `ADR-008` | Feature-oriented package structure | `APPROVED` | Code Structure | — |
| `ADR-009` | API versioning (`/api/v1`) | `APPROVED` | REST API | `DEC-006` |
| `ADR-010` | JWT access authentication | `APPROVED` | Security / Auth | `DEC-006` |
| `ADR-011` | BCrypt password hashing | `APPROVED` | Security / Auth | `DEC-006` |
| `ADR-012` | Bearer access-token in FE memory only | `APPROVED` | Security / Auth | `DEC-006` |
| `ADR-013` | HttpOnly refresh cookie `NAVIPATH_REFRESH` (7d, hash, reuse revocation) | `APPROVED` | Security / Auth | `DEC-006` |
| `ADR-014` | CSRF protection (`NAVIPATH_XSRF`, `X-XSRF-TOKEN`, `GET /api/v1/auth/csrf`) | `APPROVED` | Security / Auth | `DEC-006` |
| `ADR-015` | Success response envelope with `requestId` | `APPROVED` | REST API | `DEC-006` |
| `ADR-016` | RFC 9457 Problem Details (`application/problem+json`) | `APPROVED` | REST API / Errors | `DEC-006` |
| `ADR-017` | Actuator minimal health endpoint (`/actuator/health`) | `APPROVED` | Observability | `DEC-006` |
| `ADR-018` | Exclusive Flyway ownership in `backend/src/main/resources/db/migration/` | `APPROVED` | Database | `DEC-007` |
| `ADR-019` | Hibernate schema validation (`ddl-auto: validate`) | `APPROVED` | Database / JPA | `DEC-007` |
| `ADR-020` | Database naming conventions (`utf8mb4`, snake_case) | `APPROVED` | Database | `DEC-007` |
| `ADR-021` | Primary key strategy (`BIGINT AUTO_INCREMENT`, decimal strings for JS) | `APPROVED` | Database / API | `DEC-006` |
| `ADR-022` | UTC date and time handling (ISO 8601 UTC) | `APPROVED` | Database / API | `DEC-006` |
| `ADR-023` | Isolated MySQL testing (`navipath_ai_test`, user `navipath_test`) | `APPROVED` | Testing / DB | `DEC-007` |
| `ADR-024` | Environment and profile configuration (`local`, `test`, `prod`) | `APPROVED` | Configuration | `DEC-004` |
| `ADR-025` | Backend-exclusive AI provider abstraction (Spring AI 2.0.3, Gemini) | `APPROVED` | AI Architecture | `DEC-005` |
| `ADR-026` | Git governance (`<type>(<module-id>): <description>`) | `APPROVED` | Governance | — |
| `ADR-027` | Exclusive engineering ownership matrix | `APPROVED` | Governance | — |
| `ADR-028` | Controlled parallel development (sequential M00) | `APPROVED` | Execution | `DEC-010` |
| `ADR-029` | Database account separation (`navipath_app` vs `navipath_migrator`) | `APPROVED` | Database Security | `DEC-007` |
| `ADR-030` | Production same-origin reverse proxy & CORS | `APPROVED` | Deployment Security | `DEC-006`, `DEC-011` |
| `ADR-031` | Access (15m) and refresh (7d) token lifetimes | `APPROVED` | Security / Auth | `DEC-006` |
| `ADR-032` | Dependency version pinning and BOM governance | `APPROVED` | Build Governance | `DEC-009` |
| `ADR-033` | Microservices, message brokers, distributed caches, Testcontainers | `DEFERRED` | Deferred Infra | `DEC-001` |

---

## 3. Cross-Reference Mapping: `DEC-001` through `DEC-011`

The `DEC-*` identifiers introduced during staging review are preserved as authoritative cross-reference aliases pointing to the canonical `ADR-*`, `D*`, and `T*` records:

| Staged DEC ID | Staged Title | Canonical Decision Mapping | Ratified Status | Key Ratification Details |
|---|---|---|---|---|
| `DEC-001` | System Architecture (Modular Monolith) | `ADR-001`, `ADR-033` | `APPROVED` | Full-stack modular monolith; microservices/brokers deferred (`ADR-033`) |
| `DEC-002` | Frontend Architecture & Approved Libraries | `T1`, `ADR-032` | `APPROVED` | React + Vite + Tailwind + JS; no TypeScript/Redux/Next.js without approval |
| `DEC-003` | Development Ports (`5174`, `9091`, `3306`) | `T1`, `T2`, `T3` | `APPROVED` | Frontend 5174, Backend 9091, MySQL 3306 exclusively reserved |
| `DEC-004` | Development Environment & Toolchains | `T1`–`T5`, `ADR-002`, `ADR-004`, `ADR-024` | `APPROVED` | Windows 11 toolchains, project caches on D:\DevelopmentCaches\NaviPath-AI\ |
| `DEC-005` | Backend-Exclusive AI Integration | `T4`, `ADR-025`, `D7` | `APPROVED` | Gemini called only via backend Spring AI adapter; schema/catalog validation |
| `DEC-006` | API & Authentication Architecture | `ADR-009`–`ADR-017`, `ADR-021`, `ADR-022`, `ADR-030`, `ADR-031` | `APPROVED` | `/api/v1`, RFC 9457 errors, `/actuator/health`, memory JWT (15m), `NAVIPATH_REFRESH` (7d), `NAVIPATH_XSRF` CSRF, single-flight refresh |
| `DEC-007` | Flyway Migration Ownership & Location | `ADR-018`, `ADR-019`, `ADR-020`, `ADR-023`, `ADR-029` | `APPROVED` | Canonical path `backend/src/main/resources/db/migration/` owned exclusively by DB team; `ddl-auto: validate`; `navipath_ai_test` test DB |
| `DEC-008` | Content Integrity & Anti-Fabrication | `D3`, `FR-PROFILE-005`, `NFR-INT-001` | `APPROVED` | Zero fake mentors/profiles/claims; no skill inference from job titles alone |
| `DEC-009` | Technology Compatibility & Framework | `T2`, `ADR-003`, `ADR-032` | `APPROVED` | Upgraded to Spring Boot 4.1.3 + Spring AI 2.0.3; 3.5.16 marked `SUPERSEDED` |
| `DEC-010` | Central Authoritative Module Roadmap | `ADR-028`, PRD Section 11, Exec Plan | `APPROVED` | Canonical `M00`–`M15` product modules preserved; 31 work packages mapped in |
| `DEC-011` | Production, Privacy, Consent & Ops | `NFR-PRIV-*`, `ADR-029`, `ADR-030` | `APPROVED` | Privacy notices, age-appropriate design, PII stripping, account deletion |

---

## 4. Product Decision Details (`D1–D7`)

### `D1` — User Segmentation and Platform Entry Points
- **Status:** `APPROVED`
- **Decision Owner:** Project Owner
- **Decision:** Support three primary user entry points—`Discover My Career`, `Switch My Career`, and `Advance My Career`—under one unified user account and unified backend platform.
- **Consequences:** Prohibits building three disconnected apps or separate auth flows; `Switch` and `Advance` reuse the same career transition/skill-gap engine.

### `D2` — User Profiling and Assessment Architecture
- **Status:** `APPROVED`
- **Decision Owner:** Project Owner
- **Decision:** Use six profile dimensions (interests, educational background, existing skills, work preferences, career aspirations, practical constraints); use RIASEC as primary discovery interest assessment (optional when professionals have a defined target, recommended when exploring unfamiliar alternatives); use a documented `0–4` self-reported skill proficiency scale; exclude formal aptitude, clinical, or psychological diagnostic assessments in MVP.

### `D3` — Learning Hub and Resource Intelligence
- **Status:** `APPROVED`
- **Decision Owner:** Project Owner
- **Decision:** Base Learning Hub on a verified, curated MySQL catalog; require separate approval for any optional live web search integration; rank/filter resources deterministically while using Gemini only for explanations and approved personalization.

### `D4` — Multidisciplinary Career Coverage
- **Status:** `APPROVED`
- **Decision Owner:** Project Owner
- **Decision:** Span multiple career disciplines (Technology, Core Engineering, Business & Management, Finance, Marketing, Design, Healthcare, Education, Emerging & Sustainable Careers) rather than restricting NaviPath AI to software/IT.

### `D5` — Career Goal Management and Comparison
- **Status:** `PROPOSED` *(Pending formal project-owner approval)*
- **Decision Owner:** Project Owner
- **Candidate Scope:** Enforce one active career goal per user; allow saving alternative careers; allow side-by-side comparison of up to three careers; preserve progress across goal switches; manage goal lifecycle states (`M07`, `M09`, `M10`, `M12`).

### `D6` — Adaptive Roadmap Architecture
- **Status:** `PROPOSED` *(Pending formal project-owner approval)*
- **Decision Owner:** Project Owner
- **Candidate Scope:** Structure roadmaps into learning phases, milestones, prerequisites, verified resources, practical projects, and estimated learning effort; support progress-aware adaptation while preserving completed milestones and requiring explicit user confirmation for major roadmap changes (`M09`, `M10`, `M11-B`).

### `D7` — AI Interaction and Intelligence Architecture
- **Status:** `PROPOSED` *(General AI guidance established; detailed scope pending formal project-owner approval)*
- **Decision Owner:** Project Owner
- **Candidate Scope:** Contextual AI integration throughout NaviPath AI using structured JSON responses to explain deterministic analysis, explore career alternatives/transitions, personalize roadmaps, and explain learning resources—excluding an unrestricted standalone chatbot in the MVP (`M11-A`, `M11-B`, `M12`).

---

## 5. Technology Decision Details (`T1–T5`)

### `T1` — Frontend Stack Baseline
- **Status:** `APPROVED` (`DEC-002`)
- **Summary:** React.js, Vite, JavaScript (ES Modules), HTML5, CSS3, Tailwind CSS, React Router, Context API, Axios, Chart.js, `react-chartjs-2`, Lucide React, Playwright. No TypeScript, Redux, or Next.js without approval.

### `T2` — Backend Runtime and Framework Baseline
- **Status:** `APPROVED` (`DEC-009`)
- **Summary:** Eclipse Temurin Java 21 LTS + Spring Boot 4.1.3 family (Web MVC, Security, Data JPA, Hibernate 7.4.15, Validation, Actuator, Embedded Tomcat 11.0.27). Upgraded from 3.5.16 (`ADR-003`).

### `T3` — Database and Schema Migration Baseline
- **Status:** `APPROVED` (`DEC-007`)
- **Summary:** MySQL Community Server `8.0.45`, MySQL Connector/J `26.10.0`, Flyway `12.4.0` (`flyway-core` + `flyway-mysql`), MySQL Workbench `8.0.46`. Canonical migration path: `backend/src/main/resources/db/migration/`.

### `T4` — AI Integration Technology Baseline
- **Status:** `APPROVED` (`DEC-005`)
- **Summary:** Spring AI 2.0.3 (`spring-ai-bom:2.0.3`) + Google Gemini, operating strictly through backend services.

### `T5` — Authentication Cryptography & Testing Tooling Baseline
- **Status:** `APPROVED` (`DEC-006`)
- **Summary:** BCrypt (`spring-security-crypto`), Spring Security JWT / Nimbus JOSE `10.9.1`, JUnit Jupiter `6.0.3`, Mockito `5.23.0`, Playwright `1.65.1`.

---

## 6. Architectural Decision Records (`ADR-001` through `ADR-033`)

### `ADR-001` — Modular Monolith Architecture
- **Status:** `APPROVED` (`DEC-001`)
- **Decision:** Build NaviPath AI as a full-stack modular monolith (one React SPA + one Spring Boot backend + one MySQL database). Ensures ACID transactions and low operational overhead on local Windows 11 hardware.
- **Affected Modules:** All (`M00`–`M15`).

### `ADR-002` — Java 21 LTS Runtime
- **Status:** `APPROVED`
- **Decision:** Standardize backend compilation and runtime on Eclipse Temurin Java 21 LTS (`21.0.13.1+2-LTS` at `D:\DevelopmentTools\Java\jdk-21`).
- **Affected Modules:** `M00-BE-01`..`M15`.

### `ADR-003` — Spring Boot Framework Upgrade to 4.1.3
- **Status:** `APPROVED` (`DEC-009`)
- **Decision:** Upgrade backend framework to **Spring Boot 4.1.3** paired with **Spring AI 2.0.3**. Spring Boot 3.5.16 is marked `SUPERSEDED` due to OSS support ending on 2026-06-30. Spring Boot 4.1.3 provides active open-source security maintenance through July 31, 2027.
- **Consequences:** Backend inherits Spring Framework 7.0.11, Hibernate 7.4.15.Final, Flyway 12.4.0, and Tomcat 11.0.27. `pom.xml` must explicitly set `<java.version>21</java.version>` (as parent POM defaults to 17).
- **Affected Modules:** `M00-BE-01`..`M15`.

### `ADR-004` — Maven Wrapper and Apache Maven 3.9.16
- **Status:** `APPROVED`
- **Decision:** Target Apache Maven 3.9.16 via project-local Maven Wrapper (`mvnw` / `mvnw.cmd`), caching distributions under `D:\DevelopmentCaches\NaviPath-AI\maven-wrapper` and dependencies under `D:\DevelopmentCaches\NaviPath-AI\maven`.
- **Affected Modules:** `M00-BE-01`..`M15`.

### `ADR-005` — Maven Group ID
- **Status:** `APPROVED`
- **Decision:** Standardize Maven `groupId` on `com.navipath`.
- **Affected Modules:** `M00-BE-01`..`M15`.

### `ADR-006` — Maven Artifact ID
- **Status:** `APPROVED`
- **Decision:** Standardize backend Maven `artifactId` on `navipath-backend` with initial version `0.1.0-SNAPSHOT`.
- **Affected Modules:** `M00-BE-01`..`M15`.

### `ADR-007` — Java Base Package
- **Status:** `APPROVED`
- **Decision:** Standardize Java base package on `com.navipath.ai` with application entry point `com.navipath.ai.NaviPathApplication`.
- **Affected Modules:** `M00-BE-01`..`M15`.

### `ADR-008` — Feature-Oriented Package Structure
- **Status:** `APPROVED`
- **Decision:** Organize `com.navipath.ai` by business feature (`auth`, `user`, `profile`, `assessment`, `career`, `recommendation`, `transition`, `goal`, `learning`, `roadmap`, `progress`, `dashboard`, `ai`) plus shared infrastructure (`config`, `security`, `common/{api,exception,validation}`). Packages are created only when their authorized module begins.
- **Affected Modules:** `M00-BE-01`..`M15`.

### `ADR-009` — API Versioning (`/api/v1`)
- **Status:** `APPROVED` (`DEC-006`)
- **Decision:** Prefix all business REST API endpoints with `/api/v1`.
- **Affected Modules:** `M00-BE-01`, `M00-FE-01`, `M01`–`M15`.

### `ADR-010` — JWT Access Authentication
- **Status:** `APPROVED` (`DEC-006`)
- **Decision:** Use Spring Security supported JWT / Nimbus JOSE infrastructure (`HS256` signing baseline with `>= 256 bits` entropy secret). Validate `sub`, `iss`, `aud`, `exp`, `iat` claims strictly; omit sensitive profile PII.
- **Affected Modules:** `M01`–`M15`.

### `ADR-011` — BCrypt Password Hashing
- **Status:** `APPROVED` (`DEC-006`)
- **Decision:** Hash user credentials irreversibly using Spring Security's `BCryptPasswordEncoder`. Plaintext passwords are never stored, logged, or returned.
- **Affected Modules:** `M01`, `M14`.

### `ADR-012` — Bearer Access-Token Transport & In-Memory Storage
- **Status:** `APPROVED` (`DEC-006`)
- **Decision:** Transport access tokens via `Authorization: Bearer <access-token>` header and store them **exclusively in React JavaScript in-memory state**. Prohibit storage in `localStorage`, `sessionStorage`, or JS-accessible cookies.
- **Affected Modules:** `M00-BE-01`, `M00-FE-01`, `M01`–`M15`.

### `ADR-013` — HttpOnly Refresh-Token Cookie (`NAVIPATH_REFRESH`)
- **Status:** `APPROVED` (`DEC-006`)
- **Decision:** Issue high-entropy opaque refresh tokens via `HttpOnly; SameSite=Lax; Path=/api/v1/auth` cookie named `NAVIPATH_REFRESH` (`Secure=true` in production, `false` allowed only in explicit localhost dev profile). Persist cryptographic hashes in MySQL `refresh_tokens`, rotate atomically on `/api/v1/auth/refresh`, revoke token family on reuse detection, and clear cookie on logout.
- **Affected Modules:** `M01`, `M14`.

### `ADR-014` — CSRF Protection
- **Status:** `APPROVED` (`DEC-006`)
- **Decision:** Enforce Spring Security SPA-compatible CSRF protection on cookie-dependent auth POST routes (`register`, `login`, `refresh`, `logout`) via `GET /api/v1/auth/csrf`, cookie `NAVIPATH_XSRF`, and header `X-XSRF-TOKEN`. Keep stateless Bearer endpoints exempt.
- **Affected Modules:** `M00-BE-01`, `M00-FE-01`, `M01`, `M14`.

### `ADR-015` — Success Response Envelope with Request Correlation
- **Status:** `APPROVED` (`DEC-006`)
- **Decision:** Wrap successful business responses in `{ "success": true, "data": ..., "message": null, "meta": null, "requestId": "..." }`. Include 0-based pagination (`page=0`, `size=20`, `max 100`, allowlisted sorts).
- **Affected Modules:** `M00-BE-01`, `M00-FE-01`, `M01`–`M15`.

### `ADR-016` — RFC 9457 Problem Details for Error Responses
- **Status:** `APPROVED` (`DEC-006`)
- **Decision:** Return RFC 9457 `Content-Type: application/problem+json` (`type`, `title`, `status`, `detail`, `instance`, `code`, `traceId`, `errors[]`) on all business, validation, and security errors (`401`/`403`). Never wrap Problem Details inside `{success: false}` and never return HTTP 200 on errors.
- **Affected Modules:** `M00-BE-01`, `M00-FE-01`, `M01`–`M15`.

### `ADR-017` — Actuator Minimal Health Endpoint
- **Status:** `APPROVED` (`DEC-006`)
- **Decision:** Expose only Spring Boot Actuator minimal `GET /actuator/health` (`show-details: never`, `show-components: never`, `probes.enabled: false`). Do not expose `/actuator/*` publicly, do not create duplicate `/api/v1/health`, and never invoke Gemini from health checks.
- **Affected Modules:** `M00-BE-01`, `M00-INT-01`, `M14`, `M15`.

### `ADR-018` — Exclusive Flyway Migration Ownership
- **Status:** `APPROVED` (`DEC-007`)
- **Decision:** The exclusive canonical path for Flyway SQL migrations is `backend/src/main/resources/db/migration/` (`V1__...`, `V2__...`), owned exclusively by Database Engineering. Backend Engineering preserves them during `M00-BE-01`, reads them for JPA entity alignment, but never authors or modifies them. Zero duplicate migration directories (`database/migrations/` must NOT exist).
- **Affected Modules:** `M00-DB-01`, `M00-BE-01`, `M01`–`M15`.

### `ADR-019` — Hibernate Schema Validation
- **Status:** `APPROVED` (`DEC-007`)
- **Decision:** Configure `spring.jpa.hibernate.ddl-auto: validate` and `spring.sql.init.mode: never` across all profiles. Flyway is the sole source of DDL migrations.
- **Affected Modules:** `M00-BE-01`, `M01`–`M15`.

### `ADR-020` — Database Naming Conventions
- **Status:** `APPROVED` (`DEC-007`)
- **Decision:** Standardize on InnoDB storage engine, `utf8mb4` charset (`utf8mb4_0900_ai_ci` collation), lowercase `snake_case` for all table/column/index/FK identifiers, explicit foreign keys, and unique constraints.
- **Affected Modules:** `M00-DB-01`, `M01`–`M15`.

### `ADR-021` — Primary Key Strategy
- **Status:** `APPROVED` (`DEC-006`)
- **Decision:** Use `BIGINT AUTO_INCREMENT` surrogate primary keys in MySQL. Serialize numeric database IDs exposed to JavaScript as decimal strings to prevent JS 53-bit integer precision loss.
- **Affected Modules:** `M00-DB-01`, `M00-BE-01`, `M01`–`M15`.

### `ADR-022` — UTC Date and Time Handling
- **Status:** `APPROVED` (`DEC-006`)
- **Decision:** Store all timestamps in UTC (`created_at`, `updated_at`, token expirations) and serialize API dates/timestamps in ISO 8601 UTC (`YYYY-MM-DDTHH:mm:ssZ`).
- **Affected Modules:** `M00-DB-01`, `M00-BE-01`, `M00-FE-01`, `M01`–`M15`.

### `ADR-023` — Isolated MySQL Testing (`navipath_ai_test`)
- **Status:** `APPROVED` (`DEC-007`)
- **Decision:** Architecture approved to provision isolated `navipath_ai_test` schema with dedicated user `navipath_test` in `M00-DB-01`. Dedicated `test` profile configuration (`TEST_DB_URL`, `TEST_DB_USERNAME`, `TEST_DB_PASSWORD`) rejects runs targeting `navipath_ai`. Disallow H2 as proof of MySQL migrations.
- **Affected Modules:** `M00-DB-01`, `M00-BE-01`, `M01`–`M15`.

### `ADR-024` — Environment and Profile Configuration
- **Status:** `APPROVED` (`DEC-004`)
- **Decision:** Use `application.yml` with explicit `local`, `test`, and `prod` profiles. Standardized 17-variable backend contract + `VITE_API_BASE_URL`. Zero committed or default secrets.
- **Affected Modules:** `M00-BE-01`, `M00-FE-01`, `M15`.

### `ADR-025` — Backend-Exclusive AI Provider Abstraction
- **Status:** `APPROVED` (`DEC-005`)
- **Decision:** Encapsulate Gemini behind a replaceable Spring AI 2.0.3 adapter interface (`M11-A`). Enforce structured JSON schema validation, catalog ID validation, timeouts, bounded retries, rate limiting, and deterministic fallbacks. Gemini is never called from the browser.
- **Affected Modules:** `M00-BE-01` (doc baseline), `M11-A`, `M11-B`, `M14`.

### `ADR-026` — Git Governance
- **Status:** `APPROVED`
- **Decision:** Require workspace/git inspection before starting work. Prohibit unauthorized commits/pushes/rebases/destructive commands and blind `git add .`. Standardize commit messages on `<type>(<module-id>): <description>`.
- **Affected Modules:** All (`M00`–`M15`).

### `ADR-027` — Exclusive Engineering Ownership
- **Status:** `APPROVED`
- **Decision:** Enforce the strict directory and file write-ownership matrix across Central, Database, Backend, and Frontend conversations. Cross-team reads permitted; cross-team writes prohibited without explicit exception.
- **Affected Modules:** All (`M00`–`M15`).

### `ADR-028` — Controlled Parallel Development
- **Status:** `APPROVED` (`DEC-010`)
- **Decision:** Keep `M00` foundation strictly sequential (`CORE-01 → DB-01 → BE-01 → FE-01 → INT-01`). Feature module parallel work requires explicit central authorization, non-overlapping ownership, and verified hardware resources.
- **Affected Modules:** All (`M00`–`M15`).

### `ADR-029` — Database Account Separation
- **Status:** `APPROVED` (`DEC-007`, `DEC-011`)
- **Decision:** Verify `navipath_app` runtime DML grants in `M00-DB-01`. Target production architecture separates a controlled migration DDL account (`navipath_migrator`) from minimal runtime DML account (`navipath_app`).
- **Affected Modules:** `M00-DB-01`, `M15`.

### `ADR-030` — Production Same-Origin Topology & CORS
- **Status:** `APPROVED` (`DEC-006`, `DEC-011`)
- **Decision:** Explicit CORS allowlist (`http://localhost:5174`) in dev. Production requires HTTPS same-origin reverse-proxy topology routing static assets (`/`) and Spring Boot (`/api/v1/*`) under one origin, enabling `HttpOnly; SameSite=Lax` cookies seamlessly.
- **Affected Modules:** `M00-BE-01`, `M00-FE-01`, `M01`, `M15`.

### `ADR-031` — Access and Refresh Token Lifetimes
- **Status:** `APPROVED` (`DEC-006`)
- **Decision:** Set access token TTL to **15 minutes** (`JWT_ACCESS_TTL = PT15M`) and refresh session lifetime to **7 days** (`REFRESH_TOKEN_TTL = P7D`). Single-flight transparent refresh ensures uninterrupted active sessions.
- **Affected Modules:** `M01`, `M14`.

### `ADR-032` — Dependency Version Pinning and BOM Governance
- **Status:** `APPROVED` (`DEC-009`)
- **Decision:** Rely on Spring Boot BOM (`spring-boot-dependencies:4.1.3`) and Spring AI BOM (`spring-ai-bom:2.0.3`) without unapproved overrides. Pin frontend dependencies via `package-lock.json` in `M00-FE-01`. Prohibit unapproved extras (Lombok, MapStruct, Swagger/OpenAPI, H2, Testcontainers, Redis, Kafka).
- **Affected Modules:** `M00-BE-01`, `M00-FE-01`, `M11-A`, `M14`.

### `ADR-033` — Microservices, Message Brokers, Distributed Caches, and Testcontainers
- **Status:** `DEFERRED` (`DEC-001`)
- **Decision:** Defer microservices, message brokers (Kafka/RabbitMQ), distributed caches (Redis), container orchestration, and Docker-based Testcontainers beyond the MVP baseline. Isolated testing uses real local MySQL `navipath_ai_test` (`ADR-023`).
- **Affected Modules:** All (`M00`–`M15`).
