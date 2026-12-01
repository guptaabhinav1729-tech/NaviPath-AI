package com.navipath.ai.learning.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "learning_resource_skills", indexes = {
    @Index(name = "idx_res_skills_skill", columnList = "skill_id")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_res_skill_pair", columnNames = {"resource_id", "skill_id"})
})
public class LearningResourceSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "resource_id", nullable = false)
    private Long resourceId;

    @Column(name = "skill_id", nullable = false)
    private Long skillId;

    @Column(name = "target_proficiency_level", nullable = false)
    private Byte targetProficiencyLevel = 2;

    @Enumerated(EnumType.STRING)
    @Column(name = "coverage_strength", nullable = false, length = 24)
    private CoverageStrength coverageStrength = CoverageStrength.PRIMARY;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public LearningResourceSkill() {
    }

    @PrePersist
    public void onCreate() {
        if (this.targetProficiencyLevel == null) this.targetProficiencyLevel = (byte) 2;
        if (this.coverageStrength == null) this.coverageStrength = CoverageStrength.PRIMARY;
        if (this.createdAt == null) this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getResourceId() { return resourceId; }
    public void setResourceId(Long resourceId) { this.resourceId = resourceId; }
    public Long getSkillId() { return skillId; }
    public void setSkillId(Long skillId) { this.skillId = skillId; }
    public Byte getTargetProficiencyLevel() { return targetProficiencyLevel; }
    public void setTargetProficiencyLevel(Byte targetProficiencyLevel) { this.targetProficiencyLevel = targetProficiencyLevel; }
    public CoverageStrength getCoverageStrength() { return coverageStrength; }
    public void setCoverageStrength(CoverageStrength coverageStrength) { this.coverageStrength = coverageStrength; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
