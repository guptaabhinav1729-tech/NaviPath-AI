-- =============================================================================
-- NaviPath AI — Flyway Migration V5
-- Module: M04 (Career Knowledge Base Reference Data)
-- Scope: 9 Multidisciplinary Sectors, Domains, 17 Roles (all 3 support tiers),
--        Role-Interest RIASEC Mappings, Role-Skill Requirements,
--        Representative Career Transition Paths & Transferable Skill Mappings
-- Provenance: Original multidisciplinary synthesis (zero fabricated stats/salaries)
-- =============================================================================

-- 1. Career Sectors (9 approved multidisciplinary sectors per D4 & FR-CAREER-002)
INSERT INTO career_sectors (slug, name, description, display_order, is_active) VALUES
('technology', 'Technology', 'Software engineering, data analytics, applied artificial intelligence, cloud infrastructure, and digital systems.', 1, 1),
('core-engineering', 'Core Engineering', 'Civil, structural, mechanical, thermal, industrial, and physical systems engineering.', 2, 1),
('business-management', 'Business & Management', 'Project delivery, product strategy, operations coordination, and cross-functional leadership.', 3, 1),
('finance', 'Finance', 'Financial analysis, budgeting, corporate valuation, accounting rigor, and capital planning.', 4, 1),
('marketing', 'Marketing', 'Digital acquisition channels, content strategy, audience research, and campaign performance analytics.', 5, 1),
('design', 'Design', 'Visual communication, graphic branding, user research, interface systems, and accessible product design.', 6, 1),
('healthcare', 'Healthcare', 'Public health programs, clinical operations support, health data coordination, and community wellbeing.', 7, 1),
('education', 'Education', 'Classroom instruction, curriculum development, instructional design, and learning assessment.', 8, 1),
('emerging-sustainable', 'Emerging & Sustainable Careers', 'Climate analytics, ESG transition planning, clean systems, and responsible technology governance.', 9, 1);

-- 2. Career Domains
INSERT INTO career_domains (sector_id, slug, name, description, display_order, is_active)
SELECT s.id, d.slug, d.name, d.description, d.display_order, 1
FROM career_sectors s
JOIN (
    SELECT 'technology' AS sector_slug, 'software-engineering' AS slug, 'Software & Application Engineering' AS name, 'Designing, building, testing, and maintaining reliable software applications and APIs.' AS description, 1 AS display_order
    UNION ALL SELECT 'technology', 'data-and-ai', 'Data Analytics & Applied AI', 'Analyzing structured datasets, building predictive models, and engineering responsible AI features.', 2
    UNION ALL SELECT 'technology', 'cloud-platform-ops', 'Cloud & Platform Operations', 'Automating build pipelines, deployment reliability, and cloud runtime environments.', 3
    UNION ALL SELECT 'core-engineering', 'civil-infrastructure', 'Civil & Structural Engineering', 'Designing, analyzing, and assuring safe physical infrastructure and built environments.', 1
    UNION ALL SELECT 'core-engineering', 'mechanical-systems', 'Mechanical & Industrial Systems', 'Modeling, designing, and optimizing mechanical components, thermal processes, and manufacturing systems.', 2
    UNION ALL SELECT 'business-management', 'delivery-and-product', 'Project & Product Management', 'Aligning user needs, delivery schedules, stakeholder priorities, and cross-functional execution.', 1
    UNION ALL SELECT 'finance', 'corporate-financial-analysis', 'Corporate Finance & Analysis', 'Interpreting financial statements, modeling budgets, and evaluating investment decisions.', 1
    UNION ALL SELECT 'marketing', 'digital-growth-marketing', 'Digital & Growth Marketing', 'Planning audience-centered campaigns, search visibility, and conversion analytics.', 1
    UNION ALL SELECT 'design', 'visual-and-product-design', 'Visual & Product Design (UI/UX)', 'Crafting visual brand communication, intuitive user flows, and accessible digital interfaces.', 1
    UNION ALL SELECT 'healthcare', 'public-health-informatics', 'Public Health & Health Informatics', 'Supporting population health programs, epidemiological reporting, and compliant health data workflows.', 1
    UNION ALL SELECT 'education', 'teaching-and-learning-design', 'Teaching & Instructional Design', 'Facilitating learner comprehension, designing structured curricula, and creating engaging learning experiences.', 1
    UNION ALL SELECT 'emerging-sustainable', 'climate-and-responsible-tech', 'Sustainability & Responsible Technology', 'Measuring environmental impact, supporting climate transitions, and governing ethical AI adoption.', 1
) d ON s.slug = d.sector_slug;

-- 3. Career Roles (17 roles across all 9 sectors and all 3 support tiers)
INSERT INTO career_roles (
    domain_id, slug, title, short_summary, role_overview,
    support_tier, entry_level_friendly, typical_education_level,
    recommended_weekly_hours, typical_work_mode, primary_holland_code,
    provenance_source, provenance_license, verified_at, is_active
)
SELECT dom.id, r.slug, r.title, r.short_summary, r.role_overview,
       r.support_tier, r.entry_level_friendly, r.typical_education_level,
       r.recommended_weekly_hours, r.typical_work_mode, r.primary_holland_code,
       'NaviPath Curated Multidisciplinary Taxonomy (Original Synthesis)',
       'Project Internal Curated Reference',
       '2026-11-29', 1
