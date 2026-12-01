package com.navipath.ai.transition.dto;

import java.util.List;

public class TransitionAnalysisDto {

    private Long targetRoleId;
    private String targetRoleTitle;
    private String currentProfessionOrRole;
    private String transitionType; // SWITCH, ADVANCEMENT
    private double overallReadinessPercent;
    private Integer estimatedTransitionMonths;
    private List<SkillComparisonItem> transferableSkills;
    private List<SkillComparisonItem> improvableSkills;
    private List<SkillComparisonItem> missingSkills;
    private String guidanceSummary;

    public TransitionAnalysisDto() {
    }

    public static class SkillComparisonItem {
        private String skillName;
        private int currentProficiency;
        private int requiredProficiency;
        private String importance;
        private int priorityOrder;

        public SkillComparisonItem() {
        }

        public SkillComparisonItem(String skillName, int currentProficiency, int requiredProficiency, String importance, int priorityOrder) {
            this.skillName = skillName;
            this.currentProficiency = currentProficiency;
            this.requiredProficiency = requiredProficiency;
            this.importance = importance;
            this.priorityOrder = priorityOrder;
        }

        public String getSkillName() {
            return skillName;
        }

        public void setSkillName(String skillName) {
            this.skillName = skillName;
        }

        public int getCurrentProficiency() {
            return currentProficiency;
        }

        public void setCurrentProficiency(int currentProficiency) {
            this.currentProficiency = currentProficiency;
        }

        public int getRequiredProficiency() {
            return requiredProficiency;
        }

        public void setRequiredProficiency(int requiredProficiency) {
            this.requiredProficiency = requiredProficiency;
        }

        public String getImportance() {
            return importance;
        }

        public void setImportance(String importance) {
            this.importance = importance;
        }

        public int getPriorityOrder() {
            return priorityOrder;
        }

        public void setPriorityOrder(int priorityOrder) {
            this.priorityOrder = priorityOrder;
        }
    }

    public Long getTargetRoleId() {
        return targetRoleId;
    }

    public void setTargetRoleId(Long targetRoleId) {
        this.targetRoleId = targetRoleId;
    }

    public String getTargetRoleTitle() {
        return targetRoleTitle;
    }

    public void setTargetRoleTitle(String targetRoleTitle) {
        this.targetRoleTitle = targetRoleTitle;
    }

    public String getCurrentProfessionOrRole() {
        return currentProfessionOrRole;
    }

    public void setCurrentProfessionOrRole(String currentProfessionOrRole) {
        this.currentProfessionOrRole = currentProfessionOrRole;
    }

    public String getTransitionType() {
        return transitionType;
    }

    public void setTransitionType(String transitionType) {
        this.transitionType = transitionType;
    }

    public double getOverallReadinessPercent() {
        return overallReadinessPercent;
    }

    public void setOverallReadinessPercent(double overallReadinessPercent) {
        this.overallReadinessPercent = overallReadinessPercent;
    }

    public Integer getEstimatedTransitionMonths() {
        return estimatedTransitionMonths;
    }

    public void setEstimatedTransitionMonths(Integer estimatedTransitionMonths) {
        this.estimatedTransitionMonths = estimatedTransitionMonths;
    }

    public List<SkillComparisonItem> getTransferableSkills() {
        return transferableSkills;
    }

    public void setTransferableSkills(List<SkillComparisonItem> transferableSkills) {
        this.transferableSkills = transferableSkills;
    }

    public List<SkillComparisonItem> getImprovableSkills() {
        return improvableSkills;
    }

    public void setImprovableSkills(List<SkillComparisonItem> improvableSkills) {
        this.improvableSkills = improvableSkills;
    }

    public List<SkillComparisonItem> getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(List<SkillComparisonItem> missingSkills) {
        this.missingSkills = missingSkills;
    }

    public String getGuidanceSummary() {
        return guidanceSummary;
    }

    public void setGuidanceSummary(String guidanceSummary) {
        this.guidanceSummary = guidanceSummary;
    }
}
