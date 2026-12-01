package com.navipath.ai.profile.dto;

import com.navipath.ai.profile.entity.UserExperience;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class ExperienceItemDto {

    private Long id;

    @NotBlank(message = "Job title is required")
    @Size(max = 120)
    private String jobTitle;

    @NotBlank(message = "Organization name is required")
    @Size(max = 160)
    private String organizationName;

    @Size(max = 120)
    private String industry;

    private String employmentType;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    private LocalDate endDate;
    private Boolean isCurrent;

    @Size(max = 2000)
    private String responsibilitiesSummary;

    @Size(max = 1000)
    private String keyAchievements;

    public ExperienceItemDto() {
    }

    public static ExperienceItemDto fromEntity(UserExperience entity) {
        if (entity == null) return null;
        ExperienceItemDto dto = new ExperienceItemDto();
        dto.setId(entity.getId());
        dto.setJobTitle(entity.getJobTitle());
        dto.setOrganizationName(entity.getOrganizationName());
        dto.setIndustry(entity.getIndustry());
        dto.setEmploymentType(entity.getEmploymentType() != null ? entity.getEmploymentType().name() : null);
        dto.setStartDate(entity.getStartDate());
        dto.setEndDate(entity.getEndDate());
        dto.setIsCurrent(entity.getIsCurrent());
        dto.setResponsibilitiesSummary(entity.getResponsibilitiesSummary());
        dto.setKeyAchievements(entity.getKeyAchievements());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(String employmentType) {
        this.employmentType = employmentType;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Boolean getIsCurrent() {
        return isCurrent;
    }

    public void setIsCurrent(Boolean isCurrent) {
        this.isCurrent = isCurrent;
    }

    public String getResponsibilitiesSummary() {
        return responsibilitiesSummary;
    }

    public void setResponsibilitiesSummary(String responsibilitiesSummary) {
        this.responsibilitiesSummary = responsibilitiesSummary;
    }

    public String getKeyAchievements() {
        return keyAchievements;
    }

    public void setKeyAchievements(String keyAchievements) {
        this.keyAchievements = keyAchievements;
    }
}
