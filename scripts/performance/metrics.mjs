export function readPositiveInt(env, name, fallback) {
  const raw = env[name];
  if (raw === undefined || raw === '') return fallback;
  const value = Number.parseInt(raw, 10);
  if (!Number.isFinite(value) || value < 1) {
    throw new Error(`${name} must be a positive integer`);
  }
  return value;
}

export function readNonNegativeNumber(env, name, fallback) {
  const raw = env[name];
  if (raw === undefined || raw === '') return fallback;
  const value = Number(raw);
  if (!Number.isFinite(value) || value < 0) {
    throw new Error(`${name} must be a non-negative number`);
  }
  return value;
}

export function round(value, digits = 2) {
  const factor = 10 ** digits;
  return Math.round(value * factor) / factor;
}

export function percentile(sortedValues, p) {
  if (sortedValues.length === 0) return 0;
  const index = Math.min(
    sortedValues.length - 1,
    Math.max(0, Math.ceil((p / 100) * sortedValues.length) - 1),
  );
  return sortedValues[index] ?? 0;
}

export function buildSamplePdfBuffer(targetBytes = 131_072) {
  const header =
    '%PDF-1.4\n' +
    '1 0 obj\n' +
    '<< /Type /Catalog /Pages 2 0 R >>\n' +
    'endobj\n' +
    '2 0 obj\n' +
    '<< /Type /Pages /Kids [] /Count 0 >>\n' +
    'endobj\n';
  const trailer = '\ntrailer\n<< /Root 1 0 R >>\n%%EOF\n';
  const minSize = Buffer.byteLength(header, 'ascii') + Buffer.byteLength(trailer, 'ascii');
  const padTotal = Math.max(0, targetBytes - minSize);
  const lineBody = `% ${'0'.repeat(76)}\n`;
  const fullLines = Math.floor(padTotal / lineBody.length);
  const remainder = padTotal - fullLines * lineBody.length;
  let padding = lineBody.repeat(fullLines);
  if (remainder >= 3) {
    padding += `% ${'0'.repeat(remainder - 3)}\n`;
  } else if (remainder > 0) {
    padding += ' '.repeat(remainder);
  }
  return Buffer.from(`${header}${padding}${trailer}`, 'ascii');
}

export function summarizeApiScenario(scenario, results, durationMs, defaults = {}) {
  const p95LimitMs = scenario.p95LimitMs ?? defaults.p95LimitMs ?? 1500;
  const p99LimitMs = scenario.p99LimitMs ?? defaults.p99LimitMs ?? 2000;
  const maxErrorRate = scenario.maxErrorRate ?? defaults.maxErrorRate ?? 0.01;
  const minRps = scenario.minRps ?? defaults.minRps ?? 5;

  const latencies = results.map((result) => result.ms).sort((a, b) => a - b);
  const errors = results.filter((result) => !result.ok).length;
  const errorRate = results.length === 0 ? 0 : errors / results.length;
  const totalMs = latencies.reduce((sum, value) => sum + value, 0);
  const throughputRps = durationMs > 0 ? results.length / (durationMs / 1000) : 0;

  const p50 = percentile(latencies, 50);
  const p95 = percentile(latencies, 95);
  const p99 = percentile(latencies, 99);

  const checks = {
    p95: p95 <= p95LimitMs,
    p99: p99 <= p99LimitMs,
    errorRate: errorRate <= maxErrorRate,
    minRps: throughputRps >= minRps,
  };

  return {
    name: scenario.name,
    role: scenario.role ?? 'Guest',
    srsRef: scenario.srsRef ?? 'PER-2',
    method: scenario.method ?? 'GET',
    path: scenario.path,
    requests: results.length,
    errors,
    errorRate: round(errorRate, 4),
    durationMs: round(durationMs),
    throughputRps: round(throughputRps),
    latencyMs: {
      min: round(latencies[0] ?? 0),
      mean: results.length === 0 ? 0 : round(totalMs / results.length),
      p50: round(p50),
      p95: round(p95),
      p99: round(p99),
      max: round(latencies[latencies.length - 1] ?? 0),
    },
    thresholds: {
      p95LimitMs,
      p99LimitMs,
      maxErrorRate,
      minRps,
    },
    checks,
    passed: checks.p95 && checks.p99 && checks.errorRate && checks.minRps,
    errorSamples: results
      .filter((result) => !result.ok)
      .slice(0, 5)
      .map((result) => ({ status: result.status, error: result.error ?? null })),
  };
}

