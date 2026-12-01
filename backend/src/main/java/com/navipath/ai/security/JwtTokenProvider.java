package com.navipath.ai.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;

@Component
public class JwtTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);
    private static final int MIN_HS256_SECRET_BYTES = 32;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.issuer:navipath-ai}")
    private String jwtIssuer;

    @Value("${jwt.audience:navipath-ai-spa}")
    private String jwtAudience;

    @Value("${jwt.access-ttl:PT15M}")
    private String accessTtlStr;

    public JwtTokenProvider() {
    }

    public JwtTokenProvider(String jwtSecret, String jwtIssuer, String jwtAudience, String accessTtlStr) {
        this.jwtSecret = jwtSecret;
        this.jwtIssuer = jwtIssuer;
        this.jwtAudience = jwtAudience;
        this.accessTtlStr = accessTtlStr;
        validateSecretEntropy();
    }

    @PostConstruct
    public void validateSecretEntropy() {
        if (jwtSecret == null || jwtSecret.getBytes(StandardCharsets.UTF_8).length < MIN_HS256_SECRET_BYTES) {
            throw new IllegalStateException("JWT_SECRET must be configured with at least 32 UTF-8 bytes (256 bits) per ADR-010.");
        }
    }

    public String generateAccessToken(Long userId, String email, String fullName) {
        try {
            Duration accessTtl = Duration.parse(accessTtlStr);
            Instant now = Instant.now();
            Instant expiry = now.plus(accessTtl);

            JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                    .subject(String.valueOf(userId))
                    .issuer(jwtIssuer)
                    .audience(jwtAudience)
                    .issueTime(Date.from(now))
                    .expirationTime(Date.from(expiry))
                    .claim("email", email)
                    .claim("fullName", fullName)
                    .build();

            JWSSigner signer = new MACSigner(getSecretBytes());
            SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claimsSet);
            signedJWT.sign(signer);

            return signedJWT.serialize();
        } catch (Exception e) {
            log.error("Failed to sign JWT access token for userId: {}", userId, e);
            throw new RuntimeException("Could not generate access token", e);
        }
    }

    public boolean validateToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            if (!JWSAlgorithm.HS256.equals(signedJWT.getHeader().getAlgorithm())) {
                log.warn("Rejected JWT with unexpected algorithm: {}", signedJWT.getHeader().getAlgorithm());
                return false;
            }
            JWSVerifier verifier = new MACVerifier(getSecretBytes());

            if (!signedJWT.verify(verifier)) {
                log.warn("JWT token signature validation failed");
                return false;
            }

            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            if (claims.getSubject() == null || claims.getSubject().isBlank()) {
                log.warn("JWT token missing subject claim");
                return false;
            }
            if (claims.getIssueTime() == null) {
                log.warn("JWT token missing issued-at claim");
                return false;
            }
            Date expirationTime = claims.getExpirationTime();
            if (expirationTime == null || expirationTime.before(new Date())) {
                log.warn("JWT token has expired");
                return false;
            }
            if (!jwtIssuer.equals(claims.getIssuer())) {
                log.warn("JWT issuer mismatch");
                return false;
            }
            List<String> audiences = claims.getAudience();
            if (audiences == null || !audiences.contains(jwtAudience)) {
                log.warn("JWT audience mismatch");
                return false;
            }

            return true;
        } catch (Exception e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    public Long getUserIdFromToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            return Long.parseLong(signedJWT.getJWTClaimsSet().getSubject());
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot extract userId from JWT token", e);
        }
    }

    public String getEmailFromToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            return (String) signedJWT.getJWTClaimsSet().getClaim("email");
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot extract email from JWT token", e);
        }
    }

    public String getFullNameFromToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            Object name = signedJWT.getJWTClaimsSet().getClaim("fullName");
            return name != null ? name.toString() : "";
        } catch (Exception e) {
            return "";
        }
    }

    private byte[] getSecretBytes() {
        byte[] bytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < MIN_HS256_SECRET_BYTES) {
            throw new IllegalStateException("JWT_SECRET entropy below 256 bits.");
        }
        return bytes;
    }
}
