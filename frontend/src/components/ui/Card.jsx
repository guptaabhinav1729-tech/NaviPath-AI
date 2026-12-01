export function Card({ children, className = '', as: Component = 'div', ...props }) {
  return (
    <Component
      className={`np-card rounded-2xl border border-slate-200 bg-white p-6 shadow-xs ${className}`}
      {...props}
    >
      {children}
    </Component>
  );
}

export function CardHeader({ title, subtitle = '', action = null, headingAs: Heading = 'h2' }) {
  return (
    <div className="mb-4 flex flex-wrap items-start justify-between gap-3">
      <div>
        <Heading className="text-lg font-semibold text-slate-900">{title}</Heading>
        {subtitle ? <p className="mt-1 text-sm text-slate-600">{subtitle}</p> : null}
      </div>
      {action ? <div className="shrink-0">{action}</div> : null}
    </div>
  );
}