export function evaluateWebVitalSample(sample, limits) {
  const fcpMs = round(sample.fcpMs ?? 0);
  const lcpMs = round(sample.lcpMs ?? 0);
  const loadMs = round(sample.loadMs ?? 0);
  const cls = round(sample.cls ?? 0, 4);
  const pageErrors = sample.pageErrors ?? 0;
  const http5xx = sample.http5xx ?? 0;

  const checks = {
    fcp: fcpMs <= limits.fcpMs,
    lcp: lcpMs <= limits.lcpMs,
    load: loadMs <= limits.loadMs,
    cls: cls <= limits.cls,
    pageErrors: pageErrors === 0,
    http5xx: http5xx === 0,
  };

  return {
    ...sample,
    ttfbMs: round(sample.ttfbMs ?? 0),
    fcpMs,
    lcpMs,
    dclMs: round(sample.dclMs ?? 0),
    loadMs,
    cls,
    interactionMs: sample.interactionMs == null ? null : round(sample.interactionMs),
    pageErrors,
    http5xx,
    thresholds: { ...limits },
    checks,
    passed:
      checks.fcp &&
      checks.lcp &&
      checks.load &&
      checks.cls &&
      checks.pageErrors &&
      checks.http5xx,
  };
}

export function renderApiMarkdown(report) {
  const lines = [
    `## API Performance & Latency Benchmark (${report.runtime ?? 'unknown'})`,
    '',
    `- **Target:** \`${report.target}\``,
    `- **Generated at:** \`${report.generatedAt}\``,
    `- **Verdict:** ${report.passed ? '✅ PASS' : '❌ FAIL'}`,
    '',
  ];

  if (report.error) {
    lines.push(`> **Error:** ${report.error}`);
    return `${lines.join('\n')}\n`;
  }

  lines.push(
    '| Scenario | Role | SRS | Method | Req | Err% | p50 (ms) | p95 (ms) | p99 (ms) | Max (ms) | RPS | Limit (p95/p99/RPS/Err) | Result |',
    '| :--- | :--- | :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | :--- | :--- |',
  );

  for (const s of report.scenarios ?? []) {
    const errPct = `${round(s.errorRate * 100, 2)}%`;
    const limit = `≤${s.thresholds.p95LimitMs}/${s.thresholds.p99LimitMs}ms, ≥${s.thresholds.minRps}, ≤${round(s.thresholds.maxErrorRate * 100, 2)}%`;
    const status = s.passed ? '✅ PASS' : '❌ FAIL';
    lines.push(
      `| \`${s.name}\` | ${s.role} | ${s.srsRef} | \`${s.method}\` | ${s.requests} | ${errPct} | ${s.latencyMs.p50} | ${s.latencyMs.p95} | ${s.latencyMs.p99} | ${s.latencyMs.max} | ${s.throughputRps} | ${limit} | ${status} |`,
    );
  }

  lines.push('');
  return `${lines.join('\n')}\n`;
}

export function renderWebVitalsMarkdown(report) {
  const lines = [
    '## Real-Browser End-User UX Benchmark (Playwright Web Vitals)',
    '',
    `- **Target:** \`${report.target}\``,
    `- **Generated at:** \`${report.generatedAt}\``,
    `- **Verdict:** ${report.passed ? '✅ PASS' : '❌ FAIL'}`,
    '',
  ];

  if (report.error) {
    lines.push(`> **Error:** ${report.error}`);
    return `${lines.join('\n')}\n`;
  }

  const limits = report.thresholds ?? {};
  lines.push(
    `Thresholds: FCP ≤ \`${limits.fcpMs} ms\`, LCP ≤ \`${limits.lcpMs} ms\`, Load ≤ \`${limits.loadMs} ms\`, CLS ≤ \`${limits.cls}\`, JS errors = \`0\`, HTTP 5xx = \`0\`.`,
    '',
    '| Journey | Route | TTFB (ms) | FCP (ms) | LCP (ms) | DCL (ms) | Load (ms) | CLS | Login (ms) | JS Err | 5xx | Result |',
    '| :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | :--- |',
  );

  for (const j of report.journeys ?? []) {
    const loginCol = j.interactionMs == null ? '—' : String(j.interactionMs);
    const status = j.passed ? '✅ PASS' : '❌ FAIL';
    lines.push(
      `| \`${j.name}\` | \`${j.route}\` | ${j.ttfbMs} | ${j.fcpMs} | ${j.lcpMs} | ${j.dclMs} | ${j.loadMs} | ${j.cls} | ${loginCol} | ${j.pageErrors} | ${j.http5xx} | ${status} |`,
    );
  }

  lines.push('');
  return `${lines.join('\n')}\n`;
}
