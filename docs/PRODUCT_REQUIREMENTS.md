# PRODUCT REQUIREMENTS DOCUMENT — NAVIPATH AI

> **Document Status:** `IMPLEMENTED — REVIEW REQUIRED` (Module `M00-CORE-01`)
> **Baseline Date:** 2026-11-29
> **Owner:** Central Architecture and Governance Conversation
> **Governance Rule:** Approved decisions (`D1–D4`) are preserved from prior project-owner authorization. Proposed decisions (`D5–D7`) remain `PROPOSED` until explicitly approved by the project owner. Architectural decisions (`DEC-006` through `DEC-011`) are ratified and reflected herein.

---

## 1. Executive Summary

**NaviPath AI** is an AI-powered, multidisciplinary career discovery, career transition, career advancement, and personalized learning platform built as a full-stack modular monolith. Rather than acting as a generic conversational chatbot or a one-off career title recommender, NaviPath AI guides users through a structured, persistent career execution lifecycle—connecting user profiling, RIASEC interest exploration, explainable career matching, skill-gap analysis, a verified curated Learning Hub, structured roadmaps, and persistent Career Passport tracking.

This Product Requirements Document (PRD) defines the canonical functional requirements (`FR-*`), non-functional requirements (`NFR-*`), user journeys, scope boundaries, decision statuses, and module mappings for `M00` through `M15`.

---

## 2. Product Vision & Positioning

**Positioning Statement:**
> **From Career Confusion to Career Execution.**

NaviPath AI helps individuals identify well-suited career directions across diverse disciplines and systematically build the competencies required to enter, switch into, or advance within their chosen paths.

Its core differentiation lies in combining a **persistent, deterministic career execution workflow** with **contextual, explainable AI guidance**:

- Structured, multi-dimensional user profiles (`FR-PROFILE-*`).
- Exploratory Holland Code (RIASEC) interest assessments (`FR-ASSESSMENT-*`).
- Deterministic, explainable career matching across supported sectors (`FR-DISCOVERY-*`).
- Transferable skill and skill-gap analysis (`FR-TRANSITION-*`).
- Verified, curated learning resources and institute/program records (`FR-LEARNING-*`).
- Structured learning roadmaps with milestones and practical projects (`FR-ROADMAP-*`).
- Persistent progress tracking and Career Passport records (`FR-PROGRESS-*`).

*(Positioning guardrail: Do not claim that NaviPath AI is the first or only platform providing these capabilities.)*

---

## 3. Problem Statement

Students, recent graduates, mid-career professionals considering transitions, and working practitioners seeking advancement frequently encounter fragmented, inconsistent career guidance:

1. **Direction Ambiguity:** Generic career lists fail to connect personal interests, work preferences, and practical constraints (time, budget, location, learning mode) to concrete occupational pathways.
2. **Opaque Transition Gaps:** Professionals looking to switch or advance lack structured visibility into which existing skills transfer, which skills are missing or underdeveloped, and what prerequisites matter most.
3. **Unverified Resource Overload:** Learners struggle to identify trustworthy, verifiable courses, certifications, documentation, and programs aligned to actual role requirements.
4. **Execution Drop-Off:** Static advice or chat transcripts lack persistent milestones, progress tracking, and a structured record of completed learning and practical projects.

---

## 4. Product Objectives

1. Provide a unified platform supporting career discovery, career switching, and career advancement under a single user account.
2. Separate **deterministic, reproducible calculations** (scoring, skill coverage, prerequisite gating, filtering) from **contextual AI explanations** so outputs remain inspectable and free of fabricated metrics (`NFR-AI-001`, `DEC-005`).
3. Deliver multidisciplinary career coverage beyond software and IT—spanning core engineering, business, finance, marketing, design, healthcare, education, and emerging sustainable fields (`D4`).
4. Ground all learning recommendations in a curated, verified MySQL catalog with transparent provenance, pricing category, and verification metadata (`D3`, `DEC-008`).
5. Maintain strict user data ownership, privacy, honesty in readiness/assessment disclaimers, and persistent execution records (`NFR-PRIV-*`, `DEC-011`).

---

## 5. Target Users

