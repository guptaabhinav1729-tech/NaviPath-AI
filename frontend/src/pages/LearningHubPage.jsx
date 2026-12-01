import { useEffect, useMemo, useState } from 'react';
import {
  Bookmark,
  BookmarkCheck,
  BookOpen,
  CheckCircle2,
  ExternalLink,
  RefreshCw,
  Search,
} from 'lucide-react';
import { CANONICAL_SKILLS_CATALOG, formatSkillName } from '../constants/skills';
import { formatCatalogDuration, formatCatalogPrice } from '../utils/formatters';
import { learningService } from '../services/apiServices';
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
  SelectField,
} from '../components/ui';

export function LearningHubPage() {
  usePageTitle('Learning Hub');
  const { showToast } = useToast();
  const { isLiveAuthenticated, isFixtureMode } = useAuth();
  const skills = CANONICAL_SKILLS_CATALOG;

  const {
    bookmarkedResourceIds,
    toggleBookmarkResource,
    completedResourceIds,
    toggleCompletedResource,
  } = useJourney();

  const [rawResources, setRawResources] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [reloadKey, setReloadKey] = useState(0);

  const [query, setQuery] = useState('');
  const [skillFilter, setSkillFilter] = useState('ALL');
  const [levelFilter, setLevelFilter] = useState('ALL');
  const [pricingFilter, setPricingFilter] = useState('ALL');

  useEffect(() => {
    let active = true;

    async function loadResources() {
      if (isLiveAuthenticated) {
        setLoading(true);
        setError(null);
        try {
          const data = await learningService.getResources();
          if (!active) return;
          if (Array.isArray(data) && data.length > 0) {
            // Map backend LearningResourceDto:
            // { id, title, providerName, officialUrl, pricingType, difficultyLevel, estimatedHours, description, bookmarked, completed }
            const mapped = data.map((r) => ({
              id: String(r.id),
              title: r.title,
              provider: r.providerName || r.provider || 'Verified Provider',
              url: r.officialUrl || r.url || '#',
              level: r.difficultyLevel || r.level || 'ALL_LEVELS',
              pricingCategory: r.pricingType || r.pricingCategory || 'FREE',
              pricingNote: r.pricingNote || '',
              durationDisplay: r.estimatedHours ? `${r.estimatedHours} hrs` : 'Self-Paced',
              resourceType: r.resourceType || 'Documentation & Courses',
              skillIds: Array.isArray(r.skillIds) ? r.skillIds : [],
              description: r.description || '',
            }));
            setRawResources(mapped);
          } else {
            setError(
              'No learning resources returned from backend at http://localhost:9091. Verify backend service is running.',
            );
          }
        } catch (err) {
          if (active) setError(err?.message || 'Failed to fetch learning resources from backend.');
        } finally {
          if (active) setLoading(false);
        }
      } else if (import.meta.env.DEV && isFixtureMode) {
        try {
          const { getLearningCatalogFixture } = await import('../services/domainAdapters');
          if (!active) return;
          setRawResources(getLearningCatalogFixture());
        } catch {
          // ignore
        }
      }
    }

    loadResources();

    return () => {
      active = false;
    };
  }, [isLiveAuthenticated, isFixtureMode, reloadKey]);

  const filteredResources = useMemo(() => {
    const q = query.trim().toLowerCase();
    return rawResources
      .filter((r) => (skillFilter === 'ALL' ? true : r.skillIds && r.skillIds.includes(skillFilter)))
      .filter((r) => (levelFilter === 'ALL' ? true : r.level === levelFilter))
      .filter((r) => (pricingFilter === 'ALL' ? true : r.pricingCategory === pricingFilter))
      .filter((r) => {
        if (!q) return true;
        return (
          r.title.toLowerCase().includes(q) ||
          r.provider.toLowerCase().includes(q) ||
          (r.resourceType && r.resourceType.toLowerCase().includes(q))
        );
      });
  }, [rawResources, query, skillFilter, levelFilter, pricingFilter]);

  const handleToggleBookmark = async (resourceId, title) => {
    try {
      await toggleBookmarkResource(resourceId);
      const isBookmarked = bookmarkedResourceIds.includes(resourceId);
      showToast({
        title: isBookmarked ? 'Bookmark removed' : 'Resource bookmarked',
        description: title,
        tone: 'success',
      });
    } catch (err) {
      showToast({
        title: 'Bookmark failed',
        description: err?.message || 'Could not update bookmark on backend.',
        tone: 'error',
      });
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <Badge tone="sky" icon={BookOpen}>
            Curated Catalog · Official Links
          </Badge>
          <h1 className="mt-2 text-2xl font-extrabold text-slate-950 sm:text-3xl">
            Verified Learning Hub
          </h1>
          <p className="mt-1 text-sm text-slate-600">
            Browse curated official documentation, open courses, and verified learning references.
            Unknown pricing or durations are displayed explicitly rather than estimated.
          </p>
        </div>
        <div className="flex gap-2">
          <Badge tone="teal">Bookmarks: {bookmarkedResourceIds.length}</Badge>
          <Badge tone="indigo">Completed: {completedResourceIds.length}</Badge>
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

      {/* Search & Filters inside <search> */}
      <Card>
        <search>
          <form
            onSubmit={(e) => e.preventDefault()}
            className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5"
          >
            <div className="flex flex-col gap-1.5 lg:col-span-2">
              <label htmlFor="hub-search" className="text-sm font-semibold text-slate-900">
                Search title or provider
              </label>
              <div className="relative flex items-center">
                <Search
                  className="pointer-events-none absolute left-3.5 h-4 w-4 text-slate-500"
                  aria-hidden="true"
                />
                <input
                  id="hub-search"
                  type="search"
                  value={query}
                  onChange={(e) => setQuery(e.target.value)}
                  placeholder="e.g., SQL, Accessibility, Python, Statistics"
                  className="np-control min-h-12 w-full rounded-xl border border-slate-400 bg-white pl-10 pr-3.5 text-slate-950"
                />
              </div>
            </div>

            <SelectField
              id="hub-skill"
              label="Skill"
              value={skillFilter}
              onChange={(e) => setSkillFilter(e.target.value)}
              options={[
                { value: 'ALL', label: 'All skills' },
                ...skills.map((s) => ({ value: s.id, label: s.name })),
              ]}
              placeholder=""
            />

            <SelectField
              id="hub-level"
              label="Level"
              value={levelFilter}
              onChange={(e) => setLevelFilter(e.target.value)}
              options={[
                { value: 'ALL', label: 'All levels' },
                { value: 'BEGINNER', label: 'Beginner' },
                { value: 'INTERMEDIATE', label: 'Intermediate' },
                { value: 'ADVANCED', label: 'Advanced' },
                { value: 'ALL_LEVELS', label: 'All Levels' },
              ]}
              placeholder=""
            />

            <SelectField
              id="hub-pricing"
              label="Pricing"
              value={pricingFilter}
              onChange={(e) => setPricingFilter(e.target.value)}
              options={[
                { value: 'ALL', label: 'All pricing' },
                { value: 'FREE', label: 'Free' },
                { value: 'FREEMIUM', label: 'Freemium / Free tier' },
                { value: 'PAID', label: 'Paid / Subscription' },
              ]}
              placeholder=""
            />
          </form>
        </search>
      </Card>

      {/* Results Count & Reset */}
      <div className="flex items-center justify-between text-xs text-slate-600">
        <p>
          Showing <strong>{filteredResources.length}</strong> learning resources
        </p>
        {(query || skillFilter !== 'ALL' || levelFilter !== 'ALL' || pricingFilter !== 'ALL') ? (
          <Button
            size="sm"
            variant="outline"
            onClick={() => {
              setQuery('');
              setSkillFilter('ALL');
              setLevelFilter('ALL');
              setPricingFilter('ALL');
            }}
          >
            Reset Filters
          </Button>
        ) : null}
      </div>

      {/* Resources Grid */}
      {filteredResources.length === 0 && !loading ? (
        <EmptyState
          icon={BookOpen}
          title="No resources match the selected criteria"
          description="Try broadening your skill filter or search query."
        />
      ) : (
        <div className="grid gap-5 md:grid-cols-2 lg:grid-cols-3">
          {filteredResources.map((res) => {
            const isBookmarked = bookmarkedResourceIds.includes(res.id);
            const isCompleted = completedResourceIds.includes(res.id);

            return (
              <Card key={res.id} className="flex flex-col justify-between space-y-4">
                <div className="space-y-3">
                  <div className="flex flex-wrap items-center justify-between gap-1.5">
                    <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">
                      {res.provider}
                    </span>
                    <Badge tone={res.pricingCategory === 'FREE' ? 'teal' : 'slate'}>
                      {formatCatalogPrice(res.pricingCategory, res.pricingNote)}
                    </Badge>
                  </div>

                  <h3 className="text-base font-bold text-slate-950">
                    <a
                      href={res.url}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="inline-flex items-center gap-1.5 hover:text-sky-700 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-700"
                    >
                      <span>{res.title}</span>
                      <ExternalLink className="h-3.5 w-3.5 shrink-0 text-slate-400" aria-hidden="true" />
                    </a>
                  </h3>

                  <p className="line-clamp-2 text-xs text-slate-600">{res.description}</p>

                  <div className="flex flex-wrap gap-1 pt-1">
                    {res.skillIds && res.skillIds.map((skId) => (
                      <span
                        key={skId}
                        className="rounded-md bg-slate-100 px-2 py-0.5 text-[11px] font-medium text-slate-700"
                      >
                        {formatSkillName(skId)}
                      </span>
                    ))}
                  </div>

                  <div className="flex items-center justify-between border-t border-slate-100 pt-3 text-[11px] text-slate-500">
                    <span>Level: {res.level}</span>
                    <span>Duration: {formatCatalogDuration(res.durationDisplay)}</span>
                  </div>
                </div>

                <div className="flex items-center justify-between gap-2 border-t border-slate-100 pt-3">
                  <Button
                    size="sm"
                    variant={isBookmarked ? 'primary' : 'outline'}
                    icon={isBookmarked ? BookmarkCheck : Bookmark}
                    onClick={() => handleToggleBookmark(res.id, res.title)}
                  >
                    {isBookmarked ? 'Bookmarked' : 'Bookmark'}
                  </Button>

                  <Button
                    size="sm"
                    variant={isCompleted ? 'teal' : 'outline'}
                    icon={CheckCircle2}
                    onClick={() => toggleCompletedResource(res.id)}
                  >
                    {isCompleted ? 'Completed' : 'Mark Done'}
                  </Button>
                </div>
              </Card>
            );
          })}
        </div>
      )}
    </div>
  );
}
