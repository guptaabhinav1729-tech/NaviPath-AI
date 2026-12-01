const TONES = {
  slate: 'border-slate-300 bg-slate-100 text-slate-800',
  sky: 'border-sky-300 bg-sky-50 text-sky-900',
  teal: 'border-teal-300 bg-teal-50 text-teal-900',
  indigo: 'border-indigo-300 bg-indigo-50 text-indigo-900',
  amber: 'border-amber-300 bg-amber-50 text-amber-900',
  red: 'border-red-300 bg-red-50 text-red-900',
};

export function Badge({ children, tone = 'slate', icon: Icon = null, className = '' }) {
  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-full border px-3 py-1 text-xs font-semibold ${
        TONES[tone] || TONES.slate
      } ${className}`}
    >
      {Icon ? <Icon className="h-3.5 w-3.5 shrink-0" aria-hidden="true" /> : null}
      <span>{children}</span>
    </span>
  );
}
