package com.navipath.ai.progress.service;

import com.navipath.ai.assessment.service.AssessmentService;
import com.navipath.ai.auth.dto.UserDto;
import com.navipath.ai.auth.service.AuthService;
import com.navipath.ai.goal.service.GoalService;
import com.navipath.ai.learning.entity.ResourceCompletionStatus;
import com.navipath.ai.learning.repository.UserResourceBookmarkRepository;
import com.navipath.ai.profile.dto.SkillItemDto;
import com.navipath.ai.profile.service.ProfileService;
import com.navipath.ai.progress.dto.PassportDto;
import com.navipath.ai.progress.entity.CareerPassportEntry;
import com.navipath.ai.progress.entity.CompetenceTier;
import com.navipath.ai.progress.entity.PassportEntryType;
import com.navipath.ai.progress.repository.CareerPassportEntryRepository;
import com.navipath.ai.roadmap.service.RoadmapService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class PassportServiceTest {

    private AuthService authService;
    private ProfileService profileService;
    private GoalService goalService;
    private RoadmapService roadmapService;
    private AssessmentService assessmentService;
    private UserResourceBookmarkRepository bookmarkRepository;
    private CareerPassportEntryRepository passportEntryRepository;
    private PassportService passportService;

    @BeforeEach
    void setUp() {
        authService = Mockito.mock(AuthService.class);
        profileService = Mockito.mock(ProfileService.class);
        goalService = Mockito.mock(GoalService.class);
        roadmapService = Mockito.mock(RoadmapService.class);
        assessmentService = Mockito.mock(AssessmentService.class);
        bookmarkRepository = Mockito.mock(UserResourceBookmarkRepository.class);
        passportEntryRepository = Mockito.mock(CareerPassportEntryRepository.class);
        passportService = new PassportService(
                authService, profileService, goalService, roadmapService,
                assessmentService, bookmarkRepository, passportEntryRepository);
    }

    @Test
    void separatesSelfReportedSkillsFromDemonstratedCompetence() {
        UserDto user = new UserDto();
        user.setId(5L);
        user.setEmail("learner@example.com");
        user.setFullName("Learner");
        user.setActiveJourney("DISCOVER");

        SkillItemDto selfReportedHigh = new SkillItemDto();
        selfReportedHigh.setSkillName("Python");
        selfReportedHigh.setProficiencyLevel(4);
        selfReportedHigh.setEvidenceSource("SELF_REPORTED");

        SkillItemDto demonstratedSkill = new SkillItemDto();
        demonstratedSkill.setSkillName("SQL");
        demonstratedSkill.setProficiencyLevel(3);
        demonstratedSkill.setEvidenceSource("PROJECT_DEMONSTRATION");

        CareerPassportEntry projectEntry = new CareerPassportEntry();
        projectEntry.setTitle("Capstone SQL API");
        projectEntry.setEntryType(PassportEntryType.PRACTICAL_PROJECT);
        projectEntry.setCompetenceTier(CompetenceTier.DEMONSTRATED_PROJECT_COMPETENCE);

        when(authService.getCurrentUser(5L)).thenReturn(user);
        when(profileService.getUserSkills(5L)).thenReturn(List.of(selfReportedHigh, demonstratedSkill));
        when(bookmarkRepository.countByUserIdAndIsBookmarkedTrue(5L)).thenReturn(2L);
        when(bookmarkRepository.countByUserIdAndCompletionStatus(5L, ResourceCompletionStatus.MANUALLY_COMPLETED)).thenReturn(1L);
        when(passportEntryRepository.findByUserIdOrderByRecordedAtDesc(5L)).thenReturn(List.of(projectEntry));

        PassportDto dto = passportService.getPassport(5L);

        assertThat(dto.getSelfReportedSkills()).containsExactly("Python (Level 4/4) [SELF_REPORTED]");
        assertThat(dto.getVerifiedSkills()).containsExactly(
                "SQL (Level 3/4) [PROJECT_DEMONSTRATION]",
                "Capstone SQL API [DEMONSTRATED_PROJECT_COMPETENCE]");
        assertThat(dto.getManualLearningCompletionsCount()).isEqualTo(1);
        assertThat(dto.getDemonstratedProjectCompetenceCount()).isEqualTo(1);
    }
}
