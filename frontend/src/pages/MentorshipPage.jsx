import { Link } from 'react-router-dom';
import { CalendarClock, CheckCircle2, Lock, ShieldCheck, Sparkles, Users } from 'lucide-react';
import { ROUTES } from '../constants/routes';
import { useAuth } from '../hooks/useAuth';
import { usePageTitle } from '../hooks/usePageTitle';
import { Badge, Card } from '../components/ui';

const PLANNED_PILLARS = [
  {
    title: 'Verified Practitioner Reviews',
    description:
      'Every future mentor will undergo identity and credential verification before appearing—zero unverified profiles or synthetic bios.',
    icon: ShieldCheck,
  },
  {
    title: 'Safeguarding for Students & Minors',
    description:
      'Because students use Discover My Career, moderated communications, privacy boundaries, and explicit safeguarding controls are prerequisites for launch.',
    icon: Lock,
  },
  {
    title: 'Roadmap-Grounded Sessions',
    description:
      'When launched, mentors will review your Career Passport projects and skill-gap priorities rather than offering generic advice.',
    icon: Sparkles,
  },
];

export function MentorshipPage() {
  usePageTitle('Mentorship — Coming Soon');
  const { isAuthenticated } = useAuth();

  return (
    <div className="mx-auto max-w-5xl space-y-8 px-4 py-10 sm:px-6">
      <Card className="border-indigo-200 bg-linear-to-br from-indigo-50 via-white to-sky-50">
        <div className="max-w-3xl space-y-4">
          <div className="flex flex-wrap items-center gap-2">
            <Badge tone="indigo" icon={CalendarClock}>
              Coming Soon · v1 Informational Preview
            </Badge>
          </div>
          <h1 className="text-3xl font-extrabold tracking-tight text-slate-950">
            Personalized Career Mentorship
          </h1>
          <p className="text-base text-slate-700">
            Human mentorship is planned for a future post-MVP phase of NaviPath AI. In accordance with
            our content integrity and safeguarding policies, mentor directories, booking calendars,
            session pricing, and payments are intentionally disabled until verified onboarding and
            safety controls are complete.
          </p>
          <div className="flex flex-wrap gap-3 pt-2">
            <Link
              to={isAuthenticated ? ROUTES.DASHBOARD : ROUTES.REGISTER}
              className="inline-flex min-h-11 items-center rounded-xl bg-sky-700 px-4 py-2.5 text-sm font-semibold text-white hover:bg-sky-800"
            >
              {isAuthenticated ? 'Return to Dashboard' : 'Start Career Execution Now'}
            </Link>
            <Link
              to={isAuthenticated ? ROUTES.ROADMAP : ROUTES.HOME}
              className="inline-flex min-h-11 items-center rounded-xl border border-slate-300 bg-white px-4 py-2.5 text-sm font-semibold text-slate-900 hover:bg-slate-50"
            >
              {isAuthenticated ? 'View Active Roadmap' : 'Back to Home'}
            </Link>
          </div>
        </div>
      </Card>

      <div className="grid gap-6 md:grid-cols-3">
        {PLANNED_PILLARS.map((pillar) => {
          const Icon = pillar.icon;
          return (
            <Card key={pillar.title} className="space-y-3">
              <div className="inline-flex h-10 w-10 items-center justify-center rounded-xl bg-indigo-50 text-indigo-800">
                <Icon className="h-5 w-5" aria-hidden="true" />
              </div>
              <h2 className="text-lg font-bold text-slate-950">{pillar.title}</h2>
              <p className="text-sm text-slate-700">{pillar.description}</p>
            </Card>
          );
        })}
      </div>

      <Card className="space-y-3">
        <div className="flex items-center gap-2">
          <Users className="h-5 w-5 text-slate-800" aria-hidden="true" />
          <h2 className="text-lg font-bold text-slate-950">What You Can Do Today</h2>
        </div>
        <ul className="grid gap-2 text-sm text-slate-700 sm:grid-cols-2">
          <li className="flex items-start gap-2">
            <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-teal-700" aria-hidden="true" />
            <span>Complete your 6-dimension student or professional profile.</span>
          </li>
          <li className="flex items-start gap-2">
            <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-teal-700" aria-hidden="true" />
            <span>Take the 60-item exploratory RIASEC assessment.</span>
          </li>
          <li className="flex items-start gap-2">
            <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-teal-700" aria-hidden="true" />
            <span>Run deterministic skill-gap comparisons and select a career goal.</span>
          </li>
          <li className="flex items-start gap-2">
            <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-teal-700" aria-hidden="true" />
            <span>Build practical projects in your Career Passport ready for future review.</span>
          </li>
        </ul>
      </Card>
    </div>
  );
}
