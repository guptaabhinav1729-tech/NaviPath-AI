package com.navipath.ai.career.service;

import com.navipath.ai.assessment.dto.AssessmentResultDto;
import com.navipath.ai.assessment.service.AssessmentService;
import com.navipath.ai.career.dto.*;
import com.navipath.ai.career.entity.*;
import com.navipath.ai.career.repository.*;
import com.navipath.ai.common.exception.BadRequestException;
import com.navipath.ai.common.exception.ResourceNotFoundException;
import com.navipath.ai.profile.dto.ProfileDto;
import com.navipath.ai.profile.service.ProfileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CareerService {

    private final CareerSectorRepository sectorRepository;
    private final CareerDomainRepository domainRepository;
    private final CareerRoleRepository roleRepository;
    private final SkillRepository skillRepository;
    private final RoleSkillRequirementRepository requirementRepository;
    private final CareerMatchingEngine matchingEngine;
    private final ProfileService profileService;
    private final AssessmentService assessmentService;

    public CareerService(CareerSectorRepository sectorRepository,
                         CareerDomainRepository domainRepository,
                         CareerRoleRepository roleRepository,
                         SkillRepository skillRepository,
                         RoleSkillRequirementRepository requirementRepository,
                         CareerMatchingEngine matchingEngine,
                         ProfileService profileService,
                         AssessmentService assessmentService) {
        this.sectorRepository = sectorRepository;
        this.domainRepository = domainRepository;
        this.roleRepository = roleRepository;
        this.skillRepository = skillRepository;
        this.requirementRepository = requirementRepository;
        this.matchingEngine = matchingEngine;
        this.profileService = profileService;
        this.assessmentService = assessmentService;
    }

    @Transactional(readOnly = true)
    public List<SectorDto> getAllSectors() {
        return sectorRepository.findByIsActiveTrueOrderByDisplayOrderAsc().stream().map(SectorDto::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public List<DomainDto> getDomainsBySector(Long sectorId) {
        if (sectorId == null) {
            return domainRepository.findByIsActiveTrueOrderBySectorIdAscDisplayOrderAsc().stream()
                    .map(DomainDto::fromEntity)
                    .toList();
        }
        return domainRepository.findBySectorIdAndIsActiveTrueOrderByDisplayOrderAsc(sectorId).stream()
                .map(DomainDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SkillDto> getSkillsCatalog() {
        return skillRepository.findByIsActiveTrueOrderByNameAsc().stream()
                .map(SkillDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RoleDetailDto> compareRoles(List<Long> roleIds) {
        if (roleIds == null) {
            throw new BadRequestException("Provide 2 or 3 career role IDs to compare.");
        }
        List<Long> distinctIds = roleIds.stream().filter(Objects::nonNull).distinct().toList();
        if (distinctIds.size() < 2 || distinctIds.size() > 3) {
            throw new BadRequestException("Career comparison supports between 2 and 3 distinct role IDs.");
        }
        return distinctIds.stream().map(this::getRoleById).toList();
    }

    @Transactional(readOnly = true)
    public List<RoleSummaryDto> searchRoles(Long domainId, String search) {
        return roleRepository.searchRoles(domainId, search).stream()
                .map(RoleSummaryDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public RoleDetailDto getRoleById(Long roleId) {
        CareerRole role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Career role not found with id: " + roleId));

        CareerDomain domain = domainRepository.findById(role.getDomainId()).orElse(null);
        CareerSector sector = (domain != null) ? sectorRepository.findById(domain.getSectorId()).orElse(null) : null;

        List<RoleSkillRequirement> requirements = requirementRepository.findByRoleIdOrderByPrerequisiteOrderAsc(role.getId());
        List<RoleSkillDto> skillDtos = new ArrayList<>();

        for (RoleSkillRequirement req : requirements) {
            skillRepository.findById(req.getSkillId()).ifPresent(s -> {
                skillDtos.add(new RoleSkillDto(
                        s.getId(),
                        s.getName(),
                        s.getSkillCategory() != null ? s.getSkillCategory().name() : "TECHNICAL",
                        req.getRequiredProficiency() != null ? req.getRequiredProficiency().intValue() : 2,
                        req.getRequirementPriority() != null ? req.getRequirementPriority().name() : "ESSENTIAL",
                        req.getPrerequisiteOrder() != null ? req.getPrerequisiteOrder().intValue() : 1
                ));
            });
        }

        return RoleDetailDto.fromEntity(
                role,
                domain != null ? domain.getName() : "General Domain",
                sector != null ? sector.getName() : "General Sector",
                skillDtos
        );
    }

    @Transactional(readOnly = true)
    public List<CareerMatchDto> matchCareersForUser(Long userId) {
        ProfileDto profile = profileService.getProfile(userId);
        AssessmentResultDto assessment = null;
        try {
            assessment = assessmentService.getLatestAssessment(userId);
        } catch (Exception ignored) {
            // Assessment is optional for switchers/advancers
        }

        List<CareerRole> allRoles = roleRepository.findAll();
        return matchingEngine.matchCareers(allRoles, profile, assessment);
    }
}
