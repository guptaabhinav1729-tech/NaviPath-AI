import { describe, expect, it, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { RIASEC_QUESTIONS } from '../constants/riasec';
import {
  computeDiscoveryRecommendations,
  computeRiasecScoresFromResponses,
  computeSkillCoverage,
  getCareerRolesFixture,
} from '../services/domainAdapters';
import { formatCatalogDuration, formatCatalogPrice } from '../utils/formatters';
import { ToastProvider } from '../context/ToastContext';
import { AuthProvider } from '../context/AuthContext';
import { JourneyProvider } from '../context/JourneyContext';
import { MentorshipPage } from '../pages/MentorshipPage';
import { authService } from '../services';

describe('Deterministic domain computations and content integrity', () => {
  it('computes deterministic normalized RIASEC scores and top-3 Holland Code', () => {
    const responses = {};
    for (const q of RIASEC_QUESTIONS) {
      responses[q.id] = q.dimension === 'I' ? 5 : q.dimension === 'A' ? 4 : q.dimension === 'C' ? 3 : 1;
    }

    const result = computeRiasecScoresFromResponses(responses);
    expect(result.answeredCount).toBe(60);
    expect(result.normalizedScores.I).toBe(100);
    expect(result.normalizedScores.A).toBe(75);
    expect(result.normalizedScores.C).toBe(50);
    expect(result.hollandCode).toBe('IAC');
  });

  it('categorizes Transferable, Needs Improvement, and Missing skills explicitly', () => {
    const roles = getCareerRolesFixture();
    const analyst = roles.find((r) => r.id === 'role-data-analyst');
    const coverage = computeSkillCoverage(
      {
        'skill-sql': 3, // meets target 3 -> Transferable
        'skill-stats': 1, // >0 and <3 -> Needs Improvement
        // skill-python, skill-viz, skill-stakeholder omitted -> Missing (0)
      },
      analyst,
    );

    expect(coverage.transferable.map((s) => s.skillId)).toEqual(['skill-sql']);
    expect(coverage.needsImprovement.map((s) => s.skillId)).toEqual(['skill-stats']);
    expect(coverage.missing.map((s) => s.skillId)).toContain('skill-viz');
    expect(coverage.coveragePercent).toBeGreaterThan(0);
    expect(coverage.coveragePercent).toBeLessThan(100);
  });

  it('withholds numerical compatibility scores on AI_EXPLORATORY roles', () => {
    const recs = computeDiscoveryRecommendations({
      profile: { skills: { 'skill-qa': 3 }, weeklyHours: 10 },
      riasecResult: { normalizedScores: { R: 20, I: 80, A: 40, S: 50, E: 60, C: 70 } },
    });

    const exploratory = recs.find((r) => r.supportTier === 'AI_EXPLORATORY');
    expect(exploratory).toBeDefined();
    expect(exploratory.interestCompatibility).toBeNull();
    expect(exploratory.skillReadiness).toBeNull();
  });

  it('represents unknown learning resource prices and durations transparently', () => {
    expect(formatCatalogPrice({ pricingCategory: 'PAID', verifiedPrice: null })).toMatch(/unverified/i);
    expect(formatCatalogDuration(null)).toBe('Duration unverified');
  });

  it('renders Mentorship Coming Soon without fake mentors, bookings, or prices', async () => {
    vi.spyOn(authService, 'checkHealth').mockResolvedValue({ status: 'UP' });
    vi.spyOn(authService, 'refresh').mockRejectedValue(new Error('No session'));

    render(
      <MemoryRouter>
        <ToastProvider>
          <AuthProvider>
            <JourneyProvider>
              <MentorshipPage />
            </JourneyProvider>
          </AuthProvider>
        </ToastProvider>
      </MemoryRouter>,
    );

    expect(await screen.findByText(/Coming Soon · v1 Informational Preview/i)).toBeInTheDocument();
    expect(screen.queryByText(/Book Session/i)).not.toBeInTheDocument();
    expect(screen.queryByText(/\$\d+/i)).not.toBeInTheDocument();
  });
});
