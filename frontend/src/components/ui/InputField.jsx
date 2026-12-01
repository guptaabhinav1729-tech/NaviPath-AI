import { useId, useState } from 'react';
import { AlertCircle, Eye, EyeOff } from 'lucide-react';

/**
 * Accessible form input following modern-web-guidance:
 * - Explicit <label htmlFor> before control
 * - Hint placed above control so mobile keyboards/autofill do not obscure it
 * - Error ID joined into aria-describedby ONLY when an error is visible
 * - aria-invalid explicitly set to "true" | "false"
 * - Password visibility toggle with aria-pressed
 */
export function InputField({
  id: providedId,
  name,
  label,
  type = 'text',
  value,
  onChange,
  onBlur,
  hint = '',
  error = '',
  required = false,
  autoComplete,
  placeholder = '',
  minLength,
  maxLength,
  pattern,
  inputMode,
  enterKeyHint,
  readOnly = false,
  disabled = false,
  showPasswordToggle = false,
  className = '',
  ...rest
}) {
  const generatedId = useId();
  const id = providedId || generatedId;
  const hintId = hint ? `${id}-hint` : null;
  const errorId = `${id}-error`;
  const [passwordVisible, setPasswordVisible] = useState(false);

  const isPasswordType = type === 'password' && showPasswordToggle;
  const effectiveType = isPasswordType ? (passwordVisible ? 'text' : 'password') : type;
  const describedBy = [hintId, error ? errorId : null].filter(Boolean).join(' ') || undefined;

  return (
    <div className={`flex flex-col gap-1.5 ${className}`}>
      <label htmlFor={id} className="text-sm font-semibold text-slate-900">
        {label}
        {required ? (
          <span className="ml-1 text-red-700" aria-hidden="true">
            *
          </span>
        ) : null}
      </label>

      {hint ? (
        <p id={hintId} className="text-xs text-slate-600">
          {hint}
        </p>
      ) : null}

      <div className="relative flex items-center">
        <input
          id={id}
          name={name || id}
          type={effectiveType}
          value={value}
          onChange={onChange}
          onBlur={onBlur}
          required={required}
          autoComplete={autoComplete}
          placeholder={placeholder}
          minLength={minLength}
          maxLength={maxLength}
          pattern={pattern}
          inputMode={inputMode}
          enterKeyHint={enterKeyHint}
          readOnly={readOnly}
          disabled={disabled}
          aria-invalid={error ? 'true' : 'false'}
          aria-describedby={describedBy}
          className={`np-control min-h-12 w-full rounded-xl border border-slate-400 bg-white px-3.5 py-2.5 text-slate-950 placeholder:text-slate-500 disabled:bg-slate-100 disabled:text-slate-600 ${
            isPasswordType ? 'pr-12' : ''
          }`}
          {...rest}
        />

        {isPasswordType ? (
          <button
            type="button"
            onClick={() => setPasswordVisible((prev) => !prev)}
            aria-pressed={passwordVisible}
            aria-label={passwordVisible ? 'Hide password' : 'Show password'}
            className="absolute right-2 inline-flex min-h-9 min-w-9 items-center justify-center rounded-lg text-slate-600 hover:bg-slate-100 hover:text-slate-900"
          >
            {passwordVisible ? (
              <EyeOff className="h-4 w-4" aria-hidden="true" />
            ) : (
              <Eye className="h-4 w-4" aria-hidden="true" />
            )}
          </button>
        ) : null}
      </div>

      {error ? (
        <p id={errorId} className="flex items-start gap-1.5 text-sm font-medium text-red-700">
          <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" aria-hidden="true" />
          <span>{error}</span>
        </p>
      ) : null}
    </div>
  );
}
