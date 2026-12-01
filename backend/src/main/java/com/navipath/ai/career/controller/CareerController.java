package com.navipath.ai.career.controller;

import com.navipath.ai.career.dto.*;
import com.navipath.ai.career.service.CareerService;
import com.navipath.ai.common.api.ApiResponse;
import com.navipath.ai.common.api.RequestIdFilter;
import com.navipath.ai.security.UserPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/career")
public class CareerController {

    private final CareerService careerService;

    public CareerController(CareerService careerService) {
        this.careerService = careerService;
    }

    @GetMapping("/sectors")
    public ResponseEntity<ApiResponse<List<SectorDto>>> getSectors() {
        List<SectorDto> sectors = careerService.getAllSectors();
        return ResponseEntity.ok(ApiResponse.ok(sectors, RequestIdFilter.getCurrentRequestId()));
    }

    @GetMapping("/domains")
    public ResponseEntity<ApiResponse<List<DomainDto>>> getDomains(@RequestParam(name = "sectorId", required = false) Long sectorId) {
        List<DomainDto> domains = careerService.getDomainsBySector(sectorId);
        return ResponseEntity.ok(ApiResponse.ok(domains, RequestIdFilter.getCurrentRequestId()));
    }

    @GetMapping("/skills")
    public ResponseEntity<ApiResponse<List<SkillDto>>> getSkillsCatalog() {
        List<SkillDto> skills = careerService.getSkillsCatalog();
        return ResponseEntity.ok(ApiResponse.ok(skills, RequestIdFilter.getCurrentRequestId()));
    }

    @GetMapping("/roles")
    public ResponseEntity<ApiResponse<List<RoleSummaryDto>>> searchRoles(
            @RequestParam(name = "domainId", required = false) Long domainId,
            @RequestParam(name = "search", required = false) String search) {
        List<RoleSummaryDto> roles = careerService.searchRoles(domainId, search);
        return ResponseEntity.ok(ApiResponse.ok(roles, RequestIdFilter.getCurrentRequestId()));
    }

    @GetMapping("/roles/{id}")
    public ResponseEntity<ApiResponse<RoleDetailDto>> getRole(@PathVariable("id") Long id) {
        RoleDetailDto role = careerService.getRoleById(id);
        return ResponseEntity.ok(ApiResponse.ok(role, RequestIdFilter.getCurrentRequestId()));
    }

    @GetMapping("/compare")
    public ResponseEntity<ApiResponse<List<RoleDetailDto>>> compareRoles(@RequestParam("roleIds") List<Long> roleIds) {
        List<RoleDetailDto> compared = careerService.compareRoles(roleIds);
        return ResponseEntity.ok(ApiResponse.ok(compared, RequestIdFilter.getCurrentRequestId()));
    }

    @GetMapping("/match")
    public ResponseEntity<ApiResponse<List<CareerMatchDto>>> getCareerMatches(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<CareerMatchDto> matches = careerService.matchCareersForUser(principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(matches, "Deterministic career matches calculated successfully", RequestIdFilter.getCurrentRequestId()));
    }
}
