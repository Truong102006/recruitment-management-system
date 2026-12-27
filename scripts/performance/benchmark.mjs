import { mkdirSync, writeFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { performance } from 'node:perf_hooks';
import {
  buildSamplePdfBuffer,
  readNonNegativeNumber,
  readPositiveInt,
  renderApiMarkdown,
  summarizeApiScenario,
} from './metrics.mjs';

const env = process.env;
const baseUrl = (env.PERF_BASE_URL ?? 'http://127.0.0.1:3000/api').replace(/\/$/, '');
const origin = env.PERF_ORIGIN ?? 'http://127.0.0.1:5173';
const runtimeLabel = env.PERF_RUNTIME_LABEL ?? 'java-spring-boot';

const iterations = readPositiveInt(env, 'PERF_REQUESTS', 60);
const warmup = readPositiveInt(env, 'PERF_WARMUP', 5);
const concurrency = readPositiveInt(env, 'PERF_CONCURRENCY', 5);

const cvIterations = readPositiveInt(env, 'PERF_CV_REQUESTS', 5);
const cvWarmup = readPositiveInt(env, 'PERF_CV_WARMUP', 1);
const cvConcurrency = readPositiveInt(env, 'PERF_CV_CONCURRENCY', 2);

const p95LimitMs = readNonNegativeNumber(env, 'PERF_P95_MS', 1500);
const p99LimitMs = readNonNegativeNumber(env, 'PERF_P99_MS', 2000);
const cvP95LimitMs = readNonNegativeNumber(env, 'PERF_CV_P95_MS', 5000);
const cvP99LimitMs = readNonNegativeNumber(env, 'PERF_CV_P99_MS', 5000);
const maxErrorRate = readNonNegativeNumber(env, 'PERF_MAX_ERROR_RATE', 0.01);
const minRps = readNonNegativeNumber(env, 'PERF_MIN_RPS', 5);
const cvMinRps = readNonNegativeNumber(env, 'PERF_CV_MIN_RPS', 0.5);
const readyTimeoutMs = readPositiveInt(env, 'PERF_READY_TIMEOUT_MS', 60_000);

const reportPath = resolve(env.PERF_REPORT_PATH ?? 'reports/performance/api-benchmark.json');
const summaryPath = resolve(env.PERF_SUMMARY_PATH ?? 'reports/performance/api-benchmark.md');

const candidateEmail = env.PERF_CANDIDATE_EMAIL ?? 'candidate1@example.com';
const recruiterEmail = env.PERF_RECRUITER_EMAIL ?? 'recruiter1@example.com';
const adminEmail = env.PERF_ADMIN_EMAIL ?? 'admin@example.com';
const loginPassword = env.PERF_LOGIN_PASSWORD ?? env.SEED_DEMO_PASSWORD ?? '';
const companyId = env.PERF_COMPANY_ID ?? '20000000-0000-4000-8000-000000000001';
const jobId = env.PERF_JOB_ID ?? '30000000-0000-4000-8000-000000000001';

const samplePdfBytes = buildSamplePdfBuffer(131_072);

function extractSessionCookie(headers) {
  const setCookies =
    typeof headers.getSetCookie === 'function'
      ? headers.getSetCookie()
      : [headers.get('set-cookie')].filter(Boolean);
  for (const raw of setCookies) {
    const pair = raw.split(';')[0]?.trim();
    if (!pair) continue;
    if (pair.startsWith('__Host-recruitment_session=') || pair.startsWith('recruitment_session=')) {
      return pair;
    }
  }
  return null;
}

async function waitForApi() {
  const deadline = Date.now() + readyTimeoutMs;
  let lastError = 'no response';
  while (Date.now() < deadline) {
    try {
      const response = await fetch(`${baseUrl}/skills`, {
        headers: { accept: 'application/json', origin },
      });
      await response.arrayBuffer();
      if (response.ok) return;
      lastError = `HTTP ${response.status}`;
    } catch (error) {
      lastError = error instanceof Error ? error.message : String(error);
    }
    await new Promise((resolvePromise) => setTimeout(resolvePromise, 500));
  }
  throw new Error(`API did not become ready within ${readyTimeoutMs}ms (${lastError})`);
}

async function loginRole(roleName, email) {
  if (!loginPassword) {
    throw new Error('Set SEED_DEMO_PASSWORD or PERF_LOGIN_PASSWORD for authenticated benchmark');
  }
  const response = await fetch(`${baseUrl}/auth/login`, {
    method: 'POST',
    headers: {
      accept: 'application/json',
      'content-type': 'application/json',
      origin,
    },
    body: JSON.stringify({ email, password: loginPassword }),
  });
  const body = await response.text();
  if (!response.ok) {
    throw new Error(`Login for ${roleName} (${email}) failed with HTTP ${response.status}: ${body.slice(0, 200)}`);
  }
  const cookie = extractSessionCookie(response.headers);
  if (!cookie) {
    throw new Error(`Login for ${roleName} succeeded but no recruitment_session cookie was returned`);
  }

  const sessionResponse = await fetch(`${baseUrl}/auth/session`, {
    headers: { accept: 'application/json', origin, cookie },
  });
  const sessionText = await sessionResponse.text();
  if (!sessionResponse.ok) {
    throw new Error(`Session check for ${roleName} failed with HTTP ${sessionResponse.status}`);
  }
  let csrfToken = '';
  try {
    const parsed = JSON.parse(sessionText);
    csrfToken = parsed?.data?.csrfToken ?? '';
  } catch {
    throw new Error(`Session check for ${roleName} returned invalid JSON`);
  }
  return { cookie, csrfToken };
}

async function requestOnce(scenario, index) {
  const started = performance.now();
  let createdCvId = null;
  try {
    const options = scenario.buildRequest ? scenario.buildRequest(index) : {};
    const method = options.method ?? scenario.method ?? 'GET';
    const headers = {
      accept: 'application/json',
      origin,
      ...(scenario.headers ?? {}),
      ...(options.headers ?? {}),
    };
    const response = await fetch(`${baseUrl}${scenario.path}`, {
      method,
      headers,
      body: options.body,
    });
    const payloadText = await response.text();
    const elapsed = performance.now() - started;

    if (response.ok && scenario.extractCleanupId) {
      try {
        const parsed = JSON.parse(payloadText);
        createdCvId = scenario.extractCleanupId(parsed);
      } catch {
        createdCvId = null;
      }
    }

    if (createdCvId && scenario.cleanup) {
      // Cleanup executes outside the measured request latency window.
      await scenario.cleanup(createdCvId).catch(() => {});
    }

    return {
      ms: elapsed,
      ok: response.ok,
      status: response.status,
      error: response.ok ? null : `HTTP ${response.status}`,
    };
  } catch (error) {
    return {
      ms: performance.now() - started,
      ok: false,
      status: 0,
      error: error instanceof Error ? error.message : String(error),
    };
  }
}

async function runLoad(scenario, count, parallelism) {
  const results = new Array(count);
  let next = 0;
  const worker = async () => {
    while (true) {
      const index = next;
      next += 1;
      if (index >= count) return;
      results[index] = await requestOnce(scenario, index);
    }
  };
  const started = performance.now();
  await Promise.all(Array.from({ length: Math.min(parallelism, count) }, () => worker()));
  const durationMs = performance.now() - started;
  return { results, durationMs };
}

function writeReports(report) {
  const markdown = renderApiMarkdown(report);
  mkdirSync(dirname(reportPath), { recursive: true });
  mkdirSync(dirname(summaryPath), { recursive: true });
  writeFileSync(reportPath, `${JSON.stringify(report, null, 2)}\n`);
  writeFileSync(summaryPath, markdown);
}

async function main() {
  await waitForApi();

  const [candidate, recruiter, admin] = await Promise.all([
    loginRole('Candidate', candidateEmail),
    loginRole('Recruiter', recruiterEmail),
    loginRole('Admin', adminEmail),
  ]);

  const now = new Date();
  const from = new Date(now.getTime() - 30 * 24 * 60 * 60 * 1000);
  const statisticsQuery = new URLSearchParams({
    from: from.toISOString(),
    to: now.toISOString(),
    companyId,
  });

  const scenarios = [
    {
      name: 'public_job_search',
      role: 'Guest',
      srsRef: 'PER-2',
      method: 'GET',
      path: '/jobs?page=1&pageSize=20&location=Ho%20Chi%20Minh',
      headers: {},
    },
    {
      name: 'public_job_detail',
      role: 'Guest',
      srsRef: 'PER-2',
      method: 'GET',
      path: `/jobs/${jobId}`,
      headers: {},
    },
    {
      name: 'skills_catalog',
      role: 'Guest',
      srsRef: 'PER-2',
      method: 'GET',
      path: '/skills',
      headers: {},
    },
    {
      name: 'auth_session_check',
      role: 'Candidate',
      srsRef: 'PER-2',
      method: 'GET',
      path: '/auth/session',
      headers: { cookie: candidate.cookie },
    },
    {
      name: 'candidate_profile_read',
      role: 'Candidate',
      srsRef: 'PER-2',
      method: 'GET',
      path: '/candidate/profile',
      headers: { cookie: candidate.cookie },
    },
    {
      name: 'candidate_notifications',
      role: 'Candidate',
      srsRef: 'PER-2',
      method: 'GET',
      path: '/notifications',
      headers: { cookie: candidate.cookie },
    },
    {
      name: 'candidate_cv_upload_pdf',
      role: 'Candidate',
      srsRef: 'PER-3',
      method: 'POST',
      path: '/candidate/cvs',
      warmup: cvWarmup,
      requests: cvIterations,
      concurrency: cvConcurrency,
      p95LimitMs: cvP95LimitMs,
      p99LimitMs: cvP99LimitMs,
      minRps: cvMinRps,
      headers: {
        cookie: candidate.cookie,
        'x-csrf-token': candidate.csrfToken,
      },
      buildRequest: (index) => {
        const form = new FormData();
        const blob = new Blob([samplePdfBytes], { type: 'application/pdf' });
        form.append('file', blob, `bench-cv-${Date.now()}-${index}.pdf`);
        return { method: 'POST', body: form };
      },
      extractCleanupId: (parsed) => parsed?.data?.id ?? null,
      cleanup: async (cvId) => {
        const response = await fetch(`${baseUrl}/candidate/cvs/${cvId}`, {
          method: 'DELETE',
          headers: {
            accept: 'application/json',
            origin,
            cookie: candidate.cookie,
            'x-csrf-token': candidate.csrfToken,
          },
        });
        await response.arrayBuffer();
      },
    },
    {
      name: 'recruiter_company_jobs',
      role: 'Recruiter',
      srsRef: 'PER-2',
      method: 'GET',
      path: `/companies/${companyId}/jobs`,
      headers: { cookie: recruiter.cookie },
    },
    {
      name: 'recruiter_cohort_statistics',
      role: 'Recruiter',
      srsRef: 'PER-2 / RMS-RPT-1',
      method: 'GET',
      path: `/statistics?${statisticsQuery.toString()}`,
      headers: { cookie: recruiter.cookie },
    },
    {
      name: 'admin_audit_log',
      role: 'Admin',
      srsRef: 'PER-2 / RMS-RPT-2',
      method: 'GET',
      path: '/admin/audit',
      headers: { cookie: admin.cookie },
    },
  ];

  const defaults = { p95LimitMs, p99LimitMs, maxErrorRate, minRps };
  const summaries = [];

  for (const scenario of scenarios) {
    const scenarioWarmup = scenario.warmup ?? warmup;
    const scenarioRequests = scenario.requests ?? iterations;
    const scenarioConcurrency = scenario.concurrency ?? concurrency;

    await runLoad(scenario, scenarioWarmup, Math.min(scenarioConcurrency, 2));
    const { results, durationMs } = await runLoad(scenario, scenarioRequests, scenarioConcurrency);
    const summary = summarizeApiScenario(scenario, results, durationMs, defaults);
    summaries.push(summary);

    console.log(
      `[benchmark:api] ${summary.name} (${summary.role}): p50=${summary.latencyMs.p50}ms ` +
        `p95=${summary.latencyMs.p95}ms p99=${summary.latencyMs.p99}ms max=${summary.latencyMs.max}ms ` +
        `rps=${summary.throughputRps} errors=${summary.errors}/${summary.requests} ` +
        `${summary.passed ? 'PASS' : 'FAIL'}`,
    );
  }

  const passed = summaries.every((summary) => summary.passed);
  const report = {
    generatedAt: new Date().toISOString(),
    runtime: runtimeLabel,
    target: baseUrl,
    config: {
      iterations,
      warmup,
      concurrency,
      cvIterations,
      cvWarmup,
      cvConcurrency,
      p95LimitMs,
      p99LimitMs,
      cvP95LimitMs,
      cvP99LimitMs,
      maxErrorRate,
      minRps,
      cvMinRps,
    },
    passed,
    scenarios: summaries,
  };

  writeReports(report);
  console.log(`[benchmark:api] JSON report written to ${reportPath}`);
  console.log(`[benchmark:api] Markdown summary written to ${summaryPath}`);

  if (!passed) {
    process.exitCode = 1;
  }
}

main().catch((error) => {
  const message = error instanceof Error ? error.message : String(error);
  const report = {
    generatedAt: new Date().toISOString(),
    runtime: runtimeLabel,
    target: baseUrl,
    passed: false,
    error: message,
  };
  try {
    writeReports(report);
  } catch {
    // Keep original error visible if report write fails.
  }
  console.error(`[benchmark:api] FAILED: ${message}`);
  process.exitCode = 1;
});
