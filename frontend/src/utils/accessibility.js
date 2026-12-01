/**
 * Sets consistent SPA document titles per route (WCAG 2.4.2 Page Titled).
 */
export function buildPageTitle(pageTitle) {
  return pageTitle ? `${pageTitle} | NaviPath AI` : 'NaviPath AI | From Career Confusion to Career Execution';
}

/**
 * Finds the first invalid control inside a form and moves focus cleanly.
 */
export function focusFirstInvalidControl(formElement) {
  if (!formElement) return false;
  const firstInvalid = formElement.querySelector('[aria-invalid="true"], :user-invalid, :invalid');
  if (firstInvalid && typeof firstInvalid.focus === 'function') {
    firstInvalid.focus();
    return true;
  }
  return false;
}
