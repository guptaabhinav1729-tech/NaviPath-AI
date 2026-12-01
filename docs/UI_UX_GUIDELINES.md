# UI/UX GUIDELINES — NAVIPATH AI

> **Document Status:** `IMPLEMENTED — REVIEW REQUIRED` (Frontend Sprint 01)
> **Owner:** Frontend Engineering Conversation
> **Aligned Governance:** `AGENTS.md`, `docs/PRODUCT_REQUIREMENTS.md` (`NFR-A11Y-*`, `NFR-UX-*`, `DEC-008`), `docs/TECH_STACK.md` (`T1`, `DEC-002`)

---

## 1. Visual Design System & Brand Tokens

- **Typography:** Clean sans-serif stack (`Inter`, `Segoe UI`, `system-ui`), `rem`-based responsive sizing, unitless `1.5` line-height, and `tabular-nums` for percentages, scores, and counts (`src/styles/index.css`).
- **Color Palette & Contrast (`WCAG 2.1 AA`):**
  - Surface / Paper: `#F8FAFC` (`slate-50`) and `#FFFFFF` cards with `1px solid #E2E8F0` (`slate-200`) borders.
  - Ink / Primary Text: `#0F172A` (`slate-900`) and `#475569` (`slate-600`) for muted copy (`>= 4.5:1` contrast).
  - Primary Action: `#0369A1` (`sky-700`, hover `#075985`) with `#FFFFFF` text (`~5.9:1`).
  - Secondary / Advancement Accent: `#0F766E` (`teal-700`) and `#4338CA` (`indigo-700`) with non-color icon/text cues (`WCAG 1.4.1`).
- **Component Primitives (`src/components/ui/`):** `Button`, `Card` / `CardHeader`, `Badge`, `InputField`, `SelectField`, `ModalDialog`, `ProgressBar`, `LoadingState`, `EmptyState`, `ErrorAlert`, `FixtureModeBanner`.

---

## 2. Accessibility & Interaction Standards

- **Landmarks & Skip Link:** Every page provides a single `<header>`, `<nav aria-label="Primary">`, `<main id="main-content" tabIndex={-1}>`, and `<footer>`, preceded by a focus-revealed `.skip-link`.
- **Unique Document Titles (`WCAG 2.4.2`):** `usePageTitle` updates `document.title` on every route (`<Page> | NaviPath AI`).
- **Forms & Validation:**
  - Explicit `<label htmlFor>` preceding controls; hints/password rules placed **above** `<input>` so mobile keyboards and autofill popovers do not obscure them.
  - Validation feedback triggers after interaction (`blur` or `submit`), clears on `input` once resolved, synchronizes `aria-invalid` and `aria-describedby` only while errors are active, and routes focus to the first invalid control on failed submission.
  - Native `autocomplete`, password visibility toggle (`aria-pressed`), and paste support preserved on authentication fields.
- **Native Modals & Data Visualizations:**
  - Confirmations and role details use native `<dialog>` opened via `showModal()` (`overscroll-behavior: contain`, native `Esc` dismissal, inert backdrop).
  - `Chart.js` Radar/Bar/Doughnut charts (`RiasecRadarChart`, `ReadinessDonutChart`) always ship with semantic `<table>` / structured list equivalents (`NFR-A11Y-001`).
- **Motion & Forced Colors:** Animations only run inside `@media (prefers-reduced-motion: no-preference)`. Active navigation links use border + bold indicators plus `aria-current="page"` and `@media (forced-colors: active)` fallbacks.

---

## 3. Content Integrity & Honest Feedback States

- **No Fabricated Claims (`DEC-008`):** Zero synthetic testimonials, mentor profiles, placement rates, salary claims, or inferred job-title skills.
- **Transparent Fixture Separation:** While domain endpoints (`M02`–`M12`) remain `[PENDING — BACKEND ENGINEERING OWNERSHIP]`, fixture-backed views display a persistent `FixtureModeBanner` so development fixtures are never confused with live persistence.
- **Honest Resource & Readiness Labeling:** Unknown Learning Hub fees/durations display explicit unverified notices; Career Transition readiness explicitly states it reflects skill coverage rather than a hiring guarantee; Career Passport separates self-reported ratings, manual completions, and practical projects.
