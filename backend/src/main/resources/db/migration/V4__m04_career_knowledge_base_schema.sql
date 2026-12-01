-- =============================================================================
-- NaviPath AI — Flyway Migration V4
-- Module: M04 (Career Knowledge Base Schema)
-- Hierarchy: career_sectors -> career_domains -> career_roles -> role_skill_requirements
-- =============================================================================

CREATE TABLE career_sectors (
    id BIGINT NOT NULL AUTO_INCREMENT,
    slug VARCHAR(64) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500) NOT NULL,
    display_order SMALLINT NOT NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_career_sectors PRIMARY KEY (id),
    CONSTRAINT uk_career_sectors_slug UNIQUE (slug),
    CONSTRAINT uk_career_sectors_name UNIQUE (name),
    CONSTRAINT chk_career_sectors_active CHECK (is_active IN (0, 1)),
    INDEX idx_career_sectors_order (display_order, is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE career_domains (
    id BIGINT NOT NULL AUTO_INCREMENT,
    sector_id BIGINT NOT NULL,
    slug VARCHAR(80) NOT NULL,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(500) NOT NULL,
    display_order SMALLINT NOT NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_career_domains PRIMARY KEY (id),
    CONSTRAINT uk_career_domains_slug UNIQUE (slug),
    CONSTRAINT uk_career_domains_sector_name UNIQUE (sector_id, name),
    CONSTRAINT fk_career_domains_sector FOREIGN KEY (sector_id)
        REFERENCES career_sectors (id) ON DELETE RESTRICT,
    CONSTRAINT chk_career_domains_active CHECK (is_active IN (0, 1)),
    INDEX idx_career_domains_sector_order (sector_id, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE career_roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    domain_id BIGINT NOT NULL,
    slug VARCHAR(100) NOT NULL,
    title VARCHAR(140) NOT NULL,
    short_summary VARCHAR(400) NOT NULL,
    role_overview VARCHAR(2500) NOT NULL,
    support_tier VARCHAR(24) NOT NULL,
    entry_level_friendly TINYINT(1) NOT NULL DEFAULT 0,
    typical_education_level VARCHAR(48) NOT NULL,
    recommended_weekly_hours TINYINT NULL,
    typical_work_mode VARCHAR(24) NOT NULL DEFAULT 'HYBRID',
    primary_holland_code VARCHAR(3) NULL,
    provenance_source VARCHAR(160) NOT NULL,
    provenance_license VARCHAR(120) NOT NULL,
    verified_at DATE NOT NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_career_roles PRIMARY KEY (id),
    CONSTRAINT uk_career_roles_slug UNIQUE (slug),
    CONSTRAINT uk_career_roles_domain_title UNIQUE (domain_id, title),
    CONSTRAINT fk_career_roles_domain FOREIGN KEY (domain_id)
        REFERENCES career_domains (id) ON DELETE RESTRICT,
    CONSTRAINT chk_career_roles_tier CHECK (
        support_tier IN ('FULLY_SUPPORTED', 'PARTIALLY_SUPPORTED', 'AI_EXPLORATORY')
    ),
    CONSTRAINT chk_career_roles_entry CHECK (entry_level_friendly IN (0, 1)),
    CONSTRAINT chk_career_roles_edu CHECK (
        typical_education_level IN (
            'SECONDARY', 'HIGHER_SECONDARY', 'DIPLOMA', 'BACHELORS',
            'MASTERS', 'DOCTORATE', 'PROFESSIONAL_CERTIFICATION', 'PORTFOLIO_BASED'
        )
    ),
    CONSTRAINT chk_career_roles_weekly_hrs CHECK (
        recommended_weekly_hours IS NULL OR (recommended_weekly_hours BETWEEN 1 AND 80)
    ),
    CONSTRAINT chk_career_roles_work_mode CHECK (
        typical_work_mode IN ('REMOTE', 'HYBRID', 'ONSITE', 'FIELD_BASED', 'FLEXIBLE')
    ),
    CONSTRAINT chk_career_roles_holland CHECK (
        primary_holland_code IS NULL OR CHAR_LENGTH(primary_holland_code) = 3
    ),
    CONSTRAINT chk_career_roles_active CHECK (is_active IN (0, 1)),
    INDEX idx_career_roles_domain_tier (domain_id, support_tier, is_active),
    INDEX idx_career_roles_tier_entry (support_tier, entry_level_friendly, is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE role_interest_mappings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    role_id BIGINT NOT NULL,
    dimension VARCHAR(1) NOT NULL,
    target_score DECIMAL(5,2) NOT NULL,
    weight DECIMAL(4,3) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_role_interest_mappings PRIMARY KEY (id),
    CONSTRAINT uk_role_interest_role_dim UNIQUE (role_id, dimension),
    CONSTRAINT fk_role_interest_role FOREIGN KEY (role_id)
        REFERENCES career_roles (id) ON DELETE CASCADE,
    CONSTRAINT chk_role_interest_dim CHECK (dimension IN ('R', 'I', 'A', 'S', 'E', 'C')),
    CONSTRAINT chk_role_interest_score CHECK (target_score BETWEEN 0.00 AND 100.00),
    CONSTRAINT chk_role_interest_weight CHECK (weight > 0.000 AND weight <= 1.000)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE role_skill_requirements (
    id BIGINT NOT NULL AUTO_INCREMENT,
    role_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    required_proficiency TINYINT NOT NULL,
    requirement_priority VARCHAR(24) NOT NULL,
    importance_weight DECIMAL(4,2) NOT NULL,
    prerequisite_order SMALLINT NOT NULL DEFAULT 1,
    rationale VARCHAR(300) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_role_skill_requirements PRIMARY KEY (id),
    CONSTRAINT uk_role_skill_req_role_skill UNIQUE (role_id, skill_id),
    CONSTRAINT fk_role_skill_req_role FOREIGN KEY (role_id)
        REFERENCES career_roles (id) ON DELETE CASCADE,
    CONSTRAINT fk_role_skill_req_skill FOREIGN KEY (skill_id)
        REFERENCES skills (id) ON DELETE RESTRICT,
    CONSTRAINT chk_role_skill_req_prof CHECK (required_proficiency BETWEEN 1 AND 4),
    CONSTRAINT chk_role_skill_req_prio CHECK (
        requirement_priority IN ('ESSENTIAL', 'CORE', 'SUPPORTING')
    ),
    CONSTRAINT chk_role_skill_req_weight CHECK (importance_weight > 0.00 AND importance_weight <= 10.00),
    CONSTRAINT chk_role_skill_req_order CHECK (prerequisite_order >= 1),
    INDEX idx_role_skill_req_skill (skill_id),
    INDEX idx_role_skill_req_role_order (role_id, prerequisite_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE career_transition_paths (
    id BIGINT NOT NULL AUTO_INCREMENT,
    source_role_id BIGINT NOT NULL,
    target_role_id BIGINT NOT NULL,
    transition_type VARCHAR(24) NOT NULL,
    feasibility_note VARCHAR(500) NOT NULL,
    typical_prep_hours SMALLINT NULL,
    is_featured TINYINT(1) NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_career_transition_paths PRIMARY KEY (id),
    CONSTRAINT uk_career_transition_src_tgt UNIQUE (source_role_id, target_role_id),
    CONSTRAINT fk_career_transition_src FOREIGN KEY (source_role_id)
        REFERENCES career_roles (id) ON DELETE CASCADE,
    CONSTRAINT fk_career_transition_tgt FOREIGN KEY (target_role_id)
        REFERENCES career_roles (id) ON DELETE CASCADE,
    CONSTRAINT chk_career_transition_diff CHECK (source_role_id <> target_role_id),
    CONSTRAINT chk_career_transition_type CHECK (
        transition_type IN ('CAREER_SWITCH', 'ADVANCEMENT', 'ADJACENT_PIVOT')
    ),
    CONSTRAINT chk_career_transition_hours CHECK (
        typical_prep_hours IS NULL OR (typical_prep_hours BETWEEN 10 AND 5000)
    ),
    CONSTRAINT chk_career_transition_featured CHECK (is_featured IN (0, 1)),
    INDEX idx_career_transition_featured (is_featured, transition_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE transferable_skill_mappings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    source_skill_id BIGINT NOT NULL,
    target_skill_id BIGINT NOT NULL,
    transfer_strength VARCHAR(24) NOT NULL,
    transfer_factor DECIMAL(3,2) NOT NULL,
    bridge_explanation VARCHAR(400) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_transferable_skill_mappings PRIMARY KEY (id),
    CONSTRAINT uk_transfer_skill_pair UNIQUE (source_skill_id, target_skill_id),
    CONSTRAINT fk_transfer_skill_src FOREIGN KEY (source_skill_id)
        REFERENCES skills (id) ON DELETE CASCADE,
    CONSTRAINT fk_transfer_skill_tgt FOREIGN KEY (target_skill_id)
        REFERENCES skills (id) ON DELETE CASCADE,
    CONSTRAINT chk_transfer_skill_diff CHECK (source_skill_id <> target_skill_id),
    CONSTRAINT chk_transfer_skill_strength CHECK (
        transfer_strength IN ('DIRECT', 'STRONG_TRANSFER', 'PARTIAL_TRANSFER')
    ),
    CONSTRAINT chk_transfer_skill_factor CHECK (
        transfer_factor > 0.00 AND transfer_factor <= 1.00
    ),
    INDEX idx_transfer_skill_target (target_skill_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
