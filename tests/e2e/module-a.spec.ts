import { expect, test, type Page } from '@playwright/test';
import { PrismaClient } from '@prisma/client';
import { randomUUID } from 'node:crypto';
const dbUrl = new URL(process.env.DATABASE_URL ?? '');
if (
  !['127.0.0.1', 'localhost'].includes(dbUrl.hostname) ||
  dbUrl.pathname !== '/recruitment_demo'
) {
  throw new Error('Module A E2E requires a dedicated loopback recruitment_demo database.');
}
const password = process.env.SEED_DEMO_PASSWORD;
if (!password) throw new Error('SEED_DEMO_PASSWORD is required for module A E2E.');

async function mailLink(page: Page, email: string, path: string) {
  const inbox = 'http://127.0.0.1:8025/api/v1';
  let link: URL | undefined;
  await expect
    .poll(
      async () => {
        const res = await page.request.get(inbox + '/search', { params: { query: 'to:' + email } });
        expect(res.ok()).toBeTruthy();
        for (const msg of (await res.json()).messages) {
          if (!msg.To.some((to: { Address: string }) => to.Address === email)) continue;
          const body = await (await page.request.get(inbox + '/message/' + msg.ID)).json();
          const raw = body.Text.match(/https?:\/\/\S+/)?.[0];
          if (raw && new URL(raw).pathname === path) {
            link = new URL(raw);
            return true;
          }
        }
        return false;
      },
      { timeout: 20000, message: 'Expected a delivered Mailpit link for ' + path },
    )
    .toBe(true);
  expect(link!.origin).toBe(new URL(page.url()).origin);
  expect(link!.searchParams.get('token')).toBeTruthy();
  return link!.href;
}

async function login(page: Page, role: string, target: string, secret = password!) {
  await page.goto(`/login?returnTo=${encodeURIComponent(target)}`);
  await page
    .getByLabel('Địa chỉ email')
    .fill(role.includes('@') ? role : role + '.demo@example.test');
  await page.locator('#login-password').fill(secret);
  const response = page.waitForResponse(
    (r) => r.url().endsWith('/api/auth/login') && r.request().method() === 'POST',
  );
  await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
  expect((await response).status()).toBe(200);
  await expect(page).toHaveURL(new RegExp(`${target.replaceAll('/', '\\/')}$`));
}

test('E2E-A01: register, login and guard', async ({ page }, info) => {
  await page.goto('/admin/users');
  await expect(page).toHaveURL(/\/login\?returnTo=/);
  await page.goto('/register');
  await page.getByLabel('Họ và tên').fill('Module A Registration');
  const email = 'module-a-' + randomUUID() + '@example.test';
  await page.getByLabel('Địa chỉ email').fill(email);
  await page.locator('#register-password').fill('Abc1234');
  await page.getByLabel('Xác nhận mật khẩu').fill('Abc1234');
  await page.getByRole('button', { name: 'Đăng ký tài khoản', exact: true }).click();
  await expect(page.getByText('Mật khẩu phải chứa ít nhất 8 ký tự')).toBeVisible();
  const tooLong = 'ấ'.repeat(24) + 'x';
  await page.locator('#register-password').fill(tooLong);
  await page.getByLabel('Xác nhận mật khẩu').fill(tooLong);
  await page.getByRole('button', { name: 'Đăng ký tài khoản', exact: true }).click();
  await expect(page.getByText(/Độ dài tối đa cho phép là 72 byte/)).toBeVisible();
  await page.screenshot({ path: test.info().outputPath('BB-A02.png') });
  await page.locator('#register-password').fill('Abc12345');
  await page.getByLabel('Xác nhận mật khẩu').fill('Abc12345');
  await page.locator('input[name="role"][value="CANDIDATE"]').check();
  const registration = page.waitForResponse(
    (r) => r.url().endsWith('/api/auth/register') && r.request().method() === 'POST',
  );
  await page.getByRole('button', { name: 'Đăng ký tài khoản', exact: true }).click();
  expect((await registration).status()).toBe(201);
  await expect(page.getByRole('heading', { name: 'Đăng ký tài khoản thành công!' })).toBeVisible();
  await page.screenshot({ path: test.info().outputPath('BB-A01.png') });
  const url = await mailLink(page, email, '/verify-email');
  const verified = page.waitForResponse(
    (r) => r.url().endsWith('/api/auth/verify-email') && r.request().method() === 'POST',
  );
  await page.goto(url);
  expect((await verified).status()).toBe(200);
  await login(page, email, '/candidate/profile', 'Abc12345');
  await page.goto('/admin/users');
  await expect(page).toHaveURL(/\/403$/);
  await page.screenshot({ path: info.outputPath('auth-guard.png'), fullPage: true });
});

test('BB-A03: wrong password and locked account are rejected without a session', async ({
  page,
}) => {
  for (const [key, attempt] of [
    ['candidate', 'Wrong-Password-123!'],
    ['locked', password!],
  ] as const) {
    await page.goto('/login');
    await page.getByLabel('Địa chỉ email').fill(`${key}.demo@example.test`);
    await page.locator('#login-password').fill(attempt);
    const response = page.waitForResponse(
      (r) => r.url().endsWith('/api/auth/login') && r.request().method() === 'POST',
    );
    await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
    expect((await response).status()).toBe(401);
    await expect(page.getByRole('alert')).toContainText('Email hoặc mật khẩu không chính xác');
    await page.screenshot({ path: test.info().outputPath('BB-A03-' + key + '.png') });
    expect((await page.request.get('/api/auth/session')).status()).toBe(401);
  }
});

