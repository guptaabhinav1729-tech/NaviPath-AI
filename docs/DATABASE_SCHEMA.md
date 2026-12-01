# DATABASE SCHEMA CONTRACT — NAVIPATH AI

> **Document Status:** `IMPLEMENTED — REVIEW REQUIRED` (`M00-DB-01` through `M10` Schema Baseline)  
> **Baseline Date:** 2026-11-29  
> **Owner:** Database Engineering Conversation  
> **DBMS Target:** MySQL Community Server `8.0.45` (`InnoDB`, `utf8mb4`, `utf8mb4_0900_ai_ci`)  
> **Canonical Flyway Path:** `backend/src/main/resources/db/migration/` (`V1`–`V8`, 34 tables)

---

## 1. Schema Standards & JPA Validation Contract (`ADR-018`–`ADR-022`)

| Standard | Canonical Database Rule | Backend JPA / Hibernate 7 Expectation (`ddl-auto: validate`) |
|---|---|---|
| Storage Engine | `ENGINE=InnoDB` on every table | Transactional `@Transactional` integrity |
| Charset & Collation | `DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci` | JDBC `useUnicode=true&characterEncoding=UTF-8` |
| Identifier Naming | Strictly lowercase `snake_case` (`lower_case_table_names=1` verified in `my.ini`) | Exact lowercase table/column names |
| Primary Keys (`ADR-021`) | `BIGINT NOT NULL AUTO_INCREMENT` | `Long` with `@GeneratedValue(strategy = GenerationType.IDENTITY)`; serialize as decimal strings in REST JSON |
| Timestamps (`ADR-022`) | `DATETIME(6)` stored in UTC | `java.time.Instant`; set `hibernate.jdbc.time_zone: UTC`, `hibernate.type.preferred_instant_jdbc_type: TIMESTAMP_UTC` (or `@JdbcTypeCode(SqlTypes.TIMESTAMP)` if required by Hibernate 7 validator), and JDBC `connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true` |
| Dates | `DATE` | `java.time.LocalDate` |
| Booleans | `TINYINT(1)` with `CHECK (col IN (0, 1))` | `Boolean`/`boolean`; set `spring.jpa.properties.hibernate.type.preferred_boolean_jdbc_type: TINYINT` (prevents `BIT(1)` vs `TINYINT` mismatch on `ddl-auto: validate`) |
| Enums | `VARCHAR(n)` with explicit `CHECK (col IN (...))` | `@Enumerated(EnumType.STRING)` with matching `@Column(length = n)` |
| Small Integers | `TINYINT` (`0–4`, `1–5`, `1–80`) / `SMALLINT` (orders, hours) / `INT` | Map `TINYINT` to `Byte` (or `Integer` + `@JdbcTypeCode(SqlTypes.TINYINT)`); `SMALLINT` to `Short` (or `Integer` + `@JdbcTypeCode(SqlTypes.SMALLINT)`); `INT` to `Integer` |
| Text Columns | Bounded `VARCHAR(n)` (max `2500`) | Standard `String` with `@Column(length = n)` — avoids `@Lob` mapping friction |
| DDL Management | Flyway `12.4.0` (`flyway-core` + `flyway-mysql`) | `spring.jpa.hibernate.ddl-auto: validate`, `spring.sql.init.mode: never` |

> **Important Hibernate 7 `application.yml` Snippet for Backend Engineering:**
> ```yaml
> spring:
>   jpa:
>     hibernate:
>       ddl-auto: validate
>     properties:
>       hibernate:
>         dialect: org.hibernate.dialect.MySQLDialect
>         jdbc:
>           time_zone: UTC
>         type:
>           preferred_boolean_jdbc_type: TINYINT
>           preferred_instant_jdbc_type: TIMESTAMP_UTC
> ```

---

## 2. Entity-Relationship Overview (`M00`–`M10`)

