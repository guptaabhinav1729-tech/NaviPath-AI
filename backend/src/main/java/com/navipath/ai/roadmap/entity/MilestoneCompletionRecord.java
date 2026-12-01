package com.navipath.ai.roadmap.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "milestone_completion_records", uniqueConstraints = {
    @UniqueConstraint(name = "uk_milestone_completion_milestone", columnNames = {"milestone_id"})
})
public class MilestoneCompletionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "milestone_id", nullable = false, unique = true)
    private Long milestoneId;

    @Enumerated(EnumType.STRING)
    @Column(name = "completion_evidence_type", nullable = false, length = 32)
    private CompletionEvidenceType completionEvidenceType = CompletionEvidenceType.SELF_REPORTED;

    @Column(name = "reflection_notes", length = 600)
    private String reflectionNotes;

    @Column(name = "project_artifact_summary", length = 500)
    private String projectArtifactSummary;

    @Column(name = "project_reference_url", length = 500)
    private String projectReferenceUrl;

    @Column(name = "hours_spent", precision = 5, scale = 1)
    private BigDecimal hoursSpent;

    @Column(name = "completed_at", nullable = false)
    private Instant completedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public MilestoneCompletionRecord() {
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.completionEvidenceType == null) this.completionEvidenceType = CompletionEvidenceType.SELF_REPORTED;
        if (this.completedAt == null) this.completedAt = now;
        if (this.createdAt == null) this.createdAt = now;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getMilestoneId() { return milestoneId; }
    public void setMilestoneId(Long milestoneId) { this.milestoneId = milestoneId; }
    public CompletionEvidenceType getCompletionEvidenceType() { return completionEvidenceType; }
    public void setCompletionEvidenceType(CompletionEvidenceType completionEvidenceType) { this.completionEvidenceType = completionEvidenceType; }
    public String getReflectionNotes() { return reflectionNotes; }
    public void setReflectionNotes(String reflectionNotes) { this.reflectionNotes = reflectionNotes; }
    public String getProjectArtifactSummary() { return projectArtifactSummary; }
    public void setProjectArtifactSummary(String projectArtifactSummary) { this.projectArtifactSummary = projectArtifactSummary; }
    public String getProjectReferenceUrl() { return projectReferenceUrl; }
    public void setProjectReferenceUrl(String projectReferenceUrl) { this.projectReferenceUrl = projectReferenceUrl; }
    public BigDecimal getHoursSpent() { return hoursSpent; }
    public void setHoursSpent(BigDecimal hoursSpent) { this.hoursSpent = hoursSpent; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
