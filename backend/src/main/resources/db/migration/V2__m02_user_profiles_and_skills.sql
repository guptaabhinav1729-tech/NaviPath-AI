-- =============================================================================
-- NaviPath AI — Flyway Migration V2
-- Modules: M02 (User Profiles, Onboarding, Education, Experience & Skills)
-- Note: Includes canonical skills master table so user_skills can reference it
--       cleanly while also supporting user-entered custom skills.
-- =============================================================================

CREATE TABLE skills (
    id BIGINT NOT NULL AUTO_INCREMENT,
    slug VARCHAR(100) NOT NULL,
    name VARCHAR(120) NOT NULL,
    skill_category VARCHAR(40) NOT NULL,
    description VARCHAR(400) NULL,
    is_catalog_verified TINYINT(1) NOT NULL DEFAULT 1,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_skills PRIMARY KEY (id),
    CONSTRAINT uk_skills_slug UNIQUE (slug),
    CONSTRAINT uk_skills_name UNIQUE (name),
    CONSTRAINT chk_skills_category CHECK (
        skill_category IN (
            'TECHNICAL_ENGINEERING',
            'PROGRAMMING_DATA',
            'AI_MACHINE_LEARNING',
            'DESIGN_UX',
            'BUSINESS_MANAGEMENT',
            'FINANCE_ANALYTICS',
            'MARKETING_COMMUNICATION',
            'EDUCATION_PEDAGOGY',
            'HEALTHCARE_SCIENCES',
            'SUSTAINABILITY_POLICY',
            'FOUNDATIONAL_SOFT'
        )
    ),
    CONSTRAINT chk_skills_verified_flag CHECK (is_catalog_verified IN (0, 1)),
    CONSTRAINT chk_skills_active_flag CHECK (is_active IN (0, 1)),
    INDEX idx_skills_category_active (skill_category, is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE user_profiles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    journey_type VARCHAR(24) NOT NULL,
    persona_stage VARCHAR(32) NOT NULL,
    headline VARCHAR(160) NULL,
    current_role_title VARCHAR(120) NULL,
    current_industry VARCHAR(120) NULL,
    total_experience_years DECIMAL(4,1) NULL,
    highest_education_level VARCHAR(48) NULL,
    primary_discipline VARCHAR(120) NULL,
    interest_areas_summary VARCHAR(500) NULL,
    work_environment_pref VARCHAR(24) NULL,
    work_style_pref VARCHAR(32) NULL,
    career_aspiration_summary VARCHAR(500) NULL,
    target_role_text VARCHAR(160) NULL,
    weekly_hours_available TINYINT NULL,
    learning_budget_tier VARCHAR(24) NULL,
    learning_mode_pref VARCHAR(24) NULL,
    preferred_language VARCHAR(40) NOT NULL DEFAULT 'English',
    location_preference VARCHAR(120) NULL,
    target_timeline_months SMALLINT NULL,
    onboarding_completed TINYINT(1) NOT NULL DEFAULT 0,
    onboarding_completed_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_user_profiles PRIMARY KEY (id),
    CONSTRAINT uk_user_profiles_user_id UNIQUE (user_id),
    CONSTRAINT fk_user_profiles_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_user_profiles_journey CHECK (
        journey_type IN ('DISCOVER', 'SWITCH', 'ADVANCE')
    ),
    CONSTRAINT chk_user_profiles_stage CHECK (
        persona_stage IN (
            'SCHOOL_STUDENT', 'COLLEGE_STUDENT', 'RECENT_GRADUATE',
            'EARLY_CAREER', 'MID_CAREER', 'CAREER_RESTART'
        )
    ),
    CONSTRAINT chk_user_profiles_exp_years CHECK (
        total_experience_years IS NULL OR (total_experience_years >= 0.0 AND total_experience_years <= 60.0)
    ),
    CONSTRAINT chk_user_profiles_edu_level CHECK (
        highest_education_level IS NULL OR highest_education_level IN (
            'SECONDARY', 'HIGHER_SECONDARY', 'DIPLOMA', 'BACHELORS',
            'MASTERS', 'DOCTORATE', 'PROFESSIONAL_CERTIFICATION', 'OTHER'
        )
    ),
    CONSTRAINT chk_user_profiles_work_env CHECK (
        work_environment_pref IS NULL OR work_environment_pref IN ('REMOTE', 'HYBRID', 'ONSITE', 'FLEXIBLE')
    ),
    CONSTRAINT chk_user_profiles_work_style CHECK (
        work_style_pref IS NULL OR work_style_pref IN (
            'INDEPENDENT', 'COLLABORATIVE', 'BALANCED', 'LEADERSHIP_TRACK', 'SPECIALIST_TRACK'
        )
    ),
    CONSTRAINT chk_user_profiles_weekly_hrs CHECK (
        weekly_hours_available IS NULL OR (weekly_hours_available BETWEEN 1 AND 80)
    ),
    CONSTRAINT chk_user_profiles_budget CHECK (
        learning_budget_tier IS NULL OR learning_budget_tier IN ('FREE_ONLY', 'LOW_BUDGET', 'MODERATE', 'FLEXIBLE')
    ),
    CONSTRAINT chk_user_profiles_mode CHECK (
        learning_mode_pref IS NULL OR learning_mode_pref IN (
            'SELF_PACED', 'STRUCTURED_COHORT', 'HANDS_ON_PROJECT', 'MIXED'
        )
    ),
    CONSTRAINT chk_user_profiles_timeline CHECK (
        target_timeline_months IS NULL OR (target_timeline_months BETWEEN 1 AND 120)
    ),
    CONSTRAINT chk_user_profiles_onboarded CHECK (onboarding_completed IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE user_educations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    institution_name VARCHAR(160) NOT NULL,
    degree_or_qualification VARCHAR(120) NOT NULL,
    field_of_study VARCHAR(120) NULL,
    education_level VARCHAR(48) NOT NULL,
    start_year SMALLINT NULL,
    end_year SMALLINT NULL,
    is_current TINYINT(1) NOT NULL DEFAULT 0,
    grade_or_score VARCHAR(40) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_user_educations PRIMARY KEY (id),
    CONSTRAINT fk_user_educations_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_user_educations_level CHECK (
        education_level IN (
            'SECONDARY', 'HIGHER_SECONDARY', 'DIPLOMA', 'BACHELORS',
            'MASTERS', 'DOCTORATE', 'PROFESSIONAL_CERTIFICATION', 'OTHER'
        )
    ),
    CONSTRAINT chk_user_educations_years CHECK (
        (start_year IS NULL OR start_year BETWEEN 1950 AND 2100)
        AND (end_year IS NULL OR end_year BETWEEN 1950 AND 2100)
        AND (start_year IS NULL OR end_year IS NULL OR end_year >= start_year)
    ),
    CONSTRAINT chk_user_educations_current CHECK (is_current IN (0, 1)),
    INDEX idx_user_educations_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE user_experiences (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    job_title VARCHAR(120) NOT NULL,
    organization_name VARCHAR(160) NOT NULL,
    industry VARCHAR(120) NULL,
    employment_type VARCHAR(32) NULL,
    start_date DATE NOT NULL,
    end_date DATE NULL,
    is_current TINYINT(1) NOT NULL DEFAULT 0,
    responsibilities_summary VARCHAR(2000) NULL,
    key_achievements VARCHAR(1000) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_user_experiences PRIMARY KEY (id),
    CONSTRAINT fk_user_experiences_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_user_experiences_emp_type CHECK (
        employment_type IS NULL OR employment_type IN (
            'FULL_TIME', 'PART_TIME', 'INTERNSHIP', 'FREELANCE', 'SELF_EMPLOYED', 'VOLUNTEER'
        )
    ),
    CONSTRAINT chk_user_experiences_dates CHECK (
        end_date IS NULL OR end_date >= start_date
    ),
    CONSTRAINT chk_user_experiences_current CHECK (is_current IN (0, 1)),
    INDEX idx_user_experiences_user_dates (user_id, start_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE user_skills (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    skill_id BIGINT NULL,
    skill_name VARCHAR(120) NOT NULL,
    normalized_name VARCHAR(120) NOT NULL,
    proficiency_level TINYINT NOT NULL,
    years_experience DECIMAL(4,1) NULL,
    evidence_source VARCHAR(32) NOT NULL DEFAULT 'SELF_REPORTED',
    notes VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_user_skills PRIMARY KEY (id),
    CONSTRAINT uk_user_skills_user_norm_name UNIQUE (user_id, normalized_name),
    CONSTRAINT fk_user_skills_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_skills_catalog FOREIGN KEY (skill_id)
        REFERENCES skills (id) ON DELETE SET NULL,
    CONSTRAINT chk_user_skills_proficiency CHECK (proficiency_level BETWEEN 0 AND 4),
    CONSTRAINT chk_user_skills_exp CHECK (
        years_experience IS NULL OR (years_experience >= 0.0 AND years_experience <= 60.0)
    ),
    CONSTRAINT chk_user_skills_evidence CHECK (
        evidence_source IN ('SELF_REPORTED', 'MANUAL_COURSE_COMPLETION', 'PROJECT_DEMONSTRATED')
    ),
    INDEX idx_user_skills_user_skill_id (user_id, skill_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Seed canonical multidisciplinary skill taxonomy (supporting M02 picker & M04-M08)
INSERT INTO skills (slug, name, skill_category, description) VALUES
('python', 'Python Programming', 'PROGRAMMING_DATA', 'General-purpose programming, scripting, automation, and data workflows in Python.'),
('java', 'Java Programming', 'PROGRAMMING_DATA', 'Object-oriented application engineering, concurrency, and enterprise backend development in Java.'),
('javascript', 'JavaScript (ES6+)', 'PROGRAMMING_DATA', 'Client-side and full-stack web scripting with modern ECMAScript.'),
('html-css', 'HTML5 & CSS3', 'PROGRAMMING_DATA', 'Semantic markup, responsive layouts, and accessible web styling.'),
('sql-relational', 'SQL & Relational Databases', 'PROGRAMMING_DATA', 'Relational schema modeling, joins, aggregations, and query optimization.'),
('git-version-control', 'Git & Version Control', 'PROGRAMMING_DATA', 'Source code branching, pull requests, code reviews, and collaborative workflows.'),
('rest-api-design', 'REST API & Backend Architecture', 'PROGRAMMING_DATA', 'Designing stateless HTTP APIs, validation, authentication, and service contracts.'),
('data-structures-algorithms', 'Data Structures & Algorithms', 'PROGRAMMING_DATA', 'Algorithmic problem solving, complexity reasoning, and foundational computer science structures.'),
('software-testing-qa', 'Software Testing & Debugging', 'PROGRAMMING_DATA', 'Automated unit/integration testing, debugging, and defect isolation.'),
('cloud-ci-cd-basics', 'Cloud & CI/CD Fundamentals', 'PROGRAMMING_DATA', 'Containerization concepts, automated build pipelines, and cloud deployment basics.'),
('data-cleaning-wrangling', 'Data Cleaning & Preparation', 'PROGRAMMING_DATA', 'Transforming messy tabular datasets, handling missing values, and validating data quality.'),
('data-visualization', 'Data Visualization & Storytelling', 'FINANCE_ANALYTICS', 'Presenting analytical insights with clear charts, dashboards, and executive summaries.'),
('statistics-probability', 'Applied Statistics & Probability', 'FINANCE_ANALYTICS', 'Descriptive statistics, hypothesis testing, distributions, and uncertainty analysis.'),
('spreadsheet-modeling', 'Spreadsheet & Analytical Modeling', 'FINANCE_ANALYTICS', 'Structured analytical modeling, pivot analysis, and formula auditing in spreadsheets.'),
('machine-learning-foundations', 'Machine Learning Foundations', 'AI_MACHINE_LEARNING', 'Supervised/unsupervised learning, feature engineering, model evaluation, and bias checks.'),
('deep-learning-neural-nets', 'Neural Networks & Deep Learning', 'AI_MACHINE_LEARNING', 'Training and evaluating neural architectures for structured, vision, or text tasks.'),
('applied-ai-prompt-eval', 'Applied AI Systems & Evaluation', 'AI_MACHINE_LEARNING', 'Structured prompt design, output validation, fallback engineering, and reliability evaluation.'),
('ai-governance-ethics', 'AI Ethics & Risk Governance', 'SUSTAINABILITY_POLICY', 'Evaluating fairness, transparency, privacy, and accountability in automated systems.'),
('engineering-math-modeling', 'Engineering Mathematics & Modeling', 'TECHNICAL_ENGINEERING', 'Applied calculus, linear algebra, differential equations, and numerical problem formulation.'),
('cad-technical-drawing', 'CAD & Technical Systems Modeling', 'TECHNICAL_ENGINEERING', 'Precision drafting, 3D modeling, tolerances, and system specifications.'),
('structural-analysis-design', 'Structural Analysis & Mechanics', 'TECHNICAL_ENGINEERING', 'Load calculations, material behavior, safety factors, and code-compliant structural design.'),
('mechanical-thermo-systems', 'Mechanical & Thermal Systems Analysis', 'TECHNICAL_ENGINEERING', 'Mechanics, kinematics, thermodynamics, and simulation of physical machinery.'),
('engineering-qa-safety', 'Engineering Quality & Safety Compliance', 'TECHNICAL_ENGINEERING', 'Root-cause failure analysis, standards adherence, and operational safety verification.'),
('ui-design-systems', 'UI Visual & Component Systems', 'DESIGN_UX', 'Typography, color contrast, spacing grids, and reusable interface component libraries.'),
('ux-research-usability', 'UX Research & Usability Testing', 'DESIGN_UX', 'User interviews, journey mapping, task flows, and heuristic usability evaluation.'),
('wireframing-prototyping', 'Wireframing & Interactive Prototyping', 'DESIGN_UX', 'Low-to-high fidelity interface flows and interactive clickable prototypes (e.g. Figma).'),
('graphic-layout-branding', 'Visual Hierarchy, Typography & Branding', 'DESIGN_UX', 'Composition, brand identity, print/digital layout, and visual communication principles.'),
('accessibility-wcag', 'Digital Accessibility (WCAG)', 'DESIGN_UX', 'Designing inclusive, keyboard-accessible, high-contrast, screen-reader-friendly experiences.'),
('project-planning-delivery', 'Project Planning & Agile Delivery', 'BUSINESS_MANAGEMENT', 'Scoping milestones, managing timelines, risk tracking, and cross-functional delivery.'),
('product-strategy-roadmapping', 'Product Discovery & Roadmapping', 'BUSINESS_MANAGEMENT', 'Prioritizing user problems, writing requirements, and aligning product outcomes.'),
('stakeholder-communication', 'Stakeholder Communication & Facilitation', 'FOUNDATIONAL_SOFT', 'Structured writing, presenting trade-offs clearly, and aligning diverse teams.'),
('analytical-problem-solving', 'Structured Analytical Problem Solving', 'FOUNDATIONAL_SOFT', 'Decomposing ambiguous real-world problems into testable, verifiable steps.'),
('financial-statement-analysis', 'Financial Statement & Ratio Analysis', 'FINANCE_ANALYTICS', 'Interpreting income statements, balance sheets, cash flows, and core financial health metrics.'),
('valuation-budgeting', 'Budgeting, Forecasting & Valuation', 'FINANCE_ANALYTICS', 'Financial forecasting, variance analysis, time value of money, and investment appraisal.'),
('digital-marketing-channels', 'Digital Marketing Channels & Funnels', 'MARKETING_COMMUNICATION', 'Campaign planning across search, social, email, and lifecycle conversion funnels.'),
('seo-content-strategy', 'SEO & Content Marketing Strategy', 'MARKETING_COMMUNICATION', 'Audience research, search intent mapping, editorial planning, and messaging clarity.'),
('marketing-analytics', 'Marketing Performance Analytics', 'MARKETING_COMMUNICATION', 'Measuring campaign attribution, conversion metrics, and experimentation outcomes.'),
('curriculum-instructional-design', 'Curriculum & Instructional Design', 'EDUCATION_PEDAGOGY', 'Structuring learning objectives, scaffolding modules, and designing learner assessments.'),
('pedagogy-facilitation', 'Teaching, Mentoring & Facilitation', 'EDUCATION_PEDAGOGY', 'Explaining complex ideas clearly, adapting to learner levels, and giving constructive feedback.'),
('learning-assessment-design', 'Learning Evaluation & Rubric Design', 'EDUCATION_PEDAGOGY', 'Measuring learner comprehension with formative checks and objective rubrics.'),
('public-health-informatics', 'Public Health & Health Data Fundamentals', 'HEALTHCARE_SCIENCES', 'Epidemiological indicators, health record workflows, and patient privacy stewardship.'),
('sustainability-esg-analysis', 'Sustainability & Climate Systems Analysis', 'SUSTAINABILITY_POLICY', 'Carbon accounting concepts, environmental impact assessment, and climate transition frameworks.');
