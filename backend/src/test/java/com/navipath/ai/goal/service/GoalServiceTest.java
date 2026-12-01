package com.navipath.ai.goal.service;

import com.navipath.ai.auth.entity.JourneyType;
import com.navipath.ai.auth.entity.User;
import com.navipath.ai.auth.repository.UserRepository;
import com.navipath.ai.career.entity.CareerRole;
import com.navipath.ai.career.repository.CareerRoleRepository;
import com.navipath.ai.goal.dto.CreateGoalRequest;
import com.navipath.ai.goal.dto.GoalDto;
import com.navipath.ai.goal.entity.GoalStatus;
import com.navipath.ai.goal.entity.GoalType;
import com.navipath.ai.goal.entity.UserGoal;
import com.navipath.ai.goal.repository.UserGoalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GoalServiceTest {

    private UserGoalRepository goalRepository;
    private CareerRoleRepository roleRepository;
    private UserRepository userRepository;
    private GoalService goalService;

    @BeforeEach
    void setUp() {
        goalRepository = Mockito.mock(UserGoalRepository.class);
        roleRepository = Mockito.mock(CareerRoleRepository.class);
        userRepository = Mockito.mock(UserRepository.class);
        goalService = new GoalService(goalRepository, roleRepository, userRepository);
    }

    @Test
    void pausesPriorActiveGoalFlushesAndReusesExistingUserRoleRow() {
        CareerRole newRole = new CareerRole();
        newRole.setId(20L);
        newRole.setTitle("Data Engineer");

        User user = new User("user@example.com", "hash", "User", JourneyType.SWITCH, true);
        user.setId(1L);

        UserGoal priorActive = new UserGoal(1L, 10L, GoalStatus.ACTIVE, GoalType.DISCOVERY, null, "Old");
        priorActive.setId(100L);

        UserGoal existingTargetGoal = new UserGoal(1L, 20L, GoalStatus.PAUSED, GoalType.DISCOVERY, null, "Old target notes");
        existingTargetGoal.setId(200L);

        when(roleRepository.findById(20L)).thenReturn(Optional.of(newRole));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(goalRepository.findByUserIdAndGoalStatus(1L, GoalStatus.ACTIVE)).thenReturn(List.of(priorActive));
        when(goalRepository.findByUserIdAndRoleId(1L, 20L)).thenReturn(Optional.of(existingTargetGoal));
        when(goalRepository.save(any(UserGoal.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateGoalRequest req = new CreateGoalRequest(20L, 6, "Switching to data engineering");
        GoalDto result = goalService.createOrUpdateGoal(1L, req);

        InOrder inOrder = inOrder(goalRepository);
        inOrder.verify(goalRepository).save(priorActive);
        inOrder.verify(goalRepository).flush();
        inOrder.verify(goalRepository).save(existingTargetGoal);

        assertThat(priorActive.getGoalStatus()).isEqualTo(GoalStatus.PAUSED);
        assertThat(priorActive.getPausedAt()).isNotNull();
        assertThat(result.getId()).isEqualTo(200L);
        assertThat(result.getGoalStatus()).isEqualTo("ACTIVE");
        assertThat(result.getGoalType()).isEqualTo("SWITCH");
        assertThat(result.getTargetDate()).isNotNull();
    }
}
