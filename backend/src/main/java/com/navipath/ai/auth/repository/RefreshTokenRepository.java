package com.navipath.ai.auth.repository;

import com.navipath.ai.auth.entity.RefreshToken;
import com.navipath.ai.auth.entity.RevocationReason;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    List<RefreshToken> findByUserId(Long userId);

    @Modifying
    @Query("UPDATE RefreshToken r SET r.revokedAt = :revokedAt, r.revocationReason = :reason " +
           "WHERE r.tokenFamilyId = :tokenFamilyId AND r.revokedAt IS NULL")
    int revokeFamily(@Param("tokenFamilyId") String tokenFamilyId,
                     @Param("revokedAt") Instant revokedAt,
                     @Param("reason") RevocationReason reason);

    @Modifying
    @Query("UPDATE RefreshToken r SET r.revokedAt = :revokedAt, r.revocationReason = :reason " +
           "WHERE r.userId = :userId AND r.revokedAt IS NULL")
    int revokeAllForUser(@Param("userId") Long userId,
                         @Param("revokedAt") Instant revokedAt,
                         @Param("reason") RevocationReason reason);
}
