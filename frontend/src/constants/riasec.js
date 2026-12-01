// Holland Code (RIASEC) dimensions and 60-item exploratory assessment bank
// (10 items per dimension across R, I, A, S, E, C using a 1–5 Likert response scale; FR-ASSESSMENT-001).
// Note: Used as frontend development fixture bank until M03-BE-01 question endpoint is published.

export const RIASEC_DIMENSIONS = [
  {
    code: 'R',
    name: 'Realistic',
    summary: 'Hands-on, practical work with tools, systems, hardware, operations, or physical environments.',
  },
  {
    code: 'I',
    name: 'Investigative',
    summary: 'Analytical problem-solving, research, data inquiry, hypothesis testing, and complex reasoning.',
  },
  {
    code: 'A',
    name: 'Artistic',
    summary: 'Creative expression, visual/interaction design, storytelling, original synthesis, and aesthetics.',
  },
  {
    code: 'S',
    name: 'Social',
    summary: 'Teaching, mentoring, healthcare support, collaboration, and helping people develop or thrive.',
  },
  {
    code: 'E',
    name: 'Enterprising',
    summary: 'Leading initiatives, strategic persuasion, decision-making, entrepreneurship, and organizational growth.',
  },
  {
    code: 'C',
    name: 'Conventional',
    summary: 'Structured organization, compliance, financial accuracy, process reliability, and quality assurance.',
  },
];

export const RIASEC_SCALE_OPTIONS = [
  { value: 1, label: 'Strongly Dislike', shortLabel: '1' },
  { value: 2, label: 'Dislike', shortLabel: '2' },
  { value: 3, label: 'Neutral', shortLabel: '3' },
  { value: 4, label: 'Like', shortLabel: '4' },
  { value: 5, label: 'Strongly Like', shortLabel: '5' },
];

const DIMENSION_ITEMS = {
  R: [
    'Assemble, test, or troubleshoot mechanical or electronic equipment',
    'Inspect physical infrastructure, energy systems, or site operations for safety',
    'Configure laboratory instruments or diagnostic hardware',
    'Build functional prototypes using physical materials or fabrication tools',
    'Monitor environmental field sensors or renewable energy installations',
    'Optimize manufacturing workflows or supply-chain logistics on the floor',
    'Diagnose and repair technical faults in networks or physical systems',
    'Work outdoors collecting environmental, geological, or agricultural measurements',
    'Draft precise technical schematics or CAD layouts for physical products',
    'Operate specialized simulation equipment or clinical technical devices',
  ],
  I: [
    'Analyze complex datasets to uncover hidden patterns or root causes',
    'Investigate how biological, medical, or scientific processes work',
    'Design controlled experiments or A/B tests to validate a hypothesis',
    'Write algorithms or statistical models to solve quantitative problems',
    'Read peer-reviewed research or technical papers to evaluate new methods',
    'Audit financial, operational, or clinical data for subtle anomalies',
    'Break down an ambiguous engineering problem into verifiable logical steps',
    'Evaluate climate, sustainability, or public-health metrics using evidence',
    'Model risk scenarios or forecast outcomes from historical observations',
    'Research emerging technologies to determine technical feasibility',
  ],
  A: [
    'Design clear, visually engaging digital interfaces or user journeys',
    'Write compelling stories, educational scripts, or brand narratives',
    'Create visual identities, illustrations, or editorial layouts',
    'Reimagine an outdated product experience with human-centered design',
    'Produce multimedia presentations or interactive learning materials',
    'Brainstorm original concepts for campaigns, exhibits, or digital media',
    'Craft typography, color hierarchies, and accessible visual systems',
    'Synthesize abstract ideas into intuitive diagrams or prototypes',
    'Edit photography, video, or audio content to communicate a clear mood',
    'Explore unconventional approaches to complex creative challenges',
  ],
  S: [
    'Coach or tutor students or colleagues through difficult concepts',
    'Design inclusive curriculum or training programs for diverse learners',
    'Collaborate closely with patients, clients, or communities to support well-being',
    'Facilitate workshops where groups align on shared decisions',
    'Listen actively to user or stakeholder needs and advocate for solutions',
    'Coordinate community health, education, or workforce readiness initiatives',
    'Guide teammates through constructive feedback and skill development',
    'Mediate disagreements to help cross-functional teams work effectively',
    'Adapt explanations so beginners can grasp complex technical topics',
    'Support onboarding and retention programs that help people succeed',
  ],
  E: [
    'Lead a cross-functional project team toward a measurable milestone',
    'Pitch a new product strategy, initiative, or business case to stakeholders',
    'Negotiate partnerships, vendor scopes, or commercial agreements',
    'Identify underserved market opportunities and launch new offerings',
    'Set quarterly priorities and allocate resources across competing goals',
    'Drive growth campaigns based on customer positioning and conversion metrics',
    'Make decisive calls under uncertainty when project scope shifts',
    'Represent an organization in executive reviews or client briefings',
    'Coordinate go-to-market launches across product, sales, and operations',
    'Take ownership of revenue, adoption, or strategic impact targets',
  ],
  C: [
    'Maintain accurate financial ledgers, budgets, or audit trails',
    'Establish clear standard operating procedures and quality checklists',
    'Verify regulatory, privacy, or clinical compliance documentation',
    'Organize structured databases, catalogs, or versioned records',
    'Reconcile invoices, project schedules, or resource allocations',
    'Review legal, procurement, or policy documents for consistency',
    'Create repeatable reporting templates with strict validation rules',
    'Track project milestones, risk registers, and delivery dependencies',
    'Standardize metadata tagging so large catalogs stay searchable',
    'Perform systematic QA checks before releasing work to users',
  ],
};

// Interleave R-I-A-S-E-C items evenly across 60 questions (10 cycles of 6 items)
export const RIASEC_QUESTIONS = Array.from({ length: 10 }, (_, cycleIdx) =>
  RIASEC_DIMENSIONS.map((dim, dimIdx) => ({
    id: `riasec-${cycleIdx * 6 + dimIdx + 1}`,
    number: cycleIdx * 6 + dimIdx + 1,
    dimension: dim.code,
    dimensionName: dim.name,
    prompt: DIMENSION_ITEMS[dim.code][cycleIdx],
  })),
).flat();
