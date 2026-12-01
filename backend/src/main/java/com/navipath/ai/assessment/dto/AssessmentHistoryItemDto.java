package com.navipath.ai.assessment.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public class AssessmentHistoryItemDto {

    private Long attemptId;
    private Integer attemptNumber;
    private String hollandCode;
    private Instant computedAt;
    private Map<String, Integer> rawScores;
    private Map<String, BigDecimal> normalizedScores;

    public AssessmentHistoryItemDto() {
    }

    public AssessmentHistoryItemDto(Long attemptId, Integer attemptNumber, String hollandCode, Instant computedAt,
                                    Map<String, Integer> rawScores, Map<String, BigDecimal> normalizedScores) {
        this.attemptId = attemptId;
        this.attemptNumber = attemptNumber;
        this.hollandCode = hollandCode;
        this.computedAt = computedAt;
        this.rawScores = rawScores;
        this.normalizedScores = normalizedScores;
    }

    public Long getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(Long attemptId) {
        this.attemptId = attemptId;
    }

    public Integer getAttemptNumber() {
        return attemptNumber;
    }

    public void setAttemptNumber(Integer attemptNumber) {
        this.attemptNumber = attemptNumber;
    }

    public String getHollandCode() {
        return hollandCode;
    }

    public void setHollandCode(String hollandCode) {
        this.hollandCode = hollandCode;
    }

    public Instant getComputedAt() {
        return computedAt;
    }

    public void setComputedAt(Instant computedAt) {
        this.computedAt = computedAt;
    }

    public Map<String, Integer> getRawScores() {
        return rawScores;
    }

    public void setRawScores(Map<String, Integer> rawScores) {
        this.rawScores = rawScores;
    }

    public Map<String, BigDecimal> getNormalizedScores() {
        return normalizedScores;
    }

    public void setNormalizedScores(Map<String, BigDecimal> normalizedScores) {
        this.normalizedScores = normalizedScores;
    }
}
