import { chromium } from '@playwright/test';
import { readFile, writeFile, mkdir } from 'node:fs/promises';
import assert from 'node:assert/strict';

const manifest = JSON.parse(await readFile('reports/cloud-demo/manifest.json', 'utf8'));
const env = await readFile('.env.local-demo', 'utf8');
const password =
  process.env.SEED_DEMO_PASSWORD ??
  env
    .match(/^SEED_DEMO_PASSWORD=(.*)$/m)?.[1]
    ?.trim()
    .replace(/^"|"$/g, '');
const base = process.env.DEMO_WEB_URL ?? 'http://localhost:5173';
const company = manifest.companies.find((c) => c.key === 'main').id;
const scenario = (key) => manifest.scenarios.find((s) => s.key === key);
const browser = await chromium.launch({ headless: true });
const results = [];
await mkdir('reports/cloud-demo/screenshots', { recursive: true });
try {
  for (const [role, paths] of [
    [
      'public',
      ['/', '/jobs', '/blog', '/tools/interview-questions', '/tools/mbti-test', '/tools/skills'],
    ],
    [
      'candidate',
      [
        '/candidate/profile',
        '/candidate/cvs',
        '/candidate/applications',
        `/candidate/applications/${scenario('hired').applicationId}`,
        '/candidate/saved-jobs',
        '/notifications',
      ],
    ],
    [
      'recruiter',
      [
        '/recruiter/jobs',
        '/recruiter/applications',
        `/recruiter/applications/${scenario('shortlisted').applicationId}`,
        '/interviews',
        '/recruiter/statistics',
      ],
    ],
    ['owner', ['/recruiter/company', '/recruiter/members']],
    [
      'interviewer',
      [
        '/interviews',
        `/interviews/${scenario('evaluation').interviewId}`,
        `/interviews/${scenario('evaluation').interviewId}/evaluation`,
      ],
    ],
    ['admin', ['/admin/users', '/admin/companies', '/admin/jobs', '/admin/audit', '/admin/events']],
  ]) {
    const context = await browser.newContext({ viewport: { width: 1440, height: 1000 } });
    const page = await context.newPage();
    const clientErrors = [],
      serverErrors = [];
    page.on('pageerror', (e) => clientErrors.push(e.message));
    page.on('response', (r) => {
      if (r.url().includes('/api/') && r.status() >= 500)
        serverErrors.push({ path: new URL(r.url()).pathname, status: r.status() });
    });
    try {
      if (role !== 'public') {
        await page.goto(`${base}/login`);
        await page.locator('input[type=email]').fill(`${role}.demo@example.test`);
        await page.locator('input[type=password]').fill(password);
        await page.locator('button[type=submit]').click();
        await page.waitForURL((url) => url.pathname !== '/login', { timeout: 20000 });
        assert.equal(
          await page.evaluate(async () => (await fetch('/api/auth/session')).status),
          200,
        );
      }
    } catch (error) {
      results.push({ role, path: '/login', pass: false, error: error.message });
      console.error('FAIL', role, '/login', error.message);
      await context.close();
      continue;
    }
    for (let i = 0; i < paths.length; i++) {
      const path = paths[i];
      try {
        await page.goto(`${base}${path}`);
        await page.waitForLoadState('networkidle');
        const select = page.locator('#company-select');
        if (['owner', 'recruiter'].includes(role) && (await select.count())) {
          await select.selectOption(company);
          await page.waitForLoadState('networkidle');
        }
        assert.equal(new URL(page.url()).pathname, path);
        assert.ok((await page.locator('body').innerText()).length > 150);
        if (role === 'candidate' && path === '/candidate/cvs')
          assert.ok((await page.locator('body').innerText()).includes('DEMO-candidate-CV'));
        assert.equal(clientErrors.length, 0, clientErrors.join(' | '));
        assert.equal(serverErrors.length, 0, JSON.stringify(serverErrors));
        await page.screenshot({
          path: `reports/cloud-demo/screenshots/${role}-${i + 1}.png`,
          fullPage: true,
        });
        results.push({ role, path, pass: true });
        console.log('PASS', role, path);
      } catch (error) {
        results.push({ role, path, pass: false, error: error.message });
        console.error('FAIL', role, path, error.message);
      }
    }
    await context.close();
  }
} finally {
  await browser.close();
  const report = {
    checkedAt: new Date().toISOString(),
    base,
    results,
    passed: results.filter((r) => r.pass).length,
    failed: results.filter((r) => !r.pass).length,
  };
  await writeFile('reports/cloud-demo/browser.json', JSON.stringify(report, null, 2) + '\n');
  console.log(JSON.stringify({ passed: report.passed, failed: report.failed }));
  if (report.failed) process.exitCode = 1;
}
