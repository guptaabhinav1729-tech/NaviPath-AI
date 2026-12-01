# SYSTEM ARCHITECTURE — NAVIPATH AI

> **Document Status:** `IMPLEMENTED — REVIEW REQUIRED` (Module `M00-CORE-01`)
> **Baseline Date:** 2026-11-29
> **Owner:** Central Architecture and Governance Conversation
> **Governance Rule:** Central Architecture defines structural, security, integration, and persistence standards. Detailed table DDL belongs to Database Engineering (`docs/DATABASE_SCHEMA.md`), concrete REST endpoints belong to Backend Engineering (`docs/API_CONTRACT.md`), and UI flows belong to Frontend Engineering (`docs/USER_FLOWS.md`).

---

## 1. Architecture Overview

**NaviPath AI** is designed as a **full-stack modular monolith** (`ADR-001`, `DEC-001`) combining:

- A client-side **React + Vite Single-Page Application (SPA)** served locally on port `5174`.
- A **Spring Boot REST API** modular monolith running on Java 21 LTS and port `9091` under base path `/api/v1` (`ADR-002`, `ADR-003`, `DEC-006`, `DEC-009`).
- A **MySQL 8.0.45** relational database (`navipath_ai`) on port `3306`, managed exclusively via versioned **Flyway** SQL migrations in `backend/src/main/resources/db/migration/` (`ADR-018`, `DEC-007`).
- A **replaceable Spring AI 2.0.3 adapter** integrating **Google Gemini** (`M11`) strictly as an explanation and personalization layer over deterministic domain engines (`ADR-025`, `DEC-005`).

---

## 2. Architecture Rationale

The modular monolith (`ADR-001`) is selected for MVP execution because it provides:

1. **Cohesive Domain Boundaries:** Clean Java feature packages enforce separation of concerns across auth, profiling, RIASEC assessment, career knowledge base, matching, transition analysis, goals, learning hub, roadmaps, progress, and AI without distributed network serialization overhead.
2. **ACID Transactional Integrity:** User profiles, assessment submissions, refresh-token rotation/revocation, career goals, and progress milestones share strong relational consistency within one MySQL schema.
3. **Operational Simplicity on Local Hardware:** Fits constrained Windows 11 development environments without microservices, message brokers, distributed caches, or container orchestration (`ADR-033`).
4. **Evolution Path:** Explicit service-layer interfaces allow future extraction of independent workloads (such as AI processing or catalog ingestion) only if separately justified and approved.

---

## 3. System Context Diagram

```mermaid
flowchart TD
    Browser["User Browser"] -->|"HTTP/HTTPS on localhost:5174"| FE["React + Vite SPA (port 5174)"]
    FE -->|"HTTPS/JSON in Prod; HTTP /api proxy on localhost:9091"| BE["Spring Boot Modular Monolith (port 9091)"]
    subgraph Backend["Spring Boot REST API (/api/v1 & /actuator/health)"]
        Sec["SecurityFilterChain (JWT Bearer, Refresh Cookie, CSRF, CORS)"]
        Mods["Business Feature Modules (Deterministic Engines)"]
        AIAdapter["AI Provider Adapter (Spring AI, Gated to M11)"]
        JPA["Spring Data JPA / Hibernate (ddl-auto: validate)"]
        Sec --> Mods
        Mods --> JPA
        Mods --> AIAdapter
    end
    BE --- Backend
    JPA -->|"JDBC / Flyway Migrations"| DB[("MySQL 8.0.45 navipath_ai (localhost:3306)")]
    AIAdapter -->|"HTTPS Structured JSON (Server-Side Only)"| Gemini["Google Gemini API"]
```

- Local development communicates over HTTP on `localhost` (`http://localhost:5174` → `http://localhost:9091`).
- Public deployment **must** terminate and enforce **HTTPS** using a same-origin reverse proxy (`ADR-030`, `DEC-011`).
- Microservices, message brokers (Kafka/RabbitMQ), distributed caches (Redis), and container orchestration are **not authorized** in the MVP baseline (`ADR-033`).

---

## 4. Frontend Architecture (`T1`, `DEC-002`)

