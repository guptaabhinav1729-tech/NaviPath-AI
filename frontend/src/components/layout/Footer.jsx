import { Link } from 'react-router-dom';
import { ROUTES } from '../../constants/routes';

export function Footer() {
  return (
    <footer className="border-t border-slate-200 bg-white">
      <div className="mx-auto flex max-w-7xl flex-col gap-4 px-4 py-8 text-sm text-slate-600 sm:flex-row sm:items-center sm:justify-between sm:px-6">
        <div>
          <p className="font-semibold text-slate-900">NaviPath AI — From Career Confusion to Career Execution</p>
          <p className="mt-1 text-xs text-slate-600">
            Exploratory career guidance, deterministic skill-coverage analysis, and curated learning resources.
            No fabricated outcomes or job guarantees.
          </p>
        </div>

        <nav aria-label="Footer" className="flex flex-wrap items-center gap-4 text-xs font-medium">
          <Link to={ROUTES.HOME} className="text-slate-700 hover:text-sky-800 hover:underline">
            Home
          </Link>
          <Link to={ROUTES.MENTORSHIP} className="text-slate-700 hover:text-sky-800 hover:underline">
            Mentorship (Coming Soon)
          </Link>
          <Link to={ROUTES.LOGIN} className="text-slate-700 hover:text-sky-800 hover:underline">
            Sign In
          </Link>
          <Link to={ROUTES.REGISTER} className="text-slate-700 hover:text-sky-800 hover:underline">
            Create Account
          </Link>
        </nav>
      </div>
    </footer>
  );
}
