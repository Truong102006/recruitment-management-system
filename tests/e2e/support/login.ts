import { expect, type Page, type Response } from '@playwright/test';

// POST /api/auth/login is limited to 5 attempts per 60s per IP+email.
// Suites share one API process, so a legitimate login can get 429 when runs overlap.
export function retryAfterSeconds(body: unknown): number {
  const message =
    typeof body === 'object' && body !== null && 'message' in body
      ? String((body as { message?: unknown }).message ?? '')
      : '';
  const seconds = Number(/(\d+)\s*seconds?/.exec(message)?.[1] ?? 15);
  return Number.isFinite(seconds) && seconds > 0 ? seconds : 15;
}

export async function loginWithRetry(
  page: Page,
  email: string,
  password: string,
  target: string,
): Promise<void> {
  for (let attempt = 0; ; attempt += 1) {
    await page.goto(`/login?returnTo=${encodeURIComponent(target)}`);
    await page.getByLabel('Địa chỉ email').fill(email);
    await page.locator('#login-password').fill(password);
    const responsePromise = page.waitForResponse(
      (r) => r.url().endsWith('/api/auth/login') && r.request().method() === 'POST',
    );
    await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
    const response: Response = await responsePromise;
    const status = response.status();
    if (status === 429 && attempt < 4) {
      const body = await response.json().catch(() => undefined);
      await page.waitForTimeout((retryAfterSeconds(body) + 1) * 1000);
      continue;
    }
    expect(status, `login failed for ${email}`).toBe(200);
    await expect(page).toHaveURL(new RegExp(`${target.replaceAll('/', '\\/')}$`));
    return;
  }
}
