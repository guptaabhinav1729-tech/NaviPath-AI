import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  CheckCircle2,
  Circle,
  Compass,
  Layers,
  RefreshCw,
  Target,
} from 'lucide-react';
import { ROUTES } from '../constants/routes';
import { formatSkillName } from '../constants/skills';
import { careerService } from '../services/apiServices';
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
  ProgressBar,
  SelectField,
} from '../components/ui';

export function RoadmapPage() {
  usePageTitle('Career Roadmap');
  const { showToast } = useToast();
  const { isLiveAuthenticated, isFixtureMode } = useAuth();
  const {
    activeGoalId,
    activeGoalRole,
    selectActiveGoal,
    activeRoadmap,
    completedMilestoneIds,
    toggleCompletedMilestone,
  } = useJourney();

  const [availableRoles, setAvailableRoles] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    let active = true;

    async function loadRoles() {
      if (isLiveAuthenticated) {
        setLoading(true);
        setError(null);
        try {
          const roleList = await careerService.searchRoles();
          if (!active) return;
          if (Array.isArray(roleList)) {
            setAvailableRoles(roleList);
          }
        } catch (err) {
          if (active) setError(err?.message || 'Could not fetch roles from backend.');
        } finally {
          if (active) setLoading(false);
        }
      } else if (import.meta.env.DEV && isFixtureMode) {
        try {
          const { getCareerRolesFixture } = await import('../services/domainAdapters');
          if (!active) return;
          setAvailableRoles(getCareerRolesFixture());
        } catch {
          // ignore
        }
      }
    }

    loadRoles();

    return () => {
      active = false;
    };
  }, [isLiveAuthenticated, isFixtureMode, reloadKey]);

  const allMilestones = activeRoadmap?.phases
    ? activeRoadmap.phases.flatMap((p) => p.milestones || [])
    : activeRoadmap?.milestones || [];
  const completedCount = allMilestones.filter((m) => completedMilestoneIds.includes(m.id)).length;
  const progressPercent =
    allMilestones.length > 0 ? Math.round((completedCount / allMilestones.length) * 100) : 0;

  const handleToggleMilestone = async (milestone) => {
    try {
      await toggleCompletedMilestone(milestone.id);
      const isNowCompleted = !completedMilestoneIds.includes(milestone.id);
      showToast({
        title: isNowCompleted ? 'Milestone completed!' : 'Milestone marked pending',
        description: milestone.title,
        tone: 'success',
      });
    } catch (err) {
      showToast({
        title: 'Failed to update milestone',
        description: err?.message || 'Backend could not persist milestone status.',
        tone: 'error',
      });
    }
  };

  const handleSelectGoal = async (roleId) => {
    if (!roleId) return;
    try {
      await selectActiveGoal(roleId);
      showToast({
        title: 'Active career goal updated',
        description: 'Generating phased roadmap from backend.',
        tone: 'success',
      });
    } catch (err) {
      showToast({
        title: 'Failed to set active goal',
        description: err?.message || 'Backend error setting goal.',
        tone: 'error',
      });
    }
  };

  if (!activeRoadmap && !activeGoalId) {
    return (
      <div className="mx-auto max-w-3xl space-y-6">
        <EmptyState
          icon={Target}
          title="No active career goal selected yet"
          description="Select an active career goal in Career Discovery, Transition Analysis, or choose one below to view your phased learning roadmap."
          action={
            <div className="flex flex-wrap justify-center gap-3">
              <Link
                to={ROUTES.DISCOVERY}
                className="inline-flex min-h-11 items-center gap-2 rounded-xl bg-sky-700 px-4 py-2 text-sm font-semibold text-white hover:bg-sky-800"
              >
                <Compass className="h-4 w-4" aria-hidden="true" />
                Explore Careers
              </Link>
              <Link
                to={ROUTES.TRANSITION}
                className="inline-flex min-h-11 items-center rounded-xl border border-slate-300 bg-white px-4 py-2 text-sm font-semibold text-slate-900 hover:bg-slate-50"
              >
                Analyze Role Transition
              </Link>
            </div>
          }
        />

        <Card className="space-y-3 p-5">
          <p className="text-sm font-semibold text-slate-900">
            Quickly activate a career goal to generate a roadmap:
          </p>
          <SelectField
            id="quick-goal"
            label="Select career role"
            value=""
            onChange={(e) => handleSelectGoal(e.target.value)}
            options={availableRoles.map((r) => ({
              value: String(r.id),
              label: `${r.title} (${r.sectorName || r.sector || 'General'})`,
            }))}
            placeholder="Choose a target career role..."
          />
        </Card>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <Badge tone="indigo" icon={Layers}>
            Phased Competency Roadmap
          </Badge>
          <h1 className="mt-2 text-2xl font-extrabold text-slate-950 sm:text-3xl">
            Roadmap: {activeRoadmap?.title || activeGoalRole?.title || 'Active Goal Roadmap'}
          </h1>
          <p className="mt-1 text-sm text-slate-600">
            Structured into sequential phases closing verified prerequisites first before applied
            case studies.
          </p>
        </div>

        <div className="w-full sm:w-64">
          <SelectField
            id="switch-goal"
            label="Switch active target"
            value={String(activeGoalId || '')}
            onChange={(e) => handleSelectGoal(e.target.value)}
            options={availableRoles.map((r) => ({
              value: String(r.id),
              label: r.title,
            }))}
            placeholder=""
          />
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

      {/* Overall Progress KPI Bar */}
      <Card className="space-y-3 p-5">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div>
            <h2 className="text-base font-bold text-slate-950">Roadmap Progress</h2>
            <p className="text-xs text-slate-600">
              {completedCount} of {allMilestones.length} milestones completed
            </p>
          </div>
          <Badge tone={progressPercent === 100 ? 'teal' : 'sky'}>
            {progressPercent}% Complete
          </Badge>
        </div>
        <ProgressBar
          label="Roadmap milestone progress"
          value={progressPercent}
          tone="teal"
          ariaLabel={`Roadmap completion: ${completedCount} of ${allMilestones.length} milestones completed (${progressPercent}%)`}
        />
      </Card>

      {/* Phased Milestones List */}
      <div className="space-y-6">
        {activeRoadmap?.phases && activeRoadmap.phases.length > 0 ? (
          activeRoadmap.phases.map((phase, pIdx) => (
            <Card key={phase.id || pIdx} className="space-y-4">
              <div className="border-b border-slate-100 pb-3">
                <span className="text-xs font-semibold uppercase tracking-wider text-sky-800">
                  Phase {phase.order || pIdx + 1}
                </span>
                <h3 className="text-lg font-bold text-slate-950">{phase.title}</h3>
                {phase.summary ? <p className="mt-1 text-xs text-slate-600">{phase.summary}</p> : null}
              </div>

              <div className="space-y-4">
                {phase.milestones && phase.milestones.map((m) => {
                  const isDone = completedMilestoneIds.includes(m.id);
                  return (
                    <div
                      key={m.id}
                      className={`rounded-xl border p-4 transition-colors ${
                        isDone ? 'border-teal-300 bg-teal-50/50' : 'border-slate-200 bg-white'
                      }`}
                    >
                      <div className="flex items-start justify-between gap-3">
                        <div className="flex items-start gap-3">
                          <button
                            type="button"
                            onClick={() => handleToggleMilestone(m)}
                            className="mt-0.5 text-slate-400 hover:text-teal-700 focus-visible:outline-2 focus-visible:outline-teal-700"
                            aria-label={`Mark milestone "${m.title}" as ${isDone ? 'incomplete' : 'completed'}`}
                          >
                            {isDone ? (
                              <CheckCircle2 className="h-5 w-5 text-teal-700" aria-hidden="true" />
                            ) : (
                              <Circle className="h-5 w-5" aria-hidden="true" />
                            )}
                          </button>
                          <div>
                            <h4
                              className={`text-sm font-bold ${
                                isDone ? 'text-slate-700 line-through' : 'text-slate-950'
                              }`}
                            >
                              {m.title}
                            </h4>
                            {m.description ? (
                              <p className="mt-1 text-xs text-slate-600">{m.description}</p>
                            ) : null}

                            {m.associatedSkillName ? (
                              <div className="mt-2 flex flex-wrap gap-1">
                                <span className="rounded-md bg-slate-100 px-2 py-0.5 text-[11px] font-medium text-slate-700">
                                  {formatSkillName(m.associatedSkillName)}
                                </span>
                              </div>
                            ) : null}
                          </div>
                        </div>

                        <Button
                          size="sm"
                          variant={isDone ? 'teal' : 'outline'}
                          onClick={() => handleToggleMilestone(m)}
                        >
                          {isDone ? 'Completed' : 'Mark Done'}
                        </Button>
                      </div>
                    </div>
                  );
                })}
              </div>
            </Card>
          ))
        ) : (
          <Card className="space-y-4">
            <h3 className="text-lg font-bold text-slate-950">Active Milestones</h3>
            <div className="space-y-3">
              {allMilestones.map((m) => {
                const isDone = completedMilestoneIds.includes(m.id);
                return (
                  <div
                    key={m.id}
                    className={`flex items-center justify-between rounded-xl border p-4 ${
                      isDone ? 'border-teal-300 bg-teal-50/50' : 'border-slate-200 bg-white'
                    }`}
                  >
                    <div>
                      <p className={`text-sm font-bold ${isDone ? 'line-through text-slate-600' : 'text-slate-950'}`}>
                        {m.title}
                      </p>
                      {m.description ? <p className="text-xs text-slate-600">{m.description}</p> : null}
                    </div>
                    <Button
                      size="sm"
                      variant={isDone ? 'teal' : 'outline'}
                      onClick={() => handleToggleMilestone(m)}
                    >
                      {isDone ? 'Completed' : 'Mark Done'}
                    </Button>
                  </div>
                );
              })}
            </div>
          </Card>
        )}
      </div>
    </div>
  );
}