FROM career_domains dom
JOIN (
    SELECT 'software-engineering' AS domain_slug,
           'software-developer' AS slug,
           'Software Developer' AS title,
           'Designs, writes, tests, and maintains software applications, backend APIs, and data-backed services.' AS short_summary,
           'Software Developers translate real-world problems into maintainable code, databases, and tested interfaces. Entry pathways include formal CS degrees as well as structured self-taught or engineering transitions built on core programming, SQL, Git, and automated testing.' AS role_overview,
           'FULLY_SUPPORTED' AS support_tier, 1 AS entry_level_friendly, 'BACHELORS' AS typical_education_level,
           12 AS recommended_weekly_hours, 'HYBRID' AS typical_work_mode, 'IRC' AS primary_holland_code
    UNION ALL SELECT 'data-and-ai', 'data-analyst', 'Data Analyst',
           'Cleans, queries, analyzes, and visualizes structured datasets to inform operational and strategic decisions.',
           'Data Analysts bridge raw data and decision-makers using SQL, spreadsheets, Python, applied statistics, and clear visual storytelling. Strong fit for analytical thinkers and transitioners from software, finance, or quantitative engineering.' ,
           'FULLY_SUPPORTED', 1, 'BACHELORS', 10, 'HYBRID', 'ICR'
    UNION ALL SELECT 'data-and-ai', 'ai-ml-engineer', 'AI / Machine Learning Engineer',
           'Builds, evaluates, and integrates machine learning models and reliable AI workflows into production software.',
           'AI / Machine Learning Engineers combine software engineering discipline, linear algebra/probability modeling, and ML/deep-learning frameworks to turn data into validated predictive or generative features with strict safety evaluation.',
           'FULLY_SUPPORTED', 0, 'BACHELORS', 14, 'HYBRID', 'IRC'
    UNION ALL SELECT 'cloud-platform-ops', 'cloud-devops-engineer', 'Cloud & DevOps Engineer',
           'Automates software delivery pipelines, infrastructure configuration, monitoring, and runtime reliability.',
           'Cloud & DevOps Engineers streamline how code moves from version control to reliable production environments through CI/CD automation, container fundamentals, and operational observability.',
           'PARTIALLY_SUPPORTED', 0, 'BACHELORS', 12, 'REMOTE', 'RCI'
    UNION ALL SELECT 'civil-infrastructure', 'civil-engineer', 'Civil Engineer',
           'Plans, designs, analyzes, and oversees construction and maintenance of structural and public infrastructure.',
           'Civil Engineers apply structural mechanics, CAD modeling, engineering mathematics, and strict safety standards to bridges, buildings, roads, and water systems. Many analytical and systems-modeling competencies transfer well to technical or project roles.',
           'FULLY_SUPPORTED', 1, 'BACHELORS', 12, 'ONSITE', 'RIC'
    UNION ALL SELECT 'mechanical-systems', 'mechanical-engineer', 'Mechanical Engineer',
           'Designs, models, and tests mechanical devices, thermal systems, and industrial machinery.',
           'Mechanical Engineers work across CAD modeling, kinematics, thermodynamics, quality assurance, and quantitative problem solving. Their mathematical modeling background creates strong bridges toward simulation, robotics, and applied AI engineering.',
           'FULLY_SUPPORTED', 1, 'BACHELORS', 12, 'ONSITE', 'RIC'
    UNION ALL SELECT 'delivery-and-product', 'technical-project-manager', 'Technical Project Manager',
           'Coordinates engineering schedules, delivery milestones, risk mitigation, and stakeholder alignment.',
           'Technical Project Managers guide multidisciplinary teams from scope definition to delivery by combining agile planning, risk tracking, clear communication, and enough technical fluency to navigate trade-offs.',
           'FULLY_SUPPORTED', 0, 'BACHELORS', 10, 'HYBRID', 'ECS'
    UNION ALL SELECT 'delivery-and-product', 'product-manager', 'Product Manager',
           'Defines product priorities, translates user research into roadmaps, and aligns design, engineering, and business goals.',
           'Product Managers connect user discovery, business objectives, and iterative delivery. They rely on structured problem framing, stakeholder communication, and quantitative metrics to guide what teams build next.',
           'PARTIALLY_SUPPORTED', 0, 'BACHELORS', 10, 'HYBRID', 'EIS'
    UNION ALL SELECT 'corporate-financial-analysis', 'financial-analyst', 'Financial Analyst',
           'Evaluates financial statements, builds budgets and forecasts, and prepares decision support models.',
           'Financial Analysts examine historical performance, build structured spreadsheet models, assess capital allocation, and communicate variance insights clearly to organizational leadership.',
           'FULLY_SUPPORTED', 1, 'BACHELORS', 10, 'HYBRID', 'CIE'
    UNION ALL SELECT 'digital-growth-marketing', 'digital-marketing-specialist', 'Digital Marketing Specialist',
           'Plans, executes, and measures digital campaigns across search, content, social, and lifecycle channels.',
           'Digital Marketing Specialists blend audience storytelling, SEO/content planning, and campaign conversion analytics to grow awareness and measurable engagement across digital channels.',
           'FULLY_SUPPORTED', 1, 'PORTFOLIO_BASED', 8, 'REMOTE', 'EAS'
    UNION ALL SELECT 'visual-and-product-design', 'graphic-designer', 'Graphic Designer',
           'Creates cohesive visual identities, typography systems, layouts, and brand communication assets.',
           'Graphic Designers translate messages into clear, memorable visual compositions across digital and print media using typography, color theory, hierarchy, and design tooling.',
           'FULLY_SUPPORTED', 1, 'PORTFOLIO_BASED', 10, 'HYBRID', 'AER'
    UNION ALL SELECT 'visual-and-product-design', 'ui-ux-designer', 'UI/UX Designer',
           'Researches user workflows and designs intuitive, accessible, interactive digital product interfaces.',
           'UI/UX Designers combine user research, wireframing, interactive prototyping, design systems, and WCAG accessibility standards to craft usable web and mobile experiences.',
           'FULLY_SUPPORTED', 1, 'PORTFOLIO_BASED', 10, 'HYBRID', 'AIS'
    UNION ALL SELECT 'public-health-informatics', 'health-informatics-coordinator', 'Health Informatics & Public Health Coordinator',
           'Organizes public health datasets, supports community program reporting, and protects sensitive health workflows.',
           'Health Informatics & Public Health Coordinators bridge healthcare delivery and structured data practices to monitor health indicators, improve clinic reporting quality, and uphold data privacy.',
           'PARTIALLY_SUPPORTED', 0, 'BACHELORS', 10, 'HYBRID', 'SIC'
    UNION ALL SELECT 'teaching-and-learning-design', 'school-academic-teacher', 'School & Academic Teacher',
           'Designs lessons, facilitates classroom learning, adapts instruction to diverse learners, and evaluates progress.',
           'Teachers plan structured curricula, explain complex concepts clearly, manage supportive learning environments, and design fair assessments—skills highly transferable to instructional design and training roles.',
           'FULLY_SUPPORTED', 1, 'BACHELORS', 10, 'ONSITE', 'SAE'
    UNION ALL SELECT 'teaching-and-learning-design', 'instructional-designer', 'Instructional Designer',
           'Architects structured digital courses, learning objectives, interactive activities, and competency assessments.',
           'Instructional Designers apply pedagogy, learning evaluation rubrics, multimedia prototyping, and accessibility practices to build engaging courses for universities, workplaces, and edtech platforms.',
           'FULLY_SUPPORTED', 1, 'MASTERS', 10, 'REMOTE', 'SAI'
    UNION ALL SELECT 'climate-and-responsible-tech', 'sustainability-climate-analyst', 'Sustainability & Climate Analyst',
           'Analyzes environmental footprints, ESG disclosures, and practical decarbonization initiatives.',
           'Sustainability & Climate Analysts combine quantitative spreadsheet/data analysis, environmental systems literacy, and stakeholder reporting to help organizations track sustainability goals.',
           'PARTIALLY_SUPPORTED', 0, 'BACHELORS', 10, 'HYBRID', 'ISC'
    UNION ALL SELECT 'climate-and-responsible-tech', 'ai-ethics-governance-specialist', 'AI Ethics & Responsible Tech Specialist',
           'Evaluates algorithmic risks, transparency, privacy safeguards, and responsible AI governance practices.',
           'AI Ethics & Responsible Tech Specialists examine how automated systems impact users and society, connecting policy frameworks, privacy minimization, and structured AI evaluation criteria. Classified as AI_EXPLORATORY in MVP while structured skill catalogs expand.',
           'AI_EXPLORATORY', 0, 'MASTERS', 8, 'HYBRID', 'IES'
) r ON dom.slug = r.domain_slug;

