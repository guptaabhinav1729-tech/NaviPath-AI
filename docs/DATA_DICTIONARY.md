# DATA DICTIONARY — NAVIPATH AI

> **Document Status:** `IMPLEMENTED — REVIEW REQUIRED`  
> **Baseline Date:** 2026-11-29  
> **Owner:** Database Engineering Conversation  
> **Scope:** Complete column, constraint, enum, and JPA mapping specification for all **34 canonical tables** (`V1`–`V8`).

---

## Global Mapping Rules for Backend JPA Entities

- **PK Columns (`id`):** `BIGINT NOT NULL AUTO_INCREMENT` → Java `Long` (`@Id @GeneratedValue(strategy = GenerationType.IDENTITY)`).
- **Timestamps (`*_at`):** `DATETIME(6)` → Java `java.time.Instant` (with `hibernate.jdbc.time_zone: UTC`).
- **Dates (`*_date`, `verified_at`, `verification_date`):** `DATE` → Java `java.time.LocalDate`.
- **Booleans (`TINYINT(1)`):** Java `Boolean` / `boolean` (with `hibernate.type.preferred_boolean_jdbc_type: TINYINT`).
- **Enums (`VARCHAR(n)` + `CHECK`):** Java `@Enumerated(EnumType.STRING)` with `@Column(length = n)`.
- **Tiny/Small Ints:** `TINYINT` → Java `Byte` (or `Integer` + `@JdbcTypeCode(SqlTypes.TINYINT)`); `SMALLINT` → Java `Short` (or `Integer` + `@JdbcTypeCode(SqlTypes.SMALLINT)`).

---

## Migration `V1`: Foundation & Authentication (`M00`, `M01`)

### Table: `users`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` (`pk_users`) | `Long` | Surrogate primary key |
| `email` | `VARCHAR(254)` | `NO` | — | `UK` (`uk_users_email`) | `String` | Canonical lowercase login email |
| `password_hash` | `VARCHAR(100)` | `NO` | — | — | `String` | BCrypt hash only (`ADR-011`) |
| `full_name` | `VARCHAR(120)` | `NO` | — | — | `String` | Display name; stripped before AI prompts |
| `active_journey` | `VARCHAR(24)` | `YES` | `NULL` | `CHK` | `JourneyType` | `DISCOVER`, `SWITCH`, `ADVANCE` |
| `account_status` | `VARCHAR(24)` | `NO` | `'ACTIVE'` | `CHK` | `AccountStatus` | `ACTIVE`, `DELETION_REQUESTED`, `DELETED` |
| `privacy_consent_accepted` | `TINYINT(1)` | `NO` | `0` | `CHK` (`0,1`) | `Boolean` | `NFR-PRIV-002` onboarding consent |
| `privacy_consent_at` | `DATETIME(6)` | `YES` | `NULL` | — | `Instant` | UTC timestamp of consent |
| `last_login_at` | `DATETIME(6)` | `YES` | `NULL` | — | `Instant` | Last successful authentication UTC |
| `created_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Immutable creation UTC |
| `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | `ON UPDATE` | `Instant` | Last update UTC |

### Table: `refresh_tokens`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` (`pk_refresh_tokens`) | `Long` | Surrogate primary key |
| `user_id` | `BIGINT` | `NO` | — | `FK -> users(id) CASCADE`, `IDX` | `User` / `Long` | Token owner |
| `token_family_id` | `VARCHAR(36)` | `NO` | — | `CHK` (len=36), `IDX` | `String` | UUID grouping rotation chain (`ADR-013`) |
| `token_hash` | `VARCHAR(64)` | `NO` | — | `UK` (`uk_refresh_tokens_token_hash`), `CHK` (len=64) | `String` | SHA-256 hex digest of opaque cookie token |
| `issued_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Issue UTC |
| `expires_at` | `DATETIME(6)` | `NO` | — | `IDX` (`idx_refresh_tokens_expires_at`) | `Instant` | 7-day expiry UTC (`ADR-031`) |
| `rotated_at` | `DATETIME(6)` | `YES` | `NULL` | — | `Instant` | Populated on atomic rotation |
| `revoked_at` | `DATETIME(6)` | `YES` | `NULL` | — | `Instant` | Populated on logout / reuse / expiry |
| `revocation_reason` | `VARCHAR(40)` | `YES` | `NULL` | `CHK` | `RevocationReason` | `LOGOUT`, `ROTATED`, `REUSE_DETECTED`, `EXPIRED`, `PASSWORD_CHANGE`, `ACCOUNT_DELETED` |
| `created_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit creation UTC |

---

## Migration `V2`: User Profiles & Skills (`M02`)