| Segment | Description | Primary Needs |
|---|---|---|
| **Career Explorers** | Students, recent graduates, and early-career individuals unsure of their direction | Interest discovery (RIASEC), realistic role comparison, entry prerequisites, foundational learning pathways |
| **Career Switchers** | Professionals transitioning between roles, professions, or industries | Inventory of existing competencies, transferable skill mapping, prioritized skill-gap closure, realistic transition paths |
| **Career Advancers** | Professionals seeking vertical progression or specialization in their current or adjacent domain | Competency benchmarking against senior/target roles, targeted upskilling, curated certification/project resources |

All three segments operate within **one unified account system** and data model rather than isolated applications or separate authentication systems (`D1`).

---

## 6. Primary User Journeys

### Journey 1 — Discover My Career
```text
Registration
  → User onboarding & journey selection
  → Educational background and practical constraints
  → RIASEC interest assessment (60 questions)
  → Career matching (Interest Compatibility, Skill Readiness, Pathway Feasibility)
  → Career recommendations & alternative exploration
  → Side-by-side career comparison
  → Verified Learning Hub recommendations
  → Adaptive learning roadmap
  → Progress tracking & Career Passport
```

### Journey 2 — Switch My Career
```text
Registration
  → Professional profile (current role, industry, experience, responsibilities)
  → Existing skills & explicit self-reported proficiency (0–4 scale)
  → Target career selection or alternative exploration (optional RIASEC)
  → Transferable skill analysis
  → Prioritized skill-gap analysis & prerequisite ordering
  → Career transition recommendations
  → Learning roadmap
  → Progress tracking & Career Passport
```

### Journey 3 — Advance My Career
```text
Registration / Authenticated professional profile
  → Existing competencies (skills, projects, certifications)
  → Desired advancement target role
  → Target role requirements comparison
  → Skill-gap & readiness analysis
  → Personalized development pathway
  → Verified learning resources
  → Progress tracking & Career Passport
```

*Architectural Note:* Career switching (Journey 2) and career advancement (Journey 3) share and reuse the backend career transition and skill-gap intelligence engine.

---

## 7. Approved Decisions (`D1–D4`)

The following prior product decisions are `APPROVED` and preserved without modification:

| ID | Decision | Status | Summary |
|---|---|---|---|
| **D1** | User Segmentation and Platform Entry Points | `APPROVED` | Three primary product entry points (`Discover My Career`, `Switch My Career`, `Advance My Career`) unified under one account system. |
| **D2** | User Profiling and Assessment Architecture | `APPROVED` | Six profile dimensions (`Interests`, `Educational background`, `Existing skills`, `Work preferences`, `Career aspirations`, `Practical constraints`); RIASEC primary for discovery and optional for defined professional targets (recommended when exploring unfamiliar alternatives); documented `0–4` self-reported skill proficiency scale; no formal aptitude, clinical, or psychological diagnostic assessments in MVP. |
| **D3** | Learning Hub and Resource Intelligence | `APPROVED` | Verified, curated MySQL resource catalog as mandatory foundation; optional live search requires separate approval; deterministic relevance filtering and ranking with Gemini providing explanations and approved personalization. |
| **D4** | Multidisciplinary Career Coverage | `APPROVED` | Cover careers across multiple disciplines rather than restricting the platform to software and IT. |

---

## 8. Proposed Decisions (`D5–D7`)

The following product decisions are `PROPOSED` and await formal project-owner approval before implementing affected feature behaviors (`M07`, `M09`, `M11-A`, `M11-B`):

| ID | Decision | Status | Candidate Scope Pending Approval |
|---|---|---|---|
| **D5** | Career Goal Management and Comparison | `PROPOSED` | One active career goal per user; saved alternative careers; side-by-side comparison of up to three careers; goal switching with progress preservation; goal lifecycle management. |
| **D6** | Adaptive Roadmap Architecture | `PROPOSED` | Structured learning phases, milestones, and prerequisites; recommended verified resources and practical projects; estimated learning effort; progress-aware adaptation; preservation of completed milestones; explicit user confirmation required for major roadmap changes. |
| **D7** | AI Interaction and Intelligence Architecture | `PROPOSED` | Contextual AI integration throughout the platform (not an unrestricted standalone chatbot in MVP); structured AI responses; AI explanations of deterministic analysis; career alternatives and transition guidance; roadmap personalization; learning-resource explanations. |

---

## 9. Functional Requirements

