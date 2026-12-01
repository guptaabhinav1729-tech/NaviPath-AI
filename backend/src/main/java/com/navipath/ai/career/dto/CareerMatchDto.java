package com.navipath.ai.career.dto;

public class CareerMatchDto {
    private Long roleId;
    private String roleTitle;
    private String slug;
    private String sectorName;
    private String domainName;
    private String supportTier;
    private String primaryHollandCode;
    private Double interestCompatibility; // 0-100%, null for AI_EXPLORATORY or missing assessment
    private Double skillReadiness;        // 0-100%
    private Double pathwayFeasibility;    // 0-100%
    private int matchedSkillsCount;
    private int missingSkillsCount;
    private String matchRationale;

    public CareerMatchDto() {
    }

    public CareerMatchDto(Long roleId, String roleTitle, String slug, String sectorName, String domainName,
                          String supportTier, String primaryHollandCode, Double interestCompatibility,
                          Double skillReadiness, Double pathwayFeasibility, int matchedSkillsCount,
                          int missingSkillsCount, String matchRationale) {
        this.roleId = roleId;
        this.roleTitle = roleTitle;
        this.slug = slug;
        this.sectorName = sectorName;
        this.domainName = domainName;
        this.supportTier = supportTier;
        this.primaryHollandCode = primaryHollandCode;
        this.interestCompatibility = interestCompatibility;
        this.skillReadiness = skillReadiness;
        this.pathwayFeasibility = pathwayFeasibility;
        this.matchedSkillsCount = matchedSkillsCount;
        this.missingSkillsCount = missingSkillsCount;
        this.matchRationale = matchRationale;
    }

    public Long getRoleId() { return roleId; }
    public void setRoleId(Long roleId) { this.roleId = roleId; }
    public String getRoleTitle() { return roleTitle; }
    public void setRoleTitle(String roleTitle) { this.roleTitle = roleTitle; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getSectorName() { return sectorName; }
    public void setSectorName(String sectorName) { this.sectorName = sectorName; }
    public String getDomainName() { return domainName; }
    public void setDomainName(String domainName) { this.domainName = domainName; }
    public String getSupportTier() { return supportTier; }
    public void setSupportTier(String supportTier) { this.supportTier = supportTier; }
    public String getPrimaryHollandCode() { return primaryHollandCode; }
    public void setPrimaryHollandCode(String primaryHollandCode) { this.primaryHollandCode = primaryHollandCode; }
    public Double getInterestCompatibility() { return interestCompatibility; }
    public void setInterestCompatibility(Double interestCompatibility) { this.interestCompatibility = interestCompatibility; }
    public Double getSkillReadiness() { return skillReadiness; }
    public void setSkillReadiness(Double skillReadiness) { this.skillReadiness = skillReadiness; }
    public Double getPathwayFeasibility() { return pathwayFeasibility; }
    public void setPathwayFeasibility(Double pathwayFeasibility) { this.pathwayFeasibility = pathwayFeasibility; }
    public int getMatchedSkillsCount() { return matchedSkillsCount; }
    public void setMatchedSkillsCount(int matchedSkillsCount) { this.matchedSkillsCount = matchedSkillsCount; }
    public int getMissingSkillsCount() { return missingSkillsCount; }
    public void setMissingSkillsCount(int missingSkillsCount) { this.missingSkillsCount = missingSkillsCount; }
    public String getMatchRationale() { return matchRationale; }
    public void setMatchRationale(String matchRationale) { this.matchRationale = matchRationale; }
}
