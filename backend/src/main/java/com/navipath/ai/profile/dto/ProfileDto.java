package com.navipath.ai.profile.dto;

import com.navipath.ai.profile.entity.UserProfile;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class ProfileDto {

    private Long id;
    private Long userId;
    private String journeyType;
    private String personaStage;
    private String headline;
    private String currentRoleTitle;
    private String currentIndustry;
    private BigDecimal totalExperienceYears;
    private String highestEducationLevel;
    private String primaryDiscipline;
    private String interestAreasSummary;
    private String workEnvironmentPref;
    private String workStylePref;
    private String careerAspirationSummary;
    private String targetRoleText;
    private Integer weeklyHoursAvailable;
    private String learningBudgetTier;
    private String learningModePref;
    private String preferredLanguage;
    private String locationPreference;
    private Integer targetTimelineMonths;
    private Boolean onboardingCompleted;
    private Instant onboardingCompletedAt;
    private List<SkillItemDto> skills;
    private List<EducationItemDto> educations;
    private List<ExperienceItemDto> experiences;
    private Instant createdAt;
    private Instant updatedAt;

    public ProfileDto() {
    }

    public static ProfileDto fromEntity(UserProfile profile,
                                        List<SkillItemDto> skills,
                                        List<EducationItemDto> educations,
                                        List<ExperienceItemDto> experiences) {
        if (profile == null) return null;
        ProfileDto dto = new ProfileDto();
        dto.setId(profile.getId());
        dto.setUserId(profile.getUserId());
        dto.setJourneyType(profile.getJourneyType() != null ? profile.getJourneyType().name() : null);
        dto.setPersonaStage(profile.getPersonaStage() != null ? profile.getPersonaStage().name() : null);
        dto.setHeadline(profile.getHeadline());
        dto.setCurrentRoleTitle(profile.getCurrentRoleTitle());
        dto.setCurrentIndustry(profile.getCurrentIndustry());
        dto.setTotalExperienceYears(profile.getTotalExperienceYears());
        dto.setHighestEducationLevel(profile.getHighestEducationLevel() != null ? profile.getHighestEducationLevel().name() : null);
        dto.setPrimaryDiscipline(profile.getPrimaryDiscipline());
        dto.setInterestAreasSummary(profile.getInterestAreasSummary());
        dto.setWorkEnvironmentPref(profile.getWorkEnvironmentPref() != null ? profile.getWorkEnvironmentPref().name() : null);
        dto.setWorkStylePref(profile.getWorkStylePref() != null ? profile.getWorkStylePref().name() : null);
        dto.setCareerAspirationSummary(profile.getCareerAspirationSummary());
        dto.setTargetRoleText(profile.getTargetRoleText());
        dto.setWeeklyHoursAvailable(profile.getWeeklyHoursAvailable() != null ? profile.getWeeklyHoursAvailable().intValue() : null);
        dto.setLearningBudgetTier(profile.getLearningBudgetTier() != null ? profile.getLearningBudgetTier().name() : null);
        dto.setLearningModePref(profile.getLearningModePref() != null ? profile.getLearningModePref().name() : null);
        dto.setPreferredLanguage(profile.getPreferredLanguage());
        dto.setLocationPreference(profile.getLocationPreference());
        dto.setTargetTimelineMonths(profile.getTargetTimelineMonths() != null ? profile.getTargetTimelineMonths().intValue() : null);
        dto.setOnboardingCompleted(profile.getOnboardingCompleted());
        dto.setOnboardingCompletedAt(profile.getOnboardingCompletedAt());
        dto.setSkills(skills);
        dto.setEducations(educations);
        dto.setExperiences(experiences);
        dto.setCreatedAt(profile.getCreatedAt());
        dto.setUpdatedAt(profile.getUpdatedAt());
        return dto;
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

    public Instant getOnboardingCompletedAt() {
        return onboardingCompletedAt;
    }

    public void setOnboardingCompletedAt(Instant onboardingCompletedAt) {
        this.onboardingCompletedAt = onboardingCompletedAt;
    }

    public List<SkillItemDto> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillItemDto> skills) {
        this.skills = skills;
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
