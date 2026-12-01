import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  CheckCircle2,
  Compass,
  GitCompare,
  RefreshCw,
  Search,
  Sparkles,
  Target,
} from 'lucide-react';
import { CAREER_SECTORS, SUPPORT_TIER_META } from '../constants/skills';
import { ROUTES } from '../constants/routes';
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
  ModalDialog,
  ProgressBar,
  SelectField,
} from '../components/ui';

export function DiscoveryPage() {
  usePageTitle('Career Discovery');
  const { showToast } = useToast();
  const { isLiveAuthenticated, isFixtureMode } = useAuth();
  const {
    profile,
    riasecResult,
    activeGoalId,
    selectActiveGoal,
    comparisonIds,
    toggleComparisonRole,
  } = useJourney();

  const [sectorFilter, setSectorFilter] = useState('ALL');
  const [domainQuery, setDomainQuery] = useState('');
  const [selectedRoleDetail, setSelectedRoleDetail] = useState(null);
  const [rawRoles, setRawRoles] = useState([]);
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
          const [matchesRes, rolesRes] = await Promise.allSettled([
            careerService.getCareerMatches(),
            careerService.searchRoles(),
          ]);
          if (!active) return;
          if (matchesRes.status === 'fulfilled' && Array.isArray(matchesRes.value) && matchesRes.value.length > 0) {
            const mapped = matchesRes.value.map((m) => ({
              id: String(m.roleId),
              title: m.roleTitle,
              sector: m.sectorName,
              domain: m.domainName,
              supportTier: m.supportTier || 'FULLY_SUPPORTED',
              primaryHollandCode: m.primaryHollandCode,
              interestCompatibility: Math.round(m.interestCompatibility || 0),
              skillReadiness: Math.round(m.skillReadiness || 0),
              pathwayFeasibility:
                typeof m.pathwayFeasibility === 'number'
                  ? m.pathwayFeasibility >= 60
                    ? 'High'
                    : 'Moderate'
                  : m.pathwayFeasibility || 'Moderate',
              rationale: m.matchRationale || `${m.matchedSkillsCount || 0} skills matched, ${m.missingSkillsCount || 0} gaps.`,
              summary: m.matchRationale || '',
              weeklyEffortRange: '8–12 hrs/wk',
              requiredSkills: [],
            }));
            setRawRoles(mapped);
          } else if (rolesRes.status === 'fulfilled' && Array.isArray(rolesRes.value) && rolesRes.value.length > 0) {
            const mapped = rolesRes.value.map((r) => ({
              id: String(r.id),
              title: r.title,
              sector: r.sectorName,
              domain: r.domainName,
              supportTier: r.supportTier || 'FULLY_SUPPORTED',
              primaryHollandCode: null,
              interestCompatibility: null,
              skillReadiness: null,
              pathwayFeasibility: 'Moderate',
              rationale: `${r.domainName} (${r.sectorName})`,
              summary: `${r.domainName} (${r.sectorName})`,
              weeklyEffortRange: '8–12 hrs/wk',
              requiredSkills: [],
            }));
            setRawRoles(mapped);
          } else {
            setError(
              'Failed to retrieve career roles from backend at http://localhost:9091. Please ensure the Spring Boot application is running.',
            );
          }
        } catch (err) {
          if (active) setError(err?.message || 'Error fetching career roles from backend.');
        } finally {
          if (active) setLoading(false);
        }
      } else if (import.meta.env.DEV && isFixtureMode) {
        try {
          const { computeDiscoveryRecommendations } = await import('../services/domainAdapters');
          if (!active) return;
          setRawRoles(computeDiscoveryRecommendations({ profile, riasecResult }));
        } catch {
          // ignore in fixture mode
        }
      }
    }

    loadRoles();

    return () => {
      active = false;
    };
  }, [isLiveAuthenticated, isFixtureMode, profile, riasecResult, reloadKey]);

  const filteredRoles = useMemo(() => {
    const q = domainQuery.trim().toLowerCase();
    return rawRoles
      .filter((role) => (sectorFilter === 'ALL' ? true : role.sector === sectorFilter))
      .filter((role) => {
        if (!q) return true;
        return (
          role.title.toLowerCase().includes(q) ||
          role.domain.toLowerCase().includes(q) ||
          role.sector.toLowerCase().includes(q) ||
          (role.summary && role.summary.toLowerCase().includes(q))
        );
      })
      .sort((a, b) => {
        const aScore = a.interestCompatibility ?? a.skillReadiness ?? -1;
        const bScore = b.interestCompatibility ?? b.skillReadiness ?? -1;
        return bScore - aScore;
      });
  }, [rawRoles, sectorFilter, domainQuery]);

  const comparedRoles = useMemo(
    () => rawRoles.filter((r) => comparisonIds.includes(r.id)),
    [rawRoles, comparisonIds],
  );

  const handleSetActiveGoal = async (role) => {
    try {
      await selectActiveGoal(role.id);
      showToast({
        title: `Active goal set: ${role.title}`,
        description: 'Your roadmap and Career Passport now reflect this goal.',
        tone: 'success',
      });
    } catch (err) {
      showToast({
        title: 'Failed to update active goal',
        description: err?.message || 'Backend could not set goal.',
        tone: 'error',
      });
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <Badge tone="sky" icon={Compass}>
            Multidisciplinary Career Exploration
          </Badge>
          <h1 className="mt-2 text-2xl font-extrabold text-slate-950 sm:text-3xl">
            Career Discovery & Role Comparison
          </h1>
          <p className="mt-1 text-sm text-slate-600">
            Explore careers across 9 sectors with separate Interest Compatibility, Skill Readiness,
            and Pathway Feasibility indicators—never opaque composite success scores.
          </p>
        </div>

        {!riasecResult ? (
          <Link
            to={ROUTES.ASSESSMENT}
            className="inline-flex min-h-11 items-center gap-2 rounded-xl border border-sky-300 bg-sky-50 px-4 py-2 text-sm font-semibold text-sky-900 hover:bg-sky-100"
          >
            Complete RIASEC to score Interest Compatibility
          </Link>
        ) : (
          <Badge tone="teal">RIASEC Profile Active: {riasecResult.hollandCode}</Badge>
        )}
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

      {/* Filters inside semantic <search> */}
      <Card>
        <search>
          <form
            onSubmit={(e) => e.preventDefault()}
            className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3"
          >
            <div className="flex flex-col gap-1.5">
              <label htmlFor="discovery-search" className="text-sm font-semibold text-slate-900">
                Search roles or domains
              </label>
              <div className="relative">
                <Search
                  className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400"
                  aria-hidden="true"
                />
                <input
                  id="discovery-search"
                  type="search"
                  value={domainQuery}
                  onChange={(e) => setDomainQuery(e.target.value)}
                  placeholder="e.g. Data, Healthcare, Systems..."
                  className="w-full rounded-xl border border-slate-300 bg-white py-2 pl-10 pr-3 text-sm text-slate-900 placeholder:text-slate-400 focus:border-sky-600 focus:outline-none focus:ring-2 focus:ring-sky-600/20"
                />
              </div>
            </div>

            <SelectField
              id="discovery-sector-filter"
              label="Filter by Sector"
              value={sectorFilter}
              onChange={(e) => setSectorFilter(e.target.value)}
              options={[
                { value: 'ALL', label: 'All Nine Career Sectors' },
                ...CAREER_SECTORS.map((s) => ({ value: s, label: s })),
              ]}
              placeholder=""
            />

            <div className="flex items-end justify-between gap-2">
              <p className="text-xs text-slate-500">
                Showing <strong>{filteredRoles.length}</strong> available roles
                {comparisonIds.length > 0 ? ` · ${comparisonIds.length}/3 in comparison` : ''}
              </p>
              {comparisonIds.length > 0 ? (
                <Button
                  size="sm"
                  variant="outline"
                  onClick={() => comparisonIds.forEach((id) => toggleComparisonRole(id))}
                >
                  Clear comparison
                </Button>
              ) : null}
            </div>
          </form>
        </search>
      </Card>

      {/* Side-by-side Role Comparison Table (up to 3 roles) */}
      {comparedRoles.length > 0 ? (
        <Card className="space-y-3">
          <div className="flex items-center justify-between">
            <h2 className="flex items-center gap-2 text-lg font-bold text-slate-950">
              <GitCompare className="h-5 w-5 text-sky-700" aria-hidden="true" />
              <span>Side-by-Side Role Comparison ({comparedRoles.length}/3)</span>
            </h2>
          </div>

          <div className="overflow-x-auto rounded-xl border border-slate-200" tabIndex={0}>
            <table className="min-w-full divide-y divide-slate-200 text-left text-xs">
              <caption className="sr-only">Side-by-side comparison of selected career roles</caption>
              <thead className="bg-slate-50 text-slate-600">
                <tr>
                  <th scope="col" className="px-4 py-3 font-semibold">Evaluation Metric</th>
                  {comparedRoles.map((r) => (
                    <th key={r.id} scope="col" className="px-4 py-3 font-bold text-slate-950">
                      {r.title}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200 bg-white">
                <tr>
                  <th scope="row" className="px-4 py-2.5 font-semibold text-slate-900">Sector</th>
                  {comparedRoles.map((r) => (
                    <td key={r.id} className="px-4 py-2.5 text-slate-700">{r.sector}</td>
                  ))}
                </tr>
                <tr>
                  <th scope="row" className="px-4 py-2.5 font-semibold text-slate-900">Support Tier</th>
                  {comparedRoles.map((r) => (
                    <td key={r.id} className="px-4 py-2.5">{SUPPORT_TIER_META[r.supportTier]?.label}</td>
                  ))}
                </tr>
                <tr>
                  <th scope="row" className="px-4 py-2.5 font-semibold text-slate-900">Interest Compatibility</th>
                  {comparedRoles.map((r) => (
                    <td key={r.id} className="tabular-nums px-4 py-2.5 font-semibold">
                      {r.interestCompatibility !== null ? `${r.interestCompatibility}%` : 'Withheld / Pending RIASEC'}
                    </td>
                  ))}
                </tr>
                <tr>
                  <th scope="row" className="px-4 py-2.5 font-semibold text-slate-900">Skill Readiness</th>
                  {comparedRoles.map((r) => (
                    <td key={r.id} className="tabular-nums px-4 py-2.5 font-semibold">
                      {r.skillReadiness !== null ? `${r.skillReadiness}%` : 'Withheld'}
                    </td>
                  ))}
                </tr>
                <tr>
                  <th scope="row" className="px-4 py-2.5 font-semibold text-slate-900">Weekly Effort</th>
                  {comparedRoles.map((r) => (
                    <td key={r.id} className="px-4 py-2.5 text-slate-700">{r.weeklyEffortRange}</td>
                  ))}
                </tr>
                <tr>
                  <th scope="row" className="px-4 py-2.5 font-semibold text-slate-900">Action</th>
                  {comparedRoles.map((r) => (
                    <td key={r.id} className="px-4 py-2.5">
                      <Button
                        size="sm"
                        variant={activeGoalId === r.id ? 'teal' : 'outline'}
                        onClick={() => handleSetActiveGoal(r)}
                      >
                        {activeGoalId === r.id ? 'Active Goal' : 'Set as Active Goal'}
                      </Button>
                    </td>
                  ))}
                </tr>
              </tbody>
            </table>
          </div>
        </Card>
      ) : null}

      {/* Career Cards */}
      {filteredRoles.length === 0 && !loading ? (
        <EmptyState
          title="No careers match the current filters"
          description="Try clearing your search term or switching back to all nine sectors."
          action={
            <Button
              variant="outline"
              onClick={() => {
                setSectorFilter('ALL');
                setDomainQuery('');
              }}
            >
              Reset Filters
            </Button>
          }
        />
      ) : (
        <div className="grid gap-5 md:grid-cols-2 lg:grid-cols-3">
          {filteredRoles.map((role) => {
            const isComparing = comparisonIds.includes(role.id);
            const isActiveGoal = activeGoalId === role.id;
            const tierMeta = SUPPORT_TIER_META[role.supportTier] || SUPPORT_TIER_META.FULLY_SUPPORTED;

            return (
              <Card key={role.id} className="flex flex-col justify-between space-y-4">
                <div className="space-y-3">
                  <div className="flex flex-wrap items-center justify-between gap-1.5">
                    <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">
                      {role.sector}
                    </span>
                    <Badge tone={role.supportTier === 'FULLY_SUPPORTED' ? 'teal' : 'slate'}>
                      {tierMeta.label}
                    </Badge>
                  </div>

                  <div>
                    <h3 className="text-lg font-bold text-slate-950">{role.title}</h3>
                    <p className="text-xs font-medium text-slate-600">{role.domain}</p>
                  </div>

                  <p className="line-clamp-2 text-xs text-slate-600">{role.summary}</p>

                  {/* Independent Tri-Indicator Progress Bars (NFR-A11Y-001) */}
                  <div className="space-y-2.5 pt-1">
                    <ProgressBar
                      label="Interest Compatibility"
                      value={role.interestCompatibility ?? 0}
                      tone="sky"
                      ariaLabel={`Interest compatibility with ${role.title}: ${
                        role.interestCompatibility !== null
                          ? `${role.interestCompatibility}%`
                          : 'Withheld until RIASEC is taken'
                      }`}
                    />

                    <ProgressBar
                      label="Skill Readiness"
                      value={role.skillReadiness ?? 0}
                      tone="teal"
                      ariaLabel={`Skill readiness for ${role.title}: ${
                        role.skillReadiness !== null ? `${role.skillReadiness}%` : 'Withheld'
                      }`}
                    />

                    <div className="flex items-center justify-between text-xs text-slate-600">
                      <span>Pathway Feasibility</span>
                      <span className="font-semibold text-slate-900">{role.pathwayFeasibility}</span>
                    </div>
                  </div>

                  {role.rationale ? (
                    <p className="rounded-lg bg-slate-50 p-2.5 text-xs text-slate-700">
                      <strong>Match breakdown:</strong> {role.rationale}
                    </p>
                  ) : null}
                </div>

                {/* Actions */}
                <div className="flex flex-wrap items-center justify-between gap-2 border-t border-slate-100 pt-3">
                  <Button
                    size="sm"
                    variant={isComparing ? 'primary' : 'outline'}
                    icon={GitCompare}
                    onClick={() => toggleComparisonRole(role.id)}
                    aria-pressed={isComparing}
                  >
                    {isComparing ? 'Comparing' : 'Compare'}
                  </Button>

                  <div className="flex items-center gap-2">
                    <Button
                      size="sm"
                      variant="outline"
                      onClick={() => setSelectedRoleDetail(role)}
                    >
                      Details
                    </Button>

                    <Button
                      size="sm"
                      variant={isActiveGoal ? 'teal' : 'primary'}
                      icon={isActiveGoal ? CheckCircle2 : Target}
                      onClick={() => handleSetActiveGoal(role)}
                    >
                      {isActiveGoal ? 'Active Goal' : 'Set as Goal'}
                    </Button>
                  </div>
                </div>
              </Card>
            );
          })}
        </div>
      )}

      {/* Role Details Native Dialog */}
      <ModalDialog
        isOpen={Boolean(selectedRoleDetail)}
        onClose={() => setSelectedRoleDetail(null)}
        title={selectedRoleDetail?.title || 'Career Role Details'}
        footer={
          <>
            <Button variant="outline" onClick={() => setSelectedRoleDetail(null)}>
              Close
            </Button>
            {selectedRoleDetail ? (
              <Button
                variant={activeGoalId === selectedRoleDetail.id ? 'teal' : 'primary'}
                icon={Target}
                onClick={() => {
                  handleSetActiveGoal(selectedRoleDetail);
                  setSelectedRoleDetail(null);
                }}
              >
                {activeGoalId === selectedRoleDetail.id ? 'Current Active Goal' : 'Set as Active Goal'}
              </Button>
            ) : null}
          </>
        }
      >
        {selectedRoleDetail ? (
          <div className="space-y-4 text-xs text-slate-700">
            <div>
              <p className="font-semibold text-slate-900">Sector & Domain:</p>
              <p>
                {selectedRoleDetail.sector} · {selectedRoleDetail.domain}
              </p>
            </div>
            <div>
              <p className="font-semibold text-slate-900">Summary:</p>
              <p className="mt-1 leading-relaxed">{selectedRoleDetail.summary}</p>
            </div>
            <div>
              <p className="font-semibold text-slate-900">Support Tier:</p>
              <p>{SUPPORT_TIER_META[selectedRoleDetail.supportTier]?.description}</p>
            </div>
            <div>
              <p className="font-semibold text-slate-900">Estimated Weekly Effort:</p>
              <p>{selectedRoleDetail.weeklyEffortRange}</p>
            </div>
          </div>
        ) : null}
      </ModalDialog>
    </div>
  );
}
