package com.navipath.ai.roadmap.service;

import com.navipath.ai.career.entity.CareerRole;
import com.navipath.ai.career.entity.RoleSkillRequirement;
import com.navipath.ai.career.entity.Skill;
import com.navipath.ai.career.repository.CareerRoleRepository;
import com.navipath.ai.career.repository.RoleSkillRequirementRepository;
import com.navipath.ai.career.repository.SkillRepository;
import com.navipath.ai.common.exception.BadRequestException;
import com.navipath.ai.common.exception.ResourceNotFoundException;
import com.navipath.ai.goal.dto.CreateGoalRequest;
import com.navipath.ai.goal.dto.GoalDto;
import com.navipath.ai.goal.entity.GoalStatus;
import com.navipath.ai.goal.entity.UserGoal;
import com.navipath.ai.goal.repository.UserGoalRepository;
import com.navipath.ai.goal.service.GoalService;
import com.navipath.ai.learning.entity.LearningResourceSkill;
import com.navipath.ai.learning.repository.LearningResourceSkillRepository;
import com.navipath.ai.profile.entity.UserProfile;
import com.navipath.ai.profile.repository.UserProfileRepository;
import com.navipath.ai.progress.entity.CareerPassportEntry;
import com.navipath.ai.progress.entity.CompetenceTier;
import com.navipath.ai.progress.entity.PassportEntryType;
import com.navipath.ai.progress.repository.CareerPassportEntryRepository;
import com.navipath.ai.roadmap.dto.CompleteMilestoneRequest;
import com.navipath.ai.roadmap.dto.GenerateRoadmapRequest;
import com.navipath.ai.roadmap.dto.MilestoneDto;
import com.navipath.ai.roadmap.dto.RoadmapDto;
import com.navipath.ai.roadmap.entity.*;
import com.navipath.ai.roadmap.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoadmapService {

    private final UserRoadmapRepository roadmapRepository;
    private final RoadmapPhaseRepository phaseRepository;
    private final RoadmapMilestoneRepository milestoneRepository;
    private final MilestoneCompletionRecordRepository completionRecordRepository;
    private final CareerPassportEntryRepository passportEntryRepository;
    private final CareerRoleRepository roleRepository;
    private final UserGoalRepository goalRepository;
    private final GoalService goalService;
    private final UserProfileRepository userProfileRepository;
    private final RoleSkillRequirementRepository requirementRepository;
    private final SkillRepository skillRepository;
    private final LearningResourceSkillRepository resourceSkillRepository;

    public RoadmapService(UserRoadmapRepository roadmapRepository,
                          RoadmapPhaseRepository phaseRepository,
                          RoadmapMilestoneRepository milestoneRepository,
                          MilestoneCompletionRecordRepository completionRecordRepository,
                          CareerPassportEntryRepository passportEntryRepository,
                          CareerRoleRepository roleRepository,
                          UserGoalRepository goalRepository,
                          GoalService goalService,
                          UserProfileRepository userProfileRepository,
                          RoleSkillRequirementRepository requirementRepository,
                          SkillRepository skillRepository,
                          LearningResourceSkillRepository resourceSkillRepository) {
        this.roadmapRepository = roadmapRepository;
        this.phaseRepository = phaseRepository;
        this.milestoneRepository = milestoneRepository;
        this.completionRecordRepository = completionRecordRepository;
        this.passportEntryRepository = passportEntryRepository;
        this.roleRepository = roleRepository;
        this.goalRepository = goalRepository;
        this.goalService = goalService;
        this.userProfileRepository = userProfileRepository;
        this.requirementRepository = requirementRepository;
        this.skillRepository = skillRepository;
        this.resourceSkillRepository = resourceSkillRepository;
    }

    @Transactional(readOnly = true)
    public RoadmapDto getActiveRoadmap(Long userId) {
        Optional<UserGoal> activeGoal = goalRepository.findFirstByUserIdAndGoalStatusOrderByCreatedAtDesc(userId, GoalStatus.ACTIVE);
        if (activeGoal.isEmpty()) {
            return null;
        }
        UserGoal goal = activeGoal.get();
        return roadmapRepository.findFirstByCareerGoalIdAndRoadmapStatusOrderByVersionNumberDesc(goal.getId(), RoadmapStatus.ACTIVE)
                .map(r -> toRoadmapDto(r, goal.getUserId()))
                .orElse(null);
    }

    @Transactional
    public RoadmapDto generateRoadmap(Long userId, GenerateRoadmapRequest req) {
        CareerRole role = roleRepository.findById(req.getTargetRoleId())
                .orElseThrow(() -> new ResourceNotFoundException("Career role not found with id: " + req.getTargetRoleId()));

        UserGoal goal;
        if (req.getGoalId() != null) {
            goal = goalRepository.findById(req.getGoalId())
                    .filter(g -> g.getUserId().equals(userId))
                    .orElseThrow(() -> new ResourceNotFoundException("Career goal not found for user"));
        } else {
            GoalDto goalDto = goalService.createOrUpdateGoal(userId, new CreateGoalRequest(role.getId(), 6, "Goal for " + role.getTitle()));
            goal = goalRepository.findById(goalDto.getId()).orElseThrow();
        }

        List<UserRoadmap> priorVersions = roadmapRepository.findByCareerGoalIdOrderByVersionNumberDesc(goal.getId());
        int nextVersion = priorVersions.isEmpty() ? 1 : (priorVersions.get(0).getVersionNumber() + 1);
        for (UserRoadmap prior : priorVersions) {
            if (prior.getRoadmapStatus() == RoadmapStatus.ACTIVE) {
                prior.setRoadmapStatus(RoadmapStatus.PAUSED);
                roadmapRepository.save(prior);
            }
        }

        byte weeklyTarget = resolveWeeklyHoursTarget(userId, role);
        UserRoadmap roadmap = roadmapRepository.save(new UserRoadmap(
                goal.getId(),
                role.getId(),
                truncate("Personalized Pathway to " + role.getTitle(), 160),
                null,
                weeklyTarget,
                nextVersion
        ));

        RoadmapPhase phase1 = phaseRepository.save(new RoadmapPhase(
                roadmap.getId(), (short) 1,
                "Phase 1: Foundational Competencies",
                "Build core literacy and essential prerequisite skills.",
                null
        ));
        RoadmapPhase phase2 = phaseRepository.save(new RoadmapPhase(
                roadmap.getId(), (short) 2,
                "Phase 2: Applied Working Mastery",
                "Apply core domain tools and structured workflows.",
                null
        ));
        RoadmapPhase phase3 = phaseRepository.save(new RoadmapPhase(
                roadmap.getId(), (short) 3,
                "Phase 3: Portfolio Capstone & Verification",
                "Synthesize skills in an end-to-end demonstrated project.",
                null
        ));

        List<RoleSkillRequirement> requirements = requirementRepository.findByRoleIdOrderByPrerequisiteOrderAsc(role.getId());
        Map<Long, String> skillNames = skillRepository.findAll().stream()
                .collect(Collectors.toMap(Skill::getId, Skill::getName));
        Map<Long, Long> recommendedResourceBySkill = new HashMap<>();
        for (LearningResourceSkill lrs : resourceSkillRepository.findAll()) {
            recommendedResourceBySkill.putIfAbsent(lrs.getSkillId(), lrs.getResourceId());
        }

        List<RoadmapMilestone> milestones = new ArrayList<>();
        int p1Order = 1, p2Order = 1, p3Order = 1;
        int p1Hours = 0, p2Hours = 0, p3Hours = 0;

        if (requirements.isEmpty()) {
            milestones.add(new RoadmapMilestone(
                    phase1.getId(), null, null, (short) p1Order++, MilestoneType.CONCEPT_STUDY,
                    truncate("Foundational Orientation for " + role.getTitle(), 160),
                    "Complete structured orientation, review domain principles, and map core concepts.",
                    (short) 25
            ));
            p1Hours += 25;
            milestones.add(new RoadmapMilestone(
                    phase2.getId(), null, null, (short) p2Order++, MilestoneType.SKILL_PRACTICE,
                    "Applied Domain Practice Modules",
                    "Complete guided hands-on workflows and core practical exercises.",
                    (short) 45
            ));
            p2Hours += 45;
        } else {
            for (RoleSkillRequirement reqSkill : requirements) {
                String skillName = skillNames.getOrDefault(reqSkill.getSkillId(), "Skill #" + reqSkill.getSkillId());
                int orderHint = reqSkill.getPrerequisiteOrder() != null ? reqSkill.getPrerequisiteOrder() : 1;
                RoadmapPhase targetPhase = orderHint <= 1 ? phase1 : (orderHint == 2 ? phase2 : phase3);
                short msOrder = (short) (targetPhase == phase1 ? p1Order++ : (targetPhase == phase2 ? p2Order++ : p3Order++));
                MilestoneType msType = targetPhase == phase1 ? MilestoneType.COURSE_MODULE : MilestoneType.SKILL_PRACTICE;
                Long resourceId = recommendedResourceBySkill.get(reqSkill.getSkillId());
                short hours = (short) 30;
                if (targetPhase == phase1) p1Hours += hours;
                else if (targetPhase == phase2) p2Hours += hours;
                else p3Hours += hours;

                milestones.add(new RoadmapMilestone(
                        targetPhase.getId(),
                        reqSkill.getSkillId(),
                        resourceId,
                        msOrder,
                        msType,
                        truncate("Build " + skillName + " (Target Level " + reqSkill.getRequiredProficiency() + "/4)", 160),
                        truncate("Study foundational concepts, follow curated Learning Hub resources, and practice " + skillName + ".", 600),
                        hours
                ));
            }
        }

        milestones.add(new RoadmapMilestone(
                phase3.getId(),
                null,
                null,
                (short) p3Order,
                MilestoneType.PRACTICAL_PROJECT,
                truncate("Capstone Practical Project: " + role.getTitle(), 160),
                truncate("Design and complete an end-to-end portfolio demonstration verifying readiness for " + role.getTitle() + ".", 600),
                (short) 45
        ));
        p3Hours += 45;

        phase1.setEstimatedHours(p1Hours > 0 ? (short) Math.min(Short.MAX_VALUE, p1Hours) : null);
        phase2.setEstimatedHours(p2Hours > 0 ? (short) Math.min(Short.MAX_VALUE, p2Hours) : null);
        phase3.setEstimatedHours(p3Hours > 0 ? (short) Math.min(Short.MAX_VALUE, p3Hours) : null);
        phaseRepository.saveAll(List.of(phase1, phase2, phase3));

        milestoneRepository.saveAll(milestones);
        int totalHours = p1Hours + p2Hours + p3Hours;
        roadmap.setTotalEstimatedHours(totalHours > 0 ? (short) Math.min(Short.MAX_VALUE, totalHours) : null);
        roadmapRepository.save(roadmap);

        return toRoadmapDto(roadmap, userId);
    }

    @Transactional
    public MilestoneDto completeMilestone(Long userId, Long milestoneId, CompleteMilestoneRequest req) {
        RoadmapMilestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found with id: " + milestoneId));

        RoadmapPhase phase = phaseRepository.findById(milestone.getPhaseId())
                .orElseThrow(() -> new ResourceNotFoundException("Roadmap phase not found for milestone"));

        UserRoadmap roadmap = roadmapRepository.findById(phase.getRoadmapId())
                .orElseThrow(() -> new ResourceNotFoundException("Roadmap not found for milestone"));

        UserGoal goal = goalRepository.findById(roadmap.getCareerGoalId())
                .orElseThrow(() -> new ResourceNotFoundException("Career goal not found for roadmap"));

        if (!goal.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Milestone not found for authenticated user");
        }

        Instant now = Instant.now();
        milestone.setStatus(MilestoneStatus.COMPLETED);
        milestone.setCompletedAt(now);
        milestoneRepository.save(milestone);

        CompletionEvidenceType evidenceType = resolveEvidenceType(req != null ? req.getCompletionEvidenceType() : null);
        MilestoneCompletionRecord record = completionRecordRepository.findByMilestoneId(milestone.getId())
                .orElseGet(MilestoneCompletionRecord::new);
        record.setMilestoneId(milestone.getId());
        record.setCompletionEvidenceType(evidenceType);
        if (req != null) {
            record.setReflectionNotes(req.getReflectionNotes());
            record.setProjectArtifactSummary(req.getProjectArtifactSummary());
            record.setProjectReferenceUrl(req.getProjectReferenceUrl());
            record.setHoursSpent(req.getHoursSpent());
        }
        record.setCompletedAt(now);
        completionRecordRepository.save(record);

        if (!passportEntryRepository.existsByUserIdAndRelatedMilestoneId(userId, milestone.getId())) {
            CareerPassportEntry passportEntry = new CareerPassportEntry();
            passportEntry.setUserId(userId);
            passportEntry.setRelatedRoleId(roadmap.getTargetRoleId());
            passportEntry.setRelatedSkillId(milestone.getTargetSkillId());
            passportEntry.setRelatedMilestoneId(milestone.getId());
            passportEntry.setRelatedResourceId(milestone.getRecommendedResourceId());
            passportEntry.setEntryType(evidenceType == CompletionEvidenceType.PROJECT_DEMONSTRATED
                    ? PassportEntryType.PRACTICAL_PROJECT
                    : PassportEntryType.MILESTONE_COMPLETED);
            passportEntry.setCompetenceTier(mapCompetenceTier(evidenceType));
            passportEntry.setTitle(truncate(milestone.getTitle(), 180));
            passportEntry.setSummary(truncate(req != null && req.getProjectArtifactSummary() != null
                    ? req.getProjectArtifactSummary()
                    : milestone.getDescription(), 800));
            passportEntry.setEvidenceUrl(req != null ? req.getProjectReferenceUrl() : null);
            passportEntry.setRecordedAt(now);
            passportEntryRepository.save(passportEntry);
        }

        List<RoadmapPhase> phases = phaseRepository.findByRoadmapIdOrderByPhaseOrderAsc(roadmap.getId());
        List<Long> phaseIds = phases.stream().map(RoadmapPhase::getId).toList();
        List<RoadmapMilestone> allMilestones = phaseIds.isEmpty()
                ? List.of()
                : milestoneRepository.findByPhaseIdInOrderByMilestoneOrderAsc(phaseIds);
        if (!allMilestones.isEmpty() && allMilestones.stream().allMatch(m ->
                m.getStatus() == MilestoneStatus.COMPLETED || m.getStatus() == MilestoneStatus.SKIPPED)) {
            roadmap.setRoadmapStatus(RoadmapStatus.COMPLETED);
            roadmapRepository.save(roadmap);
        }

        String skillName = milestone.getTargetSkillId() != null
                ? skillRepository.findById(milestone.getTargetSkillId()).map(Skill::getName).orElse(null)
                : null;

        return MilestoneDto.fromEntity(milestone, phase, skillName);
    }

    private RoadmapDto toRoadmapDto(UserRoadmap roadmap, Long userId) {
        String roleTitle = roleRepository.findById(roadmap.getTargetRoleId())
                .map(CareerRole::getTitle)
                .orElse("Career Goal #" + roadmap.getTargetRoleId());

        List<RoadmapPhase> phases = phaseRepository.findByRoadmapIdOrderByPhaseOrderAsc(roadmap.getId());
        Map<Long, RoadmapPhase> phaseMap = phases.stream()
                .collect(Collectors.toMap(RoadmapPhase::getId, p -> p));
        List<Long> phaseIds = phases.stream().map(RoadmapPhase::getId).toList();

        List<RoadmapMilestone> milestones = phaseIds.isEmpty()
                ? List.of()
                : milestoneRepository.findByPhaseIdInOrderByMilestoneOrderAsc(phaseIds);

        milestones.sort(Comparator
                .comparing((RoadmapMilestone m) -> {
                    RoadmapPhase p = phaseMap.get(m.getPhaseId());
                    return p != null && p.getPhaseOrder() != null ? p.getPhaseOrder().intValue() : 0;
                })
                .thenComparing(m -> m.getMilestoneOrder() != null ? m.getMilestoneOrder().intValue() : 0));

        Map<Long, String> skillNames = skillRepository.findAll().stream()
                .collect(Collectors.toMap(Skill::getId, Skill::getName));

        List<MilestoneDto> milestoneDtos = milestones.stream().map(m -> {
            String sName = m.getTargetSkillId() != null ? skillNames.get(m.getTargetSkillId()) : null;
            return MilestoneDto.fromEntity(m, phaseMap.get(m.getPhaseId()), sName);
        }).toList();

        long completedCount = milestoneDtos.stream().filter(MilestoneDto::isCompleted).count();
        double progress = milestoneDtos.isEmpty() ? 0.0
                : Math.round(((double) completedCount / milestoneDtos.size()) * 100.0 * 10.0) / 10.0;

        return RoadmapDto.fromEntity(roadmap, userId, roleTitle, progress, milestoneDtos);
    }

    private byte resolveWeeklyHoursTarget(Long userId, CareerRole role) {
        Byte profileHours = userProfileRepository.findByUserId(userId)
                .map(UserProfile::getWeeklyHoursAvailable)
                .orElse(null);
        if (profileHours != null && profileHours > 0) {
            return (byte) Math.min(80, Math.max(1, profileHours));
        }
        return role.getRecommendedWeeklyHours() != null && role.getRecommendedWeeklyHours() > 0
                ? role.getRecommendedWeeklyHours()
                : (byte) 8;
    }

    private CompletionEvidenceType resolveEvidenceType(String raw) {
        if (raw == null || raw.isBlank()) return CompletionEvidenceType.SELF_REPORTED;
        try {
            return CompletionEvidenceType.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid completionEvidenceType: " + raw);
        }
    }

    private CompetenceTier mapCompetenceTier(CompletionEvidenceType evidenceType) {
        return switch (evidenceType) {
            case PROJECT_DEMONSTRATED -> CompetenceTier.DEMONSTRATED_PROJECT_COMPETENCE;
            case MANUAL_LEARNING_COMPLETION -> CompetenceTier.MANUAL_LEARNING_COMPLETION;
            case SELF_REPORTED -> CompetenceTier.SELF_REPORTED_ACTIVITY;
        };
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return "";
        return s.length() <= maxLen ? s : s.substring(0, maxLen);
    }
}
