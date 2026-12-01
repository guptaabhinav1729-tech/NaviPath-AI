# TECHNOLOGY STACK & DEPENDENCY GOVERNANCE — NAVIPATH AI

> **Document Status:** `IMPLEMENTED — REVIEW REQUIRED` (Module `M00-CORE-01`)
> **Metadata Verification Date:** 2026-11-29
> **Owner:** Central Architecture and Governance Conversation
> **Ratified Upgrades:** Upgraded to **Spring Boot 4.1.3 + Spring AI 2.0.3** per `DEC-009` (Spring Boot 3.5.16 marked `SUPERSEDED`). All dependency versions verified directly via Maven Central metadata.

---

## 1. Technology Stack Summary

| Layer | Technology Family | Baseline Status | Notes |
|---|---|---|---|
| **Frontend UI** | React, Vite, JavaScript, HTML5, CSS3, Tailwind CSS, React Router, Context API, Axios, Chart.js, `react-chartjs-2`, Lucide React | `APPROVED` (`T1`, `DEC-002`) | Exact npm package versions proposed for lockfile pinning in `M00-FE-01` |
| **Backend Runtime** | Eclipse Temurin Java 21 LTS | `APPROVED` (`T2`, `ADR-002`) | Verified locally at `21.0.13.1+2-LTS` (`D:\\DevelopmentTools\\Java\\jdk-21`) |
| **Backend Framework** | Spring Boot 4.1.3 family (Web MVC, Security, Data JPA, Hibernate, Validation, Actuator, Embedded Tomcat) | `APPROVED` (`T2`, `ADR-003`, `DEC-009`) | Upgraded from 3.5.16 to 4.1.3 (active OSS support through 2027-07-31). 3.5.x marked `SUPERSEDED`. |
| **Build Tooling** | Maven Wrapper + Apache Maven `3.9.16` target | `APPROVED` (`ADR-004`) | Maven `3.9.16` & `maven-wrapper:3.3.4` verified on Maven Central; wrapper initialized in `M00-BE-01` |
| **Database & Migration** | MySQL Community Server `8.0.45`, MySQL Connector/J `26.10.0`, Flyway `12.4.0` (`flyway-core` + `flyway-mysql`), MySQL Workbench `8.0.46` | `APPROVED` (`T3`, `DEC-007`) | Canonical migration path: `backend/src/main/resources/db/migration/`; authenticated grants check in `M00-DB-01` |
| **Authentication Crypto** | Spring Security JWT / Nimbus JOSE `10.9.1` + BCrypt | `APPROVED` (`T5`, `ADR-010`, `ADR-011`) | In-memory access JWT (15m), HttpOnly refresh cookie `NAVIPATH_REFRESH` (7d), CSRF cookie `NAVIPATH_XSRF` |
| **AI Integration** | Spring AI 2.0.3 (`spring-ai-bom:2.0.3`) + Google Gemini | `APPROVED` (`T4`, `ADR-025`, `DEC-005`) | Backend-exclusive adapter; binary-compatible with Boot 4.1.3; introduced at `M11` |
| **Testing & QA** | JUnit Jupiter `6.0.3`, Mockito `5.23.0`, AssertJ `3.27.7`, Spring Security Test `7.1.3`, Isolated MySQL (`navipath_ai_test`), Playwright `1.65.1` | `APPROVED` (`T5`, `ADR-023`) | `navipath_ai_test` provisioned in `M00-DB-01` |

---

## 2. Verified Local Runtime Toolchain

All local tool versions below were directly verified via read-only command inspection on Windows 11 on **2026-11-29**:

| Tool | Verified Version | Local Installation / Status | Notes |
|---|---|---|---|
| **Java JDK** | Eclipse Temurin `21.0.13.1+2` LTS (build `21.0.13.1+2-LTS`) | `D:\\DevelopmentTools\\Java\\jdk-21` | `java -version` verified |
| **Node.js** | `v24.14.1` | `D:\\DevelopmentTools\\Node\\node-v24.14.1` | `node --version` verified |
| **npm** | `11.11.0` | `D:\\DevelopmentTools\\Node\\node-v24.14.1\\npm.cmd` | `npm.cmd --version` verified |
| **MySQL Server / CLI** | `8.0.45` (Community Server - GPL) | `D:\\MySql\\bin\\mysql.exe` (Windows Service `MYSQL80`: `Running`) | Authenticated grants/charset/timezone check in `M00-DB-01` |
| **MySQL Workbench** | `8.0.46` | `C:\\Program Files\\MySQL\\MySQL Workbench 8.0\\MySQLWorkbench.exe` | Executable product version verified |
| **Git** | `2.53.0.windows.2` | System PATH (`git --version`) | Repository `main` verified |
| **Apache Maven Target** | `3.9.16` | *Not globally installed; Maven Wrapper ungenerated* | Artifact `org.apache.maven:apache-maven:3.9.16` verified on Maven Central; wrapper initialized in `M00-BE-01` |

