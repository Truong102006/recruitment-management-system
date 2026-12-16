import { randomUUID } from 'node:crypto';
import { existsSync, readFileSync } from 'node:fs';
import { parseEnv } from 'node:util';
import { PrismaClient } from '@prisma/client';
import { expect, test, type Browser, type Page } from '@playwright/test';

const api = 'http://127.0.0.1:3000/api';
const minute = 60_000;
let db: PrismaClient;
let password: string;

interface Interview {
  id: string;
  version: number;
  status: string;
  applicationId: string;
  replacesInterviewId: string | null;
}

test.beforeAll(async () => {
  const local = existsSync('.env.local-demo')
    ? parseEnv(readFileSync('.env.local-demo', 'utf8'))
    : {};
  const url = new URL(
    process.env.RMS_MODULE_C_DATABASE_URL ??
      local.DATABASE_URL ??
      process.env.DATABASE_URL ??
      'postgresql://invalid/',
  );
  if (
    !['127.0.0.1', 'localhost', '[::1]'].includes(url.hostname) ||
    url.pathname !== '/recruitment_demo'
  ) {
    throw new Error('Module C tests require the local recruitment_demo database.');
  }
  if (process.env.VITE_ENABLE_DEMO_MOCKS === 'true')
    throw new Error('Disable demo mocks before running Module C.');
  password = process.env.SEED_DEMO_PASSWORD ?? local.SEED_DEMO_PASSWORD ?? '';
  if (!password) throw new Error('Seed the seven role accounts and set SEED_DEMO_PASSWORD.');
  db = new PrismaClient({ datasourceUrl: url.toString() });
});

test.afterAll(async () => {
  await db?.$disconnect();
});

async function evidence(page: Page, label: string) {
  await test.info().attach(label, { body: await page.screenshot(), contentType: 'image/png' });
}

async function fixture(label: string) {
  const [candidate, interviewer, company] = await Promise.all([
    db.userAccount.findUniqueOrThrow({ where: { email: 'candidate.demo@example.test' } }),
    db.userAccount.findUniqueOrThrow({ where: { email: 'interviewer.demo@example.test' } }),
    db.company.findUniqueOrThrow({ where: { taxCode: 'DEMO-LOCAL-001' } }),
  ]);
  const template = await db.jobPost.findFirstOrThrow({
    where: { companyId: company.id, status: 'PUBLISHED' },
  });
  const cvId = randomUUID();
  const appId = randomUUID();
  const title = `Module C ${label} ${appId.slice(0, 8)}`;
  await db.$transaction(async (tx) => {
    const versionNo =
      (
        await tx.cvVersion.aggregate({
          where: { candidateId: candidate.id },
          _max: { versionNo: true },
        })
      )._max.versionNo ?? 0;
    await tx.cvVersion.create({
      data: {
        id: cvId,
        candidateId: candidate.id,
        versionNo: versionNo + 1,
        originalName: 'module-c-test.pdf',
        objectKey: `module-c-test/${cvId}`,
        sizeBytes: BigInt(10),
        mimeType: 'application/pdf',
        checksumSha256: 'a'.repeat(64),
        status: 'READY',
        uploadExpiresAt: new Date(),
        readyAt: new Date(),
        storageVersionId: cvId,
      },
    });
    const job = await tx.jobPost.create({
      data: {
        companyId: company.id,
        createdBy: template.createdBy,
        title,
        description: template.description,
        location: template.location,
        headcount: 1,
        jobType: template.jobType,
        workplaceMode: template.workplaceMode,
        status: 'PUBLISHED',
        publishedAt: new Date(),
        deadline: new Date(Date.now() + 7 * 24 * 60 * minute),
      },
    });
    await tx.application.create({
      data: {
        id: appId,
        jobId: job.id,
        candidateId: candidate.id,
        originalCvVersionId: cvId,
        currentCvVersionId: cvId,
        candidateSnapshot: {
          name: candidate.fullName,
          email: candidate.email,
          phone: null,
          headline: null,
        },
        status: 'SHORTLISTED',
      },
    });
  });
  return { appId, title, interviewerId: interviewer.id };
}

async function signIn(browser: Browser, role: string, baseURL: string, target = '/interviews') {
  const context = await browser.newContext({ baseURL });
  try {
    const page = await context.newPage();
    await page.goto(`/login?returnTo=${encodeURIComponent(target)}`);
    await page.locator('#login-email').fill(`${role}.demo@example.test`);
    await page.locator('#login-password').fill(password);
    const login = page.waitForResponse(
      (response) =>
        response.url().endsWith('/api/auth/login') && response.request().method() === 'POST',
    );
    await page.locator('button[type=submit]').click();
    expect((await login).status()).toBe(200);
    await expect(page).toHaveURL(new URL(target, baseURL).toString());
    return page;
  } catch (error) {
    await context.close();
    throw error;
  }
}

