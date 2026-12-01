package com.navipath.ai.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TestDatabaseSafetyGuardTest {

    @Test
    void allowsIsolatedNavipathAiTestUrl() {
        assertThatCode(() -> TestDatabaseSafetyGuard.validateTestJdbcUrl(
                "jdbc:mysql://localhost:3306/navipath_ai_test?useUnicode=true&characterEncoding=UTF-8"
        )).doesNotThrowAnyException();
    }

    @Test
    void rejectsPrimaryNavipathAiDatabase() {
        assertThatThrownBy(() -> TestDatabaseSafetyGuard.validateTestJdbcUrl(
                "jdbc:mysql://localhost:3306/navipath_ai?useUnicode=true"
        )).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rejectsH2DatabasePerAdr023() {
        assertThatThrownBy(() -> TestDatabaseSafetyGuard.validateTestJdbcUrl(
                "jdbc:h2:mem:navipath_test;MODE=MySQL"
        )).isInstanceOf(IllegalStateException.class);
    }
}
