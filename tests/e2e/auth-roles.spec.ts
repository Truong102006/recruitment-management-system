import { test, expect, type Page } from '@playwright/test';
import { loginWithRetry, retryAfterSeconds } from './support/login';
import { Prisma, PrismaClient } from '@prisma/client';
import { randomUUID } from 'node:crypto';

const dbUrl = new URL(process.env.DATABASE_URL ?? '');
if (
  !['127.0.0.1', 'localhost'].includes(dbUrl.hostname) ||
  dbUrl.pathname !== '/recruitment_demo'
) {
  throw new Error('Run auth role E2E with --env-file=.env.local-demo against recruitment_demo.');
}
const password = process.env.SEED_DEMO_PASSWORD;
if (!password) throw new Error('SEED_DEMO_PASSWORD is required for role E2E.');
const prefix = `browser-${randomUUID()}`;
test.use({ trace: 'off' });

async function login(page: Page, key: string, target: string) {
  await loginWithRetry(page, `${key}.demo@example.test`, password!, target);
}

test.afterAll(async () => {
  const db = new PrismaClient();
  try {
    const ids = (await db.userAccount.findMany({ where: { email: { startsWith: prefix } } })).map(
      (u) => u.id,
    );
    if (!ids.length) return;
    await db.$transaction(async (tx) => {
      // Lock this run's events before removing dependents while the mail worker is active.
      const events = await tx.$queryRaw<{ id: string }[]>`
        SELECT id FROM outbox_event
        WHERE aggregate_id IN (${Prisma.join(ids.map((id) => Prisma.sql`${id}::uuid`))})
        FOR UPDATE
      `;
      const eventIds = events.map((event) => event.id);
      await tx.emailDelivery.deleteMany({ where: { eventId: { in: eventIds } } });
      await tx.notification.deleteMany({ where: { eventId: { in: eventIds } } });
      await tx.outboxEvent.deleteMany({ where: { id: { in: eventIds } } });
      await tx.authSession.deleteMany({ where: { userId: { in: ids } } });
      await tx.authToken.deleteMany({ where: { userId: { in: ids } } });
      await tx.candidateProfile.deleteMany({ where: { userId: { in: ids } } });
      await tx.userRole.deleteMany({ where: { userId: { in: ids } } });
      await tx.userAccount.deleteMany({ where: { id: { in: ids } } });
    });
  } finally {
    await db.$disconnect();
  }
});

test('guest cannot open candidate, recruiter, admin or interview routes', async ({ page }) => {
  for (const target of ['/candidate/profile', '/recruiter/jobs', '/admin/users', '/interviews']) {
    await page.goto(target);
    await expect(page).toHaveURL(/\/login\?returnTo=/);
    expect(new URL(page.url()).searchParams.get('returnTo')).toBe(target);
  }
});