test('UC04: reset a password and revoke an existing session', async ({ page }) => {
  const db = new PrismaClient();
  const email = `module-a-reset-${randomUUID()}@example.test`;
  try {
    const fixture = await db.userAccount.findUniqueOrThrow({
      where: { email: 'candidate.demo@example.test' },
    });
    await db.userAccount.create({
      data: {
        email,
        fullName: 'Module A Reset Fixture',
        passwordHash: fixture.passwordHash,
        emailVerifiedAt: new Date(),
        roles: { create: { role: 'CANDIDATE' } },
      },
    });
    await page.goto('/login');
    await page.getByLabel('Địa chỉ email').fill(email);
    await page.locator('#login-password').fill(password!);
    const loggedIn = page.waitForResponse(
      (r) => r.url().endsWith('/api/auth/login') && r.request().method() === 'POST',
    );
    await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
    expect((await loggedIn).status()).toBe(200);
    await page.goto('/candidate/profile');
    await expect(page.getByTestId('profile-page')).toBeVisible();
    const resetPage = await page.context().browser()!.newPage({ baseURL: 'http://127.0.0.1:5173' });
    await resetPage.goto('/forgot-password');
    await resetPage.getByLabel('Địa chỉ email tài khoản').fill(email);
    const requested = resetPage.waitForResponse(
      (r) => r.url().endsWith('/api/auth/forgot-password') && r.request().method() === 'POST',
    );
    await resetPage.getByRole('button', { name: 'Gửi yêu cầu' }).click();
    expect((await requested).status()).toBe(202);
    await resetPage.goto(await mailLink(resetPage, email, '/reset-password'));
    await resetPage.locator('#reset-newPassword').fill('Abc12345');
    await resetPage.locator('#reset-confirmPassword').fill('Abc12345');
    const reset = resetPage.waitForResponse(
      (r) => r.url().endsWith('/api/auth/reset-password') && r.request().method() === 'POST',
    );
    await resetPage.getByRole('button', { name: 'Lưu mật khẩu mới' }).click();
    expect((await reset).status()).toBe(200);
    expect((await page.request.get('/api/auth/session')).status()).toBe(401);
    await page.reload();
    await expect(page).toHaveURL(/\/login/);
    await login(resetPage, email, '/candidate/profile', 'Abc12345');
    await resetPage.screenshot({ path: test.info().outputPath('BB-A04.png') });
    await resetPage.close();
  } finally {
    await db.$disconnect();
  }
});

