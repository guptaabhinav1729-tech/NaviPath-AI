package com.navipath.ai.assessment.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "riasec_questions", indexes = {
    @Index(name = "idx_riasec_questions_dim_active", columnList = "dimension, is_active")
})
public class AssessmentQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "question_code", nullable = false, unique = true, length = 16)
    private String questionCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "dimension", nullable = false, length = 1)
    private RiasecDimension dimension;

    @Column(name = "display_order", nullable = false, unique = true)
    private Short displayOrder;

    @Column(name = "prompt_text", nullable = false, length = 500)
    private String promptText;

    @Column(name = "reverse_scored", nullable = false)
    private Boolean reverseScored = Boolean.FALSE;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = Boolean.TRUE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public AssessmentQuestion() {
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

    public String getQuestionCode() {
        return questionCode;
    }

    public void setQuestionCode(String questionCode) {
        this.questionCode = questionCode;
    }

    public RiasecDimension getDimension() {
        return dimension;
    }

    public void setDimension(RiasecDimension dimension) {
        this.dimension = dimension;
    }

    public Short getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Short displayOrder) {
        this.displayOrder = displayOrder;
    }

    public String getPromptText() {
        return promptText;
    }

    public void setPromptText(String promptText) {
        this.promptText = promptText;
    }

    public Boolean getReverseScored() {
        return reverseScored;
    }

    public void setReverseScored(Boolean reverseScored) {
        this.reverseScored = reverseScored;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
