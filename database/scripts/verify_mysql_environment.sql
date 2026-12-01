-- =============================================================================
-- NaviPath AI — Read-Only MySQL Environment Verification Script
-- Run as: D:\MySql\bin\mysql.exe -u navipath_app -p -h localhost -P 3306 navipath_ai
-- Security: Does NOT inspect unrelated schemas or modify database state.
-- =============================================================================

SELECT
    VERSION() AS mysql_version,
    CURRENT_USER() AS authenticated_user,
    DATABASE() AS active_database,
    @@global.time_zone AS global_time_zone,
    @@session.time_zone AS session_time_zone,
    UTC_TIMESTAMP(6) AS current_utc_timestamp,
    @@lower_case_table_names AS lower_case_table_names,
    @@sql_mode AS active_sql_mode;

SELECT
    SCHEMA_NAME,
    DEFAULT_CHARACTER_SET_NAME,
    DEFAULT_COLLATION_NAME
FROM information_schema.SCHEMATA
WHERE SCHEMA_NAME IN ('navipath_ai', 'navipath_ai_test')
ORDER BY SCHEMA_NAME;

SHOW GRANTS FOR CURRENT_USER();

SELECT
    TABLE_NAME,
    ENGINE,
    TABLE_COLLATION,
    TABLE_ROWS
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = DATABASE()
ORDER BY TABLE_NAME;
