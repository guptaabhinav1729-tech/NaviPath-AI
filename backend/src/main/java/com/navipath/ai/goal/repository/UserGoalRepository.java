package com.navipath.ai.goal.repository;

import com.navipath.ai.goal.entity.GoalStatus;
import com.navipath.ai.goal.entity.UserGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserGoalRepository extends JpaRepository<UserGoal, Long> {
    Optional<UserGoal> findFirstByUserIdAndGoalStatusOrderByCreatedAtDesc(Long userId, GoalStatus goalStatus);
    Optional<UserGoal> findFirstByUserIdAndGoalStatusOrderByUpdatedAtDesc(Long userId, GoalStatus goalStatus);
    List<UserGoal> findByUserIdAndGoalStatus(Long userId, GoalStatus goalStatus);
    Optional<UserGoal> findByUserIdAndRoleId(Long userId, Long roleId);
    List<UserGoal> findByUserIdOrderByUpdatedAtDesc(Long userId);
    void deleteByUserId(Long userId);
}
