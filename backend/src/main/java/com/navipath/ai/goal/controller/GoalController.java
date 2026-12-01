package com.navipath.ai.goal.controller;

import com.navipath.ai.common.api.ApiResponse;
import com.navipath.ai.common.api.RequestIdFilter;
import com.navipath.ai.goal.dto.CreateGoalRequest;
import com.navipath.ai.goal.dto.GoalDto;
import com.navipath.ai.goal.service.GoalService;
import com.navipath.ai.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/goal")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<GoalDto>> getActiveGoal(@AuthenticationPrincipal UserPrincipal principal) {
        GoalDto goal = goalService.getActiveGoal(principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(goal, RequestIdFilter.getCurrentRequestId()));
    }

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<GoalDto>>> listGoals(@AuthenticationPrincipal UserPrincipal principal) {
        List<GoalDto> goals = goalService.getAllGoals(principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(goals, RequestIdFilter.getCurrentRequestId()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<GoalDto>> createOrUpdateGoal(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateGoalRequest req) {
        GoalDto goal = goalService.createOrUpdateGoal(principal.getId(), req);
        return ResponseEntity.ok(ApiResponse.ok(goal, "Career goal set successfully", RequestIdFilter.getCurrentRequestId()));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<GoalDto>> activateGoal(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("id") Long id) {
        GoalDto goal = goalService.activateGoal(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.ok(goal, "Career goal activated successfully", RequestIdFilter.getCurrentRequestId()));
    }
}