- **Framework & Build:** React + Vite SPA using JavaScript (`ES Modules`), HTML5, CSS3, and Tailwind CSS.
- **Forbidden Substitutions:** No TypeScript, Redux, Next.js, or alternative meta-frameworks without explicit Project Owner approval.
- **State & Routing:** React Router for client-side navigation and React Context API for authenticated session and application state.
- **HTTP & Auth Client:** Axios configured with:
  - Vite dev proxy forwarding `/api` requests to `http://localhost:9091` while preserving the `/api` path.
  - `baseURL: '/api/v1'`.
  - `withCredentials: true` for cookie-dependent authentication calls (`/api/v1/auth/*`).
  - **In-memory access token store only** (never `localStorage`, `sessionStorage`, source code, `VITE_*` vars, or JS-readable cookies) (`ADR-012`, `DEC-006`).
  - **Single-flight refresh interceptor** preventing concurrent `/api/v1/auth/refresh` storms when multiple API calls receive `401` (`DEC-006`).
  - **CSRF token handling** bootstrapping `GET /api/v1/auth/csrf` (cookie `NAVIPATH_XSRF`) and attaching `X-XSRF-TOKEN` on protected state-changing auth requests (`ADR-014`, `DEC-006`).
  - `X-Request-Id` header handling for request correlation (`DEC-006`).
- **Visualization & Icons:** `Chart.js` + `react-chartjs-2` for RIASEC/readiness charts (with accessible text/table alternatives, `NFR-A11Y-001`) and `Lucide React` for UI iconography.
- **Security Boundary Rule:** Frontend route guards improve UX only; they are **never** an authorization boundary.

---

## 5. Backend Modular Architecture

Each domain feature module organizes code internally by technical layer while encapsulating its own persistence entities and exposing explicit service interfaces or DTOs to peer modules:

```text
feature/
├── controller/   # HTTP mapping, @Valid DTO binding, ResponseEntity envelopes
├── service/      # Business rules, deterministic scoring, @Transactional boundaries, ownership checks
├── repository/   # Spring Data JPA interfaces
├── entity/       # JPA persistent entities (never exposed directly in API responses)
├── dto/          # Immutable/validated request and response API records/classes
└── mapper/       # Explicit Entity <-> DTO transformations
```

### Module Relationship Diagram

```mermaid
flowchart LR
    API["Controllers (/api/v1/*)"] --> Auth["auth & user (M01)"]
    API --> Profile["profile (M02)"]
    API --> Assess["assessment (M03)"]
    API --> Career["career (M04)"]
    API --> Rec["recommendation (M05)"]
    API --> Trans["transition (M06)"]
    API --> Goal["goal (M07, D5 Gate)"]
    API --> Learn["learning (M08)"]
    API --> Road["roadmap (M09, D6 Gate)"]
    API --> Prog["progress (M10)"]
    API --> Dash["dashboard (M12)"]

    Rec --> Profile
    Rec --> Assess
    Rec --> Career
    Trans --> Profile
    Trans --> Career
    Goal --> Career
    Goal --> Trans
    Learn --> Career
    Road --> Goal
    Road --> Trans
    Road --> Learn
    Prog --> Goal
    Prog --> Learn
    Prog --> Road
    Dash --> Goal
    Dash --> Prog
    Dash --> Road

    Rec -.->|"M11-A (D7)"| AI["ai (Spring AI 2.0.3 Adapter)"]
    Trans -.->|"M11-A (D7)"| AI
    Road -.->|"M11-B (D7)"| AI
    Learn -.->|"M11-B (D7)"| AI
```

**Modular Coupling Rules:**
- Avoid circular package dependencies.
- Keep `common/` strictly restricted to cross-cutting infrastructure (`api/`, `exception/`, `validation/`).
- Do not expose JPA entities directly through controller return types.
- Manage database transaction boundaries (`@Transactional`) at the service layer, keeping external Gemini AI calls **outside** open DB write transactions.

---

## 6. Java Package & Build Conventions

- **Base Package (`ADR-007`):** `com.navipath.ai`
- **Application Entry Point (`ADR-008`):** `com.navipath.ai.NaviPathApplication`
- **Maven Coordinates (`ADR-005`, `ADR-006`):** `groupId: com.navipath`, `artifactId: navipath-backend`, `version: 0.1.0-SNAPSHOT`

