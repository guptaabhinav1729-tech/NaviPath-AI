import { AlertTriangle, FlaskConical, Inbox, Loader2, RefreshCw } from 'lucide-react';
import { Button } from './Button';

export function LoadingState({ label = 'Loading NaviPath AI...', compact = false }) {
  return (
    <div
      className={`flex flex-col items-center justify-center gap-3 text-center ${
        compact ? 'py-6' : 'py-16'
      }`}
    >
      <Loader2 className="np-spin h-7 w-7 text-sky-700" aria-hidden="true" />
      <p className="text-sm font-medium text-slate-700">{label}</p>
      <progress className="sr-only" aria-label={label} />
    </div>
  );
}

export function EmptyState({ title, description, action = null, icon: Icon = Inbox }) {
  return (
    <div className="flex flex-col items-center justify-center rounded-2xl border border-dashed border-slate-300 bg-white px-6 py-12 text-center">
      <div className="mb-3 flex h-12 w-12 items-center justify-center rounded-xl bg-slate-100 text-slate-700">
        <Icon className="h-6 w-6" aria-hidden="true" />
      </div>
      <h2 className="text-base font-semibold text-slate-900">{title}</h2>
      <p className="mt-1 max-w-md text-sm text-slate-600">{description}</p>
      {action ? <div className="mt-5">{action}</div> : null}
    </div>
  );
}

export function ErrorAlert({ title = 'Action could not be completed', message, code, traceId, onRetry = null }) {
  if (!message) return null;

  return (
    <div
      role="alert"
      className="rounded-xl border border-red-300 bg-red-50 p-4 text-red-950"
    >
      <div className="flex items-start gap-3">
        <AlertTriangle className="mt-0.5 h-5 w-5 shrink-0 text-red-700" aria-hidden="true" />
        <div className="min-w-0 flex-1 text-sm">
          <p className="font-semibold">{title}</p>
          <p className="mt-1 text-red-900">{message}</p>
          {(code || traceId) ? (
            <p className="mt-2 font-mono text-xs text-red-800">
              {code ? `Code: ${code}` : ''}
              {code && traceId ? ' · ' : ''}
              {traceId ? `Trace: ${traceId}` : ''}
            </p>
          ) : null}
          {onRetry ? (
            <div className="mt-3">
              <Button variant="outline" size="sm" icon={RefreshCw} onClick={onRetry}>
                Retry
              </Button>
            </div>
          ) : null}
        </div>
      </div>
    </div>
  );
}

export function FixtureModeBanner({
  contractNote = 'Domain backend APIs (M02–M12) are marked [PENDING — BACKEND ENGINEERING OWNERSHIP] in docs/API_CONTRACT.md.',
}) {
  if (!import.meta.env.DEV) {
    return null;
  }
  return (
    <div className="rounded-xl border border-amber-300 bg-amber-50 px-4 py-3 text-sm text-amber-950">
      <div className="flex items-start gap-2.5">
        <FlaskConical className="mt-0.5 h-4 w-4 shrink-0 text-amber-800" aria-hidden="true" />
        <div>
          <span className="font-semibold">Development Fixture Mode: </span>
          <span>
            This view uses isolated frontend development fixtures and deterministic client calculations—not
            live backend persistence. {contractNote}
          </span>
        </div>
      </div>
    </div>
  );
}
