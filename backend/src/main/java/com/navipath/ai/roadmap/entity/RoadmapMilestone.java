package com.navipath.ai.roadmap.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "roadmap_milestones", indexes = {
    @Index(name = "idx_roadmap_milestones_phase_status", columnList = "phase_id, status")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_roadmap_milestones_phase_order", columnNames = {"phase_id", "milestone_order"})
})
public class RoadmapMilestone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "phase_id", nullable = false)
    private Long phaseId;

    @Column(name = "target_skill_id")
    private Long targetSkillId;

    @Column(name = "recommended_resource_id")
    private Long recommendedResourceId;

    @Column(name = "milestone_order", nullable = false)
    private Short milestoneOrder = 1;

    @Enumerated(EnumType.STRING)
    @Column(name = "milestone_type", nullable = false, length = 32)
    private MilestoneType milestoneType = MilestoneType.SKILL_PRACTICE;

    @Column(name = "title", nullable = false, length = 160)
    private String title;

    @Column(name = "description", nullable = false, length = 600)
    private String description;

    @Column(name = "estimated_hours", nullable = false)
    private Short estimatedHours = 20;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private MilestoneStatus status = MilestoneStatus.NOT_STARTED;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public RoadmapMilestone() {
    }

    public RoadmapMilestone(Long phaseId,
                            Long targetSkillId,
                            Long recommendedResourceId,
                            Short milestoneOrder,
                            MilestoneType milestoneType,
                            String title,
                            String description,
                            Short estimatedHours) {
        Instant now = Instant.now();
        this.phaseId = phaseId;
        this.targetSkillId = targetSkillId;
        this.recommendedResourceId = recommendedResourceId;
        this.milestoneOrder = milestoneOrder != null ? milestoneOrder : (short) 1;
        this.milestoneType = milestoneType != null ? milestoneType : MilestoneType.SKILL_PRACTICE;
        this.title = title;
        this.description = description;
        this.estimatedHours = estimatedHours != null ? estimatedHours : (short) 20;
        this.status = MilestoneStatus.NOT_STARTED;
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.milestoneOrder == null) this.milestoneOrder = (short) 1;
        if (this.milestoneType == null) this.milestoneType = MilestoneType.SKILL_PRACTICE;
        if (this.estimatedHours == null) this.estimatedHours = (short) 20;
        if (this.status == null) this.status = MilestoneStatus.NOT_STARTED;
        if (this.createdAt == null) this.createdAt = now;
        if (this.updatedAt == null) this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPhaseId() { return phaseId; }
    public void setPhaseId(Long phaseId) { this.phaseId = phaseId; }
    public Long getTargetSkillId() { return targetSkillId; }
    public void setTargetSkillId(Long targetSkillId) { this.targetSkillId = targetSkillId; }
    public Long getRecommendedResourceId() { return recommendedResourceId; }
    public void setRecommendedResourceId(Long recommendedResourceId) { this.recommendedResourceId = recommendedResourceId; }
    public Short getMilestoneOrder() { return milestoneOrder; }
    public void setMilestoneOrder(Short milestoneOrder) { this.milestoneOrder = milestoneOrder; }
    public MilestoneType getMilestoneType() { return milestoneType; }
    public void setMilestoneType(MilestoneType milestoneType) { this.milestoneType = milestoneType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Short getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(Short estimatedHours) { this.estimatedHours = estimatedHours; }
    public MilestoneStatus getStatus() { return status; }
    public void setStatus(MilestoneStatus status) { this.status = status; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
