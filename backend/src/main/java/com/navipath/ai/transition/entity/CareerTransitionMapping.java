package com.navipath.ai.transition.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "career_transition_paths")
public class CareerTransitionMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_role_id", nullable = false)
    private Long sourceRoleId;

    @Column(name = "target_role_id", nullable = false)
    private Long targetRoleId;

    @Enumerated(EnumType.STRING)
    @Column(name = "transition_type", nullable = false, length = 24)
    private TransitionType transitionType = TransitionType.CAREER_SWITCH;

    @Column(name = "feasibility_note", nullable = false, length = 500)
    private String feasibilityNote;

    @Column(name = "typical_prep_hours")
    private Short typicalPrepHours;

    @Column(name = "is_featured", nullable = false)
    private Boolean isFeatured = Boolean.FALSE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public CareerTransitionMapping() {
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.createdAt == null) this.createdAt = now;
        if (this.updatedAt == null) this.updatedAt = now;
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

    public Long getSourceRoleId() {
        return sourceRoleId;
    }

    public void setSourceRoleId(Long sourceRoleId) {
        this.sourceRoleId = sourceRoleId;
    }

    public Long getTargetRoleId() {
        return targetRoleId;
    }

    public void setTargetRoleId(Long targetRoleId) {
        this.targetRoleId = targetRoleId;
    }

    public TransitionType getTransitionType() {
        return transitionType;
    }

    public void setTransitionType(TransitionType transitionType) {
        this.transitionType = transitionType;
    }

    public String getFeasibilityNote() {
        return feasibilityNote;
    }

    public void setFeasibilityNote(String feasibilityNote) {
        this.feasibilityNote = feasibilityNote;
    }

    public Short getTypicalPrepHours() {
        return typicalPrepHours;
    }

    public void setTypicalPrepHours(Short typicalPrepHours) {
        this.typicalPrepHours = typicalPrepHours;
    }

    public Boolean getIsFeatured() {
        return isFeatured;
    }

    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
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
