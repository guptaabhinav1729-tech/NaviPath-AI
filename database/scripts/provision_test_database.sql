-- =============================================================================
-- NaviPath AI — Isolated Test Database Provisioning Template (ADR-023)
-- Purpose: Provision navipath_ai_test and dedicated user navipath_test.
-- Security:
--   1. Never commit real passwords into this template or any Git file.
--   2. Replace <REPLACE_WITH_STRONG_TEST_PASSWORD> in a temporary local copy only.
--   3. Grants are strictly isolated to navipath_ai_test.* (zero access to navipath_ai).
-- =============================================================================

CREATE DATABASE IF NOT EXISTS navipath_ai_test
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'navipath_test'@'localhost'
    IDENTIFIED BY '<REPLACE_WITH_STRONG_TEST_PASSWORD>';

GRANT
    SELECT, INSERT, UPDATE, DELETE,
    CREATE, DROP, INDEX, ALTER, REFERENCES, TRIGGER
ON navipath_ai_test.*
TO 'navipath_test'@'localhost';

FLUSH PRIVILEGES;
