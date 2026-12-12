import { test, expect, type Page } from '@playwright/test';

const password = process.env.SEED_DEMO_PASSWORD;

async function loginAsCandidate(page: Page, target = '/candidate/profile') {
  if (!password) {
    throw new Error('SEED_DEMO_PASSWORD is required to run candidate E2E flows.');
  }
  await page.goto(`/login?returnTo=${encodeURIComponent(target)}`);
  await page.getByLabel('Địa chỉ email').fill('candidate.demo@example.test');
  await page.locator('#login-password').fill(password);
  const responsePromise = page.waitForResponse(
    (r) => r.url().endsWith('/api/auth/login') && r.request().method() === 'POST',
  );
  await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
  expect((await responsePromise).status()).toBe(200);
  await expect(page).toHaveURL(new RegExp(`${target.replaceAll('/', '\\/')}$`));
}

test.describe('FE1 Public & Candidate End-to-End Flows (UI01–UI12, UI24, UI29)', () => {
  test.skip(!password, 'Requires SEED_DEMO_PASSWORD and live local API/Web servers');

  test('Public flow: landing page, jobs list filter, and 404 error page (UI01, UI02, UI29)', async ({
    page,
  }) => {
    await page.goto('/');
    await expect(page.locator('body')).toContainText(/Talento/i);

    await page.goto('/jobs');
    await expect(page.getByTestId('job-list-page')).toBeVisible();

    await page.goto('/route-khong-ton-tai-fe1');
    await expect(page.getByTestId('not-found-page')).toBeVisible();
  });

  test('Candidate flow: login, profile, CV page, applications, saved jobs, notifications, and 403 guard', async ({
    page,
  }) => {
    const pageErrors: string[] = [];
    page.on('pageerror', (err) => pageErrors.push(err.message));

    await loginAsCandidate(page, '/candidate/profile');
    await expect(page.getByTestId('profile-page')).toBeVisible();

    for (const [route, testId] of [
      ['/candidate/cvs', 'cv-list-page'],
      ['/candidate/applications', 'my-applications-page'],
      ['/candidate/saved-jobs', 'saved-jobs-page'],
      ['/notifications', 'notifications-page'],
    ] as const) {
      await page.goto(route);
      await expect(page.getByTestId(testId)).toBeVisible();
    }

    // Candidate must be blocked from Recruiter and Admin portals (FE42 / UI29)
    await page.goto('/recruiter/jobs');
    await expect(page).toHaveURL(/\/403$/);
    await page.goto('/admin/users');
    await expect(page).toHaveURL(/\/403$/);

    expect(pageErrors).toEqual([]);
  });

  for (const vp of [
    { name: 'mobile-360', width: 360, height: 800 },
    { name: 'tablet-768', width: 768, height: 1024 },
    { name: 'desktop-1366', width: 1366, height: 768 },
  ]) {
    test(`Responsive layout check on /jobs at ${vp.name}`, async ({ page }) => {
      await page.setViewportSize({ width: vp.width, height: vp.height });
      await page.goto('/jobs');
      await expect(page.getByTestId('job-list-page')).toBeVisible();
      const overflow = await page.evaluate(
        () => document.documentElement.scrollWidth - document.documentElement.clientWidth,
      );
      expect(overflow).toBeLessThanOrEqual(8);
    });
  }
});
