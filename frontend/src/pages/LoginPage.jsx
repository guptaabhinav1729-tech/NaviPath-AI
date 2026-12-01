import { useRef, useState } from 'react';
import { Link, useLocation, useNavigate, useSearchParams } from 'react-router-dom';
import { FlaskConical, LogIn, Shield } from 'lucide-react';
import { ROUTES } from '../constants/routes';
import { JOURNEYS, normalizeJourneyId } from '../constants/journeys';
import { useAuth } from '../hooks/useAuth';
import { usePageTitle } from '../hooks/usePageTitle';
import { useToast } from '../hooks/useToast';
import { parseApiError } from '../utils/apiError';
import { focusFirstInvalidControl } from '../utils/accessibility';
import { Badge, Button, Card, ErrorAlert, InputField } from '../components/ui';

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export function LoginPage() {
  usePageTitle('Sign In');
  const [searchParams] = useSearchParams();
  const location = useLocation();
  const navigate = useNavigate();
  const formRef = useRef(null);

  const { login, selectedJourney, setSelectedJourney, backendStatus, enterFixturePreview } = useAuth();
  const { showToast } = useToast();

  const queryJourney = normalizeJourneyId(searchParams.get('journey')) || selectedJourney;
  const activeJourneyMeta = queryJourney ? JOURNEYS[queryJourney] : null;

  const [values, setValues] = useState({ email: '', password: '' });
  const [touched, setTouched] = useState({ email: false, password: false });
  const [fieldErrors, setFieldErrors] = useState({});
  const [serverError, setServerError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const validateField = (name, val) => {
    if (name === 'email') {
      if (!val.trim()) return 'Enter your email address.';
      if (!EMAIL_PATTERN.test(val.trim())) return 'Enter an email address in the format you@example.com.';
    }
    if (name === 'password') {
      if (!val) return 'Enter your password.';
    }
    return '';
  };

  const handleChange = (field) => (event) => {
    const nextValue = event.target.value;
    setValues((prev) => ({ ...prev, [field]: nextValue }));
    setServerError(null);
    // Clear error as soon as resolved while typing (modern-web-guidance: validate-input-after-interaction)
    if (fieldErrors[field]) {
      const nextErr = validateField(field, nextValue);
      setFieldErrors((prev) => ({ ...prev, [field]: nextErr }));
    }
  };

  const handleBlur = (field) => () => {
    setTouched((prev) => ({ ...prev, [field]: true }));
    if (values[field] || touched[field]) {
      setFieldErrors((prev) => ({ ...prev, [field]: validateField(field, values[field]) }));
    }
  };

  const getDestination = () => {
    const redirectState = location.state?.from;
    if (redirectState && redirectState !== ROUTES.LOGIN && redirectState !== ROUTES.REGISTER) {
      return redirectState;
    }
    return queryJourney ? `${ROUTES.ONBOARDING}?journey=${queryJourney}` : ROUTES.DASHBOARD;
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    const nextErrors = {
      email: validateField('email', values.email),
      password: validateField('password', values.password),
    };
    setTouched({ email: true, password: true });
    setFieldErrors(nextErrors);
    setServerError(null);

    if (nextErrors.email || nextErrors.password) {
      requestAnimationFrame(() => focusFirstInvalidControl(formRef.current));
      return;
    }

    setSubmitting(true);
    try {
      if (queryJourney) {
        setSelectedJourney(queryJourney);
      }
      await login({ email: values.email.trim(), password: values.password });
      showToast({ title: 'Signed in to NaviPath AI', tone: 'success' });
      navigate(getDestination(), { replace: true });
    } catch (err) {
      const parsed = parseApiError(err);
      if (Object.keys(parsed.fieldErrors).length > 0) {
        setFieldErrors((prev) => ({ ...prev, ...parsed.fieldErrors }));
      }
      setServerError(parsed);
    } finally {
      setSubmitting(false);
    }
  };

  const handleFixturePreview = () => {
    enterFixturePreview(queryJourney || 'DISCOVER');
    showToast({
      title: 'Development Fixture Preview Active',
      description: 'Running against local development fixtures while backend APIs are pending.',
      tone: 'info',
    });
    navigate(queryJourney ? `${ROUTES.ONBOARDING}?journey=${queryJourney}` : ROUTES.DASHBOARD, {
      replace: true,
    });
  };

  return (
    <div className="mx-auto max-w-lg px-4 py-10 sm:px-6 sm:py-14">
      <Card className="space-y-6">
        <div className="space-y-2">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <Badge tone="sky" icon={Shield}>
              Memory-Only JWT Session
            </Badge>
            {activeJourneyMeta ? (
              <Badge tone={activeJourneyMeta.badgeTone}>{activeJourneyMeta.title}</Badge>
            ) : null}
          </div>
          <h1 className="text-2xl font-bold text-slate-950">Sign in to NaviPath AI</h1>
          <p className="text-sm text-slate-600">
            Access your saved career profile, RIASEC history, skill-gap roadmaps, and Career Passport.
          </p>
        </div>

        <ErrorAlert
          title={serverError?.title}
          message={serverError?.message}
          code={serverError?.code}
          traceId={serverError?.traceId}
        />

        <form ref={formRef} onSubmit={handleSubmit} noValidate className="space-y-5">
          <InputField
            id="login-email"
            name="email"
            type="email"
            label="Email address"
            hint="Format: you@example.com"
            autoComplete="email"
            autoCapitalize="none"
            autoCorrect="off"
            spellCheck={false}
            enterKeyHint="next"
            required
            value={values.email}
            onChange={handleChange('email')}
            onBlur={handleBlur('email')}
            error={fieldErrors.email}
          />

          <InputField
            id="login-password"
            name="password"
            type="password"
            label="Password"
            autoComplete="current-password"
            enterKeyHint="done"
            showPasswordToggle
            required
            value={values.password}
            onChange={handleChange('password')}
            onBlur={handleBlur('password')}
            error={fieldErrors.password}
          />

          <Button type="submit" variant="primary" size="lg" icon={LogIn} loading={submitting} className="w-full">
            Sign in
          </Button>
        </form>

        {/* Explicit Development Fixture Preview option when backend port 9091 is unreachable/pending (DEV ONLY) */}
        {import.meta.env.DEV && (
          <div className="rounded-xl border border-amber-200 bg-amber-50/70 p-4 text-xs text-amber-950">
            <p className="font-semibold">
              Backend API Status ({backendStatus === 'up' ? 'Online at :9091' : 'Offline / Pending at :9091'})
            </p>
            <p className="mt-1 text-amber-900">
              When the Spring Boot backend is not running locally, you can inspect all UI workflows using
              explicitly labeled Development Fixtures without faking backend authentication.
            </p>
            <Button
              variant="outline"
              size="sm"
              icon={FlaskConical}
              onClick={handleFixturePreview}
              className="mt-3 w-full border-amber-400 bg-white text-amber-950 hover:bg-amber-100"
            >
              Preview UI with Development Fixtures
            </Button>
          </div>
        )}

        <p className="border-t border-slate-200 pt-4 text-center text-sm text-slate-600">
          New to NaviPath AI?{' '}
          <Link
            to={queryJourney ? `${ROUTES.REGISTER}?journey=${queryJourney}` : ROUTES.REGISTER}
            className="font-semibold text-sky-800 hover:underline"
          >
            Create an account
          </Link>
        </p>
      </Card>
    </div>
  );
}
