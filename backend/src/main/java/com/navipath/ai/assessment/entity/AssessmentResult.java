package com.navipath.ai.assessment.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "assessment_results")
public class AssessmentResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "attempt_id", nullable = false, unique = true)
    private Long attemptId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "holland_code", nullable = false, length = 3)
    private String hollandCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "primary_dimension", nullable = false, length = 1)
    private RiasecDimension primaryDimension;

    @Enumerated(EnumType.STRING)
    @Column(name = "secondary_dimension", nullable = false, length = 1)
    private RiasecDimension secondaryDimension;

    @Enumerated(EnumType.STRING)
    @Column(name = "tertiary_dimension", nullable = false, length = 1)
    private RiasecDimension tertiaryDimension;

    @Column(name = "tie_breaker_applied", nullable = false)
    private Boolean tieBreakerApplied = Boolean.FALSE;

    @Column(name = "summary_interpretation", nullable = false, length = 1000)
    private String summaryInterpretation;

    @Column(name = "exploratory_disclaimer", nullable = false, length = 500)
    private String exploratoryDisclaimer;

    @Column(name = "computed_at", nullable = false)
    private Instant computedAt;

    public AssessmentResult() {
    }

    @PrePersist
    public void onCreate() {
        if (this.computedAt == null) this.computedAt = Instant.now();
        if (this.tieBreakerApplied == null) this.tieBreakerApplied = Boolean.FALSE;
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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getHollandCode() {
        return hollandCode;
    }

    public void setHollandCode(String hollandCode) {
        this.hollandCode = hollandCode;
    }

    public RiasecDimension getPrimaryDimension() {
        return primaryDimension;
    }

    public void setPrimaryDimension(RiasecDimension primaryDimension) {
        this.primaryDimension = primaryDimension;
    }

    public RiasecDimension getSecondaryDimension() {
        return secondaryDimension;
    }

    public void setSecondaryDimension(RiasecDimension secondaryDimension) {
        this.secondaryDimension = secondaryDimension;
    }

    public RiasecDimension getTertiaryDimension() {
        return tertiaryDimension;
    }

    public void setTertiaryDimension(RiasecDimension tertiaryDimension) {
        this.tertiaryDimension = tertiaryDimension;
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

    public String getExploratoryDisclaimer() {
        return exploratoryDisclaimer;
    }

    public void setExploratoryDisclaimer(String exploratoryDisclaimer) {
        this.exploratoryDisclaimer = exploratoryDisclaimer;
    }

    public Instant getComputedAt() {
        return computedAt;
    }

    public void setComputedAt(Instant computedAt) {
        this.computedAt = computedAt;
    }
}
