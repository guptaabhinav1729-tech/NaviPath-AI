package com.navipath.ai.profile.controller;

import com.navipath.ai.common.api.ApiResponse;
import com.navipath.ai.common.api.RequestIdFilter;
import com.navipath.ai.profile.dto.*;
import com.navipath.ai.profile.service.ProfileService;
import com.navipath.ai.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ProfileDto>> getProfile(@AuthenticationPrincipal UserPrincipal principal) {
        ProfileDto profile = profileService.getProfile(principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(profile, RequestIdFilter.getCurrentRequestId()));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<ProfileDto>> updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateProfileRequest req) {
        ProfileDto profile = profileService.updateProfile(principal.getId(), req);
        return ResponseEntity.ok(ApiResponse.ok(profile, "Profile updated successfully", RequestIdFilter.getCurrentRequestId()));
    }

    @GetMapping("/skills")
    public ResponseEntity<ApiResponse<List<SkillItemDto>>> getSkills(@AuthenticationPrincipal UserPrincipal principal) {
        List<SkillItemDto> skills = profileService.getUserSkills(principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(skills, RequestIdFilter.getCurrentRequestId()));
    }

    @PutMapping("/skills")
    public ResponseEntity<ApiResponse<List<SkillItemDto>>> updateSkills(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody BatchSkillsRequest req) {
        List<SkillItemDto> skills = profileService.updateSkills(principal.getId(), req);
        return ResponseEntity.ok(ApiResponse.ok(skills, "Skills updated successfully", RequestIdFilter.getCurrentRequestId()));
    }
}
