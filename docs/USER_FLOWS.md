# USER FLOWS — NAVIPATH AI

> **Document Status:** `IMPLEMENTED — REVIEW REQUIRED` (Frontend Sprint 01)
> **Owner:** Frontend Engineering Conversation
> **Aligned Governance:** `docs/PRODUCT_REQUIREMENTS.md` (`D1–D4`, `FR-*`), `docs/API_CONTRACT.md`

---

## 1. Entry & Authentication Flow

1. **Landing Page (`/`):** User views product positioning, capabilities, Multidisciplinary Sectors, Mentorship Coming Soon teaser, and three primary actions: **Discover My Career**, **Switch My Career**, and **Advance My Career**.
2. **Journey Preservation:** Selecting any journey stores the selection in memory (`AuthContext`) and routes to `/register?journey=<DISCOVER|SWITCH|ADVANCE>` (or `/onboarding?journey=...` if already authenticated).
3. **Auth & Session Security (`/login`, `/register`):**
   - Live mode bootstraps `GET /api/v1/auth/csrf` (`NAVIPATH_XSRF` + `X-XSRF-TOKEN`), authenticates via `POST /api/v1/auth/login` or `POST /api/v1/auth/register`, holds JWT access tokens strictly in JS memory, restores sessions via `POST /api/v1/auth/refresh` (`NAVIPATH_REFRESH` HttpOnly cookie), and synchronizes concurrent `401` calls behind a single-flight refresh lock (with Web Locks API + `BroadcastChannel` logout sync across tabs).
   - While backend port `9091` or pending endpoints are unavailable, an explicit **"Preview UI with Development Fixtures"** option launches clearly labeled local fixture exploration without faking backend persistence.

---

## 2. Journey 1 — Discover My Career

`Landing / Register (DISCOVER)` → `Onboarding (/onboarding)` (Student/Explorer track, 6 dimensions, explicit `0–4` skills, practical constraints, privacy consent) → `RIASEC Assessment (/assessment)` (disclaimer, 60 items across 10 sections, confirmation dialog, Chart.js Radar/Bar + data table) → `Career Discovery (/discovery)` (sector/domain filters, Interest Compatibility / Skill Readiness / Pathway Feasibility, 3-role comparison, active goal selection) → `Learning Hub (/learning-hub)` & `Roadmap (/roadmap)` → `Dashboard (/dashboard)` & `Career Passport (/passport)`.

---

## 3. Journey 2 & 3 — Switch & Advance My Career

`Landing / Register (SWITCH | ADVANCE)` → `Onboarding (/onboarding)` (Professional track capturing current role, industry, experience, target roles, explicit `0–4` skills without title inference) → optional `RIASEC (/assessment)` or direct `Transition & Advancement (/transition)` (current vs target role, Transferable / Needs Improvement / Missing skills, prioritized resources, skill-coverage readiness indicator) → `Roadmap (/roadmap)` & `Learning Hub (/learning-hub)` → `Career Passport (/passport)` & `Dashboard (/dashboard)`.

---

## 4. Mentorship Coming Soon Flow

`/mentorship` presents the informational Coming Soon preview, safeguarding and credential-verification prerequisites, and links back to active self-guided workflows—with zero mentor listings, bookings, or payments.
