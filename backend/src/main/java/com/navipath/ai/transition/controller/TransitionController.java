package com.navipath.ai.transition.controller;

import com.navipath.ai.common.api.ApiResponse;
import com.navipath.ai.common.api.RequestIdFilter;
import com.navipath.ai.security.UserPrincipal;
import com.navipath.ai.transition.dto.TransitionAnalysisDto;
import com.navipath.ai.transition.service.TransitionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transition")
public class TransitionController {

    private final TransitionService transitionService;

    public TransitionController(TransitionService transitionService) {
        this.transitionService = transitionService;
    }

    @GetMapping("/analysis")
    public ResponseEntity<ApiResponse<TransitionAnalysisDto>> getTransitionAnalysis(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam("targetRoleId") Long targetRoleId) {
        TransitionAnalysisDto analysis = transitionService.getTransitionAnalysis(principal.getId(), targetRoleId);
        return ResponseEntity.ok(ApiResponse.ok(analysis, "Transition gap analysis calculated successfully", RequestIdFilter.getCurrentRequestId()));
    }
}
