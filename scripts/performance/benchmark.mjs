import { mkdirSync, writeFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { performance } from 'node:perf_hooks';

const baseUrl = (process.env.PERF_BASE_URL ?? 'http://127.0.0.1:3000/api').replace(/\/$/, '');
const origin = process.env.PERF_ORIGIN ?? 'http://127.0.0.1:5173';
const iterations = readPositiveInt('PERF_REQUESTS', 60);
const warmup = readPositiveInt('PERF_WARMUP', 5);
const concurrency = readPositiveInt('PERF_CONCURRENCY', 5);
const p95Limit = readPositiveNumber('PERF_P95_MS', 1500);
const maxErrorRate = readPositiveNumber('PERF_MAX_ERROR_RATE', 0.01);
const readyTimeoutMs = readPositiveInt('PERF_READY_TIMEOUT_MS', 60_000);
const reportPath = resolve(process.env.PERF_REPORT_PATH ?? 'reports/performance/benchmark.json');

const loginEmail = process.env.PERF_LOGIN_EMAIL ?? 'recruiter1@example.com';
const loginPassword = process.env.PERF_LOGIN_PASSWORD ?? process.env.SEED_DEMO_PASSWORD ?? '';
const statisticsCompanyId = process.env.PERF_COMPANY_ID ?? '20000000-0000-4000-8000-000000000001';

function readPositiveInt(name, fallback) {
  const raw = process.env[name];
  if (raw === undefined || raw === '') return fallback;
  const value = Number.parseInt(raw, 10);
  if (!Number.isFinite(value) || value < 1) {
    throw new Error(`${name} must be a positive integer`);
  }
  return value;
}

function readPositiveNumber(name, fallback) {
  const raw = process.env[name];
  if (raw === undefined || raw === '') return fallback;
  const value = Number(raw);
  if (!Number.isFinite(value) || value < 0) {
    throw new Error(`${name} must be a non-negative number`);
  }
  return value;
}

function round(value, digits = 2) {
  const factor = 10 ** digits;
  return Math.round(value * factor) / factor;
}

function percentile(sortedLatencies, p) {
  if (sortedLatencies.length === 0) return 0;
  const index = Math.min(
    sortedLatencies.length - 1,
    Math.max(0, Math.ceil((p / 100) * sortedLatencies.length) - 1),
  );
  return sortedLatencies[index] ?? 0;
}

async function requestOnce(scenario) {
  const started = performance.now();
  try {
    const response = await fetch(`${baseUrl}${scenario.path}`, {
      method: 'GET',
      headers: {
        accept: 'application/json',
        origin,
        ...scenario.headers,
      },
    });
    await response.arrayBuffer();
    return {
      ms: performance.now() - started,
      ok: response.ok,
      status: response.status,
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
      results[index] = await requestOnce(scenario);
    }
  };
  const started = performance.now();
  await Promise.all(Array.from({ length: Math.min(parallelism, count) }, () => worker()));
  const durationMs = performance.now() - started;
  return { results, durationMs };
}

function summarize(scenario, results, durationMs) {
  const latencies = results.map((result) => result.ms).sort((a, b) => a - b);
  const errors = results.filter((result) => !result.ok).length;
  const errorRate = results.length === 0 ? 0 : errors / results.length;
  const totalMs = latencies.reduce((sum, value) => sum + value, 0);
  const p95 = percentile(latencies, 95);
  return {
    name: scenario.name,
    method: 'GET',
    path: scenario.path,
    requests: results.length,
    errors,
    errorRate: round(errorRate, 4),
    durationMs: round(durationMs),
    throughputRps: durationMs > 0 ? round(results.length / (durationMs / 1000)) : 0,
    latencyMs: {
      min: round(latencies[0] ?? 0),
      max: round(latencies[latencies.length - 1] ?? 0),
      mean: results.length === 0 ? 0 : round(totalMs / results.length),
      p50: round(percentile(latencies, 50)),
      p95: round(p95),
      p99: round(percentile(latencies, 99)),
    },
    passed: errorRate <= maxErrorRate && p95 <= p95Limit,
    errorSamples: results
      .filter((result) => !result.ok)
      .slice(0, 5)
      .map((result) => ({ status: result.status, error: result.error ?? null })),
  };
}

async function waitForApi() {
  const deadline = Date.now() + readyTimeoutMs;
  let lastError = 'no response';
  while (Date.now() < deadline) {
    try {
      const response = await fetch(`${baseUrl}/jobs?page=1&pageSize=1`, {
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

async function login() {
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
    body: JSON.stringify({ email: loginEmail, password: loginPassword }),
  });
  const body = await response.text();
  if (!response.ok) {
    throw new Error(`Login failed with HTTP ${response.status}: ${body.slice(0, 200)}`);
  }
  const setCookies =
    typeof response.headers.getSetCookie === 'function'
      ? response.headers.getSetCookie()
      : [response.headers.get('set-cookie')].filter(Boolean);
  const cookie = setCookies
    .map((value) => value.split(';')[0])
    .find((value) => value.includes('recruitment_session='));
  if (!cookie) {
    throw new Error('Login succeeded but no recruitment_session cookie was returned');
  }
  return cookie;
}

async function main() {
  await waitForApi();
  const cookie = await login();

  const now = new Date();
  const from = new Date(now.getTime() - 30 * 24 * 60 * 60 * 1000);
  const statisticsQuery = new URLSearchParams({
    from: from.toISOString(),
    to: now.toISOString(),
    companyId: statisticsCompanyId,
  });

  const scenarios = [
    {
      name: 'public_job_search',
      path: '/jobs?page=1&pageSize=20&location=Ho%20Chi%20Minh',
      headers: {},
    },
    {
      name: 'skills_catalog',
      path: '/skills',
      headers: {},
    },
    {
      name: 'recruiter_statistics',
      path: `/statistics?${statisticsQuery.toString()}`,
      headers: { cookie },
    },
  ];

  const summaries = [];
  for (const scenario of scenarios) {
    await runLoad(scenario, warmup, Math.min(concurrency, 2));
    const { results, durationMs } = await runLoad(scenario, iterations, concurrency);
    const summary = summarize(scenario, results, durationMs);
    summaries.push(summary);
    console.log(
      `[benchmark] ${summary.name}: p50=${summary.latencyMs.p50}ms p95=${summary.latencyMs.p95}ms ` +
        `p99=${summary.latencyMs.p99}ms rps=${summary.throughputRps} errors=${summary.errors}/${summary.requests} ` +
        `${summary.passed ? 'PASS' : 'FAIL'}`,
    );
  }

  const passed = summaries.every((summary) => summary.passed);
  const report = {
    generatedAt: new Date().toISOString(),
    target: baseUrl,
    config: {
      iterations,
      warmup,
      concurrency,
      p95LimitMs: p95Limit,
      maxErrorRate,
    },
    passed,
    scenarios: summaries,
  };
  mkdirSync(dirname(reportPath), { recursive: true });
  writeFileSync(reportPath, `${JSON.stringify(report, null, 2)}\n`);
  console.log(`[benchmark] report written to ${reportPath}`);
  if (!passed) {
    process.exitCode = 1;
  }
}

main().catch((error) => {
  const message = error instanceof Error ? error.message : String(error);
  const report = {
    generatedAt: new Date().toISOString(),
    target: baseUrl,
    passed: false,
    error: message,
  };
  try {
    mkdirSync(dirname(reportPath), { recursive: true });
    writeFileSync(reportPath, `${JSON.stringify(report, null, 2)}\n`);
  } catch {
    // Ignore report write failure while reporting the original error.
  }
  console.error(`[benchmark] FAILED: ${message}`);
  process.exitCode = 1;
});
