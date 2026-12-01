package com.navipath.ai.roadmap.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class CompleteMilestoneRequest {

    private String completionEvidenceType;

    @Size(max = 600, message = "Reflection notes must not exceed 600 characters")
    private String reflectionNotes;

    @Size(max = 500, message = "Project artifact summary must not exceed 500 characters")
    private String projectArtifactSummary;

    @Size(max = 500, message = "Project reference URL must not exceed 500 characters")
    private String projectReferenceUrl;

    @DecimalMin(value = "0.0", message = "Hours spent must be non-negative")
    @DecimalMax(value = "2000.0", message = "Hours spent must not exceed 2000")
    private BigDecimal hoursSpent;

    public CompleteMilestoneRequest() {
    }

    public String getCompletionEvidenceType() { return completionEvidenceType; }
    public void setCompletionEvidenceType(String completionEvidenceType) { this.completionEvidenceType = completionEvidenceType; }
    public String getReflectionNotes() { return reflectionNotes; }
    public void setReflectionNotes(String reflectionNotes) { this.reflectionNotes = reflectionNotes; }
    public String getProjectArtifactSummary() { return projectArtifactSummary; }
    public void setProjectArtifactSummary(String projectArtifactSummary) { this.projectArtifactSummary = projectArtifactSummary; }
    public String getProjectReferenceUrl() { return projectReferenceUrl; }
    public void setProjectReferenceUrl(String projectReferenceUrl) { this.projectReferenceUrl = projectReferenceUrl; }
    public BigDecimal getHoursSpent() { return hoursSpent; }
    public void setHoursSpent(BigDecimal hoursSpent) { this.hoursSpent = hoursSpent; }
}
