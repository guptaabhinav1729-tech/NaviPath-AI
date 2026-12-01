package com.navipath.ai.auth.service;

import com.navipath.ai.auth.dto.*;
import com.navipath.ai.auth.entity.AccountStatus;
import com.navipath.ai.auth.entity.JourneyType;
import com.navipath.ai.auth.entity.RefreshToken;
import com.navipath.ai.auth.entity.RevocationReason;
import com.navipath.ai.auth.entity.User;
import com.navipath.ai.auth.repository.RefreshTokenRepository;
import com.navipath.ai.auth.repository.UserRepository;
import com.navipath.ai.common.exception.BadRequestException;
import com.navipath.ai.common.exception.ConflictException;
import com.navipath.ai.common.exception.ResourceNotFoundException;
import com.navipath.ai.common.exception.UnauthorizedException;
import com.navipath.ai.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${jwt.refresh-ttl:P7D}")
    private String refreshTtlStr = "P7D";

    public AuthService(UserRepository userRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public static class AuthResult {
        private final AuthResponse authResponse;
        private final String rawRefreshToken;

        public AuthResult(AuthResponse authResponse, String rawRefreshToken) {
            this.authResponse = authResponse;
            this.rawRefreshToken = rawRefreshToken;
        }

        public AuthResponse getAuthResponse() {
            return authResponse;
        }

        public String getRawRefreshToken() {
            return rawRefreshToken;
        }
    }

    @Transactional
    public AuthResult register(RegisterRequest req) {
        String normalizedEmail = req.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ConflictException("An account with email " + normalizedEmail + " already exists.");
        }
        if (Boolean.FALSE.equals(req.getPrivacyConsentAccepted())) {
            throw new BadRequestException("Privacy notice acknowledgment is required.");
        }

        JourneyType journey = parseJourneyOrThrow(req.getEntryJourney(), JourneyType.DISCOVER);
        boolean consentAccepted = Boolean.TRUE.equals(req.getPrivacyConsentAccepted());

        User user = new User(
                normalizedEmail,
                passwordEncoder.encode(req.getPassword()),
                req.getFullName().trim(),
                journey,
                consentAccepted
        );
        user.setLastLoginAt(Instant.now());
        user = userRepository.save(user);

        String accessToken = jwtTokenProvider.generateAccessToken(
                user.getId(),
                user.getEmail(),
                user.getFullName()
        );

        String rawRefreshToken = createRefreshTokenFamily(user.getId());
        return new AuthResult(new AuthResponse(accessToken, UserDto.fromEntity(user)), rawRefreshToken);
    }

    @Transactional
    public AuthResult login(LoginRequest req) {
        String normalizedEmail = req.getEmail().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password."));

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new UnauthorizedException("Account is not active.");
        }
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password.");
        }

        user.setLastLoginAt(Instant.now());
        user = userRepository.save(user);

        String accessToken = jwtTokenProvider.generateAccessToken(
                user.getId(),
                user.getEmail(),
                user.getFullName()
        );

        String rawRefreshToken = createRefreshTokenFamily(user.getId());
        return new AuthResult(new AuthResponse(accessToken, UserDto.fromEntity(user)), rawRefreshToken);
    }

    @Transactional(noRollbackFor = UnauthorizedException.class)
    public AuthResult refresh(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new UnauthorizedException("Refresh token is required.");
        }

        Instant now = Instant.now();
        String tokenHash = hashToken(rawRefreshToken);
        RefreshToken token = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new UnauthorizedException("Invalid or unrecognized refresh token."));

        if (token.isRevoked() || token.isRotated()) {
            // Compromise / reuse detected: persist family revocation before returning 401
            log.warn("Refresh token reuse detected for tokenFamilyId={}. Revoking family.", token.getTokenFamilyId());
            refreshTokenRepository.revokeFamily(token.getTokenFamilyId(), now, RevocationReason.REUSE_DETECTED);
            throw new UnauthorizedException("Refresh token reuse detected. Session terminated for security.");
        }

        if (token.getExpiresAt().isBefore(now)) {
            token.setRevokedAt(now);
            token.setRevocationReason(RevocationReason.EXPIRED);
            refreshTokenRepository.save(token);
            throw new UnauthorizedException("Refresh token has expired.");
        }

        User user = userRepository.findById(token.getUserId())
                .orElseThrow(() -> new UnauthorizedException("User associated with token not found."));
        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            refreshTokenRepository.revokeFamily(token.getTokenFamilyId(), now, RevocationReason.ACCOUNT_DELETED);
            throw new UnauthorizedException("Account is not active.");
        }

        // Mark presented token as rotated atomically within transaction
        token.setRotatedAt(now);
        refreshTokenRepository.save(token);

        String newRawToken = generateOpaqueRefreshToken();
        String newHash = hashToken(newRawToken);
        Duration refreshTtl = Duration.parse(refreshTtlStr);

        RefreshToken rotatedToken = new RefreshToken(
                user.getId(),
                token.getTokenFamilyId(),
                newHash,
                now,
                now.plus(refreshTtl)
        );
        refreshTokenRepository.save(rotatedToken);

        String newAccessToken = jwtTokenProvider.generateAccessToken(
                user.getId(),
                user.getEmail(),
                user.getFullName()
        );

        return new AuthResult(new AuthResponse(newAccessToken, UserDto.fromEntity(user)), newRawToken);
    }

    @Transactional
    public void logout(String rawRefreshToken, Long userId) {
        Instant now = Instant.now();
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            String tokenHash = hashToken(rawRefreshToken);
            refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token ->
                    refreshTokenRepository.revokeFamily(token.getTokenFamilyId(), now, RevocationReason.LOGOUT)
            );
        } else if (userId != null) {
            refreshTokenRepository.revokeAllForUser(userId, now, RevocationReason.LOGOUT);
        }
    }

    @Transactional(readOnly = true)
    public UserDto getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new UnauthorizedException("Account is not active.");
        }
        return UserDto.fromEntity(user);
    }

    private JourneyType parseJourneyOrThrow(String raw, JourneyType fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return JourneyType.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Unsupported entry journey: " + raw + ". Expected DISCOVER, SWITCH, or ADVANCE.");
        }
    }

    private String createRefreshTokenFamily(Long userId) {
        Instant now = Instant.now();
        String rawToken = generateOpaqueRefreshToken();
        String tokenFamilyId = UUID.randomUUID().toString();
        String hash = hashToken(rawToken);
        Duration refreshTtl = Duration.parse(refreshTtlStr);

        RefreshToken token = new RefreshToken(
                userId,
                tokenFamilyId,
                hash,
                now,
                now.plus(refreshTtl)
        );
        refreshTokenRepository.save(token);
        return rawToken;
    }

    private String generateOpaqueRefreshToken() {
        byte[] randomBytes = new byte[48];
        SECURE_RANDOM.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}
