package com.navipath.ai.profile.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public class UpdateProfileRequest {

    @JsonAlias("targetJourney")
    private String journeyType;

    private String personaStage;

    @Size(max = 160)
    private String headline;

    @JsonAlias("currentProfession")
    @Size(max = 120)
    private String currentRoleTitle;

    @JsonAlias("industry")
    @Size(max = 120)
    private String currentIndustry;

    @JsonAlias("yearsExperience")
    @DecimalMin("0.0")
    @DecimalMax("60.0")
    private BigDecimal totalExperienceYears;

    @JsonAlias("educationLevel")
    private String highestEducationLevel;

    @JsonAlias("academicDiscipline")
    @Size(max = 120)
    private String primaryDiscipline;

    @Size(max = 500)
    private String interestAreasSummary;

    private String workEnvironmentPref;
    private String workStylePref;

    @JsonAlias("careerAspirations")
    @Size(max = 500)
    private String careerAspirationSummary;

    @Size(max = 160)
    private String targetRoleText;

    @JsonAlias("weeklyLearningHours")
    @Min(1)
    @Max(80)
    private Integer weeklyHoursAvailable;

    private String learningBudgetTier;

    @JsonAlias("preferredLearningMode")
    private String learningModePref;

    @Size(max = 40)
    private String preferredLanguage;

    @Size(max = 120)
    private String locationPreference;

    @Min(1)
    @Max(120)
    private Integer targetTimelineMonths;

    private Boolean onboardingCompleted;
    private Boolean consentAccepted;

    @Valid
    private List<EducationItemDto> educations;

    @Valid
    private List<ExperienceItemDto> experiences;

    public UpdateProfileRequest() {
    }

    public String getJourneyType() {
        return journeyType;
    }

    public void setJourneyType(String journeyType) {
        this.journeyType = journeyType;
    }

    public String getPersonaStage() {
        return personaStage;
    }

    public void setPersonaStage(String personaStage) {
        this.personaStage = personaStage;
    }

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public String getCurrentRoleTitle() {
        return currentRoleTitle;
    }

    public void setCurrentRoleTitle(String currentRoleTitle) {
        this.currentRoleTitle = currentRoleTitle;
    }

    public String getCurrentIndustry() {
        return currentIndustry;
    }

    public void setCurrentIndustry(String currentIndustry) {
        this.currentIndustry = currentIndustry;
    }

    public BigDecimal getTotalExperienceYears() {
        return totalExperienceYears;
    }

    public void setTotalExperienceYears(BigDecimal totalExperienceYears) {
        this.totalExperienceYears = totalExperienceYears;
    }

    public String getHighestEducationLevel() {
        return highestEducationLevel;
    }

    public void setHighestEducationLevel(String highestEducationLevel) {
        this.highestEducationLevel = highestEducationLevel;
    }

    public String getPrimaryDiscipline() {
        return primaryDiscipline;
    }

    public void setPrimaryDiscipline(String primaryDiscipline) {
        this.primaryDiscipline = primaryDiscipline;
    }

    public String getInterestAreasSummary() {
        return interestAreasSummary;
    }

    public void setInterestAreasSummary(String interestAreasSummary) {
        this.interestAreasSummary = interestAreasSummary;
    }

    public String getWorkEnvironmentPref() {
        return workEnvironmentPref;
    }

    public void setWorkEnvironmentPref(String workEnvironmentPref) {
        this.workEnvironmentPref = workEnvironmentPref;
    }

    public String getWorkStylePref() {
        return workStylePref;
    }

    public void setWorkStylePref(String workStylePref) {
        this.workStylePref = workStylePref;
    }

    public String getCareerAspirationSummary() {
        return careerAspirationSummary;
    }

    public void setCareerAspirationSummary(String careerAspirationSummary) {
        this.careerAspirationSummary = careerAspirationSummary;
    }

    public String getTargetRoleText() {
        return targetRoleText;
    }

    public void setTargetRoleText(String targetRoleText) {
        this.targetRoleText = targetRoleText;
    }

    public Integer getWeeklyHoursAvailable() {
        return weeklyHoursAvailable;
    }

    public void setWeeklyHoursAvailable(Integer weeklyHoursAvailable) {
        this.weeklyHoursAvailable = weeklyHoursAvailable;
    }

    public String getLearningBudgetTier() {
        return learningBudgetTier;
    }

    public void setLearningBudgetTier(String learningBudgetTier) {
        this.learningBudgetTier = learningBudgetTier;
    }

    public String getLearningModePref() {
        return learningModePref;
    }

    public void setLearningModePref(String learningModePref) {
        this.learningModePref = learningModePref;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }

    public String getLocationPreference() {
        return locationPreference;
    }

    public void setLocationPreference(String locationPreference) {
        this.locationPreference = locationPreference;
    }

    public Integer getTargetTimelineMonths() {
        return targetTimelineMonths;
    }

    public void setTargetTimelineMonths(Integer targetTimelineMonths) {
        this.targetTimelineMonths = targetTimelineMonths;
    }

    public Boolean getOnboardingCompleted() {
        return onboardingCompleted;
    }

    public void setOnboardingCompleted(Boolean onboardingCompleted) {
        this.onboardingCompleted = onboardingCompleted;
    }

    public Boolean getConsentAccepted() {
        return consentAccepted;
    }

    public void setConsentAccepted(Boolean consentAccepted) {
        this.consentAccepted = consentAccepted;
    }

    public List<EducationItemDto> getEducations() {
        return educations;
    }

    public void setEducations(List<EducationItemDto> educations) {
        this.educations = educations;
    }

    public List<ExperienceItemDto> getExperiences() {
        return experiences;
    }

    public void setExperiences(List<ExperienceItemDto> experiences) {
        this.experiences = experiences;
    }
}
