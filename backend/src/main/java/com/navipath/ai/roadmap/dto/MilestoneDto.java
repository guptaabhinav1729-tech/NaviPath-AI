package com.navipath.ai.roadmap.dto;

import com.navipath.ai.roadmap.entity.MilestoneStatus;
import com.navipath.ai.roadmap.entity.RoadmapMilestone;
import com.navipath.ai.roadmap.entity.RoadmapPhase;
import java.time.Instant;

public class MilestoneDto {
    private Long id;
    private Long roadmapId;
    private Long phaseId;
    private Integer phaseNumber;
    private String phaseName;
    private String milestoneType;
    private String title;
    private String description;
    private Long associatedSkillId;
    private String associatedSkillName;
    private Long recommendedResourceId;
    private Integer estimatedHours;
    private String status;
    private boolean isCompleted;
    private Instant completedAt;
    private Integer orderIndex;

    public MilestoneDto() {
    }

    public static MilestoneDto fromEntity(RoadmapMilestone m, RoadmapPhase phase, String skillName) {
        if (m == null) return null;
        MilestoneDto dto = new MilestoneDto();
        dto.setId(m.getId());
        dto.setPhaseId(m.getPhaseId());
        if (phase != null) {
            dto.setRoadmapId(phase.getRoadmapId());
            dto.setPhaseNumber(phase.getPhaseOrder() != null ? phase.getPhaseOrder().intValue() : 1);
            dto.setPhaseName(phase.getTitle());
        }
        dto.setMilestoneType(m.getMilestoneType() != null ? m.getMilestoneType().name() : null);
        dto.setTitle(m.getTitle());
        dto.setDescription(m.getDescription());
        dto.setAssociatedSkillId(m.getTargetSkillId());
        dto.setAssociatedSkillName(skillName);
        dto.setRecommendedResourceId(m.getRecommendedResourceId());
        dto.setEstimatedHours(m.getEstimatedHours() != null ? m.getEstimatedHours().intValue() : null);
        dto.setStatus(m.getStatus() != null ? m.getStatus().name() : MilestoneStatus.NOT_STARTED.name());
        dto.setCompleted(m.getStatus() == MilestoneStatus.COMPLETED);
        dto.setCompletedAt(m.getCompletedAt());
        dto.setOrderIndex(m.getMilestoneOrder() != null ? m.getMilestoneOrder().intValue() : 1);
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRoadmapId() { return roadmapId; }
    public void setRoadmapId(Long roadmapId) { this.roadmapId = roadmapId; }
    public Long getPhaseId() { return phaseId; }
    public void setPhaseId(Long phaseId) { this.phaseId = phaseId; }
    public Integer getPhaseNumber() { return phaseNumber; }
    public void setPhaseNumber(Integer phaseNumber) { this.phaseNumber = phaseNumber; }
    public String getPhaseName() { return phaseName; }
    public void setPhaseName(String phaseName) { this.phaseName = phaseName; }
    public String getMilestoneType() { return milestoneType; }
    public void setMilestoneType(String milestoneType) { this.milestoneType = milestoneType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getAssociatedSkillId() { return associatedSkillId; }
    public void setAssociatedSkillId(Long associatedSkillId) { this.associatedSkillId = associatedSkillId; }
    public String getAssociatedSkillName() { return associatedSkillName; }
    public void setAssociatedSkillName(String associatedSkillName) { this.associatedSkillName = associatedSkillName; }
    public Long getRecommendedResourceId() { return recommendedResourceId; }
    public void setRecommendedResourceId(Long recommendedResourceId) { this.recommendedResourceId = recommendedResourceId; }
    public Integer getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(Integer estimatedHours) { this.estimatedHours = estimatedHours; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
}
