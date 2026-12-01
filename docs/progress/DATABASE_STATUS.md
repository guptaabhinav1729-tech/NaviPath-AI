# DATABASE ENGINEERING STATUS REPORT — SPRINT 01 (`M00`–`M10`)

> **Module IDs:** `M00-DB-01`, `M01-DB-01`, `M02-DB-01`, `M03-DB-01`, `M04-DB-01`, `M05-DB-01`, `M06-DB-01`, `M07-DB-01`, `M08-DB-01`, `M09-DB-01`, `M10-DB-01`  
> **Module Name:** NaviPath AI MVP Database Foundation, Schema Contracts, Flyway Migrations & Verified Reference Catalog  
> **Responsible Conversation:** Database Engineering  
> **Status:** `IMPLEMENTED — REVIEW REQUIRED` *(Offline DDL, reference data, contracts & validation scripts complete; live MySQL authenticated verification & Flyway execution against `navipath_ai_test` / `navipath_ai` pending interactive MySQL credentials / test-DB provisioning)*  
> **Governance Version:** Baseline `2026-11-29` (`AGENTS.md`, `DECISION_LOG.md`, `EXECUTION_PLAN.md`)  
> **Approved Decision References:** `D1`–`D4` (`APPROVED`), `T3` (`APPROVED`), `ADR-018`–`ADR-023` (`APPROVED`), `ADR-026`–`ADR-029` (`APPROVED`), `DEC-007`–`DEC-010` (`APPROVED`); `M07` (`D5` scope) & `M09` (`D6` scope) implemented in reduced MVP schema scope per Sprint 01 authorization.

---

## 1. Prerequisites & Readiness Check

- **Governance & Contracts Reviewed:** `AGENTS.md`, `docs/PRODUCT_REQUIREMENTS.md`, `docs/ARCHITECTURE.md`, `docs/TECH_STACK.md`, `docs/EXECUTION_PLAN.md`, `docs/DECISION_LOG.md`, `docs/API_CONTRACT.md`, `docs/progress/CORE_STATUS.md`.
- **Workspace & Ownership Verification:** Exclusive write paths respected (`backend/src/main/resources/db/migration/`, `database/`, `docs/DATABASE_SCHEMA.md`, `docs/DATA_DICTIONARY.md`, `docs/progress/DATABASE_STATUS.md`). Zero modifications made to Java, frontend, or central governance files. Zero duplicate `database/migrations/` directory created (`ADR-018`).
- **Environment Observation (`2026-11-29`):**
  - `D:\MySql\bin\mysql.exe` `8.0.45` verified; Windows service `MYSQL80` `Running` on `localhost:3306`.
  - `C:\ProgramData\MySQL\MySQL Server 8.0\my.ini` inspected: `InnoDB`, `lower_case_table_names=1`, strict `sql-mode`.
  - Unauthenticated connection test confirmed password authentication is enforced for `navipath_app`@`localhost` (`ERROR 1045`).

---

## 2. Scope Implemented

Designed and authored the complete normalized MySQL `8.0.45` schema (**34 tables**, **8 Flyway migrations `V1`–`V8`**) and database documentation covering:
- **`M00` / `M01` (`V1`):** `users`, `refresh_tokens` (email uniqueness, BCrypt hash, 64-char SHA-256 refresh token hash, `token_family_id` rotation/reuse family revocation).
- **`M02` (`V2`):** `skills` (42 canonical multidisciplinary skills), `user_profiles`, `user_educations`, `user_experiences`, `user_skills` (explicit `0–4` self-reported scale; zero job-title inference).
- **`M03` (`V3`):** `riasec_questions` (60 original exploratory questions, 10 per R/I/A/S/E/C, interleaved order `1..60`), `assessment_attempts` (idempotent `submission_token`), `assessment_responses` (1–5 Likert scale), `assessment_dimension_scores`, `assessment_results`.
- **`M04` (`V4`–`V5`):** `career_sectors` (9 sectors), `career_domains` (12 domains), `career_roles` (17 roles across `FULLY_SUPPORTED`, `PARTIALLY_SUPPORTED`, `AI_EXPLORATORY`), `role_interest_mappings` (102 mappings, 6 per role summing to `1.000`), `role_skill_requirements` (95 mappings), `career_transition_paths` (10 paths including all 6 prioritized switches/pivots), `transferable_skill_mappings` (18 skill bridges).
- **`M05` / `M06` / `M07` (`V6`):** `career_recommendation_runs`, `career_recommendations`, `career_transition_analyses`, `transition_skill_gaps`, `career_goals` (single `ACTIVE` goal per user enforced atomically via MySQL virtual generated column `active_user_id` + `UNIQUE` constraint, plus `SAVED`/`PAUSED` goal preservation).
- **`M08` / `M09` / `M10` (`V7`–`V8`):** `learning_providers` (22 verified providers), `learning_resources` (25 verified resources with directly verified official HTTPS URLs and transparent pricing categories), `learning_resource_skills` (60 mappings), `learning_resource_roles` (39 mappings), `user_resource_bookmarks`, `roadmaps`, `roadmap_phases`, `roadmap_milestones`, `milestone_completion_records`, `career_passport_entries` (distinguishing `SELF_REPORTED_ACTIVITY`, `MANUAL_LEARNING_COMPLETION`, and `DEMONSTRATED_PROJECT_COMPETENCE`).

