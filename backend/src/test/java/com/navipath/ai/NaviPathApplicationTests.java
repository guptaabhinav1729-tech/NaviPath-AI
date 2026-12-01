package com.navipath.ai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@EnabledIfEnvironmentVariable(
        named = "TEST_DB_PASSWORD",
        matches = ".+",
        disabledReason = "Requires live isolated MySQL navipath_ai_test credentials and schema (ADR-023)"
)
class NaviPathApplicationTests {

    @Test
    void contextLoads() {
        // Confirms Spring Boot application context, Flyway migrations, and Hibernate ddl-auto: validate initialize cleanly under test profile
    }
}
