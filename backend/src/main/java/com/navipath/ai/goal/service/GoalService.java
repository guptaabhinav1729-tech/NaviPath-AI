package com.navipath.ai.goal.service;

import com.navipath.ai.auth.entity.JourneyType;
import com.navipath.ai.auth.entity.User;
import com.navipath.ai.auth.repository.UserRepository;
import com.navipath.ai.career.entity.CareerRole;
import com.navipath.ai.career.repository.CareerRoleRepository;
import com.navipath.ai.common.exception.BadRequestException;
import com.navipath.ai.common.exception.ResourceNotFoundException;
import com.navipath.ai.goal.dto.CreateGoalRequest;
import com.navipath.ai.goal.dto.GoalDto;
import com.navipath.ai.goal.entity.GoalStatus;
import com.navipath.ai.goal.entity.GoalType;
import com.navipath.ai.goal.entity.UserGoal;
import com.navipath.ai.goal.repository.UserGoalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class GoalService {

    private final UserGoalRepository goalRepository;
    private final CareerRoleRepository roleRepository;
    private final UserRepository userRepository;

    public GoalService(UserGoalRepository goalRepository,
                       CareerRoleRepository roleRepository,
                       UserRepository userRepository) {
        this.goalRepository = goalRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public GoalDto getActiveGoal(Long userId) {
        return goalRepository.findFirstByUserIdAndGoalStatusOrderByCreatedAtDesc(userId, GoalStatus.ACTIVE)
                .map(goal -> {
                    String roleTitle = roleRepository.findById(goal.getRoleId())
                            .map(CareerRole::getTitle)
                            .orElse("Career Goal #" + goal.getRoleId());
                    return GoalDto.fromEntity(goal, roleTitle);
                })
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<GoalDto> getAllGoals(Long userId) {
        Map<Long, String> roleTitles = roleRepository.findAll().stream()
                .collect(Collectors.toMap(CareerRole::getId, CareerRole::getTitle));
        return goalRepository.findByUserIdOrderByUpdatedAtDesc(userId).stream()
                .map(g -> GoalDto.fromEntity(g, roleTitles.getOrDefault(g.getRoleId(), "Career Goal #" + g.getRoleId())))
                .toList();
    }

    @Transactional
    public GoalDto createOrUpdateGoal(Long userId, CreateGoalRequest req) {
        CareerRole role = roleRepository.findById(req.getTargetRoleId())
                .orElseThrow(() -> new ResourceNotFoundException("Career role not found with id: " + req.getTargetRoleId()));

        Instant now = Instant.now();

        // Pause existing ACTIVE goals and flush first so MySQL uk_career_goals_one_active_user stays satisfied
        List<UserGoal> currentActives = goalRepository.findByUserIdAndGoalStatus(userId, GoalStatus.ACTIVE);
        boolean flushed = false;
        for (UserGoal prev : currentActives) {
            if (!prev.getRoleId().equals(role.getId())) {
                prev.setGoalStatus(GoalStatus.PAUSED);
                prev.setPausedAt(now);
                goalRepository.save(prev);
                flushed = true;
            }
        }
        if (flushed) {
            goalRepository.flush();
        }

        GoalType resolvedType = resolveGoalType(req.getGoalType(), userId);
        LocalDate targetDate = req.getTargetDate();
        if (targetDate == null && req.getTargetTimelineMonths() != null && req.getTargetTimelineMonths() > 0) {
            targetDate = LocalDate.now().plusMonths(req.getTargetTimelineMonths());
        }

        Optional<UserGoal> existingForRole = goalRepository.findByUserIdAndRoleId(userId, role.getId());
        UserGoal goal;
        if (existingForRole.isPresent()) {
            goal = existingForRole.get();
            goal.setGoalStatus(GoalStatus.ACTIVE);
            goal.setGoalType(resolvedType);
            goal.setActivatedAt(now);
            goal.setPausedAt(null);
            if (req.getSourceTransitionAnalysisId() != null) {
                goal.setSourceTransitionAnalysisId(req.getSourceTransitionAnalysisId());
            }
            if (targetDate != null) {
                goal.setTargetDate(targetDate);
            }
            if (req.getNotes() != null) {
                goal.setNotes(req.getNotes());
            }
        } else {
            goal = new UserGoal(userId, role.getId(), GoalStatus.ACTIVE, resolvedType, targetDate, req.getNotes());
            goal.setSourceTransitionAnalysisId(req.getSourceTransitionAnalysisId());
        }

        goal = goalRepository.save(goal);
        return GoalDto.fromEntity(goal, role.getTitle());
    }

    @Transactional
    public GoalDto activateGoal(Long userId, Long goalId) {
        UserGoal target = goalRepository.findById(goalId)
                .filter(g -> g.getUserId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Career goal not found with id: " + goalId));

        Instant now = Instant.now();
        List<UserGoal> currentActives = goalRepository.findByUserIdAndGoalStatus(userId, GoalStatus.ACTIVE);
        boolean flushed = false;
        for (UserGoal prev : currentActives) {
            if (!prev.getId().equals(target.getId())) {
                prev.setGoalStatus(GoalStatus.PAUSED);
                prev.setPausedAt(now);
                goalRepository.save(prev);
                flushed = true;
            }
        }
        if (flushed) {
            goalRepository.flush();
        }

        target.setGoalStatus(GoalStatus.ACTIVE);
        target.setActivatedAt(now);
        target.setPausedAt(null);
        target = goalRepository.save(target);

        String roleTitle = roleRepository.findById(target.getRoleId())
                .map(CareerRole::getTitle)
                .orElse("Career Goal #" + target.getRoleId());
        return GoalDto.fromEntity(target, roleTitle);
    }

    private GoalType resolveGoalType(String requested, Long userId) {
        if (requested != null && !requested.isBlank()) {
            String upper = requested.trim().toUpperCase(Locale.ROOT);
            return switch (upper) {
                case "DISCOVER", "DISCOVERY" -> GoalType.DISCOVERY;
                case "SWITCH", "CAREER_SWITCH" -> GoalType.SWITCH;
                case "ADVANCE", "ADVANCEMENT" -> GoalType.ADVANCE;
                default -> throw new BadRequestException("Invalid goalType: " + requested + ". Allowed values: DISCOVERY, SWITCH, ADVANCE.");
            };
        }
        return userRepository.findById(userId)
                .map(User::getActiveJourney)
                .map(j -> switch (j) {
                    case DISCOVER -> GoalType.DISCOVERY;
                    case SWITCH -> GoalType.SWITCH;
                    case ADVANCE -> GoalType.ADVANCE;
                })
                .orElse(GoalType.DISCOVERY);
    }
}
