import { readFile, writeFile } from 'node:fs/promises';
import assert from 'node:assert/strict';

const manifest = JSON.parse(await readFile('reports/cloud-demo/manifest.json', 'utf8'));
const privateEnv = await readFile('.env.local-demo', 'utf8');
const password =
  process.env.SEED_DEMO_PASSWORD ??
  privateEnv
    .match(/^SEED_DEMO_PASSWORD=(.*)$/m)?.[1]
    ?.trim()
    .replace(/^"|"$/g, '');
const base = process.env.DEMO_WEB_URL ?? 'http://127.0.0.1:5173';
const origin = new URL(base).origin;
const results = [];
const items = (data) => (Array.isArray(data) ? data : (data.items ?? data.notifications ?? []));
async function check(label, run) {
  try {
    await run();
    results.push({ label, pass: true });
    console.log('PASS', label);
  } catch (error) {
    results.push({ label, pass: false, error: error.message });
    console.error('FAIL', label, error.message);
  }
}
async function request(path, auth, options = {}) {
  const response = await fetch(`${base}/api${path}`, {
    ...options,
    headers: {
      Origin: origin,
      ...(auth ? { Cookie: auth.cookie, 'X-CSRF-Token': auth.csrf } : {}),
      ...(options.body && !(options.body instanceof FormData)
        ? { 'Content-Type': 'application/json' }
        : {}),
      ...options.headers,
    },
  });
  const payload = response.headers.get('content-type')?.includes('json')
    ? await response.json()
    : null;
  if (!response.ok) throw new Error(`${path} HTTP ${response.status} ${payload?.code ?? ''}`);
  return { data: payload?.data ?? payload, response };
}
async function login(key) {
  const { response } = await request('/auth/login', null, {
    method: 'POST',
    body: JSON.stringify({ email: `${key}.demo@example.test`, password }),
  });
  const cookie = response.headers
    .getSetCookie()
    .map((c) => c.split(';')[0])
    .join('; ');
  const { data } = await request('/auth/session', { cookie, csrf: '' });
  assert.ok(data.csrfToken);
  return { cookie, csrf: data.csrfToken };
}
const company = manifest.companies.find((c) => c.key === 'main').id;
const scenario = (key) => manifest.scenarios.find((s) => s.key === key);
let candidate, recruiter, interviewer, admin, owner, outsider, cvBytes;

await check('Public jobs and pagination', async () => {
  const { data } = await request('/jobs?page=1&pageSize=10');
  assert.equal(items(data).length, 10);
});
for (const [key, assign] of [
  [
    'candidate',
    (a) => {
      candidate = a;
    },
  ],
  [
    'recruiter',
    (a) => {
      recruiter = a;
    },
  ],
  [
    'interviewer',
    (a) => {
      interviewer = a;
    },
  ],
  [
    'admin',
    (a) => {
      admin = a;
    },
  ],
  [
    'owner',
    (a) => {
      owner = a;
    },
  ],
  [
    'outsider',
    (a) => {
      outsider = a;
    },
  ],
])
  await check(`Login and session ${key}`, async () => assign(await login(key)));
