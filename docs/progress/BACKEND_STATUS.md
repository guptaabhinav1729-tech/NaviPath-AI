# Backend Engineering Status — NaviPath AI

> **Document Status:** `IMPLEMENTED — REVIEW REQUIRED`  
> **Conversation Owner:** Backend Engineering  
> **Module Scope:** Backend Database Contract Alignment, MySQL Runtime Provisioning, and Live Verification (`M00`–`M11` Runtime Ready)  
> **Last Updated:** 2026-11-30  
> **Governance Baseline:** `AGENTS.md`, `docs/DECISION_LOG.md`, `docs/EXECUTION_PLAN.md`, `docs/DATABASE_SCHEMA.md`, `docs/DATA_DICTIONARY.md`, Flyway `V1`–`V8`

---

## 1. Executive Summary

Backend Engineering completed database contract alignment across `M00`–`M10`, resolved Spring Boot `4.1.3` Flyway auto-configuration (`spring-boot-starter-flyway`) and Spring AI `2.0.3` Google GenAI wiring (`gemini-3-flash-preview`), provisioned isolated MySQL `8.0.45` runtime/test connectivity per Project Owner authorization, validated Flyway `V1`–`V8` + Hibernate `ddl-auto: validate` on both `navipath_ai_test` and `navipath_ai`, passed all `29` automated unit/contract/live-MySQL integration tests (`0` failures, `0` skipped), verified live Google Gemini connectivity, and left the Spring Boot backend running on port `9091` for frontend integration.

---

## 2. Database Connectivity & Provisioning (`localhost:3306`, MySQL `8.0.45`)

1. **Development Database (`navipath_ai` via `navipath_app@localhost`):**
   - Verified `navipath_app@localhost` privileges are scoped exclusively to `navipath_ai.*` (`GRANT ALL PRIVILEGES ON navipath_ai.*`, zero `GRANT OPTION` or cross-schema access).
   - Configured Git-ignored `.env` and `backend/src/main/resources/application-local.yml` with `navipath_app`, CSPRNG database password, and CSPRNG 61-character JWT secret (`HS256`). Spring Boot does not use `root`.
2. **Isolated Test Database (`navipath_ai_test` via `navipath_test@localhost`, `ADR-023`):**
   - Provisioned `navipath_ai_test` (`utf8mb4` / `utf8mb4_0900_ai_ci`) and `'navipath_test'@'localhost'` (`SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, REFERENCES, INDEX, ALTER, TRIGGER` on `navipath_ai_test.*` only).
3. **Secret Hygiene Verified:**
   - `git status --short --ignored .env backend/src/main/resources/application-local.yml` confirms both files are strictly ignored (`!!`) and absent from tracked/untracked Git changes.

---

## 3. Defects Discovered & Fixed During Live MySQL Validation

