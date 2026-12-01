-- =============================================================================
-- NaviPath AI — Flyway Migration V8
-- Module: M08 (Verified Curated Learning Hub Catalog Seed)
-- Integrity Rule (DEC-008): Only directly verified official provider URLs and
--                           honest pricing categories; zero fabricated prices/fees.
-- =============================================================================

-- 1. Verified Learning Providers & Institute Programs
INSERT INTO learning_providers (
    slug, name, provider_type, official_website_url, country_or_region, verified_at, notes, is_active
) VALUES
('freecodecamp', 'freeCodeCamp', 'NONPROFIT_ACADEMY', 'https://www.freecodecamp.org/', 'Global', '2026-11-29', 'Open-source project-driven coding curriculum and free certifications.', 1),
('mdn-web-docs', 'MDN Web Docs (Mozilla)', 'OFFICIAL_DOCS', 'https://developer.mozilla.org/', 'Global', '2026-11-29', 'Canonical web standards documentation for HTML, CSS, JavaScript, and Web APIs.', 1),
('sqlbolt', 'SQLBolt', 'COMMUNITY_PLATFORM', 'https://sqlbolt.com/', 'Global', '2026-11-29', 'Browser-based interactive SQL lessons and query exercises.', 1),
('roadmap-sh', 'roadmap.sh', 'COMMUNITY_PLATFORM', 'https://roadmap.sh/', 'Global', '2026-11-29', 'Structured developer, data, and AI learning roadmaps.', 1),
('python-docs', 'Python Software Foundation', 'OFFICIAL_DOCS', 'https://docs.python.org/3/tutorial/', 'Global', '2026-11-29', 'Official Python language tutorial and standard library reference.', 1),
('spring-io', 'Spring (Official Guides)', 'OFFICIAL_DOCS', 'https://spring.io/guides', 'Global', '2026-11-29', 'Official hands-on Spring Boot and REST API guides.', 1),
('github-skills', 'GitHub Skills', 'OFFICIAL_DOCS', 'https://skills.github.com', 'Global', '2026-11-29', 'Interactive Git and GitHub workflow repositories.', 1),
('kaggle-learn', 'Kaggle Learn', 'MOOC_PLATFORM', 'https://www.kaggle.com/learn', 'Global', '2026-11-29', 'Free micro-courses covering Python, data manipulation, visualization, and ML.', 1),
('fast-ai', 'fast.ai', 'NONPROFIT_ACADEMY', 'https://course.fast.ai/', 'Global', '2026-11-29', 'Practical deep learning courseware open to learners with Python experience.', 1),
('coursera', 'Coursera', 'MOOC_PLATFORM', 'https://www.coursera.org/', 'Global', '2026-11-29', 'University and industry-partnered courses and professional certificates (audit/financial aid options vary by program).', 1),
('edx', 'edX', 'MOOC_PLATFORM', 'https://www.edx.org/', 'Global', '2026-11-29', 'University-partnered MOOCs across engineering, business, education, and design.', 1),
('mit-ocw', 'MIT OpenCourseWare', 'UNIVERSITY_OCW', 'https://ocw.mit.edu/', 'United States / Global', '2026-11-29', 'Open university lecture notes, problem sets, and exams published by MIT.', 1),
('nptel', 'NPTEL (IITs & IISc)', 'GOVERNMENT_INITIATIVE', 'https://nptel.ac.in/', 'India / Global', '2026-11-29', 'Free IIT/IISc engineering, computer science, and humanities lectures (optional proctored exam fee where applicable).', 1),
('swayam', 'SWAYAM (Ministry of Education)', 'GOVERNMENT_INITIATIVE', 'https://swayam.gov.in/', 'India', '2026-11-29', 'National digital learning platform covering engineering, pedagogy, management, and sciences.', 1),
('figma-learn', 'Figma Learn', 'OFFICIAL_DOCS', 'https://help.figma.com/hc/en-us/categories/360002051613-Learn-design', 'Global', '2026-11-29', 'Official Figma design, component system, and prototyping guides.', 1),
('hubspot-academy', 'HubSpot Academy', 'MOOC_PLATFORM', 'https://academy.hubspot.com', 'Global', '2026-11-29', 'Free marketing, content strategy, and analytics training programs.', 1),
('google-skillshop', 'Google Skillshop', 'MOOC_PLATFORM', 'https://skillshop.withgoogle.com', 'Global', '2026-11-29', 'Official Google digital marketing and analytics training.', 1),
('cfi', 'Corporate Finance Institute (CFI)', 'INSTITUTE_PROGRAM', 'https://corporatefinanceinstitute.com/resources/free-courses/', 'Global', '2026-11-29', 'Finance training institute offering free introductory accounting and finance courses.', 1),
('khan-academy', 'Khan Academy', 'NONPROFIT_ACADEMY', 'https://www.khanacademy.org/', 'Global', '2026-11-29', 'Free foundational mathematics, finance, and computer science lessons.', 1),
('openwho', 'WHO OpenWHO', 'INSTITUTE_PROGRAM', 'https://openwho.org', 'Global', '2026-11-29', 'World Health Organization free public health and emergency learning platform.', 1),
('un-cc-learn', 'UN CC:e-Learn', 'INSTITUTE_PROGRAM', 'https://unccelearn.org/', 'Global', '2026-11-29', 'United Nations self-paced climate change and sustainability courses.', 1),
('unesco-openlearning', 'UNESCO OpenLearning', 'INSTITUTE_PROGRAM', 'https://openlearning.unesco.org/', 'Global', '2026-11-29', 'UNESCO multilingual courses covering education, pedagogy, and global competencies.', 1);

