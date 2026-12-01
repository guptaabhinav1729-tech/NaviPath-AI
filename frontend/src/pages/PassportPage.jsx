import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Award, CheckCircle2, ExternalLink, Info, PlusCircle, RefreshCw, Wrench } from 'lucide-react';
import { ROUTES } from '../constants/routes';
import { CANONICAL_SKILLS_CATALOG, SKILL_PROFICIENCY_SCALE } from '../constants/skills';
import { formatUtcTimestamp } from '../utils/formatters';
import { progressService } from '../services/apiServices';
import { useAuth } from '../hooks/useAuth';
import { useJourney } from '../hooks/useJourney';
import { usePageTitle } from '../hooks/usePageTitle';
import { useToast } from '../hooks/useToast';
import {
  Badge,
  Button,
  Card,
  EmptyState,
  ErrorAlert,
  InputField,
} from '../components/ui';

export function PassportPage() {
  usePageTitle('Career Passport');
  const { showToast } = useToast();
  const { isLiveAuthenticated } = useAuth();
  const {
    profile,
    activeGoalRole,
    pastGoalIds,
    bookmarkedResourceIds,
    completedMilestoneIds,
    practicalProjects,
    addPracticalProject,
  } = useJourney();

  const skillsCatalog = CANONICAL_SKILLS_CATALOG;

  const [passportData, setPassportData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [reloadKey, setReloadKey] = useState(0);

  const [projectTitle, setProjectTitle] = useState('');
  const [projectSummary, setProjectSummary] = useState('');
  const [projectUrl, setProjectUrl] = useState('');

  useEffect(() => {
    let active = true;

    async function loadPassport() {
      if (isLiveAuthenticated) {
        setLoading(true);
        setError(null);
        try {
          const data = await progressService.getPassport();
          if (!active) return;
          if (data) {
            setPassportData(data);
          }
        } catch (err) {
          if (active) {
            setError(
              err?.message ||
                'Failed to load Career Passport from backend at http://localhost:9091.',
            );
          }
        } finally {
          if (active) setLoading(false);
        }
      }
    }

    loadPassport();

    return () => {
      active = false;
    };
  }, [isLiveAuthenticated, reloadKey]);

  const ratedSkills = skillsCatalog
    .map((s) => ({ ...s, level: Number(profile.skills?.[s.id] ?? 0) }))
    .filter((s) => s.level > 0);

  const handleAddProject = (event) => {
    event.preventDefault();
    if (!projectTitle.trim()) return;
    addPracticalProject({
      title: projectTitle,
      roleTitle: activeGoalRole?.title || passportData?.activeGoalTitle || 'Cross-Disciplinary Portfolio',
      summary: projectSummary,
      evidenceUrl: projectUrl,
    });
    setProjectTitle('');
    setProjectSummary('');
    setProjectUrl('');
    showToast({
      title: 'Practical project recorded',
      description: 'Added to your Career Passport demonstrated work section.',
      tone: 'success',
    });
  };

  return (
    <div className="space-y-6">
      <div>
        <Badge tone="indigo" icon={Award}>
          Persistent Execution Record
        </Badge>
        <h1 className="mt-2 text-2xl font-extrabold text-slate-950 sm:text-3xl">
          Career Passport
        </h1>
        <p className="mt-1 text-sm text-slate-600">
          Your consolidated record of goals, self-reported skills, manual learning completions, and
          demonstrated practical projects.
        </p>
      </div>

      {error ? (
        <div className="space-y-3">
          <ErrorAlert title="Backend Connection Offline" message={error} />
          <Button
            variant="outline"
            size="sm"
            icon={RefreshCw}
            onClick={() => setReloadKey((k) => k + 1)}
            loading={loading}
          >
            Retry Connecting to Backend
          </Button>
        </div>
      ) : null}

      {/* Integrity Distinction Notice (FR-PROGRESS-003) */}
      <div className="rounded-xl border border-sky-200 bg-sky-50 p-4 text-xs text-sky-950">
        <div className="flex items-start gap-2.5">
          <Info className="mt-0.5 h-4 w-4 shrink-0 text-sky-800" aria-hidden="true" />
          <p>
            <strong>Competency Distinction Standard:</strong> NaviPath AI explicitly separates{' '}
            <strong>Self-Reported Proficiency (0–4)</strong>,{' '}
            <strong>Manual Learning Completions</strong> (self-checked resources without external
            verification), and <strong>Demonstrated Practical Projects</strong>.
          </p>
        </div>
      </div>

      {/* Career Goals Summary */}
      <Card className="space-y-3">
        <h2 className="text-lg font-bold text-slate-950">Career Goals & Preserved History</h2>
        <div className="grid gap-4 sm:grid-cols-2">
          <div className="rounded-xl border border-slate-200 bg-slate-50 p-4">
            <p className="text-xs font-semibold uppercase text-slate-600">Active Career Goal</p>
            <p className="mt-1 text-base font-bold text-slate-950">
              {activeGoalRole?.title || passportData?.activeGoalTitle || 'No active goal selected'}
            </p>
            <p className="text-xs text-slate-500">
              {activeGoalRole
                ? `${activeGoalRole.domain} (${activeGoalRole.sector})`
                : 'Select an active goal in Career Discovery'}
            </p>
          </div>

          <div className="rounded-xl border border-slate-200 bg-slate-50 p-4">
            <p className="text-xs font-semibold uppercase text-slate-600">Preserved Goal History</p>
            <p className="mt-1 text-base font-bold text-slate-950">
              {pastGoalIds.length} Past Goals Preserved
            </p>
            <p className="text-xs text-slate-500">
              Switching goals never resets previous milestone progress or recorded skills.
            </p>
          </div>
        </div>
      </Card>

      {/* Section 1: Self-Reported Skill Inventory (0–4 Scale) */}
      <Card className="space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-2 border-b border-slate-100 pb-3">
          <div>
            <h2 className="text-lg font-bold text-slate-950">1. Self-Reported Skill Inventory</h2>
            <p className="text-xs text-slate-600">
              Rated explicitly on the 0–4 scale ({ratedSkills.length} skills recorded).
            </p>
          </div>
          <Link
            to={ROUTES.ONBOARDING}
            className="rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-semibold text-slate-800 hover:bg-slate-50"
          >
            Update Skills
          </Link>
        </div>

        {ratedSkills.length === 0 ? (
          <p className="text-xs text-slate-500 italic">
            No skills recorded yet. Complete profile onboarding to rate your skills.
          </p>
        ) : (
          <div className="grid gap-2.5 sm:grid-cols-2 lg:grid-cols-3">
            {ratedSkills.map((sk) => {
              const meta = SKILL_PROFICIENCY_SCALE[sk.level] || SKILL_PROFICIENCY_SCALE[0];
              return (
                <div
                  key={sk.id}
                  className="rounded-xl border border-slate-200 bg-slate-50/70 p-3 text-xs"
                >
                  <p className="font-bold text-slate-950">{sk.name}</p>
                  <div className="mt-1 flex items-center justify-between text-slate-600">
                    <span>Level {sk.level}:</span>
                    <strong className="text-sky-800">{meta.label}</strong>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </Card>

      {/* Section 2: Manual Learning Completions & Roadmap Progress */}
      <Card className="space-y-4">
        <div>
          <h2 className="text-lg font-bold text-slate-950">2. Manual Learning Completions & Milestones</h2>
          <p className="text-xs text-slate-600">
            Self-reported completion of curated courses and phased roadmap milestones.
          </p>
        </div>

        <div className="grid gap-4 sm:grid-cols-2">
          <div className="rounded-xl border border-teal-200 bg-teal-50/50 p-4">
            <span className="text-xs font-bold uppercase tracking-wider text-teal-800">
              Roadmap Milestones
            </span>
            <p className="mt-1 text-2xl font-extrabold text-teal-950">
              {completedMilestoneIds.length || passportData?.completedMilestonesCount || 0}
            </p>
            <p className="mt-0.5 text-xs text-teal-900">
              Completed roadmap milestones verified through active tracking.
            </p>
          </div>

          <div className="rounded-xl border border-sky-200 bg-sky-50/50 p-4">
            <span className="text-xs font-bold uppercase tracking-wider text-sky-800">
              Bookmarked Resources
            </span>
            <p className="mt-1 text-2xl font-extrabold text-sky-950">
              {bookmarkedResourceIds.length || passportData?.bookmarkedResourcesCount || 0}
            </p>
            <p className="mt-0.5 text-xs text-sky-900">
              Curated learning resources saved for self-directed study.
            </p>
          </div>
        </div>
      </Card>

      {/* Section 3: Demonstrated Practical Projects */}
      <Card className="space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-2 border-b border-slate-100 pb-3">
          <div>
            <h2 className="text-lg font-bold text-slate-950">3. Demonstrated Practical Projects</h2>
            <p className="text-xs text-slate-600">
              Self-reported deliverables, case studies, repositories, and portfolio artifacts (unverified by third parties).
            </p>
          </div>
          <Badge tone="slate">Self-Reported Artifacts</Badge>
        </div>

        {/* Project Logging Form */}
        <form onSubmit={handleAddProject} className="space-y-3 rounded-xl border border-slate-200 bg-slate-50 p-4">
          <p className="text-xs font-bold uppercase tracking-wider text-slate-700">
            Record a New Portfolio Project
          </p>
          <div className="grid gap-3 sm:grid-cols-2">
            <InputField
              id="proj-title"
              name="title"
              label="Project title"
              required
              value={projectTitle}
              onChange={(e) => setProjectTitle(e.target.value)}
              placeholder="e.g., Hospital Wait-Time Data Pipeline"
            />
            <InputField
              id="proj-url"
              name="url"
              label="Repository or live URL"
              value={projectUrl}
              onChange={(e) => setProjectUrl(e.target.value)}
              placeholder="https://github.com/..."
            />
          </div>
          <div>
            <label htmlFor="proj-summary" className="text-xs font-semibold text-slate-900">
              Brief summary & key methods applied
            </label>
            <textarea
              id="proj-summary"
              rows={2}
              value={projectSummary}
              onChange={(e) => setProjectSummary(e.target.value)}
              placeholder="What problem did you solve, what trade-offs were considered, and what tools were used?"
              className="mt-1 w-full rounded-xl border border-slate-300 bg-white p-2.5 text-xs text-slate-900 focus:border-sky-600 focus:outline-none focus:ring-2 focus:ring-sky-600/20"
            />
          </div>
          <Button type="submit" size="sm" variant="primary" icon={PlusCircle}>
            Record Practical Project
          </Button>
        </form>

        {/* Practical Projects List */}
        {practicalProjects.length === 0 ? (
          <p className="text-xs text-slate-500 italic">
            No demonstrated projects recorded yet. Complete roadmap applied case studies and log them here.
          </p>
        ) : (
          <div className="space-y-3">
            {practicalProjects.map((p) => (
              <div
                key={p.id}
                className="rounded-xl border border-slate-200 bg-white p-4 space-y-1.5"
              >
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <h3 className="text-sm font-bold text-slate-950">{p.title}</h3>
                  <span className="text-[11px] text-slate-500">
                    Recorded: {formatUtcTimestamp(p.recordedAt)}
                  </span>
                </div>
                <p className="text-xs font-medium text-sky-800">Role Target: {p.roleTitle}</p>
                {p.summary ? <p className="text-xs text-slate-600">{p.summary}</p> : null}
                {p.evidenceUrl ? (
                  <a
                    href={p.evidenceUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="inline-flex items-center gap-1 text-xs font-semibold text-sky-700 hover:underline"
                  >
                    <span>View project artifact</span>
                    <ExternalLink className="h-3 w-3" aria-hidden="true" />
                  </a>
                ) : null}
              </div>
            ))}
          </div>
        )}
      </Card>
    </div>
  );
}
