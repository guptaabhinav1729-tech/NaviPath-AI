import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  ArrowRight,
  Award,
  Bookmark,
  CheckCircle2,
  Compass,
  GitBranch,
  Layers,
  RefreshCw,
  Target,
  UserCheck,
} from 'lucide-react';
import { JOURNEYS } from '../constants/journeys';
import { ROUTES } from '../constants/routes';
import { dashboardService } from '../services/apiServices';
import { useAuth } from '../hooks/useAuth';
import { useJourney } from '../hooks/useJourney';
import { usePageTitle } from '../hooks/usePageTitle';
import {
  Badge,
  Button,
  Card,
  CardHeader,
  ErrorAlert,
  ProgressBar,
} from '../components/ui';

export function DashboardPage() {
  usePageTitle('Dashboard');
  const { user, isLiveAuthenticated, isFixtureMode } = useAuth();
  const {
    activeJourney,
    profile,
    riasecResult,
    activeGoalRole,
    activeRoadmap,
    bookmarkedResourceIds,
    completedResourceIds,
    completedMilestoneIds,
    practicalProjects,
  } = useJourney();

  const journeyMeta = JOURNEYS[activeJourney] || JOURNEYS.DISCOVER;

  const [dashboardData, setDashboardData] = useState(null);
  const [topMatches, setTopMatches] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    let active = true;

    async function loadDashboard() {
      if (isLiveAuthenticated) {
        setLoading(true);
        setError(null);
        try {
          const data = await dashboardService.getDashboardSummary();
          if (!active) return;
          if (data) {
            setDashboardData(data);
            if (Array.isArray(data.topCareerMatches)) {
              setTopMatches(
                data.topCareerMatches.slice(0, 3).map((m) => ({
                  id: String(m.roleId),
                  title: m.roleTitle,
                  sector: m.sectorName,
                  domain: m.domainName,
                  interestCompatibility: Math.round(m.interestCompatibility || 0),
                  skillReadiness: Math.round(m.skillReadiness || 0),
                  rationale: m.matchRationale || '',
                })),
              );
            }
          }
        } catch (err) {
          if (active) {
            setError(
              err?.message ||
                'Failed to load dashboard summary from backend at http://localhost:9091.',
            );
          }
        } finally {
          if (active) setLoading(false);
        }
        return;
      }

      if (import.meta.env.DEV && isFixtureMode) {
        const { computeDiscoveryRecommendations } = await import(
          '../services/domainAdapters'
        );
        if (!active) return;
        const matches = computeDiscoveryRecommendations({ profile, riasecResult });
        setTopMatches(
          matches
            .filter((m) => m.supportTier !== 'AI_EXPLORATORY')
            .slice(0, 3)
            .map((m) => ({
              id: m.id,
              title: m.title,
              sector: m.sector,
              domain: m.domain,
              interestCompatibility: m.interestCompatibility,
              skillReadiness: m.skillReadiness,
              rationale: m.rationale,
            })),
        );
      }
    }

    loadDashboard();

    return () => {
      active = false;
    };
  }, [isLiveAuthenticated, isFixtureMode, profile, riasecResult, reloadKey]);

  const totalMilestones =
    activeRoadmap?.phases?.reduce((sum, p) => sum + (p.milestones?.length || 0), 0) ||
    activeRoadmap?.milestones?.length ||
    0;
  const completedMilestonesCount = completedMilestoneIds.length;
  const ratedSkillCount = Object.values(profile.skills || {}).filter((v) => Number(v) > 0).length;

  return (
    <div className="space-y-6">
      {/* Header Summary */}
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <Badge tone={journeyMeta.badgeTone}>{journeyMeta.title}</Badge>
          <h1 className="mt-2 text-2xl font-extrabold text-slate-950 sm:text-3xl">
            Welcome{user?.fullName ? `, ${user.fullName}` : ''}
          </h1>
          <p className="mt-1 text-sm text-slate-600">{journeyMeta.tagline}</p>
        </div>
        <div className="flex flex-wrap gap-2">
          <Link
            to={ROUTES.ONBOARDING}
            className="inline-flex min-h-10 items-center rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-xs font-semibold text-slate-900 hover:bg-slate-50"
          >
            Edit Profile
          </Link>
          <Link
            to={ROUTES.PASSPORT}
            className="inline-flex min-h-10 items-center gap-1.5 rounded-xl bg-slate-900 px-3.5 py-2 text-xs font-semibold text-white hover:bg-slate-800"
          >
            <Award className="h-4 w-4" aria-hidden="true" />
            <span>Open Career Passport</span>
          </Link>
        </div>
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

      {/* Primary KPI Grid */}
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <Card className="space-y-1.5">
          <p className="flex items-center gap-1.5 text-xs font-semibold text-slate-600">
            <UserCheck className="h-4 w-4 text-sky-700" aria-hidden="true" />
            <span>Profile & Skills</span>
          </p>
          <p className="text-xl font-bold text-slate-950">
            {profile.onboardingCompleted ? 'Completed' : 'Needs Setup'}
          </p>
          <p className="text-xs text-slate-500">
            {ratedSkillCount} skills recorded (0–4 explicit scale)
          </p>
        </Card>

        <Card className="space-y-1.5">
          <p className="flex items-center gap-1.5 text-xs font-semibold text-slate-600">
            <Compass className="h-4 w-4 text-teal-700" aria-hidden="true" />
            <span>RIASEC Holland Code</span>
          </p>
          <p className="text-xl font-bold text-slate-950">
            {riasecResult?.hollandCode || 'Pending'}
          </p>
          <p className="text-xs text-slate-500">
            {riasecResult ? 'Exploratory interest alignment scored' : 'Take 60-item assessment'}
          </p>
        </Card>

        <Card className="space-y-1.5">
          <p className="flex items-center gap-1.5 text-xs font-semibold text-slate-600">
            <Target className="h-4 w-4 text-amber-700" aria-hidden="true" />
            <span>Active Career Goal</span>
          </p>
          <p className="truncate text-base font-bold text-slate-950">
            {activeGoalRole?.title || dashboardData?.activeGoal?.targetRoleTitle || 'None Selected'}
          </p>
          <p className="text-xs text-slate-500">
            {activeGoalRole ? 'Roadmap milestones active' : 'Select a goal in Discovery'}
          </p>
        </Card>

        <Card className="space-y-1.5">
          <p className="flex items-center gap-1.5 text-xs font-semibold text-slate-600">
            <Layers className="h-4 w-4 text-indigo-700" aria-hidden="true" />
            <span>Roadmap Progress</span>
          </p>
          <p className="text-xl font-bold text-slate-950">
            {completedMilestonesCount} / {totalMilestones} Milestones
          </p>
          <p className="text-xs text-slate-500">
            {totalMilestones > 0
              ? `${Math.round((completedMilestonesCount / totalMilestones) * 100)}% complete`
              : 'Roadmap pending'}
          </p>
        </Card>
      </div>

      {/* Main Dashboard Content */}
      <div className="grid gap-6 lg:grid-cols-3">
        {/* Recommended Careers Column */}
        <div className="space-y-4 lg:col-span-2">
          <CardHeader
            title="Top Matched Careers"
            description="Multi-factor evaluation based on your explicit profile and RIASEC interests."
            action={
              <Link
                to={ROUTES.DISCOVERY}
                className="inline-flex items-center gap-1 text-xs font-semibold text-sky-800 hover:underline"
              >
                <span>Browse All</span>
                <ArrowRight className="h-3.5 w-3.5" aria-hidden="true" />
              </Link>
            }
          />

          <div className="space-y-3">
            {topMatches.length === 0 && !loading ? (
              <Card className="p-6 text-center text-xs text-slate-500">
                Complete your RIASEC Assessment and Career Profile to receive matched recommendations.
              </Card>
            ) : (
              topMatches.map((role) => (
                <Card key={role.id} className="space-y-3">
                  <div className="flex flex-wrap items-center justify-between gap-2">
                    <div>
                      <h3 className="text-base font-bold text-slate-950">{role.title}</h3>
                      <p className="text-xs text-slate-500">
                        {role.sector} · {role.domain}
                      </p>
                    </div>
                    <Link
                      to={ROUTES.DISCOVERY}
                      className="inline-flex items-center gap-1 rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-semibold text-slate-800 hover:bg-slate-50"
                    >
                      <span>View in Discovery</span>
                      <ArrowRight className="h-3.5 w-3.5" aria-hidden="true" />
                    </Link>
                  </div>

                  <div className="grid gap-2 sm:grid-cols-2">
                    <ProgressBar
                      label="Interest Match"
                      value={role.interestCompatibility ?? 0}
                      tone="sky"
                      ariaLabel={`Interest compatibility: ${role.interestCompatibility}%`}
                    />
                    <ProgressBar
                      label="Skill Readiness"
                      value={role.skillReadiness ?? 0}
                      tone="teal"
                      ariaLabel={`Skill readiness: ${role.skillReadiness}%`}
                    />
                  </div>

                  {role.rationale ? (
                    <p className="text-xs text-slate-600">{role.rationale}</p>
                  ) : null}
                </Card>
              ))
            )}
          </div>
        </div>

        {/* Quick Actions & Passport Highlights Column */}
        <div className="space-y-4">
          <Card className="space-y-3">
            <h3 className="text-sm font-bold text-slate-950">Quick Navigation</h3>
            <div className="space-y-2 text-xs">
              <Link
                to={ROUTES.DISCOVERY}
                className="flex items-center justify-between rounded-xl border border-slate-200 p-3 font-semibold text-slate-800 hover:bg-slate-50"
              >
                <span className="flex items-center gap-2">
                  <Compass className="h-4 w-4 text-sky-700" aria-hidden="true" />
                  Career Discovery
                </span>
                <ArrowRight className="h-3.5 w-3.5 text-slate-400" aria-hidden="true" />
              </Link>
              <Link
                to={ROUTES.TRANSITION}
                className="flex items-center justify-between rounded-xl border border-slate-200 p-3 font-semibold text-slate-800 hover:bg-slate-50"
              >
                <span className="flex items-center gap-2">
                  <GitBranch className="h-4 w-4 text-teal-700" aria-hidden="true" />
                  Transition Analysis
                </span>
                <ArrowRight className="h-3.5 w-3.5 text-slate-400" aria-hidden="true" />
              </Link>
              <Link
                to={ROUTES.ROADMAP}
                className="flex items-center justify-between rounded-xl border border-slate-200 p-3 font-semibold text-slate-800 hover:bg-slate-50"
              >
                <span className="flex items-center gap-2">
                  <Layers className="h-4 w-4 text-indigo-700" aria-hidden="true" />
                  Career Roadmap
                </span>
                <ArrowRight className="h-3.5 w-3.5 text-slate-400" aria-hidden="true" />
              </Link>
              <Link
                to={ROUTES.LEARNING_HUB}
                className="flex items-center justify-between rounded-xl border border-slate-200 p-3 font-semibold text-slate-800 hover:bg-slate-50"
              >
                <span className="flex items-center gap-2">
                  <Bookmark className="h-4 w-4 text-amber-700" aria-hidden="true" />
                  Verified Learning Hub
                </span>
                <ArrowRight className="h-3.5 w-3.5 text-slate-400" aria-hidden="true" />
              </Link>
            </div>
          </Card>

          <Card className="space-y-3">
            <h3 className="text-sm font-bold text-slate-950">Career Passport Summary</h3>
            <div className="space-y-2 text-xs text-slate-600">
              <div className="flex justify-between border-b border-slate-100 pb-2">
                <span>Bookmarked Resources:</span>
                <strong className="text-slate-900">{bookmarkedResourceIds.length}</strong>
              </div>
              <div className="flex justify-between border-b border-slate-100 pb-2">
                <span>Completed Resources:</span>
                <strong className="text-teal-700">{completedResourceIds.length}</strong>
              </div>
              <div className="flex justify-between border-b border-slate-100 pb-2">
                <span>Demonstrated Projects:</span>
                <strong className="text-indigo-700">{practicalProjects.length}</strong>
              </div>
              <div className="flex justify-between pt-1">
                <span>Active Target:</span>
                <strong className="truncate text-slate-900">
                  {activeGoalRole?.title || 'None'}
                </strong>
              </div>
            </div>
            <Link
              to={ROUTES.PASSPORT}
              className="mt-3 block w-full rounded-xl border border-slate-300 py-2 text-center text-xs font-semibold text-slate-900 hover:bg-slate-50"
            >
              View Full Career Passport
            </Link>
          </Card>
        </div>
      </div>
    </div>
  );
}
