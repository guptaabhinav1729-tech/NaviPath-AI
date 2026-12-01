# AI ARCHITECTURE — NAVIPATH AI

> **Document Status:** `IMPLEMENTED — REVIEW REQUIRED` (Module `M11` + Runtime AI Configuration)  
> **Updated Date:** 2026-11-30  
> **Owner:** **Backend Engineering Conversation** *(per `AGENTS.md` §4 & `ADR-025`)*  
> **Governance Baseline:** `T4`, `ADR-025`, `DEC-005`, `DEC-008`, `DEC-011`

---

## 1. Architectural Principles & Authority Boundary

NaviPath AI enforces a **deterministic-first, backend-exclusive AI architecture** (`ADR-025`, `DEC-005`):

1. **Zero Frontend AI Keys or Calls:** All Gemini integration resides strictly in the Spring Boot backend (`com.navipath.ai.ai.*`). No `GEMINI_API_KEY`, SDK, or prompt logic is exposed to `frontend/` or `VITE_*` variables.
2. **Deterministic Authority Over Outcomes:** Deterministic domain engines always compute quantitative truth before any AI narrative generation runs:
   - `RiasecScoringEngine`: computes raw RIASEC sums, normalized `0–100` dimension scores, primary 3-letter Holland Code, and tie-breaking.
   - `CareerMatchingEngine`: computes deterministic skill coverage percentages, weighted RIASEC interest affinity (`null` for `AI_EXPLORATORY` roles or missing assessment), and pathway feasibility.
   - `TransitionEngine`: computes transferable skills, improvable skills, missing skills, readiness percentage, and transition timeline estimates.
   - `RoadmapService`: builds persisted milestone phases and estimates strictly from cataloged database requirements.
3. **Explanation & Synthesis Role Only (`NFR-AI-*`, `DEC-008`):** Gemini is used solely to generate concise natural-language explanation summaries (`summary` field on `AiExplanationDto`) for already-computed assessments, career matches, transitions, and skill gaps. It never invents salary guarantees, placement statistics, mentor personas, unverified URLs, or inferred user skills.

---

## 2. Technology Stack & Spring AI 2.0.3 Auto-Configuration

| Component | Implementation |
|---|---|
| Dependency | `org.springframework.ai:spring-ai-starter-model-google-genai` (Spring AI BOM `2.0.3`, Spring Boot `4.1.3`) |
| Default Runtime Model | `gemini-3-flash-preview` (`GEMINI_MODEL` env override; verified via controlled live smoke test on 2026-11-30) |
| Legacy / Unavailable Models | `gemini-2.5-flash` returned HTTP `404` ("no longer available to new users" during live API check); `gemini-3.8-flash`, `gemini-flash-latest`, `gemini-3.1-flash-lite` timed out at `10000ms` during smoke testing |
| Enablement Gate | `AI_ENABLED` (`ai.gemini.enabled`, defaults to `false` in `application.yml` and `false` in `application-test.yml`) |
| Startup Provider Gating | `com.navipath.ai.config.AiProviderGatingPostProcessor` (`META-INF/spring.factories`) |

### Startup Gating Behavior (`AiProviderGatingPostProcessor`)

Spring AI `2.0.3` `GoogleGenAiChatAutoConfiguration` activates by default unless `spring.ai.model.chat` disables it (`none`), throwing `IllegalStateException` if `spring.ai.google.genai.api-key` is blank. `AiProviderGatingPostProcessor` runs at `Ordered.LOWEST_PRECEDENCE` after `ConfigDataEnvironmentPostProcessor`:

- When `ai.gemini.enabled=true` **and** a non-blank, non-placeholder `ai.gemini.api-key` (`GEMINI_API_KEY`) is configured, it sets:
  - `spring.ai.model.chat=google-genai`
  - `spring.ai.google.genai.api-key=<trimmed key>`
- Otherwise (default `AI_ENABLED=false`, test profile, or missing/placeholder key), it overrides `spring.ai.model.chat=none` so the backend boots cleanly using deterministic guidance without requiring an external AI key or touching external endpoints.

---

## 3. Data Flow & PII Minimization (`DEC-011`)

