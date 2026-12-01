-- =============================================================================
-- NaviPath AI — Post-Migration Reference Data & Schema QA Assertions (Read-Only)
-- Target: Execute against navipath_ai_test (or navipath_ai) after Flyway V1-V8.
-- =============================================================================

-- 1. Verify expected table count & InnoDB/utf8mb4_0900_ai_ci compliance
SELECT
    COUNT(*) AS total_navipath_tables,
    SUM(CASE WHEN ENGINE = 'InnoDB' THEN 1 ELSE 0 END) AS innodb_tables,
    SUM(CASE WHEN TABLE_COLLATION = 'utf8mb4_0900_ai_ci' THEN 1 ELSE 0 END) AS utf8mb4_0900_tables
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME <> 'flyway_schema_history';

-- 2. Verify RIASEC question distribution (expected: 60 total, 10 per R/I/A/S/E/C)
SELECT
    dimension,
    COUNT(*) AS question_count,
    MIN(display_order) AS min_order,
    MAX(display_order) AS max_order
FROM riasec_questions
WHERE is_active = 1
GROUP BY dimension
ORDER BY dimension;

-- 3. Verify multidisciplinary sector & role support-tier coverage
SELECT
    cs.name AS sector_name,
    COUNT(DISTINCT cd.id) AS domain_count,
    COUNT(DISTINCT cr.id) AS role_count
FROM career_sectors cs
LEFT JOIN career_domains cd ON cd.sector_id = cs.id
LEFT JOIN career_roles cr ON cr.domain_id = cd.id
GROUP BY cs.id, cs.name, cs.display_order
ORDER BY cs.display_order;

SELECT
    support_tier,
    COUNT(*) AS role_count
FROM career_roles
GROUP BY support_tier
ORDER BY support_tier;

-- 4. Verify role-interest weights sum to 1.000 per role
SELECT
    cr.slug,
    COUNT(rim.id) AS dimension_count,
    SUM(rim.weight) AS total_weight
FROM career_roles cr
JOIN role_interest_mappings rim ON rim.role_id = cr.id
GROUP BY cr.id, cr.slug
HAVING dimension_count <> 6 OR ABS(total_weight - 1.000) > 0.001;

-- 5. Verify curated career transition paths and transferable skill bridges
SELECT
    src.slug AS source_role,
    tgt.slug AS target_role,
    ctp.transition_type,
    ctp.is_featured
FROM career_transition_paths ctp
JOIN career_roles src ON src.id = ctp.source_role_id
JOIN career_roles tgt ON tgt.id = ctp.target_role_id
ORDER BY ctp.is_featured DESC, src.slug, tgt.slug;

SELECT COUNT(*) AS transferable_skill_bridge_count FROM transferable_skill_mappings;
SELECT COUNT(*) AS canonical_skill_count FROM skills;

-- 6. Verify Learning Hub catalog provenance & integrity
SELECT
    COUNT(*) AS provider_count
FROM learning_providers
WHERE is_active = 1;

SELECT
    COUNT(*) AS resource_count,
    SUM(CASE WHEN official_url LIKE 'https://%' THEN 1 ELSE 0 END) AS https_official_url_count,
    SUM(CASE WHEN verification_date IS NOT NULL THEN 1 ELSE 0 END) AS verified_date_count
FROM learning_resources
WHERE is_active = 1;

SELECT COUNT(*) AS resource_skill_mapping_count FROM learning_resource_skills;
SELECT COUNT(*) AS resource_role_mapping_count FROM learning_resource_roles;
