import { RIASEC_DIMENSIONS, RIASEC_QUESTIONS } from '../constants/riasec';
import {
  CAREER_ROLES_FIXTURE,
  LEARNING_RESOURCES_FIXTURE,
  SKILLS_CATALOG_FIXTURE,
} from '../fixtures/devFixtures';

/**
 * Contract-boundary service adapters for M02–M12.
 * ---------------------------------------------------------------------------
 * Currently backed by deterministic client-side logic over explicitly labeled
 * Development Fixtures because docs/API_CONTRACT.md Section 7 marks M02–M12
 * endpoints [PENDING — BACKEND ENGINEERING OWNERSHIP].
 *
 * Replace individual adapter methods with live `httpClient` calls as each
 * backend module publishes its approved DTOs in docs/API_CONTRACT.md.
 */

export const PENDING_BACKEND_CONTRACTS = {
  profile: 'M02-BE-01 (API_CONTRACT Section 7.1 — Pending Backend Ownership)',
  assessment: 'M03-BE-01 (API_CONTRACT Section 7.2 — Pending Backend Ownership)',
  career: 'M04-BE-01 (API_CONTRACT Section 7.3 — Pending Backend Ownership)',
  transition: 'M04-BE-02 (API_CONTRACT Section 7.4 — Pending Backend Ownership)',
  ai: 'M04-BE-03 (API_CONTRACT Section 7.5 — Pending Backend Ownership)',
  learning: 'M05-BE-01 (API_CONTRACT Section 7.6 — Pending Backend Ownership)',
  roadmap: 'M05-BE-01 (API_CONTRACT Section 7.6 — Pending Backend Ownership)',
  dashboard: 'M06-BE-01 (API_CONTRACT Section 7.7 — Pending Backend Ownership)',
};

export function computeRiasecScoresFromResponses(responsesMap) {
  const rawScores = { R: 0, I: 0, A: 0, S: 0, E: 0, C: 0 };
  const counts = { R: 0, I: 0, A: 0, S: 0, E: 0, C: 0 };

  for (const question of RIASEC_QUESTIONS) {
    const val = Number(responsesMap?.[question.id]);
    if (val >= 1 && val <= 5) {
      rawScores[question.dimension] += val;
      counts[question.dimension] += 1;
    }
  }

  const normalizedScores = {};
  for (const dim of RIASEC_DIMENSIONS) {
    const minPossible = 10;
    const maxPossible = 50;
    const raw = rawScores[dim.code];
    const normalized = counts[dim.code] === 10 ? Math.round(((raw - minPossible) / (maxPossible - minPossible)) * 100) : 0;
    normalizedScores[dim.code] = Math.max(0, Math.min(100, normalized));
  }

  // Deterministic tie-breaking: descending normalized score, then canonical R->I->A->S->E->C order
  const canonicalOrder = ['R', 'I', 'A', 'S', 'E', 'C'];
  const ranked = [...RIASEC_DIMENSIONS]
    .map((dim) => ({
      ...dim,
      rawScore: rawScores[dim.code],
      normalizedScore: normalizedScores[dim.code],
    }))
    .sort((a, b) => {
      if (b.normalizedScore !== a.normalizedScore) return b.normalizedScore - a.normalizedScore;
      return canonicalOrder.indexOf(a.code) - canonicalOrder.indexOf(b.code);
    });

  const hollandCode = ranked
    .slice(0, 3)
    .map((d) => d.code)
    .join('');

  const hasTiesInTopThree = ranked[2]?.normalizedScore === ranked[3]?.normalizedScore;

  return {
    isDevelopmentFixture: true,
    contractReference: PENDING_BACKEND_CONTRACTS.assessment,
    completedAt: new Date().toISOString(),
    answeredCount: Object.values(counts).reduce((sum, c) => sum + c, 0),
    totalQuestions: RIASEC_QUESTIONS.length,
    rawScores,
    normalizedScores,
    rankedDimensions: ranked,
    hollandCode,
    tieNotice: hasTiesInTopThree
      ? 'Tie detected at top-3 cutoff; resolved deterministically using canonical RIASEC order.'
      : null,
  };
}

