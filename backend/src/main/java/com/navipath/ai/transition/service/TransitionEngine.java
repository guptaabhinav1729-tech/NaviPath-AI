package com.navipath.ai.transition.service;

import com.navipath.ai.career.entity.CareerRole;
import com.navipath.ai.career.entity.RoleSkillRequirement;
import com.navipath.ai.career.entity.Skill;
import com.navipath.ai.career.repository.RoleSkillRequirementRepository;
import com.navipath.ai.career.repository.SkillRepository;
import com.navipath.ai.profile.dto.SkillItemDto;
import com.navipath.ai.transition.dto.TransitionAnalysisDto;
import com.navipath.ai.transition.dto.TransitionAnalysisDto.SkillComparisonItem;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class TransitionEngine {

    private final RoleSkillRequirementRepository requirementRepository;
    private final SkillRepository skillRepository;

    public TransitionEngine(RoleSkillRequirementRepository requirementRepository,
                            SkillRepository skillRepository) {
        this.requirementRepository = requirementRepository;
        this.skillRepository = skillRepository;
    }

    public TransitionAnalysisDto analyzeTransition(CareerRole targetRole,
                                                   String currentProfession,
                                                   String transitionType,
                                                   List<SkillItemDto> userSkills,
                                                   Integer weeklyHours) {
        Map<Long, Integer> userSkillIdProfMap = new HashMap<>();
        Map<String, Integer> userProfMap = new HashMap<>();
        if (userSkills != null) {
            for (SkillItemDto s : userSkills) {
                int prof = s.getProficiencyLevel() != null ? s.getProficiencyLevel() : 0;
                if (s.getSkillId() != null) {
                    userSkillIdProfMap.merge(s.getSkillId(), prof, Math::max);
                }
                if (s.getSkillName() != null && !s.getSkillName().isBlank()) {
                    userProfMap.merge(s.getSkillName().trim().toLowerCase(), prof, Math::max);
                }
                if (s.getNormalizedName() != null && !s.getNormalizedName().isBlank()) {
                    userProfMap.merge(s.getNormalizedName().trim().toLowerCase(), prof, Math::max);
                }
            }
        }

        List<RoleSkillRequirement> requirements = requirementRepository.findByRoleIdOrderByPrerequisiteOrderAsc(targetRole.getId());

        List<SkillComparisonItem> transferable = new ArrayList<>();
        List<SkillComparisonItem> improvable = new ArrayList<>();
        List<SkillComparisonItem> missing = new ArrayList<>();

        int priorityCounter = 1;
        for (RoleSkillRequirement req : requirements) {
            String skillName = skillRepository.findById(req.getSkillId())
                    .map(Skill::getName)
                    .orElse("Skill #" + req.getSkillId());

            int userProf = req.getSkillId() != null && userSkillIdProfMap.containsKey(req.getSkillId())
                    ? userSkillIdProfMap.get(req.getSkillId())
                    : userProfMap.getOrDefault(skillName.trim().toLowerCase(), 0);
            SkillComparisonItem item = new SkillComparisonItem(
                    skillName,
                    userProf,
                    req.getRequiredProficiency(),
                    req.getRequirementPriority() != null ? req.getRequirementPriority().name() : "ESSENTIAL",
                    req.getPrerequisiteOrder() != null ? req.getPrerequisiteOrder() : priorityCounter++
            );

            if (userProf >= req.getRequiredProficiency()) {
                transferable.add(item);
            } else if (userProf > 0) {
                improvable.add(item);
            } else {
                missing.add(item);
            }
        }

        int total = requirements.size();
        double readiness = 0.0;
        if (total > 0) {
            double points = transferable.size() + (improvable.size() * 0.5);
            readiness = Math.round((points / total) * 100.0 * 10.0) / 10.0;
        } else {
            readiness = 80.0;
        }

        // Estimate transition timeline based on gaps and weekly hours
        int gapCount = missing.size() + improvable.size();
        int hours = (weeklyHours != null && weeklyHours > 0) ? weeklyHours : 10;
        int estimatedMonths = Math.max(2, Math.min(24, (int) Math.ceil((gapCount * 40.0) / (hours * 4.0))));

        TransitionAnalysisDto dto = new TransitionAnalysisDto();
        dto.setTargetRoleId(targetRole.getId());
        dto.setTargetRoleTitle(targetRole.getTitle());
        dto.setCurrentProfessionOrRole(currentProfession != null ? currentProfession : "Current Role");
        dto.setTransitionType(transitionType != null ? transitionType.toUpperCase() : "SWITCH");
        dto.setOverallReadinessPercent(readiness);
        dto.setEstimatedTransitionMonths(estimatedMonths);
        dto.setTransferableSkills(transferable);
        dto.setImprovableSkills(improvable);
        dto.setMissingSkills(missing);

        String summary = String.format(
                "You demonstrate %d transferable skill(s) with an overall readiness coverage of %.1f%%. Target transition roadmap focuses on %d skill gap(s) over an estimated %d month(s).",
                transferable.size(), readiness, gapCount, estimatedMonths
        );
        dto.setGuidanceSummary(summary);

        return dto;
    }
}