```
Client (React SPA)
   │  POST /api/v1/ai/explain/{assessment|career-match|transition|skill-gap}
   │  (Authorization: Bearer <accessToken>)
   ▼
AiController
   │  Bean Validation (@Valid)
   ▼
GeminiAiServiceImpl (@Primary implements AiService)
   ├── [If !aiEnabled || key invalid || ChatModel absent] ──▶ DeterministicFallbackAiService
   └── [If enabled & ChatModel available]
         ├── Build stripped non-PII prompt (Holland code / role title / percentages / skill levels)
         ├── chatModel.call(new Prompt(...))
         ├── Success: merge Gemini narrative into deterministic strengths/growth/advice scaffold
         │            (aiGenerated = true, provider = "Google Gemini (<model>)")
         └── Exception / Timeout: log warning (no secrets logged) ──▶ DeterministicFallbackAiService
```

### Prompt Privacy Rules

Requests handled by `GeminiAiServiceImpl` serialize **only** anonymized domain attributes:
- `explainAssessment`: 3-letter `hollandCode` (no user ID, name, email, or account metadata).
- `explainCareerMatch`: `roleTitle`, formatted `interestCompatibility` (or `"exploratory (not numerically scored)"` when `null`), and `skillReadiness`.
- `explainTransition`: `fromRole` and `toRole`.
- `explainSkillGap`: `skillName`, `currentProficiency`, `targetProficiency`.

No user PII, credentials, emails, JWTs, or database primary keys are included in outbound Gemini prompts.

---

## 4. API Endpoints & Response Contract (`/api/v1/ai`)

All endpoints in `com.navipath.ai.ai.controller.AiController` require a valid Bearer JWT and return `ApiResponse<AiExplanationDto>`:

| Endpoint | Request DTO | Notes |
|---|---|---|
| `POST /api/v1/ai/explain/assessment` | `ExplainAssessmentRequest` | Explains Holland Code profile |
| `POST /api/v1/ai/explain/career-match` | `ExplainCareerMatchRequest` | Explains fit between user profile and target role (`interestCompatibility` nullable) |
| `POST /api/v1/ai/explain/transition` | `ExplainTransitionRequest` | Explains shift from current role to target role |
| `POST /api/v1/ai/explain/skill-gap` | `ExplainSkillGapRequest` | Explains progression from current (`0–4`) to target (`0–4`) proficiency |

### `AiExplanationDto` Fields

- `topic` (`String`)
- `summary` (`String` — Gemini-generated when `aiGenerated == true`, deterministic template otherwise)
- `keyStrengths` (`List<String>`)
- `growthOpportunities` (`List<String>`)
- `actionableAdvice` (`List<String>`)
- `aiGenerated` (`boolean` — Jackson serializes getter `isAiGenerated()` as `"aiGenerated"`)
- `provider` (`String` — `"Google Gemini (<geminiModel>)"` or `"Deterministic Guidance Engine"`)

---

## 5. Graceful Fallback & Resilience Guarantees

1. **Deterministic Scaffolding (`DeterministicFallbackAiService`):** Always produces complete, schema-valid `AiExplanationDto` payloads (`aiGenerated=false`, `provider="Deterministic Guidance Engine"`).
2. **Runtime Exception Containment:** Every `GeminiAiServiceImpl` method wraps `chatModel.call(...)` in `try { ... } catch (Exception e)` and returns the deterministic fallback response rather than bubbling HTTP `500`/`502` to the UI.
3. **Configuration Note on Timeouts & Retries:** `application.yml` declares `ai.gemini.timeout-seconds: 15` and `ai.gemini.max-retries: 2` as operational configuration metadata; `GeminiAiServiceImpl` currently relies on the underlying Spring AI `ChatModel` HTTP client defaults plus immediate deterministic fallback on failure rather than custom in-code retry loops or rate limiters.
4. **Health Check Isolation (`ADR-022`, `DEC-006`):** `GET /actuator/health` does not depend on or invoke Gemini.

---

## 6. Verification Evidence

- **Controlled Live Gemini Smoke Test (2026-11-30):** Executed via Spring AI `2.0.3` `GoogleGenAiChatModel` (`com.google.genai.Client`) against live `GEMINI_API_KEY` from local Windows User environment using `gemini-3-flash-preview`. Returned valid JSON (`{"status":"OK","note":"career guidance ready"}`).
- **Automated Test Suite (`GeminiAiServiceImplTest`):** Tests execute offline (`spring.ai.model.chat=none`) with mocked `ObjectProvider<ChatModel>`, verifying deterministic fallback when AI is disabled/`ChatModel` is absent and safe null handling for exploratory career matches (`interestCompatibility == null`). No live Gemini API calls occur in Maven builds.