### 9.1 Authentication and Authorization (`FR-AUTH`)
- **FR-AUTH-001:** Support unified user registration using email and password with server-side validation and secure BCrypt password hashing (`M01`).
- **FR-AUTH-002:** Support user login issuing a short-lived JWT access token (`Authorization: Bearer`, 15m TTL, memory-only in frontend) and an `HttpOnly` refresh-session cookie (`NAVIPATH_REFRESH`, 7d TTL, `SameSite=Lax`, `Path=/api/v1/auth`, `Secure=true` in production) (`M01`, `DEC-006`).
- **FR-AUTH-003:** Support refresh-session rotation with token-hash persistence in MySQL, revoked-token reuse detection, and family revocation on compromise (`M01`, `DEC-006`).
- **FR-AUTH-004:** Support user logout with explicit server-side refresh-session revocation and refresh cookie clearing (`M01`).
- **FR-AUTH-005:** Enforce CSRF protection (`GET /api/v1/auth/csrf`, cookie `NAVIPATH_XSRF`, header `X-XSRF-TOKEN`) on cookie-dependent authentication POST operations (`M01`, `DEC-006`).
- **FR-AUTH-006:** Protect authenticated frontend routes and backend APIs using a default-deny security policy and strict backend record ownership verification (`M01`, all feature modules).

### 9.2 User Profiling and Onboarding (`FR-PROFILE`)
- **FR-PROFILE-001:** Support structured onboarding capturing the user's selected entry journey (`Discover`, `Switch`, `Advance`) while keeping a unified account (`M02`).
- **FR-PROFILE-002:** Capture the six approved profile dimensions (`D2`): interests, educational background (qualifications, academic discipline), existing skills, work preferences, career aspirations/target careers, and practical constraints (weekly learning time, budget, location preference, learning mode, language) (`M02`).
- **FR-PROFILE-003:** Support professional history fields (current profession, industry, work experience, key responsibilities, projects, certifications) without forcing students to populate inapplicable fields (`M02`).
- **FR-PROFILE-004:** Maintain an explicit self-reported skill inventory using the documented `0–4` proficiency scale (`0 = None/Unfamiliar`, `1 = Awareness/Foundational`, `2 = Applied/Working`, `3 = Proficient/Independent`, `4 = Advanced/Deep Expertise`) (`M02`).
- **FR-PROFILE-005 (Anti-Fabrication):** Enforce **data minimization and explicit skill entry**: collect only guidance-relevant attributes and **never infer existing skills or proficiency scores solely from a user's job title** (`M02`, `DEC-008`).

### 9.3 RIASEC Career Assessment (`FR-ASSESSMENT`)
- **FR-ASSESSMENT-001:** Provide a 60-question Holland Code (RIASEC) exploratory assessment (`10` items per dimension across Realistic, Investigative, Artistic, Social, Enterprising, Conventional) using 5-point responses (`M03`).
- **FR-ASSESSMENT-002:** Support question navigation, real-time completion progress tracking, partial-response validation, and duplicate-submission prevention (`M03`).
- **FR-ASSESSMENT-003:** Compute deterministic raw dimension scores, normalized scores, and a top-three Holland Code using documented tie-handling rules (`M03`).
- **FR-ASSESSMENT-004:** Persist assessment history and provide explainable score breakdowns with a mandatory disclaimer stating the tool is an exploratory guidance instrument rather than a scientifically validated psychometric or clinical aptitude test (`M03`).
- **FR-ASSESSMENT-005:** Allow professional users with a defined target career (`Switch` / `Advance`) to skip RIASEC initially, while recommending it when exploring unfamiliar alternatives (`M02`, `M03`).

### 9.4 Career Knowledge Base (`FR-CAREER`)
- **FR-CAREER-001:** Model careers using the four-level hierarchy `Career Sector → Career Domain → Career Role → Required Skills` (`M04`).
- **FR-CAREER-002:** Cover all nine target sectors: Technology, Core Engineering, Business & Management, Finance, Marketing, Design, Healthcare, Education, and Emerging & Sustainable Careers (`M04`, `D4`).
- **FR-CAREER-003:** Support searching, filtering, and browsing career sectors, domains, roles, required skills, and documented career transition mappings (`M04`).
- **FR-CAREER-004:** Explicitly classify every career role into one of three support tiers: `FULLY_SUPPORTED`, `PARTIALLY_SUPPORTED`, or `AI_EXPLORATORY`, preventing fabricated numerical compatibility scores on unsupported roles (`M04`, `M05`, `DEC-008`).
- **FR-CAREER-005:** Track provenance and licensing metadata for any imported taxonomy or reference data (e.g., NCS, Skill India, O*NET, ESCO) before ingestion (`M04`, `DEC-008`).

