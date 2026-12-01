package com.navipath.ai.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenProviderTest {

    private static final String TEST_SECRET = "unit-test-only-256-bit-signing-secret-value-0123456789";

    @Test
    void rejectsWeakSecretUnder256Bits() {
        assertThatThrownBy(() -> new JwtTokenProvider("short-secret", "navipath-ai", "navipath-ai-spa", "PT15M"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void generatesAndValidatesStrictClaims() {
        JwtTokenProvider provider = new JwtTokenProvider(TEST_SECRET, "navipath-ai", "navipath-ai-spa", "PT15M");
        String token = provider.generateAccessToken(42L, "learner@example.test", "Alex Learner");

        assertThat(provider.validateToken(token)).isTrue();
        assertThat(provider.getUserIdFromToken(token)).isEqualTo(42L);
        assertThat(provider.getEmailFromToken(token)).isEqualTo("learner@example.test");
        assertThat(provider.getFullNameFromToken(token)).isEqualTo("Alex Learner");
    }

    @Test
    void rejectsTokenWithWrongAudience() throws Exception {
        JwtTokenProvider provider = new JwtTokenProvider(TEST_SECRET, "navipath-ai", "navipath-ai-spa", "PT15M");
        JWTClaimsSet badAudienceClaims = new JWTClaimsSet.Builder()
                .subject("42")
                .issuer("navipath-ai")
                .audience("wrong-audience")
                .issueTime(Date.from(Instant.now()))
                .expirationTime(Date.from(Instant.now().plusSeconds(300)))
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), badAudienceClaims);
        jwt.sign(new MACSigner(TEST_SECRET.getBytes(StandardCharsets.UTF_8)));

        assertThat(provider.validateToken(jwt.serialize())).isFalse();
    }
}