function localTime(date: Date): string {
  return new Date(date.getTime() + 7 * 60 * minute).toISOString().slice(0, 16);
}

async function propose(
  page: Page,
  options: Awaited<ReturnType<typeof fixture>>,
  start: Date,
  length = 30,
) {
  await page.goto('/interviews');
  await page.getByTestId('open-schedule-modal-btn').click();
  await page.getByTestId('select-application-input').selectOption(options.appId);
  await page.getByTestId('schedule-start-at-input').fill(localTime(start));
  await page.getByTestId('schedule-duration-select').fill(String(length));
  await page.getByTestId(`interviewer-chip-${options.interviewerId}`).click();
  const created = page.waitForResponse(
    (response) =>
      response.url().endsWith(`/api/applications/${options.appId}/interviews`) &&
      response.request().method() === 'POST',
  );
  await page.getByTestId('confirm-schedule-btn').click();
  const response = await created;
  expect(response.status(), await response.text()).toBe(201);
  return (await response.json()).data as Interview;
}

async function respond(
  page: Page,
  interview: Interview,
  option: 'accept' | 'decline',
  expectedStatus = 200,
) {
  await page.goto(`/interviews/${interview.id}`);
  const responsePromise = page.waitForResponse(
    (response) =>
      response.url().endsWith(`/api/interviews/${interview.id}/respond`) &&
      response.request().method() === 'POST',
  );
  await page.getByTestId(`interview-${option}`).click();
  const response = await responsePromise;
  expect(response.status(), await response.text()).toBe(expectedStatus);
  return response.json();
}

async function cancel(page: Page, interview: Interview) {
  const status = await db.interview.findUnique({
    where: { id: interview.id },
    select: { status: true, startAt: true },
  });
  if (!status || !['PROPOSED', 'CONFIRMED'].includes(status.status) || status.startAt <= new Date())
    return;
  await page.goto(`/interviews/${interview.id}`);
  await page.getByTestId('interview-cancel').click();
  await page.getByLabel('Lý do hủy').fill('Kết thúc ca kiểm thử Phân hệ C');
  const responsePromise = page.waitForResponse(
    (response) =>
      response.url().endsWith(`/api/interviews/${interview.id}/cancel`) &&
      response.request().method() === 'POST',
  );
  await page.getByRole('button', { name: 'Xác nhận hủy' }).click();
  const response = await responsePromise;
  expect(response.status(), await response.text()).toBe(200);
}

async function withRoles(
  browser: Browser,
  baseURL: string,
  action: (
    pages: { recruiter: Page; candidate: Page; interviewer: Page },
    remember: (i: Interview) => Interview,
  ) => Promise<void>,
) {
  const pages: Page[] = [];
  const interviews: Interview[] = [];
  try {
    const recruiter = await signIn(browser, 'recruiter', baseURL);
    pages.push(recruiter);
    const candidate = await signIn(browser, 'candidate', baseURL);
    pages.push(candidate);
    const interviewer = await signIn(browser, 'interviewer', baseURL);
    pages.push(interviewer);
    await action({ recruiter, candidate, interviewer }, (interview) => {
      interviews.push(interview);
      return interview;
    });
  } finally {
    try {
      for (const interview of interviews.reverse()) await cancel(pages[0]!, interview);
    } finally {
      await Promise.all(pages.map((page) => page.context().close()));
    }
  }
}

function startIn(minutes: number) {
  return new Date(Math.floor(Date.now() / minute) * minute + minutes * minute);
}

test('E2E-C01 — propose, accept, confirm and decline', async ({ browser, baseURL }) => {
  const options = await fixture('C01');
  await withRoles(browser, baseURL!, async ({ recruiter, candidate, interviewer }, keep) => {
    const interview = keep(await propose(recruiter, options, startIn(90), 15));
    expect(interview.status).toBe('PROPOSED');
    expect(await db.interviewReservation.count({ where: { interviewId: interview.id } })).toBe(0);
    expect((await respond(candidate, interview, 'accept')).data.status).toBe('PROPOSED');
    expect((await respond(interviewer, interview, 'accept')).data.status).toBe('CONFIRMED');
    expect(
      await db.interviewReservation.count({
        where: { interviewId: interview.id, releasedAt: null },
      }),
    ).toBe(2);
    expect((await db.application.findUniqueOrThrow({ where: { id: options.appId } })).status).toBe(
      'INTERVIEW_SCHEDULED',
    );
    await evidence(interviewer, 'Confirmed interview');
    const declined = keep(await propose(recruiter, options, startIn(145), 120));
    expect((await respond(candidate, declined, 'decline')).data.status).toBe('DECLINED');
    expect(await db.interviewReservation.count({ where: { interviewId: declined.id } })).toBe(0);
  });
});