-- 4. Career-Interest Mappings (all 6 RIASEC dimensions per role for deterministic M05 scoring)
INSERT INTO role_interest_mappings (role_id, dimension, target_score, weight)
SELECT cr.id, rim.dimension, rim.target_score, rim.weight
FROM career_roles cr
JOIN (
    -- Software Developer (IRC)
    SELECT 'software-developer' AS slug, 'R' AS dimension, 70.00 AS target_score, 0.200 AS weight UNION ALL
    SELECT 'software-developer', 'I', 90.00, 0.350 UNION ALL
    SELECT 'software-developer', 'A', 45.00, 0.100 UNION ALL
    SELECT 'software-developer', 'S', 40.00, 0.075 UNION ALL
    SELECT 'software-developer', 'E', 45.00, 0.075 UNION ALL
    SELECT 'software-developer', 'C', 70.00, 0.200 UNION ALL
    -- Data Analyst (ICR)
    SELECT 'data-analyst', 'R', 55.00, 0.150 UNION ALL
    SELECT 'data-analyst', 'I', 90.00, 0.350 UNION ALL
    SELECT 'data-analyst', 'A', 45.00, 0.075 UNION ALL
    SELECT 'data-analyst', 'S', 45.00, 0.075 UNION ALL
    SELECT 'data-analyst', 'E', 50.00, 0.100 UNION ALL
    SELECT 'data-analyst', 'C', 85.00, 0.250 UNION ALL
    -- AI / Machine Learning Engineer (IRC)
    SELECT 'ai-ml-engineer', 'R', 65.00, 0.175 UNION ALL
    SELECT 'ai-ml-engineer', 'I', 95.00, 0.400 UNION ALL
    SELECT 'ai-ml-engineer', 'A', 45.00, 0.075 UNION ALL
    SELECT 'ai-ml-engineer', 'S', 40.00, 0.075 UNION ALL
    SELECT 'ai-ml-engineer', 'E', 45.00, 0.075 UNION ALL
    SELECT 'ai-ml-engineer', 'C', 70.00, 0.200 UNION ALL
    -- Cloud & DevOps Engineer (RCI)
    SELECT 'cloud-devops-engineer', 'R', 80.00, 0.300 UNION ALL
    SELECT 'cloud-devops-engineer', 'I', 75.00, 0.250 UNION ALL
    SELECT 'cloud-devops-engineer', 'A', 30.00, 0.050 UNION ALL
    SELECT 'cloud-devops-engineer', 'S', 40.00, 0.075 UNION ALL
    SELECT 'cloud-devops-engineer', 'E', 45.00, 0.075 UNION ALL
    SELECT 'cloud-devops-engineer', 'C', 80.00, 0.250 UNION ALL
    -- Civil Engineer (RIC)
    SELECT 'civil-engineer', 'R', 90.00, 0.350 UNION ALL
    SELECT 'civil-engineer', 'I', 80.00, 0.250 UNION ALL
    SELECT 'civil-engineer', 'A', 45.00, 0.075 UNION ALL
    SELECT 'civil-engineer', 'S', 45.00, 0.075 UNION ALL
    SELECT 'civil-engineer', 'E', 55.00, 0.100 UNION ALL
    SELECT 'civil-engineer', 'C', 70.00, 0.150 UNION ALL
    -- Mechanical Engineer (RIC)
    SELECT 'mechanical-engineer', 'R', 92.00, 0.375 UNION ALL
    SELECT 'mechanical-engineer', 'I', 82.00, 0.275 UNION ALL
    SELECT 'mechanical-engineer', 'A', 45.00, 0.075 UNION ALL
    SELECT 'mechanical-engineer', 'S', 40.00, 0.050 UNION ALL
    SELECT 'mechanical-engineer', 'E', 50.00, 0.075 UNION ALL
    SELECT 'mechanical-engineer', 'C', 68.00, 0.150 UNION ALL
    -- Technical Project Manager (ECS)
    SELECT 'technical-project-manager', 'R', 45.00, 0.075 UNION ALL
    SELECT 'technical-project-manager', 'I', 65.00, 0.150 UNION ALL
    SELECT 'technical-project-manager', 'A', 40.00, 0.050 UNION ALL
    SELECT 'technical-project-manager', 'S', 75.00, 0.200 UNION ALL
    SELECT 'technical-project-manager', 'E', 90.00, 0.325 UNION ALL
    SELECT 'technical-project-manager', 'C', 78.00, 0.200 UNION ALL
    -- Product Manager (EIS)
    SELECT 'product-manager', 'R', 35.00, 0.050 UNION ALL
    SELECT 'product-manager', 'I', 80.00, 0.250 UNION ALL
    SELECT 'product-manager', 'A', 60.00, 0.125 UNION ALL
    SELECT 'product-manager', 'S', 75.00, 0.200 UNION ALL
    SELECT 'product-manager', 'E', 90.00, 0.300 UNION ALL
    SELECT 'product-manager', 'C', 55.00, 0.075 UNION ALL
    -- Financial Analyst (CIE)
    SELECT 'financial-analyst', 'R', 35.00, 0.050 UNION ALL
    SELECT 'financial-analyst', 'I', 80.00, 0.250 UNION ALL
    SELECT 'financial-analyst', 'A', 30.00, 0.050 UNION ALL
    SELECT 'financial-analyst', 'S', 45.00, 0.075 UNION ALL
    SELECT 'financial-analyst', 'E', 70.00, 0.200 UNION ALL
    SELECT 'financial-analyst', 'C', 92.00, 0.375 UNION ALL
    -- Digital Marketing Specialist (EAS)
    SELECT 'digital-marketing-specialist', 'R', 30.00, 0.050 UNION ALL
    SELECT 'digital-marketing-specialist', 'I', 60.00, 0.150 UNION ALL
    SELECT 'digital-marketing-specialist', 'A', 80.00, 0.275 UNION ALL
    SELECT 'digital-marketing-specialist', 'S', 70.00, 0.175 UNION ALL
    SELECT 'digital-marketing-specialist', 'E', 85.00, 0.275 UNION ALL
    SELECT 'digital-marketing-specialist', 'C', 55.00, 0.075 UNION ALL
    -- Graphic Designer (AER)
    SELECT 'graphic-designer', 'R', 55.00, 0.125 UNION ALL
    SELECT 'graphic-designer', 'I', 45.00, 0.075 UNION ALL
    SELECT 'graphic-designer', 'A', 95.00, 0.450 UNION ALL
    SELECT 'graphic-designer', 'S', 55.00, 0.100 UNION ALL
    SELECT 'graphic-designer', 'E', 60.00, 0.150 UNION ALL
    SELECT 'graphic-designer', 'C', 45.00, 0.100 UNION ALL
    -- UI/UX Designer (AIS)
    SELECT 'ui-ux-designer', 'R', 45.00, 0.075 UNION ALL
    SELECT 'ui-ux-designer', 'I', 75.00, 0.225 UNION ALL
    SELECT 'ui-ux-designer', 'A', 92.00, 0.350 UNION ALL
    SELECT 'ui-ux-designer', 'S', 75.00, 0.200 UNION ALL
    SELECT 'ui-ux-designer', 'E', 55.00, 0.075 UNION ALL
    SELECT 'ui-ux-designer', 'C', 50.00, 0.075 UNION ALL
    -- Health Informatics Coordinator (SIC)
    SELECT 'health-informatics-coordinator', 'R', 40.00, 0.075 UNION ALL
    SELECT 'health-informatics-coordinator', 'I', 78.00, 0.250 UNION ALL
    SELECT 'health-informatics-coordinator', 'A', 35.00, 0.050 UNION ALL
    SELECT 'health-informatics-coordinator', 'S', 85.00, 0.300 UNION ALL
    SELECT 'health-informatics-coordinator', 'E', 50.00, 0.075 UNION ALL
    SELECT 'health-informatics-coordinator', 'C', 80.00, 0.250 UNION ALL
    -- School & Academic Teacher (SAE)
    SELECT 'school-academic-teacher', 'R', 40.00, 0.075 UNION ALL
    SELECT 'school-academic-teacher', 'I', 60.00, 0.150 UNION ALL
    SELECT 'school-academic-teacher', 'A', 70.00, 0.200 UNION ALL
    SELECT 'school-academic-teacher', 'S', 95.00, 0.375 UNION ALL
    SELECT 'school-academic-teacher', 'E', 65.00, 0.125 UNION ALL
    SELECT 'school-academic-teacher', 'C', 55.00, 0.075 UNION ALL
    -- Instructional Designer (SAI)
    SELECT 'instructional-designer', 'R', 40.00, 0.075 UNION ALL
    SELECT 'instructional-designer', 'I', 75.00, 0.225 UNION ALL
    SELECT 'instructional-designer', 'A', 82.00, 0.275 UNION ALL
    SELECT 'instructional-designer', 'S', 88.00, 0.300 UNION ALL
    SELECT 'instructional-designer', 'E', 50.00, 0.050 UNION ALL
    SELECT 'instructional-designer', 'C', 60.00, 0.075 UNION ALL
    -- Sustainability & Climate Analyst (ISC)
    SELECT 'sustainability-climate-analyst', 'R', 55.00, 0.125 UNION ALL
    SELECT 'sustainability-climate-analyst', 'I', 85.00, 0.300 UNION ALL
    SELECT 'sustainability-climate-analyst', 'A', 40.00, 0.050 UNION ALL
    SELECT 'sustainability-climate-analyst', 'S', 75.00, 0.225 UNION ALL
    SELECT 'sustainability-climate-analyst', 'E', 55.00, 0.100 UNION ALL
    SELECT 'sustainability-climate-analyst', 'C', 75.00, 0.200 UNION ALL
    -- AI Ethics & Responsible Tech Specialist (IES)
    SELECT 'ai-ethics-governance-specialist', 'R', 35.00, 0.050 UNION ALL
    SELECT 'ai-ethics-governance-specialist', 'I', 85.00, 0.300 UNION ALL
    SELECT 'ai-ethics-governance-specialist', 'A', 50.00, 0.075 UNION ALL
    SELECT 'ai-ethics-governance-specialist', 'S', 80.00, 0.250 UNION ALL
    SELECT 'ai-ethics-governance-specialist', 'E', 75.00, 0.200 UNION ALL
    SELECT 'ai-ethics-governance-specialist', 'C', 65.00, 0.125
) rim ON cr.slug = rim.slug;

