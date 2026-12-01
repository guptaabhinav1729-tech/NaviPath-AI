/**
 * Safely converts BIGINT / numeric IDs returned from APIs into decimal strings
 * to prevent JS 53-bit precision loss (ADR-021).
 */
export function toIdString(value) {
  if (value === null || value === undefined) return '';
  return String(value);
}

/**
 * Formats an ISO 8601 UTC timestamp for display in the user's locale.
 */
export function formatUtcTimestamp(isoString) {
  if (!isoString) return 'Not recorded';
  const date = new Date(isoString);
  if (Number.isNaN(date.getTime())) return String(isoString);
  return new Intl.DateTimeFormat(undefined, {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(date);
}

/**
 * Formats duration or price honestly when curated catalog metadata is unknown (Section 11, DEC-008).
 */
export function formatCatalogPrice(resource) {
  if (!resource) return 'Price not specified';
  if (resource.pricingCategory === 'FREE') return 'Free';
  if (resource.verifiedPrice !== null && resource.verifiedPrice !== undefined && resource.currency) {
    return `${resource.currency} ${resource.verifiedPrice}`;
  }
  if (resource.pricingCategory === 'FREEMIUM') return 'Free tier / Paid upgrade (check provider)';
  if (resource.pricingCategory === 'PAID') return 'Paid (exact fee unverified — check official site)';
  return 'Pricing unverified — check official site';
}

export function formatCatalogDuration(hours) {
  if (hours === null || hours === undefined || hours === '') {
    return 'Duration unverified';
  }
  const num = Number(hours);
  if (Number.isNaN(num) || num <= 0) return 'Duration unverified';
  return num === 1 ? '1 hour (approx.)' : `${num} hours (approx.)`;
}

export function createRequestId() {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
    return `req-${crypto.randomUUID()}`;
  }
  return `req-${Date.now().toString(36)}-${Math.random().toString(36).slice(2, 10)}`;
}
