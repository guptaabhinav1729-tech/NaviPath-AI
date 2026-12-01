package com.navipath.ai.career.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "role_skill_requirements")
public class RoleSkillRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "role_id", nullable = false)
    private Long roleId;

    @Column(name = "skill_id", nullable = false)
    private Long skillId;

    @Column(name = "required_proficiency", nullable = false)
    private Byte requiredProficiency;

    @Enumerated(EnumType.STRING)
    @Column(name = "requirement_priority", nullable = false, length = 24)
    private RequirementPriority requirementPriority;

    @Column(name = "importance_weight", nullable = false, precision = 4, scale = 2)
    private BigDecimal importanceWeight;

    @Column(name = "prerequisite_order", nullable = false)
    private Short prerequisiteOrder = 1;

    @Column(name = "rationale", length = 300)
    private String rationale;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public RoleSkillRequirement() {
    }

    public RoleSkillRequirement(Long roleId, Long skillId, Byte requiredProficiency, RequirementPriority requirementPriority, Short prerequisiteOrder) {
        this.roleId = roleId;
        this.skillId = skillId;
        this.requiredProficiency = requiredProficiency;
        this.requirementPriority = requirementPriority;
        this.prerequisiteOrder = prerequisiteOrder;
        this.importanceWeight = java.math.BigDecimal.ONE;
        this.createdAt = java.time.Instant.now();
    }

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public Byte getRequiredProficiency() {
        return requiredProficiency;
    }

    public void setRequiredProficiency(Byte requiredProficiency) {
        this.requiredProficiency = requiredProficiency;
    }

    public RequirementPriority getRequirementPriority() {
        return requirementPriority;
    }

    public void setRequirementPriority(RequirementPriority requirementPriority) {
        this.requirementPriority = requirementPriority;
    }

    public BigDecimal getImportanceWeight() {
        return importanceWeight;
    }

    public void setImportanceWeight(BigDecimal importanceWeight) {
        this.importanceWeight = importanceWeight;
    }

    public Short getPrerequisiteOrder() {
        return prerequisiteOrder;
    }

    public void setPrerequisiteOrder(Short prerequisiteOrder) {
        this.prerequisiteOrder = prerequisiteOrder;
    }

    public String getRationale() {
        return rationale;
    }

    public void setRationale(String rationale) {
        this.rationale = rationale;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
