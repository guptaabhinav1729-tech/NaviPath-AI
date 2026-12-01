import { useMemo, useRef, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  AlertTriangle,
  ArrowLeft,
  ArrowRight,
  BarChart3,
  CheckCircle2,
  Compass,
  RotateCcw,
} from 'lucide-react';
import {
  RIASEC_DIMENSIONS,
  RIASEC_QUESTIONS,
  RIASEC_SCALE_OPTIONS,
} from '../constants/riasec';
import { ROUTES } from '../constants/routes';
import { useAuth } from '../hooks/useAuth';
import { useJourney } from '../hooks/useJourney';
import { usePageTitle } from '../hooks/usePageTitle';
import { useToast } from '../hooks/useToast';
import { RiasecRadarChart } from '../components/charts/RiasecRadarChart';
import { Badge, Button, Card, ErrorAlert, ModalDialog, ProgressBar } from '../components/ui';

const QUESTIONS_PER_PAGE = 6;
const TOTAL_PAGES = Math.ceil(RIASEC_QUESTIONS.length / QUESTIONS_PER_PAGE);

export function AssessmentPage() {
  usePageTitle('RIASEC Career Interest Assessment');
  const navigate = useNavigate();
  const pageHeadingRef = useRef(null);
  const { showToast } = useToast();
  const { isFixtureMode } = useAuth();
  const {
    activeJourney,
    riasecResponses,
    updateRiasecAnswer,
    riasecResult,
    submitRiasecAssessment,
  } = useJourney();

  const [started, setStarted] = useState(Boolean(riasecResult || Object.keys(riasecResponses).length > 0));
  const [retakeMode, setRetakeMode] = useState(false);
  const [currentPage, setCurrentPage] = useState(0);
  const [chartType, setChartType] = useState('radar');
  const [validationError, setValidationError] = useState('');
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const answeredCount = useMemo(
    () => RIASEC_QUESTIONS.filter((q) => Boolean(riasecResponses[q.id])).length,
    [riasecResponses],
  );

  const currentQuestions = useMemo(() => {
    const start = currentPage * QUESTIONS_PER_PAGE;
    return RIASEC_QUESTIONS.slice(start, start + QUESTIONS_PER_PAGE);
  }, [currentPage]);

  const goToPage = (pageIdx) => {
    setCurrentPage(pageIdx);
    setValidationError('');
    requestAnimationFrame(() => pageHeadingRef.current?.focus());
  };

  const handleRequestSubmit = () => {
    const firstUnansweredIdx = RIASEC_QUESTIONS.findIndex((q) => !riasecResponses[q.id]);
    if (firstUnansweredIdx !== -1) {
      const targetPage = Math.floor(firstUnansweredIdx / QUESTIONS_PER_PAGE);
      setCurrentPage(targetPage);
      setValidationError(
        `Please answer all 60 items before submitting. Question ${firstUnansweredIdx + 1} is unanswered (${answeredCount}/60 completed).`,
      );
      return;
    }

    setConfirmOpen(true);
  };

  const handleConfirmedSubmit = async () => {
    setSubmitting(true);
    setValidationError('');
    try {
      const result = await submitRiasecAssessment(riasecResponses);
      setConfirmOpen(false);
      setRetakeMode(false);
      showToast({
        title: `Holland Code computed: ${result?.hollandCode || 'Completed'}`,
        description: 'Calculated deterministically from your 60 responses.',
        tone: 'success',
      });
    } catch (err) {
      setValidationError(err?.message || 'Failed to submit assessment to backend. Please check connectivity and try again.');
    } finally {
      setSubmitting(false);
    }
  };

  // Fixture-mode developer convenience helper (only shown in Development Fixture Mode; never auto-submits)
  const handleFillSampleResponses = () => {
    if (!isFixtureMode) return;
    RIASEC_QUESTIONS.forEach((q, idx) => {
      const pattern = { R: 3, I: 5, A: 4, S: 4, E: 3, C: 4 };
      const adjusted = idx % 3 === 0 ? Math.max(1, pattern[q.dimension] - 1) : pattern[q.dimension];
      updateRiasecAnswer(q.id, adjusted);
    });
    setValidationError('');
    showToast({
      title: 'Sample responses populated for review',
      description: 'Review or adjust any answers before clicking Submit Assessment.',
      tone: 'info',
    });
  };

  // Show results view if already submitted and not retaking
  if (riasecResult && !retakeMode) {
    return (
      <div className="mx-auto max-w-5xl space-y-6">
        <div className="flex flex-wrap items-start justify-between gap-4">
          <div>
            <Badge tone="teal">Exploratory RIASEC Profile</Badge>
            <h1 className="mt-2 text-2xl font-extrabold text-slate-950 sm:text-3xl">
              Your Top Holland Code:{' '}
              <span className="font-mono text-sky-800">{riasecResult.hollandCode}</span>
            </h1>
            <p className="mt-1 text-sm text-slate-600">
              Normalized across 60 items ({riasecResult.answeredCount}/60 responses recorded).
            </p>
          </div>
          <div className="flex flex-wrap gap-2">
            <Button
              variant="outline"
              size="sm"
              icon={BarChart3}
              onClick={() => setChartType((prev) => (prev === 'radar' ? 'bar' : 'radar'))}
            >
              Switch to {chartType === 'radar' ? 'Bar' : 'Radar'} Chart
            </Button>
            <Button
              variant="outline"
              size="sm"
              icon={RotateCcw}
              onClick={() => {
                setRetakeMode(true);
                setStarted(true);
                setCurrentPage(0);
              }}
            >
              Review / Retake
            </Button>
          </div>
        </div>

        <div className="rounded-xl border border-slate-300 bg-slate-100 p-4 text-xs text-slate-800">
          <p className="font-semibold">Mandatory Exploratory Guidance Disclaimer</p>
          <p className="mt-1">
            This RIASEC inventory is an exploratory guidance tool to help reflect on work interests—it
            is not a scientifically validated psychometric test or clinical diagnostic assessment.
            {riasecResult.tieNotice ? ` ${riasecResult.tieNotice}` : ''}
          </p>
        </div>

        <Card>
          <RiasecRadarChart
            normalizedScores={riasecResult.normalizedScores}
            rawScores={riasecResult.rawScores}
            mode={chartType}
          />
        </Card>

        <div className="grid gap-4 md:grid-cols-3">
          {riasecResult.rankedDimensions.slice(0, 3).map((dim, rankIdx) => (
            <Card key={dim.code} className="space-y-2">
              <div className="flex items-center justify-between">
                <Badge tone="sky">#{rankIdx + 1} Dimension</Badge>
                <span className="tabular-nums text-lg font-bold text-sky-900">
                  {dim.normalizedScore}%
                </span>
              </div>
              <h2 className="text-lg font-bold text-slate-950">
                {dim.name} ({dim.code})
              </h2>
              <p className="text-sm text-slate-700">{dim.summary}</p>
            </Card>
          ))}
        </div>

        <div className="flex flex-wrap justify-end gap-3">
          <Button variant="primary" size="lg" icon={Compass} onClick={() => navigate(ROUTES.DISCOVERY)}>
            Explore Career Matches
          </Button>
        </div>
      </div>
    );
  }

  // Intro & Exploratory Disclaimer screen
  if (!started) {
    return (
      <div className="mx-auto max-w-4xl space-y-6">
        <Card className="space-y-5">
          <Badge tone="sky">60-Item Interest Inventory (RIASEC)</Badge>
          <h1 className="text-2xl font-extrabold text-slate-950 sm:text-3xl">
            Holland Code (RIASEC) Career Interest Exploration
          </h1>
          <p className="text-sm leading-relaxed text-slate-700">
            Rate 60 brief work activities on a 5-point scale (10 questions per dimension across
            Realistic, Investigative, Artistic, Social, Enterprising, and Conventional). Your answers
            help rank interest alignment during Career Discovery.
          </p>

          <div className="rounded-xl border border-amber-300 bg-amber-50 p-4 text-sm text-amber-950">
            <div className="flex items-start gap-2.5">
              <AlertTriangle className="mt-0.5 h-5 w-5 shrink-0 text-amber-800" aria-hidden="true" />
              <div>
                <p className="font-bold">Exploratory Guidance Disclaimer</p>
                <p className="mt-1 text-xs">
                  This instrument supports self-reflection and career exploration only. It is not a
                  licensed psychological, clinical, or formal aptitude evaluation.
                </p>
              </div>
            </div>
          </div>

          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
            {RIASEC_DIMENSIONS.map((dim) => (
              <div key={dim.code} className="rounded-xl border border-slate-200 bg-slate-50 p-3.5">
                <p className="font-bold text-slate-900">
                  {dim.name} ({dim.code})
                </p>
                <p className="mt-1 text-xs text-slate-600">{dim.summary}</p>
              </div>
            ))}
          </div>

          <div className="flex flex-wrap items-center justify-between gap-3 border-t border-slate-200 pt-4">
            {activeJourney !== 'DISCOVER' ? (
              <Link
                to={ROUTES.TRANSITION}
                className="text-sm font-semibold text-slate-700 hover:text-sky-800 hover:underline"
              >
                Skip RIASEC for now and go to {activeJourney} Skill-Gap Analysis
              </Link>
            ) : (
              <span className="text-xs text-slate-600">Estimated time: ~5–8 minutes</span>
            )}
            <Button variant="primary" size="lg" onClick={() => setStarted(true)}>
              Begin 60-Item Assessment
            </Button>
          </div>
        </Card>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-4xl space-y-6">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h1 ref={pageHeadingRef} tabIndex={-1} className="text-2xl font-extrabold text-slate-950 outline-none">
            RIASEC Assessment — Section {currentPage + 1} of {TOTAL_PAGES}
          </h1>
          <p className="mt-1 text-sm text-slate-600">
            Rate how much you would enjoy each activity (1 = Strongly Dislike, 5 = Strongly Like).
          </p>
        </div>

        {isFixtureMode ? (
          <Button variant="outline" size="sm" onClick={handleFillSampleResponses}>
            Fill Sample Answers (Fixture Helper)
          </Button>
        ) : null}
      </div>

      <Card className="space-y-4">
        <ProgressBar
          value={answeredCount}
          max={RIASEC_QUESTIONS.length}
          label={`Overall Progress: ${answeredCount} of ${RIASEC_QUESTIONS.length} items answered`}
        />

        <div className="flex flex-wrap gap-1.5" role="group" aria-label="Assessment section pagination">
          {Array.from({ length: TOTAL_PAGES }, (_, idx) => {
            const slice = RIASEC_QUESTIONS.slice(idx * QUESTIONS_PER_PAGE, (idx + 1) * QUESTIONS_PER_PAGE);
            const sliceComplete = slice.every((q) => Boolean(riasecResponses[q.id]));
            return (
              <button
                key={idx}
                type="button"
                onClick={() => goToPage(idx)}
                aria-current={idx === currentPage ? 'page' : undefined}
                className={`min-h-9 min-w-9 rounded-lg border px-2.5 text-xs font-bold tabular-nums ${
                  idx === currentPage
                    ? 'border-sky-700 bg-sky-700 text-white'
                    : sliceComplete
                      ? 'border-teal-300 bg-teal-50 text-teal-900'
                      : 'border-slate-300 bg-white text-slate-700 hover:bg-slate-50'
                }`}
              >
                {idx + 1}
              </button>
            );
          })}
        </div>
      </Card>

      {validationError ? <ErrorAlert title="Incomplete assessment" message={validationError} /> : null}

      <div className="space-y-4">
        {currentQuestions.map((question) => {
          const selectedValue = riasecResponses[question.id] || '';
          return (
            <Card key={question.id} className="p-5">
              <fieldset className="space-y-3">
                <legend className="text-base font-semibold text-slate-950">
                  <span className="mr-2 font-mono text-xs text-sky-800">Q{question.number}.</span>
                  {question.prompt}
                </legend>
                <div className="grid grid-cols-1 gap-2 sm:grid-cols-5">
                  {RIASEC_SCALE_OPTIONS.map((opt) => {
                    const checked = Number(selectedValue) === opt.value;
                    return (
                      <label
                        key={opt.value}
                        className={`flex min-h-11 cursor-pointer items-center gap-2 rounded-xl border px-3 py-2 text-xs font-semibold transition-colors ${
                          checked
                            ? 'border-sky-700 bg-sky-50 text-sky-950'
                            : 'border-slate-300 bg-white text-slate-700 hover:bg-slate-50'
                        }`}
                      >
                        <input
                          type="radio"
                          name={question.id}
                          value={opt.value}
                          checked={checked}
                          onChange={() => {
                            updateRiasecAnswer(question.id, opt.value);
                            setValidationError('');
                          }}
                          className="h-4 w-4 accent-sky-700"
                        />
                        <span>
                          {opt.shortLabel} · {opt.label}
                        </span>
                      </label>
                    );
                  })}
                </div>
              </fieldset>
            </Card>
          );
        })}
      </div>

      <div className="flex flex-wrap items-center justify-between gap-3 pt-2">
        <Button
          variant="outline"
          icon={ArrowLeft}
          disabled={currentPage === 0}
          onClick={() => goToPage(currentPage - 1)}
        >
          Previous section
        </Button>

        <div className="flex flex-wrap gap-3">
          {currentPage < TOTAL_PAGES - 1 ? (
            <Button variant="primary" onClick={() => goToPage(currentPage + 1)}>
              <span>Next section</span>
              <ArrowRight className="h-4 w-4" aria-hidden="true" />
            </Button>
          ) : (
            <Button variant="teal" icon={CheckCircle2} onClick={handleRequestSubmit}>
              Review & Submit Assessment
            </Button>
          )}
        </div>
      </div>

      <ModalDialog
        isOpen={confirmOpen}
        onClose={() => setConfirmOpen(false)}
        title="Confirm RIASEC Assessment Submission"
        footer={
          <>
            <Button variant="outline" autoFocus onClick={() => setConfirmOpen(false)}>
              Cancel & Review
            </Button>
            <Button variant="teal" icon={CheckCircle2} onClick={handleConfirmedSubmit} loading={submitting}>
              Confirm & View Results
            </Button>
          </>
        }
      >
        <p className="text-sm text-slate-700">
          You have answered all <strong>{answeredCount}</strong> of 60 exploratory items. Submitting
          will compute deterministic raw scores, normalized percentages, and your top-3 Holland Code.
        </p>
      </ModalDialog>
    </div>
  );
}
