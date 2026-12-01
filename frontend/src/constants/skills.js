// Documented 0–4 self-reported skill proficiency scale (FR-PROFILE-004, D2)
export const SKILL_PROFICIENCY_SCALE = [
  { level: 0, label: 'None / Unfamiliar', shortLabel: '0 · Unfamiliar' },
  { level: 1, label: 'Awareness / Foundational', shortLabel: '1 · Foundational' },
  { level: 2, label: 'Applied / Working', shortLabel: '2 · Working' },
  { level: 3, label: 'Proficient / Independent', shortLabel: '3 · Proficient' },
  { level: 4, label: 'Advanced / Deep Expertise', shortLabel: '4 · Advanced' },
];

// Approved multidisciplinary career coverage sectors (FR-CAREER-002, D4)
export const CAREER_SECTORS = [
  'Technology',
  'Core Engineering',
  'Business & Management',
  'Finance',
  'Marketing',
  'Design',
  'Healthcare',
  'Education',
  'Emerging & Sustainable Careers',
];

export const LEARNING_MODES = ['Self-Paced Online', 'Cohort / Live Online', 'Hybrid', 'In-Person', 'Reading & Documentation'];

export const BUDGET_TIERS = [
  { id: 'FREE_ONLY', label: 'Free resources only' },
  { id: 'LOW_BUDGET', label: 'Up to $50 / month (or equivalent)' },
  { id: 'MODERATE', label: '$50–$200 / month' },
  { id: 'FLEXIBLE', label: 'Flexible / Employer-sponsored' },
];

export const SUPPORT_TIER_META = {
  FULLY_SUPPORTED: {
    label: 'Fully Supported',
    description: 'Complete deterministic taxonomy, skill mapping, and curated learning catalog coverage.',
  },
  PARTIALLY_SUPPORTED: {
    label: 'Partially Supported',
    description: 'Core skills mapped; supplementary resources may require broader domain browsing.',
  },
  AI_EXPLORATORY: {
    label: 'AI Exploratory',
    description: 'Exploratory outline only; numerical compatibility scores are intentionally withheld.',
  },
};

// Canonical skills catalog aligned with Database V2 migration (42 canonical skills)
export const CANONICAL_SKILLS_CATALOG = [
  { id: 'sql-relational', name: 'SQL & Relational Databases', category: 'Data & Systems' },
  { id: 'python', name: 'Python Programming', category: 'Programming & Analytics' },
  { id: 'java', name: 'Java Programming', category: 'Programming & Analytics' },
  { id: 'javascript', name: 'JavaScript (ES6+)', category: 'Programming & Analytics' },
  { id: 'html-css', name: 'HTML5 & CSS3', category: 'Programming & Analytics' },
  { id: 'git-version-control', name: 'Git & Version Control', category: 'Engineering' },
  { id: 'rest-api-design', name: 'REST API & Backend Architecture', category: 'Engineering' },
  { id: 'data-structures-algorithms', name: 'Data Structures & Algorithms', category: 'Engineering' },
  { id: 'software-testing-qa', name: 'Software Testing & Debugging', category: 'Engineering' },
  { id: 'cloud-ci-cd-basics', name: 'Cloud & CI/CD Fundamentals', category: 'Engineering' },
  { id: 'data-cleaning-wrangling', name: 'Data Cleaning & Preparation', category: 'Data & Systems' },
  { id: 'data-visualization', name: 'Data Visualization & Storytelling', category: 'Communication' },
  { id: 'statistics-probability', name: 'Applied Statistics & Probability', category: 'Analytical Reasoning' },
  { id: 'spreadsheet-modeling', name: 'Spreadsheet & Analytical Modeling', category: 'Finance' },
  { id: 'machine-learning-foundations', name: 'Machine Learning Foundations', category: 'AI & Data' },
  { id: 'deep-learning-neural-nets', name: 'Neural Networks & Deep Learning', category: 'AI & Data' },
  { id: 'applied-ai-prompt-eval', name: 'Applied AI Systems & Evaluation', category: 'AI & Data' },
  { id: 'ai-governance-ethics', name: 'AI Ethics & Risk Governance', category: 'Sustainability & Policy' },
  { id: 'engineering-math-modeling', name: 'Engineering Mathematics & Modeling', category: 'Core Engineering' },
  { id: 'cad-technical-drawing', name: 'CAD & Technical Systems Modeling', category: 'Core Engineering' },
  { id: 'structural-analysis-design', name: 'Structural Analysis & Mechanics', category: 'Core Engineering' },
  { id: 'mechanical-thermo-systems', name: 'Mechanical & Thermal Systems Analysis', category: 'Core Engineering' },
  { id: 'engineering-qa-safety', name: 'Engineering Quality & Safety Compliance', category: 'Core Engineering' },
  { id: 'ui-design-systems', name: 'UI Visual & Component Systems', category: 'Design' },
  { id: 'ux-research-usability', name: 'UX Research & Usability Testing', category: 'Design' },
  { id: 'wireframing-prototyping', name: 'Wireframing & Interactive Prototyping', category: 'Design' },
  { id: 'graphic-layout-branding', name: 'Visual Hierarchy, Typography & Branding', category: 'Design' },
  { id: 'accessibility-wcag', name: 'Digital Accessibility (WCAG)', category: 'Design' },
  { id: 'project-planning-delivery', name: 'Project Planning & Agile Delivery', category: 'Leadership' },
  { id: 'product-strategy-roadmapping', name: 'Product Discovery & Roadmapping', category: 'Product & Strategy' },
  { id: 'stakeholder-communication', name: 'Cross-Functional Stakeholder Communication', category: 'Leadership' },
  { id: 'analytical-problem-solving', name: 'Structured Analytical Problem Solving', category: 'Analytical Reasoning' },
  { id: 'financial-statement-analysis', name: 'Financial Statement & Ratio Analysis', category: 'Finance' },
  { id: 'valuation-budgeting', name: 'Budgeting, Forecasting & Valuation', category: 'Finance' },
  { id: 'digital-marketing-channels', name: 'Digital Marketing Channels & Funnels', category: 'Marketing' },
  { id: 'seo-content-strategy', name: 'SEO & Content Marketing Strategy', category: 'Marketing' },
  { id: 'marketing-analytics', name: 'Marketing Performance Analytics', category: 'Marketing' },
  { id: 'curriculum-instructional-design', name: 'Curriculum & Instructional Design', category: 'Education' },
  { id: 'pedagogy-facilitation', name: 'Teaching, Mentoring & Facilitation', category: 'Education' },
  { id: 'learning-assessment-design', name: 'Learning Evaluation & Rubric Design', category: 'Education' },
  { id: 'public-health-informatics', name: 'Public Health & Health Data Fundamentals', category: 'Healthcare' },
  { id: 'sustainability-esg-analysis', name: 'Sustainability & Climate Systems Analysis', category: 'Sustainability & Policy' },
];

