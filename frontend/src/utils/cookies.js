/**
 * Reads a non-HttpOnly cookie by name (used exclusively for NAVIPATH_XSRF SPA CSRF token).
 * Never stores or accesses JWT access tokens or HttpOnly refresh cookies.
 */
export function getCookieValue(name) {
  if (typeof document === 'undefined' || !document.cookie) return null;
  const escaped = name.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
  const match = document.cookie.match(new RegExp(`(?:^|;\\s*)${escaped}=([^;]*)`));
  return match ? decodeURIComponent(match[1]) : null;
}
