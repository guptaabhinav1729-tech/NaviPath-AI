package com.navipath.ai.dashboard.dto;

import com.navipath.ai.assessment.dto.AssessmentResultDto;
import com.navipath.ai.auth.dto.UserDto;
import com.navipath.ai.career.dto.CareerMatchDto;
import com.navipath.ai.goal.dto.GoalDto;
import com.navipath.ai.profile.dto.ProfileDto;
import com.navipath.ai.roadmap.dto.MilestoneDto;
import com.navipath.ai.roadmap.dto.RoadmapDto;

import java.util.List;

public class DashboardSummaryDto {

    private UserDto user;
    private ProfileDto profile;
    private GoalDto activeGoal;
    private RoadmapDto activeRoadmap;
    private MilestoneDto nextMilestone;
    private AssessmentResultDto latestAssessment;
    private List<CareerMatchDto> topCareerMatches;
    private int bookmarkedResourcesCount;

    public DashboardSummaryDto() {
    }

    public UserDto getUser() {
        return user;
    }

    public void setUser(UserDto user) {
        this.user = user;
    }

    public ProfileDto getProfile() {
        return profile;
    }

    public void setProfile(ProfileDto profile) {
        this.profile = profile;
    }

    public GoalDto getActiveGoal() {
        return activeGoal;
    }

    public void setActiveGoal(GoalDto activeGoal) {
        this.activeGoal = activeGoal;
    }

    public RoadmapDto getActiveRoadmap() {
        return activeRoadmap;
    }

    public void setActiveRoadmap(RoadmapDto activeRoadmap) {
        this.activeRoadmap = activeRoadmap;
    }

    public MilestoneDto getNextMilestone() {
        return nextMilestone;
    }

    public void setNextMilestone(MilestoneDto nextMilestone) {
        this.nextMilestone = nextMilestone;
    }

    public AssessmentResultDto getLatestAssessment() {
        return latestAssessment;
    }

    public void setLatestAssessment(AssessmentResultDto latestAssessment) {
        this.latestAssessment = latestAssessment;
    }

    public List<CareerMatchDto> getTopCareerMatches() {
        return topCareerMatches;
    }

    public void setTopCareerMatches(List<CareerMatchDto> topCareerMatches) {
        this.topCareerMatches = topCareerMatches;
    }

    public int getBookmarkedResourcesCount() {
        return bookmarkedResourcesCount;
    }

    public void setBookmarkedResourcesCount(int bookmarkedResourcesCount) {
        this.bookmarkedResourcesCount = bookmarkedResourcesCount;
    }
}
