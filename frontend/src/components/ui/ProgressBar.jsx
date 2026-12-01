export function ProgressBar({ value = 0, max = 100, label, showPercent = true }) {
  const safeMax = max > 0 ? max : 100;
  const clamped = Math.max(0, Math.min(safeMax, value));
  const percent = Math.round((clamped / safeMax) * 100);

  return (
    <div className="w-full">
      <div className="mb-1.5 flex items-center justify-between gap-2 text-xs font-semibold text-slate-700">
        <span>{label}</span>
        {showPercent ? <span className="tabular-nums">{percent}%</span> : null}
      </div>
      <div className="h-2.5 w-full overflow-hidden rounded-full bg-slate-200">
        <div
          className="h-full rounded-full bg-sky-700 transition-all"
          style={{ width: `${percent}%` }}
        />
      </div>
      <progress value={clamped} max={safeMax} aria-label={label} className="sr-only">
        {percent}%
      </progress>
    </div>
  );
}