### Table: `skills` *(42 canonical multidisciplinary skills seeded)*
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` (`pk_skills`) | `Long` | Surrogate primary key |
| `slug` | `VARCHAR(100)` | `NO` | — | `UK` (`uk_skills_slug`) | `String` | Stable URL/code identifier |
| `name` | `VARCHAR(120)` | `NO` | — | `UK` (`uk_skills_name`) | `String` | Canonical display name |
| `skill_category` | `VARCHAR(40)` | `NO` | — | `CHK`, `IDX` | `SkillCategory` | `TECHNICAL_ENGINEERING`, `PROGRAMMING_DATA`, `AI_MACHINE_LEARNING`, `DESIGN_UX`, `BUSINESS_MANAGEMENT`, `FINANCE_ANALYTICS`, `MARKETING_COMMUNICATION`, `EDUCATION_PEDAGOGY`, `HEALTHCARE_SCIENCES`, `SUSTAINABILITY_POLICY`, `FOUNDATIONAL_SOFT` |
| `description` | `VARCHAR(400)` | `YES` | `NULL` | — | `String` | Concise definition |
| `is_catalog_verified` | `TINYINT(1)` | `NO` | `1` | `CHK` (`0,1`) | `Boolean` | Curated catalog flag |
| `is_active` | `TINYINT(1)` | `NO` | `1` | `CHK` (`0,1`), `IDX` | `Boolean` | Active picker visibility |
| `created_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Creation UTC |
| `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | `ON UPDATE` | `Instant` | Update UTC |

### Table: `user_profiles`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate primary key |
| `user_id` | `BIGINT` | `NO` | — | `UK`, `FK -> users(id) CASCADE` | `User` | 1:1 profile per user |
| `journey_type` | `VARCHAR(24)` | `NO` | — | `CHK` | `JourneyType` | `DISCOVER`, `SWITCH`, `ADVANCE` |
| `persona_stage` | `VARCHAR(32)` | `NO` | — | `CHK` | `PersonaStage` | `SCHOOL_STUDENT`, `COLLEGE_STUDENT`, `RECENT_GRADUATE`, `EARLY_CAREER`, `MID_CAREER`, `CAREER_RESTART` |
| `headline` | `VARCHAR(160)` | `YES` | `NULL` | — | `String` | Optional short headline |
| `current_role_title` | `VARCHAR(120)` | `YES` | `NULL` | — | `String` | Optional; never used to infer skills |
| `current_industry` | `VARCHAR(120)` | `YES` | `NULL` | — | `String` | Optional industry context |
| `total_experience_years` | `DECIMAL(4,1)` | `YES` | `NULL` | `CHK` (`0.0–60.0`) | `BigDecimal` | Optional total experience |
| `highest_education_level` | `VARCHAR(48)` | `YES` | `NULL` | `CHK` | `EducationLevel` | `SECONDARY`, `HIGHER_SECONDARY`, `DIPLOMA`, `BACHELORS`, `MASTERS`, `DOCTORATE`, `PROFESSIONAL_CERTIFICATION`, `OTHER` |
| `primary_discipline` | `VARCHAR(120)` | `YES` | `NULL` | — | `String` | Major/stream/discipline |
| `interest_areas_summary` | `VARCHAR(500)` | `YES` | `NULL` | — | `String` | Qualitative interest keywords |
| `work_environment_pref` | `VARCHAR(24)` | `YES` | `NULL` | `CHK` | `WorkEnvironmentPref` | `REMOTE`, `HYBRID`, `ONSITE`, `FLEXIBLE` |
| `work_style_pref` | `VARCHAR(32)` | `YES` | `NULL` | `CHK` | `WorkStylePref` | `INDEPENDENT`, `COLLABORATIVE`, `BALANCED`, `LEADERSHIP_TRACK`, `SPECIALIST_TRACK` |
| `career_aspiration_summary` | `VARCHAR(500)` | `YES` | `NULL` | — | `String` | Stated career aspirations |
| `target_role_text` | `VARCHAR(160)` | `YES` | `NULL` | — | `String` | Free-text target role aspiration |
| `weekly_hours_available` | `TINYINT` | `YES` | `NULL` | `CHK` (`1–80`) | `Byte` | Weekly study commitment |
| `learning_budget_tier` | `VARCHAR(24)` | `YES` | `NULL` | `CHK` | `LearningBudgetTier` | `FREE_ONLY`, `LOW_BUDGET`, `MODERATE`, `FLEXIBLE` |
| `learning_mode_pref` | `VARCHAR(24)` | `YES` | `NULL` | `CHK` | `LearningModePref` | `SELF_PACED`, `STRUCTURED_COHORT`, `HANDS_ON_PROJECT`, `MIXED` |
| `preferred_language` | `VARCHAR(40)` | `NO` | `'English'` | — | `String` | Preferred study language |
| `location_preference` | `VARCHAR(120)` | `YES` | `NULL` | — | `String` | City/region/remote preference |
| `target_timeline_months` | `SMALLINT` | `YES` | `NULL` | `CHK` (`1–120`) | `Short` | Target horizon in months |
| `onboarding_completed` | `TINYINT(1)` | `NO` | `0` | `CHK` (`0,1`) | `Boolean` | Onboarding completion flag |
| `onboarding_completed_at` | `DATETIME(6)` | `YES` | `NULL` | — | `Instant` | Completion UTC |
| `created_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamps |

### Table: `user_educations`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `user_id` | `BIGINT` | `NO` | — | `FK -> users(id) CASCADE`, `IDX` | `User` | Owner |
| `institution_name` | `VARCHAR(160)` | `NO` | — | — | `String` | School/college/university |
| `degree_or_qualification` | `VARCHAR(120)` | `NO` | — | — | `String` | Degree/diploma/board |
| `field_of_study` | `VARCHAR(120)` | `YES` | `NULL` | — | `String` | Academic specialization |
| `education_level` | `VARCHAR(48)` | `NO` | — | `CHK` | `EducationLevel` | Same enum as `user_profiles.highest_education_level` |
| `start_year` | `SMALLINT` | `YES` | `NULL` | `CHK` (`1950–2100`) | `Short` | Start year |
| `end_year` | `SMALLINT` | `YES` | `NULL` | `CHK` (`>= start_year`) | `Short` | Completion/expected year |
| `is_current` | `TINYINT(1)` | `NO` | `0` | `CHK` (`0,1`) | `Boolean` | Currently enrolled flag |
| `grade_or_score` | `VARCHAR(40)` | `YES` | `NULL` | — | `String` | Optional GPA/percentage |
| `created_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamps |

### Table: `user_experiences`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `user_id` | `BIGINT` | `NO` | — | `FK -> users(id) CASCADE`, `IDX` | `User` | Owner (optional for students) |
| `job_title` | `VARCHAR(120)` | `NO` | — | — | `String` | Role title |
| `organization_name` | `VARCHAR(160)` | `NO` | — | — | `String` | Employer/organization |
| `industry` | `VARCHAR(120)` | `YES` | `NULL` | — | `String` | Industry sector |
| `employment_type` | `VARCHAR(32)` | `YES` | `NULL` | `CHK` | `EmploymentType` | `FULL_TIME`, `PART_TIME`, `INTERNSHIP`, `FREELANCE`, `SELF_EMPLOYED`, `VOLUNTEER` |
| `start_date` | `DATE` | `NO` | — | `IDX` | `LocalDate` | Role start date |
| `end_date` | `DATE` | `YES` | `NULL` | `CHK` (`>= start_date`) | `LocalDate` | Null if current |
| `is_current` | `TINYINT(1)` | `NO` | `0` | `CHK` (`0,1`) | `Boolean` | Active role flag |
| `responsibilities_summary` | `VARCHAR(2000)` | `YES` | `NULL` | — | `String` | User-written duties |
| `key_achievements` | `VARCHAR(1000)` | `YES` | `NULL` | — | `String` | Notable outcomes |
| `created_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamps |

