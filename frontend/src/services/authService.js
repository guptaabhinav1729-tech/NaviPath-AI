import axios from 'axios';
import {
  broadcastLogout,
  clearSessionMemory,
  ensureCsrfToken,
  httpClient,
  refreshSessionSingleFlight,
  setAccessToken,
  unwrapEnvelope,
} from './httpClient';

/**
 * Auth & foundation health service strictly aligned with docs/API_CONTRACT.md (M00 / M01).
 */
export const authService = {
  async checkHealth() {
    const response = await axios.get('/actuator/health', { timeout: 3000 });
    return response.data;
  },

  async fetchCsrf() {
    return ensureCsrfToken();
  },

  async register({ fullName, email, password, journey }) {
    await ensureCsrfToken();
    const response = await httpClient.post(
      '/auth/register',
      {
        fullName,
        email,
        password,
        preferredJourney: journey || undefined,
      },
      { _skipAuthRefresh: true },
    );
    const data = unwrapEnvelope(response);
    if (data?.accessToken) {
      setAccessToken(data.accessToken);
    }
    return data;
  },

  async login({ email, password }) {
    await ensureCsrfToken();
    const response = await httpClient.post(
      '/auth/login',
      { email, password },
      { _skipAuthRefresh: true },
    );
    const data = unwrapEnvelope(response);
    if (data?.accessToken) {
      setAccessToken(data.accessToken);
    }
    return data;
  },

  async refresh() {
    const token = await refreshSessionSingleFlight();
    return { accessToken: token };
  },

  async fetchCurrentUser() {
    const response = await httpClient.get('/auth/me');
    return unwrapEnvelope(response);
  },

  async logout() {
    try {
      await ensureCsrfToken();
      await httpClient.post('/auth/logout', {}, { _skipAuthRefresh: true });
    } finally {
      clearSessionMemory();
      broadcastLogout();
    }
  },
};
