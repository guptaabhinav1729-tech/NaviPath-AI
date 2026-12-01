package com.navipath.ai.progress.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "career_passport_entries", indexes = {
    @Index(name = "idx_passport_user_tier_date", columnList = "user_id, competence_tier, recorded_at")
})
public class CareerPassportEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "related_role_id")
    private Long relatedRoleId;

    @Column(name = "related_skill_id")
    private Long relatedSkillId;

    @Column(name = "related_milestone_id")
    private Long relatedMilestoneId;

    @Column(name = "related_resource_id")
    private Long relatedResourceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", nullable = false, length = 36)
    private PassportEntryType entryType;

    @Enumerated(EnumType.STRING)
    @Column(name = "competence_tier", nullable = false, length = 36)
    private CompetenceTier competenceTier = CompetenceTier.SELF_REPORTED_ACTIVITY;

    @Column(name = "title", nullable = false, length = 180)
    private String title;

    @Column(name = "summary", length = 800)
    private String summary;

    @Column(name = "evidence_url", length = 500)
    private String evidenceUrl;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public CareerPassportEntry() {
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.competenceTier == null) this.competenceTier = CompetenceTier.SELF_REPORTED_ACTIVITY;
        if (this.recordedAt == null) this.recordedAt = now;
        if (this.createdAt == null) this.createdAt = now;
        if (this.updatedAt == null) this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getRelatedRoleId() { return relatedRoleId; }
    public void setRelatedRoleId(Long relatedRoleId) { this.relatedRoleId = relatedRoleId; }
    public Long getRelatedSkillId() { return relatedSkillId; }
    public void setRelatedSkillId(Long relatedSkillId) { this.relatedSkillId = relatedSkillId; }
    public Long getRelatedMilestoneId() { return relatedMilestoneId; }
    public void setRelatedMilestoneId(Long relatedMilestoneId) { this.relatedMilestoneId = relatedMilestoneId; }
    public Long getRelatedResourceId() { return relatedResourceId; }
    public void setRelatedResourceId(Long relatedResourceId) { this.relatedResourceId = relatedResourceId; }
    public PassportEntryType getEntryType() { return entryType; }
    public void setEntryType(PassportEntryType entryType) { this.entryType = entryType; }
    public CompetenceTier getCompetenceTier() { return competenceTier; }
    public void setCompetenceTier(CompetenceTier competenceTier) { this.competenceTier = competenceTier; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getEvidenceUrl() { return evidenceUrl; }
    public void setEvidenceUrl(String evidenceUrl) { this.evidenceUrl = evidenceUrl; }
    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