### 9.5 Career Discovery Engine (`FR-DISCOVERY`)
- **FR-DISCOVERY-001:** Calculate deterministic career matches displaying separate, transparent indicators for **Interest Compatibility**, **Skill Readiness**, and **Pathway Feasibility** rather than an unsupported composite "probability of career success" (`M05`).
- **FR-DISCOVERY-002:** Present explainable match rationales showing contributing RIASEC dimensions, matched/missing skills, and practical constraint alignment (`M05`).
- **FR-DISCOVERY-003:** Suggest relevant career alternatives, support side-by-side comparison of up to 3 roles, and persist recommendation history (`M05`).

### 9.6 Career Transition and Advancement (`FR-TRANSITION`)
- **FR-TRANSITION-001:** Compare a user's explicit skill inventory against a target role's required skills to categorize **Transferable Skills**, **Missing Skills**, and **Skills Requiring Improvement** (`M06`).
- **FR-TRANSITION-002:** Produce prioritized skill gaps, enforce target role prerequisites, and compute deterministic **Career Readiness** coverage indicators explicitly scoped as requirement coverage (not employability or job-offer probability) (`M06`).
- **FR-TRANSITION-003:** Support documented multidisciplinary transition pathways across engineering, technology, analytics, management, and design (`M04`, `M06`).

### 9.7 Career Goal Management (`FR-GOAL` — *Gated on D5 Approval*)
- **FR-GOAL-001:** Allow a user to designate one active primary career goal while saving alternative career roles (`M07`, gated on `D5`).
- **FR-GOAL-002:** Support side-by-side comparison of up to three career roles across skill gaps, readiness, effort, and constraints (`M07`, gated on `D5`).
- **FR-GOAL-003:** Support switching the active career goal while preserving historical progress on previously pursued goals/skills and managing goal lifecycle states (`M07`, gated on `D5`).

### 9.8 Learning Hub (`FR-LEARNING`)
- **FR-LEARNING-001:** Maintain a verified, curated MySQL catalog of learning resources (courses, certifications, tutorials, books, official docs, videos, practice platforms, Git repositories, practical projects) and institute/program records (`M08`, `D3`).
- **FR-LEARNING-002:** Store comprehensive verified metadata per resource (title, provider, official URL, skills, career roles, difficulty, duration where known, language, delivery format, prerequisites, certification availability, pricing category, verified price/currency where available, verification date) and per institute/program (`M08`, `DEC-008`).
- **FR-LEARNING-003:** Support deterministic filtering, skill-gap-based recommendations, user bookmarking, and manual completion tracking without fabricating URLs, fees, or accreditations (`M08`).

### 9.9 Career Roadmaps (`FR-ROADMAP` — *Adaptive Details Gated on D6 Approval*)
- **FR-ROADMAP-001:** Generate a structured roadmap connecting `Target Career → Required Skills → Skill Gaps → Learning Phases → Milestones → Verified Resources → Practical Projects → Progress` (`M09`).
- **FR-ROADMAP-002:** Enforce prerequisite ordering across phases and milestones (`M09`).
- **FR-ROADMAP-003:** Subject to `D6` approval, support estimated learning effort, progress-aware adaptation, preservation of completed milestones, and mandatory user confirmation before applying major roadmap revisions (`M09`).

### 9.10 Progress Tracking and Career Passport (`FR-PROGRESS`)
- **FR-PROGRESS-001:** Track milestone completions, resource completions, practical projects, and self-reported skill updates (`M10`).
- **FR-PROGRESS-002:** Provide a persistent **Career Passport** summarizing active/past goals, milestones, bookmarked and completed resources, projects, and self-reported competencies (`M10`).
- **FR-PROGRESS-003:** Clearly distinguish **self-reported activity**, **manual learning completion**, and **demonstrated competence** (e.g., completed practical projects)—never equating manual course checkmarking with verified skill mastery (`M08`, `M10`, `DEC-008`).