for (const role of [
  { key: 'admin', path: '/admin/users', pageId: 'ui27-admin-users', deny: '/recruiter/jobs' },
  { key: 'owner', path: '/recruiter/jobs', pageId: 'ui17-jobs-list', deny: '/admin/users' },
  { key: 'recruiter', path: '/recruiter/jobs', pageId: 'ui17-jobs-list', deny: '/admin/users' },
  { key: 'interviewer', path: '/interviews', pageId: 'ui13-interviews', deny: '/recruiter/jobs' },
  { key: 'candidate', path: '/candidate/profile', pageId: 'profile-page', deny: '/admin/users' },
]) {
  test(`${role.key}: browser login, allowed screen, denied route and logout`, async ({
    page,
  }, info) => {
    const errors: string[] = [];
    page.on('pageerror', (error) => errors.push(error.message));
    await login(page, role.key, role.path);
    await expect(page.getByTestId(role.pageId)).toBeVisible();
    if (role.key === 'owner' || role.key === 'recruiter') {
      // Other suites add jobs to this company, so the seeded job is not always on page one.
      await page.goto('/recruiter/jobs/51000000-0000-4000-8000-000000000001/edit');
      await expect(page.getByTestId('job-title-input')).toHaveValue(
        'Local Demo Recruitment: Software Engineer',
      );
      await page.goto(role.path);
      await expect(page.getByTestId(role.pageId)).toBeVisible();
    }
    const sessionResponse = await page.request.get('/api/auth/session');
    expect(sessionResponse.status()).toBe(200);
    const session = (await sessionResponse.json()).data;
    expect(session.email).toBe(`${role.key}.demo@example.test`);
    const memberships = (await (await page.request.get('/api/companies')).json()).data;
    if (role.key === 'owner' || role.key === 'recruiter' || role.key === 'interviewer') {
      expect(memberships[0].role).toBe(role.key.toUpperCase());
    } else {
      expect(memberships).toEqual([]);
    }
    await page.screenshot({ path: info.outputPath(`${role.key}.png`), fullPage: true });
    const extraScreens: Record<string, string[]> = {
      admin: ['/admin/companies', '/admin/jobs', '/admin/audit', '/admin/events', '/notifications'],
      owner: [
        '/recruiter/company',
        '/recruiter/members',
        '/recruiter/applications',
        '/recruiter/statistics',
        '/notifications',
      ],
      recruiter: [
        '/recruiter/company',
        '/recruiter/members',
        '/recruiter/applications',
        '/recruiter/statistics',
        '/notifications',
      ],
      interviewer: ['/candidate/profile', '/notifications'],
      candidate: [
        '/candidate/applications',
        '/candidate/cvs',
        '/candidate/saved-jobs',
        '/notifications',
      ],
    };
    for (const path of extraScreens[role.key] ?? []) {
      await page.goto(path);
      await page.waitForLoadState('networkidle');
      await expect(page).toHaveURL(new RegExp(`${path.replaceAll('/', '\\/')}$`));
      await expect(
        page.getByRole('heading', { name: 'Unexpected Application Error!' }),
      ).toHaveCount(0);
    }
    await page.goto(role.deny);
    await expect(page).toHaveURL(/\/403$/);
    await page.goto(role.path);
    await page.getByRole('button', { name: 'Đăng xuất', exact: true }).first().click();
    await expect(page).toHaveURL(/\/login(?:\?|$)/);
    expect((await page.request.get('/api/auth/session')).status()).toBe(401);
    expect(errors).toEqual([]);
  });
}

test('wrong password and locked account are rejected without a session', async ({ page }) => {
  for (const [key, attempt] of [
    ['outsider', 'Wrong-Password-123!'],
    ['locked', password!],
  ] as const) {
    for (let retry = 0; ; retry += 1) {
      await page.goto('/login');
      await page.getByLabel('Địa chỉ email').fill(`${key}.demo@example.test`);
      await page.locator('#login-password').fill(attempt);
      const response = page.waitForResponse(
        (r) => r.url().endsWith('/api/auth/login') && r.request().method() === 'POST',
      );
      await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
      const result = await response;
      if (result.status() === 429 && retry < 4) {
        const body = await result.json().catch(() => undefined);
        await page.waitForTimeout((retryAfterSeconds(body) + 1) * 1000);
        continue;
      }
      expect(result.status()).toBe(401);
      break;
    }
    await expect(page.getByRole('alert')).toContainText('Email hoặc mật khẩu không chính xác');
    expect((await page.request.get('/api/auth/session')).status()).toBe(401);
  }
});

for (const role of ['CANDIDATE', 'RECRUITER']) {
  test(`browser registration ${role} creates only allowed roles`, async ({ page }, info) => {
    await page.goto('/register');
    await page.getByLabel('Họ và tên').fill('Browser Registration Test');
    const email = `${prefix}-${role.toLowerCase()}-${info.project.name}@example.test`;
    await page.getByLabel('Địa chỉ email').fill(email);
    await page.locator('#register-password').fill(password!);
    await page.getByLabel('Xác nhận mật khẩu').fill(password!);
    await page.locator(`input[name="role"][value="${role}"]`).check();
    const response = page.waitForResponse(
      (r) => r.url().endsWith('/api/auth/register') && r.request().method() === 'POST',
    );
    await page.getByRole('button', { name: 'Đăng ký tài khoản', exact: true }).click();
    const result = await response;
    expect(result.status()).toBe(201);
    const user = (await result.json()).data;
    expect(user.roles.sort()).toEqual(
      role === 'RECRUITER' ? ['CANDIDATE', 'RECRUITER'] : ['CANDIDATE'],
    );
    await expect(
      page.getByRole('heading', { name: 'Đăng ký tài khoản thành công!' }),
    ).toBeVisible();
  });
}
