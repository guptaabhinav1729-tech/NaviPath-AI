package com.navipath.ai.profile.entity;

import com.navipath.ai.auth.entity.JourneyType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "user_profiles")
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "journey_type", nullable = false, length = 24)
    private JourneyType journeyType = JourneyType.DISCOVER;

    @Enumerated(EnumType.STRING)
    @Column(name = "persona_stage", nullable = false, length = 32)
    private PersonaStage personaStage = PersonaStage.COLLEGE_STUDENT;

    @Column(name = "headline", length = 160)
    private String headline;

    @Column(name = "current_role_title", length = 120)
    private String currentRoleTitle;

    @Column(name = "current_industry", length = 120)
    private String currentIndustry;

    @Column(name = "total_experience_years", precision = 4, scale = 1)
    private BigDecimal totalExperienceYears;

    @Enumerated(EnumType.STRING)
    @Column(name = "highest_education_level", length = 48)
    private EducationLevel highestEducationLevel;

    @Column(name = "primary_discipline", length = 120)
    private String primaryDiscipline;

    @Column(name = "interest_areas_summary", length = 500)
    private String interestAreasSummary;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_environment_pref", length = 24)
    private WorkEnvironmentPref workEnvironmentPref;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_style_pref", length = 32)
    private WorkStylePref workStylePref;

    @Column(name = "career_aspiration_summary", length = 500)
    private String careerAspirationSummary;

    @Column(name = "target_role_text", length = 160)
    private String targetRoleText;

    @Column(name = "weekly_hours_available")
    private Byte weeklyHoursAvailable;

    @Enumerated(EnumType.STRING)
    @Column(name = "learning_budget_tier", length = 24)
    private LearningBudgetTier learningBudgetTier;

    @Enumerated(EnumType.STRING)
    @Column(name = "learning_mode_pref", length = 24)
    private LearningModePref learningModePref;

    @Column(name = "preferred_language", nullable = false, length = 40)
    private String preferredLanguage = "English";

    @Column(name = "location_preference", length = 120)
    private String locationPreference;

    @Column(name = "target_timeline_months")
    private Short targetTimelineMonths;

    @Column(name = "onboarding_completed", nullable = false)
    private Boolean onboardingCompleted = Boolean.FALSE;

    @Column(name = "onboarding_completed_at")
    private Instant onboardingCompletedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public UserProfile() {
    }

    public UserProfile(Long userId, JourneyType journeyType, PersonaStage personaStage) {
        Instant now = Instant.now();
        this.userId = userId;
        this.journeyType = journeyType != null ? journeyType : JourneyType.DISCOVER;
        this.personaStage = personaStage != null ? personaStage : defaultPersonaFor(this.journeyType);
        this.preferredLanguage = "English";
        this.onboardingCompleted = Boolean.FALSE;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public static PersonaStage defaultPersonaFor(JourneyType journeyType) {
        if (journeyType == JourneyType.SWITCH || journeyType == JourneyType.ADVANCE) {
            return PersonaStage.EARLY_CAREER;
        }
        return PersonaStage.COLLEGE_STUDENT;
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        if (this.createdAt == null) this.createdAt = now;
        if (this.updatedAt == null) this.updatedAt = now;
        if (this.journeyType == null) this.journeyType = JourneyType.DISCOVER;
        if (this.personaStage == null) this.personaStage = defaultPersonaFor(this.journeyType);
        if (this.preferredLanguage == null || this.preferredLanguage.isBlank()) this.preferredLanguage = "English";
        if (this.onboardingCompleted == null) this.onboardingCompleted = Boolean.FALSE;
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

    public JourneyType getJourneyType() {
        return journeyType;
    }

    public void setJourneyType(JourneyType journeyType) {
        this.journeyType = journeyType;
    }

    public PersonaStage getPersonaStage() {
        return personaStage;
    }

    public void setPersonaStage(PersonaStage personaStage) {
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

    public EducationLevel getHighestEducationLevel() {
        return highestEducationLevel;
    }

    public void setHighestEducationLevel(EducationLevel highestEducationLevel) {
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

    public WorkEnvironmentPref getWorkEnvironmentPref() {
        return workEnvironmentPref;
    }

    public void setWorkEnvironmentPref(WorkEnvironmentPref workEnvironmentPref) {
        this.workEnvironmentPref = workEnvironmentPref;
    }

    public WorkStylePref getWorkStylePref() {
        return workStylePref;
    }

    public void setWorkStylePref(WorkStylePref workStylePref) {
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

    public Byte getWeeklyHoursAvailable() {
        return weeklyHoursAvailable;
    }

    public void setWeeklyHoursAvailable(Byte weeklyHoursAvailable) {
        this.weeklyHoursAvailable = weeklyHoursAvailable;
    }

    public LearningBudgetTier getLearningBudgetTier() {
        return learningBudgetTier;
    }

    public void setLearningBudgetTier(LearningBudgetTier learningBudgetTier) {
        this.learningBudgetTier = learningBudgetTier;
    }

    public LearningModePref getLearningModePref() {
        return learningModePref;
    }

    public void setLearningModePref(LearningModePref learningModePref) {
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

    public Short getTargetTimelineMonths() {
        return targetTimelineMonths;
    }

    public void setTargetTimelineMonths(Short targetTimelineMonths) {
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
