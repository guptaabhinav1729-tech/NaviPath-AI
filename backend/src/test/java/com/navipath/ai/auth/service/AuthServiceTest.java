package com.navipath.ai.auth.service;

import com.navipath.ai.auth.dto.RegisterRequest;
import com.navipath.ai.auth.entity.*;
import com.navipath.ai.auth.repository.RefreshTokenRepository;
import com.navipath.ai.auth.repository.UserRepository;
import com.navipath.ai.common.exception.UnauthorizedException;
import com.navipath.ai.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private JwtTokenProvider jwtTokenProvider;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider(
                "unit-test-only-256-bit-signing-secret-value-0123456789",
                "navipath-ai",
                "navipath-ai-spa",
                "PT15M"
        );
        authService = new AuthService(userRepository, refreshTokenRepository, passwordEncoder, jwtTokenProvider);
    }

    @Test
    void registerNormalizesEmailAndPersistsConsentAndTokenFamily() {
        RegisterRequest req = new RegisterRequest("User@Example.Test ", "StrongPass!1", "Alex Test", "SWITCH");
        req.setPrivacyConsentAccepted(Boolean.TRUE);

        when(userRepository.existsByEmail("user@example.test")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(101L);
            return u;
        });
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        AuthService.AuthResult result = authService.register(req);

        assertThat(result.getAuthResponse().getUser().getEmail()).isEqualTo("user@example.test");
        assertThat(result.getAuthResponse().getUser().getActiveJourney()).isEqualTo("SWITCH");
        assertThat(result.getAuthResponse().getUser().getPrivacyConsentAccepted()).isTrue();
        assertThat(result.getRawRefreshToken()).isNotBlank();

        ArgumentCaptor<RefreshToken> tokenCaptor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(tokenCaptor.capture());
        assertThat(tokenCaptor.getValue().getTokenFamilyId()).hasSize(36);
        assertThat(tokenCaptor.getValue().getTokenHash()).hasSize(64);
    }

    @Test
    void refreshReuseTriggersFamilyRevocation() throws Exception {
        String rawToken = "reused-opaque-refresh-token";
        String hash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(rawToken.getBytes(StandardCharsets.UTF_8)));

        RefreshToken rotated = new RefreshToken(7L, "11111111-1111-1111-1111-111111111111", hash,
                Instant.now().minusSeconds(600), Instant.now().plusSeconds(3600));
        rotated.setRotatedAt(Instant.now().minusSeconds(60));

        when(refreshTokenRepository.findByTokenHash(hash)).thenReturn(Optional.of(rotated));

        assertThatThrownBy(() -> authService.refresh(rawToken))
                .isInstanceOf(UnauthorizedException.class);

        verify(refreshTokenRepository).revokeFamily(
                eq("11111111-1111-1111-1111-111111111111"),
                any(Instant.class),
                eq(RevocationReason.REUSE_DETECTED)
        );
    }
}
