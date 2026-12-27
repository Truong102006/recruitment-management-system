import test from 'node:test';
import assert from 'node:assert/strict';
import http from 'node:http';
import { execFile } from 'node:child_process';
import { mkdtempSync, readFileSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join, resolve } from 'node:path';
import { promisify } from 'node:util';
import {
  buildSamplePdfBuffer,
  evaluateWebVitalSample,
  percentile,
  renderApiMarkdown,
  renderWebVitalsMarkdown,
  summarizeApiScenario,
} from './metrics.mjs';

const execFileAsync = promisify(execFile);

test('percentile handles empty, single, and 100-item sorted arrays', () => {
  assert.equal(percentile([], 95), 0);
  assert.equal(percentile([42], 50), 42);
  assert.equal(percentile([42], 99), 42);
  const sorted = Array.from({ length: 100 }, (_, i) => i + 1);
  assert.equal(percentile(sorted, 50), 50);
  assert.equal(percentile(sorted, 95), 95);
  assert.equal(percentile(sorted, 99), 99);
});

test('summarizeApiScenario evaluates PASS and FAIL threshold branches accurately', () => {
  const defaults = { p95LimitMs: 1500, p99LimitMs: 2000, maxErrorRate: 0.01, minRps: 5 };
  const scenario = { name: 'public_job_search', role: 'Guest', srsRef: 'PER-2', path: '/jobs' };

  const okResults = Array.from({ length: 20 }, (_, i) => ({ ms: 20 + i, ok: true, status: 200 }));
  const pass = summarizeApiScenario(scenario, okResults, 1000, defaults);
  assert.equal(pass.passed, true);
  assert.equal(pass.throughputRps, 20);
  assert.equal(pass.errorRate, 0);

  const slowP95Results = Array.from({ length: 20 }, () => ({ ms: 1600, ok: true, status: 200 }));
  const failP95 = summarizeApiScenario(scenario, slowP95Results, 1000, defaults);
  assert.equal(failP95.checks.p95, false);
  assert.equal(failP95.passed, false);

  const slowP99Results = Array.from({ length: 100 }, (_, i) => ({
    ms: i >= 98 ? 2500 : 100,
    ok: true,
    status: 200,
  }));
  const failP99 = summarizeApiScenario(scenario, slowP99Results, 1000, defaults);
  assert.equal(failP99.checks.p95, true);
  assert.equal(failP99.checks.p99, false);
  assert.equal(failP99.passed, false);

  const errorResults = [
    ...Array.from({ length: 18 }, () => ({ ms: 30, ok: true, status: 200 })),
    { ms: 30, ok: false, status: 500, error: 'HTTP 500' },
    { ms: 30, ok: false, status: 500, error: 'HTTP 500' },
  ];
  const failErr = summarizeApiScenario(scenario, errorResults, 1000, defaults);
  assert.equal(failErr.checks.errorRate, false);
  assert.equal(failErr.errorSamples.length, 2);
  assert.equal(failErr.passed, false);

  const lowRps = summarizeApiScenario(scenario, okResults, 10_000, defaults);
  assert.equal(lowRps.checks.minRps, false);
  assert.equal(lowRps.passed, false);
});

test('evaluateWebVitalSample validates UX thresholds, JS errors, and HTTP 5xx', () => {
  const limits = { fcpMs: 2500, lcpMs: 4000, loadMs: 5000, cls: 0.25 };
  const ok = evaluateWebVitalSample(
    { name: 'home', route: '/', ttfbMs: 50, fcpMs: 800, lcpMs: 1200, dclMs: 900, loadMs: 1500, cls: 0.05, pageErrors: 0, http5xx: 0 },
    limits,
  );
  assert.equal(ok.passed, true);

  const badLcp = evaluateWebVitalSample(
    { name: 'home', route: '/', fcpMs: 800, lcpMs: 4500, loadMs: 4800, cls: 0.05, pageErrors: 0, http5xx: 0 },
    limits,
  );
  assert.equal(badLcp.checks.lcp, false);
  assert.equal(badLcp.passed, false);

  const badCls = evaluateWebVitalSample(
    { name: 'home', route: '/', fcpMs: 800, lcpMs: 1200, loadMs: 1500, cls: 0.3, pageErrors: 0, http5xx: 0 },
    limits,
  );
  assert.equal(badCls.checks.cls, false);
  assert.equal(badCls.passed, false);

  const badErrors = evaluateWebVitalSample(
    { name: 'home', route: '/', fcpMs: 800, lcpMs: 1200, loadMs: 1500, cls: 0.01, pageErrors: 1, http5xx: 1 },
    limits,
  );
  assert.equal(badErrors.checks.pageErrors, false);
  assert.equal(badErrors.checks.http5xx, false);
  assert.equal(badErrors.passed, false);
});