```mermaid
erDiagram
    users ||--o{ refresh_tokens : "has sessions"
    users ||--o| user_profiles : "has profile"
    users ||--o{ user_educations : "has education"
    users ||--o{ user_experiences : "has experience"
    users ||--o{ user_skills : "declares explicit skills"
    skills ||--o{ user_skills : "catalog reference (nullable)"

    users ||--o{ assessment_attempts : "starts RIASEC"
    assessment_attempts ||--o{ assessment_responses : "answers"
    riasec_questions ||--o{ assessment_responses : "prompted in"
    assessment_attempts ||--o{ assessment_dimension_scores : "scores R-I-A-S-E-C"
    assessment_attempts ||--o| assessment_results : "computes code"

    career_sectors ||--o{ career_domains : "contains"
    career_domains ||--o{ career_roles : "contains"
    career_roles ||--o{ role_interest_mappings : "RIASEC target"
    career_roles ||--o{ role_skill_requirements : "requires"
    skills ||--o{ role_skill_requirements : "required by"
    career_roles ||--o{ career_transition_paths : "source/target"
    skills ||--o{ transferable_skill_mappings : "bridges"

    users ||--o{ career_recommendation_runs : "runs discovery"
    career_recommendation_runs ||--o{ career_recommendations : "ranks"
    career_roles ||--o{ career_recommendations : "recommended"

    users ||--o{ career_transition_analyses : "analyzes transition"
    career_transition_analyses ||--o{ transition_skill_gaps : "identifies gaps"
    career_roles ||--o{ career_transition_analyses : "target/source"

    users ||--o{ career_goals : "active/saved goals"
    career_roles ||--o{ career_goals : "goal role"

    learning_providers ||--o{ learning_resources : "publishes"
    learning_resources ||--o{ learning_resource_skills : "teaches"
    learning_resources ||--o{ learning_resource_roles : "supports"
    users ||--o{ user_resource_bookmarks : "bookmarks/completes"

    career_goals ||--o{ roadmaps : "has roadmaps"
    roadmaps ||--o{ roadmap_phases : "ordered phases"
    roadmap_phases ||--o{ roadmap_milestones : "ordered milestones"
    roadmap_milestones ||--o| milestone_completion_records : "completion log"
    users ||--o{ career_passport_entries : "Career Passport"
```

---

## 3. Migration Inventory (`backend/src/main/resources/db/migration/`)

| Migration File | Modules Covered | Purpose | Tables Created |
|---|---|---|---|
| `V1__m00_m01_foundation_auth.sql` | `M00`, `M01` | Core auth identity & stateful refresh-token rotation/family revocation | `users`, `refresh_tokens` |
| `V2__m02_user_profiles_and_skills.sql` | `M02` | Canonical `skills` catalog (42 seeded) + user profiles, education, experience, explicit `0–4` skills | `skills`, `user_profiles`, `user_educations`, `user_experiences`, `user_skills` |
| `V3__m03_riasec_assessment.sql` | `M03` | 60 original RIASEC items (10/dim) + attempts, responses, dimension scores, results | `riasec_questions`, `assessment_attempts`, `assessment_responses`, `assessment_dimension_scores`, `assessment_results` |
| `V4__m04_career_knowledge_base_schema.sql` | `M04` | Multidisciplinary sectors, domains, roles, RIASEC mappings, skill reqs, transitions, transfer rules | `career_sectors`, `career_domains`, `career_roles`, `role_interest_mappings`, `role_skill_requirements`, `career_transition_paths`, `transferable_skill_mappings` |
| `V5__m04_career_knowledge_base_seed.sql` | `M04` | Verified multidisciplinary reference data (9 sectors, 12 domains, 17 roles, 10 transitions, 18 skill bridges) | *Seed data only* |
| `V6__m05_m06_m07_intelligence_and_goals.sql` | `M05`, `M06`, `M07` | Discovery recommendation snapshots, transition gap analyses, saved/active career goals | `career_recommendation_runs`, `career_recommendations`, `career_transition_analyses`, `transition_skill_gaps`, `career_goals` |
| `V7__m08_m09_m10_learning_roadmaps_passport.sql` | `M08`, `M09`, `M10` | Learning providers/resources, bookmarks, roadmaps, phases, milestones, completions, Career Passport | `learning_providers`, `learning_resources`, `learning_resource_skills`, `learning_resource_roles`, `user_resource_bookmarks`, `roadmaps`, `roadmap_phases`, `roadmap_milestones`, `milestone_completion_records`, `career_passport_entries` |
| `V8__m08_learning_hub_seed.sql` | `M08` | Curated verified Learning Hub catalog (22 providers, 25 resources, 60 skill links, 39 role links) | *Seed data only* |