test('E2E-A02: create, publish and close a job', async ({ page }, info) => {
  const db = new PrismaClient();
  let id: string | undefined;
  try {
    await login(page, 'recruiter', '/recruiter/jobs');
    await page.getByTestId('create-job-btn').click();
    const title = `Module A QA ${randomUUID()}`;
    await page.getByTestId('job-title-input').fill('123456789');
    await page.getByTestId('publish-btn').click();
    await expect(page.getByTestId('error-title')).toBeVisible();
    await page.getByTestId('job-title-input').fill(title);
    await page.getByTestId('job-location-input').fill('Ho Chi Minh City');
    await page
      .getByTestId('job-description-input')
      .fill('Job responsibilities and requirements. '.repeat(5));
    const future = new Date(Date.now() + 7 * 86400000).toISOString().slice(0, 16);
    await page.getByTestId('job-deadline-input').fill(future);
    const created = page.waitForResponse(
      (r) => r.url().endsWith('/api/jobs') && r.request().method() === 'POST',
    );
    await page.getByTestId('save-draft-btn').click();
    const createResponse = await created;
    expect(createResponse.status(), await createResponse.text()).toBe(201);
    id = (await createResponse.json()).data.id as string;

    const sessionResponse = await page.request.get('/api/auth/session');
    expect(sessionResponse.status()).toBe(200);
    const sessionPayload = await sessionResponse.json();
    const csrfToken = sessionPayload.data.csrfToken as string;
    const requestOptions = { headers: { 'X-CSRF-Token': csrfToken } };
    const draftUpdate = await page.request.patch(`/api/jobs/${id}`, {
      ...requestOptions,
      data: {
        version: 0,
        title,
        description: 'Updated draft responsibilities. '.repeat(5),
        location: 'HCMC',
        headcount: 5,
        jobType: 'FULL_TIME',
        workplaceMode: 'HYBRID',
        deadline: new Date(Date.now() + 86400000 * 8).toISOString(),
        salary: { min: 0, max: 1000, currency: 'USD' },
        skillIds: [],
      },
    });
    expect(draftUpdate.status(), await draftUpdate.text()).toBe(200);
    const staleUpdate = await page.request.patch(`/api/jobs/${id}`, {
      ...requestOptions,
      data: { version: 0, description: 'This stale version must be rejected. '.repeat(5) },
    });
    expect(staleUpdate.status()).toBe(409);

    await page.reload();
    await expect(page.getByTestId(`publish-job-btn-${id}`)).toBeVisible();
    await page.getByTestId(`publish-job-btn-${id}`).click();
    const published = page.waitForResponse(
      (r) => r.url().endsWith(`/api/jobs/${id}/publish`) && r.request().method() === 'POST',
    );
    await page.getByTestId('confirm-publish-job-btn').click();
    expect((await published).status()).toBe(200);

    await page.screenshot({ path: info.outputPath('BB-A07.png') });
    const publishedJob = await db.jobPost.findUnique({ where: { id }, select: { version: true } });
    expect(publishedJob).toBeTruthy();
    const forbiddenTitleUpdate = await page.request.patch(`/api/jobs/${id}`, {
      ...requestOptions,
      data: {
        version: publishedJob!.version,
        title: `${title} changed after publish`,
      },
    });
    expect(forbiddenTitleUpdate.status()).toBe(409);
    for (const fields of [
      { headcount: 6 },
      { jobType: 'PART_TIME' },
      { workplaceMode: 'REMOTE' },
    ]) {
      const response = await page.request.patch('/api/jobs/' + id, {
        ...requestOptions,
        data: { version: publishedJob!.version, ...fields },
      });
      expect(response.status(), JSON.stringify(fields)).toBe(409);
    }
    const allowedPublishedUpdate = await page.request.patch(`/api/jobs/${id}`, {
      ...requestOptions,
      data: {
        version: publishedJob!.version,
        description: 'Updated published responsibilities. '.repeat(5),
        title,
        headcount: 5,
        jobType: 'FULL_TIME',
        workplaceMode: 'HYBRID',
        location: 'Ho Chi Minh City',
        salaryMin: 0,
        salaryMax: 1200,
        currency: 'USD',
        deadline: new Date(Date.now() + 86400000 * 9).toISOString(),
      },
    });
    expect(allowedPublishedUpdate.status(), await allowedPublishedUpdate.text()).toBe(200);

    await page.reload();
    await page.getByTestId(`close-job-btn-${id}`).click();
    await page.getByTestId('close-job-reason-input').fill('QA completed for this job');
    const closed = page.waitForResponse(
      (r) => r.url().endsWith(`/api/jobs/${id}/close`) && r.request().method() === 'POST',
    );
    await page.getByTestId('confirm-close-job-btn').click();
    expect((await closed).status()).toBe(200);
    await expect(page.getByTestId(`closed-job-no-edit-${id}`)).toBeVisible();
    const closedJob = await db.jobPost.findUnique({ where: { id }, select: { version: true } });
    expect(closedJob).toBeTruthy();
    const reopen = await page.request.post(`/api/jobs/${id}/publish`, {
      ...requestOptions,
      data: { version: closedJob!.version },
    });
    expect(reopen.status()).toBe(409);
    const editClosed = await page.request.patch('/api/jobs/' + id, {
      ...requestOptions,
      data: { version: closedJob!.version, location: 'Hanoi' },
    });
    expect(editClosed.status()).toBe(409);
    await page.screenshot({ path: info.outputPath('job-closed.png'), fullPage: true });
  } finally {
    if (id) await db.jobPost.deleteMany({ where: { id } });
    await db.$disconnect();
  }
});

