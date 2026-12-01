-- =============================================================================
-- NaviPath AI — Flyway Migration V6
-- Modules: M05 (Career Discovery Recommendations), M06 (Transition & Skill Gaps),
--          M07 (Basic Career Goal Management & Saved Careers)
-- =============================================================================

CREATE TABLE career_recommendation_runs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    assessment_attempt_id BIGINT NULL,
    journey_type VARCHAR(24) NOT NULL,
    candidate_count SMALLINT NOT NULL DEFAULT 0,
    computed_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_career_recommendation_runs PRIMARY KEY (id),
    CONSTRAINT fk_rec_runs_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_rec_runs_attempt FOREIGN KEY (assessment_attempt_id)
        REFERENCES assessment_attempts (id) ON DELETE SET NULL,
    CONSTRAINT chk_rec_runs_journey CHECK (
        journey_type IN ('DISCOVER', 'SWITCH', 'ADVANCE')
    ),
    CONSTRAINT chk_rec_runs_count CHECK (candidate_count >= 0),
    INDEX idx_rec_runs_user_computed (user_id, computed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE career_recommendations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    run_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    rank_position SMALLINT NOT NULL,
    support_tier_snapshot VARCHAR(24) NOT NULL,
    interest_compatibility_score DECIMAL(5,2) NULL,
    skill_readiness_score DECIMAL(5,2) NOT NULL,
    pathway_feasibility_score DECIMAL(5,2) NOT NULL,
    match_rationale VARCHAR(1000) NOT NULL,
    constraint_alignment_summary VARCHAR(400) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_career_recommendations PRIMARY KEY (id),
    CONSTRAINT uk_career_recs_run_role UNIQUE (run_id, role_id),
    CONSTRAINT uk_career_recs_run_rank UNIQUE (run_id, rank_position),
    CONSTRAINT fk_career_recs_run FOREIGN KEY (run_id)
        REFERENCES career_recommendation_runs (id) ON DELETE CASCADE,
    CONSTRAINT fk_career_recs_role FOREIGN KEY (role_id)
        REFERENCES career_roles (id) ON DELETE RESTRICT,
    CONSTRAINT chk_career_recs_rank CHECK (rank_position >= 1),
    CONSTRAINT chk_career_recs_tier CHECK (
        support_tier_snapshot IN ('FULLY_SUPPORTED', 'PARTIALLY_SUPPORTED', 'AI_EXPLORATORY')
    ),
    CONSTRAINT chk_career_recs_interest CHECK (
        interest_compatibility_score IS NULL OR (interest_compatibility_score BETWEEN 0.00 AND 100.00)
    ),
    CONSTRAINT chk_career_recs_readiness CHECK (
        skill_readiness_score BETWEEN 0.00 AND 100.00
    ),
    CONSTRAINT chk_career_recs_feasibility CHECK (
        pathway_feasibility_score BETWEEN 0.00 AND 100.00
    ),
    INDEX idx_career_recs_role (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE career_transition_analyses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    source_role_id BIGINT NULL,
    target_role_id BIGINT NOT NULL,
    analysis_mode VARCHAR(24) NOT NULL,
    readiness_coverage_pct DECIMAL(5,2) NOT NULL,
    matched_exact_skill_count SMALLINT NOT NULL DEFAULT 0,
    transferable_skill_count SMALLINT NOT NULL DEFAULT 0,
    improvable_skill_count SMALLINT NOT NULL DEFAULT 0,
    missing_skill_count SMALLINT NOT NULL DEFAULT 0,
    summary_rationale VARCHAR(1000) NOT NULL,
    computed_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_career_transition_analyses PRIMARY KEY (id),
    CONSTRAINT fk_transition_analyses_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_transition_analyses_src_role FOREIGN KEY (source_role_id)
        REFERENCES career_roles (id) ON DELETE SET NULL,
    CONSTRAINT fk_transition_analyses_tgt_role FOREIGN KEY (target_role_id)
        REFERENCES career_roles (id) ON DELETE RESTRICT,
    CONSTRAINT chk_transition_analyses_mode CHECK (
        analysis_mode IN ('CAREER_SWITCH', 'CAREER_ADVANCEMENT', 'ENTRY_PATHWAY')
    ),
    CONSTRAINT chk_transition_analyses_coverage CHECK (
        readiness_coverage_pct BETWEEN 0.00 AND 100.00
    ),
    CONSTRAINT chk_transition_analyses_counts CHECK (
        matched_exact_skill_count >= 0
        AND transferable_skill_count >= 0
        AND improvable_skill_count >= 0
        AND missing_skill_count >= 0
    ),
    INDEX idx_transition_analyses_user_tgt (user_id, target_role_id, computed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE transition_skill_gaps (
    id BIGINT NOT NULL AUTO_INCREMENT,
    analysis_id BIGINT NOT NULL,
    target_skill_id BIGINT NOT NULL,
    matched_user_skill_id BIGINT NULL,
    gap_category VARCHAR(24) NOT NULL,
    current_proficiency TINYINT NOT NULL DEFAULT 0,
    required_proficiency TINYINT NOT NULL,
    proficiency_gap TINYINT NOT NULL,
    priority_rank SMALLINT NOT NULL,
    prerequisite_order SMALLINT NOT NULL DEFAULT 1,
    gap_rationale VARCHAR(400) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_transition_skill_gaps PRIMARY KEY (id),
    CONSTRAINT uk_transition_gaps_analysis_skill UNIQUE (analysis_id, target_skill_id),
    CONSTRAINT fk_transition_gaps_analysis FOREIGN KEY (analysis_id)
        REFERENCES career_transition_analyses (id) ON DELETE CASCADE,
    CONSTRAINT fk_transition_gaps_skill FOREIGN KEY (target_skill_id)
        REFERENCES skills (id) ON DELETE RESTRICT,
    CONSTRAINT fk_transition_gaps_user_skill FOREIGN KEY (matched_user_skill_id)
        REFERENCES user_skills (id) ON DELETE SET NULL,
    CONSTRAINT chk_transition_gaps_category CHECK (
        gap_category IN ('MATCHED', 'TRANSFERABLE', 'NEEDS_IMPROVEMENT', 'MISSING')
    ),
    CONSTRAINT chk_transition_gaps_proficiencies CHECK (
        current_proficiency BETWEEN 0 AND 4
        AND required_proficiency BETWEEN 1 AND 4
        AND proficiency_gap BETWEEN 0 AND 4
    ),
    CONSTRAINT chk_transition_gaps_order CHECK (
        priority_rank >= 1 AND prerequisite_order >= 1
    ),
    INDEX idx_transition_gaps_analysis_prio (analysis_id, priority_rank)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE career_goals (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    source_transition_analysis_id BIGINT NULL,
    goal_status VARCHAR(24) NOT NULL DEFAULT 'SAVED',
    goal_type VARCHAR(24) NOT NULL DEFAULT 'DISCOVERY',
    target_date DATE NULL,
    notes VARCHAR(500) NULL,
    activated_at DATETIME(6) NULL,
    paused_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    -- Enforces at most ONE ACTIVE career goal per user atomically in MySQL 8.0
    active_user_id BIGINT GENERATED ALWAYS AS (
        CASE WHEN goal_status = 'ACTIVE' THEN user_id ELSE NULL END
    ) VIRTUAL,
    CONSTRAINT pk_career_goals PRIMARY KEY (id),
    CONSTRAINT uk_career_goals_user_role UNIQUE (user_id, role_id),
    CONSTRAINT uk_career_goals_one_active_user UNIQUE (active_user_id),
    CONSTRAINT fk_career_goals_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_career_goals_role FOREIGN KEY (role_id)
        REFERENCES career_roles (id) ON DELETE RESTRICT,
    CONSTRAINT fk_career_goals_analysis FOREIGN KEY (source_transition_analysis_id)
        REFERENCES career_transition_analyses (id) ON DELETE SET NULL,
    CONSTRAINT chk_career_goals_status CHECK (
        goal_status IN ('ACTIVE', 'SAVED', 'PAUSED', 'COMPLETED', 'ARCHIVED')
    ),
    CONSTRAINT chk_career_goals_type CHECK (
        goal_type IN ('DISCOVERY', 'SWITCH', 'ADVANCE')
    ),
    INDEX idx_career_goals_user_status (user_id, goal_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