---

## 4. Key Integrity Rules & Business Invariants

1. **Zero Job-Title Skill Inference (`DEC-008`, `FR-PROFILE-005`):** `user_experiences` stores job titles and industries strictly as biographical context; `user_skills` is populated solely from explicit user input (`SELF_REPORTED`) or tracked completions/projects (`MANUAL_COURSE_COMPLETION`, `PROJECT_DEMONSTRATED`).
2. **At Most One Active Career Goal Per User (`M07`, `career_goals`):**
   - `career_goals` defines a MySQL 8.0 `VIRTUAL` generated column:
     ```sql
     active_user_id BIGINT GENERATED ALWAYS AS (
         CASE WHEN goal_status = 'ACTIVE' THEN user_id ELSE NULL END
     ) VIRTUAL
     ```
     paired with `CONSTRAINT uk_career_goals_one_active_user UNIQUE (active_user_id)`.
   - Multiple `SAVED`, `PAUSED`, `COMPLETED`, or `ARCHIVED` goals per user yield `NULL` in `active_user_id` and coexist cleanly, while two simultaneous `ACTIVE` rows for the same `user_id` are atomically rejected by InnoDB.
   - **JPA Note:** Do not map `active_user_id` as a writable entity property (`insertable = false, updatable = false` if mapped, or omit from the JPA entity entirely—Hibernate `ddl-auto: validate` ignores unmapped columns).
3. **Refresh-Token Reuse Detection (`ADR-013`, `V1`):**
   - `refresh_tokens` stores only the 64-char SHA-256 hex digest (`token_hash`, `UNIQUE`) grouped by `token_family_id` (36-char UUID).
   - If a token with non-null `revoked_at` or `rotated_at` is re-presented on `/api/v1/auth/refresh`, Backend executes `UPDATE refresh_tokens SET revoked_at = :now, revocation_reason = 'REUSE_DETECTED' WHERE token_family_id = :familyId AND revoked_at IS NULL`.
4. **RIASEC Duplicate-Submission & Tie-Breaking (`FR-ASSESSMENT-002`, `FR-ASSESSMENT-003`):**
   - `assessment_attempts.submission_token` (`UNIQUE`) guards idempotent submit requests.
   - `assessment_responses` enforces `UNIQUE (attempt_id, question_id)` and `response_value BETWEEN 1 AND 5`.
   - `assessment_dimension_scores` stores `raw_score` (`10–50`) and `normalized_score` (`(raw - 10) / 40 * 100`, `0.00–100.00`).
   - Deterministic tie-breaking order documented for Backend: sort by `normalized_score DESC`, then canonical RIASEC precedence (`R`, `I`, `A`, `S`, `E`, `C`), setting `assessment_results.tie_breaker_applied = 1` whenever top-3 selection required a tie-break.
