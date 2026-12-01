package com.navipath.ai.ai.dto;

import jakarta.validation.constraints.NotBlank;

public class ExplainCareerMatchRequest {

    @NotBlank(message = "Role title is required")
    private String roleTitle;

    private String primaryHollandCode;
    private Double interestCompatibility;
    private Double skillReadiness;

    public ExplainCareerMatchRequest() {
    }

    public ExplainCareerMatchRequest(String roleTitle, String primaryHollandCode, Double interestCompatibility, Double skillReadiness) {
        this.roleTitle = roleTitle;
        this.primaryHollandCode = primaryHollandCode;
        this.interestCompatibility = interestCompatibility;
        this.skillReadiness = skillReadiness;
    }

    public String getRoleTitle() {
        return roleTitle;
    }

    public void setRoleTitle(String roleTitle) {
        this.roleTitle = roleTitle;
    }

    public String getPrimaryHollandCode() {
        return primaryHollandCode;
    }

    public void setPrimaryHollandCode(String primaryHollandCode) {
        this.primaryHollandCode = primaryHollandCode;
    }

    public Double getInterestCompatibility() {
        return interestCompatibility;
    }

    public void setInterestCompatibility(Double interestCompatibility) {
        this.interestCompatibility = interestCompatibility;
    }

    public Double getSkillReadiness() {
        return skillReadiness;
    }

    public void setSkillReadiness(Double skillReadiness) {
        this.skillReadiness = skillReadiness;
    }
}
