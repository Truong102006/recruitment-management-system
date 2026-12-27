import { expect, test, type Page } from '@playwright/test';
import { loginWithRetry } from './support/login';

function fixture(key: string): string {
  const value = process.env[key];
  if (!value) throw new Error(`Set ${key} from the local Module D fixture.`);
  return value;
}

async function login(page: Page, account: string, target: string) {
  await loginWithRetry(page, `${account}.demo@example.test`, fixture('SEED_DEMO_PASSWORD'), target);
}

test.beforeAll(() => {
  expect(process.env.VITE_ENABLE_DEMO_MOCKS).toBe('false');
});

// Both steps use the same fresh CONFIRMED interview and its application.
test.describe.serial('UI22 → UI23', () => {
  test('E2E-D01 — điểm danh, nộp phiếu và chốt COMPLETED', async ({ page, browser }) => {
    const path = '/interviews/' + fixture('RMS_D_INTERVIEW_ID');
    await login(page, 'recruiter', path);
    const card = page.getByTestId('interview-attendance-card');
    const selects = card.locator('select[name=attendance]');
    await expect(selects).toHaveCount(2);
    for (let index = 0; index < 2; index++) {
      await selects.nth(index).selectOption('ATTENDED');
      const refresh = page.waitForResponse((r) => r.url().endsWith(path + '/evaluation-context'));
      const saved = page.waitForResponse((r) => r.url().endsWith(path + '/attendance'));
      await card.getByRole('button', { name: 'Lưu điểm danh' }).nth(index).click();
      expect((await saved).status()).toBe(200);
      expect((await refresh).status()).toBe(200);
    }
    await expect(card.getByText('Đã điểm danh 2/2')).toBeVisible();
    await expect(card.getByText('Đã nhận 0/1 phiếu đánh giá')).toBeVisible();
    await expect(card.getByRole('button', { name: 'Hoàn tất phỏng vấn' })).toBeDisabled();
    await expect(card.getByLabel('Lý do vắng')).toHaveCount(0);
    await expect(card.getByRole('button', { name: 'Chốt vắng mặt' })).toHaveCount(0);
    const interviewer = await browser.newPage();
    try {
      await login(interviewer, 'interviewer', path + '/evaluation');
      await interviewer.getByLabel('Kỹ thuật').fill('5');
      await interviewer.getByLabel('Giao tiếp').fill('3');
      await interviewer.getByLabel('Phù hợp').fill('1');
      await interviewer.getByLabel('Khuyến nghị').selectOption('HIRE');
      await interviewer.getByLabel('Nhận xét nội bộ').fill('secret-scorecard-fixture');
      await interviewer.getByRole('button', { name: 'Lưu phiếu đánh giá' }).click();
      await expect(interviewer.getByText('Đã lưu phiếu đánh giá.')).toBeVisible();
    } finally {
      await interviewer.close();
    }
    await card.getByRole('button', { name: 'Cập nhật', exact: true }).click();
    await expect(card.getByText('Đã có phiếu đánh giá')).toBeVisible();
    const complete = page.waitForResponse((r) => r.url().endsWith(path + '/complete'));
    await card.getByRole('button', { name: 'Hoàn tất phỏng vấn' }).click();
    expect((await complete).status()).toBe(200);
    await expect(card.getByText('Đã hoàn tất', { exact: true })).toBeVisible();
  });

  test('E2E-D02 — công bố kết quả và kiểm tra dữ liệu ứng viên', async ({ page, browser }) => {
    const id = fixture('RMS_D_APPLICATION_ID');
    const recruiter = await browser.newPage();
    const rejected = process.env.RMS_D_RESULT === 'REJECTED';
    const message = 'Kết quả tuyển dụng API D';
    try {
      const detailRequest = recruiter.waitForRequest(
        (request) => new URL(request.url()).pathname === '/api/applications/' + id,
      );
      await login(recruiter, 'recruiter', '/recruiter/applications/' + id);
      await recruiter.getByTestId('publish-result-modal-btn').click();
      await recruiter
        .getByTestId(rejected ? 'result-rejected-radio' : 'result-hired-radio')
        .check();
      await recruiter.getByTestId('result-message-input').fill(message);
      if (rejected) {
        await recruiter.getByTestId('preview-result-btn').click();
        await expect(recruiter.getByText(/Bắt buộc nhập lý do từ chối nội bộ/)).toBeVisible();
        await recruiter.getByTestId('reject-reason-input').fill('secret-rejection-fixture');
      }
      const preview = recruiter.waitForResponse((r) =>
        r.url().endsWith('/applications/' + id + '/result/preview'),
      );
      await recruiter.getByTestId('preview-result-btn').click();
      expect((await preview).status()).toBe(200);
      const panel = recruiter.getByTestId('result-preview');
      await expect(panel).toContainText(message);
      await expect(panel).not.toContainText('secret-rejection-fixture');
      const before = await recruiter.request.fetch(await detailRequest);
      expect(before.status()).toBe(200);
      expect((await before.json()).data).toMatchObject({
        status: 'INTERVIEWED',
        resultPublishedAt: null,
      });
      const published = recruiter.waitForResponse((r) =>
        r.url().endsWith('/applications/' + id + '/publish-result'),
      );
      await recruiter.getByTestId('confirm-publish-result-btn').click();
      expect((await published).status()).toBe(200);
    } finally {
      await recruiter.close();
    }
    const detail = page.waitForResponse((r) => r.url().endsWith('/api/applications/' + id));
    await login(page, 'candidate', `/candidate/applications/${id}`);
    const response = await detail;
    expect((await response.json()).data.status).toBe(rejected ? 'REJECTED' : 'HIRED');
    expect(await response.text()).not.toMatch(
      /technicalScore|communicationScore|fitScore|internalReason|secret-scorecard|secret-rejection/,
    );
    await expect(page.getByText(message, { exact: true }).first()).toBeVisible();
    await expect(page.getByText('secret-scorecard-fixture')).toHaveCount(0);
    await expect(page.getByText('secret-rejection-fixture')).toHaveCount(0);
  });
});

