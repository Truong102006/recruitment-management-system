import {
  test,
  expect,
  type Page,
  type APIRequestContext,
  type BrowserContext,
} from '@playwright/test';
import { randomUUID } from 'node:crypto';

const API_BASE = process.env.E2E_API_URL ?? 'http://127.0.0.1:3000/api';
const WEB_ORIGIN = process.env.E2E_BASE_URL ?? 'http://127.0.0.1:5173';
const DEMO_PASSWORD = process.env.SEED_DEMO_PASSWORD ?? 'DemoPassword123!';

const VALID_PDF_BUFFER = Buffer.from(
  '%PDF-1.4\n1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n2 0 obj\n<< /Type /Pages /Kids [] /Count 0 >>\nendobj\ntrailer\n<< /Root 1 0 R >>\n%%EOF\n',
  'latin1',
);

const JOB_DESCRIPTION =
  'Playwright E2E verification vacancy for SE113 Group 4 Module B. ' +
  'Exercises CV upload, apply flow, duplicate prevention, CV replacement, review, withdraw, and saved jobs.';

async function apiLogin(request: APIRequestContext, email: string, password: string) {
  const loginRes = await request.post(`${API_BASE}/auth/login`, {
    headers: { Origin: WEB_ORIGIN },
    data: { email, password },
  });
  expect(loginRes.status()).toBe(200);
  const sessionRes = await request.get(`${API_BASE}/auth/session`);
  expect(sessionRes.status()).toBe(200);
  const body = (await sessionRes.json()) as { data?: { csrfToken?: string } };
  const csrfToken = body.data?.csrfToken ?? '';
  expect(csrfToken.length).toBeGreaterThan(0);
  return csrfToken;
}

async function uiLogin(page: Page, email: string, password: string, target: string) {
  await page.goto(`/login?returnTo=${encodeURIComponent(target)}`);
  await page.getByLabel('Địa chỉ email').fill(email);
  await page.locator('#login-password').fill(password);
  const waitLogin = page.waitForResponse(
    (r) => r.url().endsWith('/api/auth/login') && r.request().method() === 'POST',
  );
  await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
  expect((await waitLogin).status()).toBe(200);
  await expect(page).toHaveURL(new RegExp(`${target.replaceAll('/', '\\/')}`));
}

async function createPublishedJob(
  request: APIRequestContext,
  csrfToken: string,
  companyId: string,
  title: string,
): Promise<{ id: string; version: number }> {
  const deadline = new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString();
  const created = await request.post(`${API_BASE}/jobs`, {
    headers: { Origin: WEB_ORIGIN, 'X-CSRF-Token': csrfToken },
    data: {
      companyId,
      title,
      description: JOB_DESCRIPTION,
      location: 'Ho Chi Minh City',
      headcount: 2,
      jobType: 'FULL_TIME',
      workplaceMode: 'HYBRID',
      deadline,
    },
  });
  expect(created.status()).toBe(201);
  const draft = ((await created.json()) as { data: { id: string; version: number } }).data;
  const pub = await request.post(`${API_BASE}/jobs/${draft.id}/publish`, {
    headers: { Origin: WEB_ORIGIN, 'X-CSRF-Token': csrfToken },
    data: { version: draft.version },
  });
  expect(pub.status()).toBe(200);
  const published = ((await pub.json()) as { data: { id: string; version: number } }).data;
  return { id: published.id, version: published.version };
}

async function uploadCvViaApi(
  request: APIRequestContext,
  csrfToken: string,
  name: string,
): Promise<string> {
  const res = await request.post(`${API_BASE}/candidate/cvs`, {
    headers: { Origin: WEB_ORIGIN, 'X-CSRF-Token': csrfToken },
    multipart: {
      file: { name, mimeType: 'application/pdf', buffer: VALID_PDF_BUFFER },
    },
  });
  expect(res.status()).toBe(201);
  return ((await res.json()) as { data: { id: string } }).data.id;
}

