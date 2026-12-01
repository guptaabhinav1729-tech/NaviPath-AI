package com.navipath.ai.assessment.controller;

import com.navipath.ai.assessment.dto.*;
import com.navipath.ai.assessment.service.AssessmentService;
import com.navipath.ai.common.api.ApiResponse;
import com.navipath.ai.common.api.RequestIdFilter;
import com.navipath.ai.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/assessment")
public class AssessmentController {

    private final AssessmentService assessmentService;

    public AssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    @GetMapping("/questions")
    public ResponseEntity<ApiResponse<List<QuestionDto>>> getQuestions() {
        List<QuestionDto> questions = assessmentService.getQuestions();
        return ResponseEntity.ok(ApiResponse.ok(questions, RequestIdFilter.getCurrentRequestId()));
    }

    @PostMapping("/submit")
    public ResponseEntity<ApiResponse<AssessmentResultDto>> submitAssessment(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody SubmitAssessmentRequest req) {
        AssessmentResultDto result = assessmentService.submitAssessment(principal.getId(), req);
        return ResponseEntity.ok(ApiResponse.ok(result, "Assessment submitted and scored successfully", RequestIdFilter.getCurrentRequestId()));
    }

    @GetMapping("/latest")
    public ResponseEntity<ApiResponse<AssessmentResultDto>> getLatestAssessment(
            @AuthenticationPrincipal UserPrincipal principal) {
        AssessmentResultDto result = assessmentService.getLatestAssessment(principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(result, RequestIdFilter.getCurrentRequestId()));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<AssessmentHistoryItemDto>>> getHistory(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<AssessmentHistoryItemDto> history = assessmentService.getAssessmentHistory(principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(history, RequestIdFilter.getCurrentRequestId()));
    }
}