### 9.11 AI Explanation & Personalization (`FR-AI` — *Detailed Scope Gated on D7 Approval*)
- **FR-AI-001:** Provide structured, schema-validated AI explanations of deterministic career matches, alternatives, and transition gaps via a replaceable Spring AI 2.0.3 + Gemini adapter exclusively running on the backend (`M11-A`, gated on `D7`, `DEC-005`).
- **FR-AI-002:** Provide structured, contextual AI personalization for roadmap guidance and learning-resource explanations (`M11-B`, gated on `D7`), validating all referenced career/resource IDs against the MySQL catalog and falling back gracefully to deterministic outputs when AI is disabled or unavailable (`M11-A`, `M11-B`).
- **FR-AI-003:** Exclude unrestricted standalone free-form chatbots in MVP (`M11-A`).

### 9.12 Dashboard, UX, and Mentorship Coming Soon (`FR-DASHBOARD`, `FR-MENTORSHIP`)
- **FR-DASHBOARD-001:** Provide a unified user dashboard aggregating active career goal, assessment status, readiness summary, active roadmap progress, recommended learning next steps, and Career Passport highlights (`M12`).
- **FR-MENTORSHIP-001:** Provide an informational **Coming Soon** page/view for Mentorship describing future scope and privacy/safeguarding principles without implementing registration, fake profiles, booking, scheduling, payments, live consultations, or a marketplace (`M13`, `DEC-008`).

---

## 10. Non-Functional Requirements

### 10.1 Security (`NFR-SEC`)
- **NFR-SEC-001:** Passwords hashed exclusively with BCrypt (`spring-security-crypto`); JWT secrets, DB credentials, and Gemini API keys supplied via environment configuration only (no defaults or Git commits).
- **NFR-SEC-002:** Access tokens held exclusively in frontend memory; refresh tokens transported via `HttpOnly`, `SameSite=Lax`, path-scoped cookies (`NAVIPATH_REFRESH`) with secure server-side hash storage, atomic rotation, and reuse-family revocation (`DEC-006`).
- **NFR-SEC-003:** CSRF protection enforced via `GET /api/v1/auth/csrf`, cookie `NAVIPATH_XSRF`, and header `X-XSRF-TOKEN` on cookie-dependent auth POST flows; strict explicit CORS allowlist (`http://localhost:5174` in dev).
- **NFR-SEC-004:** Every user-owned resource enforces ownership checks on the backend; frontend route guards are UX conveniences only.
- **NFR-SEC-005:** Rate limiting, bean validation (`@Valid`), and safe logging protect auth and AI endpoints; stack traces, SQL, and credentials never appear in API responses.
- **NFR-SEC-006:** Local dev may use HTTP on `localhost`; any public deployment requires HTTPS with `Secure=true` cookies and same-origin reverse proxy topology (`ADR-030`).

### 10.2 Privacy, Consent & Data Governance (`NFR-PRIV` — aligns with `DEC-011`)
- **NFR-PRIV-001 (Data Minimization):** Collect only career-guidance-essential attributes; strip emails, names, credentials, and personal identifiers before sending prompts to Gemini (`NFR-AI-004`).
- **NFR-PRIV-002 (Informed Consent & Notices):** Present clear onboarding privacy notice, exploratory assessment disclaimer, and AI-assistance transparency indicator before processing user data.
- **NFR-PRIV-003 (Age-Appropriate Design):** Because students/minors use `Discover My Career`, omit invasive personal profiling, prohibit public user directories/social feeds, and defer live mentorship until formal safeguarding/guardian-consent policies exist.
- **NFR-PRIV-004 (Retention & Account Deletion):** Define explicit session/data retention boundaries and provide an authenticated account-deletion workflow in production readiness (`M14`/`M15`) purging or anonymizing personal records cleanly.

### 10.3 Accessibility & UX (`NFR-A11Y`, `NFR-UX`)
- **NFR-A11Y-001:** Target WCAG 2.1 Level AA baseline across core flows: semantic HTML landmarks, logical heading hierarchy, visible keyboard focus states, full keyboard navigation (including 60-item RIASEC controls and roadmap tabs), explicit form labels/error associations, `>= 4.5:1` text contrast, and accessible textual/tabular data equivalents alongside Chart.js visualizations.
- **NFR-UX-001 (Responsive Design):** Responsive layouts cleanly usable across desktop (`>=1280px`), tablet (`~768px`), and mobile (`~360px`) viewports without horizontal overflow.
- **NFR-UX-002 (Error & Empty States):** Every asynchronous operation must provide explicit loading, empty, retry, and clear non-technical error feedback mapped from RFC 9457 Problem Details (`ADR-016`).

