package com.navipath.ai.transition.service;

import com.navipath.ai.career.entity.CareerRole;
import com.navipath.ai.career.entity.RequirementPriority;
import com.navipath.ai.career.entity.RoleSkillRequirement;
import com.navipath.ai.career.entity.Skill;
import com.navipath.ai.career.repository.RoleSkillRequirementRepository;
import com.navipath.ai.career.repository.SkillRepository;
import com.navipath.ai.profile.dto.SkillItemDto;
import com.navipath.ai.transition.dto.TransitionAnalysisDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class TransitionEngineTest {

    private RoleSkillRequirementRepository requirementRepository;
    private SkillRepository skillRepository;
    private TransitionEngine engine;

    @BeforeEach
    void setUp() {
        requirementRepository = Mockito.mock(RoleSkillRequirementRepository.class);
        skillRepository = Mockito.mock(SkillRepository.class);
        engine = new TransitionEngine(requirementRepository, skillRepository);
    }

    @Test
    @DisplayName("Should categorize transferable, improvable, and missing skills accurately")
    void testAnalyzeTransition() {
        CareerRole targetRole = new CareerRole();
        targetRole.setId(10L);
        targetRole.setTitle("Target Role");
        targetRole.setSlug("target-role");

        RoleSkillRequirement req1 = new RoleSkillRequirement(10L, 101L, (byte) 3, RequirementPriority.ESSENTIAL, (short) 1);
        RoleSkillRequirement req2 = new RoleSkillRequirement(10L, 102L, (byte) 2, RequirementPriority.CORE, (short) 2);
        RoleSkillRequirement req3 = new RoleSkillRequirement(10L, 103L, (byte) 2, RequirementPriority.SUPPORTING, (short) 3);

        when(requirementRepository.findByRoleIdOrderByPrerequisiteOrderAsc(eq(10L)))
                .thenReturn(List.of(req1, req2, req3));

        Skill skill1 = new Skill();
        skill1.setId(101L);
        skill1.setName("Java");

        Skill skill2 = new Skill();
        skill2.setId(102L);
        skill2.setName("SQL");

        Skill skill3 = new Skill();
        skill3.setId(103L);
        skill3.setName("Cloud");

        when(skillRepository.findById(101L)).thenReturn(Optional.of(skill1));
        when(skillRepository.findById(102L)).thenReturn(Optional.of(skill2));
        when(skillRepository.findById(103L)).thenReturn(Optional.of(skill3));

        // User has Java at level 3 (Transferable), SQL at level 1 (Improvable), and no Cloud (Missing)
        List<SkillItemDto> userSkills = List.of(
                createSkill(1L, "Java", 3, 2.0, "GITHUB_PORTFOLIO"),
                createSkill(2L, "SQL", 1, 1.0, "SELF_REPORTED")
        );

        TransitionAnalysisDto result = engine.analyzeTransition(targetRole, "Junior Developer", "ADVANCEMENT", userSkills, 10);

        assertThat(result.getTargetRoleId()).isEqualTo(10L);
        assertThat(result.getTransferableSkills()).hasSize(1);
        assertThat(result.getTransferableSkills().get(0).getSkillName()).isEqualTo("Java");

        assertThat(result.getImprovableSkills()).hasSize(1);
        assertThat(result.getImprovableSkills().get(0).getSkillName()).isEqualTo("SQL");

        assertThat(result.getMissingSkills()).hasSize(1);
        assertThat(result.getMissingSkills().get(0).getSkillName()).isEqualTo("Cloud");

        // Points: 1.0 (Java) + 0.5 (SQL) = 1.5 / 3 = 50.0%
        assertThat(result.getOverallReadinessPercent()).isEqualTo(50.0);
        assertThat(result.getEstimatedTransitionMonths()).isPositive();
    }

    private SkillItemDto createSkill(Long id, String name, int level, double years, String evidence) {
        SkillItemDto dto = new SkillItemDto();
        dto.setId(id);
        dto.setSkillName(name);
        dto.setProficiencyLevel(level);
        dto.setYearsExperience(BigDecimal.valueOf(years));
        dto.setEvidenceSource(evidence);
        return dto;
    }
}
