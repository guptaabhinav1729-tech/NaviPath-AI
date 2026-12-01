package com.navipath.ai.career.service;

import com.navipath.ai.assessment.dto.AssessmentResultDto;
import com.navipath.ai.career.dto.CareerMatchDto;
import com.navipath.ai.career.entity.*;
import com.navipath.ai.career.repository.*;
import com.navipath.ai.profile.dto.ProfileDto;
import com.navipath.ai.profile.dto.SkillItemDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class CareerMatchingEngineTest {

    private CareerDomainRepository domainRepository;
    private CareerSectorRepository sectorRepository;
    private RoleSkillRequirementRepository requirementRepository;
    private SkillRepository skillRepository;
    private CareerMatchingEngine engine;

    @BeforeEach
    void setUp() {
        domainRepository = Mockito.mock(CareerDomainRepository.class);
        sectorRepository = Mockito.mock(CareerSectorRepository.class);
        requirementRepository = Mockito.mock(RoleSkillRequirementRepository.class);
        skillRepository = Mockito.mock(SkillRepository.class);
        engine = new CareerMatchingEngine(domainRepository, sectorRepository, requirementRepository, skillRepository);
    }

    @Test
    void withholdsNumericInterestCompatibilityForAiExploratoryRolesAndComputesSupportedMatches() {
        CareerSector sector = new CareerSector();
        sector.setId(1L);
        sector.setName("Technology");
        CareerDomain domain = new CareerDomain();
        domain.setId(10L);
        domain.setSectorId(1L);
        domain.setName("Backend & Data");

        when(domainRepository.findAll()).thenReturn(List.of(domain));
        when(sectorRepository.findAll()).thenReturn(List.of(sector));

        CareerRole fullRole = new CareerRole();
        fullRole.setId(100L);
        fullRole.setDomainId(10L);
        fullRole.setTitle("Backend Systems Engineer");
        fullRole.setSlug("backend-systems-engineer");
        fullRole.setSupportTier(SupportTier.FULLY_SUPPORTED);
        fullRole.setPrimaryHollandCode("IRC");

        CareerRole exploratoryRole = new CareerRole();
        exploratoryRole.setId(200L);
        exploratoryRole.setDomainId(10L);
        exploratoryRole.setTitle("Quantum AI Policy Architect");
        exploratoryRole.setSlug("quantum-ai-policy-architect");
        exploratoryRole.setSupportTier(SupportTier.AI_EXPLORATORY);
        exploratoryRole.setPrimaryHollandCode("IAR");

        Skill javaSkill = new Skill();
        javaSkill.setId(1L);
        javaSkill.setName("Java & Spring Boot");

        RoleSkillRequirement req = new RoleSkillRequirement(100L, 1L, (byte) 3, RequirementPriority.ESSENTIAL, (short) 1);
        when(requirementRepository.findByRoleId(100L)).thenReturn(List.of(req));
        when(requirementRepository.findByRoleId(200L)).thenReturn(List.of());
        when(skillRepository.findById(1L)).thenReturn(Optional.of(javaSkill));

        SkillItemDto userJava = new SkillItemDto();
        userJava.setSkillId(1L);
        userJava.setSkillName("Java & Spring Boot");
        userJava.setProficiencyLevel(3);

        ProfileDto profile = new ProfileDto();
        profile.setWeeklyHoursAvailable(12);
        profile.setSkills(List.of(userJava));

        AssessmentResultDto assessment = new AssessmentResultDto();
        assessment.setHollandCode("IRC");

        List<CareerMatchDto> results = engine.matchCareers(List.of(exploratoryRole, fullRole), profile, assessment);

        CareerMatchDto matchedFull = results.stream().filter(r -> r.getRoleId().equals(100L)).findFirst().orElseThrow();
        CareerMatchDto matchedExp = results.stream().filter(r -> r.getRoleId().equals(200L)).findFirst().orElseThrow();

        assertThat(matchedFull.getInterestCompatibility()).isEqualTo(95.0);
        assertThat(matchedFull.getSkillReadiness()).isEqualTo(100.0);
        assertThat(matchedFull.getPathwayFeasibility()).isEqualTo(90.0);

        assertThat(matchedExp.getInterestCompatibility()).isNull();
    }
}
