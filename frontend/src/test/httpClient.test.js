import { beforeEach, describe, expect, it, vi } from 'vitest';
import {
  clearSessionMemory,
  getAccessToken,
  httpClient,
  setAccessToken,
} from '../services/httpClient';
import { parseApiError } from '../utils/apiError';

describe('httpClient security, CSRF, and single-flight refresh', () => {
  beforeEach(() => {
    clearSessionMemory();
    localStorage.clear();
    sessionStorage.clear();
    document.cookie = 'NAVIPATH_XSRF=; expires=Thu, 01 Jan 1970 00:00:00 GMT; path=/';
  });

  it('stores access token strictly in memory and never in Web Storage', () => {
    setAccessToken('mem-token-abc');
    expect(getAccessToken()).toBe('mem-token-abc');
    expect(localStorage.length).toBe(0);
    expect(sessionStorage.length).toBe(0);

    clearSessionMemory();
    expect(getAccessToken()).toBeNull();
  });

  it('attaches X-XSRF-TOKEN from NAVIPATH_XSRF cookie and Bearer header on requests', async () => {
    document.cookie = 'NAVIPATH_XSRF=xsrf-test-123; path=/';
    setAccessToken('jwt-in-mem');

    const capturedHeaders = [];
    const originalAdapter = httpClient.defaults.adapter;
    httpClient.defaults.adapter = async (config) => {
      capturedHeaders.push({ url: config.url, headers: { ...config.headers } });
      return {
        data: { success: true, data: { ok: true }, requestId: 'req-1' },
        status: 200,
        statusText: 'OK',
        headers: {},
        config,
      };
    };

    try {
      await httpClient.post('/auth/logout', {});
      await httpClient.get('/auth/me');
    } finally {
      httpClient.defaults.adapter = originalAdapter;
    }

    expect(capturedHeaders[0].headers['X-XSRF-TOKEN']).toBe('xsrf-test-123');
    expect(capturedHeaders[0].headers['X-Request-Id']).toBeTruthy();
    expect(capturedHeaders[1].headers.Authorization).toBe('Bearer jwt-in-mem');
  });

  it('coalesces concurrent 401 responses behind a single /auth/refresh call', async () => {
    document.cookie = 'NAVIPATH_XSRF=xsrf-refresh-1; path=/';
    setAccessToken('expired-token');

    let refreshCallCount = 0;
    const originalAdapter = httpClient.defaults.adapter;

    httpClient.defaults.adapter = async (config) => {
      if (config.url?.includes('/auth/refresh')) {
        refreshCallCount += 1;
        await new Promise((resolve) => setTimeout(resolve, 20));
        return {
          data: { success: true, data: { accessToken: 'fresh-token-999' } },
          status: 200,
          statusText: 'OK',
          headers: {},
          config,
        };
      }

      const authHeader = config.headers?.Authorization;
      if (authHeader !== 'Bearer fresh-token-999') {
        const error = new Error('Unauthorized');
        error.config = config;
        error.response = {
          status: 401,
          data: {
            type: 'about:blank',
            title: 'Unauthorized',
            status: 401,
            detail: 'Expired token',
            code: 'TOKEN_EXPIRED',
          },
        };
        throw error;
      }

      return {
        data: { success: true, data: { endpoint: config.url } },
        status: 200,
        statusText: 'OK',
        headers: {},
        config,
      };
    };

    try {
      const [res1, res2] = await Promise.all([
        httpClient.get('/profile'),
        httpClient.get('/dashboard'),
      ]);
      expect(refreshCallCount).toBe(1);
      expect(res1.data.data.endpoint).toBe('/profile');
      expect(res2.data.data.endpoint).toBe('/dashboard');
      expect(getAccessToken()).toBe('fresh-token-999');
    } finally {
      httpClient.defaults.adapter = originalAdapter;
    }
  });

  it('parses RFC 9457 Problem Details including fieldErrors and traceId', () => {
    const parsed = parseApiError({
      response: {
        status: 400,
        data: {
          type: 'about:blank',
          title: 'Validation failed',
          status: 400,
          detail: 'One or more request fields are invalid.',
          code: 'VALIDATION_ERROR',
          traceId: 'req-trace-77',
          errors: [{ field: 'email', message: 'Must be a valid email address.' }],
        },
      },
    });

    expect(parsed.status).toBe(400);
    expect(parsed.code).toBe('VALIDATION_ERROR');
    expect(parsed.traceId).toBe('req-trace-77');
    expect(parsed.fieldErrors.email).toBe('Must be a valid email address.');
    expect(vi.isMockFunction(parsed)).toBe(false);
  });
});
