import { useMemo } from 'react';
import { ArcElement, Chart as ChartJS, Legend, Tooltip } from 'chart.js';
import { Doughnut } from 'react-chartjs-2';

ChartJS.register(ArcElement, Tooltip, Legend);

function canRenderCanvas() {
  if (typeof document === 'undefined') return false;
  try {
    const canvas = document.createElement('canvas');
    return Boolean(canvas && typeof canvas.getContext === 'function' && canvas.getContext('2d'));
  } catch {
    return false;
  }
}

export function ReadinessDonutChart({ coveragePercent = 0, transferableCount = 0, improvableCount = 0, missingCount = 0 }) {
  const canvasSupported = useMemo(() => canRenderCanvas(), []);
  const total = transferableCount + improvableCount + missingCount;

  const chartData = {
    labels: ['Transferable', 'Needs Improvement', 'Missing'],
    datasets: [
      {
        data: total > 0 ? [transferableCount, improvableCount, missingCount] : [0, 0, 1],
        backgroundColor: ['#0f766e', '#d97706', '#cbd5e1'],
        borderWidth: 2,
        borderColor: '#ffffff',
      },
    ],
  };

  return (
    <div className="flex flex-col items-center gap-4 sm:flex-row">
      {canvasSupported ? (
        <div className="relative h-40 w-40 shrink-0">
          <Doughnut
            data={chartData}
            options={{
              responsive: true,
              maintainAspectRatio: false,
              cutout: '70%',
              plugins: {
                legend: { display: false },
              },
            }}
          />
          <div className="pointer-events-none absolute inset-0 flex flex-col items-center justify-center text-center">
            <span className="tabular-nums text-2xl font-bold text-slate-900">{coveragePercent}%</span>
            <span className="text-[11px] font-medium text-slate-600">Coverage</span>
          </div>
        </div>
      ) : null}

      <div className="w-full space-y-2 text-sm">
        <p className="font-semibold text-slate-900">
          Skill-Coverage Readiness: <span className="tabular-nums">{coveragePercent}%</span>
        </p>
        <ul className="space-y-1 text-slate-700">
          <li>
            <span className="font-semibold text-teal-800">Transferable:</span> {transferableCount} skill(s)
          </li>
          <li>
            <span className="font-semibold text-amber-800">Needs Improvement:</span> {improvableCount} skill(s)
          </li>
          <li>
            <span className="font-semibold text-slate-700">Missing:</span> {missingCount} skill(s)
          </li>
        </ul>
      </div>
    </div>
  );
}