-- 2. Verified Curated Learning Resources (20 multidisciplinary resources across all 9 sectors)
INSERT INTO learning_resources (
    provider_id, slug, title, resource_type, official_url, summary,
    difficulty_level, delivery_format, language, estimated_duration_hours,
    prerequisites_text, eligibility_details, has_certificate, pricing_category,
    verified_price, price_currency, pricing_notes, verification_date, source_provenance, is_active
)
SELECT lp.id, lr.slug, lr.title, lr.resource_type, lr.official_url, lr.summary,
       lr.difficulty_level, lr.delivery_format, 'English', lr.estimated_duration_hours,
       lr.prerequisites_text, lr.eligibility_details, lr.has_certificate, lr.pricing_category,
       NULL, NULL, lr.pricing_notes, '2026-11-29', lr.source_provenance, 1
FROM learning_providers lp
JOIN (
    -- Technology & Software Engineering
    SELECT 'python-docs' AS prov_slug, 'official-python-tutorial' AS slug,
           'The Official Python 3 Tutorial' AS title, 'DOCUMENTATION' AS resource_type,
           'https://docs.python.org/3/tutorial/' AS official_url,
           'Canonical Python 3 introduction covering data structures, modules, control flow, and standard library usage.' AS summary,
           'BEGINNER' AS difficulty_level, 'DOCUMENTATION' AS delivery_format, 18 AS estimated_duration_hours,
           'Basic computer literacy' AS prerequisites_text, 'Open to all learners' AS eligibility_details,
           0 AS has_certificate, 'FREE' AS pricing_category,
           'Completely free official documentation.' AS pricing_notes,
           'Verified official Python Software Foundation tutorial URL' AS source_provenance
    UNION ALL SELECT 'spring-io', 'spring-boot-official-guides',
           'Spring Boot & RESTful Web Service Official Guides', 'TUTORIAL',
           'https://spring.io/guides',
           'Hands-on task-focused guides for building Spring Boot APIs, relational data access, and application security.',
           'INTERMEDIATE', 'HANDS_ON_PROJECT', 24,
           'Foundational Java programming experience', 'Open to all learners',
           0, 'FREE', 'Free official Spring documentation and starter guides.',
           'Verified official Spring.io guides URL'
    UNION ALL SELECT 'github-skills', 'github-skills-interactive-workflows',
           'GitHub Skills: Git & Collaborative Workflows', 'PRACTICE_PLATFORM',
           'https://skills.github.com',
           'Interactive repository-based courses teaching commits, branching, pull requests, and workflow automation.',
           'BEGINNER', 'INTERACTIVE', 8,
           'Free GitHub account', 'Open to all learners',
           0, 'FREE', 'Free interactive exercises on GitHub.',
           'Verified official GitHub Skills URL'
    UNION ALL SELECT 'sqlbolt', 'sqlbolt-interactive-sql',
           'SQLBolt: Interactive SQL Lessons & Exercises', 'PRACTICE_PLATFORM',
           'https://sqlbolt.com/',
           'Concise browser-based lessons covering SELECT queries, joins, aggregations, and schema design basics.',
           'BEGINNER', 'INTERACTIVE', 10,
           'None required', 'Open to all learners',
           0, 'FREE', 'Free browser-based interactive lessons.',
           'Verified SQLBolt official platform URL'
    UNION ALL SELECT 'mdn-web-docs', 'mdn-web-development-docs',
           'MDN Web Docs: HTML, CSS & JavaScript Reference', 'DOCUMENTATION',
           'https://developer.mozilla.org/',
           'Authoritative reference and tutorials for semantic HTML5, responsive CSS, accessibility, and modern JavaScript.',
           'ALL_LEVELS', 'DOCUMENTATION', 30,
           'None required', 'Open to all learners',
           0, 'FREE', 'Free open web documentation maintained by Mozilla.',
           'Verified MDN official documentation URL'
    UNION ALL SELECT 'freecodecamp', 'freecodecamp-core-curriculums',
           'freeCodeCamp Project-Based Software & Data Curriculums', 'PROJECT_CURRICULUM',
           'https://www.freecodecamp.org/',
           'Hands-on coding curriculums with browser exercises and portfolio capstone projects across web, Python, and databases.',
           'BEGINNER', 'HANDS_ON_PROJECT', 120,
           'None required', 'Open to all learners',
           1, 'FREE', 'Free curriculum and free verified project-completion certifications.',
           'Verified freeCodeCamp official platform URL'
    UNION ALL SELECT 'roadmap-sh', 'roadmap-sh-career-tracks',
           'roadmap.sh Structured Tech Role Roadmaps', 'INTERACTIVE_GUIDE',
           'https://roadmap.sh/',
           'Community-curated visual skill roadmaps for backend, frontend, SQL, data, DevOps, and AI engineering tracks.',
           'ALL_LEVELS', 'SELF_PACED', 6,
           'None required', 'Open to all learners',
           0, 'FREE', 'Free open-source roadmaps.',
           'Verified roadmap.sh official URL'

    -- Data Analytics & AI
    UNION ALL SELECT 'kaggle-learn', 'kaggle-learn-python-ml',
           'Kaggle Learn: Python, Pandas, Data Visualization & Intro to ML', 'COURSE',
           'https://www.kaggle.com/learn',
           'Practical bite-sized notebook courses covering Python data wrangling, visualization, and machine learning foundations.',
           'BEGINNER', 'INTERACTIVE', 25,
           'Basic familiarity with algebra and logic', 'Open to all learners',
           1, 'FREE', 'Free notebook micro-courses and completion certificates.',
           'Verified Kaggle Learn official catalog URL'
    UNION ALL SELECT 'fast-ai', 'fastai-practical-deep-learning',
           'fast.ai: Practical Deep Learning for Coders', 'COURSE',
           'https://course.fast.ai/',
           'Code-first course teaching practical neural network training, model evaluation, and applied deep learning workflows.',
           'INTERMEDIATE', 'VIDEO_LECTURES', 45,
           'Working Python programming knowledge', 'Open to all learners',
           0, 'FREE', 'Completely free video lectures and notebooks.',
           'Verified fast.ai official course URL'
    UNION ALL SELECT 'coursera', 'coursera-google-data-analytics',
           'Google Data Analytics Professional Certificate (Coursera)', 'CERTIFICATION_PROGRAM',
           'https://www.coursera.org/professional-certificates/google-data-analytics',
           'Structured multi-course curriculum covering spreadsheets, SQL, data cleaning, R/analysis, and visual dashboards.',
           'BEGINNER', 'SELF_PACED', 180,
           'No prior analytics degree required', 'Audit/financial aid availability governed by Coursera policies',
           1, 'AUDIT_FREE_PAID_CERT', 'Course materials may be audited free or funded via financial aid; certificate subscription pricing varies on Coursera.',
           'Verified Coursera Google Data Analytics URL'
    UNION ALL SELECT 'coursera', 'coursera-ibm-ai-engineering',
           'IBM AI Engineering Professional Certificate (Coursera)', 'CERTIFICATION_PROGRAM',
           'https://www.coursera.org/professional-certificates/ai-engineer',
           'Applied machine learning and deep learning engineering program covering model evaluation and scalable deployment.',
           'INTERMEDIATE', 'SELF_PACED', 120,
           'Foundational Python and statistics familiarity', 'Open online enrollment on Coursera',
           1, 'AUDIT_FREE_PAID_CERT', 'Audit/financial aid and subscription certificate pricing vary on Coursera.',
           'Verified Coursera IBM AI Engineering URL'

    -- Core Engineering (Civil & Mechanical)
    UNION ALL SELECT 'mit-ocw', 'mit-ocw-engineering-catalog',
           'MIT OpenCourseWare: Core Engineering Courses', 'COURSE',
           'https://ocw.mit.edu/search/?f=Engineering',
           'University-level MIT engineering lecture notes, mechanics/thermodynamics modules, and analytical problem sets.',
           'INTERMEDIATE', 'SELF_PACED', 60,
           'High school physics and calculus depending on course', 'Open educational resource; no enrollment barriers',
           0, 'FREE', 'Free open courseware without certificate issuance.',
           'Verified MIT OpenCourseWare Engineering search URL'
    UNION ALL SELECT 'nptel', 'nptel-engineering-sciences',
           'NPTEL IIT/IISc Engineering & Computer Science Courses', 'DEGREE_OR_INSTITUTE_PROGRAM',
           'https://nptel.ac.in/',
           'Semester-length engineering, civil/mechanical fundamentals, and CS courses delivered by IIT and IISc faculty.',
           'ALL_LEVELS', 'COHORT_OR_SEMESTER', 48,
           'Varies by undergraduate or postgraduate course level', 'Open enrollment to all learners globally; optional proctored exam registration',
           1, 'AUDIT_FREE_PAID_CERT', 'Lectures and assignments are free; optional proctored certificate exam carries an exam fee.',
           'Verified NPTEL official portal URL'

    -- Design (Graphic & UI/UX)
    UNION ALL SELECT 'coursera', 'coursera-google-ux-design',
           'Google UX Design Professional Certificate (Coursera)', 'CERTIFICATION_PROGRAM',
           'https://www.coursera.org/professional-certificates/google-ux-design',
           'End-to-end UX research, wireframing, Figma prototyping, usability testing, and accessible portfolio design.',
           'BEGINNER', 'SELF_PACED', 160,
           'No prior UX experience required', 'Open online enrollment on Coursera',
           1, 'AUDIT_FREE_PAID_CERT', 'Audit/financial aid and subscription certificate pricing vary on Coursera.',
           'Verified Coursera Google UX Design URL'
    UNION ALL SELECT 'figma-learn', 'figma-learn-design-guides',
           'Figma Learn: Design Systems, Layouts & Interactive Prototyping', 'TUTORIAL',
           'https://help.figma.com/hc/en-us/categories/360002051613-Learn-design',
           'Official step-by-step design guides for component libraries, auto-layout, responsive frames, and interactive prototyping.',
           'BEGINNER', 'SELF_PACED', 14,
           'Free Figma starter account', 'Open to all learners',
           0, 'FREE', 'Free official Figma learning tutorials.',
           'Verified Figma Learn official category URL'

    -- Business & Management
    UNION ALL SELECT 'coursera', 'coursera-google-project-management',
           'Google Project Management Professional Certificate (Coursera)', 'CERTIFICATION_PROGRAM',
           'https://www.coursera.org/professional-certificates/google-project-management',
           'Covers project initiation, milestone planning, agile delivery, risk mitigation, and stakeholder communication.',
           'BEGINNER', 'SELF_PACED', 140,
           'No prior project management title required', 'Open online enrollment on Coursera',
           1, 'AUDIT_FREE_PAID_CERT', 'Audit/financial aid and subscription certificate pricing vary on Coursera.',
           'Verified Coursera Google Project Management URL'

    -- Finance
    UNION ALL SELECT 'cfi', 'cfi-free-finance-courses',
           'Corporate Finance Institute (CFI) Free Finance & Accounting Courses', 'DEGREE_OR_INSTITUTE_PROGRAM',
           'https://corporatefinanceinstitute.com/resources/free-courses/',
           'Introductory institute courses covering financial statement literacy, Excel/spreadsheet fundamentals, and accounting foundations.',
           'BEGINNER', 'SELF_PACED', 16,
           'Basic numeracy', 'Open registration on CFI portal',
           1, 'FREEMIUM', 'Selected introductory courses are free; full FMVA tracks are paid.',
           'Verified CFI free courses portal URL'
    UNION ALL SELECT 'khan-academy', 'khan-academy-core-finance',
           'Khan Academy: Core Finance & Capital Markets', 'COURSE',
           'https://www.khanacademy.org/economics-finance-domain/core-finance',
           'Accessible lessons on interest, valuation basics, balance sheets, accounting, and financial markets.',
           'BEGINNER', 'VIDEO_LECTURES', 20,
           'Basic arithmetic and percentages', 'Open to all learners',
           0, 'FREE', 'Completely free nonprofit learning library.',
           'Verified Khan Academy Core Finance URL'

    -- Marketing
    UNION ALL SELECT 'hubspot-academy', 'hubspot-academy-marketing',
           'HubSpot Academy: Content, Inbound & Digital Marketing', 'CERTIFICATION_PROGRAM',
           'https://academy.hubspot.com',
           'Practical marketing courses on digital channels, content strategy, SEO basics, and campaign measurement.',
           'BEGINNER', 'SELF_PACED', 15,
           'None required', 'Open registration on HubSpot Academy',
           1, 'FREE', 'Free online courses and certifications.',
           'Verified HubSpot Academy official URL'
    UNION ALL SELECT 'google-skillshop', 'google-skillshop-analytics-marketing',
           'Google Skillshop: Digital Marketing & Analytics Training', 'COURSE',
           'https://skillshop.withgoogle.com',
           'Official Google training on campaign measurement, search marketing fundamentals, and analytics workflows.',
           'BEGINNER', 'SELF_PACED', 14,
           'Google account', 'Open to all learners',
           1, 'FREE', 'Free official Google Skillshop training.',
           'Verified Google Skillshop official URL'

    -- Healthcare, Education & Emerging/Sustainable Careers
    UNION ALL SELECT 'openwho', 'openwho-public-health-courses',
           'WHO OpenWHO: Public Health & Health Systems Courses', 'COURSE',
           'https://openwho.org',
           'Free self-paced public health, epidemiology fundamentals, and health response modules from the World Health Organization.',
           'ALL_LEVELS', 'SELF_PACED', 12,
           'None for introductory tracks', 'Open global access',
           1, 'FREE', 'Free open access with record of achievement where available.',
           'Verified WHO OpenWHO official URL'
    UNION ALL SELECT 'unesco-openlearning', 'unesco-pedagogy-openlearning',
           'UNESCO OpenLearning: Education & Instructional Pedagogy', 'COURSE',
           'https://openlearning.unesco.org/',
           'Multilingual open courses supporting teacher capacity building, inclusive curriculum design, and digital pedagogy.',
           'ALL_LEVELS', 'SELF_PACED', 16,
           'None required', 'Open to educators and learners globally',
           1, 'FREE', 'Free UNESCO open learning platform.',
           'Verified UNESCO OpenLearning official URL'
    UNION ALL SELECT 'swayam', 'swayam-multidisciplinary-education',
           'SWAYAM: Multidisciplinary & Teacher Education Courses', 'DEGREE_OR_INSTITUTE_PROGRAM',
           'https://swayam.gov.in/',
           'Government-backed higher education and instructional pedagogy courses spanning sciences, engineering, and teaching methods.',
           'ALL_LEVELS', 'COHORT_OR_SEMESTER', 40,
           'Varies by course', 'Open online registration',
           1, 'AUDIT_FREE_PAID_CERT', 'Free course access; optional proctored certificate exams have official exam fees.',
           'Verified SWAYAM official portal URL'
    UNION ALL SELECT 'edx', 'edx-instructional-design-courses',
           'edX Open Courses in Instructional Design & Engineering', 'COURSE',
           'https://www.edx.org/',
           'University-partnered courses covering instructional design, learning science, software engineering, and sustainability.',
           'ALL_LEVELS', 'SELF_PACED', 35,
           'Varies by course', 'Audit access varies by course track',
           1, 'AUDIT_FREE_PAID_CERT', 'Most courses offer free audit access with optional paid verified certificates.',
           'Verified edX official platform URL'
    UNION ALL SELECT 'un-cc-learn', 'un-cc-elearn-climate-sustainability',
           'UN CC:e-Learn: Climate Change & Sustainability Courses', 'COURSE',
           'https://unccelearn.org/',
           'Self-paced UN learning modules on climate change science, green transitions, and sustainability policy.',
           'BEGINNER', 'SELF_PACED', 12,
           'None required', 'Open global access',
           1, 'FREE', 'Free United Nations e-learning with completion certificates.',
           'Verified UN CC:e-Learn official catalog URL'
) lr ON lp.slug = lr.prov_slug;