test('E2E-D01 — ABSENT cần lý do, NO_SHOW phải đợi 30 phút', async ({ page }) => {
  const early = '/interviews/' + fixture('RMS_D_EARLY_NO_SHOW_ID');
  const late = '/interviews/' + fixture('RMS_D_NO_SHOW_ID');
  await login(page, 'recruiter', early);
  for (const path of [early, late]) {
    if (path === late) await page.goto(path);
    const card = page.getByTestId('interview-attendance-card');
    const candidate = card.getByRole('group', { name: /Ứng viên/ });
    await candidate.getByRole('combobox').selectOption('ABSENT');
    const save = candidate.getByRole('button', { name: 'Lưu điểm danh' });
    await expect(save).toBeDisabled();
    await candidate.getByLabel('Lý do vắng').fill('Không tham dự');
    const refresh = page.waitForResponse((r) => r.url().endsWith(path + '/evaluation-context'));
    await save.click();
    expect((await refresh).status()).toBe(200);
    if (path === early) {
      await expect(card.getByRole('button', { name: 'Chốt vắng mặt' })).toBeDisabled();
      await expect(card.getByText(/sau khi kết thúc 30 phút/)).toBeVisible();
      continue;
    }
    await card.getByLabel('Lý do chốt vắng mặt').fill('Không tham dự');
    const finish = page.waitForResponse((r) => r.url().endsWith(path + '/no-show'));
    await card.getByRole('button', { name: 'Chốt vắng mặt' }).click();
    expect((await finish).status()).toBe(200);
    await expect(card.getByRole('status').filter({ hasText: 'Vắng mặt' })).toBeVisible();
  }
});

test('E2E-D04 Admin — xem thống kê toàn hệ thống', async ({ page }) => {
  await login(page, 'admin', '/admin/statistics');
  await expect(page.getByTestId('admin-statistics-html-table')).toBeVisible();
  await expect(page.getByTestId('admin-count-submitted')).toHaveText(/^\d+$/);
});

test('E2E-D03 — đọc và đánh dấu đã đọc thông báo thật', async ({ page }) => {
  await login(page, 'candidate', '/notifications');
  const id = fixture('RMS_D_UI_NOTIFICATION_ID');
  const notice = page.getByTestId(`notification-${id}`);
  const unread = page.getByTestId('notifications-unread-count');
  await expect(notice).toBeVisible();
  const count = Number((await unread.innerText()).match(/\d+/)?.[0]);
  expect(count).toBeGreaterThan(0);
  const response = page.waitForResponse(
    (request) =>
      request.url().endsWith(`/api/notifications/${id}/read`) &&
      request.request().method() === 'PATCH',
  );
  await notice.getByRole('button', { name: 'Đánh dấu đã đọc', exact: true }).click();
  expect((await response).status()).toBe(200);
  await expect(unread).toHaveText(`Chưa đọc ${count - 1}`);
  await page.reload();
  await expect(notice.getByRole('button', { name: 'Đánh dấu đã đọc', exact: true })).toHaveCount(0);
});

test('E2E-D04 — UI25 áp dụng ngày đã chọn và đếm riêng từng hồ sơ', async ({ page }) => {
  await login(page, 'recruiter', '/recruiter/statistics');
  await expect(page.getByTestId('statistics-html-table')).toBeVisible();
  await page.getByTestId('toggle-custom-range-btn').click();
  await page.getByTestId('custom-start-date-input').fill('2020-01-01');
  await page.getByTestId('custom-end-date-input').fill('2020-02-01');
  const request = page.waitForResponse((response) => {
    const url = new URL(response.url());
    return (
      url.pathname === '/api/statistics' &&
      url.searchParams.get('from') === '2020-01-01T00:00:00+07:00'
    );
  });
  await page.getByTestId('apply-custom-range-btn').click();
  const response = await request;
  expect(response.status()).toBe(200);
  const { data: report } = await response.json();
  expect(report.denominator).toBeGreaterThan(0);
  await expect(page.getByTestId('count-submitted')).toHaveText(String(report.denominator));
  await expect(page.getByTestId('count-interview_scheduled')).toHaveText(
    String(report.denominator),
  );

  await page.getByTestId('custom-start-date-input').fill('2019-01-01');
  await page.getByTestId('custom-end-date-input').fill('2019-02-01');
  await page.getByTestId('apply-custom-range-btn').click();
  await expect(page.getByTestId('count-submitted')).toHaveText('0');
  await expect(page.getByTestId('overall-hired-rate')).toHaveText('—');
});