### Table: `user_skills`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `user_id` | `BIGINT` | `NO` | — | `FK -> users(id) CASCADE`, `UK`, `IDX` | `User` | Owner |
| `skill_id` | `BIGINT` | `YES` | `NULL` | `FK -> skills(id) SET NULL` | `Skill` | Links canonical skill when selected |
| `skill_name` | `VARCHAR(120)` | `NO` | — | — | `String` | Display skill name |
| `normalized_name` | `VARCHAR(120)` | `NO` | — | `UK` `(user_id, normalized_name)` | `String` | Deduplication key per user |
| `proficiency_level` | `TINYINT` | `NO` | — | `CHK` (`0–4`) | `Byte` | `0=None`, `1=Awareness`, `2=Applied`, `3=Proficient`, `4=Advanced` |
| `years_experience` | `DECIMAL(4,1)` | `YES` | `NULL` | `CHK` (`0.0–60.0`) | `BigDecimal` | Optional years applied |
| `evidence_source` | `VARCHAR(32)` | `NO` | `'SELF_REPORTED'` | `CHK` | `SkillEvidenceSource` | `SELF_REPORTED`, `MANUAL_COURSE_COMPLETION`, `PROJECT_DEMONSTRATED` |
| `notes` | `VARCHAR(500)` | `YES` | `NULL` | — | `String` | Context/evidence note |
| `created_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamps |

---

## Migration `V3`: RIASEC Assessment (`M03`)

### Table: `riasec_questions` *(60 seeded rows: 10 per R, I, A, S, E, C)*
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `question_code` | `VARCHAR(16)` | `NO` | — | `UK` | `String` | `R01`–`R10`, `I01`–`I10`, ..., `C01`–`C10` |
| `dimension` | `VARCHAR(1)` | `NO` | — | `CHK`, `IDX` | `RiasecDimension` | `R`, `I`, `A`, `S`, `E`, `C` |
| `display_order` | `SMALLINT` | `NO` | — | `UK`, `CHK` (`1–60`) | `Short` | Interleaved `1..60` presentation order |
| `prompt_text` | `VARCHAR(500)` | `NO` | — | — | `String` | Exploratory prompt statement |
| `reverse_scored` | `TINYINT(1)` | `NO` | `0` | `CHK` (`0,1`) | `Boolean` | Currently `0` across all 60 items |
| `is_active` | `TINYINT(1)` | `NO` | `1` | `CHK` (`0,1`), `IDX` | `Boolean` | Active bank flag |
| `created_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Creation UTC |

### Table: `assessment_attempts`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `user_id` | `BIGINT` | `NO` | — | `FK -> users(id) CASCADE`, `UK`, `IDX` | `User` | Owner |
| `attempt_number` | `INT` | `NO` | — | `UK` `(user_id, attempt_number)` | `Integer` | Sequential per user (`1, 2, ...`) |
| `status` | `VARCHAR(24)` | `NO` | `'IN_PROGRESS'` | `CHK`, `IDX` | `AttemptStatus` | `IN_PROGRESS`, `COMPLETED`, `ABANDONED` |
| `answered_count` | `SMALLINT` | `NO` | `0` | `CHK` (`0–60`) | `Short` | Progress counter |
| `total_questions` | `SMALLINT` | `NO` | `60` | `CHK` (`= 60`) | `Short` | Fixed 60-item bank size |
| `submission_token` | `VARCHAR(64)` | `YES` | `NULL` | `UK` | `String` | Idempotency token preventing duplicate submit |
| `started_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | `IDX` | `Instant` | Start UTC |
| `submitted_at` | `DATETIME(6)` | `YES` | `NULL` | — | `Instant` | Submit UTC |
| `created_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamps |

### Table: `assessment_responses`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `attempt_id` | `BIGINT` | `NO` | — | `FK -> assessment_attempts(id) CASCADE`, `UK` | `AssessmentAttempt` | Parent attempt |
| `question_id` | `BIGINT` | `NO` | — | `FK -> riasec_questions(id) RESTRICT`, `UK` | `RiasecQuestion` | `(attempt_id, question_id)` unique |
| `response_value` | `TINYINT` | `NO` | — | `CHK` (`1–5`) | `Byte` | 5-point Likert (`1..5`) |
| `answered_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Response timestamps |

### Table: `assessment_dimension_scores`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `attempt_id` | `BIGINT` | `NO` | — | `FK -> assessment_attempts(id) CASCADE`, `UK` | `AssessmentAttempt` | `(attempt_id, dimension)` unique |
| `dimension` | `VARCHAR(1)` | `NO` | — | `CHK` | `RiasecDimension` | `R`, `I`, `A`, `S`, `E`, `C` |
| `raw_score` | `SMALLINT` | `NO` | — | `CHK` (`10–50`) | `Short` | Sum of 10 item responses |
| `normalized_score` | `DECIMAL(5,2)` | `NO` | — | `CHK` (`0.00–100.00`) | `BigDecimal` | `((raw_score - 10) / 40.0) * 100` |
| `rank_position` | `TINYINT` | `NO` | — | `CHK` (`1–6`) | `Byte` | Deterministic rank (`1` = highest) |
| `created_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamp |

### Table: `assessment_results`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `attempt_id` | `BIGINT` | `NO` | — | `UK`, `FK -> assessment_attempts(id) CASCADE` | `AssessmentAttempt` | Strictly 1:1 with attempt |
| `holland_code` | `VARCHAR(3)` | `NO` | — | `CHK` (len=3) | `String` | Top-3 code, e.g. `IRC` |
| `primary_dimension` | `VARCHAR(1)` | `NO` | — | `CHK` | `RiasecDimension` | `R/I/A/S/E/C` (distinct from 2nd/3rd) |
| `secondary_dimension` | `VARCHAR(1)` | `NO` | — | `CHK` | `RiasecDimension` | `R/I/A/S/E/C` |
| `tertiary_dimension` | `VARCHAR(1)` | `NO` | — | `CHK` | `RiasecDimension` | `R/I/A/S/E/C` |
| `tie_breaker_applied` | `TINYINT(1)` | `NO` | `0` | `CHK` (`0,1`) | `Boolean` | True if deterministic tie-break used |
| `summary_interpretation` | `VARCHAR(1000)` | `NO` | — | — | `String` | Deterministic interpretation summary |
| `exploratory_disclaimer` | `VARCHAR(500)` | `NO` | — | — | `String` | Non-clinical exploratory notice (`FR-ASSESSMENT-004`) |
| `computed_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | `IDX` | `Instant` | Computation UTC |

---

## Migrations `V4` & `V5`: Career Knowledge Base (`M04`)

### Table: `career_sectors` *(9 seeded rows)*
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `slug` | `VARCHAR(64)` | `NO` | — | `UK` | `String` | URL slug |
| `name` | `VARCHAR(100)` | `NO` | — | `UK` | `String` | Sector display name |
| `description` | `VARCHAR(500)` | `NO` | — | — | `String` | Scope summary |
| `display_order` | `SMALLINT` | `NO` | — | `IDX` | `Short` | Presentation order |
| `is_active` | `TINYINT(1)` | `NO` | `1` | `CHK` (`0,1`), `IDX` | `Boolean` | Active flag |
| `created_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamps |

### Table: `career_domains` *(12 seeded rows)*
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `sector_id` | `BIGINT` | `NO` | — | `FK -> career_sectors(id) RESTRICT`, `UK`, `IDX` | `CareerSector` | Parent sector |
| `slug` | `VARCHAR(80)` | `NO` | — | `UK` | `String` | URL slug |
| `name` | `VARCHAR(120)` | `NO` | — | `UK` `(sector_id, name)` | `String` | Domain name |
| `description` | `VARCHAR(500)` | `NO` | — | — | `String` | Domain description |
| `display_order` | `SMALLINT` | `NO` | — | `IDX` | `Short` | Order inside sector |
| `is_active` | `TINYINT(1)` | `NO` | `1` | `CHK` (`0,1`) | `Boolean` | Active flag |
| `created_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamps |

### Table: `career_roles` *(17 seeded rows across 9 sectors & all 3 support tiers)*
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `domain_id` | `BIGINT` | `NO` | — | `FK -> career_domains(id) RESTRICT`, `UK`, `IDX` | `CareerDomain` | Parent domain |
| `slug` | `VARCHAR(100)` | `NO` | — | `UK` | `String` | URL slug |
| `title` | `VARCHAR(140)` | `NO` | — | `UK` `(domain_id, title)` | `String` | Role title |
| `short_summary` | `VARCHAR(400)` | `NO` | — | — | `String` | Card summary |
| `role_overview` | `VARCHAR(2500)` | `NO` | — | — | `String` | Detailed role overview |
| `support_tier` | `VARCHAR(24)` | `NO` | — | `CHK`, `IDX` | `SupportTier` | `FULLY_SUPPORTED`, `PARTIALLY_SUPPORTED`, `AI_EXPLORATORY` |
| `entry_level_friendly` | `TINYINT(1)` | `NO` | `0` | `CHK` (`0,1`), `IDX` | `Boolean` | Discover-journey entry indicator |
| `typical_education_level` | `VARCHAR(48)` | `NO` | — | `CHK` | `RoleEducationLevel` | `SECONDARY`, `HIGHER_SECONDARY`, `DIPLOMA`, `BACHELORS`, `MASTERS`, `DOCTORATE`, `PROFESSIONAL_CERTIFICATION`, `PORTFOLIO_BASED` |
| `recommended_weekly_hours` | `TINYINT` | `YES` | `NULL` | `CHK` (`1–80`) | `Byte` | Guidance baseline weekly prep hours |
| `typical_work_mode` | `VARCHAR(24)` | `NO` | `'HYBRID'` | `CHK` | `WorkEnvironmentPref` | `REMOTE`, `HYBRID`, `ONSITE`, `FIELD_BASED`, `FLEXIBLE` |
| `primary_holland_code` | `VARCHAR(3)` | `YES` | `NULL` | `CHK` (len=3) | `String` | Indicative 3-letter RIASEC code |
| `provenance_source` | `VARCHAR(160)` | `NO` | — | — | `String` | Source taxonomy attribution (`FR-CAREER-005`) |
| `provenance_license` | `VARCHAR(120)` | `NO` | — | — | `String` | License/attribution |
| `verified_at` | `DATE` | `NO` | — | — | `LocalDate` | Verification date |
| `is_active` | `TINYINT(1)` | `NO` | `1` | `CHK` (`0,1`), `IDX` | `Boolean` | Active flag |
| `created_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamps |

### Table: `role_interest_mappings` *(102 seeded rows: 17 × 6)*
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `role_id` | `BIGINT` | `NO` | — | `FK -> career_roles(id) CASCADE`, `UK` | `CareerRole` | `(role_id, dimension)` unique |
| `dimension` | `VARCHAR(1)` | `NO` | — | `CHK` | `RiasecDimension` | `R`, `I`, `A`, `S`, `E`, `C` |
| `target_score` | `DECIMAL(5,2)` | `NO` | — | `CHK` (`0.00–100.00`) | `BigDecimal` | Ideal normalized interest affinity |
| `weight` | `DECIMAL(4,3)` | `NO` | — | `CHK` (`>0.000, <=1.000`) | `BigDecimal` | Sum per role equals `1.000` |
| `created_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamp |

### Table: `role_skill_requirements` *(95 seeded rows)*
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `role_id` | `BIGINT` | `NO` | — | `FK -> career_roles(id) CASCADE`, `UK`, `IDX` | `CareerRole` | `(role_id, skill_id)` unique |
| `skill_id` | `BIGINT` | `NO` | — | `FK -> skills(id) RESTRICT`, `UK`, `IDX` | `Skill` | Canonical required skill |
| `required_proficiency` | `TINYINT` | `NO` | — | `CHK` (`1–4`) | `Byte` | Target proficiency on `0–4` scale |
| `requirement_priority` | `VARCHAR(24)` | `NO` | — | `CHK` | `RequirementPriority` | `ESSENTIAL`, `CORE`, `SUPPORTING` |
| `importance_weight` | `DECIMAL(4,2)` | `NO` | — | `CHK` (`>0.00, <=10.00`) | `BigDecimal` | Deterministic scoring weight |
| `prerequisite_order` | `SMALLINT` | `NO` | `1` | `CHK` (`>=1`), `IDX` | `Short` | Recommended learning sequence |
| `rationale` | `VARCHAR(300)` | `YES` | `NULL` | — | `String` | Why skill matters for role |
| `created_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamp |

