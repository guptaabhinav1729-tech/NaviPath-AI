package com.navipath.ai.roadmap.dto;

import jakarta.validation.constraints.NotNull;

public class GenerateRoadmapRequest {

    @NotNull(message = "Target role ID is required")
    private Long targetRoleId;

    private Long goalId;

    public GenerateRoadmapRequest() {
    }

    public GenerateRoadmapRequest(Long targetRoleId, Long goalId) {
        this.targetRoleId = targetRoleId;
        this.goalId = goalId;
    }

    public Long getTargetRoleId() {
        return targetRoleId;
    }

    public void setTargetRoleId(Long targetRoleId) {
        this.targetRoleId = targetRoleId;
    }

    public Long getGoalId() {
        return goalId;
    }

    public void setGoalId(Long goalId) {
        this.goalId = goalId;
    }
}