---

## 3. Frontend Dependency Matrix

Exact versions below were verified via read-only inspection of `registry.npmjs.org` on **2026-11-29**. All exact npm version pins are candidates to be locked in `frontend/package-lock.json` during `M00-FE-01`.

| Package | Role | Verified Candidate | Peer / Engine Compatibility | Status |
|---|---|---|---|---|
| `react` | Core UI library | `19.3.1` | `node >= 0.10.0` | `PROPOSED` pin (`T1` approved) |
| `react-dom` | DOM renderer | `19.3.1` | Peer: `react ^19.3.1` | `PROPOSED` pin (`T1` approved) |
| `vite` | Build tool & dev server | `8.4.0` | `node ^20.19.0 \|\| >=22.12.0` (matches `24.14.1`) | `PROPOSED` pin (`T1` approved) |
| `@vitejs/plugin-react` | Vite React integration | `6.3.0` | Peer: `vite ^8.0.0` | `PROPOSED` pin |
| `tailwindcss` | Utility CSS framework | `4.3.5` | Compatible with Vite plugin | `PROPOSED` pin (`T1` approved) |
| `@tailwindcss/vite` | Tailwind v4 Vite integration | `4.3.5` | Peer: `vite ^5.2.0 \|\| ^6 \|\| ^7 \|\| ^8` | `PROPOSED` pin |
| `react-router-dom` | Client SPA routing | `7.18.7` | `node >= 20`, Peer: `react >=18`, `react-dom >=18` | `PROPOSED` pin (`T1` approved) |
| `axios` | HTTP client (CSRF + refresh) | `1.21.1` | No peer conflicts | `PROPOSED` pin (`T1` approved) |
| `chart.js` | Charting engine | `4.6.2` | Note: verify cleanly under `npm.cmd` in `M00-FE-01` | `PROPOSED` pin (`T1` approved) |
| `react-chartjs-2` | React wrapper for Chart.js | `5.3.1` | Peer: `react ^16.8..^19.0.0`, `chart.js ^4.1.1` | `PROPOSED` pin (`T1` approved) |
| `lucide-react` | Icon library | `1.84.0` | Peer: `react ^16.5.1..^19.0.0` | `PROPOSED` pin (`T1` approved) |
| `@playwright/test` / `playwright` | E2E browser testing | `1.65.1` | `node >= 20` | `PROPOSED` pin (`T1` approved) |
| `vitest` | Unit/component test runner | `5.1.2` | Peer: `vite ^6.4.0 \|\| ^7.0.0 \|\| ^8.0.0` | `PROPOSED` |
| `@testing-library/react` | React component testing | `16.3.3` | Peer: `react ^18 \|\| ^19`, `react-dom ^18 \|\| ^19` | `PROPOSED` |

---

## 4. Backend Dependency Matrix (`Spring Boot 4.1.3`)

All coordinates below were verified directly from `repo1.maven.org` (`spring-boot-dependencies-4.1.3.pom`, `spring-security-bom-7.1.3.pom`, and `spring-ai-bom-2.0.3.pom`) on **2026-11-29**:

### 4.1 M00-BE-01 Foundation Dependencies

| Maven Coordinate | BOM-Managed Version (`4.1.3`) | Transitive Key Versions | Module Introduced |
|---|---|---|---|
| `org.springframework.boot:spring-boot-starter-web` | `4.1.3` | Spring Framework `7.0.11`, Embedded Tomcat `11.0.27`, Jackson BOM `3.1.8` / `2.21.8` | `M00-BE-01` |
| `org.springframework.boot:spring-boot-starter-data-jpa` | `4.1.3` | Hibernate ORM `7.4.15.Final`, HikariCP `7.0.2`, Jakarta Persistence `3.2.0` | `M00-BE-01` |
| `org.springframework.boot:spring-boot-starter-security` | `4.1.3` | Spring Security `7.1.3` (`spring-security-crypto:7.1.3` for BCrypt) | `M00-BE-01` |
| `org.springframework.boot:spring-boot-starter-validation` | `4.1.3` | `jakarta.validation-api:3.1.1`, `hibernate-validator:9.1.6.Final` | `M00-BE-01` |
| `org.springframework.boot:spring-boot-starter-actuator` | `4.1.3` | Minimal `/actuator/health` | `M00-BE-01` |
| `com.mysql:mysql-connector-j` | `26.10.0` | MySQL 8.0+ backward-compatible JDBC driver | `M00-BE-01` |
| `org.flywaydb:flyway-core` | `12.4.0` | Core migration runner | `M00-BE-01` |
| `org.flywaydb:flyway-mysql` | `12.4.0` | MySQL 8.0 migration dialect support (mandatory) | `M00-BE-01` |
| `org.springframework.boot:spring-boot-starter-test` | `4.1.3` | JUnit Jupiter `6.0.3`, Mockito `5.23.0`, AssertJ `3.27.7` | `M00-BE-01` |
| `org.springframework.security:spring-security-test` | `7.1.3` | Spring Security MVC test support | `M00-BE-01` |