test('E2E-A05: public salary filters, page size and visibility boundaries', async ({ page }) => {
  const db = new PrismaClient();
  let companyId: string | undefined;
  const prefix = `module-a-search-${randomUUID()}`;

  try {
    const company = await db.company.findUnique({
      where: { taxCode: 'DEMO-LOCAL-001' },
      select: {
        id: true,
        memberships: {
          where: { role: 'OWNER', active: true },
          select: { userId: true },
          take: 1,
        },
      },
    });
    expect(
      company?.memberships[0],
      'A verified active owner is required for public job fixtures',
    ).toBeTruthy();
    companyId = company!.id;
    const ownerId = company!.memberships[0]!.userId;
    const deadline = new Date(Date.now() + 30 * 86_400_000);
    const base = {
      companyId,
      createdBy: ownerId,
      description: 'Search fixture job responsibilities and requirements.',
      location: 'Search Test City',
      headcount: 1,
      jobType: 'FULL_TIME',
      workplaceMode: 'REMOTE',
      currency: 'VND',
      deadline,
    };
    const matchingJobs = Array.from({ length: 25 }, (_, index) => ({
      ...base,
      title: `${prefix} matching ${index.toString().padStart(2, '0')}`,
      salaryMin: 20_000_000,
      salaryMax: 35_000_000,
      status: 'PUBLISHED',
      publishedAt: new Date(Date.now() + index * 1_000),
    }));
    await db.jobPost.createMany({
      data: [
        ...matchingJobs,
        {
          ...base,
          title: `${prefix} below salary range`,
          salaryMin: 10_000_000,
          salaryMax: 20_000_000,
          status: 'PUBLISHED',
          publishedAt: new Date(),
        },
        {
          ...base,
          title: `${prefix} above salary range`,
          salaryMin: 40_000_000,
          salaryMax: 50_000_000,
          status: 'PUBLISHED',
          publishedAt: new Date(),
        },
        {
          ...base,
          title: `${prefix} draft`,
          salaryMin: 20_000_000,
          salaryMax: 35_000_000,
          status: 'DRAFT',
        },
        {
          ...base,
          title: `${prefix} closed`,
          salaryMin: 20_000_000,
          salaryMax: 35_000_000,
          status: 'CLOSED',
          closedAt: new Date(),
          closeReason: 'Search fixture closed',
        },
        {
          ...base,
          title: `${prefix} expired`,
          salaryMin: 20_000_000,
          salaryMax: 35_000_000,
          status: 'PUBLISHED',
          deadline: new Date(Date.now() - 86_400_000),
          publishedAt: new Date(),
        },
      ],
    });
    const expectedIds = new Set(
      (
        await db.jobPost.findMany({
          where: {
            companyId,
            title: { startsWith: prefix },
            status: 'PUBLISHED',
            deadline: { gt: new Date() },
            salaryMax: { gte: 25_000_000 },
            salaryMin: { lte: 30_000_000 },
          },
          select: { id: true },
        })
      ).map((job) => job.id),
    );
    expect(expectedIds.size).toBe(25);

    await page.goto('/jobs');
    await page.getByLabel('Từ khóa tìm kiếm').fill(prefix);
    await page.getByLabel('Lương tối thiểu').fill('25000000');
    await page.getByLabel('Lương tối đa').fill('30000000');
    await page.locator('#search-currency').selectOption('VND');
    await page.locator('#search-pageSize').selectOption('20');

    const firstPageResponse = page.waitForResponse((response) => {
      if (!response.url().includes('/api/jobs?') || response.request().method() !== 'GET') {
        return false;
      }
      const params = new URL(response.url()).searchParams;
      return (
        params.get('page') === '1' &&
        params.get('pageSize') === '20' &&
        params.get('currency') === 'VND'
      );
    });
    await page.getByRole('button', { name: 'Tìm kiếm' }).click();
    const firstResponse = await firstPageResponse;
    expect(firstResponse.status(), await firstResponse.text()).toBe(200);
    const firstPayload = (await firstResponse.json()) as {
      data: Array<{ id: string }>;
      meta: { page: number; pageSize: number; total: number; totalPages: number };
    };
    expect(firstPayload.meta).toEqual({ page: 1, pageSize: 20, total: 25, totalPages: 2 });
    expect(firstPayload.data).toHaveLength(20);
    expect(firstPayload.data.every((job) => expectedIds.has(job.id))).toBe(true);
    await expect(page.getByText('Tìm thấy 25 cơ hội việc làm')).toBeVisible();
    await expect(page.locator('article')).toHaveCount(20);
    await expect(page.locator('article').first()).toContainText(/20[,.]000[,.]000/);
    await expect(page.locator('article').first()).toContainText('VND');

    const secondPageResponse = page.waitForResponse((response) => {
      if (!response.url().includes('/api/jobs?') || response.request().method() !== 'GET') {
        return false;
      }
      const params = new URL(response.url()).searchParams;
      return (
        params.get('page') === '2' &&
        params.get('pageSize') === '20' &&
        params.get('currency') === 'VND'
      );
    });
    await page.getByRole('button', { name: 'Trang sau' }).click();
    const secondResponse = await secondPageResponse;
    expect(secondResponse.status(), await secondResponse.text()).toBe(200);
    const secondPayload = (await secondResponse.json()) as {
      data: Array<{ id: string }>;
      meta: { page: number; pageSize: number; total: number; totalPages: number };
    };
    expect(secondPayload.meta).toEqual({ page: 2, pageSize: 20, total: 25, totalPages: 2 });
    expect(secondPayload.data).toHaveLength(5);
    expect(secondPayload.data.every((job) => expectedIds.has(job.id))).toBe(true);
    await expect(page.locator('article')).toHaveCount(5);
    await page.screenshot({ path: test.info().outputPath('BB-A09.png') });
  } finally {
    if (companyId) {
      await db.jobPost.deleteMany({ where: { companyId, title: { startsWith: prefix } } });
    }
    await db.$disconnect();
  }
});

test('UC11: recruiter creates a pending company with normalized tax code', async ({ page }) => {
  await login(page, 'recruiter', '/recruiter/company');
  await page.getByRole('button', { name: 'Tạo doanh nghiệp', exact: true }).click();
  const suffix = randomUUID().slice(0, 4);
  await page.getByLabel('Tên doanh nghiệp').fill(`Module A Company ${suffix}`);
  await page.getByLabel('Mã số thuế').fill(`  qa-${suffix}  `);
  await page.getByLabel('Địa chỉ trụ sở').fill('123 Local QA Address');
  const response = page.waitForResponse(
    (r) => r.url().endsWith('/api/companies') && r.request().method() === 'POST',
  );
  await page.getByRole('button', { name: 'Tạo doanh nghiệp', exact: true }).click();
  const created = await response;
  expect(created.status(), await created.text()).toBe(201);
  const data = (await created.json()).data;
  expect(data.taxCode).toBe(`QA-${suffix.toUpperCase()}`);
  expect(data.approvalStatus).toBe('PENDING');
  const db = new PrismaClient();
  try {
    const company = await db.company.findUniqueOrThrow({ where: { taxCode: data.taxCode } });
    const owners = await db.companyMembership.findMany({
      where: { companyId: company.id, role: 'OWNER', active: true },
    });
    expect(owners.map((owner) => owner.userId)).toEqual([company.createdBy]);
  } finally {
    await db.$disconnect();
  }
  await expect(page.getByTestId('success-alert')).toContainText('chờ duyệt');
  await page.screenshot({ path: test.info().outputPath('BB-A05.png') });
});

