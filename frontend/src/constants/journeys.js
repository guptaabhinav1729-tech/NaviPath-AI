export const JOURNEYS = {
  DISCOVER: {
    id: 'DISCOVER',
    title: 'Discover My Career',
    shortLabel: 'Discover',
    audience: 'Students & Career Explorers',
    tagline: 'Uncover aligned directions through structured profiling and RIASEC exploration.',
    description:
      'Start from your academic background, interests, and real-world constraints. Complete the 60-item RIASEC exploratory assessment, compare multidisciplinary roles, and build a grounded starter roadmap.',
    recommendedEntryRoute: '/onboarding',
    badgeTone: 'sky',
    steps: [
      'Select your exploratory goals & practical constraints',
      'Complete the 60-item RIASEC interest inventory',
      'Review Interest Compatibility, Skill Readiness & Feasibility',
      'Compare up to 3 careers & launch a starter roadmap',
    ],
  },
  SWITCH: {
    id: 'SWITCH',
    title: 'Switch My Career',
    shortLabel: 'Switch',
    audience: 'Career Transitioners',
    tagline: 'Map transferable skills and close prioritized gaps into a new field.',
    description:
      'Document your existing profession and explicit 0–4 skill inventory without job-title assumptions. Discover which capabilities carry over, what needs upskilling, and follow a structured transition plan.',
    recommendedEntryRoute: '/onboarding',
    badgeTone: 'teal',
    steps: [
      'Capture current profession & explicit 0–4 skill inventory',
      'Optionally explore RIASEC fit or choose a target career',
      'Analyze Transferable, Improvable & Missing skills',
      'Close priority gaps via verified Learning Hub resources',
    ],
  },
  ADVANCE: {
    id: 'ADVANCE',
    title: 'Advance My Career',
    shortLabel: 'Advance',
    audience: 'Working Professionals',
    tagline: 'Benchmark current competencies against senior or specialized target roles.',
    description:
      'Identify the exact technical, domain, and leadership prerequisites between your current role and your next level. Turn curated learning and practical projects into Career Passport milestones.',
    recommendedEntryRoute: '/onboarding',
    badgeTone: 'indigo',
    steps: [
      'Benchmark explicit competencies & completed projects',
      'Select a senior or specialist advancement target',
      'Review requirement-coverage readiness & prerequisite order',
      'Execute phased milestones & track Career Passport growth',
    ],
  },
};

export const JOURNEY_LIST = [JOURNEYS.DISCOVER, JOURNEYS.SWITCH, JOURNEYS.ADVANCE];

export function normalizeJourneyId(value) {
  if (!value) return null;
  const upper = String(value).trim().toUpperCase();
  return Object.hasOwn(JOURNEYS, upper) ? upper : null;
}
