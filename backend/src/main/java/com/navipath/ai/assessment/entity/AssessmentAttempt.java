package com.navipath.ai.assessment.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "assessment_attempts", indexes = {
    @Index(name = "idx_assessment_attempts_user_status", columnList = "user_id, status, started_at")
})
public class AssessmentAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "attempt_number", nullable = false)
    private Integer attemptNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private AttemptStatus status = AttemptStatus.IN_PROGRESS;

    @Column(name = "answered_count", nullable = false)
    private Short answeredCount = 0;

    @Column(name = "total_questions", nullable = false)
    private Short totalQuestions = 60;

    @Column(name = "submission_token", unique = true, length = 64)
    private String submissionToken;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public AssessmentAttempt() {
    }

    public AssessmentAttempt(Long userId, Integer attemptNumber, String submissionToken) {
        Instant now = Instant.now();
        this.userId = userId;
        this.attemptNumber = attemptNumber;
        this.status = AttemptStatus.IN_PROGRESS;
        this.answeredCount = 0;
        this.totalQuestions = 60;
        this.submissionToken = submissionToken;
        this.startedAt = now;
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.startedAt == null) this.startedAt = now;
        if (this.createdAt == null) this.createdAt = now;
        if (this.updatedAt == null) this.updatedAt = now;
        if (this.status == null) this.status = AttemptStatus.IN_PROGRESS;
        if (this.answeredCount == null) this.answeredCount = 0;
        if (this.totalQuestions == null) this.totalQuestions = 60;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getAttemptNumber() {
        return attemptNumber;
    }

    public void setAttemptNumber(Integer attemptNumber) {
        this.attemptNumber = attemptNumber;
    }

    public AttemptStatus getStatus() {
        return status;
    }

    public void setStatus(AttemptStatus status) {
        this.status = status;
    }

    public Short getAnsweredCount() {
        return answeredCount;
    }

    public void setAnsweredCount(Short answeredCount) {
        this.answeredCount = answeredCount;
    }

    public Short getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(Short totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public String getSubmissionToken() {
        return submissionToken;
    }

    public void setSubmissionToken(String submissionToken) {
        this.submissionToken = submissionToken;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
