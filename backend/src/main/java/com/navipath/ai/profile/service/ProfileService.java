package com.navipath.ai.profile.service;

import com.navipath.ai.auth.entity.JourneyType;
import com.navipath.ai.auth.entity.User;
import com.navipath.ai.auth.repository.UserRepository;
import com.navipath.ai.career.entity.Skill;
import com.navipath.ai.career.repository.SkillRepository;
import com.navipath.ai.common.exception.BadRequestException;
import com.navipath.ai.common.exception.ResourceNotFoundException;
import com.navipath.ai.profile.dto.*;
import com.navipath.ai.profile.entity.*;
import com.navipath.ai.profile.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class ProfileService {

    private final UserProfileRepository userProfileRepository;
    private final UserEducationRepository userEducationRepository;
    private final UserExperienceRepository userExperienceRepository;
    private final UserSkillRepository userSkillRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;

    public ProfileService(UserProfileRepository userProfileRepository,
                          UserEducationRepository userEducationRepository,
                          UserExperienceRepository userExperienceRepository,
                          UserSkillRepository userSkillRepository,
                          UserRepository userRepository,
                          SkillRepository skillRepository) {
        this.userProfileRepository = userProfileRepository;
        this.userEducationRepository = userEducationRepository;
        this.userExperienceRepository = userExperienceRepository;
        this.userSkillRepository = userSkillRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
    }

    @Transactional
    public ProfileDto getProfile(Long userId) {
        User user = findUserOrThrow(userId);
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseGet(() -> {
                    JourneyType initialJourney = user.getActiveJourney() != null ? user.getActiveJourney() : JourneyType.DISCOVER;
                    return userProfileRepository.save(new UserProfile(userId, initialJourney, UserProfile.defaultPersonaFor(initialJourney)));
                });
        return assembleProfileDto(userId, profile);
    }

    @Transactional
    public ProfileDto updateProfile(Long userId, UpdateProfileRequest req) {
        User user = findUserOrThrow(userId);
        JourneyType requestedJourney = parseEnum(JourneyType.class, req.getJourneyType(), "journeyType");

        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseGet(() -> {
                    JourneyType effective = requestedJourney != null ? requestedJourney
                            : (user.getActiveJourney() != null ? user.getActiveJourney() : JourneyType.DISCOVER);
                    return new UserProfile(userId, effective, UserProfile.defaultPersonaFor(effective));
                });

        if (requestedJourney != null) {
            profile.setJourneyType(requestedJourney);
            user.setActiveJourney(requestedJourney);
        }
        if (req.getPersonaStage() != null) {
            profile.setPersonaStage(parseEnum(PersonaStage.class, req.getPersonaStage(), "personaStage"));
        }
        if (req.getHeadline() != null) profile.setHeadline(trimToNull(req.getHeadline()));
        if (req.getCurrentRoleTitle() != null) profile.setCurrentRoleTitle(trimToNull(req.getCurrentRoleTitle()));
        if (req.getCurrentIndustry() != null) profile.setCurrentIndustry(trimToNull(req.getCurrentIndustry()));
        if (req.getTotalExperienceYears() != null) profile.setTotalExperienceYears(req.getTotalExperienceYears());
        if (req.getHighestEducationLevel() != null) {
            profile.setHighestEducationLevel(parseEnum(EducationLevel.class, req.getHighestEducationLevel(), "highestEducationLevel"));
        }
        if (req.getPrimaryDiscipline() != null) profile.setPrimaryDiscipline(trimToNull(req.getPrimaryDiscipline()));
        if (req.getInterestAreasSummary() != null) profile.setInterestAreasSummary(trimToNull(req.getInterestAreasSummary()));
        if (req.getWorkEnvironmentPref() != null) {
            profile.setWorkEnvironmentPref(parseEnum(WorkEnvironmentPref.class, req.getWorkEnvironmentPref(), "workEnvironmentPref"));
        }
        if (req.getWorkStylePref() != null) {
            profile.setWorkStylePref(parseEnum(WorkStylePref.class, req.getWorkStylePref(), "workStylePref"));
        }
        if (req.getCareerAspirationSummary() != null) profile.setCareerAspirationSummary(trimToNull(req.getCareerAspirationSummary()));
        if (req.getTargetRoleText() != null) profile.setTargetRoleText(trimToNull(req.getTargetRoleText()));
        if (req.getWeeklyHoursAvailable() != null) profile.setWeeklyHoursAvailable(req.getWeeklyHoursAvailable().byteValue());
        if (req.getLearningBudgetTier() != null) {
            profile.setLearningBudgetTier(parseEnum(LearningBudgetTier.class, req.getLearningBudgetTier(), "learningBudgetTier"));
        }
        if (req.getLearningModePref() != null) {
            profile.setLearningModePref(parseEnum(LearningModePref.class, req.getLearningModePref(), "learningModePref"));
        }
        if (req.getPreferredLanguage() != null && !req.getPreferredLanguage().isBlank()) {
            profile.setPreferredLanguage(req.getPreferredLanguage().trim());
        }
        if (req.getLocationPreference() != null) profile.setLocationPreference(trimToNull(req.getLocationPreference()));
        if (req.getTargetTimelineMonths() != null) profile.setTargetTimelineMonths(req.getTargetTimelineMonths().shortValue());

        if (Boolean.TRUE.equals(req.getConsentAccepted()) && !Boolean.TRUE.equals(user.getPrivacyConsentAccepted())) {
            user.setPrivacyConsentAccepted(Boolean.TRUE);
            user.setPrivacyConsentAt(Instant.now());
        }

        if (Boolean.TRUE.equals(req.getOnboardingCompleted()) && !Boolean.TRUE.equals(profile.getOnboardingCompleted())) {
            profile.setOnboardingCompleted(Boolean.TRUE);
            profile.setOnboardingCompletedAt(Instant.now());
        }

        if (req.getEducations() != null) {
            userEducationRepository.deleteByUserId(userId);
            for (EducationItemDto eduDto : req.getEducations()) {
                if (eduDto.getStartYear() != null && eduDto.getEndYear() != null && eduDto.getEndYear() < eduDto.getStartYear()) {
                    throw new BadRequestException("Education endYear must be greater than or equal to startYear.");
                }
                UserEducation edu = new UserEducation();
                edu.setUserId(userId);
                edu.setInstitutionName(eduDto.getInstitutionName().trim());
                edu.setDegreeOrQualification(eduDto.getDegreeOrQualification().trim());
                edu.setFieldOfStudy(trimToNull(eduDto.getFieldOfStudy()));
                edu.setEducationLevel(parseEnum(EducationLevel.class, eduDto.getEducationLevel(), "educationLevel"));
                edu.setStartYear(eduDto.getStartYear());
                edu.setEndYear(eduDto.getEndYear());
                edu.setIsCurrent(Boolean.TRUE.equals(eduDto.getIsCurrent()));
                edu.setGradeOrScore(trimToNull(eduDto.getGradeOrScore()));
                userEducationRepository.save(edu);
            }
        }

        if (req.getExperiences() != null) {
            userExperienceRepository.deleteByUserId(userId);
            for (ExperienceItemDto expDto : req.getExperiences()) {
                if (expDto.getEndDate() != null && expDto.getEndDate().isBefore(expDto.getStartDate())) {
                    throw new BadRequestException("Experience endDate must not precede startDate.");
                }
                UserExperience exp = new UserExperience();
                exp.setUserId(userId);
                exp.setJobTitle(expDto.getJobTitle().trim());
                exp.setOrganizationName(expDto.getOrganizationName().trim());
                exp.setIndustry(trimToNull(expDto.getIndustry()));
                if (expDto.getEmploymentType() != null) {
                    exp.setEmploymentType(parseEnum(EmploymentType.class, expDto.getEmploymentType(), "employmentType"));
                }
                exp.setStartDate(expDto.getStartDate());
                exp.setEndDate(expDto.getEndDate());
                exp.setIsCurrent(Boolean.TRUE.equals(expDto.getIsCurrent()));
                exp.setResponsibilitiesSummary(trimToNull(expDto.getResponsibilitiesSummary()));
                exp.setKeyAchievements(trimToNull(expDto.getKeyAchievements()));
                userExperienceRepository.save(exp);
            }
        }

        userRepository.save(user);
        profile = userProfileRepository.save(profile);
        return assembleProfileDto(userId, profile);
    }

    @Transactional(readOnly = true)
    public List<SkillItemDto> getUserSkills(Long userId) {
        findUserOrThrow(userId);
        return userSkillRepository.findByUserId(userId).stream()
                .map(SkillItemDto::fromEntity)
                .toList();
    }

    @Transactional
    public List<SkillItemDto> updateSkills(Long userId, BatchSkillsRequest req) {
        findUserOrThrow(userId);

        for (SkillItemDto item : req.getSkills()) {
            Skill catalogSkill = resolveCatalogSkill(item);
            String displayName = catalogSkill != null ? catalogSkill.getName() : item.getSkillName().trim();
            String normalizedName = catalogSkill != null ? catalogSkill.getSlug() : normalizeSkillName(displayName);

            int rawLevel = item.getProficiencyLevel() != null ? item.getProficiencyLevel() : 1;
            byte clampedLevel = (byte) Math.max(0, Math.min(4, rawLevel));

            UserSkill skill = userSkillRepository.findByUserIdAndNormalizedName(userId, normalizedName)
                    .orElseGet(() -> new UserSkill(
                            userId,
                            catalogSkill != null ? catalogSkill.getId() : null,
                            displayName,
                            normalizedName,
                            clampedLevel,
                            item.getYearsExperience(),
                            SkillEvidenceSource.SELF_REPORTED,
                            trimToNull(item.getNotes())
                    ));

            if (catalogSkill != null) {
                skill.setSkillId(catalogSkill.getId());
                skill.setSkillName(catalogSkill.getName());
            }
            skill.setProficiencyLevel(clampedLevel);
            skill.setYearsExperience(item.getYearsExperience());
            if (item.getNotes() != null) {
                skill.setNotes(trimToNull(item.getNotes()));
            }
            if (skill.getEvidenceSource() == null) {
                skill.setEvidenceSource(SkillEvidenceSource.SELF_REPORTED);
            }
            userSkillRepository.save(skill);
        }

        return userSkillRepository.findByUserId(userId).stream()
                .map(SkillItemDto::fromEntity)
                .toList();
    }

    private ProfileDto assembleProfileDto(Long userId, UserProfile profile) {
        List<SkillItemDto> skills = userSkillRepository.findByUserId(userId).stream()
                .map(SkillItemDto::fromEntity)
                .toList();
        List<EducationItemDto> educations = userEducationRepository.findByUserIdOrderByStartYearDesc(userId).stream()
                .map(EducationItemDto::fromEntity)
                .toList();
        List<ExperienceItemDto> experiences = userExperienceRepository.findByUserIdOrderByStartDateDesc(userId).stream()
                .map(ExperienceItemDto::fromEntity)
                .toList();
        return ProfileDto.fromEntity(profile, skills, educations, experiences);
    }

    private Skill resolveCatalogSkill(SkillItemDto item) {
        if (item.getSkillId() != null) {
            return skillRepository.findById(item.getSkillId())
                    .orElseThrow(() -> new BadRequestException("Referenced catalog skill not found: " + item.getSkillId()));
        }
        String rawName = item.getSkillName() != null ? item.getSkillName().trim() : "";
        if (rawName.isEmpty()) {
            return null;
        }
        String slugCandidate = normalizeSkillName(rawName);
        return skillRepository.findBySlug(slugCandidate)
                .or(() -> skillRepository.findByNameIgnoreCase(rawName))
                .orElse(null);
    }

    public static String normalizeSkillName(String raw) {
        String normalized = raw.trim().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        if (normalized.isEmpty()) {
            return raw.trim().toLowerCase(Locale.ROOT);
        }
        return normalized.length() > 120 ? normalized.substring(0, 120) : normalized;
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    private <E extends Enum<E>> E parseEnum(Class<E> enumType, String raw, String fieldName) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(enumType, raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid value for " + fieldName + ": " + raw);
        }
    }

    private String trimToNull(String val) {
        if (val == null) return null;
        String trimmed = val.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
