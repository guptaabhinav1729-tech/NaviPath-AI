package com.navipath.ai.assessment.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "assessment_dimension_scores")
public class AssessmentDimensionScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "attempt_id", nullable = false)
    private Long attemptId;

    @Enumerated(EnumType.STRING)
    @Column(name = "dimension", nullable = false, length = 1)
    private RiasecDimension dimension;

    @Column(name = "raw_score", nullable = false)
    private Short rawScore;

    @Column(name = "normalized_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal normalizedScore;

    @Column(name = "rank_position", nullable = false)
    private Byte rankPosition;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public AssessmentDimensionScore() {
    }

    public AssessmentDimensionScore(Long attemptId, RiasecDimension dimension, Short rawScore,
                                    BigDecimal normalizedScore, Byte rankPosition) {
        this.attemptId = attemptId;
        this.dimension = dimension;
        this.rawScore = rawScore;
        this.normalizedScore = normalizedScore;
        this.rankPosition = rankPosition;
        this.createdAt = Instant.now();
    }

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(Long attemptId) {
        this.attemptId = attemptId;
    }

    public RiasecDimension getDimension() {
        return dimension;
    }

    public void setDimension(RiasecDimension dimension) {
        this.dimension = dimension;
    }

    public Short getRawScore() {
        return rawScore;
    }

    public void setRawScore(Short rawScore) {
        this.rawScore = rawScore;
    }

    public BigDecimal getNormalizedScore() {
        return normalizedScore;
    }

    public void setNormalizedScore(BigDecimal normalizedScore) {
        this.normalizedScore = normalizedScore;
    }

    public Byte getRankPosition() {
        return rankPosition;
    }

    public void setRankPosition(Byte rankPosition) {
        this.rankPosition = rankPosition;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
