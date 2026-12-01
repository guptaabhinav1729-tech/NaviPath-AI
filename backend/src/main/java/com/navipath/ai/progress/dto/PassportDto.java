package com.navipath.ai.progress.dto;

import com.navipath.ai.progress.entity.CareerPassportEntry;
import java.time.Instant;
import java.util.List;

public class PassportDto {

    private Long userId;
    private String fullName;
    private String email;
    private String activeJourney;
    private String activeGoalTitle;
    private String hollandCode;
    private int completedMilestonesCount;
    private int totalMilestonesCount;
    private int bookmarkedResourcesCount;
    private int manualLearningCompletionsCount;
    private int demonstratedProjectCompetenceCount;
    private int recordedSkillsCount;
    private List<String> selfReportedSkills;
    private List<String> verifiedSkills;
    private List<PassportEntryDto> entries;
    private Instant passportGeneratedAt = Instant.now();

    public PassportDto() {
    }

    public static class PassportEntryDto {
        private Long id;
        private String entryType;
        private String competenceTier;
        private String title;
        private String summary;
        private String evidenceUrl;
        private Instant recordedAt;

        public PassportEntryDto() {
        }

        public static PassportEntryDto fromEntity(CareerPassportEntry e) {
            PassportEntryDto dto = new PassportEntryDto();
            dto.setId(e.getId());
            dto.setEntryType(e.getEntryType() != null ? e.getEntryType().name() : null);
            dto.setCompetenceTier(e.getCompetenceTier() != null ? e.getCompetenceTier().name() : null);
            dto.setTitle(e.getTitle());
            dto.setSummary(e.getSummary());
            dto.setEvidenceUrl(e.getEvidenceUrl());
            dto.setRecordedAt(e.getRecordedAt());
            return dto;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getEntryType() { return entryType; }
        public void setEntryType(String entryType) { this.entryType = entryType; }
        public String getCompetenceTier() { return competenceTier; }
        public void setCompetenceTier(String competenceTier) { this.competenceTier = competenceTier; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getSummary() { return summary; }
        public void setSummary(String summary) { this.summary = summary; }
        public String getEvidenceUrl() { return evidenceUrl; }
        public void setEvidenceUrl(String evidenceUrl) { this.evidenceUrl = evidenceUrl; }
        public Instant getRecordedAt() { return recordedAt; }
        public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getActiveJourney() { return activeJourney; }
    public void setActiveJourney(String activeJourney) { this.activeJourney = activeJourney; }
    public String getActiveGoalTitle() { return activeGoalTitle; }
    public void setActiveGoalTitle(String activeGoalTitle) { this.activeGoalTitle = activeGoalTitle; }
    public String getHollandCode() { return hollandCode; }
    public void setHollandCode(String hollandCode) { this.hollandCode = hollandCode; }
    public int getCompletedMilestonesCount() { return completedMilestonesCount; }
    public void setCompletedMilestonesCount(int completedMilestonesCount) { this.completedMilestonesCount = completedMilestonesCount; }
    public int getTotalMilestonesCount() { return totalMilestonesCount; }
    public void setTotalMilestonesCount(int totalMilestonesCount) { this.totalMilestonesCount = totalMilestonesCount; }
    public int getBookmarkedResourcesCount() { return bookmarkedResourcesCount; }
    public void setBookmarkedResourcesCount(int bookmarkedResourcesCount) { this.bookmarkedResourcesCount = bookmarkedResourcesCount; }
    public int getManualLearningCompletionsCount() { return manualLearningCompletionsCount; }
    public void setManualLearningCompletionsCount(int manualLearningCompletionsCount) { this.manualLearningCompletionsCount = manualLearningCompletionsCount; }
    public int getDemonstratedProjectCompetenceCount() { return demonstratedProjectCompetenceCount; }
    public void setDemonstratedProjectCompetenceCount(int demonstratedProjectCompetenceCount) { this.demonstratedProjectCompetenceCount = demonstratedProjectCompetenceCount; }
    public int getRecordedSkillsCount() { return recordedSkillsCount; }
    public void setRecordedSkillsCount(int recordedSkillsCount) { this.recordedSkillsCount = recordedSkillsCount; }
    public List<String> getSelfReportedSkills() { return selfReportedSkills; }
    public void setSelfReportedSkills(List<String> selfReportedSkills) { this.selfReportedSkills = selfReportedSkills; }
    public List<String> getVerifiedSkills() { return verifiedSkills; }
    public void setVerifiedSkills(List<String> verifiedSkills) { this.verifiedSkills = verifiedSkills; }
    public List<PassportEntryDto> getEntries() { return entries; }
    public void setEntries(List<PassportEntryDto> entries) { this.entries = entries; }
    public Instant getPassportGeneratedAt() { return passportGeneratedAt; }
    public void setPassportGeneratedAt(Instant passportGeneratedAt) { this.passportGeneratedAt = passportGeneratedAt; }
}
