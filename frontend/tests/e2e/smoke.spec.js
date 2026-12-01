import { expect, test } from '@playwright/test';

test.describe('NaviPath AI Frontend E2E Smoke & User Journeys', () => {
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

  test('loads landing page on port 5174 without runtime errors or horizontal overflow', async ({
    page,
  }) => {
    const pageErrors = [];
    const consoleErrors = [];
    page.on('pageerror', (err) => pageErrors.push(err.message));
    page.on('console', (msg) => {
      if (msg.type() === 'error') {
        const text = msg.text();
        if (!text.includes('401')) {
          consoleErrors.push(text);
        }
      }
    });

    await page.setViewportSize({ width: 1280, height: 800 });
    await page.goto('/');

    await expect(
      page.getByRole('heading', { name: /From Career Confusion to Career Execution/i }),
    ).toBeVisible();
    await expect(page.getByRole('button', { name: /Discover My Career/i }).first()).toBeVisible();
    await expect(page.getByRole('button', { name: /Switch My Career/i }).first()).toBeVisible();
    await expect(page.getByRole('button', { name: /Advance My Career/i }).first()).toBeVisible();

    const desktopOverflow = await page.evaluate(
      () => document.documentElement.scrollWidth > document.documentElement.clientWidth,
    );
    expect(desktopOverflow).toBe(false);

    // Responsive mobile viewport check (360px)
    await page.setViewportSize({ width: 360, height: 780 });
    const mobileOverflow = await page.evaluate(
      () => document.documentElement.scrollWidth > document.documentElement.clientWidth,
    );
    expect(mobileOverflow).toBe(false);

    expect(pageErrors).toEqual([]);
    expect(consoleErrors).toEqual([]);
  });

  test('navigates core flows end-to-end in Development Fixture Preview without storing auth tokens in Web Storage', async ({
    page,
  }) => {
    const pageErrors = [];
    const consoleErrors = [];
    page.on('pageerror', (err) => pageErrors.push(err.message));
    page.on('console', (msg) => {
      if (msg.type() === 'error') {
        const text = msg.text();
        if (!text.includes('401')) {
          consoleErrors.push(text);
        }
      }
    });

    await page.setViewportSize({ width: 1280, height: 800 });
    await page.goto('/');

    // 1. Click Discover My Career -> Register preserves DISCOVER
    await page.getByRole('button', { name: /Discover My Career/i }).first().click();
    await expect(page).toHaveURL(/\/register\?journey=DISCOVER/);

    // 2. Enter Development Fixture Preview
    await page.getByRole('button', { name: /Continue in Fixture Preview/i }).click();
    await expect(page).toHaveURL(/\/onboarding\?journey=DISCOVER/);
    await expect(page.getByText(/Development Fixture Mode:/i)).toBeVisible();

    // 3. Complete 4-step Onboarding
    await page.getByLabel(/Education level/i).fill('B.Sc. Computer Science');
    await page.getByRole('button', { name: /Next step/i }).click();

    await page.getByLabel(/Career & subject interests/i).fill('Data modeling and accessible products');
    await page.getByRole('button', { name: /Next step/i }).click();

    await page.getByLabel(/SQL & Relational/i).selectOption('3');
    await page.getByRole('button', { name: /Next step/i }).click();

    await page.getByLabel(/I confirm these self-reported details/i).check();
    await page.getByRole('button', { name: /Save profile & continue/i }).click();

    // 4. RIASEC Assessment
    await expect(page).toHaveURL(/\/assessment/);
    await page.getByRole('button', { name: /Begin 60-Item Assessment/i }).click();
    await page.getByRole('button', { name: /Fill Sample Answers/i }).click();
    await page.getByRole('button', { name: '10', exact: true }).click();
    await page.getByRole('button', { name: /Review & Submit Assessment/i }).click();
    await page.getByRole('button', { name: /Confirm & View Results/i }).click();
    await expect(page.getByText(/Your Top Holland Code:/i)).toBeVisible();

    // 5. Career Discovery -> Set Active Goal -> Roadmap
    await page.getByRole('button', { name: /Explore Career Matches/i }).click();
    await expect(page).toHaveURL(/\/discovery/);
    await page.getByRole('button', { name: /Set as (Active )?Goal|Set Active Goal/i }).first().click();

    // 6. Navigate to Transition, Learning Hub, Roadmap, Dashboard, Passport, Mentorship
    await page.getByRole('link', { name: 'Transition', exact: true }).click();
    await expect(page.getByRole('heading', { name: /Skill-Coverage Readiness/i })).toBeVisible();

    await page.getByRole('link', { name: 'Learning Hub', exact: true }).click();
    await expect(page.getByRole('heading', { name: /Verified Learning Hub/i })).toBeVisible();
    await page.getByRole('button', { name: /^Bookmark$/i }).first().click();

    await page.getByRole('link', { name: 'Roadmap', exact: true }).click();
    await expect(page.getByRole('heading', { name: /Roadmap:/i })).toBeVisible();
    await page.getByRole('button', { name: /Mark (Done|Milestone Complete)/i }).first().click();

    await page.getByRole('link', { name: 'Passport', exact: true }).click();
    await page.getByLabel(/Project title/i).fill('SQL Analytics Portfolio Case Study');
    await page.getByRole('button', { name: /Record Practical Project/i }).click();
    await expect(page.getByText('SQL Analytics Portfolio Case Study')).toBeVisible();

    await page.getByRole('link', { name: 'Dashboard', exact: true }).click();
    await expect(page.getByText(/1 \/ \d+ Milestones/i)).toBeVisible();

    await page.getByRole('link', { name: 'Mentorship', exact: true }).click();
    await expect(page.getByText(/Coming Soon · v1 Informational Preview/i)).toBeVisible();

    // 7. Confirm zero auth tokens in Web Storage
    const storageCheck = await page.evaluate(() => ({
      local: localStorage.length,
      session: sessionStorage.length,
    }));
    expect(storageCheck).toEqual({ local: 0, session: 0 });
    expect(pageErrors).toEqual([]);
    expect(consoleErrors).toEqual([]);
  });

  test('executes M01 CSRF + memory-JWT login and logout handshake against mocked auth contract', async ({
    page,
  }) => {
    const captured = { loginCsrf: null, meAuth: null, logoutCsrf: null };

    await page.route('**/api/v1/auth/login', async (route) => {
      captured.loginCsrf = route.request().headers()['x-xsrf-token'];
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          success: true,
          data: { accessToken: 'e2e-jwt-memory-token' },
          requestId: 'req-login',
        }),
      });
    });

    await page.route('**/api/v1/auth/me', async (route) => {
      captured.meAuth = route.request().headers().authorization;
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          success: true,
          data: { id: '42', fullName: 'Asha Learner', email: 'asha@example.com', preferredJourney: 'ADVANCE' },
          requestId: 'req-me',
        }),
      });
    });

    await page.route('**/api/v1/auth/logout', async (route) => {
      captured.logoutCsrf = route.request().headers()['x-xsrf-token'];
      await route.fulfill({ status: 204, body: '' });
    });

    await page.goto('/login');
    await page.getByLabel(/Email address/i).fill('asha@example.com');
    await page.getByRole('textbox', { name: 'Password' }).fill('SecurePass!1');
    await page.getByRole('button', { name: /^Sign in$/i }).click();

    await expect(page).toHaveURL(/\/dashboard/);
    await expect(page.getByRole('heading', { name: /Welcome, Asha Learner/i })).toBeVisible();
    expect(captured.loginCsrf).toBe('e2e-xsrf-token');
    expect(captured.meAuth).toBe('Bearer e2e-jwt-memory-token');

    const storageCheck = await page.evaluate(() => ({
      local: localStorage.length,
      session: sessionStorage.length,
    }));
    expect(storageCheck).toEqual({ local: 0, session: 0 });

    const logoutResponsePromise = page.waitForResponse('**/api/v1/auth/logout');
    await page.getByRole('button', { name: /Sign out/i }).click();
    await logoutResponsePromise;
    await expect(page).toHaveURL('/');
    await expect(page.getByRole('link', { name: /Log in/i }).first()).toBeVisible();
    expect(captured.logoutCsrf).toBe('e2e-xsrf-token');
  });
});