-- 5. Role-Skill Requirements (with proficiency 1-4, priority, weight, and prerequisite_order)
INSERT INTO role_skill_requirements (
    role_id, skill_id, required_proficiency, requirement_priority,
    importance_weight, prerequisite_order, rationale
)
SELECT cr.id, sk.id, req.required_proficiency, req.requirement_priority,
       req.importance_weight, req.prerequisite_order, req.rationale
FROM career_roles cr
JOIN (
    -- Software Developer
    SELECT 'software-developer' AS role_slug, 'analytical-problem-solving' AS skill_slug, 3 AS required_proficiency, 'ESSENTIAL' AS requirement_priority, 9.00 AS importance_weight, 1 AS prerequisite_order, 'Core decomposition of business logic and bugs.' AS rationale UNION ALL
    SELECT 'software-developer', 'git-version-control', 2, 'ESSENTIAL', 8.00, 1, 'Standard team source control and code review workflow.' UNION ALL
    SELECT 'software-developer', 'java', 3, 'CORE', 8.50, 2, 'Primary backend language for strongly-typed application services.' UNION ALL
    SELECT 'software-developer', 'python', 2, 'SUPPORTING', 6.00, 2, 'Helpful scripting and automation versatility.' UNION ALL
    SELECT 'software-developer', 'data-structures-algorithms', 3, 'ESSENTIAL', 8.50, 2, 'Foundational efficiency and algorithmic reasoning.' UNION ALL
    SELECT 'software-developer', 'sql-relational', 3, 'ESSENTIAL', 8.50, 3, 'Designing normalized queries and schema integrity.' UNION ALL
    SELECT 'software-developer', 'rest-api-design', 3, 'ESSENTIAL', 9.00, 4, 'Building secure, contract-driven HTTP endpoints.' UNION ALL
    SELECT 'software-developer', 'software-testing-qa', 3, 'CORE', 8.00, 4, 'Writing unit and integration tests before shipping changes.' UNION ALL
    SELECT 'software-developer', 'javascript', 2, 'SUPPORTING', 6.50, 3, 'Working smoothly across full-stack frontend boundaries.' UNION ALL

    -- Data Analyst
    SELECT 'data-analyst', 'spreadsheet-modeling', 3, 'ESSENTIAL', 8.50, 1, 'Rapid exploration, pivot auditing, and stakeholder modeling.' UNION ALL
    SELECT 'data-analyst', 'sql-relational', 3, 'ESSENTIAL', 9.50, 1, 'Extracting and aggregating operational datasets.' UNION ALL
    SELECT 'data-analyst', 'statistics-probability', 3, 'ESSENTIAL', 8.50, 2, 'Validating distributions, variance, and test significance.' UNION ALL
    SELECT 'data-analyst', 'data-cleaning-wrangling', 3, 'ESSENTIAL', 9.00, 2, 'Resolving missing records, duplicates, and schema drift.' UNION ALL
    SELECT 'data-analyst', 'python', 2, 'CORE', 7.50, 3, 'Repeatable notebook analysis and tabular transformations.' UNION ALL
    SELECT 'data-analyst', 'data-visualization', 3, 'ESSENTIAL', 8.50, 4, 'Communicating clear trends and decision trade-offs.' UNION ALL
    SELECT 'data-analyst', 'stakeholder-communication', 3, 'CORE', 7.50, 4, 'Translating analytical findings into clear recommendations.' UNION ALL

    -- AI / Machine Learning Engineer
    SELECT 'ai-ml-engineer', 'python', 4, 'ESSENTIAL', 9.50, 1, 'Core language across ML training, evaluation, and pipelines.' UNION ALL
    SELECT 'ai-ml-engineer', 'engineering-math-modeling', 3, 'ESSENTIAL', 8.50, 1, 'Linear algebra, gradients, and optimization fundamentals.' UNION ALL
    SELECT 'ai-ml-engineer', 'statistics-probability', 3, 'ESSENTIAL', 8.50, 2, 'Probabilistic reasoning, validation splits, and calibration.' UNION ALL
    SELECT 'ai-ml-engineer', 'data-cleaning-wrangling', 3, 'CORE', 8.00, 2, 'Curating clean training and evaluation datasets.' UNION ALL
    SELECT 'ai-ml-engineer', 'machine-learning-foundations', 4, 'ESSENTIAL', 9.50, 3, 'Model selection, overfitting control, and metric rigor.' UNION ALL
    SELECT 'ai-ml-engineer', 'deep-learning-neural-nets', 3, 'CORE', 8.00, 4, 'Designing and fine-tuning neural architectures.' UNION ALL
    SELECT 'ai-ml-engineer', 'applied-ai-prompt-eval', 3, 'CORE', 8.00, 4, 'Structured validation, guardrails, and deterministic fallbacks.' UNION ALL
    SELECT 'ai-ml-engineer', 'rest-api-design', 2, 'SUPPORTING', 6.50, 5, 'Exposing validated model inference cleanly to applications.' UNION ALL

    -- Cloud & DevOps Engineer
    SELECT 'cloud-devops-engineer', 'git-version-control', 3, 'ESSENTIAL', 8.50, 1, 'GitOps workflows and release tagging.' UNION ALL
    SELECT 'cloud-devops-engineer', 'cloud-ci-cd-basics', 3, 'ESSENTIAL', 9.50, 2, 'Automating build, test, and deployment pipelines.' UNION ALL
    SELECT 'cloud-devops-engineer', 'python', 2, 'CORE', 7.00, 2, 'Operational automation and reliability scripting.' UNION ALL
    SELECT 'cloud-devops-engineer', 'software-testing-qa', 2, 'CORE', 7.50, 3, 'Automated verification gates and smoke checks.' UNION ALL
    SELECT 'cloud-devops-engineer', 'sql-relational', 2, 'SUPPORTING', 6.00, 3, 'Supporting managed database migrations and backups.' UNION ALL

    -- Civil Engineer
    SELECT 'civil-engineer', 'engineering-math-modeling', 3, 'ESSENTIAL', 9.00, 1, 'Quantitative mechanics and engineering calculations.' UNION ALL
    SELECT 'civil-engineer', 'cad-technical-drawing', 3, 'ESSENTIAL', 9.00, 2, 'Producing accurate construction drawings and plans.' UNION ALL
    SELECT 'civil-engineer', 'structural-analysis-design', 4, 'ESSENTIAL', 9.50, 3, 'Evaluating loads, stresses, and structural safety margins.' UNION ALL
    SELECT 'civil-engineer', 'engineering-qa-safety', 3, 'ESSENTIAL', 8.50, 3, 'Site compliance, inspections, and building code safety.' UNION ALL
    SELECT 'civil-engineer', 'project-planning-delivery', 2, 'CORE', 7.50, 4, 'Coordinating project schedules, contractors, and materials.' UNION ALL
    SELECT 'civil-engineer', 'analytical-problem-solving', 3, 'CORE', 8.00, 1, 'Diagnosing physical design and site execution constraints.' UNION ALL

    -- Mechanical Engineer
    SELECT 'mechanical-engineer', 'engineering-math-modeling', 4, 'ESSENTIAL', 9.50, 1, 'Calculus, vectors, and physical system modeling.' UNION ALL
    SELECT 'mechanical-engineer', 'cad-technical-drawing', 3, 'ESSENTIAL', 9.00, 2, '3D part assemblies, tolerances, and engineering drawings.' UNION ALL
    SELECT 'mechanical-engineer', 'mechanical-thermo-systems', 4, 'ESSENTIAL', 9.50, 3, 'Thermodynamics, kinematics, and mechanical component design.' UNION ALL
    SELECT 'mechanical-engineer', 'engineering-qa-safety', 3, 'CORE', 8.00, 3, 'Testing tolerances, reliability, and safety compliance.' UNION ALL
    SELECT 'mechanical-engineer', 'python', 2, 'SUPPORTING', 6.50, 4, 'Simulation scripting and sensor/test data processing.' UNION ALL
    SELECT 'mechanical-engineer', 'analytical-problem-solving', 3, 'CORE', 8.00, 1, 'Structured root-cause engineering analysis.' UNION ALL

    -- Technical Project Manager
    SELECT 'technical-project-manager', 'project-planning-delivery', 4, 'ESSENTIAL', 9.50, 1, 'Milestone sequencing, capacity planning, and risk control.' UNION ALL
    SELECT 'technical-project-manager', 'stakeholder-communication', 4, 'ESSENTIAL', 9.00, 1, 'Aligning engineering, product, and leadership expectations.' UNION ALL
    SELECT 'technical-project-manager', 'analytical-problem-solving', 3, 'CORE', 8.00, 2, 'Resolving scope bottlenecks and dependency risks.' UNION ALL
    SELECT 'technical-project-manager', 'software-testing-qa', 2, 'SUPPORTING', 6.50, 2, 'Enforcing release readiness and quality acceptance gates.' UNION ALL
    SELECT 'technical-project-manager', 'rest-api-design', 2, 'SUPPORTING', 6.00, 3, 'Understanding technical architecture dependencies.' UNION ALL

    -- Product Manager
    SELECT 'product-manager', 'product-strategy-roadmapping', 3, 'ESSENTIAL', 9.50, 1, 'Prioritizing impactful user problems and roadmap scope.' UNION ALL
    SELECT 'product-manager', 'ux-research-usability', 3, 'CORE', 8.00, 2, 'Validating user needs through structured interviews and feedback.' UNION ALL
    SELECT 'product-manager', 'stakeholder-communication', 4, 'ESSENTIAL', 9.00, 1, 'Aligning design, engineering, and business trade-offs.' UNION ALL
    SELECT 'product-manager', 'data-visualization', 2, 'SUPPORTING', 6.50, 3, 'Interpreting adoption metrics and funnel experiments.' UNION ALL

    -- Financial Analyst
    SELECT 'financial-analyst', 'financial-statement-analysis', 4, 'ESSENTIAL', 9.50, 1, 'Reading balance sheets, P&L statements, and cash flow drivers.' UNION ALL
    SELECT 'financial-analyst', 'spreadsheet-modeling', 4, 'ESSENTIAL', 9.50, 1, 'Building auditable financial projections and sensitivity tables.' UNION ALL
    SELECT 'financial-analyst', 'valuation-budgeting', 3, 'ESSENTIAL', 9.00, 2, 'Forecasting, variance control, and investment evaluation.' UNION ALL
    SELECT 'financial-analyst', 'statistics-probability', 2, 'CORE', 7.00, 2, 'Risk modeling and quantitative variance interpretation.' UNION ALL
    SELECT 'financial-analyst', 'sql-relational', 2, 'SUPPORTING', 6.00, 3, 'Querying financial warehouse tables directly.' UNION ALL
    SELECT 'financial-analyst', 'stakeholder-communication', 3, 'CORE', 7.50, 3, 'Summarizing financial risks clearly for leadership.' UNION ALL

    -- Digital Marketing Specialist
    SELECT 'digital-marketing-specialist', 'digital-marketing-channels', 3, 'ESSENTIAL', 9.50, 1, 'Managing search, social, email, and paid acquisition mixes.' UNION ALL
    SELECT 'digital-marketing-specialist', 'seo-content-strategy', 3, 'ESSENTIAL', 8.50, 2, 'Aligning editorial content with audience search intent.' UNION ALL
    SELECT 'digital-marketing-specialist', 'marketing-analytics', 3, 'ESSENTIAL', 9.00, 3, 'Evaluating funnel conversion rates and campaign ROI.' UNION ALL
    SELECT 'digital-marketing-specialist', 'data-visualization', 2, 'SUPPORTING', 6.50, 3, 'Reporting campaign trends cleanly to stakeholders.' UNION ALL
    SELECT 'digital-marketing-specialist', 'stakeholder-communication', 3, 'CORE', 7.50, 2, 'Coordinating messaging across product and brand teams.' UNION ALL

    -- Graphic Designer
    SELECT 'graphic-designer', 'graphic-layout-branding', 4, 'ESSENTIAL', 9.50, 1, 'Typography, grid discipline, color balance, and brand systems.' UNION ALL
    SELECT 'graphic-designer', 'wireframing-prototyping', 2, 'CORE', 7.50, 2, 'Translating static layouts into structured digital assets.' UNION ALL
    SELECT 'graphic-designer', 'accessibility-wcag', 2, 'CORE', 7.00, 2, 'Applying legible contrast and visual hierarchy for all readers.' UNION ALL
    SELECT 'graphic-designer', 'stakeholder-communication', 3, 'CORE', 7.50, 3, 'Articulating design rationale and incorporating critique.' UNION ALL

    -- UI/UX Designer
    SELECT 'ui-ux-designer', 'ux-research-usability', 3, 'ESSENTIAL', 9.00, 1, 'Conducting user interviews, task flows, and usability tests.' UNION ALL
    SELECT 'ui-ux-designer', 'wireframing-prototyping', 4, 'ESSENTIAL', 9.50, 2, 'Building user journeys and interactive Figma prototypes.' UNION ALL
    SELECT 'ui-ux-designer', 'ui-design-systems', 3, 'ESSENTIAL', 9.00, 2, 'Designing consistent UI tokens, states, and reusable components.' UNION ALL
    SELECT 'ui-ux-designer', 'accessibility-wcag', 3, 'ESSENTIAL', 8.50, 3, 'Ensuring WCAG AA contrast, keyboard navigation, and clarity.' UNION ALL
    SELECT 'ui-ux-designer', 'graphic-layout-branding', 3, 'CORE', 7.50, 1, 'Applying visual hierarchy and typography in product screens.' UNION ALL
    SELECT 'ui-ux-designer', 'html-css', 2, 'SUPPORTING', 6.00, 4, 'Collaborating smoothly with frontend developers on responsive layout constraints.' UNION ALL

    -- Health Informatics & Public Health Coordinator
    SELECT 'health-informatics-coordinator', 'public-health-informatics', 3, 'ESSENTIAL', 9.50, 1, 'Understanding health indicators, care workflows, and privacy duties.' UNION ALL
    SELECT 'health-informatics-coordinator', 'spreadsheet-modeling', 3, 'ESSENTIAL', 8.50, 1, 'Organizing clinic/program datasets accurately.' UNION ALL
    SELECT 'health-informatics-coordinator', 'sql-relational', 2, 'CORE', 7.50, 2, 'Querying structured program databases safely.' UNION ALL
    SELECT 'health-informatics-coordinator', 'data-visualization', 2, 'CORE', 7.50, 3, 'Presenting epidemiological trends clearly.' UNION ALL
    SELECT 'health-informatics-coordinator', 'stakeholder-communication', 3, 'CORE', 8.00, 2, 'Coordinating across clinical and public health teams.' UNION ALL

    -- School & Academic Teacher
    SELECT 'school-academic-teacher', 'pedagogy-facilitation', 4, 'ESSENTIAL', 9.50, 1, 'Explaining concepts accessibly and guiding classroom engagement.' UNION ALL
    SELECT 'school-academic-teacher', 'curriculum-instructional-design', 3, 'ESSENTIAL', 9.00, 2, 'Sequencing lesson plans around clear learning outcomes.' UNION ALL
    SELECT 'school-academic-teacher', 'learning-assessment-design', 3, 'ESSENTIAL', 8.50, 2, 'Evaluating student mastery with rubrics and formative feedback.' UNION ALL
    SELECT 'school-academic-teacher', 'stakeholder-communication', 3, 'CORE', 8.00, 1, 'Communicating clearly with students, peers, and families.' UNION ALL

    -- Instructional Designer
    SELECT 'instructional-designer', 'curriculum-instructional-design', 4, 'ESSENTIAL', 9.50, 1, 'Structuring modular courses, objectives, and learner pathways.' UNION ALL
    SELECT 'instructional-designer', 'learning-assessment-design', 3, 'ESSENTIAL', 8.50, 2, 'Building authentic practice exercises and competency rubrics.' UNION ALL
    SELECT 'instructional-designer', 'pedagogy-facilitation', 3, 'CORE', 8.00, 1, 'Scaffolding cognitive load for diverse adult or student learners.' UNION ALL
    SELECT 'instructional-designer', 'wireframing-prototyping', 3, 'CORE', 7.50, 3, 'Storyboarding interactive digital modules and learning flows.' UNION ALL
    SELECT 'instructional-designer', 'accessibility-wcag', 3, 'CORE', 8.00, 3, 'Creating inclusive, caption-ready, accessible course experiences.' UNION ALL
    SELECT 'instructional-designer', 'stakeholder-communication', 3, 'CORE', 7.50, 2, 'Interviewing subject-matter experts to translate expertise into lessons.' UNION ALL

    -- Sustainability & Climate Analyst
    SELECT 'sustainability-climate-analyst', 'sustainability-esg-analysis', 3, 'ESSENTIAL', 9.50, 1, 'Applying emissions accounting and climate transition frameworks.' UNION ALL
    SELECT 'sustainability-climate-analyst', 'spreadsheet-modeling', 3, 'ESSENTIAL', 8.50, 1, 'Compiling activity metrics and operational footprint tables.' UNION ALL
    SELECT 'sustainability-climate-analyst', 'data-cleaning-wrangling', 2, 'CORE', 7.50, 2, 'Reconciling multi-site sustainability records.' UNION ALL
    SELECT 'sustainability-climate-analyst', 'data-visualization', 3, 'CORE', 8.00, 3, 'Reporting progress transparently to stakeholders.' UNION ALL
    SELECT 'sustainability-climate-analyst', 'stakeholder-communication', 3, 'CORE', 8.00, 2, 'Aligning facilities, operations, and policy stakeholders.' UNION ALL

    -- AI Ethics & Responsible Tech Specialist
    SELECT 'ai-ethics-governance-specialist', 'ai-governance-ethics', 4, 'ESSENTIAL', 9.50, 1, 'Assessing fairness, transparency, privacy, and accountability risks.' UNION ALL
    SELECT 'ai-ethics-governance-specialist', 'applied-ai-prompt-eval', 3, 'CORE', 8.50, 2, 'Evaluating failure modes and human-oversight safeguards.' UNION ALL
    SELECT 'ai-ethics-governance-specialist', 'stakeholder-communication', 3, 'CORE', 8.50, 2, 'Translating technical risks into clear governance policies.' UNION ALL
    SELECT 'ai-ethics-governance-specialist', 'analytical-problem-solving', 3, 'CORE', 8.00, 1, 'Tracing systemic socio-technical impacts rigorously.'
) req ON cr.slug = req.role_slug
JOIN skills sk ON sk.slug = req.skill_slug;