test('CR-DEF-07: a failed company API request is not replaced by mock data', async ({ page }) => {
  await login(page, 'owner', '/recruiter/company');
  await expect(page.getByTestId('company-edit-form')).toBeVisible();
  await page.route('**/api/companies/*', (route) => route.abort('failed'));
  await page.reload();
  await expect(page.getByTestId('ui16-company-empty')).toBeVisible();
  await expect(page.getByTestId('company-edit-form')).toHaveCount(0);
});

test('CR-DEF-07: failed job, login and admin requests show errors without mock data', async ({
  page,
}) => {
  await page.route('**/api/jobs*', (route) => route.abort());
  await page.goto('/jobs');
  await expect(page.getByRole('alert')).toContainText(
    'Đã xảy ra lỗi khi tải danh sách tin tuyển dụng',
  );
  await expect(page.locator('article')).toHaveCount(0);
  await page.unroute('**/api/jobs*');

  await page.route('**/api/auth/login', (route) => route.abort());
  await page.goto('/login');
  await page.getByLabel('Địa chỉ email').fill('candidate.demo@example.test');
  await page.locator('#login-password').fill(password!);
  await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
  await expect(page.getByRole('alert')).toContainText('Không thể kết nối đến máy chủ');
  await expect(page).toHaveURL(/\/login$/);
  await page.unroute('**/api/auth/login');

  await login(page, 'admin', '/admin/companies');
  await page.route('**/api/admin/companies*', (route) => route.abort());
  await page.goto('/admin/companies');
  await expect(page.getByTestId('error-alert')).toBeVisible();
  await expect(page.locator('[data-testid^="approve-company-btn-"]')).toHaveCount(0);
});

test('UC11: member updates use the current company version and protect the last owner', async ({
  page,
}) => {
  const db = new PrismaClient();
  const email = `module-a-member-${randomUUID()}@example.test`;
  let targetId: string;
  let ownerId: string;
  try {
    const owner = await db.userAccount.findUniqueOrThrow({
      where: { email: 'owner.demo@example.test' },
    });
    const target = await db.userAccount.create({
      data: {
        email,
        fullName: 'Module A Member',
        passwordHash: owner.passwordHash,
        emailVerifiedAt: new Date(),
      },
    });
    targetId = target.id;
    ownerId = owner.id;
  } finally {
    await db.$disconnect();
  }
  await login(page, 'owner', '/recruiter/members');
  await expect(page.getByTestId(`toggle-status-btn-${ownerId}`)).toBeDisabled();
  await page.screenshot({ path: test.info().outputPath('BB-A06.png') });
  await page.getByTestId('add-member-open-btn').click();
  await page.getByTestId('add-member-email-input').fill(email);
  const add = page.waitForResponse(
    (r) => r.url().includes('/members') && r.request().method() === 'POST',
  );
  await page.getByTestId('submit-add-member-btn').click();
  expect((await add).status()).toBe(201);
  const toggle = page.getByTestId(`toggle-status-btn-${targetId}`);
  await expect(toggle).toHaveText('Vô hiệu hóa');
  await toggle.click();
  await expect(toggle).toHaveText('Kích hoạt');
  await toggle.click();
  await expect(toggle).toHaveText('Vô hiệu hóa');
});

test('BB-A06: transfer ownership and restore the original owner', async ({ browser }) => {
  const db = new PrismaClient();
  const original = await browser.newPage({
    baseURL: process.env.E2E_BASE_URL ?? 'http://127.0.0.1:5173',
  });
  const successor = await browser.newPage({
    baseURL: process.env.E2E_BASE_URL ?? 'http://127.0.0.1:5173',
  });
  try {
    const account = (role: string) =>
      db.userAccount.findUniqueOrThrow({
        where: { email: role + '.demo@example.test' },
      });
    const owner = await account('owner');
    const recruiter = await account('recruiter');
    async function transfer(page: Page, from: string, to: string) {
      await login(page, from, '/recruiter/members');
      await page.getByTestId('transfer-owner-btn-' + to).click();
      const response = page.waitForResponse((r) => r.url().endsWith('/transfer-owner'));
      await page.getByTestId('confirm-transfer-owner-btn').click();
      expect((await response).ok()).toBeTruthy();
      await expect(page.getByTestId('add-member-open-btn')).toBeHidden();
    }
    try {
      await transfer(original, 'owner', recruiter.id);
    } finally {
      const promoted = await db.companyMembership.findFirst({
        where: {
          userId: recruiter.id,
          role: 'OWNER',
          active: true,
          company: { memberships: { some: { userId: owner.id } } },
        },
      });
      if (promoted) await transfer(successor, 'recruiter', owner.id);
    }
  } finally {
    await Promise.all([original.close(), successor.close(), db.$disconnect()]);
  }
});

