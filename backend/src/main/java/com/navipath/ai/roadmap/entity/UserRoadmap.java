package com.navipath.ai.roadmap.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "roadmaps", indexes = {
    @Index(name = "idx_roadmaps_goal_status", columnList = "career_goal_id, roadmap_status")
})
public class UserRoadmap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "career_goal_id", nullable = false)
    private Long careerGoalId;

    @Column(name = "target_role_id", nullable = false)
    private Long targetRoleId;

    @Column(name = "title", nullable = false, length = 160)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "roadmap_status", nullable = false, length = 24)
    private RoadmapStatus roadmapStatus = RoadmapStatus.ACTIVE;

    @Column(name = "total_estimated_hours")
    private Short totalEstimatedHours;

    @Column(name = "weekly_hours_target")
    private Byte weeklyHoursTarget = 8;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber = 1;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public UserRoadmap() {
    }

    public UserRoadmap(Long careerGoalId, Long targetRoleId, String title, Short totalEstimatedHours, Byte weeklyHoursTarget, Integer versionNumber) {
        Instant now = Instant.now();
        this.careerGoalId = careerGoalId;
        this.targetRoleId = targetRoleId;
        this.title = title;
        this.roadmapStatus = RoadmapStatus.ACTIVE;
        this.totalEstimatedHours = totalEstimatedHours;
        this.weeklyHoursTarget = weeklyHoursTarget != null ? weeklyHoursTarget : (byte) 8;
        this.versionNumber = versionNumber != null ? versionNumber : 1;
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.roadmapStatus == null) this.roadmapStatus = RoadmapStatus.ACTIVE;
        if (this.weeklyHoursTarget == null) this.weeklyHoursTarget = (byte) 8;
        if (this.versionNumber == null) this.versionNumber = 1;
        if (this.createdAt == null) this.createdAt = now;
        if (this.updatedAt == null) this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCareerGoalId() { return careerGoalId; }
    public void setCareerGoalId(Long careerGoalId) { this.careerGoalId = careerGoalId; }
    public Long getTargetRoleId() { return targetRoleId; }
    public void setTargetRoleId(Long targetRoleId) { this.targetRoleId = targetRoleId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public RoadmapStatus getRoadmapStatus() { return roadmapStatus; }
    public void setRoadmapStatus(RoadmapStatus roadmapStatus) { this.roadmapStatus = roadmapStatus; }
    public Short getTotalEstimatedHours() { return totalEstimatedHours; }
    public void setTotalEstimatedHours(Short totalEstimatedHours) { this.totalEstimatedHours = totalEstimatedHours; }
    public Byte getWeeklyHoursTarget() { return weeklyHoursTarget; }
    public void setWeeklyHoursTarget(Byte weeklyHoursTarget) { this.weeklyHoursTarget = weeklyHoursTarget; }
    public Integer getVersionNumber() { return versionNumber; }
    public void setVersionNumber(Integer versionNumber) { this.versionNumber = versionNumber; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
