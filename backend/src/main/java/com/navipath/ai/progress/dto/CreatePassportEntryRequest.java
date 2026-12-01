package com.navipath.ai.progress.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreatePassportEntryRequest {

    @NotBlank(message = "Entry type is required")
    private String entryType;

    @NotBlank(message = "Title is required")
    @Size(max = 180, message = "Title must not exceed 180 characters")
    private String title;

    @Size(max = 800, message = "Summary must not exceed 800 characters")
    private String summary;

    @Size(max = 500, message = "Evidence URL must not exceed 500 characters")
    private String evidenceUrl;

    private Long relatedRoleId;
    private Long relatedSkillId;
    private Long relatedResourceId;

    public CreatePassportEntryRequest() {
    }

    public String getEntryType() { return entryType; }
    public void setEntryType(String entryType) { this.entryType = entryType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getEvidenceUrl() { return evidenceUrl; }
    public void setEvidenceUrl(String evidenceUrl) { this.evidenceUrl = evidenceUrl; }
    public Long getRelatedRoleId() { return relatedRoleId; }
    public void setRelatedRoleId(Long relatedRoleId) { this.relatedRoleId = relatedRoleId; }
    public Long getRelatedSkillId() { return relatedSkillId; }
    public void setRelatedSkillId(Long relatedSkillId) { this.relatedSkillId = relatedSkillId; }
    public Long getRelatedResourceId() { return relatedResourceId; }
    public void setRelatedResourceId(Long relatedResourceId) { this.relatedResourceId = relatedResourceId; }
}