-- 6. Curated Representative Career Transition Paths (including all 6 prioritized transitions)
INSERT INTO career_transition_paths (
    source_role_id, target_role_id, transition_type,
    feasibility_note, typical_prep_hours, is_featured
)
SELECT src.id, tgt.id, p.transition_type, p.feasibility_note, p.typical_prep_hours, p.is_featured
FROM career_roles src
JOIN (
    SELECT 'civil-engineer' AS src_slug, 'software-developer' AS tgt_slug, 'CAREER_SWITCH' AS transition_type,
           'Strong bridge via analytical problem solving and systems thinking; primary focus is adding programming (Java/Python), SQL, Git, and tested API delivery.' AS feasibility_note,
           420 AS typical_prep_hours, 1 AS is_featured
    UNION ALL SELECT 'software-developer', 'data-analyst', 'ADJACENT_PIVOT',
           'Existing SQL, scripting, and analytical debugging provide strong leverage; focus on applied statistics, data cleaning, spreadsheet modeling, and insight storytelling.',
           180, 1
    UNION ALL SELECT 'data-analyst', 'software-developer', 'ADJACENT_PIVOT',
           'Existing SQL and Python foundations accelerate transition; focus on object-oriented design, data structures, Git workflows, REST API architecture, and automated testing.',
           280, 1
    UNION ALL SELECT 'mechanical-engineer', 'ai-ml-engineer', 'CAREER_SWITCH',
           'Quantitative engineering math and physical modeling transfer strongly to ML optimization; focus on Python engineering, probability, ML fundamentals, and model evaluation.',
           380, 1
    UNION ALL SELECT 'school-academic-teacher', 'instructional-designer', 'CAREER_SWITCH',
           'Direct pedagogical and assessment strengths transfer seamlessly; primary gap is digital course storyboarding, prototyping tools, and WCAG accessibility compliance.',
           160, 1
    UNION ALL SELECT 'graphic-designer', 'ui-ux-designer', 'ADJACENT_PIVOT',
           'Visual hierarchy, typography, and layout expertise transfer strongly; focus on user research, interactive wireframing, component systems, and WCAG accessibility.',
           200, 1
    UNION ALL SELECT 'data-analyst', 'ai-ml-engineer', 'ADVANCEMENT',
           'Natural progression building on SQL, statistics, and Python; deepens into software engineering rigor, ML algorithms, neural networks, and AI evaluation.',
           320, 1
    UNION ALL SELECT 'software-developer', 'technical-project-manager', 'ADVANCEMENT',
           'Builds directly on SDLC and engineering delivery experience; develops milestone planning, risk governance, and cross-functional stakeholder facilitation.',
           160, 1
    UNION ALL SELECT 'civil-engineer', 'technical-project-manager', 'ADJACENT_PIVOT',
           'Site scheduling, safety compliance, and contractor coordination translate effectively into technical project delivery.',
           180, 0
    UNION ALL SELECT 'financial-analyst', 'data-analyst', 'ADJACENT_PIVOT',
           'Quantitative spreadsheet rigor and variance analysis pair naturally with SQL, Python, and visual data storytelling.',
           190, 0
) p ON src.slug = p.src_slug
JOIN career_roles tgt ON tgt.slug = p.tgt_slug;

