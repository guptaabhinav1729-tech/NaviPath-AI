package com.navipath.ai.career.service;

import com.navipath.ai.assessment.dto.AssessmentResultDto;
import com.navipath.ai.career.dto.CareerMatchDto;
import com.navipath.ai.career.entity.CareerDomain;
import com.navipath.ai.career.entity.CareerRole;
import com.navipath.ai.career.entity.CareerSector;
import com.navipath.ai.career.entity.RoleSkillRequirement;
import com.navipath.ai.career.entity.SupportTier;
import com.navipath.ai.career.repository.CareerDomainRepository;
import com.navipath.ai.career.repository.CareerSectorRepository;
import com.navipath.ai.career.repository.RoleSkillRequirementRepository;
import com.navipath.ai.career.repository.SkillRepository;
import com.navipath.ai.profile.dto.ProfileDto;
import com.navipath.ai.profile.dto.SkillItemDto;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class CareerMatchingEngine {

    private final CareerDomainRepository domainRepository;
    private final CareerSectorRepository sectorRepository;
    private final RoleSkillRequirementRepository requirementRepository;
    private final SkillRepository skillRepository;

    public CareerMatchingEngine(CareerDomainRepository domainRepository,
                                CareerSectorRepository sectorRepository,
                                RoleSkillRequirementRepository requirementRepository,
                                SkillRepository skillRepository) {
        this.domainRepository = domainRepository;
        this.sectorRepository = sectorRepository;
        this.requirementRepository = requirementRepository;
        this.skillRepository = skillRepository;
    }

    public List<CareerMatchDto> matchCareers(List<CareerRole> roles, ProfileDto profile, AssessmentResultDto assessment) {
        Map<Long, CareerDomain> domainMap = domainRepository.findAll().stream()
                .collect(Collectors.toMap(CareerDomain::getId, d -> d));
        Map<Long, CareerSector> sectorMap = sectorRepository.findAll().stream()
                .collect(Collectors.toMap(CareerSector::getId, s -> s));

        Map<Long, Integer> userSkillIdProficiency = new HashMap<>();
        Map<String, Integer> userSkillProficiency = new HashMap<>();
        if (profile != null && profile.getSkills() != null) {
            for (SkillItemDto s : profile.getSkills()) {
                int prof = s.getProficiencyLevel() != null ? s.getProficiencyLevel() : 0;
                if (s.getSkillId() != null) {
                    userSkillIdProficiency.merge(s.getSkillId(), prof, Math::max);
                }
                if (s.getSkillName() != null && !s.getSkillName().isBlank()) {
                    userSkillProficiency.merge(s.getSkillName().trim().toLowerCase(), prof, Math::max);
                }
                if (s.getNormalizedName() != null && !s.getNormalizedName().isBlank()) {
                    userSkillProficiency.merge(s.getNormalizedName().trim().toLowerCase(), prof, Math::max);
                }
            }
        }

        String userHolland = (assessment != null && assessment.getHollandCode() != null)
                ? assessment.getHollandCode().toUpperCase() : null;

        List<CareerMatchDto> matches = new ArrayList<>();

        for (CareerRole role : roles) {
            CareerDomain domain = domainMap.get(role.getDomainId());
            CareerSector sector = domain != null ? sectorMap.get(domain.getSectorId()) : null;
            boolean isExploratory = role.getSupportTier() == SupportTier.AI_EXPLORATORY;

            Double interestCompatibility = isExploratory
                    ? null
                    : calculateInterestCompatibility(userHolland, role.getPrimaryHollandCode());

            List<RoleSkillRequirement> requirements = requirementRepository.findByRoleId(role.getId());
            int totalReqs = requirements.size();
            int matchedCount = 0;
            int missingCount = 0;
            double skillPoints = 0.0;

            for (RoleSkillRequirement req : requirements) {
                String skillName = skillRepository.findById(req.getSkillId())
                        .map(s -> s.getName().trim().toLowerCase())
                        .orElse("");

                int userProf = req.getSkillId() != null && userSkillIdProficiency.containsKey(req.getSkillId())
                        ? userSkillIdProficiency.get(req.getSkillId())
                        : userSkillProficiency.getOrDefault(skillName, 0);
                if (userProf >= req.getRequiredProficiency()) {
                    matchedCount++;
                    skillPoints += 1.0;
                } else if (userProf > 0) {
                    skillPoints += (userProf / (double) req.getRequiredProficiency());
                } else {
                    missingCount++;
                }
            }

            double skillReadiness = totalReqs > 0
                    ? Math.round((skillPoints / totalReqs) * 100.0 * 10.0) / 10.0
                    : 65.0;

            double pathwayFeasibility = 80.0;
            if (profile != null && profile.getWeeklyHoursAvailable() != null && profile.getWeeklyHoursAvailable() >= 10) {
                pathwayFeasibility = 90.0;
            } else if (profile != null && profile.getWeeklyHoursAvailable() != null && profile.getWeeklyHoursAvailable() < 5) {
                pathwayFeasibility = 70.0;
            }

            String rationale = isExploratory
                    ? "Classified as AI_EXPLORATORY: numerical interest compatibility is withheld pending taxonomy validation."
                    : buildRationale(matchedCount, totalReqs, interestCompatibility);

            matches.add(new CareerMatchDto(
                    role.getId(),
                    role.getTitle(),
                    role.getSlug(),
                    sector != null ? sector.getName() : "General",
                    domain != null ? domain.getName() : "General",
                    role.getSupportTier() != null ? role.getSupportTier().name() : "FULLY_SUPPORTED",
                    role.getPrimaryHollandCode(),
                    interestCompatibility,
                    skillReadiness,
                    pathwayFeasibility,
                    matchedCount,
                    missingCount,
                    rationale
            ));
        }

        matches.sort((a, b) -> Double.compare(compositeScore(b), compositeScore(a)));
        return matches;
    }

    private double compositeScore(CareerMatchDto m) {
        double interest = m.getInterestCompatibility() != null ? m.getInterestCompatibility() : 50.0;
        double readiness = m.getSkillReadiness() != null ? m.getSkillReadiness() : 0.0;
        double feasibility = m.getPathwayFeasibility() != null ? m.getPathwayFeasibility() : 0.0;
        return interest * 0.4 + readiness * 0.4 + feasibility * 0.2;
    }

    private Double calculateInterestCompatibility(String userHolland, String roleHolland) {
        if (userHolland == null || roleHolland == null || roleHolland.isBlank()) {
            return null;
        }

        int matches = 0;
        for (char c : roleHolland.toUpperCase().toCharArray()) {
            if (userHolland.indexOf(c) >= 0) {
                matches++;
            }
        }

        return switch (matches) {
            case 3 -> 95.0;
            case 2 -> 80.0;
            case 1 -> 65.0;
            default -> 45.0;
        };
    }

    private String buildRationale(int matched, int total, Double interest) {
        if (total == 0) {
            return "Foundational career pathway with flexible entry competencies.";
        }
        String interestClause = interest != null ? (" with " + interest.intValue() + "% interest affinity.") : ".";
        if (matched == total) {
            return "Strong alignment: all core required competencies are currently demonstrated" + interestClause;
        }
        if (matched > 0) {
            return "Promising alignment: " + matched + " of " + total + " competencies demonstrated" + interestClause;
        }
        return "Growth pathway: foundational skills required to begin transition towards target competencies" + interestClause;
    }
}