Target full-lifecycle package structure:
```text
com.navipath.ai
├── NaviPathApplication.java
├── config/
├── security/
├── common/
│   ├── api/
│   ├── exception/
│   └── validation/
├── auth/
├── user/
├── profile/
├── assessment/
├── career/
├── recommendation/
├── transition/
├── goal/
├── learning/
├── roadmap/
├── progress/
├── dashboard/
└── ai/
```

**Foundation Initialization Rule (`M00-BE-01`):** Create only the packages needed for `M00-BE-01` (`NaviPathApplication.java`, `config/`, `security/`, `common/api/`, `common/exception/`, `common/validation/`). **Do not create empty speculative business packages (`auth/`, `career/`, `ai/`, etc.) during foundation setup.** Feature packages are created when their authorized module begins.

---

## 7. Domain Module Boundaries

| Package | Authorized Module | Core Responsibility |
|---|---|---|
| `config`, `security`, `common.*` | `M00-BE-01` | Profiles, CORS/CSRF/JWT filter baseline, envelope/RFC 9457 handling, Actuator security, shared validation |
| `auth`, `user` | `M01` | Registration, login, JWT issuance, opaque refresh rotation/reuse revocation, logout, account identity |
| `profile` | `M02` | Six-dimension onboarding, student/professional fields, explicit `0–4` skill inventory |
| `assessment` | `M03` | 60-item RIASEC session, validation, duplicate guard, deterministic scoring, top-3 Holland Code |
| `career` | `M04` | Sector → Domain → Role → Required Skills taxonomy, support tiers, representative transitions |
| `recommendation` | `M05` | Deterministic career discovery matching (Interest Compatibility, Skill Readiness, Pathway Feasibility) |
| `transition` | `M06` | Shared switch & advancement engine: transferable/missing/improvable skills, prioritized gaps, readiness coverage |
| `goal` | `M07` (`D5` gated) | Active career goal, saved alternatives, up to 3-career comparison, goal switching |
| `learning` | `M08` | Verified Learning Hub catalog, institutes/programs, deterministic filtering, bookmarks, manual completion |
| `roadmap` | `M09` (`D6` gated) | Phased learning roadmaps, milestones, prerequisites, resources/projects, safe progress-aware adaptation |
| `progress` | `M10` | Milestone/project tracking, Career Passport, self-reported vs completed vs project-demonstrated status |
| `ai` | `M11-A` / `M11-B` (`D7` gated) | Replaceable AI adapter, structured JSON validation, catalog ID validation, fallback logic |
| `dashboard` | `M12` | Aggregated user execution overview across active goal, readiness, roadmap, and passport |

---

## 8. REST API Standards (`ADR-009`, `DEC-006`)

- **Base Path (`ADR-009`):** All business APIs use `/api/v1/...`.
- **Contract Ownership:** Backend Engineering defines and maintains concrete endpoints, DTO schemas, query parameters, and error codes in `docs/API_CONTRACT.md` (handed off from Central Governance baseline).
- **Serialization Standards:**
  - JSON property naming: `camelCase`.
  - Large numeric DB IDs (`BIGINT`): serialize as **decimal strings** where JavaScript `Number.MAX_SAFE_INTEGER` precision risk exists.
  - Dates: ISO 8601 (`YYYY-MM-DD`).
  - Timestamps: UTC ISO 8601 (`YYYY-MM-DDTHH:mm:ssZ`).
  - Enums: documented stable uppercase identifiers.
- **Pagination & Sorting:**
  - Zero-based page indexing (`page=0`).
  - Default page size: `20`; maximum page size: `100`.
  - Strict allowlist of sortable fields per endpoint (`400` on unallowlisted fields).
- **Validation:** Bean Validation (`@Valid`) mandatory on incoming DTOs.

### HTTP Status Code Conventions

| Status | Meaning |
|---|---|
| `200` | Successful retrieval or update |
| `201` | Successful resource creation |
| `204` | Successful operation without response body |
| `400` | Malformed request or field validation error |
| `401` | Missing, expired, or invalid authentication |
| `403` | Insufficient authorization or failed CSRF validation |
| `404` | Resource not found (or hidden due to ownership boundary where appropriate) |
| `409` | State conflict or duplicate operation |
| `429` | Rate limit exceeded |
| `500` | Unexpected internal server failure |
| `503` | Unavailable dependency or service |