---

## 3. Files Created

| File | Purpose |
|---|---|
| `backend/src/main/resources/db/migration/V1__m00_m01_foundation_auth.sql` | `M00`/`M01` DDL (`users`, `refresh_tokens`) |
| `backend/src/main/resources/db/migration/V2__m02_user_profiles_and_skills.sql` | `M02` DDL (`skills`, `user_profiles`, `user_educations`, `user_experiences`, `user_skills`) + 42 canonical skills |
| `backend/src/main/resources/db/migration/V3__m03_riasec_assessment.sql` | `M03` DDL + 60 exploratory RIASEC questions |
| `backend/src/main/resources/db/migration/V4__m04_career_knowledge_base_schema.sql` | `M04` DDL (7 career knowledge tables) |
| `backend/src/main/resources/db/migration/V5__m04_career_knowledge_base_seed.sql` | `M04` multidisciplinary reference catalog seed |
| `backend/src/main/resources/db/migration/V6__m05_m06_m07_intelligence_and_goals.sql` | `M05`/`M06`/`M07` DDL (`career_recommendation_*`, `career_transition_*`, `career_goals`) |
| `backend/src/main/resources/db/migration/V7__m08_m09_m10_learning_roadmaps_passport.sql` | `M08`/`M09`/`M10` DDL (10 tables) |
| `backend/src/main/resources/db/migration/V8__m08_learning_hub_seed.sql` | `M08` verified Learning Hub catalog seed |
| `docs/DATABASE_SCHEMA.md` | Canonical schema architecture, ER diagram, Hibernate 7 validation settings, `M14` deletion order |
| `docs/DATA_DICTIONARY.md` | Complete column, constraint, enum & JPA mapping dictionary for all 34 tables |
| `docs/progress/DATABASE_STATUS.md` | This database status & handoff report |
| `database/README.md` | Consolidated owner verification, `navipath_ai_test` provisioning & QA validation runbook |
| `database/scripts/verify_mysql_environment.sql` | Read-only environment, charset/collation, UTC, grants & table audit SQL |
| `database/scripts/provision_test_database.sql` | Restricted `navipath_ai_test` / `navipath_test` provisioning template (placeholder secret) |
| `database/scripts/validate_reference_data.sql` | Post-migration read-only QA assertions |
| `database/testdata/synthetic_test_users.sql` | Synthetic-only (`@example.test`) test profiles for `navipath_ai_test` |

- **Files Modified:** None outside newly created DB-owned files (`V8` edited before completion to fix 5 `resource_type` literals).
- **Database Changes (Live MySQL):** None executed yet (offline authoring only; zero destructive operations run).
- **Migration Versions:** `V1` through `V8`.
- **API Contract Changes:** None modified (`docs/API_CONTRACT.md` owned by Backend Engineering).
- **Frontend Changes:** None.
- **Configuration / Dependencies Added:** None (SQL/docs only).

---

## 4. Validation & Test Execution Summary

| Check | Status | Observed Details |
|---|---|---|
| Local MySQL Binary & Service Check | `PASSED` | `mysql.exe` `8.0.45`, service `MYSQL80` `Running`, port `3306` listening, `lower_case_table_names=1`, `INNODB`. |
| Offline Static SQL & Referential Audit (`V1`–`V8`) | `PASSED` | Verified 34 `CREATE TABLE` definitions, 0 duplicate `database/migrations/` folder, 60 RIASEC questions (`10` per R/I/A/S/E/C, orders `1..60`), 42 unique skills, 9 sectors, 12 domains, 17 roles, 102 interest weights (all 17 roles sum to `1.000`), 95 role-skill pairs (0 duplicates), 10 transition paths, 18 transferable skill pairs, 22 providers, 25 resources (28 unique verified HTTPS URLs), 60 resource-skill pairs, 39 resource-role pairs, zero invalid `resource_type` tokens. |
| Official Learning Hub URL Verification (`search_web`) | `PASSED` | All provider and resource URLs in `V8` were directly verified via web search tool outputs (`2026-11-29`). |
| Authenticated Check of `navipath_ai` (`navipath_app` grants, actual DB charset/collation, UTC session) | `BLOCKED` / `PENDING` | No interactive MySQL password or `mysql_config_editor` login-path configured in non-interactive shell (`ERROR 1045`). |
| Isolated Test DB (`navipath_ai_test` / `navipath_test`) Verification & Flyway Dry-Run | `BLOCKED` / `PENDING` | Unauthenticated handshake failed (`ERROR 2013`); requires owner interactive verification/provisioning via `database/README.md`. |
| Hibernate `ddl-auto: validate` Execution Against Live MySQL | `NOT APPLICABLE` / `PENDING` | Pending test DB auth AND resolution of Backend provisional entity conflicts noted below. |

