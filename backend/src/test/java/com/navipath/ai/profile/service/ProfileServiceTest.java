package com.navipath.ai.profile.service;

import com.navipath.ai.auth.entity.JourneyType;
import com.navipath.ai.auth.entity.User;
import com.navipath.ai.auth.repository.UserRepository;
import com.navipath.ai.career.entity.Skill;
import com.navipath.ai.career.entity.SkillCategory;
import com.navipath.ai.career.repository.SkillRepository;
import com.navipath.ai.profile.dto.BatchSkillsRequest;
import com.navipath.ai.profile.dto.SkillItemDto;
import com.navipath.ai.profile.dto.UpdateProfileRequest;
import com.navipath.ai.profile.entity.SkillEvidenceSource;
import com.navipath.ai.profile.entity.UserProfile;
import com.navipath.ai.profile.entity.UserSkill;
import com.navipath.ai.profile.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock private UserProfileRepository userProfileRepository;
    @Mock private UserEducationRepository userEducationRepository;
    @Mock private UserExperienceRepository userExperienceRepository;
    @Mock private UserSkillRepository userSkillRepository;
    @Mock private UserRepository userRepository;
    @Mock private SkillRepository skillRepository;

    private ProfileService profileService;

    @BeforeEach
    void setUp() {
        profileService = new ProfileService(
                userProfileRepository,
                userEducationRepository,
                userExperienceRepository,
                userSkillRepository,
                userRepository,
                skillRepository
        );
    }

    @Test
    void updateProfileDoesNotInferSkillsFromCurrentRoleTitle() {
        User user = new User("switch@example.test", "hash", "Priya Switcher", JourneyType.SWITCH, true);
        user.setId(15L);
        when(userRepository.findById(15L)).thenReturn(Optional.of(user));
        when(userProfileRepository.findByUserId(15L)).thenReturn(Optional.empty());
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userSkillRepository.findByUserId(15L)).thenReturn(List.of());
        when(userEducationRepository.findByUserIdOrderByStartYearDesc(15L)).thenReturn(List.of());
        when(userExperienceRepository.findByUserIdOrderByStartDateDesc(15L)).thenReturn(List.of());

        UpdateProfileRequest req = new UpdateProfileRequest();
        req.setJourneyType("SWITCH");
        req.setPersonaStage("EARLY_CAREER");
        req.setCurrentRoleTitle("Civil Engineer");
        req.setLearningBudgetTier("FREE_ONLY");
        req.setOnboardingCompleted(true);

        var dto = profileService.updateProfile(15L, req);

        assertThat(dto.getCurrentRoleTitle()).isEqualTo("Civil Engineer");
        assertThat(dto.getOnboardingCompleted()).isTrue();
        verify(userSkillRepository, never()).save(any(UserSkill.class));
    }

    @Test
    void updateSkillsLinksCatalogSkillAndPreservesExplicitProficiencyScale() {
        User user = new User("learner@example.test", "hash", "Alex", JourneyType.DISCOVER, true);
        user.setId(21L);
        Skill python = new Skill();
        python.setId(1L);
        python.setSlug("python");
        python.setName("Python Programming");
        python.setSkillCategory(SkillCategory.PROGRAMMING_DATA);

        when(userRepository.findById(21L)).thenReturn(Optional.of(user));
        when(skillRepository.findBySlug("python")).thenReturn(Optional.of(python));
        when(userSkillRepository.findByUserIdAndNormalizedName(21L, "python")).thenReturn(Optional.empty());
        when(userSkillRepository.save(any(UserSkill.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userSkillRepository.findByUserId(21L)).thenReturn(List.of());

        SkillItemDto item = new SkillItemDto();
        item.setSkillName("Python");
        item.setProficiencyLevel(3);
        item.setYearsExperience(new BigDecimal("1.5"));

        profileService.updateSkills(21L, new BatchSkillsRequest(List.of(item)));

        ArgumentCaptor<UserSkill> captor = ArgumentCaptor.forClass(UserSkill.class);
        verify(userSkillRepository).save(captor.capture());
        assertThat(captor.getValue().getSkillId()).isEqualTo(1L);
        assertThat(captor.getValue().getNormalizedName()).isEqualTo("python");
        assertThat(captor.getValue().getProficiencyLevel()).isEqualTo((byte) 3);
        assertThat(captor.getValue().getEvidenceSource()).isEqualTo(SkillEvidenceSource.SELF_REPORTED);
    }
}
