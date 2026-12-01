package com.navipath.ai.dashboard.service;

import com.navipath.ai.assessment.dto.AssessmentResultDto;
import com.navipath.ai.assessment.service.AssessmentService;
import com.navipath.ai.auth.dto.UserDto;
import com.navipath.ai.auth.service.AuthService;
import com.navipath.ai.career.dto.CareerMatchDto;
import com.navipath.ai.career.service.CareerService;
import com.navipath.ai.dashboard.dto.DashboardSummaryDto;
import com.navipath.ai.goal.dto.GoalDto;
import com.navipath.ai.goal.service.GoalService;
import com.navipath.ai.learning.repository.UserResourceBookmarkRepository;
import com.navipath.ai.profile.dto.ProfileDto;
import com.navipath.ai.profile.service.ProfileService;
import com.navipath.ai.roadmap.dto.MilestoneDto;
import com.navipath.ai.roadmap.dto.RoadmapDto;
import com.navipath.ai.roadmap.service.RoadmapService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DashboardService {

    private final AuthService authService;
    private final ProfileService profileService;
    private final GoalService goalService;
    private final RoadmapService roadmapService;
    private final AssessmentService assessmentService;
    private final CareerService careerService;
    private final UserResourceBookmarkRepository bookmarkRepository;

    public DashboardService(AuthService authService,
                            ProfileService profileService,
                            GoalService goalService,
                            RoadmapService roadmapService,
                            AssessmentService assessmentService,
                            CareerService careerService,
                            UserResourceBookmarkRepository bookmarkRepository) {
        this.authService = authService;
        this.profileService = profileService;
        this.goalService = goalService;
        this.roadmapService = roadmapService;
        this.assessmentService = assessmentService;
        this.careerService = careerService;
        this.bookmarkRepository = bookmarkRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryDto getSummary(Long userId) {
        UserDto user = authService.getCurrentUser(userId);
        ProfileDto profile = profileService.getProfile(userId);
        GoalDto activeGoal = goalService.getActiveGoal(userId);
        RoadmapDto activeRoadmap = roadmapService.getActiveRoadmap(userId);

        AssessmentResultDto assessment = null;
        try {
            assessment = assessmentService.getLatestAssessment(userId);
        } catch (Exception ignored) {
        }

        List<CareerMatchDto> matches = careerService.matchCareersForUser(userId);
        List<CareerMatchDto> top3 = matches.stream().limit(3).toList();

        int bookmarksCount = (int) bookmarkRepository.countByUserIdAndIsBookmarkedTrue(userId);

        MilestoneDto nextMilestone = null;
        if (activeRoadmap != null && activeRoadmap.getMilestones() != null) {
            nextMilestone = activeRoadmap.getMilestones().stream()
                    .filter(m -> !m.isCompleted())
                    .findFirst()
                    .orElse(null);
        }

        DashboardSummaryDto dto = new DashboardSummaryDto();
        dto.setUser(user);
        dto.setProfile(profile);
        dto.setActiveGoal(activeGoal);
        dto.setActiveRoadmap(activeRoadmap);
        dto.setNextMilestone(nextMilestone);
        dto.setLatestAssessment(assessment);
        dto.setTopCareerMatches(top3);
        dto.setBookmarkedResourcesCount(bookmarksCount);

        return dto;
    }
}
