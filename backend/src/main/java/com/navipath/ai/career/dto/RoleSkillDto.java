package com.navipath.ai.career.dto;

public class RoleSkillDto {
    private Long skillId;
    private String skillName;
    private String category;
    private Integer requiredProficiency;
    private String importance;
    private Integer prerequisiteOrder;

    public RoleSkillDto() {
    }

    public RoleSkillDto(Long skillId, String skillName, String category, Integer requiredProficiency, String importance, Integer prerequisiteOrder) {
        this.skillId = skillId;
        this.skillName = skillName;
        this.category = category;
        this.requiredProficiency = requiredProficiency;
        this.importance = importance;
        this.prerequisiteOrder = prerequisiteOrder;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getRequiredProficiency() {
        return requiredProficiency;
    }

    public void setRequiredProficiency(Integer requiredProficiency) {
        this.requiredProficiency = requiredProficiency;
    }

    public String getImportance() {
        return importance;
    }

    public void setImportance(String importance) {
        this.importance = importance;
    }

    public Integer getPrerequisiteOrder() {
        return prerequisiteOrder;
    }

    public void setPrerequisiteOrder(Integer prerequisiteOrder) {
        this.prerequisiteOrder = prerequisiteOrder;
    }
}
