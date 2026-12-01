package com.navipath.ai.roadmap.service;

import com.navipath.ai.career.repository.CareerRoleRepository;
import com.navipath.ai.career.repository.RoleSkillRequirementRepository;
import com.navipath.ai.career.repository.SkillRepository;
import com.navipath.ai.common.exception.ResourceNotFoundException;
import com.navipath.ai.goal.entity.UserGoal;
import com.navipath.ai.goal.repository.UserGoalRepository;
import com.navipath.ai.goal.service.GoalService;
import com.navipath.ai.learning.repository.LearningResourceSkillRepository;
import com.navipath.ai.profile.repository.UserProfileRepository;
import com.navipath.ai.progress.entity.CompetenceTier;
import com.navipath.ai.progress.repository.CareerPassportEntryRepository;
import com.navipath.ai.roadmap.dto.CompleteMilestoneRequest;
import com.navipath.ai.roadmap.dto.MilestoneDto;
import com.navipath.ai.roadmap.entity.*;
import com.navipath.ai.roadmap.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class RoadmapServiceTest {

    private UserRoadmapRepository roadmapRepository;
    private RoadmapPhaseRepository phaseRepository;
    private RoadmapMilestoneRepository milestoneRepository;
    private MilestoneCompletionRecordRepository completionRecordRepository;
    private CareerPassportEntryRepository passportEntryRepository;
    private CareerRoleRepository roleRepository;
    private UserGoalRepository goalRepository;
    private GoalService goalService;
    private UserProfileRepository userProfileRepository;
    private RoleSkillRequirementRepository requirementRepository;
    private SkillRepository skillRepository;
    private LearningResourceSkillRepository resourceSkillRepository;
    private RoadmapService roadmapService;

    @BeforeEach
    void setUp() {
        roadmapRepository = Mockito.mock(UserRoadmapRepository.class);
        phaseRepository = Mockito.mock(RoadmapPhaseRepository.class);
        milestoneRepository = Mockito.mock(RoadmapMilestoneRepository.class);
        completionRecordRepository = Mockito.mock(MilestoneCompletionRecordRepository.class);
        passportEntryRepository = Mockito.mock(CareerPassportEntryRepository.class);
        roleRepository = Mockito.mock(CareerRoleRepository.class);
        goalRepository = Mockito.mock(UserGoalRepository.class);
        goalService = Mockito.mock(GoalService.class);
        userProfileRepository = Mockito.mock(UserProfileRepository.class);
        requirementRepository = Mockito.mock(RoleSkillRequirementRepository.class);
        skillRepository = Mockito.mock(SkillRepository.class);
        resourceSkillRepository = Mockito.mock(LearningResourceSkillRepository.class);

        roadmapService = new RoadmapService(
                roadmapRepository, phaseRepository, milestoneRepository, completionRecordRepository,
                passportEntryRepository, roleRepository, goalRepository, goalService,
                userProfileRepository, requirementRepository, skillRepository, resourceSkillRepository);
    }

    @Test
    void completeMilestoneRecordsCompletionAndDemonstratedPassportEntry() {
        RoadmapMilestone milestone = new RoadmapMilestone();
        milestone.setId(50L);
        milestone.setPhaseId(30L);
        milestone.setMilestoneOrder((short) 1);
        milestone.setMilestoneType(MilestoneType.PRACTICAL_PROJECT);
        milestone.setTitle("Capstone API Project");
        milestone.setDescription("Build end-to-end backend");
        milestone.setEstimatedHours((short) 40);
        milestone.setStatus(MilestoneStatus.IN_PROGRESS);

        RoadmapPhase phase = new RoadmapPhase(10L, (short) 3, "Phase 3: Capstone", "Capstone", (short) 40);
        phase.setId(30L);

        UserRoadmap roadmap = new UserRoadmap(5L, 99L, "Pathway", (short) 40, (byte) 10, 1);
        roadmap.setId(10L);

        UserGoal goal = new UserGoal();
        goal.setId(5L);
        goal.setUserId(1L);
        goal.setRoleId(99L);

        when(milestoneRepository.findById(50L)).thenReturn(Optional.of(milestone));
        when(phaseRepository.findById(30L)).thenReturn(Optional.of(phase));
        when(roadmapRepository.findById(10L)).thenReturn(Optional.of(roadmap));
        when(goalRepository.findById(5L)).thenReturn(Optional.of(goal));
        when(milestoneRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(completionRecordRepository.findByMilestoneId(50L)).thenReturn(Optional.empty());
        when(phaseRepository.findByRoadmapIdOrderByPhaseOrderAsc(10L)).thenReturn(List.of(phase));
        when(milestoneRepository.findByPhaseIdInOrderByMilestoneOrderAsc(List.of(30L))).thenReturn(List.of(milestone));
        when(passportEntryRepository.existsByUserIdAndRelatedMilestoneId(1L, 50L)).thenReturn(false);

        CompleteMilestoneRequest req = new CompleteMilestoneRequest();
        req.setCompletionEvidenceType("PROJECT_DEMONSTRATED");
        req.setProjectArtifactSummary("Spring Boot REST API with tests");
        req.setHoursSpent(BigDecimal.valueOf(38.5));

        MilestoneDto dto = roadmapService.completeMilestone(1L, 50L, req);

        assertThat(dto.isCompleted()).isTrue();
        assertThat(dto.getStatus()).isEqualTo("COMPLETED");
        assertThat(roadmap.getRoadmapStatus()).isEqualTo(RoadmapStatus.COMPLETED);
        verify(completionRecordRepository).save(any(MilestoneCompletionRecord.class));
        verify(passportEntryRepository).save(argThat(entry ->
                entry.getCompetenceTier() == CompetenceTier.DEMONSTRATED_PROJECT_COMPETENCE));
    }

    @Test
    void completeMilestoneRejectsDifferentOwner() {
        RoadmapMilestone milestone = new RoadmapMilestone();
        milestone.setId(50L);
        milestone.setPhaseId(30L);
        RoadmapPhase phase = new RoadmapPhase(10L, (short) 1, "Phase 1", "Desc", (short) 10);
        phase.setId(30L);
        UserRoadmap roadmap = new UserRoadmap(5L, 99L, "Pathway", (short) 10, (byte) 8, 1);
        roadmap.setId(10L);
        UserGoal goal = new UserGoal();
        goal.setId(5L);
        goal.setUserId(999L);

        when(milestoneRepository.findById(50L)).thenReturn(Optional.of(milestone));
        when(phaseRepository.findById(30L)).thenReturn(Optional.of(phase));
        when(roadmapRepository.findById(10L)).thenReturn(Optional.of(roadmap));
        when(goalRepository.findById(5L)).thenReturn(Optional.of(goal));

        assertThatThrownBy(() -> roadmapService.completeMilestone(1L, 50L, null))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(completionRecordRepository, never()).save(any());
    }
}
