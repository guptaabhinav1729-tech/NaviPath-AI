import axios from 'axios';
import { getCookieValue } from '../utils/cookies';
import { createRequestId } from '../utils/formatters';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api/v1';
const CSRF_COOKIE_NAME = 'NAVIPATH_XSRF';
const AUTH_CHANNEL_NAME = 'navipath-auth-sync';

// Strictly in-memory token store (ADR-012, DEC-006).
// Never store tokens in localStorage, sessionStorage, or JS-accessible cookies.
let accessTokenMemory = null;
let cachedCsrfHeaderToken = null;
let refreshPromise = null;
let sessionExpiredHandler = null;
let tokenUpdatedHandler = null;

const authChannel =
  typeof BroadcastChannel !== 'undefined' ? new BroadcastChannel(AUTH_CHANNEL_NAME) : null;

export function getAccessToken() {
  return accessTokenMemory;
}

export function setAccessToken(token) {
  accessTokenMemory = token || null;
  if (typeof tokenUpdatedHandler === 'function') {
    tokenUpdatedHandler(accessTokenMemory);
  }
}

export function clearSessionMemory() {
  accessTokenMemory = null;
  if (typeof tokenUpdatedHandler === 'function') {
    tokenUpdatedHandler(null);
  }
}

export function registerAuthHandlers({ onSessionExpired, onTokenUpdated } = {}) {
  sessionExpiredHandler = onSessionExpired || null;
  tokenUpdatedHandler = onTokenUpdated || null;
}

export function subscribeCrossTabAuth(onRemoteLogout) {
  if (!authChannel) return () => {};
  const handler = (event) => {
    if (event?.data?.type === 'LOGOUT') {
      clearSessionMemory();
      if (typeof onRemoteLogout === 'function') {
        onRemoteLogout();
      }
    }
  };
  authChannel.addEventListener('message', handler);
  return () => authChannel.removeEventListener('message', handler);
}

export function broadcastLogout() {
  if (authChannel) {
    authChannel.postMessage({ type: 'LOGOUT', timestamp: Date.now() });
  }
}

export function getCsrfTokenValue() {
  return getCookieValue(CSRF_COOKIE_NAME) || cachedCsrfHeaderToken || null;
}

export const httpClient = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true,
  timeout: 15000,
  headers: {
    Accept: 'application/json',
    'Content-Type': 'application/json',
  },
});

const CSRF_AUTH_PATHS = ['/auth/register', '/auth/login', '/auth/refresh', '/auth/logout'];

function requiresCsrf(config) {
  const method = (config.method || 'get').toLowerCase();
  if (!['post', 'put', 'patch', 'delete'].includes(method)) return false;
  const url = config.url || '';
  return CSRF_AUTH_PATHS.some((path) => url.includes(path));
}

function isAuthBootstrapEndpoint(url = '') {
  return (
    url.includes('/auth/csrf') ||
    url.includes('/auth/login') ||
    url.includes('/auth/register') ||
    url.includes('/auth/refresh')
  );
}

export async function ensureCsrfToken() {
  const existing = getCsrfTokenValue();
  if (existing) return existing;

  const response = await httpClient.get('/auth/csrf');
  const headerToken = response?.headers?.['x-xsrf-token'];
  if (headerToken) {
    cachedCsrfHeaderToken = headerToken;
  }
  return getCsrfTokenValue();
}

async function executeRefreshRequest() {
  await ensureCsrfToken();
  const csrfToken = getCsrfTokenValue();
  const response = await httpClient.post(
    '/auth/refresh',
    {},
    {
      _skipAuthRefresh: true,
      headers: csrfToken ? { 'X-XSRF-TOKEN': csrfToken } : {},
    },
  );
  const payload = response?.data?.success ? response.data.data : response.data;
  const newToken = payload?.accessToken || null;
  if (!newToken) {
    throw new Error('Refresh response did not include an access token.');
  }
  setAccessToken(newToken);
  return newToken;
}

/**
 * Single-flight refresh across concurrent requests in the same tab, serialized
 * across browser tabs via Web Locks API when supported to prevent false reuse revocation.
 */
export function refreshSessionSingleFlight() {
  if (refreshPromise) return refreshPromise;

  const runRefresh = () => {
    if (typeof navigator !== 'undefined' && navigator.locks && typeof navigator.locks.request === 'function') {
      return navigator.locks.request('navipath-auth-refresh-lock', async () => executeRefreshRequest());
    }
    return executeRefreshRequest();
  };

  refreshPromise = runRefresh()
    .catch((err) => {
      clearSessionMemory();
      if (typeof sessionExpiredHandler === 'function') {
        sessionExpiredHandler();
      }
      throw err;
    })
    .finally(() => {
      refreshPromise = null;
    });

  return refreshPromise;
}

httpClient.interceptors.request.use((config) => {
  config.headers = config.headers || {};
  if (!config.headers['X-Request-Id']) {
    config.headers['X-Request-Id'] = createRequestId();
  }

  if (accessTokenMemory && !isAuthBootstrapEndpoint(config.url)) {
    config.headers.Authorization = `Bearer ${accessTokenMemory}`;
  }

  if (requiresCsrf(config)) {
    const csrfToken = getCsrfTokenValue();
    if (csrfToken && !config.headers['X-XSRF-TOKEN']) {
      config.headers['X-XSRF-TOKEN'] = csrfToken;
    }
  }

  return config;
});

httpClient.interceptors.response.use(
  (response) => {
    const headerToken = response?.headers?.['x-xsrf-token'];
    if (headerToken) {
      cachedCsrfHeaderToken = headerToken;
    }
    return response;
  },
  async (error) => {
    const originalConfig = error?.config;
    const status = error?.response?.status;

    if (
      status === 401 &&
      originalConfig &&
      !originalConfig._retry &&
      !originalConfig._skipAuthRefresh &&
      !isAuthBootstrapEndpoint(originalConfig.url)
    ) {
      originalConfig._retry = true;
      try {
        const refreshedToken = await refreshSessionSingleFlight();
        originalConfig.headers = originalConfig.headers || {};
        originalConfig.headers.Authorization = `Bearer ${refreshedToken}`;
        return httpClient(originalConfig);
      } catch (refreshErr) {
        return Promise.reject(refreshErr);
      }
    }

    return Promise.reject(error);
  },
);

export function unwrapEnvelope(response) {
  const body = response?.data;
  if (body && body.success === true && Object.hasOwn(body, 'data')) {
    return body.data;
  }
  return body;
}

export function unwrapPaginatedEnvelope(response) {
  const body = response?.data;
  if (body && body.success === true && Object.hasOwn(body, 'data')) {
    return {
      items: body.data || [],
      meta: body.meta || { page: 0, size: 20, totalElements: 0, totalPages: 0 },
      requestId: body.requestId || null,
    };
  }
  return {
    items: Array.isArray(body) ? body : [],
    meta: { page: 0, size: 20, totalElements: 0, totalPages: 0 },
    requestId: null,
  };
}