---

## 5. Detected Schema-Contract Conflicts with Parallel Backend Files *(Critical Integration Notice)*

Read-only inspection of parallel Backend code in `backend/src/main/java/com/navipath/ai/` revealed **provisional entities** authored before this DB handoff that do not yet match the canonical `V1`–`V2` schema and will fail `spring.jpa.hibernate.ddl-auto: validate`:

1. **`User.java` (`users`):** Maps a `role` column (`VARCHAR(50)`) not present in canonical `V1` `users` (`ARCHITECTURE.md` §10 excludes multi-role/admin in MVP; `UserPrincipal` already defaults `"ROLE_USER"`). Also misses `account_status` and `privacy_consent_accepted` (`NFR-PRIV-002`/`004`).
2. **`RefreshToken.java` (`refresh_tokens`):** Maps `family_id`, `is_revoked`, `is_used`, whereas canonical `V1` defines `token_family_id`, `issued_at`, `rotated_at`, `revoked_at`, `revocation_reason` for atomic rotation & auditability.
3. **`UserProfile.java` (`user_profiles`):** Maps `target_journey`, `education_level`, `academic_discipline`, `current_profession`, `industry`, `years_experience` (`Integer`), `career_aspirations` (`TEXT`), `weekly_learning_hours`, `budget_currency`, `budget_amount`, `preferred_learning_mode`, whereas canonical `V2` defines `journey_type`, `persona_stage`, `highest_education_level`, `primary_discipline`, `current_role_title`, `current_industry`, `total_experience_years` (`DECIMAL(4,1)`), `learning_budget_tier`, `learning_mode_pref`, `work_environment_pref`, `work_style_pref`, `location_preference`, `target_timeline_months`, `onboarding_completed`, plus normalized child tables `user_educations` and `user_experiences`.
4. **`UserSkill.java` (`user_skills`):** Maps `proficiency`, `years_experience` (`Double`), `verified` (`boolean`), whereas canonical `V2` defines `skill_id` (FK to `skills`), `normalized_name`, `proficiency_level` (`TINYINT`), `years_experience` (`DECIMAL(4,1)`), `evidence_source` (`SELF_REPORTED` / `MANUAL_COURSE_COMPLETION` / `PROJECT_DEMONSTRATED`).
5. **`application.yml` & `application-test.yml`:**
   - `application.yml` is missing `hibernate.type.preferred_boolean_jdbc_type: TINYINT` and `preferred_instant_jdbc_type: TIMESTAMP_UTC` (required for Hibernate 7 `ddl-auto: validate` against `TINYINT(1)` & `DATETIME(6)`), and currently includes a hardcoded fallback string on `jwt.secret` (`ADR-024` / `AGENTS.md` §11 forbid default secret fallbacks).
   - `application-test.yml` currently configures `jdbc:h2:mem:navipath_test` with `ddl-auto: create-drop` and `flyway.enabled: false`; per `ADR-019` and `ADR-023`, MySQL integration tests must target `navipath_ai_test` (`navipath_test`) with `ddl-auto: validate` and `flyway.enabled: true`.

---

## 6. Remaining Blockers & Recommended Next Assignment

- **Remaining Blockers:**
  1. Owner interactive execution of [`database/scripts/verify_mysql_environment.sql`](../../database/scripts/verify_mysql_environment.sql) as `navipath_app` to confirm `utf8mb4_0900_ai_ci` and DDL grants on `navipath_ai`.
  2. Owner verification/provisioning of `navipath_ai_test` + `navipath_test` using [`database/scripts/provision_test_database.sql`](../../database/scripts/provision_test_database.sql) (if not already created), followed by Flyway `V1`–`V8` validation + [`database/scripts/validate_reference_data.sql`](../../database/scripts/validate_reference_data.sql).
  3. Backend reconciliation of provisional entities (`User`, `RefreshToken`, `UserProfile`, `UserSkill`) and `application.yml` / `application-test.yml` against [`docs/DATABASE_SCHEMA.md`](../DATABASE_SCHEMA.md) & [`docs/DATA_DICTIONARY.md`](../DATA_DICTIONARY.md).
- **Downstream Dependencies:** `Backend Engineering` (`M00-BE-01` through `M10-BE-01`), `M14` account-deletion & MySQL integration tests.
- **Recommended Next Assignment:** Execute owner MySQL verification/provisioning (`database/README.md`), then trigger Backend Engineering alignment with `V1`–`V8` (`docs/DATABASE_SCHEMA.md`, `docs/DATA_DICTIONARY.md`) and run Flyway validation against `navipath_ai_test`.