test('E2E-C02 — notify the overlapping 409 and allow adjacent slots', async ({
  browser,
  baseURL,
}) => {
  const options = await fixture('C02');
  await withRoles(browser, baseURL!, async ({ recruiter, candidate, interviewer }, keep) => {
    const start = startIn(180);
    const first = keep(await propose(recruiter, options, start));
    await respond(candidate, first, 'accept');
    await respond(interviewer, first, 'accept');
    const overlapping = keep(
      await propose(recruiter, options, new Date(start.getTime() + 15 * minute)),
    );
    await respond(candidate, overlapping, 'accept');
    const result = await respond(interviewer, overlapping, 'accept', 409);
    expect(result.code).toBe('TIME_CONFLICT');
    await expect(interviewer.getByTestId('interview-action-error')).toContainText('Trùng lịch');
    await evidence(interviewer, '409 conflict shown in the UI');
    expect((await db.interview.findUniqueOrThrow({ where: { id: overlapping.id } })).status).toBe(
      'PROPOSED',
    );
    expect(
      (
        await db.interviewParticipant.findUniqueOrThrow({
          where: {
            interviewId_userId: { interviewId: overlapping.id, userId: options.interviewerId },
          },
        })
      ).response,
    ).toBe('PENDING');
    const adjacent = keep(
      await propose(recruiter, options, new Date(start.getTime() + 30 * minute)),
    );
    await respond(candidate, adjacent, 'accept');
    expect((await respond(interviewer, adjacent, 'accept')).data.status).toBe('CONFIRMED');
  });
});

test('E2E-C03 — replace atomically and cancel the last confirmed interview', async ({
  browser,
  baseURL,
}) => {
  const options = await fixture('C03');
  await withRoles(browser, baseURL!, async ({ recruiter, candidate, interviewer }, keep) => {
    const first = keep(await propose(recruiter, options, startIn(240)));
    await respond(candidate, first, 'accept');
    await respond(interviewer, first, 'accept');
    await recruiter.goto(`/interviews/${first.id}`);
    await recruiter.getByTestId('interview-reschedule').click();
    await recruiter.getByLabel('Giờ mới').fill(localTime(startIn(255)));
    const created = recruiter.waitForResponse(
      (response) =>
        response.url().endsWith(`/api/interviews/${first.id}/reschedule`) &&
        response.request().method() === 'POST',
    );
    await recruiter.getByRole('button', { name: 'Gửi đề xuất đổi lịch' }).click();
    const response = await created;
    expect(response.status(), await response.text()).toBe(201);
    const replacement = keep((await response.json()).data as Interview);
    expect(replacement.replacesInterviewId).toBe(first.id);
    expect((await db.interview.findUniqueOrThrow({ where: { id: first.id } })).status).toBe(
      'CONFIRMED',
    );
    expect(
      await db.interviewReservation.count({ where: { interviewId: first.id, releasedAt: null } }),
    ).toBe(2);

    await respond(candidate, replacement, 'accept');
    expect((await respond(interviewer, replacement, 'accept')).data.status).toBe('CONFIRMED');
    const old = await db.interview.findUniqueOrThrow({ where: { id: first.id } });
    expect({ status: old.status, reason: old.cancelReason }).toEqual({
      status: 'CANCELLED',
      reason: 'RESCHEDULED',
    });
    expect(
      await db.interviewReservation.count({ where: { interviewId: first.id, releasedAt: null } }),
    ).toBe(0);
    await evidence(interviewer, 'Confirmed replacement');
    await cancel(recruiter, replacement);
    expect((await db.application.findUniqueOrThrow({ where: { id: options.appId } })).status).toBe(
      'SHORTLISTED',
    );
  });
});

test('E2E-C04 — obtain a real join grant and open the Jitsi iframe', async ({
  browser,
  baseURL,
}) => {
  const options = await fixture('C04');
  await withRoles(browser, baseURL!, async ({ recruiter, candidate, interviewer }, keep) => {
    const item = keep(await propose(recruiter, options, startIn(8), 15));
    await respond(candidate, item, 'accept');
    await respond(interviewer, item, 'accept');
    for (const page of [candidate, interviewer]) {
      await page.goto(`/interviews/${item.id}`);
      const grant = page.waitForResponse(
        (response) =>
          response.url() === `${api}/interviews/${item.id}/join` &&
          response.request().method() === 'POST',
      );
      await page.getByTestId('join-room-btn').click();
      const response = await grant;
      expect(response.status()).toBe(200);
      const { data } = await response.json();
      expect(data.ttlSeconds).toBeGreaterThanOrEqual(1);
      expect(data.ttlSeconds).toBeLessThanOrEqual(300);
      await expect(page.locator('iframe[title="Phòng phỏng vấn Jitsi"]')).toHaveAttribute(
        'src',
        new RegExp(`/${data.roomConfig.roomName}\\?jwt=`),
      );
      if (page === candidate) await evidence(page, 'Jitsi embedded in the RMS room');
      await page.getByTestId('leave-room-btn').click();
      await expect(page).toHaveURL(new RegExp(`/interviews/${item.id}$`));
    }
  });
});