test('E2E-A03: admin approves and suspends company and locks user', async ({ page }, info) => {
  const db = new PrismaClient();
  const suffix = randomUUID();
  let companyId: string;
  let userId: string;
  let jobId: string;
  let adminId: string;
  try {
    const owner = await db.userAccount.findUniqueOrThrow({
      where: { email: 'owner.demo@example.test' },
    });
    const company = await db.company.create({
      data: {
        name: `QA company ${suffix}`,
        taxCode: `QA-${suffix}`,
        address: 'QA local',
        createdBy: owner.id,
      },
    });
    await db.companyMembership.create({
      data: { companyId: company.id, userId: owner.id, role: 'OWNER' },
    });
    const job = await db.jobPost.create({
      data: {
        companyId: company.id,
        createdBy: owner.id,
        title: `Module A audit job ${suffix}`,
        description: 'QA job description '.repeat(10),
        location: 'Ho Chi Minh City',
        headcount: 1,
        jobType: 'FULL_TIME',
        workplaceMode: 'ON_SITE',
        deadline: new Date(Date.now() + 30 * 86400000),
        publishedAt: new Date(),
        status: 'PUBLISHED',
      },
    });
    const user = await db.userAccount.create({
      data: {
        email: `module-a-lock-${suffix}@example.test`,
        fullName: 'Module A Lock Fixture',
        passwordHash: owner.passwordHash,
        emailVerifiedAt: new Date(),
        roles: { create: { role: 'CANDIDATE' } },
      },
    });
    adminId = (
      await db.userAccount.findUniqueOrThrow({ where: { email: 'admin.demo@example.test' } })
    ).id;
    companyId = company.id;
    userId = user.id;
    jobId = job.id;
  } finally {
    await db.$disconnect();
  }
  const targetPage = await page.context().browser()!.newPage({ baseURL: 'http://127.0.0.1:5173' });
  await targetPage.goto('/login');
  await targetPage.getByLabel('Địa chỉ email').fill(`module-a-lock-${suffix}@example.test`);
  await targetPage.locator('#login-password').fill(password!);
  const targetLogin = targetPage.waitForResponse(
    (r) => r.url().endsWith('/api/auth/login') && r.request().method() === 'POST',
  );
  await targetPage.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
  expect((await targetLogin).status()).toBe(200);
  await login(page, 'admin', '/admin/companies');
  await page.getByTestId('search-input').fill(`QA company ${suffix}`);
  page.once('dialog', (dialog) => dialog.accept('Verified during local QA'));
  await page.getByTestId(`approve-company-btn-${companyId}`).click();
  await expect(page.getByTestId(`suspend-company-btn-${companyId}`)).toBeVisible();
  const searchBefore = await page.request.get(`/api/jobs?q=${encodeURIComponent(suffix)}`);
  expect(searchBefore.status()).toBe(200);
  expect((await searchBefore.json()).data.some((job: { id: string }) => job.id === jobId)).toBe(
    true,
  );
  await page.getByTestId(`suspend-company-btn-${companyId}`).click();
  await page.getByTestId('suspend-reason-input').fill('QA suspension test');
  await page.getByTestId('confirm-suspend-btn').click();
  await expect(page.getByTestId(`unsuspend-company-btn-${companyId}`)).toBeVisible();
  await page.screenshot({ path: test.info().outputPath('BB-A10.png') });
  const searchAfter = await page.request.get(`/api/jobs?q=${encodeURIComponent(suffix)}`);
  expect(searchAfter.status()).toBe(200);
  expect((await searchAfter.json()).data.some((job: { id: string }) => job.id === jobId)).toBe(
    false,
  );
  page.once('dialog', (dialog) => dialog.accept('QA suspension lifted'));
  await page.getByTestId(`unsuspend-company-btn-${companyId}`).click();
  await expect(page.getByTestId(`suspend-company-btn-${companyId}`)).toBeVisible();
  await page.goto('/admin/users');
  await page.getByTestId(`lock-user-btn-${userId}`).click();
  await page.getByTestId('lock-reason-input').fill('QA lock test');
  await page.getByTestId('confirm-lock-btn').click();
  await expect(page.getByTestId(`unlock-user-btn-${userId}`)).toBeVisible();
  expect((await targetPage.request.get('/api/auth/session')).status()).toBe(401);
  await targetPage.close();
  await page.getByTestId('search-users-input').fill('admin.demo@example.test');
  await page.getByTestId(`lock-user-btn-${adminId}`).click();
  await page.getByTestId('lock-reason-input').fill('QA last admin guard');
  const lastAdmin = page.waitForResponse(
    (r) => r.url().endsWith(`/api/admin/users/${adminId}`) && r.request().method() === 'PATCH',
  );
  await page.getByTestId('confirm-lock-btn').click();
  expect((await lastAdmin).status()).toBe(409);
  await page.screenshot({ path: test.info().outputPath('BB-A11.png') });
  const auditDb = new PrismaClient();
  try {
    const entries = await auditDb.auditLog.findMany({
      where: { entityId: { in: [companyId, userId] } },
      select: { action: true },
    });
    expect(entries.map((entry) => entry.action)).toEqual(
      expect.arrayContaining([
        'companies.approve',
        'companies.suspend',
        'companies.unsuspend',
        'users.lock',
      ]),
    );
  } finally {
    await auditDb.$disconnect();
  }
  await page.goto('/admin/audit');
  await page
    .getByPlaceholder('Tìm theo Actor ID, Entity ID, Trace ID, Hành động...')
    .fill(companyId);
  await page.getByRole('combobox').selectOption('COMPANY');
  await expect(
    page.getByRole('row').filter({ hasText: companyId }).filter({ hasText: 'companies.suspend' }),
  ).toBeVisible();
  await expect(page.getByRole('row')).toHaveCount(4);
  await page.screenshot({ path: info.outputPath('admin-lock.png'), fullPage: true });
});

