# API CONTRACT — NAVIPATH AI

> **Document Status:** `IMPLEMENTED — REVIEW REQUIRED` (`M00-BE-01` through `M12` Backend Endpoints)
> **Updated Date:** 2026-11-30
> **Owner:** **Backend Engineering Conversation** *(Exclusive Write Ownership per `AGENTS.md` §4 & `ADR-027`)*
> **Governance Baseline:** `DEC-006`, `ADR-009`–`ADR-017`, `ADR-021`, `ADR-022`, `ADR-025`, `DEC-005`, `DEC-008`

---

## 1. Base URLs, Proxy, and Versioning (`ADR-009`, `DEC-006` — `APPROVED`)

All conventions in Sections 1–5 have been ratified by the Project Owner under `DEC-006`:

| Setting | Local Development Value | Production Topology (`ADR-030`, `DEC-011`) |
|---|---|---|
| Backend Server Origin | `http://localhost:9091` | Behind HTTPS reverse proxy (`same-origin` preferred) |
| Frontend Dev Origin | `http://localhost:5174` | Allowed explicitly in CORS (`no * with credentials`) |
| Vite Dev Proxy | `/api` and `/actuator/health` → `http://localhost:9091` | Eliminates dev cross-origin cookie/CORS issues on `localhost:5174` |
| Axios `baseURL` | `/api/v1` | Consistent relative prefix across dev & prod |
| API Version Prefix | `/api/v1` | All business REST endpoints reside under `/api/v1` |
| Health Check Path | `/actuator/health` | Spring Boot Actuator minimal health endpoint (unwrapped) |

---

## 2. Standard Headers & Request Correlation

| Header | Direction | Purpose |
|---|---|---|
| `Content-Type` | Request / Response | `application/json` on success; `application/problem+json` on errors (`ADR-016`) |
| `Authorization` | Request | `Bearer <access-token>` for authenticated business endpoints |
| `X-XSRF-TOKEN` | Request / Response | CSRF token required on cookie-dependent auth POST calls (`register`, `login`, `refresh`, `logout`); echoed on `GET /api/v1/auth/csrf` |
| `X-Request-Id` | Request / Response | Request correlation UUID echoed in response payloads (`requestId`), Problem Details (`traceId`), headers, and server logs |

---

## 3. Standard JSON Envelopes & Pagination (`ADR-015`, `ADR-016`, `DEC-006`)

### 3.1 Standard Success Envelope

```json
{
  "success": true,
  "data": {
    "id": "101"
  },
  "message": null,
  "meta": null,
  "requestId": "req-7b1f0c82-..."
}
```

### 3.2 Standard Paginated Envelope (Zero-Based Indexing)

- Query params: `?page=0&size=20&sort=createdAt,desc` (`PageMeta` DTO implemented in `com.navipath.ai.common.api.PageMeta`).

### 3.3 Error Responses — RFC 9457 Problem Details (`ADR-016`, `DEC-006`)

