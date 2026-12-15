import { expect, test, type Page } from '@playwright/test';
import { PrismaClient } from '@prisma/client';
import { randomUUID } from 'node:crypto';
import {
  TokenEncryption,
  type AadContext,
  type EncryptedEnvelope,
} from '../../libs/platform/crypto/token-encryption';

const dbUrl = new URL(process.env.DATABASE_URL ?? '');
if (
  !['127.0.0.1', 'localhost'].includes(dbUrl.hostname) ||
  dbUrl.pathname !== '/recruitment_demo'
) {
  throw new Error('Module A E2E requires a dedicated loopback recruitment_demo database.');
}
const password = process.env.SEED_DEMO_PASSWORD;
if (!password) throw new Error('SEED_DEMO_PASSWORD is required for module A E2E.');

async function login(page: Page, role: string, target: string) {
  await page.goto(`/login?returnTo=${encodeURIComponent(target)}`);
  await page.getByLabel('Địa chỉ email').fill(`${role}.demo@example.test`);
  await page.locator('#login-password').fill(password!);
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
  await page.getByLabel('Địa chỉ email').fill(`module-a-${randomUUID()}@example.test`);
  await page.locator('#register-password').fill('Abc1234');
  await page.getByLabel('Xác nhận mật khẩu').fill('Abc1234');
  await page.getByRole('button', { name: 'Đăng ký tài khoản', exact: true }).click();
  await expect(page.getByText('Mật khẩu phải chứa ít nhất 8 ký tự')).toBeVisible();
  const tooLong = 'a'.repeat(73);
  await page.locator('#register-password').fill(tooLong);
  await page.getByLabel('Xác nhận mật khẩu').fill(tooLong);
  await page.getByRole('button', { name: 'Đăng ký tài khoản', exact: true }).click();
  await expect(page.getByText(/Độ dài tối đa cho phép là 72 byte/)).toBeVisible();
  await page.locator('#register-password').fill('Abc12345');
  await page.getByLabel('Xác nhận mật khẩu').fill('Abc12345');
  await page.locator('input[name="role"][value="CANDIDATE"]').check();
  const registration = page.waitForResponse(
    (r) => r.url().endsWith('/api/auth/register') && r.request().method() === 'POST',
  );
  await page.getByRole('button', { name: 'Đăng ký tài khoản', exact: true }).click();
  expect((await registration).status()).toBe(201);
  await login(page, 'candidate', '/candidate/profile');
  await page.goto('/admin/users');
  await expect(page).toHaveURL(/\/403$/);
  await page.screenshot({ path: info.outputPath('auth-guard.png'), fullPage: true });
});

test('UC04: reset a password and revoke an existing session', async ({ page }) => {
  const db = new PrismaClient();
  const email = `module-a-reset-${randomUUID()}@example.test`;
  let userId: string;
  try {
    const fixture = await db.userAccount.findUniqueOrThrow({
      where: { email: 'candidate.demo@example.test' },
    });
    const user = await db.userAccount.create({
      data: {
        email,
        fullName: 'Module A Reset Fixture',
        passwordHash: fixture.passwordHash,
        emailVerifiedAt: new Date(),
        roles: { create: { role: 'CANDIDATE' } },
      },
    });
    userId = user.id;
    await page.goto('/login');
    await page.getByLabel('Địa chỉ email').fill(email);
    await page.locator('#login-password').fill(password!);
    const loggedIn = page.waitForResponse(
      (r) => r.url().endsWith('/api/auth/login') && r.request().method() === 'POST',
    );
    await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
    expect((await loggedIn).status()).toBe(200);
    const resetPage = await page.context().browser()!.newPage({ baseURL: 'http://127.0.0.1:5173' });
    await resetPage.goto('/forgot-password');
    await resetPage.getByLabel('Địa chỉ email tài khoản').fill(email);
    const requested = resetPage.waitForResponse(
      (r) => r.url().endsWith('/api/auth/forgot-password') && r.request().method() === 'POST',
    );
    await resetPage.getByRole('button', { name: 'Gửi yêu cầu' }).click();
    expect((await requested).status()).toBe(202);
    const event = await db.outboxEvent.findFirstOrThrow({
      where: { aggregateId: userId, eventType: 'auth.password_reset_requested' },
      orderBy: { createdAt: 'desc' },
    });
    const payload = event.payload as { encryptedEnvelope: string };
    const envelope = JSON.parse(payload.encryptedEnvelope) as EncryptedEnvelope;
    const context = JSON.parse(Buffer.from(envelope.aad, 'hex').toString('utf8')) as AadContext;
    const token = new TokenEncryption().decrypt(envelope, context);
    await resetPage.goto(`/reset-password?token=${encodeURIComponent(token)}`);
    await resetPage.locator('#reset-newPassword').fill('Abc12345');
    await resetPage.locator('#reset-confirmPassword').fill('Abc12345');
    const reset = resetPage.waitForResponse(
      (r) => r.url().endsWith('/api/auth/reset-password') && r.request().method() === 'POST',
    );
    await resetPage.getByRole('button', { name: 'Lưu mật khẩu mới' }).click();
    expect((await reset).status()).toBe(200);
    expect((await page.request.get('/api/auth/session')).status()).toBe(401);
    await resetPage.close();
  } finally {
    await db.$disconnect();
  }
});

