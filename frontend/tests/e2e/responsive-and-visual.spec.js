import { expect, test } from '@playwright/test';

const VIEWPORTS = [
  { name: 'mobile-360', width: 360, height: 740 },
  { name: 'mobile-390', width: 390, height: 844 },
  { name: 'tablet-768', width: 768, height: 1024 },
  { name: 'laptop-1024', width: 1024, height: 768 },
  { name: 'desktop-1280', width: 1280, height: 800 },
  { name: 'desktop-1440', width: 1440, height: 900 },
];

test.describe('NaviPath AI Responsive Layout & Viewport Verification', () => {
  test.beforeEach(async ({ page }) => {
    await page.route('**/actuator/health', async (route) => {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({ status: 'UP' }),
      });
    });

    await page.route('**/api/v1/auth/csrf', async (route) => {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        headers: {
          'x-xsrf-token': 'e2e-xsrf-token',
          'set-cookie': 'NAVIPATH_XSRF=e2e-xsrf-token; Path=/; SameSite=Lax',
        },
        body: JSON.stringify({ success: true, data: { token: 'e2e-xsrf-token' }, requestId: 'req-csrf' }),
      });
    });

    await page.route('**/api/v1/auth/refresh', async (route) => {
      await route.fulfill({
        status: 401,
        contentType: 'application/problem+json',
        body: JSON.stringify({ title: 'Unauthorized', status: 401, code: 'NO_SESSION' }),
      });
    });
  });

  for (const vp of VIEWPORTS) {
    test(`renders landing page cleanly on viewport ${vp.name} (${vp.width}x${vp.height}) with no horizontal overflow`, async ({
      page,
    }) => {
      const pageErrors = [];
      page.on('pageerror', (err) => pageErrors.push(err.message));

      await page.setViewportSize({ width: vp.width, height: vp.height });
      await page.goto('/');

      await expect(
        page.getByRole('heading', { name: /From Career Confusion to Career Execution/i }),
      ).toBeVisible();

      // Ensure no horizontal scrollbar overflow
      const hasOverflow = await page.evaluate(
        () => document.documentElement.scrollWidth > document.documentElement.clientWidth + 1,
      );
      expect(hasOverflow).toBe(false);

      // Capture screenshot for frontend verification catalog
      await page.screenshot({
        path: `verification/screenshots/landing-${vp.name}.png`,
        fullPage: false,
      });

      expect(pageErrors).toEqual([]);
    });
  }

  test('verifies all core authenticated viewports in fixture preview with zero overflow and captured screenshots', async ({
    page,
  }) => {
    const pageErrors = [];
    page.on('pageerror', (err) => pageErrors.push(err.message));

    await page.setViewportSize({ width: 1280, height: 800 });
    await page.goto('/login');

    // Enter fixture preview
    await page.getByRole('button', { name: /Preview UI with Development Fixtures/i }).click();
    await expect(page).toHaveURL(/\/dashboard/);

    const routesToVerify = [
      { path: '/dashboard', name: 'dashboard' },
      { path: '/onboarding', name: 'onboarding' },
      { path: '/assessment', name: 'assessment' },
      { path: '/discovery', name: 'discovery' },
      { path: '/transition', name: 'transition' },
      { path: '/learning', name: 'learning' },
      { path: '/roadmap', name: 'roadmap' },
      { path: '/passport', name: 'passport' },
      { path: '/mentorship', name: 'mentorship' },
    ];

    for (const route of routesToVerify) {
      await page.goto(route.path);
      await page.waitForLoadState('domcontentloaded');

      // Check overflow on desktop (1280px)
      const desktopOverflow = await page.evaluate(
        () => document.documentElement.scrollWidth > document.documentElement.clientWidth + 1,
      );
      expect(desktopOverflow).toBe(false);

      await page.screenshot({
        path: `verification/screenshots/${route.name}-desktop.png`,
        fullPage: false,
      });

      // Check overflow on mobile (390px)
      await page.setViewportSize({ width: 390, height: 844 });
      const mobileOverflow = await page.evaluate(
        () => document.documentElement.scrollWidth > document.documentElement.clientWidth + 1,
      );
      expect(mobileOverflow).toBe(false);

      await page.screenshot({
        path: `verification/screenshots/${route.name}-mobile.png`,
        fullPage: false,
      });

      // Reset to desktop for next route
      await page.setViewportSize({ width: 1280, height: 800 });
    }

    expect(pageErrors).toEqual([]);
  });
});
