package com.navipath.ai.common;

import com.navipath.ai.auth.controller.AuthController;
import com.navipath.ai.auth.dto.*;
import com.navipath.ai.auth.service.AuthService;
import com.navipath.ai.career.controller.CareerController;
import com.navipath.ai.career.service.CareerService;
import com.navipath.ai.common.api.RequestIdFilter;
import com.navipath.ai.common.exception.BadRequestException;
import com.navipath.ai.common.exception.ConflictException;
import com.navipath.ai.common.exception.GlobalExceptionHandler;
import com.navipath.ai.config.JacksonConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.security.web.csrf.DefaultCsrfToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ControllerContractMockMvcTest {

    private AuthService authService;
    private CareerService careerService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        authService = Mockito.mock(AuthService.class);
        careerService = Mockito.mock(CareerService.class);

        JsonMapper.Builder builder = JsonMapper.builder();
        new JacksonConfig().jsonMapperBuilderCustomizer().customize(builder);
        JsonMapper mapper = builder.build();

        mockMvc = MockMvcBuilders.standaloneSetup(
                        new AuthController(authService),
                        new CareerController(careerService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new JacksonJsonHttpMessageConverter(mapper))
                .addFilters(new RequestIdFilter())
                .build();
    }

    @Test
    void registerSerializesBigIntIdAsDecimalStringAndSetsHttpOnlyRefreshCookie() throws Exception {
        UserDto user = new UserDto(9007199254740993L, "alex@example.test", "Alex Test", "DISCOVER",
                "ACTIVE", true, Instant.parse("2026-11-30T05:30:00Z"));
        AuthResponse authResp = new AuthResponse("jwt-token", user);
        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(new AuthService.AuthResult(authResp, "opaque-refresh-token"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "alex@example.test",
                                  "password": "Password!123",
                                  "fullName": "Alex Test",
                                  "preferredJourney": "DISCOVER",
                                  "privacyConsentAccepted": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Set-Cookie", allOf(
                        containsString("NAVIPATH_REFRESH=opaque-refresh-token"),
                        containsString("HttpOnly"),
                        containsString("SameSite=Lax"),
                        containsString("Path=/api/v1/auth")
                )))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.requestId", startsWith("req-")))
                .andExpect(jsonPath("$.data.user.id").value("9007199254740993"));
    }

    @Test
    void returnsUnwrappedRfc9457ProblemDetailsOnValidationAndConflictErrors() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "not-an-email",
                                  "password": "short",
                                  "fullName": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType("application/problem+json"))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.success").doesNotExist())
                .andExpect(jsonPath("$.errors", not(empty())));

        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new ConflictException("Duplicate email"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "dup@example.test",
                                  "password": "Password!123",
                                  "fullName": "Dup User"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(content().contentType("application/problem+json"))
                .andExpect(jsonPath("$.code").value("CONFLICT"));
    }

    @Test
    void csrfBootstrapEchoesHeaderAndCompareValidatesCount() throws Exception {
        mockMvc.perform(get("/api/v1/auth/csrf")
                        .requestAttr("org.springframework.security.web.csrf.CsrfToken",
                                new DefaultCsrfToken("X-XSRF-TOKEN", "NAVIPATH_XSRF", "xsrf-sample-123")))
                .andExpect(status().isOk())
                .andExpect(header().string("X-XSRF-TOKEN", "xsrf-sample-123"))
                .andExpect(jsonPath("$.data.csrfToken").value("xsrf-sample-123"));

        when(careerService.compareRoles(List.of(1L)))
                .thenThrow(new BadRequestException("Career comparison supports between 2 and 3 distinct role IDs."));

        mockMvc.perform(get("/api/v1/career/compare").param("roleIds", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType("application/problem+json"))
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }
}
