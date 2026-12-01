-- =============================================================================
-- NaviPath AI — Flyway Migration V3
-- Module: M03 (Exploratory RIASEC Career Assessment Engine)
-- Reference Data: 60 original exploratory questions (10 per R, I, A, S, E, C)
-- =============================================================================

CREATE TABLE riasec_questions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    question_code VARCHAR(16) NOT NULL,
    dimension VARCHAR(1) NOT NULL,
    display_order SMALLINT NOT NULL,
    prompt_text VARCHAR(500) NOT NULL,
    reverse_scored TINYINT(1) NOT NULL DEFAULT 0,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_riasec_questions PRIMARY KEY (id),
    CONSTRAINT uk_riasec_questions_code UNIQUE (question_code),
    CONSTRAINT uk_riasec_questions_order UNIQUE (display_order),
    CONSTRAINT chk_riasec_questions_dim CHECK (dimension IN ('R', 'I', 'A', 'S', 'E', 'C')),
    CONSTRAINT chk_riasec_questions_order CHECK (display_order BETWEEN 1 AND 60),
    CONSTRAINT chk_riasec_questions_rev CHECK (reverse_scored IN (0, 1)),
    CONSTRAINT chk_riasec_questions_active CHECK (is_active IN (0, 1)),
    INDEX idx_riasec_questions_dim_active (dimension, is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE assessment_attempts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    attempt_number INT NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'IN_PROGRESS',
    answered_count SMALLINT NOT NULL DEFAULT 0,
    total_questions SMALLINT NOT NULL DEFAULT 60,
    submission_token VARCHAR(64) NULL,
    started_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    submitted_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_assessment_attempts PRIMARY KEY (id),
    CONSTRAINT uk_assessment_attempts_user_num UNIQUE (user_id, attempt_number),
    CONSTRAINT uk_assessment_attempts_sub_token UNIQUE (submission_token),
    CONSTRAINT fk_assessment_attempts_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_assessment_attempts_status CHECK (
        status IN ('IN_PROGRESS', 'COMPLETED', 'ABANDONED')
    ),
    CONSTRAINT chk_assessment_attempts_counts CHECK (
        answered_count BETWEEN 0 AND 60 AND total_questions = 60
    ),
    INDEX idx_assessment_attempts_user_status (user_id, status, started_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE assessment_responses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    attempt_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    response_value TINYINT NOT NULL,
    answered_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_assessment_responses PRIMARY KEY (id),
    CONSTRAINT uk_assessment_responses_attempt_q UNIQUE (attempt_id, question_id),
    CONSTRAINT fk_assessment_responses_attempt FOREIGN KEY (attempt_id)
        REFERENCES assessment_attempts (id) ON DELETE CASCADE,
    CONSTRAINT fk_assessment_responses_question FOREIGN KEY (question_id)
        REFERENCES riasec_questions (id) ON DELETE RESTRICT,
    CONSTRAINT chk_assessment_responses_value CHECK (response_value BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE assessment_dimension_scores (
    id BIGINT NOT NULL AUTO_INCREMENT,
    attempt_id BIGINT NOT NULL,
    dimension VARCHAR(1) NOT NULL,
    raw_score SMALLINT NOT NULL,
    normalized_score DECIMAL(5,2) NOT NULL,
    rank_position TINYINT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_assessment_dimension_scores PRIMARY KEY (id),
    CONSTRAINT uk_assessment_dim_scores_attempt_dim UNIQUE (attempt_id, dimension),
    CONSTRAINT fk_assessment_dim_scores_attempt FOREIGN KEY (attempt_id)
        REFERENCES assessment_attempts (id) ON DELETE CASCADE,
    CONSTRAINT chk_assessment_dim_scores_dim CHECK (dimension IN ('R', 'I', 'A', 'S', 'E', 'C')),
    CONSTRAINT chk_assessment_dim_scores_raw CHECK (raw_score BETWEEN 10 AND 50),
    CONSTRAINT chk_assessment_dim_scores_norm CHECK (normalized_score BETWEEN 0.00 AND 100.00),
    CONSTRAINT chk_assessment_dim_scores_rank CHECK (rank_position BETWEEN 1 AND 6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE assessment_results (
    id BIGINT NOT NULL AUTO_INCREMENT,
    attempt_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    holland_code VARCHAR(3) NOT NULL,
    primary_dimension VARCHAR(1) NOT NULL,
    secondary_dimension VARCHAR(1) NOT NULL,
    tertiary_dimension VARCHAR(1) NOT NULL,
    tie_breaker_applied TINYINT(1) NOT NULL DEFAULT 0,
    summary_interpretation VARCHAR(1000) NOT NULL,
    exploratory_disclaimer VARCHAR(500) NOT NULL,
    computed_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_assessment_results PRIMARY KEY (id),
    CONSTRAINT uk_assessment_results_attempt UNIQUE (attempt_id),
    CONSTRAINT fk_assessment_results_attempt FOREIGN KEY (attempt_id)
        REFERENCES assessment_attempts (id) ON DELETE CASCADE,
    CONSTRAINT fk_assessment_results_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_assessment_results_code_len CHECK (CHAR_LENGTH(holland_code) = 3),
    CONSTRAINT chk_assessment_results_dims CHECK (
        primary_dimension IN ('R', 'I', 'A', 'S', 'E', 'C')
        AND secondary_dimension IN ('R', 'I', 'A', 'S', 'E', 'C')
        AND tertiary_dimension IN ('R', 'I', 'A', 'S', 'E', 'C')
    ),
    CONSTRAINT chk_assessment_results_distinct_dims CHECK (
        primary_dimension <> secondary_dimension
        AND secondary_dimension <> tertiary_dimension
        AND primary_dimension <> tertiary_dimension
    ),
    CONSTRAINT chk_assessment_results_tie CHECK (tie_breaker_applied IN (0, 1)),
    INDEX idx_assessment_results_user_computed (user_id, computed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 60 original exploratory RIASEC questions (10 per dimension, interleaved R-I-A-S-E-C x 10)
-- Five-point Likert scale: 1 = Strongly Disagree, 2 = Disagree, 3 = Neutral, 4 = Agree, 5 = Strongly Agree
INSERT INTO riasec_questions (question_code, dimension, display_order, prompt_text, reverse_scored, is_active) VALUES
('R01', 'R',  1, 'I enjoy building, assembling, or troubleshooting tangible mechanical or physical systems.', 0, 1),
('I01', 'I',  2, 'I like investigating why a complex system behaves unexpectedly until I find the underlying cause.', 0, 1),
('A01', 'A',  3, 'I feel energized when turning rough ideas into visual layouts, stories, or original concepts.', 0, 1),
('S01', 'S',  4, 'I find it rewarding to help someone grasp a difficult topic step by step.', 0, 1),
('E01', 'E',  5, 'I enjoy taking initiative to rally people around a goal and move a project forward.', 0, 1),
('C01', 'C',  6, 'I feel comfortable organizing records, checklists, or schedules so nothing important slips through.', 0, 1),

('R02', 'R',  7, 'I prefer hands-on practical exercises over purely abstract discussions.', 0, 1),
('I02', 'I',  8, 'I enjoy testing hypotheses using data, experiments, or structured comparisons.', 0, 1),
('A02', 'A',  9, 'I notice small details in color, typography, or aesthetics that others might overlook.', 0, 1),
('S02', 'S', 10, 'People often come to me to talk through challenges and get thoughtful encouragement.', 0, 1),
('E02', 'E', 11, 'I like pitching a clear value proposition and persuading others why an approach makes sense.', 0, 1),
('C02', 'C', 12, 'I appreciate work that has clear procedures, consistent rules, and verifiable accuracy.', 0, 1),

('R03', 'R', 13, 'Working with tools, hardware prototypes, instruments, or field equipment appeals to me.', 0, 1),
('I03', 'I', 14, 'I enjoy reading technical or scientific explanations to understand how things work under the hood.', 0, 1),
('A03', 'A', 15, 'I prefer open-ended assignments where there is room for personal expression and style.', 0, 1),
('S03', 'S', 16, 'I care deeply about whether a product, service, or program meaningfully improves daily life for people.', 0, 1),
('E03', 'E', 17, 'I feel comfortable making decisions under uncertainty when a team needs direction.', 0, 1),
('C03', 'C', 18, 'I enjoy checking spreadsheets, budgets, or datasets to spot discrepancies and balance numbers.', 0, 1),

('R04', 'R', 19, 'I like producing concrete, functional outputs that I can test and see working right away.', 0, 1),
('I04', 'I', 20, 'Analyzing patterns across numbers, observations, or research notes comes naturally to me.', 0, 1),
('A04', 'A', 21, 'I enjoy experimenting with new media, interface designs, illustrations, or narrative formats.', 0, 1),
('S04', 'S', 22, 'I enjoy collaborating in supportive team environments where people learn from one another.', 0, 1),
('E04', 'E', 23, 'Setting ambitious targets and tracking outcomes excites me more than routine maintenance.', 0, 1),
('C04', 'C', 24, 'Maintaining clean documentation, versioned files, and structured folders helps me do my best work.', 0, 1),

('R05', 'R', 25, 'I would enjoy visiting construction sites, labs, workshops, or operational facilities as part of my work.', 0, 1),
('I05', 'I', 26, 'I like breaking complicated real-world problems into logical models or step-by-step equations.', 0, 1),
('A05', 'A', 27, 'I often sketch, prototype, or brainstorm multiple creative directions before settling on one.', 0, 1),
('S05', 'S', 28, 'Facilitating workshops, mentoring learners, or coordinating community initiatives sounds fulfilling to me.', 0, 1),
('E05', 'E', 29, 'I enjoy identifying new market opportunities or improvements that create measurable growth.', 0, 1),
('C05', 'C', 30, 'I pay close attention to compliance guidelines, quality standards, and audit accuracy.', 0, 1),

('R06', 'R', 31, 'I enjoy learning practical skills like CAD modeling, electronics tinkering, or system configuration.', 0, 1),
('I06', 'I', 32, 'I am curious about emerging research, evidence-based methods, and analytical frameworks.', 0, 1),
('A06', 'A', 33, 'I value originality and dislike repeating the exact same formulaic output every day.', 0, 1),
('S06', 'S', 34, 'Listening carefully to user or community needs helps me feel connected to my work.', 0, 1),
('E06', 'E', 35, 'Negotiating priorities across stakeholders and aligning competing interests energizes me.', 0, 1),
('C06', 'C', 36, 'Working with structured tables, financial ledgers, or clear reporting templates feels natural to me.', 0, 1),

('R07', 'R', 37, 'I prefer jobs where physical precision, engineering reliability, or technical craft matters.', 0, 1),
('I07', 'I', 38, 'I enjoy debugging code, verifying formulas, or auditing logic until every edge case makes sense.', 0, 1),
('A07', 'A', 39, 'I enjoy crafting clear visual communication—whether through slides, interfaces, or editorial writing.', 0, 1),
('S07', 'S', 40, 'I feel motivated when my work supports education, public health, or human development.', 0, 1),
('E07', 'E', 41, 'I would enjoy leading a small product launch, initiative, or cross-functional project team.', 0, 1),
('C07', 'C', 42, 'I prefer predictable, well-scoped workflows over chaotic, last-minute improvisation.', 0, 1),

('R08', 'R', 43, 'I like figuring out how machines, infrastructure, or digital hardware operate reliably.', 0, 1),
('I08', 'I', 44, 'Spending focused time solving an analytical puzzle on my own is genuinely enjoyable.', 0, 1),
('A08', 'A', 45, 'I find inspiration in design critiques, cultural arts, architecture, or creative storytelling.', 0, 1),
('S08', 'S', 46, 'Adapting my explanation so a beginner understands feels rewarding rather than tedious.', 0, 1),
('E08', 'E', 47, 'I am comfortable presenting ideas to leadership or customers and defending recommendations.', 0, 1),
('C08', 'C', 48, 'I take pride in delivering error-free reports, schedules, and structured administrative work.', 0, 1),

('R09', 'R', 49, 'I enjoy projects that involve tangible materials, environmental fieldwork, or physical prototyping.', 0, 1),
('I09', 'I', 50, 'I prefer backing up decisions with quantitative evidence and reproducible logic.', 0, 1),
('A09', 'A', 51, 'I enjoy imagining better, more intuitive ways an app, course, or product could look and feel.', 0, 1),
('S09', 'S', 52, 'Resolving misunderstandings constructively and building team trust comes naturally to me.', 0, 1),
('E09', 'E', 53, 'I enjoy coordinating budgets, campaigns, or strategies to achieve visible business impact.', 0, 1),
('C09', 'C', 54, 'Systematically categorizing information, tagging assets, and tracking metrics satisfies me.', 0, 1),

('R10', 'R', 55, 'When something stops working, my first instinct is to inspect the parts and fix it hands-on.', 0, 1),
('I10', 'I', 56, 'I enjoy exploring complex questions where deep thinking and investigation lead to clarity.', 0, 1),
('A10', 'A', 57, 'Having creative freedom in how I present and shape a solution is important to my job satisfaction.', 0, 1),
('S10', 'S', 58, 'Helping others navigate growth, health, or learning milestones gives me a strong sense of purpose.', 0, 1),
('E10', 'E', 59, 'I enjoy driving initiatives from initial concept to execution and measurable results.', 0, 1),
('C10', 'C', 60, 'I feel confident working with structured operational processes, checklists, and exact specifications.', 0, 1);