test('buildSamplePdfBuffer produces a valid ~128 KiB PDF accepted by PdfSafetyInspector', () => {
  const buf = buildSamplePdfBuffer(131_072);
  assert.ok(buf.length >= 100_000 && buf.length <= 200_000, `Unexpected size: ${buf.length}`);
  const text = buf.toString('latin1');
  assert.match(text, /^%PDF-1\.4/);
  assert.match(text, /\bendobj\b/);
  assert.match(text, /\btrailer\b/);
  assert.ok(text.slice(-2048).includes('%%EOF'));
  assert.doesNotMatch(text, /\/Encrypt(?:\s|\/|<|\[)/);
});

test('renderApiMarkdown and renderWebVitalsMarkdown render PASS/FAIL tables', () => {
  const apiMd = renderApiMarkdown({
    generatedAt: '2026-12-27T00:00:00.000Z',
    runtime: 'java-spring-boot',
    target: 'http://127.0.0.1:3000/api',
    passed: true,
    scenarios: [
      summarizeApiScenario(
        { name: 'skills_catalog', role: 'Guest', srsRef: 'PER-2', path: '/skills' },
        [{ ms: 12, ok: true, status: 200 }],
        100,
        { p95LimitMs: 1500, p99LimitMs: 2000, maxErrorRate: 0.01, minRps: 5 },
      ),
    ],
  });
  assert.match(apiMd, /\| `skills_catalog` \|/);
  assert.match(apiMd, /✅ PASS/);

  const webMd = renderWebVitalsMarkdown({
    generatedAt: '2026-12-27T00:00:00.000Z',
    target: 'http://127.0.0.1:5173',
    thresholds: { fcpMs: 2500, lcpMs: 4000, loadMs: 5000, cls: 0.25 },
    passed: false,
    journeys: [
      evaluateWebVitalSample(
        { name: 'guest_landing_page', route: '/', fcpMs: 500, lcpMs: 5000, loadMs: 5100, cls: 0.02, pageErrors: 0, http5xx: 0 },
        { fcpMs: 2500, lcpMs: 4000, loadMs: 5000, cls: 0.25 },
      ),
    ],
  });
  assert.match(webMd, /\| `guest_landing_page` \|/);
  assert.match(webMd, /❌ FAIL/);
});

test('benchmark.mjs runs end-to-end against an in-memory mock HTTP API', async () => {
  const tempDir = mkdtempSync(join(tmpdir(), 'rms-bench-test-'));
  const reportPath = join(tempDir, 'api-benchmark.json');
  const summaryPath = join(tempDir, 'api-benchmark.md');
  let loginCalls = 0;

  const server = http.createServer((req, res) => {
    const url = (req.url ?? '').split('?')[0];
    if (req.method === 'POST' && url === '/api/auth/login') {
      loginCalls += 1;
      res.writeHead(200, {
        'content-type': 'application/json',
        'set-cookie': 'recruitment_session=mock-session; HttpOnly; Path=/',
      });
      res.end(JSON.stringify({ data: { id: 'u1' } }));
      return;
    }
    if (req.method === 'GET' && url === '/api/auth/session') {
      res.writeHead(200, { 'content-type': 'application/json' });
      res.end(JSON.stringify({ data: { csrfToken: 'mock-csrf' } }));
      return;
    }
    if (req.method === 'POST' && url === '/api/candidate/cvs') {
      req.resume();
      req.on('end', () => {
        res.writeHead(201, { 'content-type': 'application/json' });
        res.end(JSON.stringify({ data: { id: '00000000-0000-4000-8000-000000000099' } }));
      });
      return;
    }
    if (req.method === 'DELETE' && url.startsWith('/api/candidate/cvs/')) {
      res.writeHead(204);
      res.end();
      return;
    }
    res.writeHead(200, { 'content-type': 'application/json' });
    res.end(JSON.stringify({ data: [] }));
  });

  await new Promise((resolvePromise) => server.listen(0, '127.0.0.1', resolvePromise));
  const address = server.address();
  const baseUrl = `http://127.0.0.1:${address.port}/api`;

  try {
    await execFileAsync(process.execPath, [resolve('scripts/performance/benchmark.mjs')], {
      env: {
        ...process.env,
        PERF_BASE_URL: baseUrl,
        PERF_LOGIN_PASSWORD: 'TestPassword!2026',
        PERF_REQUESTS: '5',
        PERF_WARMUP: '1',
        PERF_CONCURRENCY: '2',
        PERF_CV_REQUESTS: '2',
        PERF_CV_WARMUP: '1',
        PERF_CV_CONCURRENCY: '1',
        PERF_MIN_RPS: '1',
        PERF_CV_MIN_RPS: '1',
        PERF_REPORT_PATH: reportPath,
        PERF_SUMMARY_PATH: summaryPath,
      },
    });
    assert.equal(loginCalls, 3, 'Expected exactly 1 login per role (Candidate, Recruiter, Admin)');
    const report = JSON.parse(readFileSync(reportPath, 'utf8'));
    assert.equal(report.passed, true);
    assert.equal(report.scenarios.length, 10);
    const md = readFileSync(summaryPath, 'utf8');
    assert.match(md, /candidate_cv_upload_pdf/);
    assert.match(md, /recruiter_cohort_statistics/);
    assert.match(md, /admin_audit_log/);
  } finally {
    await new Promise((resolvePromise) => server.close(resolvePromise));
    rmSync(tempDir, { recursive: true, force: true });
  }
});