export const KNOWN_SKILL_ID_MAP = {
  'skill-sql': 'SQL & Relational Databases',
  'skill-python': 'Python Programming',
  'skill-stats': 'Applied Statistics & Probability',
  'skill-viz': 'Data Visualization & Storytelling',
  'skill-sys-design': 'Systems & Architecture Design',
  'skill-cad': 'CAD & Technical Systems Modeling',
  'skill-qa': 'Software Testing & Quality Assurance',
  'skill-fin-model': 'Financial Modeling & Budgeting',
  'skill-product': 'Product Discovery & Roadmapping',
  'skill-ux-research': 'UX Research & Usability Testing',
  'skill-ui-systems': 'UI Visual & Component Systems',
  'skill-curriculum': 'Curriculum & Instructional Design',
  'skill-health-info': 'Public Health & Health Data Fundamentals',
  'skill-lifecycle': 'Sustainability & Climate Systems Analysis',
  'skill-campaign': 'Digital Marketing Channels & Funnels',
  'skill-stakeholder': 'Cross-Functional Stakeholder Communication',
};

const CANONICAL_SKILL_MAP = Object.fromEntries(
  CANONICAL_SKILLS_CATALOG.map((s) => [s.id, s.name]),
);

export function formatSkillName(skillIdentifier) {
  if (!skillIdentifier) return '';
  const str = String(skillIdentifier).trim();

  // 1. Direct canonical lookup
  if (CANONICAL_SKILL_MAP[str]) return CANONICAL_SKILL_MAP[str];

  // 2. Known legacy / fixture id lookup
  if (KNOWN_SKILL_ID_MAP[str]) return KNOWN_SKILL_ID_MAP[str];

  // 3. Normalized slug formatting if string has dashes or starts with 'skill-'
  if (str.startsWith('skill-') || str.includes('-')) {
    return str
      .replace(/^skill-/, '')
      .split('-')
      .map((w) => {
        const lower = w.toLowerCase();
        if (lower === 'ui') return 'UI';
        if (lower === 'ux') return 'UX';
        if (lower === 'sql') return 'SQL';
        if (lower === 'qa') return 'QA';
        if (lower === 'cad') return 'CAD';
        if (lower === 'wcag') return 'WCAG';
        if (lower === 'esg') return 'ESG';
        if (lower === 'api') return 'API';
        if (lower === 'ci') return 'CI';
        if (lower === 'cd') return 'CD';
        return w.charAt(0).toUpperCase() + w.slice(1);
      })
      .join(' ');
  }

  return str;
}