export function computeSkillCoverage(userSkillsMap, targetRole) {
  const transferable = [];
  const needsImprovement = [];
  const missing = [];
  let achievedPoints = 0;
  let totalRequiredPoints = 0;

  for (const req of targetRole.requiredSkills) {
    const userLevel = Number(userSkillsMap?.[req.skillId] ?? 0);
    const clampedUser = Math.max(0, Math.min(4, userLevel));
    totalRequiredPoints += req.targetLevel;
    achievedPoints += Math.min(clampedUser, req.targetLevel);

    const entry = {
      ...req,
      userLevel: clampedUser,
      gap: Math.max(0, req.targetLevel - clampedUser),
    };

    if (clampedUser >= req.targetLevel) {
      transferable.push(entry);
    } else if (clampedUser > 0) {
      needsImprovement.push(entry);
    } else {
      missing.push(entry);
    }
  }

  const coveragePercent =
    totalRequiredPoints > 0 ? Math.round((achievedPoints / totalRequiredPoints) * 100) : 0;

  const prioritizedGaps = [...missing, ...needsImprovement].sort((a, b) => {
    if (a.priority !== b.priority) return a.priority === 'CORE' ? -1 : 1;
    return b.gap - a.gap;
  });

  return {
    transferable,
    needsImprovement,
    missing,
    prioritizedGaps,
    coveragePercent,
  };
}

export function computeDiscoveryRecommendations({ profile, riasecResult, roles = CAREER_ROLES_FIXTURE }) {
  const userSkillsMap = profile?.skills || {};
  const userNormalizedRiasec = riasecResult?.normalizedScores || null;

  return roles.map((role) => {
    if (role.supportTier === 'AI_EXPLORATORY') {
      return {
        ...role,
        interestCompatibility: null,
        skillReadiness: null,
        pathwayFeasibility: 'Exploratory',
        rationale:
          'Classified as AI_EXPLORATORY: numerical compatibility scores are withheld per FR-CAREER-004 until full skill taxonomy validation.',
        aiExplanation: {
          available: false,
          fallbackUsed: true,
          summary:
            'Deterministic exploratory outline active. Backend Gemini explanation service (M11-A / D7) is pending backend contract completion.',
        },
        isDevelopmentFixture: true,
      };
    }

    // Interest compatibility: weighted cosine-like alignment when RIASEC exists, else null
    let interestCompatibility = null;
    if (userNormalizedRiasec) {
      let weightedSum = 0;
      let weightTotal = 0;
      for (const dim of ['R', 'I', 'A', 'S', 'E', 'C']) {
        const roleWeight = role.riasecWeights[dim] || 0;
        const userScore = userNormalizedRiasec[dim] || 0;
        weightedSum += roleWeight * userScore;
        weightTotal += roleWeight;
      }
      interestCompatibility = weightTotal > 0 ? Math.round(weightedSum / weightTotal) : 50;
    }

    const skillEval = computeSkillCoverage(userSkillsMap, role);
    const weeklyHours = Number(profile?.weeklyHours || 0);
    let pathwayFeasibility = 'Moderate';
    if (weeklyHours >= 10 || skillEval.coveragePercent >= 60) {
      pathwayFeasibility = 'High';
    } else if (weeklyHours > 0 && weeklyHours < 5 && skillEval.coveragePercent < 25) {
      pathwayFeasibility = 'Stretch';
    }

    return {
      ...role,
      interestCompatibility,
      skillReadiness: skillEval.coveragePercent,
      pathwayFeasibility,
      skillBreakdown: skillEval,
      rationale: `${skillEval.transferable.length} of ${role.requiredSkills.length} required skills meet target level; ${skillEval.missing.length} missing, ${skillEval.needsImprovement.length} to strengthen.`,
      aiExplanation: {
        available: false,
        fallbackUsed: true,
        summary: `Deterministic explanation: ${role.title} aligns with ${
          role.riasecWeights.I >= 75
            ? 'Investigative analytical inquiry'
            : role.riasecWeights.A >= 75
              ? 'Artistic human-centered synthesis'
              : role.riasecWeights.E >= 75
                ? 'Enterprising strategic leadership'
                : 'structured domain execution'
        }. Server-side Gemini personalization (M11-A) will enrich this rationale once backend integration is active.`,
      },
      isDevelopmentFixture: true,
    };
  });
}

