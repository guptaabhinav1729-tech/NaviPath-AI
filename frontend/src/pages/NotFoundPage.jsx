import { Link } from 'react-router-dom';
import { ROUTES } from '../constants/routes';
import { usePageTitle } from '../hooks/usePageTitle';
import { Card } from '../components/ui';

export function NotFoundPage() {
  usePageTitle('Page Not Found');

  return (
    <div className="mx-auto max-w-lg px-4 py-16 text-center">
      <Card className="space-y-4">
        <p className="font-mono text-sm font-bold text-sky-800">404</p>
        <h1 className="text-2xl font-extrabold text-slate-950">Page not found</h1>
        <p className="text-sm text-slate-600">
          The route you requested does not exist in NaviPath AI.
        </p>
        <div className="pt-2">
          <Link
            to={ROUTES.HOME}
            className="inline-flex min-h-11 items-center rounded-xl bg-sky-700 px-4 py-2 text-sm font-semibold text-white hover:bg-sky-800"
          >
            Return Home
          </Link>
        </div>
      </Card>
    </div>
  );
}
