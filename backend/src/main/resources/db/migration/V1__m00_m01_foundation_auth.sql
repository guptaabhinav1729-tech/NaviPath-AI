-- =============================================================================
-- NaviPath AI — Flyway Migration V1
-- Modules: M00 (Foundation) & M01 (Authentication & Session Management)
-- Engine: MySQL 8.0.45 InnoDB | Charset: utf8mb4 | Collation: utf8mb4_0900_ai_ci
-- =============================================================================

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    active_journey VARCHAR(24) NULL,
    account_status VARCHAR(24) NOT NULL DEFAULT 'ACTIVE',
    privacy_consent_accepted TINYINT(1) NOT NULL DEFAULT 0,
    privacy_consent_at DATETIME(6) NULL,
    last_login_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT chk_users_active_journey CHECK (
        active_journey IS NULL OR active_journey IN ('DISCOVER', 'SWITCH', 'ADVANCE')
    ),
    CONSTRAINT chk_users_account_status CHECK (
        account_status IN ('ACTIVE', 'DELETION_REQUESTED', 'DELETED')
    ),
    CONSTRAINT chk_users_privacy_consent CHECK (
        privacy_consent_accepted IN (0, 1)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE refresh_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token_family_id VARCHAR(36) NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    issued_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    expires_at DATETIME(6) NOT NULL,
    rotated_at DATETIME(6) NULL,
    revoked_at DATETIME(6) NULL,
    revocation_reason VARCHAR(40) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_refresh_tokens PRIMARY KEY (id),
    CONSTRAINT uk_refresh_tokens_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_refresh_tokens_family_len CHECK (
        CHAR_LENGTH(token_family_id) = 36
    ),
    CONSTRAINT chk_refresh_tokens_hash_len CHECK (
        CHAR_LENGTH(token_hash) = 64
    ),
    CONSTRAINT chk_refresh_tokens_revocation_reason CHECK (
        revocation_reason IS NULL OR revocation_reason IN (
            'LOGOUT', 'ROTATED', 'REUSE_DETECTED', 'EXPIRED', 'PASSWORD_CHANGE', 'ACCOUNT_DELETED'
        )
    ),
    INDEX idx_refresh_tokens_user_family (user_id, token_family_id),
    INDEX idx_refresh_tokens_expires_at (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