test('E2E-A02: create, publish and close a job', async ({ page }, info) => {
  await login(page, 'recruiter', '/recruiter/jobs');
  await page.getByTestId('create-job-btn').click();
  const title = `Module A QA ${randomUUID()}`;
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
  const id = (await createResponse.json()).data.id as string;
  await expect(page).toHaveURL(/\/recruiter\/jobs$/);
  await page.getByTestId(`publish-job-btn-${id}`).click();
  const published = page.waitForResponse(
    (r) => r.url().endsWith(`/api/jobs/${id}/publish`) && r.request().method() === 'POST',
  );
  await page.getByTestId('confirm-publish-job-btn').click();
  expect((await published).status()).toBe(200);
  await page.getByTestId(`close-job-btn-${id}`).click();
  await page.getByTestId('close-job-reason-input').fill('QA completed for this job');
  const closed = page.waitForResponse(
    (r) => r.url().endsWith(`/api/jobs/${id}/close`) && r.request().method() === 'POST',
  );
  await page.getByTestId('confirm-close-job-btn').click();
  expect((await closed).status()).toBe(200);
  await expect(page.getByTestId(`closed-job-no-edit-${id}`)).toBeVisible();
  await page.screenshot({ path: info.outputPath('job-closed.png'), fullPage: true });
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
  await expect(page.getByTestId('success-alert')).toContainText('chờ duyệt');
});

test('CR-DEF-07: a failed company API request is not replaced by mock data', async ({ page }) => {
  await login(page, 'owner', '/recruiter/company');
  await expect(page.getByTestId('company-edit-form')).toBeVisible();
  await page.route('**/api/companies/*', (route) => route.abort('failed'));
  await page.reload();
  await expect(page.getByTestId('ui16-company-empty')).toBeVisible();
  await expect(page.getByTestId('company-edit-form')).toHaveCount(0);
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

test('E2E-A04: language, blog and tools', async ({ page }, info) => {
  await page.goto('/');
  await page.locator('button.lang').click();
  await expect(page.locator('html')).toHaveAttribute('lang', 'en');
  await page.reload();
  await expect(page.locator('html')).toHaveAttribute('lang', 'en');
  await page.locator('button.lang').click();
  await expect(page.locator('html')).toHaveAttribute('lang', 'vi');
  await page.goto('/blog');
  await page.getByRole('button', { name: 'Bí kíp tìm việc' }).click();
  await expect(page.locator('h1')).toHaveText('Bí kíp tìm việc');
  await page.getByRole('button', { name: 'Định hướng nghề nghiệp' }).click();
  await page
    .getByText('Nhân viên bán hàng là gì? Bảng mô tả công việc nhân viên bán hàng')
    .first()
    .click();
  await expect(page.getByRole('dialog')).toBeVisible();
  await page.getByLabel('Đóng bài viết').click();
  await page.goto('/tools/interview-questions');
  await page.getByRole('button', { name: 'Frontend' }).click();
  await expect(page.getByText(/Sự khác biệt giữa Virtual DOM và Real DOM/)).toBeVisible();
  await page.goto('/tools/mbti-test');
  const choices = page.getByText('A.', { exact: true });
  for (let index = 0; index < (await choices.count()); index++) await choices.nth(index).click();
  await page.getByRole('button', { name: 'Xem kết quả phân tích tính cách' }).click();
  await expect(page.getByText('Công việc và vị trí gợi ý phù hợp nhất:')).toBeVisible();
  await page.goto('/tools/skills');
  await page.getByRole('button', { name: 'Frontend Engineer' }).click();
  await expect(page.getByText('React Ecosystem')).toBeVisible();
  await page.screenshot({ path: info.outputPath('tools.png'), fullPage: true });
});
