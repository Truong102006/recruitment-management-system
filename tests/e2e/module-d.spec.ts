import { expect, test, type Page } from '@playwright/test';

function fixture(key: string): string {
  const value = process.env[key];
  if (!value) throw new Error(`Set ${key} from the local Module D fixture.`);
  return value;
}

async function login(page: Page, account: string, target: string) {
  await page.goto(`/login?returnTo=${encodeURIComponent(target)}`);
  await page.getByLabel('Địa chỉ email').fill(`${account}.demo@example.test`);
  await page.locator('#login-password').fill(fixture('SEED_DEMO_PASSWORD'));
  const response = page.waitForResponse(
    (result) => result.url().endsWith('/api/auth/login') && result.request().method() === 'POST',
  );
  await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
  expect((await response).status()).toBe(200);
  await expect(page).toHaveURL((url) => url.pathname === target);
}

test.beforeAll(() => {
  expect(process.env.VITE_ENABLE_DEMO_MOCKS).toBe('false');
});

test('E2E-D01 — điểm danh, nộp phiếu và hoàn tất phỏng vấn', async ({ browser, page }) => {
  test.skip(
    process.env.RMS_D_HOST_UI !== 'true',
    'Chờ Phân hệ C gắn component điểm danh và phiếu vào màn hình chính.',
  );
  const id = fixture('RMS_D_UI_INTERVIEW_ID');
  await login(page, 'recruiter', `/interviews/${id}`);
  for (const row of await page
    .getByRole('group')
    .filter({ has: page.getByLabel('Điểm danh', { exact: true }) })
    .all()) {
    await row.getByLabel('Điểm danh', { exact: true }).selectOption('ATTENDED');
    const attendance = page.waitForResponse(
      (response) =>
        response.url().endsWith('/attendance') && response.request().method() === 'PATCH',
    );
    await row.getByRole('button', { name: 'Lưu điểm danh' }).click();
    expect((await attendance).status()).toBe(200);
  }
  const interviewer = await browser.newPage({ baseURL: test.info().project.use.baseURL });
  try {
    await login(interviewer, 'interviewer', `/interviews/${id}/evaluation`);
    await interviewer.getByLabel('Kỹ thuật').fill('5');
    await interviewer.getByLabel('Giao tiếp').fill('4');
    await interviewer.getByLabel('Phù hợp').fill('1');
    await interviewer.getByLabel('Nhận xét nội bộ').fill('Scorecard fixture — nội bộ');
    await interviewer.getByRole('button', { name: 'Lưu phiếu đánh giá' }).click();
    await expect(interviewer.getByText('Đã lưu phiếu đánh giá.')).toBeVisible();
    await page.getByRole('button', { name: 'Hoàn tất phỏng vấn' }).click();
    await expect(page.getByRole('status').filter({ hasText: 'COMPLETED' })).toBeVisible();
  } finally {
    await interviewer.close();
  }
});

test('E2E-D02 — recruiter công bố HIRED/REJECTED và ứng viên chỉ thấy nội dung công khai', async ({
  browser,
  page,
}) => {
  test.skip(
    process.env.RMS_D_HOST_UI !== 'true',
    'Chờ Phân hệ B gắn component công bố trên chi tiết hồ sơ.',
  );
  const targets = [
    { application: fixture('RMS_D_UI_HIRE_ID'), result: 'HIRED' },
    { application: fixture('RMS_D_UI_REJECT_ID'), result: 'REJECTED' },
  ] as const;
  await login(page, 'recruiter', `/recruiter/applications/${targets[0].application}`);
  const viewer = await browser.newPage({ baseURL: test.info().project.use.baseURL });
  try {
    await login(viewer, 'candidate', `/candidate/applications/${targets[0].application}`);
    for (const { application, result } of targets) {
      await page.goto(`/recruiter/applications/${application}`);
      const publicMessage = `Kết quả tuyển dụng ${result}`;
      await page.getByLabel('Kết quả', { exact: true }).selectOption(result);
      await page.getByLabel('Thông điệp công khai').fill(publicMessage);
      if (result === 'REJECTED') await page.getByLabel('Lý do nội bộ').fill('Nội bộ QA D');
      await page.getByRole('button', { name: 'Xem trước kết quả' }).click();
      await expect(page.getByLabel('Nội dung ứng viên sẽ nhận')).toContainText(publicMessage);
      await page.getByRole('button', { name: 'Công bố kết quả' }).click();
      await expect(page.getByText('Đã công bố kết quả.')).toBeVisible();
      await viewer.goto(`/candidate/applications/${application}`);
      await expect(viewer.getByText(publicMessage)).toBeVisible();
      await expect(viewer.getByText('Nội bộ QA D')).toHaveCount(0);
    }
  } finally {
    await viewer.close();
  }
});

test('E2E-D02 — phần ứng viên đọc kết quả đã công bố qua API', async ({ page }) => {
  const id = fixture('RMS_D_APPLICATION_ID');
  await login(page, 'candidate', `/candidate/applications/${id}`);
  await expect(page.getByText('Kết quả tuyển dụng API D', { exact: true }).first()).toBeVisible();
  await expect(page.getByText('secret-scorecard-fixture')).toHaveCount(0);
  await expect(page.getByText('secret-rejection-fixture')).toHaveCount(0);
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
