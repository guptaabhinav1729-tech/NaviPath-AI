/**
 * Parses RFC 9457 Problem Details (application/problem+json) and network errors
 * into a clean, user-friendly structure without leaking internals.
 */
export function parseApiError(error) {
  if (!error) {
    return {
      status: 0,
      code: 'UNKNOWN_ERROR',
      title: 'Unexpected error',
      message: 'An unexpected error occurred. Please try again.',
      traceId: null,
      fieldErrors: {},
      isNetworkError: false,
      isUnavailable: false,
    };
  }

  // Network / backend offline error
  if (!error.response) {
    const isTimeout = error.code === 'ECONNABORTED';
    return {
      status: 0,
      code: isTimeout ? 'REQUEST_TIMEOUT' : 'BACKEND_UNREACHABLE',
      title: isTimeout ? 'Request timed out' : 'Backend service unavailable',
      message: isTimeout
        ? 'The server took too long to respond. Please try again.'
        : 'Unable to reach the NaviPath backend API (port 9091). Verify the backend server is running or use Development Fixture Preview while backend modules are pending.',
      traceId: null,
      fieldErrors: {},
      isNetworkError: true,
      isUnavailable: true,
    };
  }

  const { status, data } = error.response;
  const fieldErrors = {};

  if (data && Array.isArray(data.errors)) {
    for (const item of data.errors) {
      if (item && item.field && item.message && !Object.hasOwn(fieldErrors, item.field)) {
        fieldErrors[item.field] = item.message;
      }
    }
  }

  const fallbackByStatus = {
    400: 'Please review the highlighted fields and try again.',
    401: 'Your session is invalid or has expired. Please sign in again.',
    403: 'This action could not be authorized or CSRF verification failed.',
    404: 'The requested resource could not be found.',
    409: 'This record conflicts with existing data.',
    429: 'Too many requests. Please wait briefly before trying again.',
    500: 'An unexpected server error occurred. Please try again shortly.',
    502: 'The backend server at localhost:9091 is currently unreachable.',
    503: 'This service is temporarily unavailable.',
  };

  return {
    status,
    code: data?.code || `HTTP_${status}`,
    title: data?.title || 'Request failed',
    message: data?.detail || data?.message || fallbackByStatus[status] || 'Request failed. Please try again.',
    traceId: data?.traceId || data?.requestId || null,
    fieldErrors,
    isNetworkError: false,
    isUnavailable: status === 502 || status === 503,
  };
}
