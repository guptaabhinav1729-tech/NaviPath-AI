package com.navipath.ai.progress.controller;

import com.navipath.ai.common.api.ApiResponse;
import com.navipath.ai.common.api.RequestIdFilter;
import com.navipath.ai.progress.dto.CreatePassportEntryRequest;
import com.navipath.ai.progress.dto.PassportDto;
import com.navipath.ai.progress.service.PassportService;
import com.navipath.ai.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/progress")
public class ProgressController {

    private final PassportService passportService;

    public ProgressController(PassportService passportService) {
        this.passportService = passportService;
    }

    @GetMapping("/passport")
    public ResponseEntity<ApiResponse<PassportDto>> getPassport(@AuthenticationPrincipal UserPrincipal principal) {
        PassportDto passport = passportService.getPassport(principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(passport, RequestIdFilter.getCurrentRequestId()));
    }

    @PostMapping("/passport/entries")
    public ResponseEntity<ApiResponse<PassportDto.PassportEntryDto>> addPassportEntry(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreatePassportEntryRequest req) {
        PassportDto.PassportEntryDto entry = passportService.addEntry(principal.getId(), req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(entry, "Career Passport entry recorded successfully", RequestIdFilter.getCurrentRequestId()));
    }
}
