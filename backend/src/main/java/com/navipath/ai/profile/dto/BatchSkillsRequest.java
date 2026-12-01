package com.navipath.ai.profile.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class BatchSkillsRequest {

    @NotNull(message = "Skills list is required")
    @Valid
    private List<SkillItemDto> skills;

    public BatchSkillsRequest() {
    }

    public BatchSkillsRequest(List<SkillItemDto> skills) {
        this.skills = skills;
    }

    public List<SkillItemDto> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillItemDto> skills) {
        this.skills = skills;
    }
}
