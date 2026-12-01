package com.navipath.ai.profile.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.navipath.ai.profile.entity.UserSkill;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class SkillItemDto {

    private Long id;
    private Long skillId;

    @NotBlank(message = "Skill name is required")
    @Size(max = 120, message = "Skill name must not exceed 120 characters")
    private String skillName;

    private String normalizedName;

    @NotNull(message = "Proficiency level is required")
    @Min(value = 0, message = "Proficiency level must be between 0 (None) and 4 (Advanced)")
    @Max(value = 4, message = "Proficiency level must be between 0 (None) and 4 (Advanced)")
    @JsonAlias("proficiency")
    private Integer proficiencyLevel;

    @DecimalMin(value = "0.0", message = "Years of experience must be non-negative")
    @DecimalMax(value = "60.0", message = "Years of experience must not exceed 60")
    private BigDecimal yearsExperience;

    private String evidenceSource;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;

    public SkillItemDto() {
    }

    public static SkillItemDto fromEntity(UserSkill entity) {
        if (entity == null) return null;
        SkillItemDto dto = new SkillItemDto();
        dto.setId(entity.getId());
        dto.setSkillId(entity.getSkillId());
        dto.setSkillName(entity.getSkillName());
        dto.setNormalizedName(entity.getNormalizedName());
        dto.setProficiencyLevel(entity.getProficiencyLevel() != null ? entity.getProficiencyLevel().intValue() : null);
        dto.setYearsExperience(entity.getYearsExperience());
        dto.setEvidenceSource(entity.getEvidenceSource() != null ? entity.getEvidenceSource().name() : null);
        dto.setNotes(entity.getNotes());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getNormalizedName() {
        return normalizedName;
    }

    public void setNormalizedName(String normalizedName) {
        this.normalizedName = normalizedName;
    }

    public Integer getProficiencyLevel() {
        return proficiencyLevel;
    }

    public void setProficiencyLevel(Integer proficiencyLevel) {
        this.proficiencyLevel = proficiencyLevel;
    }

    public BigDecimal getYearsExperience() {
        return yearsExperience;
    }

    public void setYearsExperience(BigDecimal yearsExperience) {
        this.yearsExperience = yearsExperience;
    }

    public String getEvidenceSource() {
        return evidenceSource;
    }

    public void setEvidenceSource(String evidenceSource) {
        this.evidenceSource = evidenceSource;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