-- 3. Resource-to-Skill Mappings
INSERT INTO learning_resource_skills (resource_id, skill_id, target_proficiency_level, coverage_strength)
SELECT res.id, sk.id, m.target_prof, m.strength
FROM learning_resources res
JOIN (
    SELECT 'official-python-tutorial' AS res_slug, 'python' AS skill_slug, 2 AS target_prof, 'PRIMARY' AS strength UNION ALL
    SELECT 'spring-boot-official-guides', 'java', 3, 'SECONDARY' UNION ALL
    SELECT 'spring-boot-official-guides', 'rest-api-design', 3, 'PRIMARY' UNION ALL
    SELECT 'spring-boot-official-guides', 'sql-relational', 2, 'SECONDARY' UNION ALL
    SELECT 'github-skills-interactive-workflows', 'git-version-control', 3, 'PRIMARY' UNION ALL
    SELECT 'sqlbolt-interactive-sql', 'sql-relational', 2, 'PRIMARY' UNION ALL
    SELECT 'mdn-web-development-docs', 'html-css', 3, 'PRIMARY' UNION ALL
    SELECT 'mdn-web-development-docs', 'javascript', 3, 'PRIMARY' UNION ALL
    SELECT 'mdn-web-development-docs', 'accessibility-wcag', 3, 'SECONDARY' UNION ALL
    SELECT 'freecodecamp-core-curriculums', 'javascript', 3, 'PRIMARY' UNION ALL
    SELECT 'freecodecamp-core-curriculums', 'html-css', 3, 'PRIMARY' UNION ALL
    SELECT 'freecodecamp-core-curriculums', 'python', 2, 'SECONDARY' UNION ALL
    SELECT 'freecodecamp-core-curriculums', 'data-structures-algorithms', 2, 'SECONDARY' UNION ALL
    SELECT 'roadmap-sh-career-tracks', 'analytical-problem-solving', 2, 'SUPPLEMENTAL' UNION ALL
    SELECT 'roadmap-sh-career-tracks', 'cloud-ci-cd-basics', 2, 'PRIMARY' UNION ALL
    SELECT 'kaggle-learn-python-ml', 'python', 2, 'PRIMARY' UNION ALL
    SELECT 'kaggle-learn-python-ml', 'data-cleaning-wrangling', 3, 'PRIMARY' UNION ALL
    SELECT 'kaggle-learn-python-ml', 'data-visualization', 3, 'PRIMARY' UNION ALL
    SELECT 'kaggle-learn-python-ml', 'machine-learning-foundations', 2, 'PRIMARY' UNION ALL
    SELECT 'fastai-practical-deep-learning', 'deep-learning-neural-nets', 3, 'PRIMARY' UNION ALL
    SELECT 'fastai-practical-deep-learning', 'machine-learning-foundations', 3, 'SECONDARY' UNION ALL
    SELECT 'coursera-google-data-analytics', 'spreadsheet-modeling', 3, 'PRIMARY' UNION ALL
    SELECT 'coursera-google-data-analytics', 'sql-relational', 3, 'PRIMARY' UNION ALL
    SELECT 'coursera-google-data-analytics', 'data-cleaning-wrangling', 3, 'PRIMARY' UNION ALL
    SELECT 'coursera-google-data-analytics', 'data-visualization', 3, 'PRIMARY' UNION ALL
    SELECT 'coursera-ibm-ai-engineering', 'machine-learning-foundations', 3, 'PRIMARY' UNION ALL
    SELECT 'coursera-ibm-ai-engineering', 'deep-learning-neural-nets', 3, 'PRIMARY' UNION ALL
    SELECT 'coursera-ibm-ai-engineering', 'applied-ai-prompt-eval', 2, 'SECONDARY' UNION ALL
    SELECT 'mit-ocw-engineering-catalog', 'engineering-math-modeling', 3, 'PRIMARY' UNION ALL
    SELECT 'mit-ocw-engineering-catalog', 'mechanical-thermo-systems', 3, 'PRIMARY' UNION ALL
    SELECT 'mit-ocw-engineering-catalog', 'structural-analysis-design', 3, 'SECONDARY' UNION ALL
    SELECT 'nptel-engineering-sciences', 'structural-analysis-design', 3, 'PRIMARY' UNION ALL
    SELECT 'nptel-engineering-sciences', 'mechanical-thermo-systems', 3, 'PRIMARY' UNION ALL
    SELECT 'nptel-engineering-sciences', 'data-structures-algorithms', 3, 'PRIMARY' UNION ALL
    SELECT 'nptel-engineering-sciences', 'cad-technical-drawing', 2, 'SECONDARY' UNION ALL
    SELECT 'coursera-google-ux-design', 'ux-research-usability', 3, 'PRIMARY' UNION ALL
    SELECT 'coursera-google-ux-design', 'wireframing-prototyping', 3, 'PRIMARY' UNION ALL
    SELECT 'coursera-google-ux-design', 'accessibility-wcag', 3, 'SECONDARY' UNION ALL
    SELECT 'figma-learn-design-guides', 'wireframing-prototyping', 3, 'PRIMARY' UNION ALL
    SELECT 'figma-learn-design-guides', 'ui-design-systems', 3, 'PRIMARY' UNION ALL
    SELECT 'figma-learn-design-guides', 'graphic-layout-branding', 2, 'SECONDARY' UNION ALL
    SELECT 'coursera-google-project-management', 'project-planning-delivery', 3, 'PRIMARY' UNION ALL
    SELECT 'coursera-google-project-management', 'stakeholder-communication', 3, 'PRIMARY' UNION ALL
    SELECT 'coursera-google-project-management', 'product-strategy-roadmapping', 2, 'SECONDARY' UNION ALL
    SELECT 'cfi-free-finance-courses', 'financial-statement-analysis', 3, 'PRIMARY' UNION ALL
    SELECT 'cfi-free-finance-courses', 'spreadsheet-modeling', 3, 'PRIMARY' UNION ALL
    SELECT 'khan-academy-core-finance', 'valuation-budgeting', 2, 'PRIMARY' UNION ALL
    SELECT 'khan-academy-core-finance', 'statistics-probability', 2, 'SECONDARY' UNION ALL
    SELECT 'hubspot-academy-marketing', 'digital-marketing-channels', 3, 'PRIMARY' UNION ALL
    SELECT 'hubspot-academy-marketing', 'seo-content-strategy', 3, 'PRIMARY' UNION ALL
    SELECT 'google-skillshop-analytics-marketing', 'marketing-analytics', 3, 'PRIMARY' UNION ALL
    SELECT 'google-skillshop-analytics-marketing', 'digital-marketing-channels', 2, 'SECONDARY' UNION ALL
    SELECT 'openwho-public-health-courses', 'public-health-informatics', 3, 'PRIMARY' UNION ALL
    SELECT 'unesco-pedagogy-openlearning', 'pedagogy-facilitation', 3, 'PRIMARY' UNION ALL
    SELECT 'unesco-pedagogy-openlearning', 'curriculum-instructional-design', 3, 'PRIMARY' UNION ALL
    SELECT 'swayam-multidisciplinary-education', 'curriculum-instructional-design', 3, 'PRIMARY' UNION ALL
    SELECT 'swayam-multidisciplinary-education', 'learning-assessment-design', 3, 'PRIMARY' UNION ALL
    SELECT 'edx-instructional-design-courses', 'curriculum-instructional-design', 3, 'PRIMARY' UNION ALL
    SELECT 'edx-instructional-design-courses', 'ai-governance-ethics', 2, 'SECONDARY' UNION ALL
    SELECT 'un-cc-elearn-climate-sustainability', 'sustainability-esg-analysis', 3, 'PRIMARY'
) m ON res.slug = m.res_slug
JOIN skills sk ON sk.slug = m.skill_slug;

