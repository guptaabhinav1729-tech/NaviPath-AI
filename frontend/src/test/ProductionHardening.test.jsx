import { describe, expect, it, vi, beforeEach } from 'vitest';
import { renderHook, act, waitFor } from '@testing-library/react';
import React from 'react';
import { JourneyProvider } from '../context/JourneyContext';
import { AuthProvider } from '../context/AuthContext';
import { ToastProvider } from '../context/ToastContext';
import { useJourney } from '../hooks/useJourney';
import { useAuth } from '../hooks/useAuth';
import { CANONICAL_SKILLS_CATALOG } from '../constants/skills';
import {
  assessmentService,
  authService,
  goalService,
  profileService,
} from '../services';
import * as servicesIndex from '../services/index';

function wrapper({ children }) {
  return (
    <ToastProvider>
      <AuthProvider>
        <JourneyProvider>{children}</JourneyProvider>
      </AuthProvider>
    </ToastProvider>
  );
}

describe('FE-SPRINT-03: Production Hardening & Live Backend Integration Rules', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    sessionStorage.clear();
    localStorage.clear();

    vi.spyOn(authService, 'checkHealth').mockResolvedValue({ status: 'UP' });
    vi.spyOn(authService, 'refresh').mockRejectedValue(new Error('No session'));
    vi.spyOn(authService, 'login').mockResolvedValue({
      user: { id: '1', email: 'test@example.com', fullName: 'Test User' },
    });
    vi.spyOn(authService, 'logout').mockResolvedValue({ success: true });
    vi.spyOn(authService, 'fetchCurrentUser').mockResolvedValue({
      id: '1',
      email: 'test@example.com',
      fullName: 'Test User',
    });
  });

  it('CANONICAL_SKILLS_CATALOG contains exactly 42 skills aligned with Flyway V2 database migration', () => {
    expect(CANONICAL_SKILLS_CATALOG).toBeDefined();
    expect(Array.isArray(CANONICAL_SKILLS_CATALOG)).toBe(true);
    expect(CANONICAL_SKILLS_CATALOG.length).toBe(42);

    // Verify key canonical skills exist
    const skillIds = CANONICAL_SKILLS_CATALOG.map((s) => s.id);
    expect(skillIds).toContain('sql-relational');
    expect(skillIds).toContain('python');
    expect(skillIds).toContain('java');
    expect(skillIds).toContain('javascript');
    expect(skillIds).toContain('html-css');
    expect(skillIds).toContain('git-version-control');
    expect(skillIds).toContain('accessibility-wcag');
    expect(skillIds).toContain('project-planning-delivery');
    expect(skillIds).toContain('sustainability-esg-analysis');
  });

  it('services/index.js does NOT export domainAdapters (prevents bundle fixture leakage)', () => {
    expect(servicesIndex.domainAdapters).toBeUndefined();
    expect(servicesIndex.CAREER_ROLES_FIXTURE).toBeUndefined();
    expect(servicesIndex.LEARNING_RESOURCES_FIXTURE).toBeUndefined();
    expect(servicesIndex.SKILLS_CATALOG_FIXTURE).toBeUndefined();
  });

  it('honestly propagates errors when live backend profile update fails (no silent mock fallback)', async () => {
    vi.spyOn(profileService, 'updateProfile').mockRejectedValueOnce(
      new Error('Backend 500: Database connection pool exhausted'),
    );

    const { result } = renderHook(
      () => ({
        auth: useAuth(),
        journey: useJourney(),
      }),
      { wrapper },
    );

    await waitFor(() => {
      expect(result.current.auth.isBootstrapping).toBe(false);
    });

    await act(async () => {
      await result.current.auth.login({ email: 'test@example.com', password: 'password' });
    });

    expect(result.current.auth.isLiveAuthenticated).toBe(true);

    await expect(
      result.current.journey.saveProfile({ educationLevel: 'BACHELORS' }),
    ).rejects.toThrow('Backend 500: Database connection pool exhausted');
  });

  it('honestly propagates errors when live backend goal setting fails (no silent mock fallback)', async () => {
    vi.spyOn(goalService, 'setGoal').mockRejectedValueOnce(
      new Error('Backend 404: Career role not found'),
    );

    const { result } = renderHook(
      () => ({
        auth: useAuth(),
        journey: useJourney(),
      }),
      { wrapper },
    );

    await waitFor(() => {
      expect(result.current.auth.isBootstrapping).toBe(false);
    });

    await act(async () => {
      await result.current.auth.login({ email: 'test@example.com', password: 'password' });
    });

    expect(result.current.auth.isLiveAuthenticated).toBe(true);

    await expect(
      result.current.journey.selectActiveGoal('1'),
    ).rejects.toThrow('Backend 404: Career role not found');
  });

  it('honestly propagates errors when live backend assessment submission fails', async () => {
    vi.spyOn(assessmentService, 'submitAssessment').mockRejectedValueOnce(
      new Error('Backend 503: Service Unavailable'),
    );

    const { result } = renderHook(
      () => ({
        auth: useAuth(),
        journey: useJourney(),
      }),
      { wrapper },
    );

    await waitFor(() => {
      expect(result.current.auth.isBootstrapping).toBe(false);
    });

    await act(async () => {
      await result.current.auth.login({ email: 'test@example.com', password: 'password' });
    });

    expect(result.current.auth.isLiveAuthenticated).toBe(true);

    await expect(
      result.current.journey.submitRiasecAssessment({ 1: 5 }),
    ).rejects.toThrow('Backend 503: Service Unavailable');
  });

  it('logout() completely purges user memory state and active session', async () => {
    const { result } = renderHook(
      () => ({
        auth: useAuth(),
        journey: useJourney(),
      }),
      { wrapper },
    );

    await waitFor(() => {
      expect(result.current.auth.isBootstrapping).toBe(false);
    });

    await act(async () => {
      await result.current.auth.login({ email: 'test@example.com', password: 'password' });
    });

    expect(result.current.auth.isLiveAuthenticated).toBe(true);
    expect(result.current.auth.user?.email).toBe('test@example.com');

    await act(async () => {
      await result.current.auth.logout();
    });

    expect(result.current.auth.isLiveAuthenticated).toBe(false);
    expect(result.current.auth.user).toBeNull();
  });
});
