package com.navipath.ai.progress.service;

import com.navipath.ai.assessment.dto.AssessmentResultDto;
import com.navipath.ai.assessment.service.AssessmentService;
import com.navipath.ai.auth.dto.UserDto;
import com.navipath.ai.auth.service.AuthService;
import com.navipath.ai.common.exception.BadRequestException;
import com.navipath.ai.goal.dto.GoalDto;
import com.navipath.ai.goal.service.GoalService;
import com.navipath.ai.learning.entity.ResourceCompletionStatus;
import com.navipath.ai.learning.repository.UserResourceBookmarkRepository;
import com.navipath.ai.profile.dto.SkillItemDto;
import com.navipath.ai.profile.service.ProfileService;
import com.navipath.ai.progress.dto.CreatePassportEntryRequest;
import com.navipath.ai.progress.dto.PassportDto;
import com.navipath.ai.progress.entity.CareerPassportEntry;
import com.navipath.ai.progress.entity.CompetenceTier;
import com.navipath.ai.progress.entity.PassportEntryType;
import com.navipath.ai.progress.repository.CareerPassportEntryRepository;
import com.navipath.ai.roadmap.dto.MilestoneDto;
import com.navipath.ai.roadmap.dto.RoadmapDto;
import com.navipath.ai.roadmap.service.RoadmapService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class PassportService {

    private final AuthService authService;
    private final ProfileService profileService;
    private final GoalService goalService;
    private final RoadmapService roadmapService;
    private final AssessmentService assessmentService;
    private final UserResourceBookmarkRepository bookmarkRepository;
    private final CareerPassportEntryRepository passportEntryRepository;

    public PassportService(AuthService authService,
                           ProfileService profileService,
                           GoalService goalService,
                           RoadmapService roadmapService,
                           AssessmentService assessmentService,
                           UserResourceBookmarkRepository bookmarkRepository,
                           CareerPassportEntryRepository passportEntryRepository) {
        this.authService = authService;
        this.profileService = profileService;
        this.goalService = goalService;
        this.roadmapService = roadmapService;
        this.assessmentService = assessmentService;
        this.bookmarkRepository = bookmarkRepository;
        this.passportEntryRepository = passportEntryRepository;
    }

    @Transactional(readOnly = true)
    public PassportDto getPassport(Long userId) {
        UserDto user = authService.getCurrentUser(userId);
        GoalDto activeGoal = goalService.getActiveGoal(userId);
        RoadmapDto activeRoadmap = roadmapService.getActiveRoadmap(userId);
        List<SkillItemDto> skills = profileService.getUserSkills(userId);

        String hollandCode = "N/A";
        try {
            AssessmentResultDto assessment = assessmentService.getLatestAssessment(userId);
            if (assessment != null && assessment.getHollandCode() != null) {
                hollandCode = assessment.getHollandCode();
            }
        } catch (Exception ignored) {
        }

        int completedMilestones = 0;
        int totalMilestones = 0;
        if (activeRoadmap != null && activeRoadmap.getMilestones() != null) {
            totalMilestones = activeRoadmap.getMilestones().size();
            completedMilestones = (int) activeRoadmap.getMilestones().stream()
                    .filter(MilestoneDto::isCompleted)
                    .count();
        }

        int bookmarksCount = (int) bookmarkRepository.countByUserIdAndIsBookmarkedTrue(userId);
        int manualLearningCompletionsCount = (int) bookmarkRepository.countByUserIdAndCompletionStatus(
                userId, ResourceCompletionStatus.MANUALLY_COMPLETED);

        List<CareerPassportEntry> rawEntries = passportEntryRepository.findByUserIdOrderByRecordedAtDesc(userId);
        int demonstratedCount = (int) rawEntries.stream()
                .filter(e -> e.getCompetenceTier() == CompetenceTier.DEMONSTRATED_PROJECT_COMPETENCE)
                .count();

        // Distinguish self-reported skills from evidenced/demonstrated competencies (FR-PROGRESS-003, DEC-008)
        List<String> selfReportedSkills = new ArrayList<>();
        List<String> evidencedCompetencies = new ArrayList<>();
        for (SkillItemDto s : skills) {
            int prof = s.getProficiencyLevel() != null ? s.getProficiencyLevel() : 0;
            String source = s.getEvidenceSource() != null ? s.getEvidenceSource() : "SELF_REPORTED";
            String label = s.getSkillName() + " (Level " + prof + "/4) [" + source + "]";
            if ("PROJECT_DEMONSTRATION".equals(source) || "CERTIFICATION".equals(source)) {
                evidencedCompetencies.add(label);
            } else {
                selfReportedSkills.add(label);
            }
        }
        for (CareerPassportEntry e : rawEntries) {
            if (e.getCompetenceTier() == CompetenceTier.DEMONSTRATED_PROJECT_COMPETENCE) {
                evidencedCompetencies.add(e.getTitle() + " [DEMONSTRATED_PROJECT_COMPETENCE]");
            }
        }

        List<PassportDto.PassportEntryDto> entries = rawEntries.stream()
                .map(PassportDto.PassportEntryDto::fromEntity)
                .toList();

        PassportDto passport = new PassportDto();
        passport.setUserId(userId);
        passport.setFullName(user.getFullName());
        passport.setEmail(user.getEmail());
        passport.setActiveJourney(user.getActiveJourney());
        passport.setActiveGoalTitle(activeGoal != null ? activeGoal.getTargetRoleTitle() : "No active goal set");
        passport.setHollandCode(hollandCode);
        passport.setCompletedMilestonesCount(completedMilestones);
        passport.setTotalMilestonesCount(totalMilestones);
        passport.setBookmarkedResourcesCount(bookmarksCount);
        passport.setManualLearningCompletionsCount(manualLearningCompletionsCount);
        passport.setDemonstratedProjectCompetenceCount(demonstratedCount);
        passport.setRecordedSkillsCount(skills.size());
        passport.setSelfReportedSkills(selfReportedSkills);
        passport.setVerifiedSkills(evidencedCompetencies);
        passport.setEntries(entries);
        passport.setPassportGeneratedAt(Instant.now());

        return passport;
    }

    @Transactional
    public PassportDto.PassportEntryDto addEntry(Long userId, CreatePassportEntryRequest req) {
        PassportEntryType entryType;
        try {
            entryType = PassportEntryType.valueOf(req.getEntryType().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid entryType: " + req.getEntryType());
        }

        CompetenceTier tier = switch (entryType) {
            case PRACTICAL_PROJECT -> CompetenceTier.DEMONSTRATED_PROJECT_COMPETENCE;
            case MANUAL_COURSE_COMPLETION -> CompetenceTier.MANUAL_LEARNING_COMPLETION;
            case MILESTONE_COMPLETED, SELF_REPORTED_SKILL_UPDATE, CERTIFICATION_SELF_REPORTED -> CompetenceTier.SELF_REPORTED_ACTIVITY;
        };

        Instant now = Instant.now();
        CareerPassportEntry entry = new CareerPassportEntry();
        entry.setUserId(userId);
        entry.setRelatedRoleId(req.getRelatedRoleId());
        entry.setRelatedSkillId(req.getRelatedSkillId());
        entry.setRelatedResourceId(req.getRelatedResourceId());
        entry.setEntryType(entryType);
        entry.setCompetenceTier(tier);
        entry.setTitle(req.getTitle().trim());
        entry.setSummary(req.getSummary() != null ? req.getSummary().trim() : null);
        entry.setEvidenceUrl(req.getEvidenceUrl() != null && !req.getEvidenceUrl().isBlank() ? req.getEvidenceUrl().trim() : null);
        entry.setRecordedAt(now);

        entry = passportEntryRepository.save(entry);
        return PassportDto.PassportEntryDto.fromEntity(entry);
    }
}