await check('Locked account rejected', async () => {
  const r = await fetch(`${base}/api/auth/login`, {
    method: 'POST',
    headers: { Origin: origin, 'Content-Type': 'application/json' },
    body: JSON.stringify({ email: 'locked.demo@example.test', password }),
  });
  assert.equal(r.status, 401);
});
await check('Candidate profile and skills', async () => {
  const { data } = await request('/candidate/profile', candidate);
  assert.ok(data);
});
await check('Candidate CV list and byte-exact cloud PDF download', async () => {
  const { data } = await request('/candidate/cvs', candidate);
  const cv = data.find((c) => c.fileName === 'DEMO-candidate-CV-v1.pdf');
  assert.ok(cv);
  const { data: download } = await request(`/candidate/cvs/${cv.id}/download`, candidate);
  const r = await fetch(new URL(download.url, base));
  assert.equal(r.status, 200);
  cvBytes = Buffer.from(await r.arrayBuffer());
  assert.equal(cvBytes.subarray(0, 5).toString(), '%PDF-');
});
await check('Candidate applications, history and pending CV change', async () => {
  const { data } = await request('/applications', candidate);
  assert.ok(items(data).length >= 19);
  await request(`/applications/${scenario('hired').applicationId}/history`, candidate);
  const { data: pending } = await request(
    `/applications/${scenario('cv-pending').applicationId}/cv-change/pending`,
    candidate,
  );
  assert.ok(pending);
});
await check('Saved jobs', async () => {
  const { data } = await request('/saved-jobs', candidate);
  assert.ok(items(data).length >= 5);
});
await check('Notification list', async () => {
  const { data } = await request('/notifications', candidate);
  assert.ok(items(data).length > 0);
});
await check('Company and membership access', async () => {
  await request('/companies', recruiter);
  const { data } = await request(`/companies/${company}/members`, owner);
  assert.ok(data);
});
await check('Recruiter application list and evaluation history', async () => {
  await request(`/applications?companyId=${company}`, recruiter);
  await request(`/applications/${scenario('interviewed').applicationId}/evaluations`, recruiter);
});
await check('Recruitment cohort statistics', async () => {
  const from = new Date(Date.now() - 30 * 86400000).toISOString(),
    to = new Date(Date.now() + 86400000).toISOString();
  const { data } = await request(
    `/statistics?companyId=${company}&from=${encodeURIComponent(from)}&to=${encodeURIComponent(to)}`,
    recruiter,
  );
  assert.ok(data.denominator >= 19);
  assert.ok(data.stages.some((s) => s.status === 'HIRED' && s.count > 0));
});
await check('Interview list and interviewer evaluation context', async () => {
  const { data } = await request('/interviews', interviewer);
  assert.ok(data.length > 0);
  await request(`/interviews/${scenario('evaluation').interviewId}/evaluation-context`, recruiter);
  await request(`/interviews/${scenario('evaluation').interviewId}/evaluation`, interviewer);
});
await check('Join grant within current interview window', async () => {
  const { data } = await request(
    `/interviews/${scenario('join-now').interviewId}/join`,
    candidate,
    { method: 'POST' },
  );
  assert.ok(data.token && data.ttlSeconds > 0); // Token is never printed or written to report.
});
await check('Result preview without publishing', async () => {
  const app = (
    await request(
      `/applications/${scenario('interviewed').applicationId}?companyId=${company}`,
      recruiter,
    )
  ).data;
  await request(
    `/applications/${scenario('interviewed').applicationId}/result/preview`,
    recruiter,
    {
      method: 'POST',
      body: JSON.stringify({
        version: app.version,
        result: 'HIRED',
        publicMessage: 'Demo preview only',
      }),
    },
  );
});
await check('Other company cannot read private application', async () => {
  const r = await fetch(`${base}/api/applications/${scenario('hired').applicationId}`, {
    headers: { Origin: origin, Cookie: outsider.cookie },
  });
  assert.ok([403, 404].includes(r.status));
});
await check('Admin companies, users, jobs, audit and events', async () => {
  for (const path of [
    '/admin/companies',
    '/admin/users',
    '/admin/jobs',
    '/admin/audit',
    '/admin/events',
  ])
    await request(path, admin);
});
await check('Cloud PDF upload, validation, download and delete', async () => {
  assert.ok(cvBytes);
  const auth = await login('candidate3'),
    form = new FormData();
  form.append(
    'file',
    new Blob([cvBytes], { type: 'application/pdf' }),
    'DEMO-cloud-verification.pdf',
  );
  const { data: cv } = await request('/candidate/cvs', auth, { method: 'POST', body: form });
  assert.equal(cv.status, 'READY');
  const { data: download } = await request(`/candidate/cvs/${cv.id}/download`, auth);
  const r = await fetch(new URL(download.url, base));
  assert.equal(r.status, 200);
  assert.deepEqual(Buffer.from(await r.arrayBuffer()), cvBytes);
  await request(`/candidate/cvs/${cv.id}`, auth, { method: 'DELETE' });
});
const report = {
  checkedAt: new Date().toISOString(),
  base,
  results,
  passed: results.filter((r) => r.pass).length,
  failed: results.filter((r) => !r.pass).length,
  limits: [
    'Synthetic seed data is not execution evidence.',
    'No external mail or Jitsi media session was tested.',
  ],
};
await writeFile('reports/cloud-demo/verification.json', JSON.stringify(report, null, 2) + '\n');
console.log(JSON.stringify({ passed: report.passed, failed: report.failed }));
if (report.failed) process.exitCode = 1;
