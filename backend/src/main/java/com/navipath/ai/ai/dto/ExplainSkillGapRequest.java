package com.navipath.ai.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ExplainSkillGapRequest {

    @NotBlank(message = "Skill name is required")
    private String skillName;

    @NotNull(message = "Current proficiency is required")
    private Integer currentProficiency;

    @NotNull(message = "Target proficiency is required")
    private Integer targetProficiency;

    public ExplainSkillGapRequest() {
    }

    public ExplainSkillGapRequest(String skillName, Integer currentProficiency, Integer targetProficiency) {
        this.skillName = skillName;
        this.currentProficiency = currentProficiency;
        this.targetProficiency = targetProficiency;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public Integer getCurrentProficiency() {
        return currentProficiency;
    }

    public void setCurrentProficiency(Integer currentProficiency) {
        this.currentProficiency = currentProficiency;
    }

    public Integer getTargetProficiency() {
        return targetProficiency;
    }

    public void setTargetProficiency(Integer targetProficiency) {
        this.targetProficiency = targetProficiency;
    }
}
