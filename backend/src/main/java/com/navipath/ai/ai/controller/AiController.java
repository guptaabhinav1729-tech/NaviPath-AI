package com.navipath.ai.ai.controller;

import com.navipath.ai.ai.dto.*;
import com.navipath.ai.ai.service.AiService;
import com.navipath.ai.common.api.ApiResponse;
import com.navipath.ai.common.api.RequestIdFilter;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/explain/assessment")
    public ResponseEntity<ApiResponse<AiExplanationDto>> explainAssessment(@Valid @RequestBody ExplainAssessmentRequest req) {
        AiExplanationDto explanation = aiService.explainAssessment(req);
        return ResponseEntity.ok(ApiResponse.ok(explanation, RequestIdFilter.getCurrentRequestId()));
    }

    @PostMapping("/explain/career-match")
    public ResponseEntity<ApiResponse<AiExplanationDto>> explainCareerMatch(@Valid @RequestBody ExplainCareerMatchRequest req) {
        AiExplanationDto explanation = aiService.explainCareerMatch(req);
        return ResponseEntity.ok(ApiResponse.ok(explanation, RequestIdFilter.getCurrentRequestId()));
    }

    @PostMapping("/explain/transition")
    public ResponseEntity<ApiResponse<AiExplanationDto>> explainTransition(@Valid @RequestBody ExplainTransitionRequest req) {
        AiExplanationDto explanation = aiService.explainTransition(req);
        return ResponseEntity.ok(ApiResponse.ok(explanation, RequestIdFilter.getCurrentRequestId()));
    }

    @PostMapping("/explain/skill-gap")
    public ResponseEntity<ApiResponse<AiExplanationDto>> explainSkillGap(@Valid @RequestBody ExplainSkillGapRequest req) {
        AiExplanationDto explanation = aiService.explainSkillGap(req);
        return ResponseEntity.ok(ApiResponse.ok(explanation, RequestIdFilter.getCurrentRequestId()));
    }
}