test.describe.serial('Lab 3B — Module B Playwright E2E (VITE_ENABLE_DEMO_MOCKS=false)', () => {
  const createdJobs: Array<{ id: string; version: number }> = [];
  const createdCvs: string[] = [];

  let ownerCtx: APIRequestContext;
  let ownerCsrf = '';
  let companyId = '';
  let candContext: BrowserContext;
  let candPage: Page;
  let candCsrf = '';
  let recContext: BrowserContext;
  let recPage: Page;

  test.beforeAll(async ({ browser, playwright }) => {
    // Log in once per role (3 total) to respect the real auth login rate limit.
    ownerCtx = await playwright.request.newContext();
    ownerCsrf = await apiLogin(ownerCtx, 'owner.demo@example.test', DEMO_PASSWORD);
    const companies = (
      (await (await ownerCtx.get(`${API_BASE}/companies`)).json()) as {
        data: Array<{ company: { id: string } }>;
      }
    ).data;
    companyId = companies[0]!.company.id;

    candContext = await browser.newContext();
    candPage = await candContext.newPage();
    await uiLogin(candPage, 'candidate.demo@example.test', DEMO_PASSWORD, '/candidate/cvs');
    candCsrf = (
      (await (await candPage.request.get(`${API_BASE}/auth/session`)).json()) as {
        data: { csrfToken: string };
      }
    ).data.csrfToken;

    recContext = await browser.newContext();
    recPage = await recContext.newPage();
    await uiLogin(recPage, 'recruiter.demo@example.test', DEMO_PASSWORD, '/recruiter/applications');
  });

  test.afterAll(async () => {
    if (ownerCtx && ownerCsrf) {
      for (const job of createdJobs) {
        await ownerCtx.post(`${API_BASE}/jobs/${job.id}/close`, {
          headers: { Origin: WEB_ORIGIN, 'X-CSRF-Token': ownerCsrf },
          data: { version: job.version, reason: 'E2E cleanup' },
        });
      }
      await ownerCtx.dispose();
    }
    if (candPage && candCsrf) {
      for (const cvId of createdCvs) {
        await candPage.request.delete(`${API_BASE}/candidate/cvs/${cvId}`, {
          headers: { Origin: WEB_ORIGIN, 'X-CSRF-Token': candCsrf },
        });
      }
    }
    if (candContext) await candContext.close();
    if (recContext) await recContext.close();
  });

  test('E2E-B01: Upload valid PDF and block invalid format / oversized (>10 MiB) file', async ({
    browserName,
  }, testInfo) => {
    void browserName;
    const uniqueName = `e2e-cv-${randomUUID().slice(0, 8)}.pdf`;
    await candPage.goto('/candidate/cvs');
    await expect(candPage.getByTestId('cv-list-page')).toBeVisible();

    const fileInput = candPage.locator('#cv-file-upload-input');

    // 1. Reject non-PDF (.docx)
    await fileInput.setInputFiles({
      name: 'invalid-resume.docx',
      mimeType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
      buffer: Buffer.from('not a pdf'),
    });
    await expect(candPage.getByRole('alert')).toContainText('PDF');

    // 2. Reject oversized file (> 10 MiB)
    await fileInput.setInputFiles({
      name: 'too-large.pdf',
      mimeType: 'application/pdf',
      buffer: Buffer.alloc(10_485_761, 0x41),
    });
    await expect(candPage.getByRole('alert')).toContainText('10 MiB');

    // 3. Upload valid PDF via real API (stored in MinIO rms-cv)
    const uploadResp = candPage.waitForResponse(
      (r) => r.url().endsWith('/api/candidate/cvs') && r.request().method() === 'POST',
    );
    await fileInput.setInputFiles({
      name: uniqueName,
      mimeType: 'application/pdf',
      buffer: VALID_PDF_BUFFER,
    });
    expect((await uploadResp).status()).toBe(201);
    const cvCard = candPage.locator('.card', {
      has: candPage.getByText(uniqueName, { exact: true }),
    });
    await expect(cvCard).toBeVisible();
    await testInfo.attach('e2e-b01-cv-uploaded', {
      body: await candPage.screenshot({ fullPage: true }),
      contentType: 'image/png',
    });

    // 4. Delete unreferenced CV
    candPage.once('dialog', (d) => d.accept());
    const delResp = candPage.waitForResponse(
      (r) => r.url().includes('/api/candidate/cvs/') && r.request().method() === 'DELETE',
    );
    await cvCard.getByRole('button', { name: 'Xóa' }).click();
    expect((await delResp).status()).toBe(204);
    await expect(cvCard).toHaveCount(0);
  });

  test('E2E-B02: Apply for a published job with real CV and prevent duplicate submission', async ({
    browserName,
  }, testInfo) => {
    void browserName;
    const job = await createPublishedJob(
      ownerCtx,
      ownerCsrf,
      companyId,
      `E2E Apply Job ${randomUUID().slice(0, 6)}`,
    );
    createdJobs.push(job);
    const cvId = await uploadCvViaApi(
      candPage.request,
      candCsrf,
      `e2e-apply-${randomUUID().slice(0, 6)}.pdf`,
    );
    createdCvs.push(cvId);

    await candPage.goto(`/jobs/${job.id}`);
    await candPage.getByRole('button', { name: 'Ứng tuyển ngay' }).click();
    const select = candPage.locator('#apply-cv');
    await expect(select).toBeVisible();
    await expect(select.locator(`option[value="${cvId}"]`)).toHaveCount(1);
    await select.selectOption(cvId);
    await candPage.locator('#apply-cover-letter').fill('E2E cover letter submission');
    await candPage.getByRole('button', { name: 'Gửi hồ sơ' }).click();
    await expect(candPage.getByText('Nộp hồ sơ thành công!')).toBeVisible();
    await testInfo.attach('e2e-b02-applied', {
      body: await candPage.screenshot({ fullPage: true }),
      contentType: 'image/png',
    });

    // Duplicate application via API with a new Idempotency-Key must return 409
    const dup = await candPage.request.post(`${API_BASE}/jobs/${job.id}/applications`, {
      headers: {
        Origin: WEB_ORIGIN,
        'X-CSRF-Token': candCsrf,
        'Idempotency-Key': `e2e-dup-${randomUUID()}`,
      },
      data: { cvId },
    });
    expect(dup.status()).toBe(409);
  });

  test('E2E-B03: Direct CV replace in SUBMITTED and pending request in SCREENING', async ({
    browserName,
  }, testInfo) => {
    void browserName;
    const job = await createPublishedJob(
      ownerCtx,
      ownerCsrf,
      companyId,
      `E2E CV Change ${randomUUID().slice(0, 6)}`,
    );
    createdJobs.push(job);

    const cv1 = await uploadCvViaApi(
      candPage.request,
      candCsrf,
      `e2e-c1-${randomUUID().slice(0, 5)}.pdf`,
    );
    const cv2 = await uploadCvViaApi(
      candPage.request,
      candCsrf,
      `e2e-c2-${randomUUID().slice(0, 5)}.pdf`,
    );
    const cv3 = await uploadCvViaApi(
      candPage.request,
      candCsrf,
      `e2e-c3-${randomUUID().slice(0, 5)}.pdf`,
    );
    createdCvs.push(cv1, cv2, cv3);

    const submitRes = await candPage.request.post(`${API_BASE}/jobs/${job.id}/applications`, {
      headers: {
        Origin: WEB_ORIGIN,
        'X-CSRF-Token': candCsrf,
        'Idempotency-Key': `e2e-${randomUUID()}`,
      },
      data: { cvId: cv1 },
    });
    expect(submitRes.status()).toBe(201);
    const appId = ((await submitRes.json()) as { data: { applicationId: string } }).data
      .applicationId;

    // 1. Direct replace cv1 -> cv2 in SUBMITTED
    await candPage.goto(`/candidate/applications/${appId}`);
    await candPage.getByRole('button', { name: 'Thay đổi CV đã nộp' }).click();
    await candPage.locator('#select-new-cv').selectOption(cv2);
    await candPage.getByRole('button', { name: 'Cập nhật CV' }).click();
    await expect(candPage.getByText('Đã thay đổi CV thành công.')).toBeVisible();
    await expect(candPage.locator('code', { hasText: cv2 })).toBeVisible();

    // 2. Recruiter moves SUBMITTED -> SCREENING (no SHORTLISTED shortcut button)
    await recPage.goto(`/recruiter/applications/${appId}`);
    await expect(recPage.getByTestId('move-to-screening-btn')).toBeVisible();
    await expect(recPage.getByTestId('move-to-shortlisted-btn')).toHaveCount(0);
    await recPage.getByTestId('move-to-screening-btn').click();
    await expect(recPage.getByTestId('success-alert')).toContainText('SCREENING');

    // 3. Candidate requests CV change cv2 -> cv3 in SCREENING (currentCvVersionId remains cv2)
    await candPage.reload();
    await candPage.getByRole('button', { name: 'Đề nghị thay đổi CV' }).click();
    await candPage.locator('#select-new-cv').selectOption(cv3);
    await candPage.getByRole('button', { name: 'Cập nhật CV' }).click();
    await expect(candPage.getByText(/chờ nhà tuyển dụng xem xét/)).toBeVisible();
    await expect(candPage.locator('code', { hasText: cv2 })).toBeVisible();

    // 4. Recruiter approves CV change request -> current CV updates to cv3
    await recPage.reload();
    await expect(recPage.getByTestId('pending-cv-change-panel')).toBeVisible();
    await recPage.getByTestId('approve-cv-change-btn').click();
    await expect(recPage.getByTestId('success-alert')).toContainText('Đã duyệt thay đổi CV');
    await expect(recPage.getByTestId('current-cv-id')).toHaveText(cv3);
    await testInfo.attach('e2e-b03-cv-change-approved', {
      body: await recPage.screenshot({ fullPage: true }),
      contentType: 'image/png',
    });
  });

  test('E2E-B04: Recruiter review, candidate withdraw, and save/unsave a job', async ({
    browserName,
  }, testInfo) => {
    void browserName;
    const jobTitle = `E2E Withdraw Save ${randomUUID().slice(0, 6)}`;
    const job = await createPublishedJob(ownerCtx, ownerCsrf, companyId, jobTitle);
    createdJobs.push(job);

    const cvId = await uploadCvViaApi(
      candPage.request,
      candCsrf,
      `e2e-w-${randomUUID().slice(0, 5)}.pdf`,
    );
    createdCvs.push(cvId);

    // Save job via API (idempotent) then verify & unsave in UI
    expect(
      (
        await candPage.request.put(`${API_BASE}/saved-jobs/${job.id}`, {
          headers: { Origin: WEB_ORIGIN, 'X-CSRF-Token': candCsrf },
        })
      ).status(),
    ).toBe(204);
    await candPage.goto('/candidate/saved-jobs');
    await expect(candPage.getByTestId(`saved-job-${job.id}`)).toBeVisible();
    const unsaveResp = candPage.waitForResponse(
      (r) => r.url().includes(`/api/saved-jobs/${job.id}`) && r.request().method() === 'DELETE',
    );
    await candPage
      .getByTestId(`saved-job-${job.id}`)
      .getByRole('button', { name: 'Bỏ lưu' })
      .click();
    expect((await unsaveResp).status()).toBe(204);
    await expect(candPage.getByTestId(`saved-job-${job.id}`)).toHaveCount(0);

    // Apply, recruiter moves to SCREENING, candidate withdraws via UI
    const submitRes = await candPage.request.post(`${API_BASE}/jobs/${job.id}/applications`, {
      headers: {
        Origin: WEB_ORIGIN,
        'X-CSRF-Token': candCsrf,
        'Idempotency-Key': `e2e-w-${randomUUID()}`,
      },
      data: { cvId },
    });
    expect(submitRes.status()).toBe(201);
    const appId = ((await submitRes.json()) as { data: { applicationId: string } }).data
      .applicationId;

    await recPage.goto(`/recruiter/applications/${appId}`);
    await recPage.getByTestId('move-to-screening-btn').click();
    await expect(recPage.getByTestId('success-alert')).toContainText('SCREENING');

    await candPage.goto(`/candidate/applications/${appId}`);
    await candPage.getByRole('button', { name: 'Rút hồ sơ ứng tuyển' }).click();
    await candPage.getByRole('button', { name: 'Xác nhận rút hồ sơ' }).click();
    await expect(candPage.getByText(/Đã rút hồ sơ ứng tuyển thành công/)).toBeVisible();
    await testInfo.attach('e2e-b04-withdrawn', {
      body: await candPage.screenshot({ fullPage: true }),
      contentType: 'image/png',
    });
  });
});