### Table: `career_transition_paths` *(10 seeded rows)*
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `source_role_id` | `BIGINT` | `NO` | — | `FK -> career_roles(id) CASCADE`, `UK` | `CareerRole` | Origin role (`<> target_role_id`) |
| `target_role_id` | `BIGINT` | `NO` | — | `FK -> career_roles(id) CASCADE`, `UK` | `CareerRole` | Destination role |
| `transition_type` | `VARCHAR(24)` | `NO` | — | `CHK`, `IDX` | `TransitionType` | `CAREER_SWITCH`, `ADVANCEMENT`, `ADJACENT_PIVOT` |
| `feasibility_note` | `VARCHAR(500)` | `NO` | — | — | `String` | Curated pathway summary |
| `typical_prep_hours` | `SMALLINT` | `YES` | `NULL` | `CHK` (`10–5000`) | `Short` | Indicative effort estimate |
| `is_featured` | `TINYINT(1)` | `NO` | `0` | `CHK` (`0,1`), `IDX` | `Boolean` | Featured pathway flag |
| `created_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamps |

### Table: `transferable_skill_mappings` *(18 seeded rows)*
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `source_skill_id` | `BIGINT` | `NO` | — | `FK -> skills(id) CASCADE`, `UK` | `Skill` | User's existing skill (`<> target_skill_id`) |
| `target_skill_id` | `BIGINT` | `NO` | — | `FK -> skills(id) CASCADE`, `UK`, `IDX` | `Skill` | Target role skill |
| `transfer_strength` | `VARCHAR(24)` | `NO` | — | `CHK` | `TransferStrength` | `DIRECT`, `STRONG_TRANSFER`, `PARTIAL_TRANSFER` |
| `transfer_factor` | `DECIMAL(3,2)` | `NO` | — | `CHK` (`>0.00, <=1.00`) | `BigDecimal` | Deterministic credit factor |
| `bridge_explanation` | `VARCHAR(400)` | `NO` | — | — | `String` | Why competency transfers |
| `created_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamp |

---

## Migration `V6`: Career Intelligence & Goals (`M05`, `M06`, `M07`)

### Table: `career_recommendation_runs`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `user_id` | `BIGINT` | `NO` | — | `FK -> users(id) CASCADE`, `IDX` | `User` | Owner |
| `assessment_attempt_id` | `BIGINT` | `YES` | `NULL` | `FK -> assessment_attempts(id) SET NULL` | `AssessmentAttempt` | Optional RIASEC attempt basis |
| `journey_type` | `VARCHAR(24)` | `NO` | — | `CHK` | `JourneyType` | `DISCOVER`, `SWITCH`, `ADVANCE` |
| `candidate_count` | `SMALLINT` | `NO` | `0` | `CHK` (`>=0`) | `Short` | Ranked role count |
| `computed_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | `IDX` | `Instant` | Execution UTC |

### Table: `career_recommendations`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `run_id` | `BIGINT` | `NO` | — | `FK -> career_recommendation_runs(id) CASCADE`, `UK` | `CareerRecommendationRun` | Parent run |
| `role_id` | `BIGINT` | `NO` | — | `FK -> career_roles(id) RESTRICT`, `UK`, `IDX` | `CareerRole` | `(run_id, role_id)` unique |
| `rank_position` | `SMALLINT` | `NO` | — | `UK` `(run_id, rank_position)`, `CHK` (`>=1`) | `Short` | Deterministic rank |
| `support_tier_snapshot` | `VARCHAR(24)` | `NO` | — | `CHK` | `SupportTier` | `FULLY_SUPPORTED`, `PARTIALLY_SUPPORTED`, `AI_EXPLORATORY` |
| `interest_compatibility_score` | `DECIMAL(5,2)` | `YES` | `NULL` | `CHK` (`0.00–100.00`) | `BigDecimal` | Null when RIASEC omitted or `AI_EXPLORATORY` |
| `skill_readiness_score` | `DECIMAL(5,2)` | `NO` | — | `CHK` (`0.00–100.00`) | `BigDecimal` | Deterministic skill readiness indicator |
| `pathway_feasibility_score` | `DECIMAL(5,2)` | `NO` | — | `CHK` (`0.00–100.00`) | `BigDecimal` | Practical constraint & prerequisite feasibility |
| `match_rationale` | `VARCHAR(1000)` | `NO` | — | — | `String` | Explainable deterministic match rationale |
| `constraint_alignment_summary` | `VARCHAR(400)` | `YES` | `NULL` | — | `String` | Weekly hours/mode/budget fit summary |
| `created_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamp |

### Table: `career_transition_analyses`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `user_id` | `BIGINT` | `NO` | — | `FK -> users(id) CASCADE`, `IDX` | `User` | Owner |
| `source_role_id` | `BIGINT` | `YES` | `NULL` | `FK -> career_roles(id) SET NULL` | `CareerRole` | Optional origin catalog role |
| `target_role_id` | `BIGINT` | `NO` | — | `FK -> career_roles(id) RESTRICT`, `IDX` | `CareerRole` | Target role |
| `analysis_mode` | `VARCHAR(24)` | `NO` | — | `CHK` | `AnalysisMode` | `CAREER_SWITCH`, `CAREER_ADVANCEMENT`, `ENTRY_PATHWAY` |
| `readiness_coverage_pct` | `DECIMAL(5,2)` | `NO` | — | `CHK` (`0.00–100.00`) | `BigDecimal` | Requirement-coverage metric only (`FR-TRANSITION-002`) |
| `matched_exact_skill_count` | `SMALLINT` | `NO` | `0` | `CHK` (`>=0`) | `Short` | Exact matched skills |
| `transferable_skill_count` | `SMALLINT` | `NO` | `0` | `CHK` (`>=0`) | `Short` | Bridged transferable skills |
| `improvable_skill_count` | `SMALLINT` | `NO` | `0` | `CHK` (`>=0`) | `Short` | Existing below-target skills |
| `missing_skill_count` | `SMALLINT` | `NO` | `0` | `CHK` (`>=0`) | `Short` | Missing skills |
| `summary_rationale` | `VARCHAR(1000)` | `NO` | — | — | `String` | Deterministic explanation |
| `computed_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Timestamps |

### Table: `transition_skill_gaps`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `analysis_id` | `BIGINT` | `NO` | — | `FK -> career_transition_analyses(id) CASCADE`, `UK`, `IDX` | `CareerTransitionAnalysis` | Parent analysis |
| `target_skill_id` | `BIGINT` | `NO` | — | `FK -> skills(id) RESTRICT`, `UK` | `Skill` | `(analysis_id, target_skill_id)` unique |
| `matched_user_skill_id` | `BIGINT` | `YES` | `NULL` | `FK -> user_skills(id) SET NULL` | `UserSkill` | Direct or bridged user skill |
| `gap_category` | `VARCHAR(24)` | `NO` | — | `CHK` | `SkillGapCategory` | `MATCHED`, `TRANSFERABLE`, `NEEDS_IMPROVEMENT`, `MISSING` |
| `current_proficiency` | `TINYINT` | `NO` | `0` | `CHK` (`0–4`) | `Byte` | Current or transferred effective proficiency |
| `required_proficiency` | `TINYINT` | `NO` | — | `CHK` (`1–4`) | `Byte` | Target role requirement |
| `proficiency_gap` | `TINYINT` | `NO` | — | `CHK` (`0–4`) | `Byte` | `MAX(0, required - current)` |
| `priority_rank` | `SMALLINT` | `NO` | — | `CHK` (`>=1`), `IDX` | `Short` | Closure priority rank |
| `prerequisite_order` | `SMALLINT` | `NO` | `1` | `CHK` (`>=1`) | `Short` | Prerequisite order |
| `gap_rationale` | `VARCHAR(400)` | `YES` | `NULL` | — | `String` | Transfer or gap note |
| `created_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamp |

### Table: `career_goals`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `user_id` | `BIGINT` | `NO` | — | `FK -> users(id) CASCADE`, `UK`, `IDX` | `User` | Owner |
| `role_id` | `BIGINT` | `NO` | — | `FK -> career_roles(id) RESTRICT`, `UK` | `CareerRole` | `(user_id, role_id)` unique |
| `source_transition_analysis_id` | `BIGINT` | `YES` | `NULL` | `FK -> career_transition_analyses(id) SET NULL` | `CareerTransitionAnalysis` | Optional linked analysis |
| `goal_status` | `VARCHAR(24)` | `NO` | `'SAVED'` | `CHK`, `IDX` | `GoalStatus` | `ACTIVE`, `SAVED`, `PAUSED`, `COMPLETED`, `ARCHIVED` |
| `goal_type` | `VARCHAR(24)` | `NO` | `'DISCOVERY'` | `CHK` | `GoalType` | `DISCOVERY`, `SWITCH`, `ADVANCE` |
| `target_date` | `DATE` | `YES` | `NULL` | — | `LocalDate` | Optional target completion date |
| `notes` | `VARCHAR(500)` | `YES` | `NULL` | — | `String` | User notes |
| `activated_at` | `DATETIME(6)` | `YES` | `NULL` | — | `Instant` | Last activation UTC |
| `paused_at` | `DATETIME(6)` | `YES` | `NULL` | — | `Instant` | Last pause UTC |
| `active_user_id` | `BIGINT` | `YES` | `VIRTUAL` | `UK` (`uk_career_goals_one_active_user`) | *(omit or read-only)* | DB-generated `user_id` when `goal_status='ACTIVE'`, `NULL` otherwise |
| `created_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamps |

---

## Migrations `V7` & `V8`: Learning Hub, Roadmaps & Career Passport (`M08`, `M09`, `M10`)

### Table: `learning_providers` *(22 seeded rows)*
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `slug` | `VARCHAR(80)` | `NO` | — | `UK` | `String` | Slug |
| `name` | `VARCHAR(140)` | `NO` | — | `UK` | `String` | Official organization/institute name |
| `provider_type` | `VARCHAR(32)` | `NO` | — | `CHK` | `ProviderType` | `UNIVERSITY_OCW`, `MOOC_PLATFORM`, `GOVERNMENT_INITIATIVE`, `OFFICIAL_DOCS`, `NONPROFIT_ACADEMY`, `COMMUNITY_PLATFORM`, `INSTITUTE_PROGRAM` |
| `official_website_url` | `VARCHAR(500)` | `NO` | — | — | `String` | Verified official HTTPS URL |
| `country_or_region` | `VARCHAR(80)` | `YES` | `NULL` | — | `String` | Geographic scope |
| `verified_at` | `DATE` | `NO` | — | — | `LocalDate` | Verification date |
| `notes` | `VARCHAR(500)` | `YES` | `NULL` | — | `String` | Provenance note |
| `is_active` | `TINYINT(1)` | `NO` | `1` | `CHK` (`0,1`) | `Boolean` | Active flag |
| `created_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamps |

### Table: `learning_resources` *(25 seeded rows)*
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `provider_id` | `BIGINT` | `NO` | — | `FK -> learning_providers(id) RESTRICT`, `IDX` | `LearningProvider` | Verified provider |
| `slug` | `VARCHAR(120)` | `NO` | — | `UK` | `String` | Slug |
| `title` | `VARCHAR(200)` | `NO` | — | — | `String` | Official resource/program title |
| `resource_type` | `VARCHAR(36)` | `NO` | — | `CHK`, `IDX` | `ResourceType` | `COURSE`, `CERTIFICATION_PROGRAM`, `DOCUMENTATION`, `TUTORIAL`, `PRACTICE_PLATFORM`, `INTERACTIVE_GUIDE`, `PROJECT_CURRICULUM`, `DEGREE_OR_INSTITUTE_PROGRAM` |
| `official_url` | `VARCHAR(600)` | `NO` | — | — | `String` | Verified official URL |
| `summary` | `VARCHAR(600)` | `NO` | — | — | `String` | Scope summary |
| `difficulty_level` | `VARCHAR(24)` | `NO` | — | `CHK`, `IDX` | `DifficultyLevel` | `BEGINNER`, `INTERMEDIATE`, `ADVANCED`, `ALL_LEVELS` |
| `delivery_format` | `VARCHAR(24)` | `NO` | — | `CHK` | `DeliveryFormat` | `SELF_PACED`, `INTERACTIVE`, `DOCUMENTATION`, `COHORT_OR_SEMESTER`, `VIDEO_LECTURES`, `HANDS_ON_PROJECT` |
| `language` | `VARCHAR(40)` | `NO` | `'English'` | — | `String` | Instruction language |
| `estimated_duration_hours` | `SMALLINT` | `YES` | `NULL` | `CHK` (`1–5000`) | `Short` | Estimated study hours where known |
| `prerequisites_text` | `VARCHAR(400)` | `YES` | `NULL` | — | `String` | Entry prerequisites |
| `eligibility_details` | `VARCHAR(400)` | `YES` | `NULL` | — | `String` | Enrollment eligibility details |
| `has_certificate` | `TINYINT(1)` | `NO` | `0` | `CHK` (`0,1`) | `Boolean` | Certificate availability flag |
| `pricing_category` | `VARCHAR(32)` | `NO` | — | `CHK`, `IDX` | `PricingCategory` | `FREE`, `AUDIT_FREE_PAID_CERT`, `FREEMIUM`, `PAID`, `SCHOLARSHIP_AVAILABLE` |
| `verified_price` | `DECIMAL(10,2)` | `YES` | `NULL` | `CHK` (`>=0.00`) | `BigDecimal` | Null when dynamic/unquoted |
| `price_currency` | `VARCHAR(3)` | `YES` | `NULL` | `CHK` (len=3) | `String` | ISO 4217 currency code if fixed price verified |
| `pricing_notes` | `VARCHAR(300)` | `YES` | `NULL` | — | `String` | Transparent pricing/audit note |
| `verification_date` | `DATE` | `NO` | — | — | `LocalDate` | Catalog verification date |
| `source_provenance` | `VARCHAR(200)` | `NO` | — | — | `String` | Verification provenance note |
| `is_active` | `TINYINT(1)` | `NO` | `1` | `CHK` (`0,1`), `IDX` | `Boolean` | Active flag |
| `created_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamps |

### Table: `learning_resource_skills` *(60 seeded rows)*
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `resource_id` | `BIGINT` | `NO` | — | `FK -> learning_resources(id) CASCADE`, `UK` | `LearningResource` | `(resource_id, skill_id)` unique |
| `skill_id` | `BIGINT` | `NO` | — | `FK -> skills(id) RESTRICT`, `UK`, `IDX` | `Skill` | Mapped canonical skill |
| `target_proficiency_level` | `TINYINT` | `NO` | `2` | `CHK` (`1–4`) | `Byte` | Proficiency level targeted |
| `coverage_strength` | `VARCHAR(24)` | `NO` | `'PRIMARY'` | `CHK` | `CoverageStrength` | `PRIMARY`, `SECONDARY`, `SUPPLEMENTAL` |
| `created_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamp |

### Table: `learning_resource_roles` *(39 seeded rows)*
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `resource_id` | `BIGINT` | `NO` | — | `FK -> learning_resources(id) CASCADE`, `UK` | `LearningResource` | `(resource_id, role_id)` unique |
| `role_id` | `BIGINT` | `NO` | — | `FK -> career_roles(id) CASCADE`, `UK`, `IDX` | `CareerRole` | Mapped role |
| `relevance_priority` | `SMALLINT` | `NO` | `1` | `CHK` (`>=1`), `IDX` | `Short` | `1` = top relevance |
| `created_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamp |

### Table: `user_resource_bookmarks`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `user_id` | `BIGINT` | `NO` | — | `FK -> users(id) CASCADE`, `UK`, `IDX` | `User` | Owner |
| `resource_id` | `BIGINT` | `NO` | — | `FK -> learning_resources(id) CASCADE`, `UK` | `LearningResource` | `(user_id, resource_id)` unique |
| `is_bookmarked` | `TINYINT(1)` | `NO` | `1` | `CHK` (`0,1`), `IDX` | `Boolean` | Bookmark toggle |
| `completion_status` | `VARCHAR(24)` | `NO` | `'NOT_STARTED'` | `CHK`, `IDX` | `ResourceCompletionStatus` | `NOT_STARTED`, `IN_PROGRESS`, `MANUALLY_COMPLETED` |
| `bookmarked_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Bookmark UTC |
| `manually_completed_at` | `DATETIME(6)` | `YES` | `NULL` | — | `Instant` | Self-marked completion UTC |
| `user_notes` | `VARCHAR(500)` | `YES` | `NULL` | — | `String` | Personal study notes |
| `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | `ON UPDATE` | `Instant` | Audit timestamp |

### Table: `roadmaps`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `career_goal_id` | `BIGINT` | `NO` | — | `FK -> career_goals(id) CASCADE`, `IDX` | `CareerGoal` | Owning goal (establishes `user_id`) |
| `target_role_id` | `BIGINT` | `NO` | — | `FK -> career_roles(id) RESTRICT` | `CareerRole` | Target role |
| `title` | `VARCHAR(160)` | `NO` | — | — | `String` | Roadmap title |
| `roadmap_status` | `VARCHAR(24)` | `NO` | `'ACTIVE'` | `CHK`, `IDX` | `RoadmapStatus` | `ACTIVE`, `PAUSED`, `COMPLETED`, `ARCHIVED` |
| `total_estimated_hours` | `SMALLINT` | `YES` | `NULL` | `CHK` (`>=1`) | `Short` | Rolled-up effort estimate |
| `weekly_hours_target` | `TINYINT` | `YES` | `NULL` | `CHK` (`1–80`) | `Byte` | Pace snapshot |
| `version_number` | `INT` | `NO` | `1` | `CHK` (`>=1`) | `Integer` | Revision number |
| `created_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamps |

### Table: `roadmap_phases`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `roadmap_id` | `BIGINT` | `NO` | — | `FK -> roadmaps(id) CASCADE`, `UK` | `Roadmap` | Parent roadmap |
| `phase_order` | `SMALLINT` | `NO` | — | `UK` `(roadmap_id, phase_order)`, `CHK` (`>=1`) | `Short` | Strict phase prerequisite order |
| `title` | `VARCHAR(140)` | `NO` | — | — | `String` | Phase heading |
| `description` | `VARCHAR(500)` | `YES` | `NULL` | — | `String` | Phase objective |
| `estimated_hours` | `SMALLINT` | `YES` | `NULL` | `CHK` (`>=1`) | `Short` | Estimated effort |
| `created_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamps |

### Table: `roadmap_milestones`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `phase_id` | `BIGINT` | `NO` | — | `FK -> roadmap_phases(id) CASCADE`, `UK`, `IDX` | `RoadmapPhase` | Parent phase |
| `target_skill_id` | `BIGINT` | `YES` | `NULL` | `FK -> skills(id) SET NULL` | `Skill` | Optional target skill |
| `recommended_resource_id` | `BIGINT` | `YES` | `NULL` | `FK -> learning_resources(id) SET NULL` | `LearningResource` | Optional linked curated resource |
| `milestone_order` | `SMALLINT` | `NO` | — | `UK` `(phase_id, milestone_order)`, `CHK` (`>=1`) | `Short` | Prerequisite order inside phase |
| `milestone_type` | `VARCHAR(24)` | `NO` | — | `CHK` | `MilestoneType` | `CONCEPT_STUDY`, `SKILL_PRACTICE`, `COURSE_MODULE`, `PRACTICAL_PROJECT`, `PORTFOLIO_CHECKPOINT` |
| `title` | `VARCHAR(160)` | `NO` | — | — | `String` | Milestone title |
| `description` | `VARCHAR(600)` | `NO` | — | — | `String` | Actionable milestone deliverables |
| `estimated_hours` | `SMALLINT` | `YES` | `NULL` | `CHK` (`>=1`) | `Short` | Effort estimate |
| `status` | `VARCHAR(24)` | `NO` | `'NOT_STARTED'` | `CHK`, `IDX` | `MilestoneStatus` | `NOT_STARTED`, `IN_PROGRESS`, `COMPLETED`, `SKIPPED` |
| `completed_at` | `DATETIME(6)` | `YES` | `NULL` | — | `Instant` | Completion UTC |
| `created_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamps |

### Table: `milestone_completion_records`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `milestone_id` | `BIGINT` | `NO` | — | `UK`, `FK -> roadmap_milestones(id) CASCADE` | `RoadmapMilestone` | 1:1 completion evidence per milestone |
| `completion_evidence_type` | `VARCHAR(32)` | `NO` | — | `CHK` | `CompletionEvidenceType` | `SELF_REPORTED`, `MANUAL_LEARNING_COMPLETION`, `PROJECT_DEMONSTRATED` |
| `reflection_notes` | `VARCHAR(600)` | `YES` | `NULL` | — | `String` | Learner reflection |
| `project_artifact_summary` | `VARCHAR(500)` | `YES` | `NULL` | — | `String` | What project artifact was built |
| `project_reference_url` | `VARCHAR(500)` | `YES` | `NULL` | — | `String` | Optional portfolio/repo link |
| `hours_spent` | `DECIMAL(5,1)` | `YES` | `NULL` | `CHK` (`0.0–2000.0`) | `BigDecimal` | Self-reported study effort |
| `completed_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Completion UTC |
| `created_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamp |

### Table: `career_passport_entries`
| Column | SQL Type | Null | Default | Constraints / Indexes | JPA Type | Notes / Allowed Values |
|---|---|---|---|---|---|---|
| `id` | `BIGINT` | `NO` | `AUTO_INCREMENT` | `PK` | `Long` | Surrogate PK |
| `user_id` | `BIGINT` | `NO` | — | `FK -> users(id) CASCADE`, `IDX` | `User` | Owner |
| `related_role_id` | `BIGINT` | `YES` | `NULL` | `FK -> career_roles(id) SET NULL` | `CareerRole` | Optional role tag |
| `related_skill_id` | `BIGINT` | `YES` | `NULL` | `FK -> skills(id) SET NULL` | `Skill` | Optional skill tag |
| `related_milestone_id` | `BIGINT` | `YES` | `NULL` | `FK -> roadmap_milestones(id) SET NULL` | `RoadmapMilestone` | Optional milestone link |
| `related_resource_id` | `BIGINT` | `YES` | `NULL` | `FK -> learning_resources(id) SET NULL` | `LearningResource` | Optional resource link |
| `entry_type` | `VARCHAR(36)` | `NO` | — | `CHK` | `PassportEntryType` | `PRACTICAL_PROJECT`, `MANUAL_COURSE_COMPLETION`, `MILESTONE_COMPLETED`, `SELF_REPORTED_SKILL_UPDATE`, `CERTIFICATION_SELF_REPORTED` |
| `competence_tier` | `VARCHAR(36)` | `NO` | — | `CHK`, `IDX` | `CompetenceTier` | `SELF_REPORTED_ACTIVITY`, `MANUAL_LEARNING_COMPLETION`, `DEMONSTRATED_PROJECT_COMPETENCE` |
| `title` | `VARCHAR(180)` | `NO` | — | — | `String` | Entry headline |
| `summary` | `VARCHAR(800)` | `YES` | `NULL` | — | `String` | Entry summary / project scope |
| `evidence_url` | `VARCHAR(500)` | `YES` | `NULL` | — | `String` | Optional portfolio/certificate reference |
| `recorded_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | `IDX` | `Instant` | Event UTC |
| `created_at` / `updated_at` | `DATETIME(6)` | `NO` | `CURRENT_TIMESTAMP(6)` | — | `Instant` | Audit timestamps |