-- 4. Resource-to-Career-Role Mappings
INSERT INTO learning_resource_roles (resource_id, role_id, relevance_priority)
SELECT res.id, cr.id, rm.prio
FROM learning_resources res
JOIN (
    SELECT 'spring-boot-official-guides' AS res_slug, 'software-developer' AS role_slug, 1 AS prio UNION ALL
    SELECT 'github-skills-interactive-workflows', 'software-developer', 1 UNION ALL
    SELECT 'sqlbolt-interactive-sql', 'software-developer', 2 UNION ALL
    SELECT 'freecodecamp-core-curriculums', 'software-developer', 1 UNION ALL
    SELECT 'mdn-web-development-docs', 'software-developer', 2 UNION ALL
    SELECT 'official-python-tutorial', 'software-developer', 2 UNION ALL
    SELECT 'sqlbolt-interactive-sql', 'data-analyst', 1 UNION ALL
    SELECT 'kaggle-learn-python-ml', 'data-analyst', 1 UNION ALL
    SELECT 'coursera-google-data-analytics', 'data-analyst', 1 UNION ALL
    SELECT 'official-python-tutorial', 'ai-ml-engineer', 1 UNION ALL
    SELECT 'kaggle-learn-python-ml', 'ai-ml-engineer', 1 UNION ALL
    SELECT 'fastai-practical-deep-learning', 'ai-ml-engineer', 1 UNION ALL
    SELECT 'coursera-ibm-ai-engineering', 'ai-ml-engineer', 1 UNION ALL
    SELECT 'roadmap-sh-career-tracks', 'cloud-devops-engineer', 1 UNION ALL
    SELECT 'github-skills-interactive-workflows', 'cloud-devops-engineer', 1 UNION ALL
    SELECT 'mit-ocw-engineering-catalog', 'civil-engineer', 1 UNION ALL
    SELECT 'nptel-engineering-sciences', 'civil-engineer', 1 UNION ALL
    SELECT 'mit-ocw-engineering-catalog', 'mechanical-engineer', 1 UNION ALL
    SELECT 'nptel-engineering-sciences', 'mechanical-engineer', 1 UNION ALL
    SELECT 'coursera-google-project-management', 'technical-project-manager', 1 UNION ALL
    SELECT 'coursera-google-project-management', 'product-manager', 1 UNION ALL
    SELECT 'cfi-free-finance-courses', 'financial-analyst', 1 UNION ALL
    SELECT 'khan-academy-core-finance', 'financial-analyst', 1 UNION ALL
    SELECT 'hubspot-academy-marketing', 'digital-marketing-specialist', 1 UNION ALL
    SELECT 'google-skillshop-analytics-marketing', 'digital-marketing-specialist', 1 UNION ALL
    SELECT 'figma-learn-design-guides', 'graphic-designer', 1 UNION ALL
    SELECT 'figma-learn-design-guides', 'ui-ux-designer', 1 UNION ALL
    SELECT 'coursera-google-ux-design', 'ui-ux-designer', 1 UNION ALL
    SELECT 'mdn-web-development-docs', 'ui-ux-designer', 2 UNION ALL
    SELECT 'openwho-public-health-courses', 'health-informatics-coordinator', 1 UNION ALL
    SELECT 'sqlbolt-interactive-sql', 'health-informatics-coordinator', 2 UNION ALL
    SELECT 'unesco-pedagogy-openlearning', 'school-academic-teacher', 1 UNION ALL
    SELECT 'swayam-multidisciplinary-education', 'school-academic-teacher', 1 UNION ALL
    SELECT 'unesco-pedagogy-openlearning', 'instructional-designer', 1 UNION ALL
    SELECT 'swayam-multidisciplinary-education', 'instructional-designer', 1 UNION ALL
    SELECT 'edx-instructional-design-courses', 'instructional-designer', 1 UNION ALL
    SELECT 'figma-learn-design-guides', 'instructional-designer', 2 UNION ALL
    SELECT 'un-cc-elearn-climate-sustainability', 'sustainability-climate-analyst', 1 UNION ALL
    SELECT 'edx-instructional-design-courses', 'ai-ethics-governance-specialist', 2
) rm ON res.slug = rm.res_slug
JOIN career_roles cr ON cr.slug = rm.role_slug;
