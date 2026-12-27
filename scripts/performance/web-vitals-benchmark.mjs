import { mkdirSync, writeFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { performance } from 'node:perf_hooks';
import { chromium } from '@playwright/test';
import {
  evaluateWebVitalSample,
  readNonNegativeNumber,
  readPositiveInt,
  renderWebVitalsMarkdown,
} from './metrics.mjs';

const env = process.env;
const webUrl = (env.PERF_WEB_URL ?? 'http://127.0.0.1:5173').replace(/\/$/, '');
const readyTimeoutMs = readPositiveInt(env, 'PERF_READY_TIMEOUT_MS', 60_000);

const candidateEmail = env.PERF_CANDIDATE_EMAIL ?? 'candidate1@example.com';
const recruiterEmail = env.PERF_RECRUITER_EMAIL ?? 'recruiter1@example.com';
const loginPassword = env.PERF_LOGIN_PASSWORD ?? env.SEED_DEMO_PASSWORD ?? '';

const limits = {
  fcpMs: readNonNegativeNumber(env, 'PERF_WEB_FCP_MS', 2500),
  lcpMs: readNonNegativeNumber(env, 'PERF_WEB_LCP_MS', 4000),
  loadMs: readNonNegativeNumber(env, 'PERF_WEB_LOAD_MS', 5000),
  cls: readNonNegativeNumber(env, 'PERF_WEB_CLS', 0.25),
};

const reportPath = resolve(env.PERF_WEB_REPORT_PATH ?? 'reports/performance/web-vitals.json');
const summaryPath = resolve(env.PERF_WEB_SUMMARY_PATH ?? 'reports/performance/web-vitals.md');

async function waitForWeb() {
  const deadline = Date.now() + readyTimeoutMs;
  let lastError = 'no response';
  while (Date.now() < deadline) {
    try {
      const response = await fetch(`${webUrl}/`, { headers: { accept: 'text/html' } });
      await response.arrayBuffer();
      if (response.ok) return;
      lastError = `HTTP ${response.status}`;
    } catch (error) {
      lastError = error instanceof Error ? error.message : String(error);
    }
    await new Promise((resolvePromise) => setTimeout(resolvePromise, 500));
  }
  throw new Error(`Web UI did not become ready within ${readyTimeoutMs}ms (${lastError})`);
}

async function installVitalsObservers(page) {
  await page.addInitScript(() => {
    window.__rmsVitals = { fcpMs: 0, lcpMs: 0, cls: 0 };
    try {
      new PerformanceObserver((list) => {
        for (const entry of list.getEntries()) {
          if (entry.name === 'first-contentful-paint') {
            window.__rmsVitals.fcpMs = entry.startTime;
          }
        }
      }).observe({ type: 'paint', buffered: true });
    } catch {
      // Paint observer unavailable.
    }
    try {
      new PerformanceObserver((list) => {
        const entries = list.getEntries();
        const last = entries[entries.length - 1];
        if (last) {
          window.__rmsVitals.lcpMs = last.renderTime || last.loadTime || last.startTime;
        }
      }).observe({ type: 'largest-contentful-paint', buffered: true });
    } catch {
      // LCP observer unavailable.
    }
    try {
      new PerformanceObserver((list) => {
        for (const entry of list.getEntries()) {
          if (!entry.hadRecentInput) {
            window.__rmsVitals.cls += entry.value;
          }
        }
      }).observe({ type: 'layout-shift', buffered: true });
    } catch {
      // CLS observer unavailable.
    }
  });
}

async function collectVitals(page) {
  await page.waitForTimeout(300);
  return page.evaluate(() => {
    const nav = performance.getEntriesByType('navigation')[0];
    const vitals = window.__rmsVitals ?? { fcpMs: 0, lcpMs: 0, cls: 0 };
    const ttfbMs = nav ? Math.max(0, nav.responseStart - nav.requestStart) : 0;
    const dclMs = nav ? Math.max(0, nav.domContentLoadedEventEnd) : 0;
    const loadMs = nav ? Math.max(0, nav.loadEventEnd || dclMs) : 0;
    const fcpMs = vitals.fcpMs || dclMs;
    const lcpMs = vitals.lcpMs || fcpMs;
    return { ttfbMs, fcpMs, lcpMs, dclMs, loadMs, cls: vitals.cls };
  });
}

async function measureRoute(browser, name, route) {
  const context = await browser.newContext({ viewport: { width: 1366, height: 768 } });
  const page = await context.newPage();
  await installVitalsObservers(page);

  let pageErrors = 0;
  let http5xx = 0;
  page.on('pageerror', () => {
    pageErrors += 1;
  });
  page.on('response', (response) => {
    if (response.status() >= 500) http5xx += 1;
  });

  try {
    await page.goto(`${webUrl}${route}`, { waitUntil: 'networkidle', timeout: 30_000 });
    const vitals = await collectVitals(page);
    return evaluateWebVitalSample(
      { name, route, ...vitals, interactionMs: null, pageErrors, http5xx },
      limits,
    );
  } finally {
    await context.close();
  }
}

async function measureAuthenticatedJourney(browser, name, targetRoute, email) {
  if (!loginPassword) {
    throw new Error('Set SEED_DEMO_PASSWORD or PERF_LOGIN_PASSWORD for authenticated web benchmark');
  }
  const context = await browser.newContext({ viewport: { width: 1366, height: 768 } });
  const page = await context.newPage();
  await installVitalsObservers(page);

  let pageErrors = 0;
  let http5xx = 0;
  page.on('pageerror', () => {
    pageErrors += 1;
  });
  page.on('response', (response) => {
    if (response.status() >= 500) http5xx += 1;
  });

  try {
    const encodedTarget = encodeURIComponent(targetRoute);
    await page.goto(`${webUrl}/login?returnTo=${encodedTarget}`, {
      waitUntil: 'networkidle',
      timeout: 30_000,
    });

    const emailInput = page.locator('input[type="email"], input[name="email"]').first();
    await emailInput.fill(email);
    await page.locator('#login-password').fill(loginPassword);

    const loginStarted = performance.now();
    const loginResponsePromise = page.waitForResponse(
      (r) => r.url().includes('/api/auth/login') && r.request().method() === 'POST',
      { timeout: 30_000 },
    );
    await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
    const loginResponse = await loginResponsePromise;
    if (loginResponse.status() !== 200) {
      throw new Error(`Login for ${name} returned HTTP ${loginResponse.status()}`);
    }
    await page.waitForURL(new RegExp(`${targetRoute.replaceAll('/', '\\/')}`), { timeout: 30_000 });
    await page.waitForLoadState('networkidle', { timeout: 30_000 });
    const interactionMs = performance.now() - loginStarted;

    // Reload target route with warm session cookie to capture full navigation Web Vitals.
    await page.goto(`${webUrl}${targetRoute}`, { waitUntil: 'networkidle', timeout: 30_000 });
    const vitals = await collectVitals(page);

    return evaluateWebVitalSample(
      { name, route: targetRoute, ...vitals, interactionMs, pageErrors, http5xx },
      limits,
    );
  } finally {
    await context.close();
  }
}

function writeReports(report) {
  const markdown = renderWebVitalsMarkdown(report);
  mkdirSync(dirname(reportPath), { recursive: true });
  mkdirSync(dirname(summaryPath), { recursive: true });
  writeFileSync(reportPath, `${JSON.stringify(report, null, 2)}\n`);
  writeFileSync(summaryPath, markdown);
}

async function main() {
  await waitForWeb();

  const browser = await chromium.launch({ headless: true });
  const journeys = [];
  try {
    journeys.push(await measureRoute(browser, 'guest_landing_page', '/'));
    journeys.push(await measureRoute(browser, 'guest_public_jobs_page', '/jobs'));
    journeys.push(
      await measureAuthenticatedJourney(
        browser,
        'candidate_login_to_profile',
        '/candidate/profile',
        candidateEmail,
      ),
    );
    journeys.push(
      await measureAuthenticatedJourney(
        browser,
        'recruiter_login_to_statistics',
        '/recruiter/statistics',
        recruiterEmail,
      ),
    );
  } finally {
    await browser.close();
  }

  for (const j of journeys) {
    console.log(
      `[benchmark:web] ${j.name} (${j.route}): ttfb=${j.ttfbMs}ms fcp=${j.fcpMs}ms lcp=${j.lcpMs}ms ` +
        `dcl=${j.dclMs}ms load=${j.loadMs}ms cls=${j.cls} login=${j.interactionMs ?? 'n/a'}ms ` +
        `jsErr=${j.pageErrors} http5xx=${j.http5xx} ${j.passed ? 'PASS' : 'FAIL'}`,
    );
  }

  const passed = journeys.every((j) => j.passed);
  const report = {
    generatedAt: new Date().toISOString(),
    target: webUrl,
    thresholds: limits,
    passed,
    journeys,
  };

  writeReports(report);
  console.log(`[benchmark:web] JSON report written to ${reportPath}`);
  console.log(`[benchmark:web] Markdown summary written to ${summaryPath}`);

  if (!passed) {
    process.exitCode = 1;
  }
}

main().catch((error) => {
  const message = error instanceof Error ? error.message : String(error);
  const report = {
    generatedAt: new Date().toISOString(),
    target: webUrl,
    thresholds: limits,
    passed: false,
    error: message,
  };
  try {
    writeReports(report);
  } catch {
    // Keep original error visible if report write fails.
  }
  console.error(`[benchmark:web] FAILED: ${message}`);
  process.exitCode = 1;
});