1. **Spring Boot `4.1.3` Flyway Auto-Configuration Starter ([pom.xml](file:///d:/Projects/NaviPath-AI/backend/pom.xml)):**
   - Replaced direct `org.flywaydb:flyway-core` with `org.springframework.boot:spring-boot-starter-flyway` (alongside `flyway-mysql`) so Flyway `12.4.0` executes automatically before Hibernate `EntityManagerFactory` validation.
2. **Missing Required `NOT NULL` Column Mapping (`assessment_results.user_id`):**
   - Live MySQL `INSERT` in `NaviPathIntegrationTests` exposed missing `user_id` mapping on `AssessmentResult`; mapped `@Column(name = "user_id", nullable = false) private Long userId`, populated it in `AssessmentService`, and tightened `EntitySchemaContractTest` to assert every non-default `NOT NULL` DDL column across `V1`–`V7` is mapped.
3. **MySQL `CHECK` Constraints (`chk_roadmaps_hours`, `chk_roadmap_phases_hours`):**
   - Removed `(short) 0` initial defaults on `UserRoadmap.totalEstimatedHours` and `RoadmapPhase.estimatedHours` (where `V7` enforces `IS NULL OR >= 1`) and updated `RoadmapService` to store `null` until positive hours are summed.
4. **Profile Skills Provenance Consistency (`FR-PROGRESS-003`):**
   - Verified `ProfileService.updateSkills` enforces `SkillEvidenceSource.SELF_REPORTED` while `RoadmapService.completeMilestone` (`PROJECT_DEMONSTRATED`) persists `CareerPassportEntry` (`DEMONSTRATED_PROJECT_COMPETENCE`), keeping self-reported skills strictly separate from `verifiedSkills`.

---

## 4. Test & Live Verification Record (`29/29 PASSED`)

- **Automated Test Suite (`.\mvnw.cmd "-Dmaven.repo.local=D:\DevelopmentCaches\NaviPath-AI\maven" clean test` against `navipath_ai_test`):**
  - `Tests run: 29, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`)
  - Includes:
    - `NaviPathApplicationTests` (`1/1 PASSED`): Flyway `V1`–`V8` + Hibernate `ddl-auto: validate` + `TestDatabaseSafetyGuard` on `navipath_ai_test`.
    - `NaviPathIntegrationTests` (`1/1 PASSED`): Live MySQL end-to-end MockMvc HTTP security & persistence test covering `/actuator/health`, RFC 9457 `401`, `/api/v1/auth/csrf`, `/register` + `HttpOnly` `NAVIPATH_REFRESH`, `/refresh` rotation + replay `REUSE_DETECTED` family revocation, `/login`, `/profile` & `/profile/skills`, 60-item `/assessment/submit` (`assessment_results`), `/career/*` + `/match`, `/transition/analysis`, `/goal` activation/switching (`UK_career_goals_single_active`), `/learning/*` bookmarks + manual completion, `/roadmap/generate` + `/milestones/{id}/complete` -> `/progress/passport` & `/dashboard/summary`, `/ai/explain/assessment` (fallback in test profile), `/logout`, and full FK child-first cleanup.
    - `EntitySchemaContractTest` (`1/1 PASSED`), `GeminiAiServiceImplTest` (`2/2 PASSED`), `RiasecScoringEngineTest` (`2/2 PASSED`), `AuthServiceTest` (`2/2 PASSED`), `CareerMatchingEngineTest` (`1/1 PASSED`), `ControllerContractMockMvcTest` (`3/3 PASSED`), `TestDatabaseSafetyGuardTest` (`3/3 PASSED`), `GoalServiceTest` (`1/1 PASSED`), `LearningServiceTest` (`3/3 PASSED`), `ProfileServiceTest` (`2/2 PASSED`), `PassportServiceTest` (`1/1 PASSED`), `RoadmapServiceTest` (`2/2 PASSED`), `JwtTokenProviderTest` (`3/3 PASSED`), `TransitionEngineTest` (`1/1 PASSED`).
- **Database Verification Scripts (`verify_mysql_environment.sql` & `validate_reference_data.sql`):**
  - **Executed on `navipath_ai_test` (`navipath_test`):** `PASSED` (`34` InnoDB `utf8mb4_0900_ai_ci` app tables + `flyway_schema_history` (`8` rows); `60` RIASEC questions; `9` sectors; `12` domains; `17` roles; `42` canonical skills; `22` providers; `25` HTTPS verified learning resources).
  - **Executed on `navipath_ai` (`navipath_app`):** `PASSED` (`34` InnoDB `utf8mb4_0900_ai_ci` app tables + `flyway_schema_history` (`8` rows); exact matching reference counts; zero synthetic user rows left in `navipath_ai`).
- **Live Backend Server (`http://localhost:9091`, profile `local`, running daemon):**
  - `GET /actuator/health` -> `200`, `{"status":"UP"}` (`show-details: never`)
  - `GET /api/v1/career/sectors` (`9`), `GET /api/v1/learning/resources` (`25`), `GET /api/v1/assessment/questions` (`60`) -> `200`
  - Live `POST /api/v1/auth/csrf` -> `/register` (`HttpOnly` cookie) -> `/refresh` -> `/auth/me` -> `/logout` -> `PASSED` (synthetic smoke user cleaned afterward)
  - Live Gemini AI connectivity (`POST /api/v1/ai/explain/assessment`): `PASSED` (`success=true`, `aiGenerated=true`, `provider=Google Gemini (gemini-3-flash-preview)`)

---

## 5. Runtime State & Remaining Governance Notes

- **Backend Daemon Status:** `RUNNING` on `http://localhost:9091` (`java -jar backend/target/navipath-backend-0.1.0-SNAPSHOT.jar`, `local` profile connected to `navipath_ai` as `navipath_app`, ready for frontend integration).
- **Pending Governance/Contract Follow-ups:** Update `docs/API_CONTRACT.md` Section 7 (`M02`–`M11`) upon Central Governance review; root `.env.example` `DB_URL` still lacks `tinyInt1isBit=false` (local `.env` and `application.yml` already enforce it).
