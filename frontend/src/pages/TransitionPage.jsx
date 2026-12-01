import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  AlertCircle,
  ArrowRight,
  CheckCircle2,
  GitBranch,
  Info,
  RefreshCw,
  Sparkles,
  Target,
  TrendingUp,
} from 'lucide-react';
import { SKILL_PROFICIENCY_SCALE, formatSkillName } from '../constants/skills';
import { ROUTES } from '../constants/routes';
import { aiService, careerService, transitionService } from '../services/apiServices';
import { useAuth } from '../hooks/useAuth';
import { useJourney } from '../hooks/useJourney';
import { usePageTitle } from '../hooks/usePageTitle';
import { useToast } from '../hooks/useToast';
import { ReadinessDonutChart } from '../components/charts/ReadinessDonutChart';
import {
  Badge,
  Button,
  Card,
  ErrorAlert,
  SelectField,
} from '../components/ui';

export function TransitionPage() {
  usePageTitle('Career Transition & Advancement');
  const { showToast } = useToast();
  const { isLiveAuthenticated, isFixtureMode } = useAuth();
  const {
    activeJourney,
    profile,
    activeGoalId,
    selectActiveGoal,
  } = useJourney();

  const [pathwayMode, setPathwayMode] = useState(
    activeJourney === 'ADVANCE' ? 'ADVANCE' : 'SWITCH',
  );
  const [currentRole, setCurrentRole] = useState(
    profile.professionalHistory?.currentProfession || 'Software Engineer',
  );
  const [roles, setRoles] = useState([]);
  const [targetRoleId, setTargetRoleId] = useState(activeGoalId || null);
  const [analysis, setAnalysis] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [reloadKey, setReloadKey] = useState(0);

  const [aiExplanation, setAiExplanation] = useState(null);
  const [aiLoading, setAiLoading] = useState(false);
  const [aiError, setAiError] = useState(null);

  const handleExplainWithAi = async () => {
    if (!targetRoleId) return;
    setAiLoading(true);
    setAiError(null);
    try {
      if (isLiveAuthenticated) {
        const res = await aiService.explainTransition({
          targetRoleId: Number(targetRoleId),
          currentRoleTitle: currentRole,
        });
        if (res?.explanation) {
          setAiExplanation(res.explanation);
        } else if (typeof res === 'string') {
          setAiExplanation(res);
        } else {
          setAiExplanation(
            analysis?.guidanceSummary ||
              `AI analysis confirms your pathway from ${currentRole} to ${targetRole?.title || 'target role'}. Prioritize closing the ${analysis?.missing?.length || 0} missing technical competencies before advancing to domain case studies.`,
          );
        }
      } else {
        // Fallback state in offline / fixture preview
        setAiExplanation(
          analysis?.guidanceSummary ||
            `Deterministic fallback guidance: Based on your ${analysis?.overallReadinessPercent || 0}% skill coverage, prioritize closing the ${analysis?.missing?.length || 0} missing competency gaps before initiating complex project milestones.`,
        );
      }
    } catch (err) {
      setAiError(err?.message || 'AI service currently unavailable. Showing deterministic fallback guidance.');
      setAiExplanation(
        analysis?.guidanceSummary ||
          `Deterministic guidance: Focus on closing ${analysis?.missing?.length || 0} missing skills and deepening ${analysis?.needsImprovement?.length || 0} partial skills to reach the target role requirements.`,
      );
    } finally {
      setAiLoading(false);
    }
  };

  // 1. Fetch available target roles from backend
  useEffect(() => {
    let active = true;

    async function loadRoles() {
      if (isLiveAuthenticated) {
        try {
          const roleList = await careerService.searchRoles();
          if (!active) return;
          if (Array.isArray(roleList) && roleList.length > 0) {
            setRoles(roleList);
            if (!targetRoleId) {
              setTargetRoleId(String(roleList[0].id));
            }
          }
        } catch (err) {
          console.warn('Could not fetch roles for transition from backend:', err?.message);
        }
      } else if (import.meta.env.DEV && isFixtureMode) {
        try {
          const { getCareerRolesFixture } = await import('../services/domainAdapters');
          if (!active) return;
          const fixtureRoles = getCareerRolesFixture();
          setRoles(fixtureRoles);
          if (!targetRoleId && fixtureRoles.length > 0) {
            setTargetRoleId(fixtureRoles[0].id);
          }
        } catch {
          // ignore
        }
      }
    }

    loadRoles();

    return () => {
      active = false;
    };
  }, [isLiveAuthenticated, isFixtureMode, targetRoleId]);

  // 2. Fetch transition analysis from backend for targetRoleId
  useEffect(() => {
    if (!targetRoleId) return;
    let active = true;

    async function loadAnalysis() {
      if (isLiveAuthenticated) {
        setLoading(true);
        setError(null);
        try {
          const res = await transitionService.getTransitionAnalysis(targetRoleId);
          if (!active) return;
          if (res) {
            // Backend TransitionAnalysisDto
            setAnalysis({
              overallReadinessPercent: Math.round(res.overallReadinessPercent || 0),
              estimatedTransitionMonths: res.estimatedTransitionMonths || 6,
              transferable: res.transferableSkills || [],
              needsImprovement: res.improvableSkills || [],
              missing: res.missingSkills || [],
              prioritizedGaps: [...(res.missingSkills || []), ...(res.improvableSkills || [])],
              guidanceSummary: res.guidanceSummary || '',
            });
          } else {
            setError('Backend returned empty transition analysis.');
          }
        } catch (err) {
          if (active) {
            setError(
              err?.message ||
                'Failed to load transition analysis from backend at http://localhost:9091.',
            );
          }
        } finally {
          if (active) setLoading(false);
        }
      } else if (import.meta.env.DEV && isFixtureMode) {
        try {
          const { computeSkillCoverage, getCareerRolesFixture } = await import(
            '../services/domainAdapters'
          );
          if (!active) return;
          const fixtureRoles = getCareerRolesFixture();
          const role = fixtureRoles.find((r) => r.id === targetRoleId) || fixtureRoles[0];
          if (role) {
            const coverage = computeSkillCoverage(profile.skills, role);
            setAnalysis({
              overallReadinessPercent: coverage.coveragePercent,
              estimatedTransitionMonths: 6,
              transferable: coverage.transferable,
              needsImprovement: coverage.needsImprovement,
              missing: coverage.missing,
              prioritizedGaps: coverage.prioritizedGaps,
              guidanceSummary: 'Deterministic local skill-coverage analysis.',
            });
          }
        } catch {
          // ignore
        }
      }
    }

    loadAnalysis();

    return () => {
      active = false;
    };
  }, [targetRoleId, isLiveAuthenticated, isFixtureMode, profile.skills, reloadKey]);

  const targetRole = roles.find((r) => String(r.id) === String(targetRoleId)) || roles[0] || null;

  const handleSetTargetAsGoal = async () => {
    if (!targetRole) return;
    try {
      await selectActiveGoal(targetRole.id);
      showToast({
        title: `Active goal updated: ${targetRole.title}`,
        description: 'Roadmap milestones aligned to your skill gaps.',
        tone: 'success',
      });
    } catch (err) {
      showToast({
        title: 'Failed to update goal',
        description: err?.message || 'Backend could not set goal.',
        tone: 'error',
      });
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <Badge tone={pathwayMode === 'ADVANCE' ? 'indigo' : 'teal'} icon={pathwayMode === 'ADVANCE' ? TrendingUp : GitBranch}>
            {pathwayMode === 'ADVANCE' ? 'Advance My Career Pathway' : 'Switch My Career Pathway'}
          </Badge>
          <h1 className="mt-2 text-2xl font-extrabold text-slate-950 sm:text-3xl">
            Career Transition & Advancement Skill-Gap Analysis
          </h1>
          <p className="mt-1 text-sm text-slate-600">
            Both professional journeys share NaviPath AI's deterministic skill-coverage engine comparing
            your explicit 0–4 skill ratings against target role requirements.
          </p>
        </div>

        <div className="inline-flex rounded-xl border border-slate-300 bg-white p-1" role="group" aria-label="Pathway mode">
          {[
            { id: 'SWITCH', label: 'Switch Career' },
            { id: 'ADVANCE', label: 'Advance Career' },
          ].map((mode) => (
            <button
              key={mode.id}
              type="button"
              onClick={() => setPathwayMode(mode.id)}
              aria-pressed={pathwayMode === mode.id}
              className={`rounded-lg px-3.5 py-2 text-xs font-semibold ${
                pathwayMode === mode.id
                  ? 'bg-slate-900 text-white shadow-sm'
                  : 'text-slate-700 hover:bg-slate-100'
              }`}
            >
              {mode.label}
            </button>
          ))}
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

      {/* Role Selection Controls */}
      <Card className="grid gap-4 sm:grid-cols-2">
        <div className="flex flex-col gap-1.5">
          <label htmlFor="current-role" className="text-sm font-semibold text-slate-900">
            Current role or background
          </label>
          <input
            id="current-role"
            type="text"
            value={currentRole}
            onChange={(e) => setCurrentRole(e.target.value)}
            className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm text-slate-900 focus:border-sky-600 focus:outline-none focus:ring-2 focus:ring-sky-600/20"
          />
        </div>

        <SelectField
          id="target-role"
          label="Target career role"
          value={targetRoleId || ''}
          onChange={(e) => setTargetRoleId(e.target.value)}
          options={roles.map((r) => ({
            value: String(r.id),
            label: `${r.title} (${r.sectorName || r.sector || 'General'})`,
          }))}
          placeholder={roles.length === 0 ? 'Loading target roles...' : ''}
        />
      </Card>

      {/* Analysis Metrics */}
      {analysis ? (
        <div className="grid gap-6 lg:grid-cols-3">
          {/* Readiness Chart & Action */}
          <Card className="flex flex-col items-center justify-between space-y-4 p-6 text-center">
            <div className="w-full">
              <h2 className="text-base font-bold text-slate-950">Skill-Coverage Readiness</h2>
              <p className="mt-1 text-xs text-slate-600">
                Percentage of required competency points demonstrated.
              </p>
            </div>

            <ReadinessDonutChart
              percentage={analysis.overallReadinessPercent}
              roleTitle={targetRole?.title || 'Target Role'}
            />

            <div className="w-full space-y-2 border-t border-slate-100 pt-3 text-xs text-slate-600">
              <div className="flex justify-between">
                <span>Estimated Timeline:</span>
                <strong className="text-slate-900">
                  {analysis.estimatedTransitionMonths} months
                </strong>
              </div>
              <div className="flex justify-between">
                <span>Transferable Skills:</span>
                <strong className="text-teal-700">{analysis.transferable.length} verified</strong>
              </div>
              <div className="flex justify-between">
                <span>Priority Gaps:</span>
                <strong className="text-amber-800">{analysis.prioritizedGaps.length} skills</strong>
              </div>
            </div>

            <Button
              variant="teal"
              icon={Target}
              onClick={handleSetTargetAsGoal}
              className="w-full"
            >
              {activeGoalId === targetRoleId ? 'Active Career Goal' : 'Set as My Active Goal'}
            </Button>

            <div className="border-t border-slate-100 pt-3 space-y-2">
              <Button
                variant="outline"
                size="sm"
                icon={Sparkles}
                onClick={handleExplainWithAi}
                loading={aiLoading}
                className="w-full"
              >
                Explain Pathway with AI
              </Button>

              {aiExplanation ? (
                <div className="rounded-xl border border-indigo-200 bg-indigo-50/80 p-3 text-xs text-indigo-950 space-y-1.5">
                  <div className="flex items-center gap-1.5 font-bold text-indigo-900">
                    <Sparkles className="h-3.5 w-3.5 text-indigo-700" aria-hidden="true" />
                    <span>{aiError ? 'Deterministic Guidance' : 'AI Pathway Explanation'}</span>
                  </div>
                  <p className="leading-relaxed text-slate-700">{aiExplanation}</p>
                  {aiError ? (
                    <p className="text-[11px] text-amber-800 italic">
                      Note: AI service offline; rendered deterministic skill-gap fallback.
                    </p>
                  ) : null}
                </div>
              ) : null}
            </div>
          </Card>

          {/* Tri-Category Skill Breakdown (Transferable, Needs Improvement, Missing) */}
          <Card className="space-y-4 lg:col-span-2">
            <div>
              <h2 className="text-base font-bold text-slate-950">Categorized Skill-Gap Inventory</h2>
              <p className="mt-1 text-xs text-slate-600">
                Transparently groups target skills into Transferable, Improvable, and Missing without
                inferring unverified expertise from job titles alone.
              </p>
            </div>

            <div className="space-y-4">
              {/* Transferable Skills */}
              <div>
                <h3 className="flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-teal-800">
                  <CheckCircle2 className="h-4 w-4" aria-hidden="true" />
                  <span>Transferable Skills ({analysis.transferable.length})</span>
                </h3>
                {analysis.transferable.length === 0 ? (
                  <p className="mt-1 text-xs text-slate-500 italic">
                    None yet meet target role proficiency.
                  </p>
                ) : (
                  <div className="mt-2 grid gap-2 sm:grid-cols-2">
                    {analysis.transferable.map((s, idx) => (
                      <div
                        key={idx}
                        className="rounded-xl border border-teal-200 bg-teal-50/60 p-3 text-xs text-teal-950"
                      >
                        <p className="font-semibold">{formatSkillName(s.skillName || s.skillId)}</p>
                        <p className="mt-0.5 text-slate-600">
                          Your level: {s.currentProficiency ?? s.userLevel ?? 0} · Target:{' '}
                          {s.requiredProficiency ?? s.targetLevel ?? 0}
                        </p>
                      </div>
                    ))}
                  </div>
                )}
              </div>

              {/* Needs Improvement */}
              <div>
                <h3 className="flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-amber-800">
                  <AlertCircle className="h-4 w-4" aria-hidden="true" />
                  <span>Needs Improvement ({analysis.needsImprovement.length})</span>
                </h3>
                {analysis.needsImprovement.length === 0 ? (
                  <p className="mt-1 text-xs text-slate-500 italic">No partial gaps identified.</p>
                ) : (
                  <div className="mt-2 grid gap-2 sm:grid-cols-2">
                    {analysis.needsImprovement.map((s, idx) => (
                      <div
                        key={idx}
                        className="rounded-xl border border-amber-200 bg-amber-50/60 p-3 text-xs text-amber-950"
                      >
                        <p className="font-semibold">{formatSkillName(s.skillName || s.skillId)}</p>
                        <p className="mt-0.5 text-slate-600">
                          Your level: {s.currentProficiency ?? s.userLevel ?? 0} · Target:{' '}
                          {s.requiredProficiency ?? s.targetLevel ?? 0}
                        </p>
                      </div>
                    ))}
                  </div>
                )}
              </div>

              {/* Missing Skills */}
              <div>
                <h3 className="flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-red-800">
                  <Info className="h-4 w-4" aria-hidden="true" />
                  <span>Missing Skills ({analysis.missing.length})</span>
                </h3>
                {analysis.missing.length === 0 ? (
                  <p className="mt-1 text-xs text-slate-500 italic">No completely missing skills.</p>
                ) : (
                  <div className="mt-2 grid gap-2 sm:grid-cols-2">
                    {analysis.missing.map((s, idx) => (
                      <div
                        key={idx}
                        className="rounded-xl border border-red-200 bg-red-50/60 p-3 text-xs text-red-950"
                      >
                        <p className="font-semibold">{formatSkillName(s.skillName || s.skillId)}</p>
                        <p className="mt-0.5 text-slate-600">
                          Target level: {s.requiredProficiency ?? s.targetLevel ?? 0} (Not yet recorded)
                        </p>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          </Card>
        </div>
      ) : null}
    </div>
  );
}
