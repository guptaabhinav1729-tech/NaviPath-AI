import { httpClient, unwrapEnvelope } from './httpClient';

/**
 * Live REST API Services for NaviPath AI (Modules M02–M12).
 * All endpoints reside under `/api/v1` and map directly to Spring Boot modular controllers.
 */

export const profileService = {
  async getProfile() {
    const res = await httpClient.get('/profile');
    return unwrapEnvelope(res);
  },

  async updateProfile(payload) {
    const res = await httpClient.put('/profile', payload);
    return unwrapEnvelope(res);
  },

  async getSkills() {
    const res = await httpClient.get('/profile/skills');
    return unwrapEnvelope(res);
  },

  async updateSkills(skills) {
    const res = await httpClient.put('/profile/skills', { skills });
    return unwrapEnvelope(res);
  },
};

export const assessmentService = {
  async getQuestions() {
    const res = await httpClient.get('/assessment/questions');
    return unwrapEnvelope(res);
  },

  async submitAssessment({ submissionToken, responses }) {
    const res = await httpClient.post('/assessment/submit', { submissionToken, responses });
    return unwrapEnvelope(res);
  },

  async getLatestAssessment() {
    const res = await httpClient.get('/assessment/latest');
    return unwrapEnvelope(res);
  },

  async getHistory() {
    const res = await httpClient.get('/assessment/history');
    return unwrapEnvelope(res);
  },
};

export const careerService = {
  async getSectors() {
    const res = await httpClient.get('/career/sectors');
    return unwrapEnvelope(res);
  },

  async getDomains(sectorId) {
    const res = await httpClient.get('/career/domains', {
      params: sectorId ? { sectorId } : {},
    });
    return unwrapEnvelope(res);
  },

  async searchRoles({ domainId, search } = {}) {
    const params = {};
    if (domainId) params.domainId = domainId;
    if (search) params.search = search;
    const res = await httpClient.get('/career/roles', { params });
    return unwrapEnvelope(res);
  },

  async getRole(id) {
    const res = await httpClient.get(`/career/roles/${id}`);
    return unwrapEnvelope(res);
  },

  async getCareerMatches() {
    const res = await httpClient.get('/career/match');
    return unwrapEnvelope(res);
  },
};

export const transitionService = {
  async getTransitionAnalysis(targetRoleId) {
    const res = await httpClient.get('/transition/analysis', {
      params: { targetRoleId },
    });
    return unwrapEnvelope(res);
  },
};

export const goalService = {
  async getActiveGoal() {
    const res = await httpClient.get('/goal/active');
    return unwrapEnvelope(res);
  },

  async setGoal({ targetRoleId, targetTimelineMonths, notes }) {
    const res = await httpClient.post('/goal', {
      targetRoleId,
      targetTimelineMonths: targetTimelineMonths || 6,
      notes: notes || undefined,
    });
    return unwrapEnvelope(res);
  },
};

export const learningService = {
  async getResources({ skillId, difficulty, pricing, search } = {}) {
    const params = {};
    if (skillId) params.skillId = skillId;
    if (difficulty) params.difficulty = difficulty;
    if (pricing) params.pricing = pricing;
    if (search) params.search = search;
    const res = await httpClient.get('/learning/resources', { params });
    return unwrapEnvelope(res);
  },

  async getBookmarks() {
    const res = await httpClient.get('/learning/bookmarks');
    return unwrapEnvelope(res);
  },

  async addBookmark({ resourceId, notes }) {
    const res = await httpClient.post('/learning/bookmarks', { resourceId, notes });
    return unwrapEnvelope(res);
  },

  async removeBookmark(resourceId) {
    const res = await httpClient.delete(`/learning/bookmarks/${resourceId}`);
    return unwrapEnvelope(res);
  },
};

export const roadmapService = {
  async getActiveRoadmap() {
    const res = await httpClient.get('/roadmap/active');
    return unwrapEnvelope(res);
  },

  async generateRoadmap({ targetRoleId, goalId }) {
    const res = await httpClient.post('/roadmap/generate', { targetRoleId, goalId });
    return unwrapEnvelope(res);
  },

  async completeMilestone(milestoneId) {
    const res = await httpClient.post(`/roadmap/milestones/${milestoneId}/complete`);
    return unwrapEnvelope(res);
  },
};

export const progressService = {
  async getPassport() {
    const res = await httpClient.get('/progress/passport');
    return unwrapEnvelope(res);
  },
};

export const dashboardService = {
  async getDashboardSummary() {
    const res = await httpClient.get('/dashboard/summary');
    return unwrapEnvelope(res);
  },
};

export const aiService = {
  async explainAssessment(req) {
    const res = await httpClient.post('/ai/explain/assessment', req);
    return unwrapEnvelope(res);
  },

  async explainCareerMatch(req) {
    const res = await httpClient.post('/ai/explain/career-match', req);
    return unwrapEnvelope(res);
  },

  async explainTransition(req) {
    const res = await httpClient.post('/ai/explain/transition', req);
    return unwrapEnvelope(res);
  },

  async explainSkillGap(req) {
    const res = await httpClient.post('/ai/explain/skill-gap', req);
    return unwrapEnvelope(res);
  },
};
