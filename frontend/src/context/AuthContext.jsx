import { useCallback, useEffect, useMemo, useState } from 'react';
import { AuthContext } from './contexts';
import {
  authService,
  clearSessionMemory,
  registerAuthHandlers,
  subscribeCrossTabAuth,
} from '../services';
import { normalizeJourneyId } from '../constants/journeys';

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [authMode, setAuthMode] = useState('unauthenticated'); // 'unauthenticated' | 'live' | 'fixture_preview'
  const [selectedJourney, setSelectedJourneyState] = useState(null);
  const [isBootstrapping, setIsBootstrapping] = useState(true);
  const [backendStatus, setBackendStatus] = useState('checking'); // 'checking' | 'up' | 'unreachable'

  const setSelectedJourney = useCallback((journeyId) => {
    const normalized = normalizeJourneyId(journeyId);
    setSelectedJourneyState(normalized);
  }, []);

  const refreshBackendHealth = useCallback(async () => {
    try {
      const result = await authService.checkHealth();
      setBackendStatus(result?.status === 'UP' ? 'up' : 'unreachable');
      return result?.status === 'UP';
    } catch {
      setBackendStatus('unreachable');
      return false;
    }
  }, []);

  // Register memory-auth expiration + multi-tab logout synchronization
  useEffect(() => {
    registerAuthHandlers({
      onSessionExpired: () => {
        setUser(null);
        setAuthMode((prev) => (prev === 'live' ? 'unauthenticated' : prev));
      },
    });
    const unsubscribe = subscribeCrossTabAuth(() => {
      setUser(null);
      setAuthMode('unauthenticated');
    });
    return () => {
      registerAuthHandlers({});
      unsubscribe();
    };
  }, []);

  // Attempt silent session restoration via HttpOnly refresh cookie (ADR-012 / ADR-013)
  useEffect(() => {
    let active = true;
    async function bootstrap() {
      const healthy = await refreshBackendHealth();
      if (!active) return;
      if (!healthy) {
        setIsBootstrapping(false);
        return;
      }
      try {
        await authService.refresh();
        const me = await authService.fetchCurrentUser();
        if (!active) return;
        setUser(me || { email: 'authenticated-user' });
        setAuthMode('live');
        if (me?.preferredJourney) {
          setSelectedJourneyState(normalizeJourneyId(me.preferredJourney));
        }
      } catch {
        if (!active) return;
        clearSessionMemory();
        setUser(null);
        setAuthMode('unauthenticated');
      } finally {
        if (active) {
          setIsBootstrapping(false);
        }
      }
    }
    bootstrap();
    return () => {
      active = false;
    };
  }, [refreshBackendHealth]);

  const login = useCallback(async ({ email, password }) => {
    const authPayload = await authService.login({ email, password });
    let profileIdentity = authPayload?.user || null;
    if (!profileIdentity) {
      try {
        profileIdentity = await authService.fetchCurrentUser();
      } catch {
        profileIdentity = { email };
      }
    }
    setUser(profileIdentity);
    setAuthMode('live');
    if (profileIdentity?.preferredJourney) {
      setSelectedJourneyState(normalizeJourneyId(profileIdentity.preferredJourney));
    }
    return profileIdentity;
  }, []);

  const register = useCallback(
    async ({ fullName, email, password, journey }) => {
      const effectiveJourney = normalizeJourneyId(journey) || selectedJourney;
      const authPayload = await authService.register({
        fullName,
        email,
        password,
        journey: effectiveJourney,
      });
      let profileIdentity = authPayload?.user || null;
      if (!profileIdentity) {
        try {
          profileIdentity = await authService.fetchCurrentUser();
        } catch {
          profileIdentity = { fullName, email, preferredJourney: effectiveJourney };
        }
      }
      setUser(profileIdentity);
      setAuthMode('live');
      if (effectiveJourney) {
        setSelectedJourneyState(effectiveJourney);
      }
      return profileIdentity;
    },
    [selectedJourney],
  );

  const logout = useCallback(async () => {
    if (authMode === 'live') {
      await authService.logout();
    } else {
      clearSessionMemory();
    }
    setUser(null);
    setSelectedJourneyState(null);
    setAuthMode('unauthenticated');
  }, [authMode]);

  const enterFixturePreview = useCallback(
    (journeyOverride) => {
      if (!import.meta.env.DEV) {
        console.warn('enterFixturePreview is disabled in production environments.');
        return;
      }
      clearSessionMemory();
      const chosenJourney = normalizeJourneyId(journeyOverride) || selectedJourney || 'DISCOVER';
      setSelectedJourneyState(chosenJourney);
      setUser({
        id: 'fixture-preview-user',
        fullName: 'Development Fixture Preview',
        email: 'fixture-preview@local.invalid',
        preferredJourney: chosenJourney,
        isDevelopmentFixture: true,
      });
      setAuthMode('fixture_preview');
    },
    [selectedJourney],
  );

  const value = useMemo(
    () => ({
      user,
      authMode,
      isAuthenticated: authMode === 'live' || authMode === 'fixture_preview',
      isLiveAuthenticated: authMode === 'live',
      isFixtureMode: authMode === 'fixture_preview',
      isBootstrapping,
      backendStatus,
      selectedJourney,
      setSelectedJourney,
      refreshBackendHealth,
      login,
      register,
      logout,
      enterFixturePreview,
    }),
    [
      user,
      authMode,
      isBootstrapping,
      backendStatus,
      selectedJourney,
      setSelectedJourney,
      refreshBackendHealth,
      login,
      register,
      logout,
      enterFixturePreview,
    ],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
