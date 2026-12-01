package com.navipath.ai.transition.service;

import com.navipath.ai.career.entity.CareerRole;
import com.navipath.ai.career.repository.CareerRoleRepository;
import com.navipath.ai.common.exception.ResourceNotFoundException;
import com.navipath.ai.profile.dto.ProfileDto;
import com.navipath.ai.profile.service.ProfileService;
import com.navipath.ai.transition.dto.TransitionAnalysisDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransitionService {

    private final CareerRoleRepository roleRepository;
    private final ProfileService profileService;
    private final TransitionEngine transitionEngine;

    public TransitionService(CareerRoleRepository roleRepository,
                             ProfileService profileService,
                             TransitionEngine transitionEngine) {
        this.roleRepository = roleRepository;
        this.profileService = profileService;
        this.transitionEngine = transitionEngine;
    }

    @Transactional(readOnly = true)
    public TransitionAnalysisDto getTransitionAnalysis(Long userId, Long targetRoleId) {
        CareerRole targetRole = roleRepository.findById(targetRoleId)
                .orElseThrow(() -> new ResourceNotFoundException("Target career role not found with id: " + targetRoleId));

        ProfileDto profile = profileService.getProfile(userId);
        String currentProf = profile.getCurrentRoleTitle() != null ? profile.getCurrentRoleTitle() : "Current Profession";
        String journey = profile.getJourneyType() != null ? profile.getJourneyType() : "SWITCH";
        Integer weeklyHours = profile.getWeeklyHoursAvailable();

        return transitionEngine.analyzeTransition(targetRole, currentProf, journey, profile.getSkills(), weeklyHours);
    }
}
