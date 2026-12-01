package com.navipath.ai.career.dto;

import com.navipath.ai.career.entity.CareerRole;
import java.util.List;

public class RoleDetailDto {
    private Long id;
    private Long domainId;
    private String domainName;
    private String sectorName;
    private String title;
    private String slug;
    private String shortSummary;
    private String description;
    private String primaryHollandCode;
    private String supportTier;
    private String entryLevelEducation;
    private Integer typicalExperienceYears;
    private List<RoleSkillDto> requiredSkills;

    public RoleDetailDto() {
    }

    public static RoleDetailDto fromEntity(CareerRole entity, String domainName, String sectorName, List<RoleSkillDto> skills) {
        if (entity == null) return null;
        RoleDetailDto dto = new RoleDetailDto();
        dto.setId(entity.getId());
        dto.setDomainId(entity.getDomainId());
        dto.setDomainName(domainName);
        dto.setSectorName(sectorName);
        dto.setTitle(entity.getTitle());
        dto.setSlug(entity.getSlug());
        dto.setShortSummary(entity.getShortSummary());
        dto.setDescription(entity.getRoleOverview() != null ? entity.getRoleOverview() : entity.getShortSummary());
        dto.setPrimaryHollandCode(entity.getPrimaryHollandCode());
        dto.setSupportTier(entity.getSupportTier() != null ? entity.getSupportTier().name() : "FULLY_SUPPORTED");
        dto.setEntryLevelEducation(entity.getTypicalEducationLevel() != null ? entity.getTypicalEducationLevel().name() : "BACHELORS");
        dto.setTypicalExperienceYears(entity.getRecommendedWeeklyHours() != null ? entity.getRecommendedWeeklyHours().intValue() : 0);
        dto.setRequiredSkills(skills);
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDomainId() {
        return domainId;
    }

    public void setDomainId(Long domainId) {
        this.domainId = domainId;
    }

    public String getDomainName() {
        return domainName;
    }

    public void setDomainName(String domainName) {
        this.domainName = domainName;
    }

    public String getSectorName() {
        return sectorName;
    }

    public void setSectorName(String sectorName) {
        this.sectorName = sectorName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getShortSummary() {
        return shortSummary;
    }

    public void setShortSummary(String shortSummary) {
        this.shortSummary = shortSummary;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPrimaryHollandCode() {
        return primaryHollandCode;
    }

    public void setPrimaryHollandCode(String primaryHollandCode) {
        this.primaryHollandCode = primaryHollandCode;
    }

    public String getSupportTier() {
        return supportTier;
    }

    public void setSupportTier(String supportTier) {
        this.supportTier = supportTier;
    }

    public String getEntryLevelEducation() {
        return entryLevelEducation;
    }

    public void setEntryLevelEducation(String entryLevelEducation) {
        this.entryLevelEducation = entryLevelEducation;
    }

    public Integer getTypicalExperienceYears() {
        return typicalExperienceYears;
    }

    public void setTypicalExperienceYears(Integer typicalExperienceYears) {
        this.typicalExperienceYears = typicalExperienceYears;
    }

    public List<RoleSkillDto> getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(List<RoleSkillDto> requiredSkills) {
        this.requiredSkills = requiredSkills;
    }
}
