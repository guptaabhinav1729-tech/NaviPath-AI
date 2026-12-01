-- =============================================================================
-- NaviPath AI — Synthetic QA Test Fixtures (FOR navipath_ai_test ONLY)
-- WARNING: NEVER run against navipath_ai or production databases.
-- Contains strictly synthetic placeholder accounts (@example.test).
-- Note: password_hash uses a locked non-loginable marker unless test harness
--       updates it via BCryptPasswordEncoder or registers via /api/v1/auth/register.
-- =============================================================================

INSERT INTO users (
    email, password_hash, full_name, active_journey, account_status, privacy_consent_accepted, privacy_consent_at
) VALUES
('alex.explorer@example.test', '$2a$10$SYNTHETICLOCKEDTESTOBJECT000000000000000000000000000001', 'Alex Explorer', 'DISCOVER', 'ACTIVE', 1, '2026-11-29 09:00:00.000000'),
('priya.switcher@example.test', '$2a$10$SYNTHETICLOCKEDTESTOBJECT000000000000000000000000000002', 'Priya Switcher', 'SWITCH', 'ACTIVE', 1, '2026-11-29 09:05:00.000000'),
('rohan.advancer@example.test', '$2a$10$SYNTHETICLOCKEDTESTOBJECT000000000000000000000000000003', 'Rohan Advancer', 'ADVANCE', 'ACTIVE', 1, '2026-11-29 09:10:00.000000');

INSERT INTO user_profiles (
    user_id, journey_type, persona_stage, headline, current_role_title, current_industry,
    total_experience_years, highest_education_level, primary_discipline,
    interest_areas_summary, work_environment_pref, work_style_pref,
    career_aspiration_summary, target_role_text, weekly_hours_available,
    learning_budget_tier, learning_mode_pref, preferred_language, location_preference,
    target_timeline_months, onboarding_completed, onboarding_completed_at
)
SELECT u.id, 'DISCOVER', 'COLLEGE_STUDENT', 'Final-year undergraduate exploring analytical and creative digital roles',
       NULL, NULL, NULL, 'BACHELORS', 'Mathematics & Computing',
       'Problem solving, visual systems, quantitative analysis', 'HYBRID', 'BALANCED',
       'Find an entry-friendly role blending structured logic and user impact.', NULL, 10,
       'FREE_ONLY', 'HANDS_ON_PROJECT', 'English', 'Hybrid / Open', 6, 1, '2026-11-29 09:02:00.000000'
FROM users u WHERE u.email = 'alex.explorer@example.test'
UNION ALL
SELECT u.id, 'SWITCH', 'EARLY_CAREER', 'Civil Engineer transitioning into Software Development',
       'Junior Civil Engineer', 'Infrastructure & Construction', 3.0, 'BACHELORS', 'Civil Engineering',
       'Building reliable software services and structured problem solving', 'HYBRID', 'COLLABORATIVE',
       'Transition engineering analytical rigor into backend software development.', 'Software Developer', 12,
       'FREE_ONLY', 'HANDS_ON_PROJECT', 'English', 'Hybrid', 9, 1, '2026-11-29 09:07:00.000000'
FROM users u WHERE u.email = 'priya.switcher@example.test'
UNION ALL
SELECT u.id, 'ADVANCE', 'MID_CAREER', 'Data Analyst advancing toward AI / Machine Learning Engineer',
       'Data Analyst', 'Technology Services', 4.5, 'BACHELORS', 'Statistics & Analytics',
       'Applied ML systems, model evaluation, and Python software engineering', 'REMOTE', 'SPECIALIST_TRACK',
       'Advance from business analytics into production ML engineering.', 'AI / Machine Learning Engineer', 10,
       'LOW_BUDGET', 'SELF_PACED', 'English', 'Remote', 8, 1, '2026-11-29 09:12:00.000000'
FROM users u WHERE u.email = 'rohan.advancer@example.test';

-- Explicit self-reported skill inventory (never inferred from job titles per DEC-008)
INSERT INTO user_skills (user_id, skill_id, skill_name, normalized_name, proficiency_level, years_experience, evidence_source)
SELECT u.id, sk.id, sk.name, sk.slug, s.prof, s.yrs, 'SELF_REPORTED'
FROM users u
JOIN (
    SELECT 'priya.switcher@example.test' AS email, 'engineering-math-modeling' AS slug, 3 AS prof, 3.0 AS yrs UNION ALL
    SELECT 'priya.switcher@example.test', 'cad-technical-drawing', 3, 3.0 UNION ALL
    SELECT 'priya.switcher@example.test', 'structural-analysis-design', 3, 3.0 UNION ALL
    SELECT 'priya.switcher@example.test', 'engineering-qa-safety', 3, 2.5 UNION ALL
    SELECT 'priya.switcher@example.test', 'analytical-problem-solving', 3, 3.0 UNION ALL
    SELECT 'priya.switcher@example.test', 'python', 1, 0.5 UNION ALL
    SELECT 'rohan.advancer@example.test', 'sql-relational', 4, 4.0 UNION ALL
    SELECT 'rohan.advancer@example.test', 'spreadsheet-modeling', 4, 4.5 UNION ALL
    SELECT 'rohan.advancer@example.test', 'statistics-probability', 3, 3.5 UNION ALL
    SELECT 'rohan.advancer@example.test', 'data-cleaning-wrangling', 4, 4.0 UNION ALL
    SELECT 'rohan.advancer@example.test', 'python', 3, 2.5 UNION ALL
    SELECT 'rohan.advancer@example.test', 'machine-learning-foundations', 1, 0.5
) s ON u.email = s.email
JOIN skills sk ON sk.slug = s.slug;
