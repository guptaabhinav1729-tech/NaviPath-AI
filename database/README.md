# NaviPath AI — Database Operations & Validation Guide

> **Owner:** Database Engineering Conversation  
> **DBMS:** MySQL Community Server `8.0.45` (`localhost:3306`)  
> **Primary Schema:** `navipath_ai` (`navipath_app`)  
> **Isolated Test Schema:** `navipath_ai_test` (`navipath_test`)  
> **Canonical Flyway Directory:** `backend/src/main/resources/db/migration/` *(never duplicate migrations inside `database/`)*

---

## 1. Consolidated Owner Verification & Test-DB Provisioning Steps

Because automated agent shells do not hold interactive MySQL credentials (and passwords are never stored in the workspace or requested in chat), execute the consolidated steps below from an interactive PowerShell terminal.

### Step A — Verify `navipath_ai` & `navipath_app` (Read-Only)
```powershell
& "D:\MySql\bin\mysql.exe" -u navipath_app -p -h localhost -P 3306 navipath_ai < .\database\scripts\verify_mysql_environment.sql
```
Expected checks:
- `CHARACTER_SET_NAME = utf8mb4` and `COLLATION_NAME = utf8mb4_0900_ai_ci` (or record exact actual collation if different).
- UTC session/server alignment (`@@global.time_zone`, `@@session.time_zone`).
- Confirm `SHOW GRANTS FOR CURRENT_USER()` covers `CREATE`, `ALTER`, `INDEX`, `REFERENCES`, `SELECT`, `INSERT`, `UPDATE`, `DELETE` on `navipath_ai.*` (until a separate `navipath_migrator` production DDL account is split per `ADR-029`).

### Step B — Provision Isolated Test Database (`navipath_ai_test`) *(If Not Already Provisioned)*
1. Inspect [`provision_test_database.sql`](scripts/provision_test_database.sql).
2. Replace `<REPLACE_WITH_STRONG_TEST_PASSWORD>` locally in a secure scratch copy (never commit the password to Git!).
3. Execute with a privileged MySQL administrator account:
```powershell
# Run interactively from a local shell using an edited temporary copy outside Git:
& "D:\MySql\bin\mysql.exe" -u root -p -h localhost -P 3306 < C:\Temp\provision_test_database_local.sql
```
4. Delete the temporary SQL file immediately after execution and verify `navipath_test` access:
```powershell
& "D:\MySql\bin\mysql.exe" -u navipath_test -p -h localhost -P 3306 navipath_ai_test -e "SELECT DATABASE(), @@character_set_database, @@collation_database; SHOW GRANTS FOR CURRENT_USER();"
```

### Step C — Validate Flyway Migrations & Reference Data Against `navipath_ai_test` First
Once Backend Engineering completes `M00-BE-01` (Maven Wrapper + Flyway `12.4.0`), validate migrations strictly against `navipath_ai_test` first (`test` profile), then verify post-migration QA assertions:
```powershell
& "D:\MySql\bin\mysql.exe" -u navipath_test -p -h localhost -P 3306 navipath_ai_test < .\database\scripts\validate_reference_data.sql
```

### Step D — Optional Synthetic QA Fixture Load (`navipath_ai_test` ONLY)
Never run [`synthetic_test_users.sql`](testdata/synthetic_test_users.sql) against `navipath_ai`. Only load into `navipath_ai_test` after Flyway `V1`–`V8` succeed:
```powershell
& "D:\MySql\bin\mysql.exe" -u navipath_test -p -h localhost -P 3306 navipath_ai_test < .\database\testdata\synthetic_test_users.sql
```
