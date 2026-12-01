package com.navipath.ai.profile.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "user_skills", indexes = {
    @Index(name = "idx_user_skills_user_skill_id", columnList = "user_id, skill_id")
})
public class UserSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "skill_id")
    private Long skillId;

    @Column(name = "skill_name", nullable = false, length = 120)
    private String skillName;

    @Column(name = "normalized_name", nullable = false, length = 120)
    private String normalizedName;

    /**
     * Explicit self-reported 0-4 proficiency scale (FR-PROFILE-004):
     * 0 = None / Unfamiliar
     * 1 = Awareness / Foundational
     * 2 = Applied / Working
     * 3 = Proficient / Independent
     * 4 = Advanced / Deep Expertise
     */
    @Column(name = "proficiency_level", nullable = false)
    private Byte proficiencyLevel = 1;

    @Column(name = "years_experience", precision = 4, scale = 1)
    private BigDecimal yearsExperience;

    @Enumerated(EnumType.STRING)
    @Column(name = "evidence_source", nullable = false, length = 32)
    private SkillEvidenceSource evidenceSource = SkillEvidenceSource.SELF_REPORTED;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public UserSkill() {
    }

    public UserSkill(Long userId, Long skillId, String skillName, String normalizedName,
                     Byte proficiencyLevel, BigDecimal yearsExperience, SkillEvidenceSource evidenceSource, String notes) {
        Instant now = Instant.now();
        this.userId = userId;
        this.skillId = skillId;
        this.skillName = skillName;
        this.normalizedName = normalizedName;
        this.proficiencyLevel = proficiencyLevel != null ? proficiencyLevel : (byte) 1;
        this.yearsExperience = yearsExperience;
        this.evidenceSource = evidenceSource != null ? evidenceSource : SkillEvidenceSource.SELF_REPORTED;
        this.notes = notes;
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.createdAt == null) this.createdAt = now;
        if (this.updatedAt == null) this.updatedAt = now;
        if (this.proficiencyLevel == null) this.proficiencyLevel = (byte) 1;
        if (this.evidenceSource == null) this.evidenceSource = SkillEvidenceSource.SELF_REPORTED;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public Byte getProficiencyLevel() {
        return proficiencyLevel;
    }

    public void setProficiencyLevel(Byte proficiencyLevel) {
        this.proficiencyLevel = proficiencyLevel;
    }

    public BigDecimal getYearsExperience() {
        return yearsExperience;
    }

    public void setYearsExperience(BigDecimal yearsExperience) {
        this.yearsExperience = yearsExperience;
    }

    public SkillEvidenceSource getEvidenceSource() {
        return evidenceSource;
    }

    public void setEvidenceSource(SkillEvidenceSource evidenceSource) {
        this.evidenceSource = evidenceSource;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
