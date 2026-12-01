package com.navipath.ai.goal.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class CreateGoalRequest {

    @NotNull(message = "Target role ID is required")
    @JsonAlias("roleId")
    private Long targetRoleId;

    private String goalType;

    private Long sourceTransitionAnalysisId;

    private LocalDate targetDate;

    private Integer targetTimelineMonths;

    @Size(max = 500, message = "Goal notes must not exceed 500 characters")
    private String notes;

    public CreateGoalRequest() {
    }

    public CreateGoalRequest(Long targetRoleId, Integer targetTimelineMonths, String notes) {
        this.targetRoleId = targetRoleId;
        this.targetTimelineMonths = targetTimelineMonths;
        this.notes = notes;
    }

    public Long getTargetRoleId() {
        return targetRoleId;
    }

    public void setTargetRoleId(Long targetRoleId) {
        this.targetRoleId = targetRoleId;
    }

    public String getGoalType() {
        return goalType;
    }

    public void setGoalType(String goalType) {
        this.goalType = goalType;
    }

    public Long getSourceTransitionAnalysisId() {
        return sourceTransitionAnalysisId;
    }

    public void setSourceTransitionAnalysisId(Long sourceTransitionAnalysisId) {
        this.sourceTransitionAnalysisId = sourceTransitionAnalysisId;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }

    public Integer getTargetTimelineMonths() {
        return targetTimelineMonths;
    }

    public void setTargetTimelineMonths(Integer targetTimelineMonths) {
        this.targetTimelineMonths = targetTimelineMonths;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