### 10.4 Content Integrity, Reliability, Performance & Observability (`NFR-INT`, `NFR-REL`, `NFR-PERF`, `NFR-OPS`)
- **NFR-INT-001 (`DEC-008`):** Zero fabricated user/mentor profiles, testimonials, placement rates, salary predictions, unverified resource URLs, fees, or accrediting claims. Record provenance/licensing before importing external datasets (e.g., O*NET, ESCO, NCS, Skill India).
- **NFR-REL-001 (Reproducibility):** Identical inputs to RIASEC scoring, skill-gap analysis, and resource filtering must yield identical deterministic outputs.
- **NFR-PERF-001:** Standard paginated endpoints support zero-based indexing (`default 20, max 100`) and bounded sort keys (`DEC-006`); interactive CRUD completes responsively; AI delays never block core CRUD.
- **NFR-OPS-001 (Observability):** Correlation/trace IDs (`X-Request-Id` / `traceId`) connect API responses and server logs without leaking sensitive data; Spring Boot Actuator minimal `/actuator/health` reports liveness cleanly without exposing internals.

### 10.5 AI Reliability & Safety (`NFR-AI`)
- **NFR-AI-001 (Deterministic Authority):** All mathematical scoring, skill matching, prerequisite checks, resource ranking, and progress percentages remain deterministic Java/SQL computations—never delegated to an LLM.
- **NFR-AI-002 (Untrusted Output Validation):** AI outputs must adhere to structured JSON schemas; any career ID, skill ID, or resource ID referenced by Gemini must be verified against MySQL catalog records before presentation.
- **NFR-AI-003 (Graceful Fallback):** Timeouts, quota exhaustion, or provider errors must degrade gracefully to deterministic explanations without crashing user workflows.
- **NFR-AI-004 (Data Minimization):** Send only necessary non-identifying career/skill/goal context to Gemini; exclude email, password hashes, tokens, legal names, or unnecessary personal identifiers.

---

## 11. Module-to-Requirement Mapping