*POM Configuration Notice:* Inspection of `spring-boot-starter-parent-4.1.3.pom` confirmed its default `<java.version>` property is `17`. Backend `pom.xml` **must** explicitly override `<java.version>21</java.version>`.

### 4.2 Module-Gated Dependencies (Do Not Add in `M00-BE-01`)

| Maven Coordinate | BOM-Managed Version | Module Introduced | Purpose |
|---|---|---|---|
| `org.springframework.boot:spring-boot-starter-oauth2-resource-server` / `org.springframework.security:spring-security-oauth2-jose` | `4.1.3` / `7.1.3` (brings `com.nimbusds:nimbus-jose-jwt:10.9.1`) | `M01` | Spring Security supported JWT signing (`HS256`) & verification |
| `org.springframework.ai:spring-ai-bom` | `2.0.3` (GA, directly targets Boot `4.1.3`) | `M11-A` | Spring AI BOM |
| `org.springframework.ai:spring-ai-starter-model-google-genai` | `2.0.3` (managed by `spring-ai-bom:2.0.3`) | `M11-A` | Google Gemini GenAI integration (backend only) |

---

## 5. Database & Migration Technology

- **Database Engine:** MySQL Community Server `8.0.45` (`localhost:3306`, schema `navipath_ai`).
- **JDBC Driver:** `com.mysql:mysql-connector-j:26.10.0` (managed by Spring Boot `4.1.3` BOM; Oracle maintains backward compatibility for MySQL 8.0+).
- **Migration Engine:** `org.flywaydb:flyway-core:12.4.0` + `org.flywaydb:flyway-mysql:12.4.0`. Flyway 12 supports MySQL 8.0 Community Edition (`flyway-mysql` is mandatory).
- **Migration Path:** `backend/src/main/resources/db/migration/` (`V1__...`, `V2__...`), exclusively owned by Database Engineering (`ADR-018`, `DEC-007`). Zero duplicate migration directories.
- **Schema Validation:** Hibernate `7.4.15.Final` configured with `ddl-auto: validate` (`ADR-019`).
- **Isolated Testing Database:** `navipath_ai_test` with dedicated user `navipath_test` (`ADR-023`).

---

## 6. AI Dependency Compatibility (`DEC-005`, `DEC-009`)

Direct inspection of `spring-ai-starter-model-google-genai:2.0.3.pom` on Maven Central confirmed that it explicitly declares `org.springframework.boot:spring-boot-starter:4.1.3` as its base starter. This provides **100% binary and compile-time compatibility** between Spring Boot 4.1.3 and Spring AI 2.0.3.

- **M11 Readiness Rule:** Exact Gemini model identifier (`GEMINI_MODEL`), API key validity (`GEMINI_API_KEY`), and request quota remain **unverified** until the `M11-A` readiness gate. Spring AI dependencies are NOT installed in `M00-BE-01`.

---

## 7. Spring Boot Lifecycle & Version Governance (`ADR-003`, `DEC-009`)

Official release and lifecycle data verified directly from `https://api.spring.io/projects/spring-boot/generations` on **2026-11-29**:

| Spring Boot Generation | Latest GA Release | Initial Release Date | OSS Support End Date | Commercial Support End Date | Status as of `2026-11-29` |
|---|---|---|---|---|---|
| **`3.5.x`** | `3.5.16` | `2025-05-31` | `2026-06-30` | `2032-06-30` | **SUPERSEDED** (OSS Support Ended) |
| **`4.1.x`** | **`4.1.3`** | **`2026-06-30`** | **`2027-07-31`** | **`2028-07-31`** | **APPROVED BASELINE** (`DEC-009`) |
| `4.2.x` | `4.2.0` | `2026-11-30` | `2027-12-31` | `2028-12-31` | Active GA alternative |

### Resolution of `ADR-003`:
The Project Owner has ratified **Option B (`Spring Boot 4.1.3` + `Spring AI 2.0.3`)** under `DEC-009`, securing active open-source security maintenance through July 31, 2027. Spring Boot 3.5.16 is marked `SUPERSEDED`.

---

## 8. Windows Development Environment

