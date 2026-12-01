package com.navipath.ai.learning.controller;

import com.navipath.ai.common.api.ApiResponse;
import com.navipath.ai.common.api.RequestIdFilter;
import com.navipath.ai.learning.dto.BookmarkRequest;
import com.navipath.ai.learning.dto.LearningResourceDto;
import com.navipath.ai.learning.service.LearningService;
import com.navipath.ai.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/learning")
public class LearningController {

    private final LearningService learningService;

    public LearningController(LearningService learningService) {
        this.learningService = learningService;
    }

    @GetMapping("/resources")
    public ResponseEntity<ApiResponse<List<LearningResourceDto>>> getResources(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(name = "skillId", required = false) Long skillId,
            @RequestParam(name = "difficulty", required = false) String difficulty,
            @RequestParam(name = "pricing", required = false) String pricing,
            @RequestParam(name = "resourceType", required = false) String resourceType,
            @RequestParam(name = "search", required = false) String search) {
        Long userId = principal != null ? principal.getId() : null;
        List<LearningResourceDto> resources = learningService.searchResources(
                userId, skillId, difficulty, pricing, resourceType, search);
        return ResponseEntity.ok(ApiResponse.ok(resources, RequestIdFilter.getCurrentRequestId()));
    }

    @GetMapping("/bookmarks")
    public ResponseEntity<ApiResponse<List<LearningResourceDto>>> getBookmarks(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<LearningResourceDto> bookmarks = learningService.getUserBookmarks(principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(bookmarks, RequestIdFilter.getCurrentRequestId()));
    }

    @PostMapping("/bookmarks")
    public ResponseEntity<ApiResponse<Void>> addBookmark(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody BookmarkRequest req) {
        learningService.addBookmark(principal.getId(), req);
        return ResponseEntity.ok(ApiResponse.ok(null, "Resource bookmarked successfully", RequestIdFilter.getCurrentRequestId()));
    }

    @DeleteMapping("/bookmarks/{resourceId}")
    public ResponseEntity<ApiResponse<Void>> removeBookmark(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("resourceId") Long resourceId) {
        learningService.removeBookmark(principal.getId(), resourceId);
        return ResponseEntity.ok(ApiResponse.ok(null, "Bookmark removed successfully", RequestIdFilter.getCurrentRequestId()));
    }

    @PatchMapping("/resources/{resourceId}/completion")
    public ResponseEntity<ApiResponse<Void>> updateCompletion(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("resourceId") Long resourceId,
            @RequestBody Map<String, String> body) {
        learningService.updateCompletionStatus(principal.getId(), resourceId, body != null ? body.get("completionStatus") : null);
        return ResponseEntity.ok(ApiResponse.ok(null, "Learning completion status updated", RequestIdFilter.getCurrentRequestId()));
    }
}
