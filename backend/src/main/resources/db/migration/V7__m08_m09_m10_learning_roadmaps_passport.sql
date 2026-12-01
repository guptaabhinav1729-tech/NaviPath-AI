-- =============================================================================
-- NaviPath AI — Flyway Migration V7
-- Modules: M08 (Learning Hub), M09 (Basic Learning Roadmaps),
--          M10 (Progress Tracking & Career Passport)
-- =============================================================================

CREATE TABLE learning_providers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    slug VARCHAR(80) NOT NULL,
    name VARCHAR(140) NOT NULL,
    provider_type VARCHAR(32) NOT NULL,
    official_website_url VARCHAR(500) NOT NULL,
    country_or_region VARCHAR(80) NULL,
    verified_at DATE NOT NULL,
    notes VARCHAR(500) NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_learning_providers PRIMARY KEY (id),
    CONSTRAINT uk_learning_providers_slug UNIQUE (slug),
    CONSTRAINT uk_learning_providers_name UNIQUE (name),
    CONSTRAINT chk_learning_providers_type CHECK (
        provider_type IN (
            'UNIVERSITY_OCW', 'MOOC_PLATFORM', 'GOVERNMENT_INITIATIVE',
            'OFFICIAL_DOCS', 'NONPROFIT_ACADEMY', 'COMMUNITY_PLATFORM', 'INSTITUTE_PROGRAM'
        )
    ),
    CONSTRAINT chk_learning_providers_active CHECK (is_active IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE learning_resources (
    id BIGINT NOT NULL AUTO_INCREMENT,
    provider_id BIGINT NOT NULL,
    slug VARCHAR(120) NOT NULL,
    title VARCHAR(200) NOT NULL,
    resource_type VARCHAR(36) NOT NULL,
    official_url VARCHAR(600) NOT NULL,
    summary VARCHAR(600) NOT NULL,
    difficulty_level VARCHAR(24) NOT NULL,
    delivery_format VARCHAR(24) NOT NULL,
    language VARCHAR(40) NOT NULL DEFAULT 'English',
    estimated_duration_hours SMALLINT NULL,
    prerequisites_text VARCHAR(400) NULL,
    eligibility_details VARCHAR(400) NULL,
    has_certificate TINYINT(1) NOT NULL DEFAULT 0,
    pricing_category VARCHAR(32) NOT NULL,
    verified_price DECIMAL(10,2) NULL,
    price_currency VARCHAR(3) NULL,
    pricing_notes VARCHAR(300) NULL,
    verification_date DATE NOT NULL,
    source_provenance VARCHAR(200) NOT NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_learning_resources PRIMARY KEY (id),
    CONSTRAINT uk_learning_resources_slug UNIQUE (slug),
    CONSTRAINT fk_learning_resources_provider FOREIGN KEY (provider_id)
        REFERENCES learning_providers (id) ON DELETE RESTRICT,
    CONSTRAINT chk_learning_resources_type CHECK (
        resource_type IN (
            'COURSE', 'CERTIFICATION_PROGRAM', 'DOCUMENTATION', 'TUTORIAL',
            'PRACTICE_PLATFORM', 'INTERACTIVE_GUIDE', 'PROJECT_CURRICULUM', 'DEGREE_OR_INSTITUTE_PROGRAM'
        )
    ),
    CONSTRAINT chk_learning_resources_diff CHECK (
        difficulty_level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'ALL_LEVELS')
    ),
    CONSTRAINT chk_learning_resources_format CHECK (
        delivery_format IN (
            'SELF_PACED', 'INTERACTIVE', 'DOCUMENTATION',
            'COHORT_OR_SEMESTER', 'VIDEO_LECTURES', 'HANDS_ON_PROJECT'
        )
    ),
    CONSTRAINT chk_learning_resources_hours CHECK (
        estimated_duration_hours IS NULL OR (estimated_duration_hours BETWEEN 1 AND 5000)
    ),
    CONSTRAINT chk_learning_resources_cert CHECK (has_certificate IN (0, 1)),
    CONSTRAINT chk_learning_resources_pricing CHECK (
        pricing_category IN ('FREE', 'AUDIT_FREE_PAID_CERT', 'FREEMIUM', 'PAID', 'SCHOLARSHIP_AVAILABLE')
    ),
    CONSTRAINT chk_learning_resources_price CHECK (
        verified_price IS NULL OR verified_price >= 0.00
    ),
    CONSTRAINT chk_learning_resources_currency CHECK (
        price_currency IS NULL OR CHAR_LENGTH(price_currency) = 3
    ),
    CONSTRAINT chk_learning_resources_active CHECK (is_active IN (0, 1)),
    INDEX idx_learning_resources_provider (provider_id),
    INDEX idx_learning_resources_filter (resource_type, difficulty_level, pricing_category, is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE learning_resource_skills (
    id BIGINT NOT NULL AUTO_INCREMENT,
    resource_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    target_proficiency_level TINYINT NOT NULL DEFAULT 2,
    coverage_strength VARCHAR(24) NOT NULL DEFAULT 'PRIMARY',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_learning_resource_skills PRIMARY KEY (id),
    CONSTRAINT uk_res_skill_pair UNIQUE (resource_id, skill_id),
    CONSTRAINT fk_res_skills_resource FOREIGN KEY (resource_id)
        REFERENCES learning_resources (id) ON DELETE CASCADE,
    CONSTRAINT fk_res_skills_skill FOREIGN KEY (skill_id)
        REFERENCES skills (id) ON DELETE RESTRICT,
    CONSTRAINT chk_res_skills_prof CHECK (target_proficiency_level BETWEEN 1 AND 4),
    CONSTRAINT chk_res_skills_strength CHECK (
        coverage_strength IN ('PRIMARY', 'SECONDARY', 'SUPPLEMENTAL')
    ),
    INDEX idx_res_skills_skill (skill_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE learning_resource_roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    resource_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    relevance_priority SMALLINT NOT NULL DEFAULT 1,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_learning_resource_roles PRIMARY KEY (id),
    CONSTRAINT uk_res_role_pair UNIQUE (resource_id, role_id),
    CONSTRAINT fk_res_roles_resource FOREIGN KEY (resource_id)
        REFERENCES learning_resources (id) ON DELETE CASCADE,
    CONSTRAINT fk_res_roles_role FOREIGN KEY (role_id)
        REFERENCES career_roles (id) ON DELETE CASCADE,
    CONSTRAINT chk_res_roles_prio CHECK (relevance_priority >= 1),
    INDEX idx_res_roles_role (role_id, relevance_priority)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE user_resource_bookmarks (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    resource_id BIGINT NOT NULL,
    is_bookmarked TINYINT(1) NOT NULL DEFAULT 1,
    completion_status VARCHAR(24) NOT NULL DEFAULT 'NOT_STARTED',
    bookmarked_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    manually_completed_at DATETIME(6) NULL,
    user_notes VARCHAR(500) NULL,
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_user_resource_bookmarks PRIMARY KEY (id),
    CONSTRAINT uk_user_res_bookmark UNIQUE (user_id, resource_id),
    CONSTRAINT fk_user_res_bookmark_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_res_bookmark_resource FOREIGN KEY (resource_id)
        REFERENCES learning_resources (id) ON DELETE CASCADE,
    CONSTRAINT chk_user_res_bookmarked CHECK (is_bookmarked IN (0, 1)),
    CONSTRAINT chk_user_res_completion CHECK (
        completion_status IN ('NOT_STARTED', 'IN_PROGRESS', 'MANUALLY_COMPLETED')
    ),
    INDEX idx_user_res_bookmark_status (user_id, is_bookmarked, completion_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Basic Learning Roadmaps (M09)
-- Ownership tree: career_goals -> roadmaps -> roadmap_phases -> roadmap_milestones -> milestone_completion_records
CREATE TABLE roadmaps (
    id BIGINT NOT NULL AUTO_INCREMENT,
    career_goal_id BIGINT NOT NULL,
    target_role_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    roadmap_status VARCHAR(24) NOT NULL DEFAULT 'ACTIVE',
    total_estimated_hours SMALLINT NULL,
    weekly_hours_target TINYINT NULL,
    version_number INT NOT NULL DEFAULT 1,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_roadmaps PRIMARY KEY (id),
    CONSTRAINT fk_roadmaps_goal FOREIGN KEY (career_goal_id)
        REFERENCES career_goals (id) ON DELETE CASCADE,
    CONSTRAINT fk_roadmaps_target_role FOREIGN KEY (target_role_id)
        REFERENCES career_roles (id) ON DELETE RESTRICT,
    CONSTRAINT chk_roadmaps_status CHECK (
        roadmap_status IN ('ACTIVE', 'PAUSED', 'COMPLETED', 'ARCHIVED')
    ),
    CONSTRAINT chk_roadmaps_hours CHECK (
        total_estimated_hours IS NULL OR total_estimated_hours >= 1
    ),
    CONSTRAINT chk_roadmaps_weekly CHECK (
        weekly_hours_target IS NULL OR (weekly_hours_target BETWEEN 1 AND 80)
    ),
    CONSTRAINT chk_roadmaps_version CHECK (version_number >= 1),
    INDEX idx_roadmaps_goal_status (career_goal_id, roadmap_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE roadmap_phases (
    id BIGINT NOT NULL AUTO_INCREMENT,
    roadmap_id BIGINT NOT NULL,
    phase_order SMALLINT NOT NULL,
    title VARCHAR(140) NOT NULL,
    description VARCHAR(500) NULL,
    estimated_hours SMALLINT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_roadmap_phases PRIMARY KEY (id),
    CONSTRAINT uk_roadmap_phases_order UNIQUE (roadmap_id, phase_order),
    CONSTRAINT fk_roadmap_phases_roadmap FOREIGN KEY (roadmap_id)
        REFERENCES roadmaps (id) ON DELETE CASCADE,
    CONSTRAINT chk_roadmap_phases_order CHECK (phase_order >= 1),
    CONSTRAINT chk_roadmap_phases_hours CHECK (
        estimated_hours IS NULL OR estimated_hours >= 1
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE roadmap_milestones (
    id BIGINT NOT NULL AUTO_INCREMENT,
    phase_id BIGINT NOT NULL,
    target_skill_id BIGINT NULL,
    recommended_resource_id BIGINT NULL,
    milestone_order SMALLINT NOT NULL,
    milestone_type VARCHAR(24) NOT NULL,
    title VARCHAR(160) NOT NULL,
    description VARCHAR(600) NOT NULL,
    estimated_hours SMALLINT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'NOT_STARTED',
    completed_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_roadmap_milestones PRIMARY KEY (id),
    CONSTRAINT uk_roadmap_milestones_phase_order UNIQUE (phase_id, milestone_order),
    CONSTRAINT fk_roadmap_milestones_phase FOREIGN KEY (phase_id)
        REFERENCES roadmap_phases (id) ON DELETE CASCADE,
    CONSTRAINT fk_roadmap_milestones_skill FOREIGN KEY (target_skill_id)
        REFERENCES skills (id) ON DELETE SET NULL,
    CONSTRAINT fk_roadmap_milestones_resource FOREIGN KEY (recommended_resource_id)
        REFERENCES learning_resources (id) ON DELETE SET NULL,
    CONSTRAINT chk_roadmap_milestones_order CHECK (milestone_order >= 1),
    CONSTRAINT chk_roadmap_milestones_type CHECK (
        milestone_type IN (
            'CONCEPT_STUDY', 'SKILL_PRACTICE', 'COURSE_MODULE',
            'PRACTICAL_PROJECT', 'PORTFOLIO_CHECKPOINT'
        )
    ),
    CONSTRAINT chk_roadmap_milestones_status CHECK (
        status IN ('NOT_STARTED', 'IN_PROGRESS', 'COMPLETED', 'SKIPPED')
    ),
    CONSTRAINT chk_roadmap_milestones_hours CHECK (
        estimated_hours IS NULL OR estimated_hours >= 1
    ),
    INDEX idx_roadmap_milestones_phase_status (phase_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Progress Tracking & Career Passport (M10)
CREATE TABLE milestone_completion_records (
    id BIGINT NOT NULL AUTO_INCREMENT,
    milestone_id BIGINT NOT NULL,
    completion_evidence_type VARCHAR(32) NOT NULL,
    reflection_notes VARCHAR(600) NULL,
    project_artifact_summary VARCHAR(500) NULL,
    project_reference_url VARCHAR(500) NULL,
    hours_spent DECIMAL(5,1) NULL,
    completed_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_milestone_completion_records PRIMARY KEY (id),
    CONSTRAINT uk_milestone_completion_milestone UNIQUE (milestone_id),
    CONSTRAINT fk_milestone_completion_ms FOREIGN KEY (milestone_id)
        REFERENCES roadmap_milestones (id) ON DELETE CASCADE,
    CONSTRAINT chk_milestone_completion_evidence CHECK (
        completion_evidence_type IN (
            'SELF_REPORTED', 'MANUAL_LEARNING_COMPLETION', 'PROJECT_DEMONSTRATED'
        )
    ),
    CONSTRAINT chk_milestone_completion_hours CHECK (
        hours_spent IS NULL OR (hours_spent >= 0.0 AND hours_spent <= 2000.0)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE career_passport_entries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    related_role_id BIGINT NULL,
    related_skill_id BIGINT NULL,
    related_milestone_id BIGINT NULL,
    related_resource_id BIGINT NULL,
    entry_type VARCHAR(36) NOT NULL,
    competence_tier VARCHAR(36) NOT NULL,
    title VARCHAR(180) NOT NULL,
    summary VARCHAR(800) NULL,
    evidence_url VARCHAR(500) NULL,
    recorded_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_career_passport_entries PRIMARY KEY (id),
    CONSTRAINT fk_passport_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_passport_role FOREIGN KEY (related_role_id)
        REFERENCES career_roles (id) ON DELETE SET NULL,
    CONSTRAINT fk_passport_skill FOREIGN KEY (related_skill_id)
        REFERENCES skills (id) ON DELETE SET NULL,
    CONSTRAINT fk_passport_milestone FOREIGN KEY (related_milestone_id)
        REFERENCES roadmap_milestones (id) ON DELETE SET NULL,
    CONSTRAINT fk_passport_resource FOREIGN KEY (related_resource_id)
        REFERENCES learning_resources (id) ON DELETE SET NULL,
    CONSTRAINT chk_passport_entry_type CHECK (
        entry_type IN (
            'PRACTICAL_PROJECT', 'MANUAL_COURSE_COMPLETION',
            'MILESTONE_COMPLETED', 'SELF_REPORTED_SKILL_UPDATE',
            'CERTIFICATION_SELF_REPORTED'
        )
    ),
    CONSTRAINT chk_passport_competence_tier CHECK (
        competence_tier IN (
            'SELF_REPORTED_ACTIVITY', 'MANUAL_LEARNING_COMPLETION',
            'DEMONSTRATED_PROJECT_COMPETENCE'
        )
    ),
    INDEX idx_passport_user_tier_date (user_id, competence_tier, recorded_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
