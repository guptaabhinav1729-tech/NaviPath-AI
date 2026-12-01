import { Link, useNavigate } from 'react-router-dom';
import {
  ArrowRight,
  Award,
  BookOpen,
  Compass,
  GitBranch,
  Layers,
  ShieldCheck,
  Sparkles,
  TrendingUp,
  Users,
} from 'lucide-react';
import { JOURNEY_LIST } from '../constants/journeys';
import { CAREER_SECTORS } from '../constants/skills';
import { ROUTES } from '../constants/routes';
import { useAuth } from '../hooks/useAuth';
import { usePageTitle } from '../hooks/usePageTitle';
import { Badge, Button, Card } from '../components/ui';

export function LandingPage() {
  usePageTitle('From Career Confusion to Career Execution');
  const { isAuthenticated, setSelectedJourney } = useAuth();
  const navigate = useNavigate();

  const handleJourneyAction = (journeyId) => {
    setSelectedJourney(journeyId);
    if (isAuthenticated) {
      navigate(`${ROUTES.ONBOARDING}?journey=${journeyId}`);
    } else {
      navigate(`${ROUTES.REGISTER}?journey=${journeyId}`);
    }
  };

  return (
    <div className="space-y-16 pb-16">
      {/* Hero Section */}
      <section className="border-b border-slate-200 bg-white">
        <div className="mx-auto max-w-7xl px-4 py-12 sm:px-6 sm:py-16 lg:py-20">
          <div className="max-w-3xl space-y-6">
            <Badge tone="sky" icon={Compass}>
              Multidisciplinary Career Execution Platform
            </Badge>

            <h1 className="text-3xl font-extrabold tracking-tight text-slate-950 sm:text-5xl">
              From Career Confusion to Career Execution
            </h1>

            <p className="text-base leading-relaxed text-slate-700 sm:text-lg">
              NaviPath AI guides students, career explorers, and working professionals across nine
              multidisciplinary sectors—combining deterministic profiling, RIASEC exploration,
              transparent skill-gap analysis, curated learning resources, and persistent Career
              Passport tracking under one unified account.
            </p>

            <div className="flex flex-wrap items-center gap-3 pt-2">
              <Button
                variant="primary"
                size="lg"
                icon={Compass}
                onClick={() => handleJourneyAction('DISCOVER')}
              >
                Discover My Career
              </Button>
              <Button
                variant="teal"
                size="lg"
                icon={GitBranch}
                onClick={() => handleJourneyAction('SWITCH')}
              >
                Switch My Career
              </Button>
              <Button
                variant="secondary"
                size="lg"
                icon={TrendingUp}
                onClick={() => handleJourneyAction('ADVANCE')}
              >
                Advance My Career
              </Button>
            </div>

            <div className="flex flex-wrap items-center gap-4 pt-2 text-sm text-slate-600">
              <Link to={ROUTES.LOGIN} className="font-semibold text-sky-800 hover:underline">
                Already have an account? Log in
              </Link>
              <span aria-hidden="true">·</span>
              <Link to={ROUTES.REGISTER} className="font-semibold text-slate-800 hover:underline">
                Create a free account
              </Link>
            </div>
          </div>
        </div>
      </section>

      {/* Three Career Journey Entry Points */}
      <section aria-labelledby="journeys-heading" className="mx-auto max-w-7xl px-4 sm:px-6">
        <div className="mb-8 max-w-2xl">
          <h2 id="journeys-heading" className="text-2xl font-bold text-slate-950 sm:text-3xl">
            Three Entry Journeys. One Unified Account.
          </h2>
          <p className="mt-2 text-sm text-slate-600 sm:text-base">
            Choose the entry path that matches where you are today. Your selection carries directly
            into onboarding and your workspace.
          </p>
        </div>

        <div className="grid gap-6 md:grid-cols-3">
          {JOURNEY_LIST.map((journey) => (
            <Card key={journey.id} className="flex flex-col justify-between">
              <div className="space-y-4">
                <div className="flex items-center justify-between gap-2">
                  <Badge tone={journey.badgeTone}>{journey.audience}</Badge>
                </div>
                <h3 className="text-xl font-bold text-slate-950">{journey.title}</h3>
                <p className="text-sm text-slate-700">{journey.description}</p>
                <ol className="space-y-2 border-t border-slate-100 pt-4 text-xs text-slate-700">
                  {journey.steps.map((step, index) => (
                    <li key={step} className="flex items-start gap-2">
                      <span className="mt-0.5 inline-flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-slate-100 font-bold text-slate-800">
                        {index + 1}
                      </span>
                      <span>{step}</span>
                    </li>
                  ))}
                </ol>
              </div>

              <div className="mt-6 pt-2">
                <Button
                  variant={journey.id === 'DISCOVER' ? 'primary' : journey.id === 'SWITCH' ? 'teal' : 'secondary'}
                  className="w-full"
                  onClick={() => handleJourneyAction(journey.id)}
                >
                  <span>{journey.title}</span>
                  <ArrowRight className="h-4 w-4" aria-hidden="true" />
                </Button>
              </div>
            </Card>
          ))}
        </div>
      </section>

      {/* Platform Capabilities */}
      <section aria-labelledby="capabilities-heading" className="mx-auto max-w-7xl px-4 sm:px-6">
        <div className="mb-8 max-w-2xl">
          <h2 id="capabilities-heading" className="text-2xl font-bold text-slate-950 sm:text-3xl">
            Explainable Guidance Built on Deterministic Foundations
          </h2>
          <p className="mt-2 text-sm text-slate-600 sm:text-base">
            Every recommendation, skill-gap percentage, and resource list separates inspectable rules
            from contextual AI explanations—never guessing skills from job titles alone.
          </p>
        </div>

        <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
          <Card className="space-y-3">
            <div className="inline-flex h-10 w-10 items-center justify-center rounded-xl bg-sky-50 text-sky-800">
              <Compass className="h-5 w-5" aria-hidden="true" />
            </div>
            <h3 className="text-lg font-bold text-slate-950">Career Discovery & RIASEC</h3>
            <p className="text-sm text-slate-700">
              Combine a 60-item Holland Code (RIASEC) exploratory inventory with six profile dimensions.
              Compare roles across separate Interest Compatibility, Skill Readiness, and Pathway
              Feasibility indicators.
            </p>
          </Card>

          <Card className="space-y-3">
            <div className="inline-flex h-10 w-10 items-center justify-center rounded-xl bg-teal-50 text-teal-800">
              <GitBranch className="h-5 w-5" aria-hidden="true" />
            </div>
            <h3 className="text-lg font-bold text-slate-950">Career Transition & Advancement</h3>
            <p className="text-sm text-slate-700">
              Benchmark your explicit 0–4 self-reported skill inventory against target roles to isolate
              Transferable Skills, Skills Requiring Improvement, and Missing prerequisites—with honest
              requirement-coverage indicators.
            </p>
          </Card>

          <Card className="space-y-3">
            <div className="inline-flex h-10 w-10 items-center justify-center rounded-xl bg-indigo-50 text-indigo-800">
              <BookOpen className="h-5 w-5" aria-hidden="true" />
            </div>
            <h3 className="text-lg font-bold text-slate-950">Verified Learning Hub</h3>
            <p className="text-sm text-slate-700">
              Explore curated official documentation, courses, and programs filtered by skill, level,
              pricing category, and provider. Unknown prices or durations are always shown transparently.
            </p>
          </Card>

          <Card className="space-y-3">
            <div className="inline-flex h-10 w-10 items-center justify-center rounded-xl bg-sky-50 text-sky-800">
              <Layers className="h-5 w-5" aria-hidden="true" />
            </div>
            <h3 className="text-lg font-bold text-slate-950">Structured Career Roadmaps</h3>
            <p className="text-sm text-slate-700">
              Follow prerequisite-ordered phases linking required skills, learning resources, and
              applied practical projects tied directly to your active career goal.
            </p>
          </Card>

          <Card className="space-y-3">
            <div className="inline-flex h-10 w-10 items-center justify-center rounded-xl bg-teal-50 text-teal-800">
              <Award className="h-5 w-5" aria-hidden="true" />
            </div>
            <h3 className="text-lg font-bold text-slate-950">Career Passport</h3>
            <p className="text-sm text-slate-700">
              Keep a structured execution record that clearly distinguishes self-reported proficiency,
              manual learning completions, and practical project demonstrations.
            </p>
          </Card>

          <Card className="space-y-3">
            <div className="inline-flex h-10 w-10 items-center justify-center rounded-xl bg-slate-100 text-slate-800">
              <Sparkles className="h-5 w-5" aria-hidden="true" />
            </div>
            <h3 className="text-lg font-bold text-slate-950">Server-Mediated AI Clarity</h3>
            <p className="text-sm text-slate-700">
              Contextual AI explanations clarify deterministic analysis without exposing API keys or
              bypassing catalog verification—gracefully falling back to rule-based rationale whenever
              unavailable.
            </p>
          </Card>
        </div>
      </section>

      {/* Multidisciplinary Coverage + Mentorship Coming Soon */}
      <section className="mx-auto grid max-w-7xl gap-6 px-4 sm:px-6 lg:grid-cols-2">
        <Card className="space-y-4">
          <div className="flex items-center gap-2">
            <ShieldCheck className="h-5 w-5 text-sky-700" aria-hidden="true" />
            <h2 className="text-xl font-bold text-slate-950">Nine Multidisciplinary Career Sectors</h2>
          </div>
          <p className="text-sm text-slate-700">
            NaviPath AI is built for diverse academic and professional ambitions—not limited to software
            alone:
          </p>
          <ul className="flex flex-wrap gap-2">
            {CAREER_SECTORS.map((sector) => (
              <li key={sector}>
                <Badge tone="slate">{sector}</Badge>
              </li>
            ))}
          </ul>
        </Card>

        <Card className="flex flex-col justify-between space-y-4 border-indigo-200 bg-indigo-50/40">
          <div className="space-y-3">
            <div className="flex items-center justify-between gap-2">
              <span className="inline-flex items-center gap-2 font-bold text-indigo-950">
                <Users className="h-5 w-5 text-indigo-700" aria-hidden="true" />
                Mentorship Program
              </span>
              <Badge tone="indigo">Coming Soon</Badge>
            </div>
            <h2 className="text-xl font-bold text-slate-950">
              Human Mentorship Preview — Safeguarded Before Launch
            </h2>
            <p className="text-sm text-slate-700">
              Future phases will introduce opt-in career mentor guidance with verified credentials and
              safeguarding controls for student learners. No bookings, fees, or unverified mentor
              profiles are displayed in v1.
            </p>
          </div>
          <div>
            <Link
              to={ROUTES.MENTORSHIP}
              className="inline-flex min-h-11 items-center gap-2 rounded-xl border border-indigo-300 bg-white px-4 py-2 text-sm font-semibold text-indigo-900 hover:bg-indigo-50"
            >
              Read Mentorship Roadmap & Safeguarding Principles
              <ArrowRight className="h-4 w-4" aria-hidden="true" />
            </Link>
          </div>
        </Card>
      </section>

      {/* Bottom CTA */}
      <section aria-labelledby="cta-heading" className="mx-auto max-w-7xl px-4 sm:px-6">
        <Card className="border-slate-800 bg-slate-900 text-white">
          <div className="flex flex-col justify-between gap-6 md:flex-row md:items-center">
            <div className="max-w-2xl space-y-2">
              <h2 id="cta-heading" className="text-2xl font-bold">
                Ready to move from exploration to structured execution?
              </h2>
              <p className="text-sm text-slate-300">
                Create one unified NaviPath AI account or sign in to resume your journey, assessment,
                skill gaps, and Career Passport.
              </p>
            </div>
            <div className="flex flex-wrap gap-3">
              <Link
                to={ROUTES.REGISTER}
                className="inline-flex min-h-12 items-center justify-center rounded-xl bg-sky-600 px-5 py-3 text-sm font-semibold text-white hover:bg-sky-500"
              >
                Create Account
              </Link>
              <Link
                to={ROUTES.LOGIN}
                className="inline-flex min-h-12 items-center justify-center rounded-xl border border-slate-500 bg-slate-800 px-5 py-3 text-sm font-semibold text-white hover:bg-slate-700"
              >
                Sign In
              </Link>
            </div>
          </div>
        </Card>
      </section>
    </div>
  );
}
