package com.navipath.ai.roadmap.dto;

import com.navipath.ai.roadmap.entity.UserRoadmap;
import java.time.Instant;
import java.util.List;

public class RoadmapDto {
    private Long id;
    private Long userId;
    private Long goalId;
    private Long targetRoleId;
    private String targetRoleTitle;
    private String title;
    private String roadmapStatus;
    private Integer totalEstimatedHours;
    private Integer weeklyHoursTarget;
    private Integer versionNumber;
    private Double overallProgressPercent;
    private List<MilestoneDto> milestones;
    private Instant createdAt;
    private Instant updatedAt;

    public RoadmapDto() {
    }

    public static RoadmapDto fromEntity(
            UserRoadmap roadmap,
            Long userId,
            String roleTitle,
            Double progressPercent,
            List<MilestoneDto> milestones) {
        if (roadmap == null) return null;
        RoadmapDto dto = new RoadmapDto();
        dto.setId(roadmap.getId());
        dto.setUserId(userId);
        dto.setGoalId(roadmap.getCareerGoalId());
        dto.setTargetRoleId(roadmap.getTargetRoleId());
        dto.setTargetRoleTitle(roleTitle);
        dto.setTitle(roadmap.getTitle());
        dto.setRoadmapStatus(roadmap.getRoadmapStatus() != null ? roadmap.getRoadmapStatus().name() : null);
        dto.setTotalEstimatedHours(roadmap.getTotalEstimatedHours() != null ? roadmap.getTotalEstimatedHours().intValue() : null);
        dto.setWeeklyHoursTarget(roadmap.getWeeklyHoursTarget() != null ? roadmap.getWeeklyHoursTarget().intValue() : null);
        dto.setVersionNumber(roadmap.getVersionNumber());
        dto.setOverallProgressPercent(progressPercent);
        dto.setMilestones(milestones);
        dto.setCreatedAt(roadmap.getCreatedAt());
        dto.setUpdatedAt(roadmap.getUpdatedAt());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getGoalId() { return goalId; }
    public void setGoalId(Long goalId) { this.goalId = goalId; }
    public Long getTargetRoleId() { return targetRoleId; }
    public void setTargetRoleId(Long targetRoleId) { this.targetRoleId = targetRoleId; }
    public String getTargetRoleTitle() { return targetRoleTitle; }
    public void setTargetRoleTitle(String targetRoleTitle) { this.targetRoleTitle = targetRoleTitle; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getRoadmapStatus() { return roadmapStatus; }
    public void setRoadmapStatus(String roadmapStatus) { this.roadmapStatus = roadmapStatus; }
    public Integer getTotalEstimatedHours() { return totalEstimatedHours; }
    public void setTotalEstimatedHours(Integer totalEstimatedHours) { this.totalEstimatedHours = totalEstimatedHours; }
    public Integer getWeeklyHoursTarget() { return weeklyHoursTarget; }
    public void setWeeklyHoursTarget(Integer weeklyHoursTarget) { this.weeklyHoursTarget = weeklyHoursTarget; }
    public Integer getVersionNumber() { return versionNumber; }
    public void setVersionNumber(Integer versionNumber) { this.versionNumber = versionNumber; }
    public Double getOverallProgressPercent() { return overallProgressPercent; }
    public void setOverallProgressPercent(Double overallProgressPercent) { this.overallProgressPercent = overallProgressPercent; }
    public List<MilestoneDto> getMilestones() { return milestones; }
    public void setMilestones(List<MilestoneDto> milestones) { this.milestones = milestones; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
