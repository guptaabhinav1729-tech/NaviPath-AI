import { describe, expect, it, vi } from 'vitest';
import {
  aiService,
  assessmentService,
  careerService,
  dashboardService,
  goalService,
  learningService,
  profileService,
  progressService,
  roadmapService,
  transitionService,
} from '../services/apiServices';
import { httpClient } from '../services/httpClient';

vi.mock('../services/httpClient', () => {
  const mockHttp = {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn(),
  };
  return {
    httpClient: mockHttp,
    unwrapEnvelope: (res) => {
      if (res?.data?.success && Object.hasOwn(res.data, 'data')) {
        return res.data.data;
      }
      return res?.data;
    },
  };
});

describe('Live API Services Contract Mapping (M02–M12)', () => {
  it('profileService invokes /profile and /profile/skills endpoints', async () => {
    httpClient.get.mockResolvedValueOnce({
      data: { success: true, data: { id: '1', headline: 'Aspiring Data Engineer' } },
    });
    const profile = await profileService.getProfile();
    expect(httpClient.get).toHaveBeenCalledWith('/profile');
    expect(profile.headline).toBe('Aspiring Data Engineer');

    httpClient.put.mockResolvedValueOnce({
      data: { success: true, data: { id: '1', headline: 'Updated Headline' } },
    });
    await profileService.updateProfile({ headline: 'Updated Headline' });
    expect(httpClient.put).toHaveBeenCalledWith('/profile', { headline: 'Updated Headline' });

    httpClient.get.mockResolvedValueOnce({
      data: { success: true, data: [{ skillName: 'SQL', proficiencyLevel: 3 }] },
    });
    const skills = await profileService.getSkills();
    expect(httpClient.get).toHaveBeenCalledWith('/profile/skills');
    expect(skills).toHaveLength(1);

    httpClient.put.mockResolvedValueOnce({
      data: { success: true, data: [{ skillName: 'SQL', proficiencyLevel: 4 }] },
    });
    await profileService.updateSkills([{ skillName: 'SQL', proficiencyLevel: 4 }]);
    expect(httpClient.put).toHaveBeenCalledWith('/profile/skills', {
      skills: [{ skillName: 'SQL', proficiencyLevel: 4 }],
    });
  });

  it('assessmentService invokes /assessment/questions and /submit', async () => {
    httpClient.get.mockResolvedValueOnce({
      data: { success: true, data: [{ id: 1, questionCode: 'R01', promptText: 'Test' }] },
    });
    const questions = await assessmentService.getQuestions();
    expect(httpClient.get).toHaveBeenCalledWith('/assessment/questions');
    expect(questions).toHaveLength(1);

    httpClient.post.mockResolvedValueOnce({
      data: { success: true, data: { hollandCode: 'IRC', rawScores: { R: 45, I: 40, C: 38 } } },
    });
    const result = await assessmentService.submitAssessment({
      submissionToken: 'sub-token-1',
      responses: [{ questionId: 1, rating: 5 }],
    });
    expect(httpClient.post).toHaveBeenCalledWith('/assessment/submit', {
      submissionToken: 'sub-token-1',
      responses: [{ questionId: 1, rating: 5 }],
    });
    expect(result.hollandCode).toBe('IRC');
  });

  it('careerService invokes sectors, domains, roles, and match', async () => {
    httpClient.get.mockResolvedValueOnce({
      data: { success: true, data: [{ id: 1, name: 'Technology & Digital Infrastructure' }] },
    });
    const sectors = await careerService.getSectors();
    expect(httpClient.get).toHaveBeenCalledWith('/career/sectors');
    expect(sectors[0].name).toContain('Technology');

    httpClient.get.mockResolvedValueOnce({
      data: { success: true, data: [{ id: 10, title: 'Cloud Solutions Architect' }] },
    });
    await careerService.searchRoles({ domainId: 2, search: 'cloud' });
    expect(httpClient.get).toHaveBeenCalledWith('/career/roles', {
      params: { domainId: 2, search: 'cloud' },
    });

    httpClient.get.mockResolvedValueOnce({
      data: { success: true, data: [{ roleId: 10, matchScore: 92 }] },
    });
    const matches = await careerService.getCareerMatches();
    expect(httpClient.get).toHaveBeenCalledWith('/career/match');
    expect(matches).toHaveLength(1);
  });

  it('transitionService, goalService, learningService, roadmapService, dashboardService invoke correctly', async () => {
    // transition
    httpClient.get.mockResolvedValueOnce({
      data: { success: true, data: { overallReadinessPercent: 78.5 } },
    });
    const trans = await transitionService.getTransitionAnalysis(10);
    expect(httpClient.get).toHaveBeenCalledWith('/transition/analysis', {
      params: { targetRoleId: 10 },
    });
    expect(trans.overallReadinessPercent).toBe(78.5);

    // goal
    httpClient.get.mockResolvedValueOnce({
      data: { success: true, data: { targetRoleId: 10, status: 'ACTIVE' } },
    });
    const goal = await goalService.getActiveGoal();
    expect(httpClient.get).toHaveBeenCalledWith('/goal/active');
    expect(goal.status).toBe('ACTIVE');

    httpClient.post.mockResolvedValueOnce({
      data: { success: true, data: { id: 5, targetRoleId: 10 } },
    });
    await goalService.setGoal({ targetRoleId: 10, targetTimelineMonths: 6 });
    expect(httpClient.post).toHaveBeenCalledWith('/goal', {
      targetRoleId: 10,
      targetTimelineMonths: 6,
      notes: undefined,
    });

    // learning
    httpClient.get.mockResolvedValueOnce({
      data: { success: true, data: [{ id: 101, title: 'Full Stack Open' }] },
    });
    const resources = await learningService.getResources({ difficulty: 'BEGINNER' });
    expect(httpClient.get).toHaveBeenCalledWith('/learning/resources', {
      params: { difficulty: 'BEGINNER' },
    });
    expect(resources[0].title).toBe('Full Stack Open');

    httpClient.post.mockResolvedValueOnce({
      data: { success: true, data: null },
    });
    await learningService.addBookmark({ resourceId: 101, notes: 'Saved' });
    expect(httpClient.post).toHaveBeenCalledWith('/learning/bookmarks', {
      resourceId: 101,
      notes: 'Saved',
    });

    httpClient.delete.mockResolvedValueOnce({
      data: { success: true, data: null },
    });
    await learningService.removeBookmark(101);
    expect(httpClient.delete).toHaveBeenCalledWith('/learning/bookmarks/101');

    // roadmap
    httpClient.get.mockResolvedValueOnce({
      data: { success: true, data: { id: 1, title: 'Cloud Engineer Roadmap' } },
    });
    const roadmap = await roadmapService.getActiveRoadmap();
    expect(httpClient.get).toHaveBeenCalledWith('/roadmap/active');
    expect(roadmap.title).toBe('Cloud Engineer Roadmap');

    httpClient.post.mockResolvedValueOnce({
      data: { success: true, data: { id: 201, completed: true } },
    });
    await roadmapService.completeMilestone(201);
    expect(httpClient.post).toHaveBeenCalledWith('/roadmap/milestones/201/complete');

    // progress passport
    httpClient.get.mockResolvedValueOnce({
      data: { success: true, data: { userId: 42, completedMilestonesCount: 5 } },
    });
    const passport = await progressService.getPassport();
    expect(httpClient.get).toHaveBeenCalledWith('/progress/passport');
    expect(passport.completedMilestonesCount).toBe(5);

    // dashboard
    httpClient.get.mockResolvedValueOnce({
      data: { success: true, data: { user: { id: 42 }, bookmarkedResourcesCount: 3 } },
    });
    const dash = await dashboardService.getDashboardSummary();
    expect(httpClient.get).toHaveBeenCalledWith('/dashboard/summary');
    expect(dash.bookmarkedResourcesCount).toBe(3);

    // AI
    httpClient.post.mockResolvedValueOnce({
      data: { success: true, data: { explanationText: 'Personalized guidance' } },
    });
    const aiRes = await aiService.explainAssessment({ hollandCode: 'IRC' });
    expect(httpClient.post).toHaveBeenCalledWith('/ai/explain/assessment', {
      hollandCode: 'IRC',
    });
    expect(aiRes.explanationText).toBe('Personalized guidance');
  });
});
