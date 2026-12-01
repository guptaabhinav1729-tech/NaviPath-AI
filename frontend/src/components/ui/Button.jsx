import { Loader2 } from 'lucide-react';

const VARIANT_CLASSES = {
  primary: 'bg-sky-700 text-white hover:bg-sky-800 border-transparent shadow-xs',
  secondary: 'bg-slate-900 text-white hover:bg-slate-800 border-transparent shadow-xs',
  teal: 'bg-teal-700 text-white hover:bg-teal-800 border-transparent shadow-xs',
  outline: 'border-slate-300 bg-white text-slate-900 hover:bg-slate-50',
  ghost: 'border-transparent bg-transparent text-slate-700 hover:bg-slate-100 hover:text-slate-950',
  danger: 'bg-red-700 text-white hover:bg-red-800 border-transparent shadow-xs',
};

const SIZE_CLASSES = {
  sm: 'min-h-10 px-3.5 py-2 text-sm',
  md: 'min-h-11 px-4 py-2.5 text-sm',
  lg: 'min-h-12 px-5 py-3 text-base',
};

export function Button({
  children,
  variant = 'primary',
  size = 'md',
  type = 'button',
  loading = false,
  disabled = false,
  className = '',
  icon: Icon = null,
  ...props
}) {
  const isDisabled = disabled || loading;

  return (
    <button
      type={type}
      disabled={isDisabled}
      aria-busy={loading ? 'true' : undefined}
      className={`inline-flex items-center justify-center gap-2 rounded-xl border font-semibold transition-colors disabled:cursor-not-allowed disabled:opacity-60 ${
        VARIANT_CLASSES[variant] || VARIANT_CLASSES.primary
      } ${SIZE_CLASSES[size] || SIZE_CLASSES.md} ${className}`}
      {...props}
    >
      {loading ? (
        <Loader2 className="np-spin h-4 w-4 shrink-0" aria-hidden="true" />
      ) : Icon ? (
        <Icon className="h-4 w-4 shrink-0" aria-hidden="true" />
      ) : null}
      <span>{children}</span>
    </button>
  );
}