- **Operating System:** Windows 11.
- **Session Injection (Required Per Shell Session):**
  ```powershell
  $env:JAVA_HOME = 'D:\\DevelopmentTools\\Java\\jdk-21'
  $env:Path = "$env:JAVA_HOME\\bin;D:\\DevelopmentTools\\Node\\node-v24.14.1;$env:Path"
  $env:MAVEN_USER_HOME = 'D:\\DevelopmentCaches\\NaviPath-AI\\maven-wrapper'
  $env:npm_config_cache = 'D:\\DevelopmentCaches\\NaviPath-AI\\npm'
  $env:PLAYWRIGHT_BROWSERS_PATH = 'D:\\DevelopmentCaches\\NaviPath-AI\\playwright'
  ```
- **Backend Build Command (inside `backend/` after `M00-BE-01`):**
  ```powershell
  .\\mvnw.cmd "-Dmaven.repo.local=D:\\DevelopmentCaches\\NaviPath-AI\\maven" clean verify
  ```
- **Frontend Build Commands (inside `frontend/` after `M00-FE-01`):**
  ```powershell
  npm.cmd --version
  npm.cmd ci
  npm.cmd run build
  ```

---

## 9. Cache Configuration

All project caches exist under `D:\DevelopmentCaches\NaviPath-AI\`:

| Cache Directory | Purpose | Configuration Binding |
|---|---|---|
| `D:\DevelopmentCaches\NaviPath-AI\maven` | Local Maven repository | `-Dmaven.repo.local=D:\DevelopmentCaches\NaviPath-AI\maven` |
| `D:\DevelopmentCaches\NaviPath-AI\maven-wrapper` | Downloaded Maven wrapper distribution | `$env:MAVEN_USER_HOME` |
| `D:\DevelopmentCaches\NaviPath-AI\npm` | npm package cache | `$env:npm_config_cache` |
| `D:\DevelopmentCaches\NaviPath-AI\playwright` | Playwright browser binaries | `$env:PLAYWRIGHT_BROWSERS_PATH` |

---

## 10. Environment-Variable Contract

Standardized environment contract (`ADR-024`):

| Variable | Owner | Purpose & Format | Secret? |
|---|---|---|---|
| `DB_URL` | Backend | Runtime MySQL JDBC URL (`jdbc:mysql://localhost:3306/navipath_ai?...`) | No |
| `DB_USERNAME` | Backend | Runtime MySQL username (`navipath_app`) | No |
| `DB_PASSWORD` | Backend | Runtime MySQL password (no default) | **Yes** |
| `TEST_DB_URL` | Backend | Isolated test JDBC URL (`jdbc:mysql://localhost:3306/navipath_ai_test?...`) | No |
| `TEST_DB_USERNAME` | Backend | Restricted test DB user (`navipath_test`) | No |
| `TEST_DB_PASSWORD` | Backend | Restricted test DB password (no default) | **Yes** |
| `JWT_SECRET` | Backend | HS256 signing key (`>= 256 bits` / >=32-byte entropy, no default) | **Yes** |
| `JWT_ISSUER` | Backend | Expected JWT `iss` claim (`navipath-ai`) | No |
| `JWT_AUDIENCE` | Backend | Expected JWT `aud` claim (`navipath-ai-spa`) | No |
| `JWT_ACCESS_TTL` | Backend | ISO-8601 duration (`PT15M` = 15 minutes) | No |
| `REFRESH_TOKEN_TTL` | Backend | ISO-8601 duration (`P7D` = 7 days) | No |
| `CORS_ALLOWED_ORIGINS` | Backend | Comma-separated explicit origins (`http://localhost:5174` in dev) | No |
| `GEMINI_API_KEY` | Backend (`M11`) | Google Gemini API credential (unused/disabled until M11) | **Yes** |
| `GEMINI_MODEL` | Backend (`M11`) | Approved Gemini model identifier | No |
| `AI_ENABLED` | Backend | Boolean (`false` until `M11-A` / `true` when AI enabled) | No |
| `SERVER_PORT` | Backend | HTTP port (`9091`) | No |
| `VITE_API_BASE_URL` | Frontend | Public API base URL (empty or `/api/v1` with Vite proxy) | No (**Never store secrets in `VITE_*`**) |

---

## 11. Port Allocation (`DEC-003`)

| Service | Host & Port | Protocol (Dev) | Protocol (Prod) |
|---|---|---|---|
| MySQL Community Server `8.0.45` | `localhost:3306` | TCP / JDBC | Private/TLS DB network |
| Spring Boot Backend API | `localhost:9091` | HTTP (`/api/v1`) | Behind HTTPS reverse proxy (`ADR-030`) |
| React + Vite Frontend SPA | `localhost:5174` | HTTP (proxies `/api` → `9091`) | Static assets over HTTPS same-origin |

---

## 12. Resource Capacity Warning

- Local inspection on `2026-11-29` observed `2.20 GB` free RAM (`15.65 GB` total), `16.19 GB` free on `C:`, and `107.68 GB` free on `D:`.
- Reverify free RAM before heavy compilations/builds.
- Execute Maven, Vite, and Playwright builds **sequentially** to prevent out-of-memory errors.