5. **Competence Provenance Distinction (`FR-PROGRESS-003`, `DEC-008`):**
   - `milestone_completion_records.completion_evidence_type` distinguishes `SELF_REPORTED`, `MANUAL_LEARNING_COMPLETION`, and `PROJECT_DEMONSTRATED`.
   - `career_passport_entries.competence_tier` explicitly separates `SELF_REPORTED_ACTIVITY`, `MANUAL_LEARNING_COMPLETION`, and `DEMONSTRATED_PROJECT_COMPETENCE`.
6. **Avoidance of InnoDB Diamond Cascade Collisions (`ERROR 1451` Prevention):**
   - Transitive `user_id` columns were intentionally omitted from strict child aggregates (`assessment_results` owns via `attempt_id`; `roadmaps` owns via `career_goal_id`; `roadmap_phases` via `roadmap_id`; `roadmap_milestones` via `phase_id`; `milestone_completion_records` via `milestone_id`) so every `ON DELETE CASCADE` chain forms a single non-diamond tree.
   - **Required `M14` (`NFR-PRIV-004`) Account Deletion Sequence:** Because cross-branch nullable FKs (`ON DELETE SET NULL`) exist (e.g., `career_passport_entries.related_milestone_id`, `career_goals.source_transition_analysis_id`, `transition_skill_gaps.matched_user_skill_id`, `career_recommendation_runs.assessment_attempt_id`), Backend's transactional `AccountDeletionService` must delete user records in explicit child-first order rather than relying solely on a blind single `DELETE FROM users`:
     1. `career_passport_entries` (`WHERE user_id = :uid`)
     2. `milestone_completion_records` / `roadmap_milestones` / `roadmap_phases` / `roadmaps` (via `career_goal_id`)
     3. `career_goals` (`WHERE user_id = :uid`)
     4. `transition_skill_gaps` / `career_transition_analyses` (`WHERE user_id = :uid`)
     5. `career_recommendations` / `career_recommendation_runs` (`WHERE user_id = :uid`)
     6. `user_resource_bookmarks` (`WHERE user_id = :uid`)
     7. `assessment_results` / `assessment_dimension_scores` / `assessment_responses` / `assessment_attempts` (`WHERE user_id = :uid`)
     8. `user_skills`, `user_experiences`, `user_educations`, `user_profiles`, `refresh_tokens` (`WHERE user_id = :uid`)
     9. `users` (`WHERE id = :uid`)

---

## 5. Immediate Backend Engineering Handoff Checklist

1. **M00 & M01 (`V1`):** Map `User` (`users`) and `RefreshToken` (`refresh_tokens`). Return `users.id` as decimal string in JSON (`ADR-021`). Return `active_journey` in `GET /api/v1/auth/me`.
2. **M02 (`V2`):** Map `Skill` (`skills`, read-only catalog), `UserProfile` (`user_profiles`), `UserEducation` (`user_educations`), `UserExperience` (`user_experiences`), and `UserSkill` (`user_skills`, `0–4` proficiency). Normalize `normalized_name = slug` or `lowercase(trim(skillName))` before persistence.
3. **M03 (`V3`):** Map `RiasecQuestion` (`riasec_questions`, read-only 60 rows), `AssessmentAttempt`, `AssessmentResponse`, `AssessmentDimensionScore`, `AssessmentResult`. Always attach the mandatory non-clinical exploratory disclaimer in `assessment_results.exploratory_disclaimer`.
4. **M04–M07 (`V4`–`V6`):** Enforce `career_roles.support_tier` rules (`AI_EXPLORATORY` roles have `interest_compatibility_score = NULL` in `career_recommendations`). Enforce goal switching in a single `@Transactional` block: pause old `ACTIVE` goal (`goal_status = 'PAUSED', paused_at = now`) before activating the target goal (`goal_status = 'ACTIVE', activated_at = now`).
5. **M08–M10 (`V7`–`V8`):** Query `learning_resources` deterministically; never alter `official_url` or fabricate `verified_price`. Enforce sequential prerequisite checks across `roadmap_phases.phase_order` and `roadmap_milestones.milestone_order` in service logic.