**Rule:** Never return HTTP `200` for failed business operations merely because the response body is JSON.

---

## 9. Response and Error Conventions (`ADR-015`, `ADR-016`, `DEC-006`)

### 9.1 Success Envelope (`ADR-015`, `DEC-006`)

```json
{
  "success": true,
  "data": {
    "example": "value"
  },
  "message": null,
  "meta": null,
  "requestId": "req-7b1f0c82-..."
}
```

### 9.2 Paginated Success Envelope

```json
{
  "success": true,
  "data": [],
  "message": null,
  "meta": {
    "page": 0,
    "size": 20,
    "totalElements": 0,
    "totalPages": 0
  },
  "requestId": "req-7b1f0c82-..."
}
```

### 9.3 Error Responses — RFC 9457 Problem Details (`ADR-016`, `DEC-006`)

All error responses from controllers and security exception handlers must return `Content-Type: application/problem+json`:

```json
{
  "type": "about:blank",
  "title": "Validation failed",
  "status": 400,
  "detail": "One or more request fields are invalid.",
  "instance": "/api/v1/example",
  "code": "VALIDATION_ERROR",
  "traceId": "req-7b1f0c82-...",
  "errors": [
    {
      "field": "email",
      "message": "Invalid email format."
    }
  ]
}
```

**Prohibitions:**
- **Never** wrap RFC 9457 Problem Details inside `{ "success": false, "data": ... }`.
- **Never** expose Java stack traces, SQL queries with sensitive data, database credentials, internal exception messages, or authentication secrets.
- Always map Spring Security `401` (`AuthenticationEntryPoint`) and `403` (`AccessDeniedHandler` / CSRF failure) to the same `application/problem+json` contract.

---

## 10. Authentication and Authorization Architecture (`DEC-006`)

- **Framework:** Spring Security `SecurityFilterChain`.
- **Hybrid Session Reality:** Access control on business endpoints uses stateless JWT bearer validation, while session continuity relies on **stateful MySQL-persisted refresh sessions** supporting atomic rotation, revocation, and reuse detection.
- **Password Security (`ADR-011`):** BCrypt hashing via `BCryptPasswordEncoder`.
- **Default-Deny Authorization:** Deny all routes unless explicitly permitted (`permitAll()` restricted to approved public endpoints such as `/actuator/health`, `/api/v1/auth/csrf`, `/api/v1/auth/register`, `/api/v1/auth/login`, `/api/v1/auth/refresh`, `/api/v1/auth/logout`, and explicitly approved public read endpoints in `API_CONTRACT.md`).
- **Ownership Enforcement:** Every user-owned resource must verify `resource.userId == authenticatedUserId` at the service or repository query layer.
- **No MVP Admin Portal:** Do not design or expose an administrative dashboard without explicit scope approval.

---

## 11. JWT Access-Token Architecture (`ADR-010`, `ADR-012`, `ADR-031`)

- **Transport (`ADR-012`):** `Authorization: Bearer <access-token>`.
- **Access TTL (`ADR-031`):** `15 minutes`.
- **Cryptographic Implementation (`ADR-010`):** Use Spring Security's supported JWT / Nimbus JOSE infrastructure with an `HS256` signing baseline (secret `JWT_SECRET` having `>= 256` bits entropy).
- **Mandatory Claim Validation:** Enforce `HS256` algorithm and validate `sub`, `iss` (`JWT_ISSUER`), `aud` (`JWT_AUDIENCE`), `exp`, and `iat`.
- **Minimal Claims:** Include only minimal identity claims; **never** embed sensitive profile details, passwords, or PII in JWT payloads.
- **Frontend Storage:** Hold access tokens exclusively in **JavaScript memory**. Recover sessions across page reloads via the `HttpOnly` refresh cookie flow.
- **Logout Limitation:** Because access tokens are stateless, an issued JWT remains accepted until its short (`<=15m`) expiration even after logout revokes the refresh session.

---

## 12. Refresh-Token Lifecycle (`ADR-013`, `ADR-031`, `DEC-006`)