test('UI25: admin navigation loads real statistics', async ({ page }) => {
  await login(page, 'admin', '/admin/companies');
  const response = page.waitForResponse((r) => new URL(r.url()).pathname === '/api/statistics');
  await page.locator('a[href="/admin/statistics"]').click();
  expect((await response).status()).toBe(200);
  await expect(page.getByTestId('admin-statistics-html-table')).toBeVisible();
});

test('E2E-A04: language, blog and tools', async ({ page }, info) => {
  await page.goto('/');
  await page.locator('button.lang').click();
  await expect(page.locator('html')).toHaveAttribute('lang', 'en');
  await page.goto('/jobs');
  await page.reload();
  await expect(page.locator('html')).toHaveAttribute('lang', 'en');
  await page.locator('button.lang').click();
  await expect(page.locator('html')).toHaveAttribute('lang', 'vi');
  await page.screenshot({ path: test.info().outputPath('BB-A12.png') });
  await page.goto('/blog');
  await page.getByRole('button', { name: 'Bí kíp tìm việc' }).click();
  await expect(page.locator('h1')).toHaveText('Bí kíp tìm việc');
  await page.getByRole('button', { name: 'Định hướng nghề nghiệp' }).click();
  await page
    .getByText('Nhân viên bán hàng là gì? Bảng mô tả công việc nhân viên bán hàng')
    .first()
    .click();
  await expect(page.getByRole('dialog')).toBeVisible();
  await page.screenshot({ path: test.info().outputPath('BB-A13.png') });
  await page.getByLabel('Đóng bài viết').click();
  await page.goto('/tools/interview-questions');
  await page.getByRole('button', { name: 'Frontend' }).click();
  await expect(page.getByText(/Sự khác biệt giữa Virtual DOM và Real DOM/)).toBeVisible();
  await page.goto('/tools/mbti-test');
  const choices = page.getByText('A.', { exact: true });
  for (let index = 0; index < (await choices.count()); index++) await choices.nth(index).click();
  await page.getByRole('button', { name: 'Xem kết quả phân tích tính cách' }).click();
  await expect(page.getByText('Công việc và vị trí gợi ý phù hợp nhất:')).toBeVisible();
  await expect(page.getByText(/ESTJ/).first()).toBeVisible();
  await page.screenshot({ path: info.outputPath('BB-A14.png') });
  await page.goto('/tools/skills');
  await page.getByRole('button', { name: 'Frontend Engineer' }).click();
  await expect(page.getByText('React Ecosystem')).toBeVisible();
  await page.screenshot({ path: info.outputPath('tools.png'), fullPage: true });
});

for (const viewport of [
  { width: 1280, height: 800 },
  { width: 390, height: 844 },
]) {
  test(`Blog categories, article reader and MBTI at ${viewport.width}px`, async ({
    page,
  }, info) => {
    await page.setViewportSize(viewport);
    await page.goto('/blog');
    const categories = [
      ['Bí kíp tìm việc', 'Bí kíp tìm việc'],
      ['Chế độ lương thưởng', 'Chế độ lương thưởng'],
      ['Kiến thức chuyên ngành', 'Kiến thức chuyên ngành'],
      ['Hành trang nghề nghiệp', 'Hành trang nghề nghiệp'],
      ['Thị trường và xu hướng tuyển dụng', 'Thị trường & xu hướng tuyển dụng'],
      ['Định hướng nghề nghiệp', 'Định hướng nghề nghiệp'],
    ] as const;
    for (const [button, heading] of categories) {
      await page.getByRole('button', { name: button, exact: true }).click();
      await expect(page.getByRole('heading', { level: 1 })).toHaveText(heading);
    }
    await page
      .getByText('Nhân viên bán hàng là gì? Bảng mô tả công việc nhân viên bán hàng')
      .first()
      .click();
    await expect(page.getByRole('dialog')).toBeVisible();
    await page.getByLabel('Đóng bài viết').click();
    await expect(page.getByRole('dialog')).toHaveCount(0);
    await page.goto('/tools/mbti-test');
    for (const choice of await page.getByText('A.', { exact: true }).all()) await choice.click();
    await page.getByRole('button', { name: 'Xem kết quả phân tích tính cách' }).click();
    await expect(page.getByText('ESTJ', { exact: true })).toBeVisible();
    await expect(page.getByText('Người Điều Hành (Executive)')).toBeVisible();
    await page.screenshot({ path: info.outputPath(`mbti-${viewport.width}.png`), fullPage: true });
  });
}

test('admin company search reads all pages with 500 QA companies', async ({ page }) => {
  test.setTimeout(90_000);
  const db = new PrismaClient();
  const suffix = randomUUID().replaceAll('-', '').slice(0, 12);
  const ids = Array.from({ length: 500 }, () => randomUUID());
  let requests = 0;
  try {
    const admin = await db.userAccount.findUniqueOrThrow({
      where: { email: 'admin.demo@example.test' },
    });
    await db.company.createMany({
      data: ids.map((id, index) => ({
        id,
        name: `QA ${suffix} ${String(index).padStart(3, '0')}`,
        taxCode: `QA${suffix}${String(index).padStart(3, '0')}`,
        address: 'QA address',
        createdBy: admin.id,
      })),
    });
    await login(page, 'admin', '/admin/companies');
    await expect(page.getByTestId('search-input')).toBeVisible();
    page.on('request', (request) => {
      if (request.method() === 'GET' && new URL(request.url()).pathname === '/api/admin/companies')
        requests++;
    });
    const target = `QA ${suffix} 499`;
    const started = Date.now();
    await page.getByTestId('search-input').fill(target);
    await expect(page.getByRole('row').filter({ hasText: target })).toBeVisible();
    console.log(
      `Admin company search: ${requests} requests, ${Date.now() - started} ms, 500 QA companies`,
    );
  } finally {
    await db.company.deleteMany({ where: { id: { in: ids } } });
    await db.$disconnect();
  }
});

