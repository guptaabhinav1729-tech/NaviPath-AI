package com.navipath.ai.roadmap.controller;

import com.navipath.ai.common.api.ApiResponse;
import com.navipath.ai.common.api.RequestIdFilter;
import com.navipath.ai.roadmap.dto.CompleteMilestoneRequest;
import com.navipath.ai.roadmap.dto.GenerateRoadmapRequest;
import com.navipath.ai.roadmap.dto.MilestoneDto;
import com.navipath.ai.roadmap.dto.RoadmapDto;
import com.navipath.ai.roadmap.service.RoadmapService;
import com.navipath.ai.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/roadmap")
public class RoadmapController {

    private final RoadmapService roadmapService;

    public RoadmapController(RoadmapService roadmapService) {
        this.roadmapService = roadmapService;
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<RoadmapDto>> getActiveRoadmap(@AuthenticationPrincipal UserPrincipal principal) {
        RoadmapDto roadmap = roadmapService.getActiveRoadmap(principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(roadmap, RequestIdFilter.getCurrentRequestId()));
    }

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<RoadmapDto>> generateRoadmap(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody GenerateRoadmapRequest req) {
        RoadmapDto roadmap = roadmapService.generateRoadmap(principal.getId(), req);
        return ResponseEntity.ok(ApiResponse.ok(roadmap, "Roadmap generated successfully", RequestIdFilter.getCurrentRequestId()));
    }

    @PostMapping("/milestones/{id}/complete")
    public ResponseEntity<ApiResponse<MilestoneDto>> completeMilestone(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("id") Long id,
            @Valid @RequestBody(required = false) CompleteMilestoneRequest req) {
        MilestoneDto milestone = roadmapService.completeMilestone(principal.getId(), id, req);
        return ResponseEntity.ok(ApiResponse.ok(milestone, "Milestone completed successfully", RequestIdFilter.getCurrentRequestId()));
    }
}
