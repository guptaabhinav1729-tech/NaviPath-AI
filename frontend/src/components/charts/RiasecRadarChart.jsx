import { useMemo } from 'react';
import {
  Chart as ChartJS,
  RadialLinearScale,
  PointElement,
  LineElement,
  Filler,
  Tooltip,
  Legend,
  CategoryScale,
  LinearScale,
  BarElement,
} from 'chart.js';
import { Bar, Radar } from 'react-chartjs-2';
import { RIASEC_DIMENSIONS } from '../../constants/riasec';

ChartJS.register(
  RadialLinearScale,
  PointElement,
  LineElement,
  Filler,
  Tooltip,
  Legend,
  CategoryScale,
  LinearScale,
  BarElement,
);

function canRenderCanvas() {
  if (typeof document === 'undefined') return false;
  try {
    const canvas = document.createElement('canvas');
    return Boolean(canvas && typeof canvas.getContext === 'function' && canvas.getContext('2d'));
  } catch {
    return false;
  }
}

export function RiasecRadarChart({ normalizedScores, rawScores, mode = 'radar' }) {
  const canvasSupported = useMemo(() => canRenderCanvas(), []);

  const labels = RIASEC_DIMENSIONS.map((d) => `${d.name} (${d.code})`);
  const values = RIASEC_DIMENSIONS.map((d) => normalizedScores?.[d.code] ?? 0);

  const radarData = {
    labels,
    datasets: [
      {
        label: 'Normalized Interest Score (0–100)',
        data: values,
        backgroundColor: 'rgba(3, 105, 161, 0.18)',
        borderColor: '#0369a1',
        borderWidth: 2,
        pointBackgroundColor: '#0f766e',
        pointBorderColor: '#ffffff',
        pointRadius: 4,
      },
    ],
  };

  const barData = {
    labels,
    datasets: [
      {
        label: 'Normalized Score (%)',
        data: values,
        backgroundColor: ['#0369a1', '#0f766e', '#4338ca', '#0284c7', '#0d9488', '#334155'],
        borderRadius: 6,
      },
    ],
  };

  return (
    <div className="space-y-5">
      {canvasSupported ? (
        <figure className="rounded-xl border border-slate-200 bg-slate-50/70 p-4">
          <div className="mx-auto h-72 max-w-lg">
            {mode === 'bar' ? (
              <Bar
                data={barData}
                options={{
                  responsive: true,
                  maintainAspectRatio: false,
                  scales: {
                    y: { beginAtZero: true, max: 100 },
                  },
                  plugins: {
                    legend: { display: false },
                  },
                }}
              />
            ) : (
              <Radar
                data={radarData}
                options={{
                  responsive: true,
                  maintainAspectRatio: false,
                  scales: {
                    r: {
                      min: 0,
                      max: 100,
                      ticks: { stepSize: 20 },
                    },
                  },
                  plugins: {
                    legend: { display: false },
                  },
                }}
              />
            )}
          </div>
          <figcaption className="mt-2 text-center text-xs text-slate-600">
            Exploratory Holland Code (RIASEC) profile chart (0–100 normalized scale).
          </figcaption>
        </figure>
      ) : null}

      {/* Accessible semantic data table alternative per NFR-A11Y-001 */}
      <div
        tabIndex={0}
        role="region"
        aria-labelledby="riasec-scores-table-caption"
        className="np-table-wrapper rounded-xl border border-slate-200"
      >
        <table className="text-left text-sm">
          <caption id="riasec-scores-table-caption" className="bg-slate-50 px-4 py-2.5 text-left text-xs font-semibold text-slate-700">
            RIASEC Dimension Breakdown (Accessible Data Table)
          </caption>
          <thead className="bg-slate-100 text-xs uppercase text-slate-700">
            <tr>
              <th scope="col" className="px-4 py-2.5">Dimension</th>
              <th scope="col" className="px-4 py-2.5">Code</th>
              <th scope="col" className="px-4 py-2.5">Raw (10–50)</th>
              <th scope="col" className="px-4 py-2.5">Normalized (%)</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200 bg-white">
            {RIASEC_DIMENSIONS.map((dim) => (
              <tr key={dim.code}>
                <th scope="row" className="px-4 py-2.5 font-semibold text-slate-900">
                  {dim.name}
                </th>
                <td className="px-4 py-2.5 font-mono text-slate-700">{dim.code}</td>
                <td className="tabular-nums px-4 py-2.5 text-slate-700">
                  {rawScores?.[dim.code] ?? 0}
                </td>
                <td className="tabular-nums px-4 py-2.5 font-semibold text-sky-900">
                  {normalizedScores?.[dim.code] ?? 0}%
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
