import { useRef, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { FlaskConical, UserPlus } from 'lucide-react';
import { ROUTES } from '../constants/routes';
import { JOURNEYS, JOURNEY_LIST, normalizeJourneyId } from '../constants/journeys';
import { useAuth } from '../hooks/useAuth';
import { usePageTitle } from '../hooks/usePageTitle';
import { useToast } from '../hooks/useToast';
import { parseApiError } from '../utils/apiError';
import { focusFirstInvalidControl } from '../utils/accessibility';
import { Badge, Button, Card, ErrorAlert, InputField, SelectField } from '../components/ui';

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const PASSWORD_PATTERN = /(?=.*\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[\W_]).{8,}/;

export function RegisterPage() {
  usePageTitle('Create Account');
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const formRef = useRef(null);

  const { register, selectedJourney, setSelectedJourney, enterFixturePreview, backendStatus } = useAuth();
  const { showToast } = useToast();

  const initialJourney = normalizeJourneyId(searchParams.get('journey')) || selectedJourney || 'DISCOVER';

  const [values, setValues] = useState({
    fullName: '',
    email: '',
    password: '',
    journey: initialJourney,
    privacyAccepted: false,
  });
  const [touched, setTouched] = useState({});
  const [fieldErrors, setFieldErrors] = useState({});
  const [serverError, setServerError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const validateField = (name, val) => {
    if (name === 'fullName') {
      if (!val.trim() || val.trim().length < 2) return 'Enter your name (at least 2 characters).';
    }
    if (name === 'email') {
      if (!val.trim()) return 'Enter your email address.';
      if (!EMAIL_PATTERN.test(val.trim())) return 'Enter an email address in the format you@example.com.';
    }
    if (name === 'password') {
      if (!val) return 'Create a password.';
      if (!PASSWORD_PATTERN.test(val)) {
        return 'Password must be at least 8 characters and include uppercase, lowercase, number, and symbol.';
      }
    }
    if (name === 'privacyAccepted') {
      if (!val) return 'Please acknowledge the data minimization & privacy notice before registering.';
    }
    return '';
  };

  const handleChange = (field) => (event) => {
    const nextValue = field === 'privacyAccepted' ? event.target.checked : event.target.value;
    setValues((prev) => ({ ...prev, [field]: nextValue }));
    setServerError(null);
    if (field === 'journey') {
      setSelectedJourney(nextValue);
    }
    if (fieldErrors[field]) {
      setFieldErrors((prev) => ({ ...prev, [field]: validateField(field, nextValue) }));
    }
  };

  const handleBlur = (field) => () => {
    setTouched((prev) => ({ ...prev, [field]: true }));
    if (values[field] || touched[field]) {
      setFieldErrors((prev) => ({ ...prev, [field]: validateField(field, values[field]) }));
    }
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    const nextErrors = {
      fullName: validateField('fullName', values.fullName),
      email: validateField('email', values.email),
      password: validateField('password', values.password),
      privacyAccepted: validateField('privacyAccepted', values.privacyAccepted),
    };
    setTouched({ fullName: true, email: true, password: true, privacyAccepted: true });
    setFieldErrors(nextErrors);
    setServerError(null);

    if (Object.values(nextErrors).some(Boolean)) {
      requestAnimationFrame(() => focusFirstInvalidControl(formRef.current));
      return;
    }

    setSubmitting(true);
    try {
      setSelectedJourney(values.journey);
      await register({
        fullName: values.fullName.trim(),
        email: values.email.trim(),
        password: values.password,
        journey: values.journey,
      });
      showToast({
        title: 'Account created',
        description: `Continuing with ${JOURNEYS[values.journey]?.title || 'your journey'}.`,
        tone: 'success',
      });
      navigate(`${ROUTES.ONBOARDING}?journey=${values.journey}`, { replace: true });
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
    setSelectedJourney(values.journey);
    enterFixturePreview(values.journey);
    showToast({
      title: 'Development Fixture Preview Active',
      description: `Previewing ${JOURNEYS[values.journey]?.title} with local fixtures.`,
      tone: 'info',
    });
    navigate(`${ROUTES.ONBOARDING}?journey=${values.journey}`, { replace: true });
  };

  return (
    <div className="mx-auto max-w-lg px-4 py-10 sm:px-6 sm:py-14">
      <Card className="space-y-6">
        <div className="space-y-2">
          <Badge tone={JOURNEYS[values.journey]?.badgeTone || 'sky'}>
            {JOURNEYS[values.journey]?.title || 'Unified NaviPath Account'}
          </Badge>
          <h1 className="text-2xl font-bold text-slate-950">Create your NaviPath AI account</h1>
          <p className="text-sm text-slate-600">
            One account unlocks career discovery, transition analysis, Learning Hub, roadmaps, and
            Career Passport.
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
            id="register-name"
            name="fullName"
            type="text"
            label="Full name"
            autoComplete="name"
            enterKeyHint="next"
            required
            value={values.fullName}
            onChange={handleChange('fullName')}
            onBlur={handleBlur('fullName')}
            error={fieldErrors.fullName}
          />

          <InputField
            id="register-email"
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
            id="register-password"
            name="password"
            type="password"
            label="Password"
            hint="At least 8 characters with uppercase, lowercase, a number, and a symbol."
            autoComplete="new-password"
            enterKeyHint="next"
            showPasswordToggle
            required
            minLength={8}
            value={values.password}
            onChange={handleChange('password')}
            onBlur={handleBlur('password')}
            error={fieldErrors.password}
          />

          <SelectField
            id="register-journey"
            name="journey"
            label="Primary career journey"
            hint="You can switch or explore other journeys anytime inside your workspace."
            value={values.journey}
            onChange={handleChange('journey')}
            options={JOURNEY_LIST.map((j) => ({ value: j.id, label: `${j.title} (${j.audience})` }))}
            placeholder=""
            required
          />

          {/* Informed Consent & Privacy Notice (NFR-PRIV-002, DEC-011) */}
          <div className="rounded-xl border border-slate-200 bg-slate-50 p-4 text-xs text-slate-700">
            <p className="font-semibold text-slate-900">Privacy & Data Minimization Notice</p>
            <p className="mt-1">
              NaviPath AI stores only guidance-relevant profile, skill, and progress records. Personal
              identifiers are stripped from backend-mediated AI explanation prompts, and no public user
              directories or social feeds exist.
            </p>
            <div className="mt-3 flex items-start gap-2.5">
              <input
                id="register-privacy"
                type="checkbox"
                checked={values.privacyAccepted}
                onChange={handleChange('privacyAccepted')}
                onBlur={handleBlur('privacyAccepted')}
                aria-invalid={fieldErrors.privacyAccepted ? 'true' : 'false'}
                className="mt-0.5 h-5 w-5 rounded border-slate-400 text-sky-700"
              />
              <label htmlFor="register-privacy" className="text-xs font-medium text-slate-900">
                I acknowledge the privacy notice and understand assessments are exploratory guidance.
              </label>
            </div>
            {fieldErrors.privacyAccepted ? (
              <p className="mt-2 font-medium text-red-700">{fieldErrors.privacyAccepted}</p>
            ) : null}
          </div>

          <Button type="submit" variant="primary" size="lg" icon={UserPlus} loading={submitting} className="w-full">
            Create account & continue
          </Button>
        </form>

        {import.meta.env.DEV && (
          <div className="rounded-xl border border-amber-200 bg-amber-50/70 p-4 text-xs text-amber-950">
            <p className="font-semibold">
              Backend API Status ({backendStatus === 'up' ? 'Online at :9091' : 'Offline / Pending at :9091'})
            </p>
            <p className="mt-1 text-amber-900">
              Explore onboarding, RIASEC assessment, discovery, and Career Passport immediately via
              Development Fixture Preview while backend registration is pending.
            </p>
            <Button
              variant="outline"
              size="sm"
              icon={FlaskConical}
              onClick={handleFixturePreview}
              className="mt-3 w-full border-amber-400 bg-white text-amber-950 hover:bg-amber-100"
            >
              Continue in Fixture Preview ({JOURNEYS[values.journey]?.shortLabel})
            </Button>
          </div>
        )}

        <p className="border-t border-slate-200 pt-4 text-center text-sm text-slate-600">
          Already registered?{' '}
          <Link
            to={`${ROUTES.LOGIN}?journey=${values.journey}`}
            className="font-semibold text-sky-800 hover:underline"
          >
            Sign in
          </Link>
        </p>
      </Card>
    </div>
  );
}