Refresh tokens use high-entropy opaque tokens persisted **only as a cryptographic hash** in MySQL, transported via a backend-issued `HttpOnly` cookie named **`NAVIPATH_REFRESH`**:

```text
Cookie Name: NAVIPATH_REFRESH
HttpOnly:    true
Secure:      true in HTTPS environments (false permitted ONLY under explicit localhost dev profile)
SameSite:    Lax
Path:        /api/v1/auth
Domain:      omitted unless explicitly required
Max-Age:     7 days (REFRESH_TOKEN_TTL = P7D)
```

- **Rotation & Compromise Detection:**
  1. Successful `POST /api/v1/auth/refresh` atomically marks the presented token rotated/used, issues a fresh opaque token in the same token family, and updates the `NAVIPATH_REFRESH` cookie.
  2. Presentation of a **previously revoked/rotated token** triggers reuse detection, immediately **revoking the entire token family** in MySQL and rejecting the request with `401`.
  3. `POST /api/v1/auth/logout` revokes the active refresh token/family in MySQL and emits a `Set-Cookie` clearing `NAVIPATH_REFRESH` with **identical `Path`, `SameSite`, and `Secure` attributes**.

### Authentication & Refresh Sequence Diagram

```mermaid
sequenceDiagram
    actor User
    participant SPA as "React SPA (Memory Token)"
    participant API as "Spring Boot Auth Controller"
    participant DB as "MySQL (refresh_tokens)"

    User->>SPA: Submit credentials or load app
    SPA->>API: GET /api/v1/auth/csrf
    API-->>SPA: Set NAVIPATH_XSRF cookie + X-XSRF-TOKEN header
    SPA->>API: POST /api/v1/auth/login (X-XSRF-TOKEN + credentials)
    API->>DB: Store hashed refresh token (new family)
    API-->>SPA: 200 OK { accessToken } + Set-Cookie (NAVIPATH_REFRESH)

    SPA->>API: GET /api/v1/profile (Authorization: Bearer accessToken)
    API-->>SPA: 200 OK (or 401 when accessToken expired)

    Note over SPA,API: Single-flight refresh lock prevents duplicate refresh calls
    SPA->>API: POST /api/v1/auth/refresh (NAVIPATH_REFRESH cookie + X-XSRF-TOKEN)
    API->>DB: Atomically validate hash, mark old rotated, save new hash
    alt Token valid and unrevoked
        API-->>SPA: 200 OK { newAccessToken } + Set-Cookie (rotated NAVIPATH_REFRESH)
    else Revoked token reused (Compromise detected)
        API->>DB: Revoke entire token family
        API-->>SPA: 401 application/problem+json + Clear NAVIPATH_REFRESH cookie
    end
```

---

## 13. CSRF & CORS Policy (`ADR-014`, `ADR-030`, `DEC-006`)

- **CSRF Protection:** Enforced on cookie-dependent auth POST routes (`register`, `login`, `refresh`, `logout`) using:
  - Bootstrap endpoint: `GET /api/v1/auth/csrf`
  - Cookie: `NAVIPATH_XSRF` (`SameSite=Lax`, `Path=/`, readable by JS)
  - Request header: `X-XSRF-TOKEN`
- **Stateless Exemption:** Stateless business routes authenticated solely via `Authorization: Bearer` headers do not require CSRF cookies.
- **Allowed Development Origin:** `http://localhost:5174` (explicit allowlist; **never** `*` when `allowCredentials=true`).
- **Production Topology (`ADR-030`, `DEC-011`):** Route SPA and `/api/v1/*` through a **same-origin reverse proxy** (or compatible same-site HTTPS topology), allowing `SameSite=Lax` cookies without cross-origin cookie complications.

---

## 14. Database Architecture (`T3`, `ADR-018`–`ADR-023`, `DEC-007`)

- **Engine & Schema:** MySQL Community Server `8.0.45`, InnoDB storage engine, schema `navipath_ai` (`localhost:3306`).
- **Canonical Schema Owner:** Database Engineering exclusively owns DDL design, `docs/DATABASE_SCHEMA.md`, and `docs/DATA_DICTIONARY.md`.
- **Flyway Migration Path (`ADR-018`, `DEC-007`):** `backend/src/main/resources/db/migration/` (`V1__...`, `V2__...`). Zero duplicate migration folders (`database/migrations/` must NOT exist).
- **Hibernate Validation (`ADR-019`):**
  ```yaml
  spring:
    jpa:
      hibernate:
        ddl-auto: validate
    sql:
      init:
        mode: never
  ```
