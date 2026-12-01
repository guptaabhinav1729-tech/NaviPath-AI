package com.navipath.ai.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Enforces ADR-023: automated test runs must target navipath_ai_test and reject navipath_ai.
 */
@Component
@Profile("test")
public class TestDatabaseSafetyGuard {

    private final String datasourceUrl;

    public TestDatabaseSafetyGuard(@Value("${spring.datasource.url:}") String datasourceUrl) {
        this.datasourceUrl = datasourceUrl;
    }

    @PostConstruct
    public void verifyIsolatedTestDatabase() {
        validateTestJdbcUrl(datasourceUrl);
    }

    public static void validateTestJdbcUrl(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalStateException("Test profile requires TEST_DB_URL targeting navipath_ai_test.");
        }
        String normalized = url.toLowerCase(Locale.ROOT);
        if (normalized.contains(":h2:")) {
            throw new IllegalStateException("H2 is disallowed for database tests per ADR-023; configure navipath_ai_test.");
        }
        String pathPart = normalized.split("\\?")[0];
        if (!pathPart.endsWith("/navipath_ai_test")) {
            throw new IllegalStateException("Test datasource must strictly target /navipath_ai_test, rejected URL: " + pathPart);
        }
    }
}