-- 7. Transferable Skill Mappings (explicit deterministic bridge rules for M06)
INSERT INTO transferable_skill_mappings (
    source_skill_id, target_skill_id, transfer_strength, transfer_factor, bridge_explanation
)
SELECT s_src.id, s_tgt.id, m.transfer_strength, m.transfer_factor, m.bridge_explanation
FROM skills s_src
JOIN (
    -- Civil / Mechanical Engineering -> Software / AI
    SELECT 'engineering-math-modeling' AS src_slug, 'analytical-problem-solving' AS tgt_slug, 'STRONG_TRANSFER' AS transfer_strength, 0.85 AS transfer_factor, 'Formulating physical equations and constraints translates directly into algorithmic problem decomposition.' AS bridge_explanation
    UNION ALL SELECT 'engineering-math-modeling', 'machine-learning-foundations', 'STRONG_TRANSFER', 0.75, 'Linear algebra and calculus backgrounds speed up learning optimization, loss functions, and feature transforms.'
    UNION ALL SELECT 'engineering-math-modeling', 'statistics-probability', 'STRONG_TRANSFER', 0.75, 'Quantitative modeling fluency accelerates understanding probability distributions and error metrics.'
    UNION ALL SELECT 'cad-technical-drawing', 'wireframing-prototyping', 'PARTIAL_TRANSFER', 0.55, 'Precision spatial layout, component specifications, and constraints map usefully into structured wireframing.'
    UNION ALL SELECT 'engineering-qa-safety', 'software-testing-qa', 'PARTIAL_TRANSFER', 0.65, 'Systematic verification checklists, tolerance thinking, and root-cause analysis map cleanly to software QA.'
    UNION ALL SELECT 'mechanical-thermo-systems', 'analytical-problem-solving', 'STRONG_TRANSFER', 0.80, 'Analyzing coupled multi-variable systems builds strong intuition for debugging complex software/ML behavior.'

    -- Software <-> Data Analytics
    UNION ALL SELECT 'java', 'python', 'STRONG_TRANSFER', 0.75, 'Strong typed programming, control flow, and OOP concepts accelerate learning Python syntax and tooling.'
    UNION ALL SELECT 'python', 'java', 'STRONG_TRANSFER', 0.70, 'Core programming logic and problem solving transfer well while adding static typing and JVM ecosystems.'
    UNION ALL SELECT 'sql-relational', 'data-cleaning-wrangling', 'STRONG_TRANSFER', 0.75, 'Relational joins, filtering, and integrity checks form the backbone of structured data wrangling.'
    UNION ALL SELECT 'data-structures-algorithms', 'python', 'PARTIAL_TRANSFER', 0.65, 'Complexity awareness and algorithmic thinking elevate Python scripting into maintainable pipelines.'
    UNION ALL SELECT 'software-testing-qa', 'data-cleaning-wrangling', 'PARTIAL_TRANSFER', 0.60, 'Edge-case validation habits help catch missing values, schema drift, and silent calculation errors.'

    -- Teaching -> Instructional Design
    UNION ALL SELECT 'pedagogy-facilitation', 'stakeholder-communication', 'STRONG_TRANSFER', 0.80, 'Adapting explanations for diverse audiences transfers directly to working with SMEs and stakeholders.'
    UNION ALL SELECT 'curriculum-instructional-design', 'product-strategy-roadmapping', 'PARTIAL_TRANSFER', 0.55, 'Sequencing prerequisite learning outcomes resembles milestone scoping and user journey planning.'

    -- Graphic Design -> UI/UX Design
    UNION ALL SELECT 'graphic-layout-branding', 'ui-design-systems', 'STRONG_TRANSFER', 0.85, 'Typography, spacing grids, and color hierarchy translate directly into reusable digital UI component systems.'
    UNION ALL SELECT 'graphic-layout-branding', 'wireframing-prototyping', 'PARTIAL_TRANSFER', 0.65, 'Visual composition fluency accelerates digital layout prototyping once user-flow heuristics are added.'

    -- Finance / Sustainability -> Data Analytics
    UNION ALL SELECT 'spreadsheet-modeling', 'data-cleaning-wrangling', 'STRONG_TRANSFER', 0.75, 'Audit-ready formula logic and data reconciliation habits carry cleanly into programmatic data preparation.'
    UNION ALL SELECT 'financial-statement-analysis', 'data-visualization', 'PARTIAL_TRANSFER', 0.60, 'Translating numeric statements into executive summaries parallels building clear analytical visuals.'
    UNION ALL SELECT 'valuation-budgeting', 'statistics-probability', 'PARTIAL_TRANSFER', 0.60, 'Variance, discounting, and scenario sensitivity align with foundational quantitative risk analysis.'
) m ON s_src.slug = m.src_slug
JOIN skills s_tgt ON s_tgt.slug = m.tgt_slug;