| Module ID | Module Name | Mapped Requirements & Scope | Key Decision Gates |
|---|---|---|---|
| `M00-CORE-01` | Central Governance & Architecture | PRD, architecture, tech stack, execution plan, decision log, baseline API skeleton (`NFR-OPS-001`) | `D1–D4` (`APPROVED`), `D5–D7` (`PROPOSED`), `ADR-001`..`033`, `DEC-001`..`011` |
| `M00-DB-01` | Database Foundation | Schema conventions, Flyway baseline (`db/migration/`), verified DB grants/charset/timezone | Central M00 approval, `DEC-007` |
| `M00-BE-01` | Backend Foundation | Maven/Spring Boot 4.1.3 skeleton, security baseline, envelope/RFC 9457, `/actuator/health`, `API_CONTRACT.md` ownership, `AI_ARCHITECTURE.md` baseline | `ADR-003`, `DEC-006`, `DEC-009`, M00-DB-01 handoff |
| `M00-FE-01` | Frontend Foundation | Vite + React + Tailwind scaffold, lockfile, Axios memory-auth/CSRF/single-flight client, design system (`NFR-A11Y-001`, `NFR-UX-001..002`) | M00-CORE-01 & M00-BE-01 handoff, `DEC-002` |
| `M00-INT-01` | Foundation Integration | E2E health, CORS, CSRF, smoke validation across FE/BE/DB (`NFR-OPS-001`, `NFR-SEC-003`) | M00-DB-01, BE-01, FE-01 |
| `M01` | Authentication | `FR-AUTH-001`..`006`, `NFR-SEC-001`..`006` | `ADR-010`..`014`, `ADR-031`, `DEC-006` |
| `M02` | User Profiles and Onboarding | `FR-PROFILE-001`..`005`, `FR-ASSESSMENT-005`, `NFR-PRIV-001..003` | `D1`, `D2`, `DEC-008` |
| `M03` | Career Assessment Engine | `FR-ASSESSMENT-001`..`005`, `NFR-REL-001`, `NFR-A11Y-001` | `D2` |
| `M04` | Career Knowledge Base | `FR-CAREER-001`..`005`, `FR-TRANSITION-003`, `NFR-INT-001` | `D4`, `DEC-008` |
| `M05` | Career Discovery and Matching | `FR-DISCOVERY-001`..`003`, `FR-CAREER-004`, `NFR-REL-001`, `NFR-PERF-001` | `D2`, `D4` |
| `M06` | Career Transition and Advancement | `FR-TRANSITION-001`..`003`, `NFR-REL-001`, `NFR-PERF-001` | `D1`, `D2`, `D4` |
| `M07` | Career Goal Management | `FR-GOAL-001`..`003`, `NFR-REL-001` | **`D5` approval required** |
| `M11-A` | AI Foundation & Career Explanations | `FR-AI-001`, `NFR-AI-001`..`004`, `NFR-SEC-003` | **`D7` approval**, `ADR-025`, `DEC-005` |
| `M08` | Learning Hub | `FR-LEARNING-001`..`003`, `NFR-INT-001`, `NFR-REL-001`, `NFR-PERF-001` | `D3`, `DEC-008` |
| `M09` | Adaptive Roadmaps | `FR-ROADMAP-001`..`003`, `NFR-REL-001` | **`D6` approval required** |
| `M10` | Progress and Career Passport | `FR-PROGRESS-001`..`003`, `NFR-INT-001` | `D5`/`D6` alignment |
| `M11-B` | Roadmap & Learning AI Workflows | `FR-AI-002`, `NFR-AI-001`..`004` | **`D7` approval**, `M08`, `M09`, `M10` |
| `M12` | Dashboard and UX Integration | `FR-DASHBOARD-001`, `NFR-UX-001`..`002` | `M01`–`M11-B` |
| `M13` | Mentorship Coming Soon | `FR-MENTORSHIP-001`, `NFR-UX-001`..`002`, `NFR-INT-001` | M00-FE-01, `DEC-008` |
| `M14` | Integration, Testing and Security | All `FR-*` and `NFR-*` verification (`NFR-PRIV-004`, isolated MySQL tests) | All MVP modules |
| `M15` | Documentation & Deployment Prep | Operational docs, deployment checklist, production HTTPS reverse proxy | `M14` acceptance |

---

## 12. MVP Exclusions

The following capabilities are **explicitly excluded** from the NaviPath AI MVP:

1. Payments, subscriptions, billing, or monetization gates.
2. Mentor marketplaces, mentor profiles, bookings, or live consultations.
3. Native mobile applications (iOS / Android).
4. Parental dashboards or multi-role guardian portals.
5. Employer recruitment integrations or applicant tracking portals.
6. Automated job applications.
7. Custom machine learning model training or fine-tuning pipelines.
8. Unsupported salary forecasting.
9. Live labor-market predictions.
10. Employment or placement guarantees.
11. Unauthorized web scraping of external course sites or job boards.
12. Automatic third-party course completion verification claims.
13. Unrestricted standalone AI chatbot functionality.
14. Public user directories or social feeds.

---

## 13. Product Acceptance Criteria

The NaviPath AI MVP product baseline is acceptable when:

1. Users can register, authenticate, refresh sessions seamlessly, and log out securely across all three entry journeys (`Discover`, `Switch`, `Advance`) using one unified account.
2. Student and professional onboarding captures all six profile dimensions (`D2`) without inferring skills from job titles.
3. The 60-item RIASEC assessment computes deterministic, normalized, reproducible top-three Holland Codes with tie handling and guidance disclaimers.
4. The curated career knowledge base spans multidisciplinary sectors with explicit support tiers and zero fabricated data.
5. Discovery and transition engines produce separate, explainable compatibility, readiness, and skill-gap indicators.
6. The Learning Hub serves verified, provenance-dated resources and institute records with deterministic filtering and manual tracking.
7. Goals (`D5`), roadmaps (`D6`), and contextual AI explanations (`D7`) operate within their approved scope—or remain cleanly gated until approved—with Career Passport accurately separating self-reported vs completed vs project-demonstrated progress.
8. Mentorship displays only an informational Coming Soon experience (`M13`).
9. All `NFR-SEC-*`, `NFR-PRIV-*`, `NFR-A11Y-*`, `NFR-UX-*`, and `NFR-AI-*` safeguards pass `M14` integration, accessibility, and security verification.