test('UC05: validate public query boundaries and skill combinations', async ({ request }) => {
  const skill = randomUUID();
  const invalid = [
    'unknown=1',
    'page=0',
    'pageSize=0',
    'pageSize=51',
    'jobType=INVALID',
    'workplaceMode=INVALID',
    'skillMatchMode=NONE',
    'skillIds=invalid',
    'skillIds=' + skill + ',' + skill,
    'skillIds=' + Array(51).fill(skill).join(','),
    'salaryMin=-1',
    'salaryMax=0.001',
    'sortBy=bad',
    'sortOrder=bad',
    'q=' + 'x'.repeat(201),
  ];
  for (const query of invalid) {
    const response = await request.get('/api/jobs?' + query);
    expect.soft(response.status(), query).toBe(400);
  }
  for (const query of [
    'sortBy=deadline',
    'sortBy=salaryMax&sortOrder=desc',
    'jobType=FULL_TIME&skillMatchMode=ALL&skillIds=' + skill,
    'skillMatchMode=ANY&skillIds=' + skill + '&location=HCMC',
  ]) {
    const response = await request.get('/api/jobs?' + query);
    expect.soft(response.status(), query).toBe(200);
  }
});

test('UC01/11: validate draft, salary and company inputs on the Java API', async ({ page }) => {
  await login(page, 'owner', '/recruiter/company');
  const session = await (await page.request.get('/api/auth/session')).json();
  const headers = { 'X-CSRF-Token': session.data.csrfToken };
  const db = new PrismaClient();
  try {
    const company = await db.company.findUniqueOrThrow({ where: { taxCode: 'DEMO-LOCAL-001' } });
    const companyId = company.id;
    const invalid = [
      ...[
        'title',
        'description',
        'location',
        'headcount',
        'jobType',
        'workplaceMode',
        'deadline',
      ].map((field) => ({ [field]: null })),
      { extra: true },
      { title: 'x'.repeat(151) },
      { description: 'x'.repeat(10001) },
      { location: 'x'.repeat(256) },
      { headcount: 0 },
      { headcount: 101 },
      { jobType: 'UNKNOWN' },
      { workplaceMode: 'UNKNOWN' },
      { deadline: 'invalid' },
      { deadline: '2020-01-01T00:00:00Z' },
      { salaryMin: -1 },
      { salaryMax: 1.234 },
      { salaryMin: 10000000000000 },
      { currency: 'A'.repeat(11) },
      { salary: { min: 1, max: 2, currency: 'EUR' } },
      { salary: { unknown: true } },
      { salary: { min: 1, currency: 'VND' } },
      { salary: { min: 2, max: 1, currency: 'USD' } },
      { skillIds: ['bad'] },
      { skillIds: [companyId, companyId] },
      { skillIds: [randomUUID()] },
    ];
    for (const fields of invalid) {
      const r = await page.request.post('/api/jobs', { headers, data: { companyId, ...fields } });
      expect.soft(r.status(), JSON.stringify(fields).slice(0, 60)).toBe(400);
    }
    for (const fields of [
      { name: 'X' },
      { name: 'x'.repeat(256) },
      { address: 'x' },
      { address: 'x'.repeat(501) },
      { website: 'x'.repeat(256) },
      { taxCode: '12@3' },
    ]) {
      const data = {
        name: 'Boundary Labs',
        address: 'Local HQ',
        taxCode: 'BR-' + randomUUID(),
        ...fields,
      };
      const r = await page.request.post('/api/companies', { headers, data });
      expect.soft(r.status(), Object.keys(fields)[0]).toBe(400);
    }
    const base = '/api/companies/' + companyId;
    const resubmit = await page.request.post(base + '/resubmit', {
      headers,
      data: { version: company.version },
    });
    expect(resubmit.status()).toBe(409);
    for (const fields of [
      { role: 'ADMIN' },
      { role: 'INTERVIEWER', permissions: ['INVALID'] },
      { role: 'RECRUITER', email: 'bad' },
    ]) {
      const result = await page.request.post(base + '/members', {
        headers,
        data: { companyVersion: company.version, email: 'invalid@example.test', ...fields },
      });
      expect.soft(result.status(), JSON.stringify(fields)).toBe(400);
    }
    const jobs = '/api/companies/' + companyId + '/jobs';
    for (const query of ['page=0', 'pageSize=0', 'pageSize=51']) {
      expect.soft((await page.request.get(jobs + '?' + query)).status(), query).toBe(400);
    }
    expect((await page.request.get(jobs + '/' + randomUUID())).status()).toBe(404);
    expect((await page.request.get('/api/admin/users')).status()).toBe(403);
  } finally {
    await db.$disconnect();
  }
});
