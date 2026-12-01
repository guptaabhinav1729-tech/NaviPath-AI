package com.navipath.ai.integration;

import com.navipath.ai.auth.entity.RevocationReason;
import com.navipath.ai.auth.repository.RefreshTokenRepository;
import com.navipath.ai.auth.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "ai.gemini.enabled=false",
        "spring.ai.google.genai.api-key="
})
@EnabledIfEnvironmentVariable(
        named = "TEST_DB_PASSWORD",
        matches = ".+",
        disabledReason = "Requires live isolated MySQL navipath_ai_test credentials and schema (ADR-023)"
)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class NaviPathIntegrationTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    private MockMvc mockMvc;
    private Long createdUserId;

    @BeforeAll
    void setUpMockMvc() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @AfterAll
    void cleanupTestUserData() {
        if (createdUserId == null) {
            return;
        }
        jdbcTemplate.update("DELETE FROM career_passport_entries WHERE user_id = ?", createdUserId);
        jdbcTemplate.update("""
                DELETE mcr FROM milestone_completion_records mcr
                JOIN roadmap_milestones rm ON rm.id = mcr.milestone_id
                JOIN roadmap_phases rp ON rp.id = rm.phase_id
                JOIN roadmaps r ON r.id = rp.roadmap_id
                JOIN career_goals cg ON cg.id = r.career_goal_id
                WHERE cg.user_id = ?
                """, createdUserId);
        jdbcTemplate.update("""
                DELETE rm FROM roadmap_milestones rm
                JOIN roadmap_phases rp ON rp.id = rm.phase_id
                JOIN roadmaps r ON r.id = rp.roadmap_id
                JOIN career_goals cg ON cg.id = r.career_goal_id
                WHERE cg.user_id = ?
                """, createdUserId);
        jdbcTemplate.update("""
                DELETE rp FROM roadmap_phases rp
                JOIN roadmaps r ON r.id = rp.roadmap_id
                JOIN career_goals cg ON cg.id = r.career_goal_id
                WHERE cg.user_id = ?
                """, createdUserId);
        jdbcTemplate.update("""
                DELETE r FROM roadmaps r
                JOIN career_goals cg ON cg.id = r.career_goal_id
                WHERE cg.user_id = ?
                """, createdUserId);
        jdbcTemplate.update("DELETE FROM career_goals WHERE user_id = ?", createdUserId);
        jdbcTemplate.update("DELETE FROM user_resource_bookmarks WHERE user_id = ?", createdUserId);
        jdbcTemplate.update("DELETE FROM assessment_results WHERE user_id = ?", createdUserId);
        jdbcTemplate.update("""
                DELETE ads FROM assessment_dimension_scores ads
                JOIN assessment_attempts aa ON aa.id = ads.attempt_id
                WHERE aa.user_id = ?
                """, createdUserId);
        jdbcTemplate.update("""
                DELETE ar FROM assessment_responses ar
                JOIN assessment_attempts aa ON aa.id = ar.attempt_id
                WHERE aa.user_id = ?
                """, createdUserId);
        jdbcTemplate.update("DELETE FROM assessment_attempts WHERE user_id = ?", createdUserId);
        jdbcTemplate.update("DELETE FROM user_skills WHERE user_id = ?", createdUserId);
        jdbcTemplate.update("DELETE FROM user_educations WHERE user_id = ?", createdUserId);
        jdbcTemplate.update("DELETE FROM user_experiences WHERE user_id = ?", createdUserId);
        jdbcTemplate.update("DELETE FROM user_profiles WHERE user_id = ?", createdUserId);
        jdbcTemplate.update("DELETE FROM refresh_tokens WHERE user_id = ?", createdUserId);
        jdbcTemplate.update("DELETE FROM users WHERE id = ?", createdUserId);
    }

    @Test
    void fullEndToEndAuthPersistenceApiAndAiFallbackFlowOnMySqlTestDb() throws Exception {
        // 1. Minimal Actuator health check
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components").doesNotExist())
                .andExpect(jsonPath("$.details").doesNotExist());

        // 2. Unauthenticated protected route returns RFC 9457 Problem Details
        mockMvc.perform(get("/api/v1/profile"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(401));

        // 3. CSRF token retrieval + registration persisting user & refresh token
        MvcResult csrfResult = mockMvc.perform(get("/api/v1/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("NAVIPATH_XSRF"))
                .andReturn();
        Cookie xsrfCookie = csrfResult.getResponse().getCookie("NAVIPATH_XSRF");
        String xsrfToken = jsonMapper.readTree(csrfResult.getResponse().getContentAsString())
                .path("data").path("csrfToken").asString();
        assertThat(xsrfToken).isNotBlank();

        String email = "it_" + UUID.randomUUID().toString().substring(0, 10) + "@example.com";
        String password = "StrongPass!2026";
        String registerPayload = jsonMapper.writeValueAsString(Map.of(
                "email", email,
                "password", password,
                "fullName", "Integration Tester",
                "entryJourney", "SWITCH",
                "privacyConsentAccepted", true
        ));

        MvcResult regResult = mockMvc.perform(post("/api/v1/auth/register")
                        .cookie(xsrfCookie)
                        .header("X-XSRF-TOKEN", xsrfToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerPayload))
                .andExpect(status().isCreated())
                .andExpect(cookie().exists("NAVIPATH_REFRESH"))
                .andExpect(cookie().httpOnly("NAVIPATH_REFRESH", true))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.user.id").isString())
                .andReturn();

        JsonNode regJson = jsonMapper.readTree(regResult.getResponse().getContentAsString());
        createdUserId = Long.parseLong(regJson.path("data").path("user").path("id").asString());
        Cookie firstRefreshCookie = regResult.getResponse().getCookie("NAVIPATH_REFRESH");
        assertThat(userRepository.findById(createdUserId)).isPresent();
        assertThat(refreshTokenRepository.findByUserId(createdUserId)).hasSize(1);

        // 4. Token refresh rotation & replay theft detection
        MvcResult refresh1 = mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(xsrfCookie, firstRefreshCookie)
                        .header("X-XSRF-TOKEN", xsrfToken))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("NAVIPATH_REFRESH"))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andReturn();
        Cookie rotatedRefreshCookie = refresh1.getResponse().getCookie("NAVIPATH_REFRESH");
        assertThat(rotatedRefreshCookie.getValue()).isNotEqualTo(firstRefreshCookie.getValue());

        // Replaying already-rotated token triggers family revocation & persists REUSE_DETECTED
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(xsrfCookie, firstRefreshCookie)
                        .header("X-XSRF-TOKEN", xsrfToken))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"));

        boolean anyReuseDetected = refreshTokenRepository.findByUserId(createdUserId).stream()
                .anyMatch(rt -> rt.getRevocationReason() == RevocationReason.REUSE_DETECTED);
        assertThat(anyReuseDetected).isTrue();

        // New rotated cookie should now also be revoked as part of family revocation
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(xsrfCookie, rotatedRefreshCookie)
                        .header("X-XSRF-TOKEN", xsrfToken))
                .andExpect(status().isUnauthorized());

        // 5. Re-login cleanly to get a fresh active session & Bearer JWT
        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .cookie(xsrfCookie)
                        .header("X-XSRF-TOKEN", xsrfToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        String accessToken = jsonMapper.readTree(loginResult.getResponse().getContentAsString())
                .path("data").path("accessToken").asString();
        Cookie activeRefreshCookie = loginResult.getResponse().getCookie("NAVIPATH_REFRESH");

        // 6. Profile & skills persistence
        String profilePayload = jsonMapper.writeValueAsString(Map.of(
                "journeyType", "SWITCH",
                "currentRoleTitle", "Mechanical Designer",
                "highestEducationLevel", "BACHELORS",
                "weeklyHoursAvailable", 12,
                "learningBudgetTier", "FREE_ONLY",
                "onboardingCompleted", true
        ));
        mockMvc.perform(put("/api/v1/profile")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profilePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.currentRoleTitle").value("Mechanical Designer"));

        String skillsPayload = jsonMapper.writeValueAsString(Map.of(
                "skills", List.of(
                        Map.of("skillName", "Python Programming", "proficiencyLevel", 4, "yearsExperience", 2.0, "evidenceSource", "SELF_REPORTED"),
                        Map.of("skillName", "SQL & Relational Databases", "proficiencyLevel", 3, "yearsExperience", 1.5, "evidenceSource", "PROJECT_DEMONSTRATION")
                )
        ));
        mockMvc.perform(put("/api/v1/profile/skills")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(skillsPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));

        // 7. Assessment questions (60) + submit + latest
        MvcResult questionsRes = mockMvc.perform(get("/api/v1/assessment/questions"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode qArray = jsonMapper.readTree(questionsRes.getResponse().getContentAsString()).path("data");
        assertThat(qArray.size()).isEqualTo(60);

        List<Map<String, Object>> answers = new ArrayList<>();
        for (int i = 0; i < qArray.size(); i++) {
            JsonNode q = qArray.get(i);
            String dim = q.path("dimension").asString();
            int rating = "I".equals(dim) ? 5 : ("C".equals(dim) ? 4 : 3);
            answers.add(Map.of("questionId", Long.parseLong(q.path("id").asString()), "rating", rating));
        }

        mockMvc.perform(post("/api/v1/assessment/submit")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(Map.of("responses", answers))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.hollandCode").isNotEmpty());

        // 8. Career sectors, roles, deterministic matching, transition analysis
        mockMvc.perform(get("/api/v1/career/sectors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(9));

        MvcResult rolesRes = mockMvc.perform(get("/api/v1/career/roles"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode rolesArray = jsonMapper.readTree(rolesRes.getResponse().getContentAsString()).path("data");
        assertThat(rolesArray.size()).isGreaterThanOrEqualTo(17);
        long firstRoleId = Long.parseLong(rolesArray.get(0).path("id").asString());
        long secondRoleId = Long.parseLong(rolesArray.get(1).path("id").asString());

        mockMvc.perform(get("/api/v1/career/match")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].roleTitle").isNotEmpty());

        mockMvc.perform(get("/api/v1/transition/analysis")
                        .param("targetRoleId", String.valueOf(secondRoleId))
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.targetRoleId").value(String.valueOf(secondRoleId)));

        // 9. Career goal activation & switching (UK_career_goals_single_active in MySQL)
        mockMvc.perform(post("/api/v1/goal")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(Map.of("targetRoleId", firstRoleId, "targetTimelineMonths", 6, "notes", "First goal"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.goalStatus").value("ACTIVE"));

        mockMvc.perform(post("/api/v1/goal")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(Map.of("targetRoleId", secondRoleId, "targetTimelineMonths", 9, "notes", "Second goal"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.goalStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.data.targetRoleId").value(String.valueOf(secondRoleId)));

        mockMvc.perform(get("/api/v1/goal/list")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));

        // 10. Learning Hub catalog, bookmark, manual completion preservation
        MvcResult learningRes = mockMvc.perform(get("/api/v1/learning/resources")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode resources = jsonMapper.readTree(learningRes.getResponse().getContentAsString()).path("data");
        assertThat(resources.size()).isGreaterThanOrEqualTo(25);
        long firstResourceId = Long.parseLong(resources.get(0).path("id").asString());

        mockMvc.perform(post("/api/v1/learning/bookmarks")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(Map.of("resourceId", firstResourceId, "notes", "Core study guide"))))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/learning/resources/" + firstResourceId + "/completion")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(Map.of("completionStatus", "MANUALLY_COMPLETED"))))
                .andExpect(status().isOk());

        // 11. Roadmap generation & milestone completion -> Career Passport & Dashboard
        MvcResult roadmapRes = mockMvc.perform(post("/api/v1/roadmap/generate")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(Map.of("targetRoleId", secondRoleId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.milestones").isArray())
                .andReturn();
        JsonNode milestones = jsonMapper.readTree(roadmapRes.getResponse().getContentAsString())
                .path("data").path("milestones");
        assertThat(milestones.size()).isGreaterThanOrEqualTo(1);
        long lastMilestoneId = Long.parseLong(milestones.get(milestones.size() - 1).path("id").asString());

        mockMvc.perform(post("/api/v1/roadmap/milestones/" + lastMilestoneId + "/complete")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(Map.of(
                                "completionEvidenceType", "PROJECT_DEMONSTRATED",
                                "projectArtifactSummary", "Completed portfolio capstone repository",
                                "hoursSpent", 42.5
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.completed").value(true));

        mockMvc.perform(get("/api/v1/progress/passport")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.manualLearningCompletionsCount").value(1))
                .andExpect(jsonPath("$.data.demonstratedProjectCompetenceCount").value(1))
                .andExpect(jsonPath("$.data.selfReportedSkills.length()").value(2))
                .andExpect(jsonPath("$.data.verifiedSkills.length()").value(1));

        mockMvc.perform(get("/api/v1/dashboard/summary")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.bookmarkedResourcesCount").value(1));

        // 12. AI explanation endpoint deterministic fallback path
        mockMvc.perform(post("/api/v1/ai/explain/assessment")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(Map.of("hollandCode", "IRC"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.aiGenerated").value(false))
                .andExpect(jsonPath("$.data.summary").isNotEmpty());

        // 13. Logout revokes session
        mockMvc.perform(post("/api/v1/auth/logout")
                        .cookie(xsrfCookie, activeRefreshCookie)
                        .header("Authorization", "Bearer " + accessToken)
                        .header("X-XSRF-TOKEN", xsrfToken))
                .andExpect(status().isOk());
    }
}