All business, Bean Validation (`@Valid`), and Spring Security (`401`/`403`) errors return `Content-Type: application/problem+json` directly (never wrapped in `{ "success": false }`):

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
      "message": "Must be a valid email address."
    }
  ]
}
```

Implemented RFC 9457 error `code` values (`GlobalExceptionHandler`, `RestAuthenticationEntryPoint`, `RestAccessDeniedHandler`):
- `VALIDATION_ERROR` (`400`), `BAD_REQUEST` (`400`)
- `UNAUTHORIZED` (`401`)
- `FORBIDDEN` (`403`)
- `RESOURCE_NOT_FOUND` (`404`)
- `CONFLICT` (`409`)
- `INTERNAL_SERVER_ERROR` (`500`)

---

## 4. Serialization & HTTP Status Rules

- **Property Naming:** `camelCase` JSON keys.
- **Database IDs (`BIGINT`):** `JacksonConfig` registers `ToStringSerializer` for `Long` / `long`, serializing all Java `Long` IDs as decimal strings (`"101"`) to prevent JavaScript 53-bit precision loss (`ADR-021`).
- **Dates & Timestamps:** ISO 8601 UTC (`YYYY-MM-DD` for `LocalDate`, `YYYY-MM-DDTHH:mm:ssZ` for `Instant`).

---

## 5. Authentication, Refresh Cookie, CSRF & CORS Lifecycle (`DEC-006`)

- **Access Token:** Short-lived HS256 JWT (`Authorization: Bearer`), 15-minute TTL (`JWT_ACCESS_TTL=PT15M`), held in **frontend JavaScript memory only**.
- **Refresh Cookie (`NAVIPATH_REFRESH`):** `HttpOnly; SameSite=Lax; Path=/api/v1/auth` (`Secure=true` in `prod`, `false` in `local` via `COOKIE_SECURE`), 7-day TTL (`REFRESH_TOKEN_TTL=P7D`), SHA-256 hashed in `refresh_tokens`, rotated atomically on `/api/v1/auth/refresh`, entire `token_family_id` revoked on reuse detection (`401`).
- **CSRF Protection:** `GET /api/v1/auth/csrf` issues `NAVIPATH_XSRF` cookie (`HttpOnly=false; SameSite=Lax; Path=/`) and `X-XSRF-TOKEN` response header. `SecurityConfig` configures plain `CsrfTokenRequestAttributeHandler` so SPAs reading `NAVIPATH_XSRF` or header pass `X-XSRF-TOKEN` on `POST /api/v1/auth/{register,login,refresh,logout}`. All non-`/api/v1/auth/**` endpoints use stateless Bearer authentication and are CSRF-exempt.
- **CORS Allowlist:** Configured via `CORS_ALLOWED_ORIGINS` (default `http://localhost:5174`), `allowCredentials=true`, exposing `X-Request-Id`, `Set-Cookie`, `X-XSRF-TOKEN`.

---

## 6. Foundation & Authentication Endpoints (`M00`, `M01`)

### 6.1 Health Check (`GET /actuator/health`)

- **Auth / CSRF:** Public / Exempt.
- **Response (`200 OK`):** Minimal unwrapped JSON `{"status":"UP"}`.

### 6.2 Authentication Endpoints (`/api/v1/auth`)

| Method & Path | Auth | CSRF | Request Body / Params | Response `data` / Status |
|---|---|---|---|---|
| `GET /api/v1/auth/csrf` | Public | No | None | `200` `{ csrfToken, headerName: "X-XSRF-TOKEN", cookieName: "NAVIPATH_XSRF" }` + sets `NAVIPATH_XSRF` cookie & `X-XSRF-TOKEN` header |
| `POST /api/v1/auth/register` | Public | Yes | `{ email, password (8-100), fullName (2-120), entryJourney (alias: preferredJourney: DISCOVER\|SWITCH\|ADVANCE), privacyConsentAccepted? }` | `201` `{ accessToken, tokenType: "Bearer", expiresIn: 900, user: UserDto }` + `Set-Cookie: NAVIPATH_REFRESH` |
| `POST /api/v1/auth/login` | Public | Yes | `{ email, password }` | `200` `{ accessToken, tokenType: "Bearer", expiresIn: 900, user: UserDto }` + `Set-Cookie: NAVIPATH_REFRESH` |
| `POST /api/v1/auth/refresh` | Cookie `NAVIPATH_REFRESH` | Yes | Empty body | `200` `{ accessToken, tokenType: "Bearer", expiresIn: 900, user: UserDto }` + rotated `NAVIPATH_REFRESH` (`401` on reuse/revoked/expired) |
| `POST /api/v1/auth/logout` | Cookie / Bearer | Yes | Empty body | `200` `data: null` + clears `NAVIPATH_REFRESH` cookie (`Max-Age=0`) |
| `GET /api/v1/auth/me` | Bearer JWT | No | None | `200` `UserDto`: `{ id, email, fullName, activeJourney, preferredJourney, accountStatus, privacyConsentAccepted, createdAt }` |

---

## 7. Domain Endpoints (`M02`–`M12` — Implemented)

### 7.1 `M02` — Onboarding & User Profiles (`/api/v1/profile`)

| Method & Path | Auth | Request Schema | Response `data` Schema |
|---|---|---|---|
| `GET /api/v1/profile` | Bearer | None (auto-initializes default profile row if absent) | `ProfileDto`: `{ id, userId, journeyType, personaStage, headline, currentRoleTitle, currentIndustry, totalExperienceYears, highestEducationLevel, primaryDiscipline, interestAreasSummary, workEnvironmentPref, workStylePref, careerAspirationSummary, targetRoleText, weeklyHoursAvailable, learningBudgetTier, learningModePref, preferredLanguage, locationPreference, targetTimelineMonths, onboardingCompleted, onboardingCompletedAt, skills[], educations[], experiences[], createdAt, updatedAt }` |
| `PUT /api/v1/profile` | Bearer | `UpdateProfileRequest`: any subset of profile dimensions (`@JsonAlias` supported for `targetJourney`, `currentProfession`, `industry`, `yearsExperience`, `educationLevel`, `academicDiscipline`, `careerAspirations`, `weeklyLearningHours`, `preferredLearningMode`), `onboardingCompleted`, `consentAccepted`, `educations[]`, `experiences[]`. Never infers skills from job titles (`DEC-008`). | `200` Updated `ProfileDto` |
| `GET /api/v1/profile/skills` | Bearer | None | `200` `SkillItemDto[]`: `{ id, skillId, skillName, normalizedName, proficiencyLevel (0-4), yearsExperience, evidenceSource, notes }` |
| `PUT /api/v1/profile/skills` | Bearer | `{ skills: [{ skillId?, skillName, proficiencyLevel (0-4, alias proficiency), yearsExperience?, evidenceSource?, notes? }] }` | `200` Updated `SkillItemDto[]` (`0-4` scale enforced) |

### 7.2 `M03` — RIASEC Career Assessment (`/api/v1/assessment`)

| Method & Path | Auth | Request Schema | Response `data` Schema |
|---|---|---|---|
| `GET /api/v1/assessment/questions` | Public | None | `200` `QuestionDto[]` (60 items): `{ id, questionCode, dimension (R\|I\|A\|S\|E\|C), promptText, displayOrder }` |
| `POST /api/v1/assessment/submit` | Bearer | `{ submissionToken? (max 64, idempotent), responses: [{ questionId, rating (1-5) }] }` (all 60 active items required) | `200` `AssessmentResultDto`: `{ attemptId, hollandCode, rawScores, normalizedScores, tieBreakerApplied, summaryInterpretation, disclaimer, computedAt }` |
| `GET /api/v1/assessment/latest` | Bearer | None | `200` Latest `AssessmentResultDto` (`404` if none completed) |
| `GET /api/v1/assessment/history` | Bearer | None | `200` `AssessmentHistoryItemDto[]`: `{ attemptId, attemptNumber, hollandCode, computedAt, rawScores, normalizedScores }` |

### 7.3 `M04` & `M05` — Career Knowledge Base, Matching & Comparison (`/api/v1/career`)

| Method & Path | Auth | Request / Query Params | Response `data` Schema |
|---|---|---|---|
| `GET /api/v1/career/sectors` | Public | None | `200` `SectorDto[]`: `{ id, slug, name, description, displayOrder }` |
| `GET /api/v1/career/domains` | Public | `?sectorId=` (optional; omits filter to return all active domains) | `200` `DomainDto[]`: `{ id, sectorId, slug, name, description, displayOrder }` |
| `GET /api/v1/career/skills` | Public | None | `200` `SkillDto[]`: `{ id, slug, name, skillCategory, description }` (42 canonical MySQL skills) |
| `GET /api/v1/career/roles` | Public | `?domainId=&search=` (both optional) | `200` `RoleSummaryDto[]`: `{ id, domainId, title, slug, shortSummary, primaryHollandCode, supportTier, entryLevelEducation, typicalExperienceYears }` |
| `GET /api/v1/career/roles/{id}` | Public | Path `id` | `200` `RoleDetailDto`: `{ id, domainId, domainName, sectorName, title, slug, shortSummary, description, primaryHollandCode, supportTier, entryLevelEducation, typicalExperienceYears, requiredSkills: [{ skillId, skillName, category, requiredProficiency, importance, prerequisiteOrder }] }` |
| `GET /api/v1/career/compare` | Public | `?roleIds=1,2,3` (2 to 3 distinct role IDs; `400` otherwise) | `200` `RoleDetailDto[]` |
| `GET /api/v1/career/match` | Bearer | None (uses user profile + optional latest RIASEC) | `200` `CareerMatchDto[]`: `{ roleId, roleTitle, slug, sectorName, domainName, supportTier, primaryHollandCode, interestCompatibility (null for AI_EXPLORATORY or missing assessment), skillReadiness, pathwayFeasibility, matchedSkillsCount, missingSkillsCount, matchRationale }` |

### 7.4 `M06` — Career Transition & Advancement (`/api/v1/transition`)

| Method & Path | Auth | Query Params | Response `data` Schema |
|---|---|---|---|
| `GET /api/v1/transition/analysis` | Bearer | `?targetRoleId=<id>` (required) | `200` `TransitionAnalysisDto`: `{ targetRoleId, targetRoleTitle, currentProfessionOrRole, transitionType, overallReadinessPercent, estimatedTransitionMonths, transferableSkills[], improvableSkills[], missingSkills[], guidanceSummary }` (items contain `{ skillName, currentProficiency, requiredProficiency, importance, priorityOrder }`) |

### 7.5 `M07` — Career Goal Management (`/api/v1/goal`)

| Method & Path | Auth | Request / Path | Response `data` Schema |
|---|---|---|---|
| `GET /api/v1/goal/active` | Bearer | None | `200` Active `GoalDto` or `null` (`{ id, userId, targetRoleId, targetRoleTitle, status, goalStatus, goalType, targetDate, targetTimelineMonths, notes, activatedAt, pausedAt, createdAt, updatedAt }`) |
| `GET /api/v1/goal/list` | Bearer | None | `200` `GoalDto[]` (all saved, paused, active, completed goals for user) |
| `POST /api/v1/goal` | Bearer | `{ targetRoleId (alias roleId), goalType? (DISCOVERY\|SWITCH\|ADVANCE), sourceTransitionAnalysisId?, targetDate?, targetTimelineMonths?, notes? }` | `200` Activated `GoalDto` (atomically pauses prior `ACTIVE` goal and flushes before activating) |
| `PATCH /api/v1/goal/{id}/activate` | Bearer | Path `id` (`career_goals.id`) | `200` Activated `GoalDto` (`404` if not owned by user) |

### 7.6 `M08` — Verified Learning Hub (`/api/v1/learning`)

| Method & Path | Auth | Request / Params | Response `data` Schema |
|---|---|---|---|
| `GET /api/v1/learning/resources` | Public / Optional Bearer | `?skillId=&difficulty=&pricing=&resourceType=&search=` (enum validation returns `400` on invalid enum token) | `200` `LearningResourceDto[]`: `{ id, slug, title, provider, providerType, providerWebsiteUrl, resourceType, officialUrl, summary, skillId, skillName, skillIds[], difficultyLevel, deliveryFormat, language, estimatedHours, hasCertificate, pricingCategory, priceAmount, currency, pricingNotes, verificationDate, sourceProvenance, isVerified, isBookmarked, completionStatus }` |
| `GET /api/v1/learning/bookmarks` | Bearer | None | `200` `LearningResourceDto[]` |
| `POST /api/v1/learning/bookmarks` | Bearer | `{ resourceId, notes? }` | `200` `data: null` |
| `DELETE /api/v1/learning/bookmarks/{resourceId}` | Bearer | Path `resourceId` | `200` `data: null` (preserves row with `isBookmarked=false` if already started/completed) |
| `PATCH /api/v1/learning/resources/{resourceId}/completion` | Bearer | `{ completionStatus: "NOT_STARTED" \| "IN_PROGRESS" \| "MANUALLY_COMPLETED" }` | `200` `data: null` |

### 7.7 `M09` — Personalized Roadmaps (`/api/v1/roadmap`)

| Method & Path | Auth | Request / Path | Response `data` Schema |
|---|---|---|---|
| `GET /api/v1/roadmap/active` | Bearer | None | `200` `RoadmapDto` or `null`: `{ id, userId, goalId, targetRoleId, targetRoleTitle, title, roadmapStatus, totalEstimatedHours, weeklyHoursTarget, versionNumber, overallProgressPercent, milestones: MilestoneDto[], createdAt, updatedAt }` |
| `POST /api/v1/roadmap/generate` | Bearer | `{ targetRoleId, goalId? }` | `200` Generated `RoadmapDto` with `roadmap_phases` and `roadmap_milestones` |
| `POST /api/v1/roadmap/milestones/{id}/complete` | Bearer | Optional body `{ completionEvidenceType? (SELF_REPORTED\|MANUAL_LEARNING_COMPLETION\|PROJECT_DEMONSTRATED), reflectionNotes?, projectArtifactSummary?, projectReferenceUrl?, hoursSpent? }` | `200` Completed `MilestoneDto` (also persists `milestone_completion_records` and `career_passport_entries`) |

### 7.8 `M10` & `M12` — Career Passport & Dashboard (`/api/v1/progress`, `/api/v1/dashboard`)

| Method & Path | Auth | Request | Response `data` Schema |
|---|---|---|---|
| `GET /api/v1/progress/passport` | Bearer | None | `200` `PassportDto`: `{ userId, fullName, email, activeJourney, activeGoalTitle, hollandCode, completedMilestonesCount, totalMilestonesCount, bookmarkedResourcesCount, manualLearningCompletionsCount, demonstratedProjectCompetenceCount, recordedSkillsCount, selfReportedSkills[], verifiedSkills[], entries: PassportEntryDto[], passportGeneratedAt }` |
| `POST /api/v1/progress/passport/entries` | Bearer | `{ entryType (PRACTICAL_PROJECT\|MANUAL_COURSE_COMPLETION\|MILESTONE_COMPLETED\|SELF_REPORTED_SKILL_UPDATE\|CERTIFICATION_SELF_REPORTED), title, summary?, evidenceUrl?, relatedRoleId?, relatedSkillId?, relatedResourceId? }` | `201` `PassportEntryDto` (`{ id, entryType, competenceTier, title, summary, evidenceUrl, recordedAt }`) |
| `GET /api/v1/dashboard/summary` | Bearer | None | `200` `DashboardSummaryDto`: `{ user, profile, activeGoal, activeRoadmap, nextMilestone, latestAssessment, topCareerMatches (top 3), bookmarkedResourcesCount }` |

### 7.9 `M11` — Backend-Mediated AI Explanations (`/api/v1/ai`)

| Method & Path | Auth | Request Schema | Response `data` Schema |
|---|---|---|---|
| `POST /api/v1/ai/explain/assessment` | Bearer | `{ hollandCode, rawScores? }` | `200` `AiExplanationDto`: `{ topic, summary, keyStrengths[], growthOpportunities[], actionableAdvice[], aiGenerated, provider }` |
| `POST /api/v1/ai/explain/career-match` | Bearer | `{ roleTitle, primaryHollandCode?, interestCompatibility?, skillReadiness? }` | `200` `AiExplanationDto` |
| `POST /api/v1/ai/explain/transition` | Bearer | `{ fromRole, toRole, transferableSkills?, missingSkills? }` | `200` `AiExplanationDto` |
| `POST /api/v1/ai/explain/skill-gap` | Bearer | `{ skillName, currentProficiency, targetProficiency }` | `200` `AiExplanationDto` |

---

## 8. Deferred / Pending `M14` Endpoints

- **`DELETE /api/v1/auth/account` (`M14` / `NFR-PRIV-004`):** User-initiated transactional account deletion following the child-first sequence in `docs/DATABASE_SCHEMA.md` §4.6 is scheduled for `M14` hardening (`[NOT YET IMPLEMENTED — TARGET M14]`).
