import { useRef, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { ArrowLeft, ArrowRight, CheckCircle2, Info, ShieldCheck } from 'lucide-react';
import { JOURNEYS, JOURNEY_LIST, normalizeJourneyId } from '../constants/journeys';
import {
  BUDGET_TIERS,
  CANONICAL_SKILLS_CATALOG,
  LEARNING_MODES,
  SKILL_PROFICIENCY_SCALE,
} from '../constants/skills';
import { ROUTES } from '../constants/routes';
import { useJourney } from '../hooks/useJourney';
import { usePageTitle } from '../hooks/usePageTitle';
import { useToast } from '../hooks/useToast';
import { Badge, Button, Card, ErrorAlert, InputField, ProgressBar, SelectField } from '../components/ui';

const STEPS = [
  { id: 'background', label: 'Background & Persona' },
  { id: 'interests', label: 'Interests & Preferences' },
  { id: 'skills', label: 'Skill Inventory (0–4)' },
  { id: 'constraints', label: 'Constraints & Consent' },
];

export function OnboardingPage() {
  usePageTitle('Profile Onboarding');
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const stepHeadingRef = useRef(null);
  const { showToast } = useToast();

  const { activeJourney, setActiveJourney, profile, saveProfile } = useJourney();
  const skillsCatalog = CANONICAL_SKILLS_CATALOG;

  const initialJourney = normalizeJourneyId(searchParams.get('journey')) || activeJourney || 'DISCOVER';
  const [stepIndex, setStepIndex] = useState(0);
  const [stepError, setStepError] = useState('');
  const [saving, setSaving] = useState(false);
  const [fieldErrors, setFieldErrors] = useState({});

  const [formState, setFormState] = useState(() => ({
    journey: initialJourney,
    personaType: initialJourney === 'DISCOVER' ? profile.personaType || 'STUDENT' : 'PROFESSIONAL',
    educationLevel: profile.educationLevel || '',
    academicDiscipline: profile.academicDiscipline || '',
    interestsSummary: profile.interestsSummary || '',
    careerAspirations: profile.careerAspirations || '',
    workEnvironment: profile.workPreferences?.environment || 'Hybrid',
    collaborationStyle: profile.workPreferences?.collaborationStyle || 'Balanced team & solo work',
    currentProfession: profile.professionalHistory?.currentProfession || '',
    industry: profile.professionalHistory?.industry || '',
    experienceYears: profile.professionalHistory?.experienceYears || '',
    responsibilities: profile.professionalHistory?.responsibilities || '',
    certifications: profile.professionalHistory?.certifications || '',
    projectsSummary: profile.professionalHistory?.projectsSummary || '',
    skills: { ...profile.skills },
    weeklyHours: String(profile.practicalConstraints?.weeklyHours ?? 8),
    budgetTier: profile.practicalConstraints?.budgetTier || 'FREE_ONLY',
    learningMode: profile.practicalConstraints?.learningMode || 'Self-Paced Online',
    locationPreference: profile.practicalConstraints?.locationPreference || '',
    language: profile.practicalConstraints?.language || 'English',
    consentAccepted: Boolean(profile.consentAccepted),
  }));

  const moveStep = (nextIndex) => {
    setStepIndex(nextIndex);
    setStepError('');
    setFieldErrors({});
    requestAnimationFrame(() => {
      stepHeadingRef.current?.focus();
    });
  };

  const validateCurrentStep = () => {
    const errors = {};
    if (stepIndex === 0) {
      if (!formState.educationLevel.trim()) {
        errors.educationLevel = 'Enter your current or highest education level.';
      }
      if (formState.personaType === 'PROFESSIONAL' && !formState.currentProfession.trim()) {
        errors.currentProfession = 'Enter your current profession or most recent role.';
      }
    }
    if (stepIndex === 1) {
      if (!formState.interestsSummary.trim()) {
        errors.interestsSummary = 'Summarize at least one topic, domain, or type of problem you enjoy.';
      }
      if (formState.journey !== 'DISCOVER' && !formState.careerAspirations.trim()) {
        errors.careerAspirations = 'Specify at least one target career role or aspiration.';
      }
    }
    if (stepIndex === 3) {
      const hours = Number(formState.weeklyHours);
      if (Number.isNaN(hours) || hours < 1 || hours > 80) {
        errors.weeklyHours = 'Enter realistic weekly learning hours between 1 and 80.';
      }
      if (!formState.consentAccepted) {
        errors.consentAccepted = 'Please confirm the privacy & guidance notice to save your profile.';
      }
    }

    setFieldErrors(errors);
    if (Object.keys(errors).length > 0) {
      setStepError('Please complete the highlighted fields before continuing.');
      return false;
    }
    return true;
  };

  const handleNext = () => {
    if (!validateCurrentStep()) return;
    moveStep(Math.min(STEPS.length - 1, stepIndex + 1));
  };

  const handleSkillChange = (skillId, level) => {
    setFormState((prev) => ({
      ...prev,
      skills: {
        ...prev.skills,
        [skillId]: Number(level),
      },
    }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    if (!validateCurrentStep()) return;

    setSaving(true);
    setStepError('');
    try {
      await saveProfile({
        journey: formState.journey,
        personaType: formState.personaType,
        consentAccepted: formState.consentAccepted,
        educationLevel: formState.educationLevel.trim(),
        academicDiscipline: formState.academicDiscipline.trim(),
        interestsSummary: formState.interestsSummary.trim(),
        careerAspirations: formState.careerAspirations.trim(),
        workPreferences: {
          environment: formState.workEnvironment,
          collaborationStyle: formState.collaborationStyle,
        },
        professionalHistory: {
          currentProfession: formState.currentProfession.trim(),
          industry: formState.industry.trim(),
          experienceYears: formState.experienceYears,
          responsibilities: formState.responsibilities.trim(),
          certifications: formState.certifications.trim(),
          projectsSummary: formState.projectsSummary.trim(),
        },
        skills: formState.skills,
        practicalConstraints: {
          weeklyHours: Number(formState.weeklyHours),
          budgetTier: formState.budgetTier,
          learningMode: formState.learningMode,
          locationPreference: formState.locationPreference.trim(),
          language: formState.language.trim() || 'English',
        },
      });

      showToast({
        title: 'Onboarding profile saved',
        description:
          formState.journey === 'DISCOVER'
            ? 'Next step: complete your 60-item RIASEC exploratory assessment.'
            : 'Your profile and 0–4 skill inventory are ready for analysis.',
        tone: 'success',
      });

      if (formState.journey === 'DISCOVER') {
        navigate(ROUTES.ASSESSMENT);
      } else {
        navigate(ROUTES.TRANSITION);
      }
    } catch (err) {
      setStepError(err?.message || 'Failed to save profile to backend. Please check connectivity and try again.');
    } finally {
      setSaving(false);
    }
  };

  const activeJourneyMeta = JOURNEYS[formState.journey] || JOURNEYS.DISCOVER;
  const ratedSkillCount = Object.values(formState.skills).filter((v) => Number(v) > 0).length;

  return (
    <div className="mx-auto max-w-4xl space-y-6">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <Badge tone={activeJourneyMeta.badgeTone}>{activeJourneyMeta.title}</Badge>
          <h1 className="mt-2 text-2xl font-extrabold text-slate-950 sm:text-3xl">
            Career Profile Onboarding
          </h1>
          <p className="mt-1 text-sm text-slate-600">
            Capture all six guidance dimensions transparently. Skills are never inferred from job
            titles alone.
          </p>
        </div>
      </div>

      {/* Multi-step progress tracker (modern-web-guidance: forms section 11) */}
      <nav aria-label="Onboarding steps" className="rounded-2xl border border-slate-200 bg-white p-4">
        <ProgressBar
          value={stepIndex + 1}
          max={STEPS.length}
          label={`Step ${stepIndex + 1} of ${STEPS.length}: ${STEPS[stepIndex].label}`}
        />
        <ol className="mt-4 grid grid-cols-2 gap-2 sm:grid-cols-4">
          {STEPS.map((step, idx) => {
            const isCurrent = idx === stepIndex;
            const isDone = idx < stepIndex;
            return (
              <li key={step.id}>
                <button
                  type="button"
                  onClick={() => {
                    if (idx <= stepIndex) moveStep(idx);
                  }}
                  aria-current={isCurrent ? 'step' : undefined}
                  disabled={idx > stepIndex}
                  className={`flex w-full items-center gap-2 rounded-xl border px-3 py-2 text-left text-xs font-semibold transition-colors ${
                    isCurrent
                      ? 'border-sky-700 bg-sky-50 text-sky-950'
                      : isDone
                        ? 'border-teal-300 bg-teal-50/70 text-teal-900 hover:bg-teal-100'
                        : 'border-slate-200 bg-slate-50 text-slate-500'
                  }`}
                >
                  <span className="inline-flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-white text-[11px] font-bold shadow-2xs">
                    {isDone ? <CheckCircle2 className="h-4 w-4 text-teal-700" aria-hidden="true" /> : idx + 1}
                  </span>
                  <span className="truncate">{step.label}</span>
                </button>
              </li>
            );
          })}
        </ol>
      </nav>

      <Card>
        <form onSubmit={handleSubmit} noValidate className="space-y-6">
          <h2
            ref={stepHeadingRef}
            tabIndex={-1}
            className="text-xl font-bold text-slate-950 outline-none"
          >
            {STEPS[stepIndex].label}
          </h2>

          {stepError ? <ErrorAlert title="Check required details" message={stepError} /> : null}

          {/* STEP 1: Background & Persona */}
          {stepIndex === 0 ? (
            <div className="space-y-5">
              <div className="grid gap-4 sm:grid-cols-2">
                <SelectField
                  id="onboarding-journey"
                  label="Active career journey"
                  value={formState.journey}
                  onChange={(e) => {
                    const nextJ = e.target.value;
                    setFormState((prev) => ({
                      ...prev,
                      journey: nextJ,
                      personaType: nextJ === 'DISCOVER' ? prev.personaType : 'PROFESSIONAL',
                    }));
                    setActiveJourney(nextJ);
                  }}
                  options={JOURNEY_LIST.map((j) => ({ value: j.id, label: j.title }))}
                  placeholder=""
                  required
                />

                <fieldset className="flex flex-col gap-1.5">
                  <legend className="text-sm font-semibold text-slate-900">Profile track</legend>
                  <div className="grid grid-cols-2 gap-2 pt-1">
                    {[
                      { id: 'STUDENT', label: 'Student / Explorer' },
                      { id: 'PROFESSIONAL', label: 'Working Professional' },
                    ].map((option) => (
                      <label
                        key={option.id}
                        className={`flex min-h-12 cursor-pointer items-center gap-2 rounded-xl border px-3 text-sm font-medium ${
                          formState.personaType === option.id
                            ? 'border-sky-700 bg-sky-50 text-sky-950'
                            : 'border-slate-300 bg-white text-slate-800'
                        }`}
                      >
                        <input
                          type="radio"
                          name="personaType"
                          value={option.id}
                          checked={formState.personaType === option.id}
                          onChange={(e) =>
                            setFormState((prev) => ({ ...prev, personaType: e.target.value }))
                          }
                          className="h-4 w-4 accent-sky-700"
                        />
                        <span>{option.label}</span>
                      </label>
                    ))}
                  </div>
                </fieldset>
              </div>

              <div className="grid gap-4 sm:grid-cols-2">
                <InputField
                  id="onboarding-education"
                  label="Education level / qualification"
                  hint="Example: B.Sc. Computer Science (Year 3), High School Senior, MBA"
                  required
                  value={formState.educationLevel}
                  onChange={(e) =>
                    setFormState((prev) => ({ ...prev, educationLevel: e.target.value }))
                  }
                  error={fieldErrors.educationLevel}
                />

                <InputField
                  id="onboarding-discipline"
                  label="Academic discipline or focus"
                  hint="Example: Mechanical Engineering, Economics, Biology, Humanities"
                  value={formState.academicDiscipline}
                  onChange={(e) =>
                    setFormState((prev) => ({ ...prev, academicDiscipline: e.target.value }))
                  }
                />
              </div>

              {formState.personaType === 'PROFESSIONAL' ? (
                <div className="space-y-4 rounded-2xl border border-slate-200 bg-slate-50/70 p-4">
                  <h3 className="text-sm font-bold text-slate-900">Professional Experience Details</h3>
                  <div className="grid gap-4 sm:grid-cols-3">
                    <InputField
                      id="onboarding-profession"
                      label="Current / recent role"
                      required
                      value={formState.currentProfession}
                      onChange={(e) =>
                        setFormState((prev) => ({ ...prev, currentProfession: e.target.value }))
                      }
                      error={fieldErrors.currentProfession}
                    />
                    <InputField
                      id="onboarding-industry"
                      label="Industry"
                      value={formState.industry}
                      onChange={(e) =>
                        setFormState((prev) => ({ ...prev, industry: e.target.value }))
                      }
                    />
                    <InputField
                      id="onboarding-years"
                      label="Years of experience"
                      type="text"
                      inputMode="numeric"
                      value={formState.experienceYears}
                      onChange={(e) =>
                        setFormState((prev) => ({ ...prev, experienceYears: e.target.value }))
                      }
                    />
                  </div>
                  <div className="grid gap-4 sm:grid-cols-2">
                    <InputField
                      id="onboarding-responsibilities"
                      label="Key responsibilities"
                      value={formState.responsibilities}
                      onChange={(e) =>
                        setFormState((prev) => ({ ...prev, responsibilities: e.target.value }))
                      }
                    />
                    <InputField
                      id="onboarding-certs"
                      label="Existing certifications or notable projects"
                      value={formState.certifications}
                      onChange={(e) =>
                        setFormState((prev) => ({ ...prev, certifications: e.target.value }))
                      }
                    />
                  </div>
                </div>
              ) : null}
            </div>
          ) : null}

          {/* STEP 2: Interests, Target Roles & Work Preferences */}
          {stepIndex === 1 ? (
            <div className="space-y-5">
              <div className="flex flex-col gap-1.5">
                <label htmlFor="onboarding-interests" className="text-sm font-semibold text-slate-900">
                  Career & subject interests <span className="text-red-700">*</span>
                </label>
                <p id="interests-hint" className="text-xs text-slate-600">
                  Describe problems, topics, or industries that genuinely interest you.
                </p>
                <textarea
                  id="onboarding-interests"
                  rows={3}
                  required
                  aria-invalid={fieldErrors.interestsSummary ? 'true' : 'false'}
                  aria-describedby={
                    fieldErrors.interestsSummary
                      ? 'interests-hint interests-error'
                      : 'interests-hint'
                  }
                  value={formState.interestsSummary}
                  onChange={(e) =>
                    setFormState((prev) => ({ ...prev, interestsSummary: e.target.value }))
                  }
                  className="np-control rounded-xl border border-slate-400 bg-white px-3.5 py-2.5 text-slate-950"
                />
                {fieldErrors.interestsSummary ? (
                  <p id="interests-error" className="text-sm font-medium text-red-700">
                    {fieldErrors.interestsSummary}
                  </p>
                ) : null}
              </div>

              <InputField
                id="onboarding-aspirations"
                label="Target roles or career aspirations"
                hint={
                  formState.journey === 'DISCOVER'
                    ? 'Optional if you are still exploring — RIASEC will suggest matching roles.'
                    : 'Required for Switch / Advance planning (e.g., Data Analyst, Technical Product Manager).'
                }
                required={formState.journey !== 'DISCOVER'}
                value={formState.careerAspirations}
                onChange={(e) =>
                  setFormState((prev) => ({ ...prev, careerAspirations: e.target.value }))
                }
                error={fieldErrors.careerAspirations}
              />

              <div className="grid gap-4 sm:grid-cols-2">
                <SelectField
                  id="onboarding-environment"
                  label="Work environment preference"
                  value={formState.workEnvironment}
                  onChange={(e) =>
                    setFormState((prev) => ({ ...prev, workEnvironment: e.target.value }))
                  }
                  options={['Remote', 'Hybrid', 'On-Site / Field', 'Flexible']}
                  placeholder=""
                />

                <SelectField
                  id="onboarding-collaboration"
                  label="Collaboration style preference"
                  value={formState.collaborationStyle}
                  onChange={(e) =>
                    setFormState((prev) => ({ ...prev, collaborationStyle: e.target.value }))
                  }
                  options={[
                    'Balanced team & solo work',
                    'Highly collaborative cross-functional',
                    'Deep independent technical focus',
                    'Client / learner-facing',
                  ]}
                  placeholder=""
                />
              </div>
            </div>
          ) : null}

          {/* STEP 3: Explicit 0–4 Self-Reported Skill Inventory */}
          {stepIndex === 2 ? (
            <div className="space-y-4">
              <div className="rounded-xl border border-sky-200 bg-sky-50 p-4 text-xs text-sky-950">
                <div className="flex items-start gap-2.5">
                  <Info className="mt-0.5 h-4 w-4 shrink-0 text-sky-800" aria-hidden="true" />
                  <div>
                    <p className="font-semibold">Explicit 0–4 Proficiency Scale (Anti-Fabrication Rule)</p>
                    <p className="mt-1">
                      Rate only the skills you personally want evaluated. Unrated skills remain at{' '}
                      <strong>0 (None / Unfamiliar)</strong> and are never assumed from your job title.
                    </p>
                  </div>
                </div>
              </div>

              <p className="text-xs font-semibold text-slate-700">
                Rated skills above level 0: <span className="tabular-nums">{ratedSkillCount}</span> of{' '}
                {skillsCatalog.length}
              </p>

              <div className="grid gap-3 sm:grid-cols-2">
                {skillsCatalog.map((skill) => {
                  const currentLevel = Number(formState.skills[skill.id] ?? 0);
                  return (
                    <div
                      key={skill.id}
                      className="flex flex-col justify-between gap-2 rounded-xl border border-slate-200 bg-slate-50/60 p-3.5"
                    >
                      <div>
                        <label
                          htmlFor={`skill-${skill.id}`}
                          className="block text-sm font-semibold text-slate-900"
                        >
                          {skill.name}
                        </label>
                        <p className="text-xs text-slate-600">{skill.category}</p>
                      </div>
                      <select
                        id={`skill-${skill.id}`}
                        value={currentLevel}
                        onChange={(e) => handleSkillChange(skill.id, e.target.value)}
                        className="np-control min-h-11 rounded-lg border border-slate-300 bg-white px-3 text-sm text-slate-900"
                      >
                        {SKILL_PROFICIENCY_SCALE.map((scale) => (
                          <option key={scale.level} value={scale.level}>
                            {scale.level} — {scale.label}
                          </option>
                        ))}
                      </select>
                    </div>
                  );
                })}
              </div>
            </div>
          ) : null}

          {/* STEP 4: Practical Constraints & Consent */}
          {stepIndex === 3 ? (
            <div className="space-y-5">
              <div className="grid gap-4 sm:grid-cols-2">
                <InputField
                  id="onboarding-hours"
                  label="Available weekly learning hours"
                  type="text"
                  inputMode="numeric"
                  hint="Hours per week (1–80) used to estimate pathway feasibility."
                  required
                  value={formState.weeklyHours}
                  onChange={(e) =>
                    setFormState((prev) => ({ ...prev, weeklyHours: e.target.value }))
                  }
                  error={fieldErrors.weeklyHours}
                />

                <SelectField
                  id="onboarding-budget"
                  label="Learning budget preference"
                  value={formState.budgetTier}
                  onChange={(e) =>
                    setFormState((prev) => ({ ...prev, budgetTier: e.target.value }))
                  }
                  options={BUDGET_TIERS.map((b) => ({ value: b.id, label: b.label }))}
                  placeholder=""
                />

                <SelectField
                  id="onboarding-mode"
                  label="Preferred learning mode"
                  value={formState.learningMode}
                  onChange={(e) =>
                    setFormState((prev) => ({ ...prev, learningMode: e.target.value }))
                  }
                  options={LEARNING_MODES}
                  placeholder=""
                />

                <InputField
                  id="onboarding-location"
                  label="Location / region preference"
                  hint="Optional — used for language & regional delivery awareness."
                  value={formState.locationPreference}
                  onChange={(e) =>
                    setFormState((prev) => ({ ...prev, locationPreference: e.target.value }))
                  }
                />
              </div>

              <InputField
                id="onboarding-language"
                label="Preferred learning language"
                value={formState.language}
                onChange={(e) => setFormState((prev) => ({ ...prev, language: e.target.value }))}
              />

              <div className="rounded-xl border border-slate-200 bg-slate-50 p-4 text-xs text-slate-700">
                <div className="flex items-start gap-2.5">
                  <ShieldCheck className="mt-0.5 h-4 w-4 shrink-0 text-teal-700" aria-hidden="true" />
                  <div>
                    <p className="font-semibold text-slate-900">Guided Execution Confirmation</p>
                    <p className="mt-1">
                      Readiness indicators reflect skill coverage against documented requirements—not
                      hiring or placement guarantees. Personal identifiers are never forwarded to Gemini.
                    </p>
                    <div className="mt-3 flex items-start gap-2">
                      <input
                        id="onboarding-consent"
                        type="checkbox"
                        checked={formState.consentAccepted}
                        onChange={(e) =>
                          setFormState((prev) => ({ ...prev, consentAccepted: e.target.checked }))
                        }
                        aria-invalid={fieldErrors.consentAccepted ? 'true' : 'false'}
                        className="mt-0.5 h-5 w-5 rounded border-slate-400 text-sky-700"
                      />
                      <label htmlFor="onboarding-consent" className="font-medium text-slate-900">
                        I confirm these self-reported details are accurate for guidance purposes.
                      </label>
                    </div>
                    {fieldErrors.consentAccepted ? (
                      <p className="mt-2 font-medium text-red-700">{fieldErrors.consentAccepted}</p>
                    ) : null}
                  </div>
                </div>
              </div>
            </div>
          ) : null}

          <div className="flex flex-wrap items-center justify-between gap-3 border-t border-slate-200 pt-5">
            <div>
              {stepIndex > 0 ? (
                <Button
                  variant="outline"
                  icon={ArrowLeft}
                  onClick={() => moveStep(stepIndex - 1)}
                  enterKeyHint="previous"
                >
                  Previous step
                </Button>
              ) : null}
            </div>

            <div className="flex flex-wrap gap-3">
              {stepIndex < STEPS.length - 1 ? (
                <Button variant="primary" onClick={handleNext} enterKeyHint="next">
                  <span>Next step</span>
                  <ArrowRight className="h-4 w-4" aria-hidden="true" />
                </Button>
              ) : (
                <Button type="submit" variant="teal" icon={CheckCircle2} loading={saving}>
                  Save profile & continue
                </Button>
              )}
            </div>
          </div>
        </form>
      </Card>
    </div>
  );
}
