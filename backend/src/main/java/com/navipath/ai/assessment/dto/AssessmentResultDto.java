package com.navipath.ai.assessment.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public class AssessmentResultDto {

    public static final String EXPLORATORY_DISCLAIMER =
            "This Holland Code (RIASEC) assessment is an exploratory career guidance tool designed for interest discovery. " +
            "It is not a clinical, psychological, or definitive aptitude diagnosis.";

    private Long attemptId;
    private String hollandCode;
    private Map<String, Integer> rawScores;
    private Map<String, BigDecimal> normalizedScores;
    private Boolean tieBreakerApplied;
    private String summaryInterpretation;
    private String disclaimer = EXPLORATORY_DISCLAIMER;
    private Instant computedAt;

    public AssessmentResultDto() {
    }

    public AssessmentResultDto(Long attemptId, String hollandCode, Map<String, Integer> rawScores,
                               Map<String, BigDecimal> normalizedScores, Boolean tieBreakerApplied,
                               String summaryInterpretation, String disclaimer, Instant computedAt) {
        this.attemptId = attemptId;
        this.hollandCode = hollandCode;
        this.rawScores = rawScores;
        this.normalizedScores = normalizedScores;
        this.tieBreakerApplied = tieBreakerApplied;
        this.summaryInterpretation = summaryInterpretation;
        this.disclaimer = disclaimer != null ? disclaimer : EXPLORATORY_DISCLAIMER;
        this.computedAt = computedAt;
    }

    public Long getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(Long attemptId) {
        this.attemptId = attemptId;
    }

    public String getHollandCode() {
        return hollandCode;
    }

    public void setHollandCode(String hollandCode) {
        this.hollandCode = hollandCode;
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

    public Boolean getTieBreakerApplied() {
        return tieBreakerApplied;
    }

    public void setTieBreakerApplied(Boolean tieBreakerApplied) {
        this.tieBreakerApplied = tieBreakerApplied;
    }

    public String getSummaryInterpretation() {
        return summaryInterpretation;
    }

    public void setSummaryInterpretation(String summaryInterpretation) {
        this.summaryInterpretation = summaryInterpretation;
    }

    public String getDisclaimer() {
        return disclaimer;
    }

    public void setDisclaimer(String disclaimer) {
        this.disclaimer = disclaimer;
    }

    public Instant getComputedAt() {
        return computedAt;
    }

    public void setComputedAt(Instant computedAt) {
        this.computedAt = computedAt;
    }
}
