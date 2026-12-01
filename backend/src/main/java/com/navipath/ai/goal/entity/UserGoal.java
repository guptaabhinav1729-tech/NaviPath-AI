package com.navipath.ai.goal.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "career_goals", indexes = {
    @Index(name = "idx_career_goals_user_status", columnList = "user_id, goal_status, updated_at"),
    @Index(name = "idx_career_goals_role", columnList = "role_id")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_career_goals_user_role", columnNames = {"user_id", "role_id"})
})
public class UserGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "role_id", nullable = false)
    private Long roleId;

    @Column(name = "source_transition_analysis_id")
    private Long sourceTransitionAnalysisId;

    @Enumerated(EnumType.STRING)
    @Column(name = "goal_status", nullable = false, length = 24)
    private GoalStatus goalStatus = GoalStatus.SAVED;

    @Enumerated(EnumType.STRING)
    @Column(name = "goal_type", nullable = false, length = 24)
    private GoalType goalType = GoalType.DISCOVERY;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "activated_at")
    private Instant activatedAt;

    @Column(name = "paused_at")
    private Instant pausedAt;

    // MySQL generated virtual column `active_user_id` enforces max 1 ACTIVE goal per user
    // and is intentionally excluded from writable JPA mappings.

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public UserGoal() {
    }

    public UserGoal(Long userId, Long roleId, GoalStatus goalStatus, GoalType goalType, LocalDate targetDate, String notes) {
        Instant now = Instant.now();
        this.userId = userId;
        this.roleId = roleId;
        this.goalStatus = goalStatus != null ? goalStatus : GoalStatus.SAVED;
        this.goalType = goalType != null ? goalType : GoalType.DISCOVERY;
        this.targetDate = targetDate;
        this.notes = notes;
        if (this.goalStatus == GoalStatus.ACTIVE) {
            this.activatedAt = now;
        }
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.goalStatus == null) this.goalStatus = GoalStatus.SAVED;
        if (this.goalType == null) this.goalType = GoalType.DISCOVERY;
        if (this.createdAt == null) this.createdAt = now;
        if (this.updatedAt == null) this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getRoleId() { return roleId; }
    public void setRoleId(Long roleId) { this.roleId = roleId; }
    public Long getSourceTransitionAnalysisId() { return sourceTransitionAnalysisId; }
    public void setSourceTransitionAnalysisId(Long sourceTransitionAnalysisId) { this.sourceTransitionAnalysisId = sourceTransitionAnalysisId; }
    public GoalStatus getGoalStatus() { return goalStatus; }
    public void setGoalStatus(GoalStatus goalStatus) { this.goalStatus = goalStatus; }
    public GoalType getGoalType() { return goalType; }
    public void setGoalType(GoalType goalType) { this.goalType = goalType; }
    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Instant getActivatedAt() { return activatedAt; }
    public void setActivatedAt(Instant activatedAt) { this.activatedAt = activatedAt; }
    public Instant getPausedAt() { return pausedAt; }
    public void setPausedAt(Instant pausedAt) { this.pausedAt = pausedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