export function buildBasicRoadmapForRole(role, userSkillsMap = {}) {
  if (!role) return null;
  const skillEval = computeSkillCoverage(userSkillsMap, role);
  const gapSkillIds = new Set(skillEval.prioritizedGaps.map((g) => g.skillId));

  const coreResources = LEARNING_RESOURCES_FIXTURE.filter((res) =>
    res.skillIds.some((id) => gapSkillIds.has(id)),
  );
  const fallbackResources = LEARNING_RESOURCES_FIXTURE.filter((res) =>
    res.skillIds.some((id) => role.requiredSkills.some((r) => r.skillId === id)),
  );
  const selectedResources = coreResources.length > 0 ? coreResources : fallbackResources;

  return {
    isDevelopmentFixture: true,
    contractReference: PENDING_BACKEND_CONTRACTS.roadmap,
    roleId: role.id,
    roleTitle: role.title,
    sector: role.sector,
    coveragePercent: skillEval.coveragePercent,
    phases: [
      {
        id: `${role.id}-phase-1`,
        order: 1,
        title: 'Phase 1: Core Prerequisite Alignment',
        summary: 'Close foundational prerequisites and establish baseline vocabulary.',
        milestones: [
          {
            id: `${role.id}-m1`,
            title: `Verify prerequisites: ${role.prerequisites.join(' & ')}`,
            skillNames: role.prerequisites,
            resources: selectedResources.slice(0, 2),
            practicalProject: `Write a structured 1-page domain brief summarizing ${role.title} responsibilities and core deliverables.`,
          },
          {
            id: `${role.id}-m2`,
            title: `Build core competencies (${role.requiredSkills
              .filter((s) => s.priority === 'CORE')
              .map((s) => s.skillName)
              .slice(0, 2)
              .join(', ')})`,
            skillNames: role.requiredSkills.filter((s) => s.priority === 'CORE').map((s) => s.skillName),
            resources: selectedResources.slice(0, 3),
            practicalProject: `Complete one scoped artifact applying ${role.requiredSkills[0]?.skillName || 'core role methods'} with clear documentation.`,
          },
        ],
      },
      {
        id: `${role.id}-phase-2`,
        order: 2,
        title: 'Phase 2: Applied Portfolio & Role Readiness',
        summary: 'Demonstrate competence through practical artifacts before targeting applications.',
        milestones: [
          {
            id: `${role.id}-m3`,
            title: 'Deliver an end-to-end applied portfolio case study',
            skillNames: role.requiredSkills.map((s) => s.skillName),
            resources: selectedResources.slice(1, 4),
            practicalProject: `Build and review an end-to-end case study tailored to ${role.domain} showing measurable assumptions and tradeoffs.`,
          },
          {
            id: `${role.id}-m4`,
            title: 'Conduct self-audit against target skill-coverage checklist',
            skillNames: ['Skill Inventory Audit', 'Career Passport Reflection'],
            resources: [],
            practicalProject: `Update your explicit 0–4 skill levels and Career Passport evidence log for ${role.title}.`,
          },
        ],
      },
    ],
  };
}

export function getSkillsCatalogFixture() {
  return SKILLS_CATALOG_FIXTURE;
}

export function getLearningCatalogFixture() {
  return LEARNING_RESOURCES_FIXTURE;
}

export function getCareerRolesFixture() {
  return CAREER_ROLES_FIXTURE;
}