- **Isolated Testing Schema (`ADR-023`, `DEC-007`):** `navipath_ai_test` with dedicated user `navipath_test`. Pre-execution safety check rejects tests against `navipath_ai`.
- **Conventions (`ADR-020`–`ADR-022`):** Lowercase `snake_case`, `utf8mb4` charset (`utf8mb4_0900_ai_ci` collation), `BIGINT AUTO_INCREMENT` PKs, explicit FKs and unique constraints, UTC ISO 8601 timestamps.

---

## 15. Backend-Mediated AI Architecture (`ADR-025`, `DEC-005`)

AI capabilities follow a **deterministic-first, explain-and-personalize-second** boundary (`D7` gated):

```mermaid
flowchart LR
    UserReq["Authenticated User Request"] --> Det["Deterministic Java Engine (Scoring / Gap / Filter)"]
    Det -->|"Verified Catalog & Computed Metrics"| PromptBuilder["Minimized Context Builder (No PII/Secrets)"]
    PromptBuilder -->|"Timeout + Retry + Rate-Limit Guard"| Adapter["AI Provider Adapter (Spring AI 2.0.3)"]
    Adapter -->|"Structured JSON Request"| Gemini["Google Gemini API (Backend Only)"]
    Gemini -->|"Untrusted JSON Response"| Validator["Schema & Catalog ID Validator"]
    Validator -->|"Valid IDs & Schema"| Merge["Combined Deterministic + AI Response"]
    Adapter -.->|"Disabled / Timeout / Invalid Output"| Fallback["Deterministic Fallback Response"]
    Fallback --> Merge
```

- **Strict Server-Side Boundary:** Gemini API calls run **exclusively inside Spring Boot**. Frontend never holds Gemini credentials and never calls Gemini directly (`DEC-005`).
- **Deterministic Authority:** Scoring, matching, skill gaps, readiness percentages, and resource filtering are 100% deterministic Java/SQL computations (`NFR-AI-001`).
- **Safeguards:** Schema validation, DB catalog ID verification, PII stripping, timeouts, bounded retries, safe logging, and deterministic fallbacks (`NFR-AI-002`..`004`).

---

## 16. Health and Observability (`ADR-017`, `DEC-006`)

- **Endpoint:** Spring Boot Actuator minimal `GET /actuator/health` (unwrapped—never enclosed in `{success, data}`).
- **Minimal Public Configuration:**
  ```yaml
  management:
    endpoints:
      web:
        exposure:
          include: health
    endpoint:
      health:
        show-details: never
        show-components: never
        probes:
          enabled: false
  ```
- **Guardrails:** Do **not** expose `/actuator/env`, `/actuator/configprops`, `/actuator/heapdump`, DB details, or credentials publicly. Do **not** create a duplicate `/api/v1/health` endpoint. Health checks must **never** invoke Gemini.
- **Request Tracing:** Support `X-Request-Id` correlation across headers, Problem Details (`traceId`), and structured logs.

---

## 17. Engineering Handoff Flow

```mermaid
flowchart LR
    Central["Central Architecture (M00-CORE-01)"] -->|"1. Approved Governance & Contracts"| DB["Database Engineering (M00-DB-01)"]
    DB -->|"2. DATABASE_SCHEMA.md, DATA_DICTIONARY.md, V1..Vn SQL"| CentralRev1["Central Review & Handoff"]
    CentralRev1 -->|"3. Schema Accepted"| BE["Backend Engineering (M00-BE-01)"]
    BE -->|"4. API_CONTRACT.md, AI_ARCHITECTURE.md, REST Endpoints"| CentralRev2["Central Review & Handoff"]
    CentralRev2 -->|"5. API Contract Accepted"| FE["Frontend Engineering (M00-FE-01)"]
    FE -->|"6. USER_FLOWS.md, UI_UX_GUIDELINES.md, React SPA"| Int["Integration & E2E Acceptance"]
```
