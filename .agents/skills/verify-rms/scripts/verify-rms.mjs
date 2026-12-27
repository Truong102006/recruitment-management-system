#!/usr/bin/env node
import { spawn, spawnSync } from 'node:child_process';
import { randomBytes } from 'node:crypto';
import { closeSync, createWriteStream, existsSync, openSync, readFileSync } from 'node:fs';
import { cp, mkdir, readFile, readdir, rm, writeFile } from 'node:fs/promises';
import net from 'node:net';
import os from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const SCRIPT_DIR = path.dirname(fileURLToPath(import.meta.url));
const REPO_ROOT = process.env.RMS_VERIFY_REPO_ROOT
  ? path.resolve(process.env.RMS_VERIFY_REPO_ROOT)
  : path.resolve(SCRIPT_DIR, '../../../..');

const DEFAULTS = {
  webPort: 5173,
  apiPort: 3000,
  dbPort: 55432,
  mailpitHttpPort: 8025,
  mailpitSmtpPort: 1025,
  demoPassword: 'DemoPassword123!',
  project: 'desktop',
};

const DB_USER = 'rms';
const DB_PASSWORD = 'local_rms_password';
const DB_NAME = 'recruitment_demo';
const PG_IMAGE = 'postgres:17.6-alpine';
const MAILPIT_IMAGE = 'axllent/mailpit:v1.27.8';

const BOOLEAN_FLAGS = new Set(['worker', 'no-worker', 'no-mailpit', 'generate', 'headed', 'help']);

// Inherited shell variables that would otherwise leak a developer's local stack into the isolated one.
const STRIPPED_ENV_KEYS = new Set([
  'NODE_ENV',
  'API_PORT',
  'PORT',
  'DATABASE_URL',
  'DIRECT_URL',
  'TEST_DATABASE_URL',
  'WEB_ORIGIN',
  'SESSION_SECRET',
  'CSRF_SECRET',
  'AUTH_TOKEN_ENCRYPTION_KEY',
  'SMTP_HOST',
  'SMTP_PORT',
  'SMTP_FROM',
  'SMTP_USER',
  'SMTP_PASS',
  'SCANNER_HOST',
  'SCANNER_PORT',
  'S3_ENDPOINT',
  'S3_BUCKET',
  'S3_ACCESS_KEY',
  'S3_SECRET_KEY',
  'S3_REGION',
  'S3_PUBLIC_URL',
  'CV_STORAGE_DRIVER',
  'CV_LOCAL_STORAGE_DIR',
  'JITSI_DOMAIN',
  'JITSI_APP_ID',
  'JITSI_APP_SECRET',
  'VITE_API_BASE_URL',
  'VITE_API_PROXY_TARGET',
  'VITE_ENABLE_DEMO_MOCKS',
  'E2E_BASE_URL',
  'E2E_API_URL',
  'SEED_DEMO_PASSWORD',
  'RMS_MODULE_C_DATABASE_URL',
]);

const RECIPES = {
  smoke: {
    kind: 'smoke',
    summary: 'Đăng nhập UI thật bằng candidate/recruiter/admin demo, chụp screenshot + ARIA snapshot.',
  },
  'auth-roles': {
    kind: 'playwright',
    spec: 'tests/e2e/auth-roles.spec.ts',
    summary: 'Ma trận vai trò: khách bị chặn, 7 vai trò đăng nhập/đăng xuất, sai mật khẩu, tài khoản khóa, đăng ký.',
  },
  'module-a': {
    kind: 'playwright',
    spec: 'tests/e2e/module-a.spec.ts',
    requireWebPort: 5173,
    requireMailpitPort: 8025,
    requireWorker: true,
    summary: 'Lab 3B Module A: đăng ký/đặt lại mật khẩu (đọc link trong Mailpit), tin tuyển dụng, công ty, admin, blog/MBTI.',
  },
  'module-b': {
    kind: 'playwright',
    spec: 'tests/e2e/module-b.spec.ts',
    summary: 'Lab 3B Module B: upload CV, ứng tuyển, thay CV, recruiter duyệt, rút hồ sơ, lưu tin.',
  },
  'module-c': {
    kind: 'playwright',
    spec: 'tests/e2e/module-c.spec.ts',
    summary: 'Lab 3B Module C: đề xuất/đồng ý/xác nhận lịch phỏng vấn, trùng lịch 409, thay thế, join grant Jitsi.',
  },
  'module-d': {
    kind: 'playwright',
    spec: 'tests/e2e/module-d.spec.ts',
    requiredEnv: [
      'RMS_D_APPLICATION_ID',
      'RMS_D_EARLY_NO_SHOW_ID',
      'RMS_D_INTERVIEW_ID',
      'RMS_D_NO_SHOW_ID',
      'RMS_D_UI_NOTIFICATION_ID',
    ],
    summary: 'Lab 3B Module D: điểm danh, phiếu đánh giá, công bố kết quả, thông báo, thống kê (cần fixture RMS_D_*).',
  },
  'auth-role-matrix': {
    kind: 'node-script',
    script: 'scripts/qa/auth-role-matrix.mjs',
    requireApiPort: 3000,
    requireWebPort: 5173,
    artifacts: ['reports/auth-roles'],
    summary: 'Gọi HTTP từng endpoint theo 7 vai trò qua phiên thật, ghi reports/auth-roles/api-matrix.json.',
  },
  junit: {
    kind: 'mvn',
    mvnArgs: (state) => [
      '-f',
      'tests/junit/pom.xml',
      'test',
      '-Drms.api.enabled=true',
      `-Drms.api.baseUrl=http://127.0.0.1:${state.ports.api}/api`,
    ],
    surefireRoots: ['tests/junit/target'],
    summary: 'Lab 3A/3B JUnit 5: rule tests offline + Module A/B/C/D API tests gọi API thật của instance này.',
  },
  'backend-java': {
    kind: 'mvn',
    standalone: true,
    mvnArgs: () => ['-B', '-f', 'backend/pom.xml', 'verify'],
    surefireRoots: ['backend'],
    summary: 'Spring Boot port: mvn -B -f backend/pom.xml verify (Testcontainers cần Docker, Java 21).',
  },
};

function log(message) {
  console.log(`[verify-rms] ${message}`);
}

function fail(message) {
  throw new Error(message);
}

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

function validateRunId(runId) {
  if (!runId || !/^[A-Za-z0-9][A-Za-z0-9_.-]{0,63}$/.test(runId)) {
    fail('run_id is required and may only contain letters, digits, ".", "_" and "-" (max 64 chars).');
  }
}

function parseOptions(argv) {
  const positional = [];
  const flags = {};
  for (let i = 0; i < argv.length; i += 1) {
    const token = argv[i];
    if (!token.startsWith('--')) {
      positional.push(token);
      continue;
    }
    const key = token.slice(2);
    if (BOOLEAN_FLAGS.has(key)) {
      flags[key] = true;
    } else {
      const value = argv[i + 1];
      if (value === undefined || value.startsWith('--')) fail(`Missing value for --${key}`);
      flags[key] = value;
      i += 1;
    }
  }
  return { positional, flags };
}

function intFlag(value, fallback, name) {
  if (value === undefined) return fallback;
  const parsed = Number(value);
  if (!Number.isInteger(parsed) || parsed < 1 || parsed > 65535) fail(`--${name} must be a TCP port number`);
  return parsed;
}

function getPaths(runId) {
  const base = path.join(os.tmpdir(), `rms-verify-${runId}`);
  const runtime = path.join(base, 'runtime');
  const evidence = process.env.RMS_VERIFY_EVIDENCE_DIR
    ? path.resolve(process.env.RMS_VERIFY_EVIDENCE_DIR)
    : path.join(base, 'evidence');
  return { base, runtime, evidence, stateFile: path.join(runtime, 'state.json') };
}

function cleanEnv(extra = {}) {
  const env = {};
  for (const [key, value] of Object.entries(process.env)) {
    if (!STRIPPED_ENV_KEYS.has(key.toUpperCase())) env[key] = value;
  }
  for (const [key, value] of Object.entries(extra)) {
    if (value !== undefined && value !== null) env[key] = String(value);
  }
  return env;
}

function isAlive(pid) {
  if (!pid) return false;
  try {
    process.kill(pid, 0);
    return true;
  } catch {
    return false;
  }
}

function isPortFree(port) {
  return new Promise((resolve) => {
    const server = net.createServer();
    server.once('error', () => resolve(false));
    server.once('listening', () => server.close(() => resolve(true)));
    server.listen(port, '127.0.0.1');
  });
}

function canConnect(port, timeout = 1000) {
  return new Promise((resolve) => {
    const socket = net.connect({ port, host: '127.0.0.1' });
    const done = (ok) => {
      socket.destroy();
      resolve(ok);
    };
    socket.setTimeout(timeout);
    socket.once('connect', () => done(true));
    socket.once('timeout', () => done(false));
    socket.once('error', () => done(false));
  });
}

async function httpStatus(url, options = {}) {
  try {
    const res = await fetch(url, {
      ...options,
      signal: AbortSignal.timeout(options.timeout ?? 5000),
    });
    await res.arrayBuffer().catch(() => {});
    return res.status;
  } catch {
    return 0;
  }
}

function runCommandSync(command, args, { cwd = REPO_ROOT, env = process.env, shell = false } = {}) {
  const result = spawnSync(command, args, {
    cwd,
    env,
    shell,
    encoding: 'utf8',
    stdio: ['ignore', 'pipe', 'pipe'],
  });
  return {
    code: result.status ?? 1,
    stdout: result.stdout ?? '',
    stderr: result.stderr ?? '',
    error: result.error,
  };
}

function runStreaming(command, args, { cwd = REPO_ROOT, env = process.env, logFile, shell = false } = {}) {
  return new Promise((resolve) => {
    const started = Date.now();
    const sink = logFile ? createWriteStream(logFile, { flags: 'a' }) : null;
    const child = spawn(command, args, { cwd, env, shell, stdio: ['ignore', 'pipe', 'pipe'] });
    let buffer = '';
    const handle = (stream, out) => {
      stream.on('data', (chunk) => {
        out.write(chunk);
        sink?.write(chunk);
        buffer += chunk.toString();
      });
    };
    handle(child.stdout, process.stdout);
    handle(child.stderr, process.stderr);
    child.on('error', (err) => {
      buffer += `\n[spawn error] ${err.message}\n`;
    });
    child.on('close', (code, signal) => {
      sink?.end();
      resolve({ code: code ?? (signal ? 1 : 0), durationMs: Date.now() - started, output: buffer });
    });
  });
}

const childExitInfo = new Map();

async function spawnDetached(command, args, { cwd = REPO_ROOT, env, logFile }) {
  const fd = openSync(logFile, 'a');
  const child = spawn(command, args, {
    cwd,
    env,
    detached: true,
    stdio: ['ignore', fd, fd],
    windowsHide: true,
  });
  closeSync(fd);
  if (child.pid) {
    child.on('exit', (code, signal) => childExitInfo.set(child.pid, { code, signal }));
  }
  await new Promise((resolve, reject) => {
    child.once('error', reject);
    setTimeout(resolve, 300);
  });
  if (!child.pid) fail(`Failed to start: ${command} ${args.join(' ')}`);
  child.unref();
  return child.pid;
}

function exitDetail(pid) {
  const info = childExitInfo.get(pid);
  return info ? ` (exit code ${info.code}, signal ${info.signal})` : '';
}

async function terminate(pid) {
  if (!isAlive(pid)) return;
  if (process.platform === 'win32') {
    spawnSync('taskkill', ['/PID', String(pid), '/T', '/F'], { stdio: 'ignore' });
    return;
  }
  const send = (signal) => {
    try {
      process.kill(-pid, signal);
    } catch {
      try {
        process.kill(pid, signal);
      } catch {
        /* already gone */
      }
    }
  };
  send('SIGTERM');
  for (let i = 0; i < 25; i += 1) {
    if (!isAlive(pid)) return;
    await sleep(200);
  }
  send('SIGKILL');
  await sleep(200);
}

function containerRunning(name) {
  if (!name) return false;
  const result = runCommandSync('docker', ['inspect', '-f', '{{.State.Running}}', name]);
  return result.code === 0 && result.stdout.trim() === 'true';
}

function firstExisting(candidates) {
  for (const candidate of candidates) {
    if (existsSync(candidate)) return candidate;
  }
  return null;
}

function resolveCliPaths() {
  return {
    tsc: firstExisting([
      path.join(REPO_ROOT, 'node_modules/typescript/bin/tsc'),
      path.join(REPO_ROOT, 'node_modules/typescript/lib/tsc.js'),
    ]),
    vite: firstExisting([
      path.join(REPO_ROOT, 'node_modules/vite/bin/vite.js'),
      path.join(REPO_ROOT, 'apps/web/node_modules/vite/bin/vite.js'),
    ]),
    prisma: firstExisting([path.join(REPO_ROOT, 'node_modules/prisma/build/index.js')]),
    playwright: firstExisting([path.join(REPO_ROOT, 'node_modules/@playwright/test/cli.js')]),
  };
}

function isPrismaClientGenerated() {
  const entry = path.join(REPO_ROOT, 'node_modules/.prisma/client/index.js');
  if (!existsSync(entry)) return false;
  try {
    return !readFileSync(entry, 'utf8').includes('did not initialize yet');
  } catch {
    return false;
  }
}

async function readState(paths) {
  if (!existsSync(paths.stateFile)) return null;
  try {
    return JSON.parse(await readFile(paths.stateFile, 'utf8'));
  } catch {
    return null;
  }
}

async function tailLog(file, lines = 30) {
  if (!file) return '(no log file)';
  try {
    const text = await readFile(file, 'utf8');
    const kept = text.split(/\r?\n/).slice(-lines).join('\n');
    return kept || '(empty log)';
  } catch {
    return '(log not found)';
  }
}

async function rollback({ pids = [], containers = [] }, paths) {
  for (const pid of [...pids].reverse()) {
    if (pid && isAlive(pid)) await terminate(pid);
  }
  for (const container of containers) {
    if (container && (container.startsWith('rms-verify-pg-') || container.startsWith('rms-verify-mailpit-'))) {
      runCommandSync('docker', ['rm', '-f', container]);
    }
  }
  await rm(paths.runtime, { recursive: true, force: true });
}

async function launch(runId, flags) {
  const paths = getPaths(runId);
  const webPort = intFlag(flags['web-port'], DEFAULTS.webPort, 'web-port');
  const apiPort = intFlag(flags['api-port'], DEFAULTS.apiPort, 'api-port');
  const dbPort = intFlag(flags['db-port'], DEFAULTS.dbPort, 'db-port');
  const mailpitHttpPort = intFlag(flags['mailpit-http-port'], DEFAULTS.mailpitHttpPort, 'mailpit-http-port');
  const mailpitSmtpPort = intFlag(flags['mailpit-smtp-port'], DEFAULTS.mailpitSmtpPort, 'mailpit-smtp-port');
  const mailpitEnabled = !flags['no-mailpit'];
  const demoPassword = String(flags['demo-password'] ?? process.env.SEED_DEMO_PASSWORD ?? DEFAULTS.demoPassword);
  const passwordBytes = Buffer.byteLength(demoPassword, 'utf8');
  if (passwordBytes < 10 || passwordBytes > 72) {
    fail('Demo password must be 10-72 UTF-8 bytes (matches scripts/database/seed-role-demo.mjs guard).');
  }
  const usedPorts = [webPort, apiPort, dbPort];
  if (mailpitEnabled) usedPorts.push(mailpitHttpPort, mailpitSmtpPort);
  if (new Set(usedPorts).size !== usedPorts.length) fail('web, api, db and mailpit ports must be distinct.');
  const startWorker = !flags['no-worker'];

  if (!existsSync(path.join(REPO_ROOT, 'package.json')) || !existsSync(path.join(REPO_ROOT, 'apps/api/src/main.ts'))) {
    fail(`Cannot find the RMS repository root at ${REPO_ROOT}. Set RMS_VERIFY_REPO_ROOT or keep the skill inside the repo.`);
  }
  log(`repo root: ${REPO_ROOT}`);

  const nodeMajor = Number(process.versions.node.split('.')[0]);
  if (nodeMajor !== 24) log(`warning: repo engines require Node 24.15.x, current is ${process.version}.`);

  await mkdir(paths.runtime, { recursive: true });
  await mkdir(paths.evidence, { recursive: true });

  const existing = await readState(paths);
  if (existing) {
    const anyAlive = ['api', 'web', 'worker'].some((role) => isAlive(existing.pids?.[role]));
    if (anyAlive || containerRunning(existing.container)) {
      fail(`Run "${runId}" is already live (state: ${paths.stateFile}). Run cleanup "${runId}" first.`);
    }
    await rm(paths.stateFile, { force: true });
  }

  if (!existsSync(path.join(REPO_ROOT, 'node_modules'))) {
    fail('node_modules is missing. Run "npm ci" at the repo root before launching the verify stack.');
  }
  const cli = resolveCliPaths();
  if (!cli.tsc) fail('TypeScript compiler not found under node_modules. Run "npm ci" at the repo root.');
  if (!cli.vite) fail('vite CLI not found under node_modules. Run "npm ci" at the repo root.');
  if (!cli.prisma) fail('prisma CLI not found under node_modules. Run "npm ci" at the repo root.');

  const docker = runCommandSync('docker', ['version', '--format', '{{.Server.Version}}']);
  if (docker.code !== 0) {
    fail(`Docker engine is not reachable (needed for the disposable PostgreSQL container).\n${docker.stderr.trim()}`);
  }

  const portChecks = [
    ['web', webPort],
    ['api', apiPort],
    ['db', dbPort],
  ];
  if (mailpitEnabled) {
    portChecks.push(['mailpit-http', mailpitHttpPort], ['mailpit-smtp', mailpitSmtpPort]);
  }
  for (const [label, port] of portChecks) {
    if (!(await isPortFree(port))) {
      fail(
        `Port ${port} (${label}) is already in use on 127.0.0.1. Stop the process using it or pass --web-port/--api-port/--db-port.`,
      );
    }
  }

  const prismaClientReady = isPrismaClientGenerated();
  if (!prismaClientReady || flags.generate) {
    log('generating Prisma client...');
    const gen = runCommandSync(process.execPath, [cli.prisma, 'generate'], {
      cwd: REPO_ROOT,
      env: cleanEnv({ DATABASE_URL: `postgresql://${DB_USER}:${DB_PASSWORD}@127.0.0.1:${dbPort}/${DB_NAME}?schema=public` }),
    });
    if (gen.code !== 0) fail(`prisma generate failed:\n${gen.stdout}\n${gen.stderr}`);
  }

  const containerName = `rms-verify-pg-${runId}`;
  const mailpitContainerName = `rms-verify-mailpit-${runId}`;
  const dbUrl = `postgresql://${DB_USER}:${DB_PASSWORD}@127.0.0.1:${dbPort}/${DB_NAME}?schema=public`;
  const state = {
    runId,
    repoRoot: REPO_ROOT,
    startedAt: new Date().toISOString(),
    ports: { web: webPort, api: apiPort, db: dbPort },
    container: containerName,
    mailpit: mailpitEnabled
      ? {
          container: mailpitContainerName,
          httpPort: mailpitHttpPort,
          smtpPort: mailpitSmtpPort,
          httpUrl: `http://127.0.0.1:${mailpitHttpPort}`,
        }
      : null,
    dbUrl,
    demoPassword,
    pids: { api: null, web: null, worker: null },
    logs: {
      api: path.join(paths.runtime, 'api.log'),
      web: path.join(paths.runtime, 'web.log'),
      worker: null,
    },
  };

  try {
    runCommandSync('docker', ['rm', '-f', containerName]);
    log(`starting disposable Postgres ${PG_IMAGE} as ${containerName} on 127.0.0.1:${dbPort}...`);
    const run = runCommandSync('docker', [
      'run',
      '-d',
      '--name',
      containerName,
      '--label',
      `rms.verification=${runId}`,
      '-e',
      `POSTGRES_USER=${DB_USER}`,
      '-e',
      `POSTGRES_PASSWORD=${DB_PASSWORD}`,
      '-e',
      `POSTGRES_DB=${DB_NAME}`,
      '-p',
      `127.0.0.1:${dbPort}:5432`,
      '--tmpfs',
      '/var/lib/postgresql/data',
      PG_IMAGE,
    ]);
    if (run.code !== 0) {
      fail(`docker run failed (first run may need to pull ${PG_IMAGE}):\n${run.stderr.trim()}`);
    }

    let dbReady = false;
    for (let attempt = 0; attempt < 80; attempt += 1) {
      const exec = runCommandSync('docker', [
        'exec',
        containerName,
        'pg_isready',
        '-h',
        '127.0.0.1',
        '-p',
        '5432',
        '-U',
        DB_USER,
        '-d',
        DB_NAME,
      ]);
      if (exec.code === 0) {
        dbReady = true;
        break;
      }
      if (!containerRunning(containerName)) {
        const logs = runCommandSync('docker', ['logs', containerName]);
        fail(`Postgres container exited during startup:\n${logs.stderr}\n${logs.stdout}`);
      }
      await sleep(500);
    }
    if (!dbReady) fail('Postgres container did not become ready on TCP 127.0.0.1:5432 inside the container.');
    log('Postgres is ready.');

    if (mailpitEnabled) {
      runCommandSync('docker', ['rm', '-f', mailpitContainerName]);
      log(
        `starting disposable Mailpit ${MAILPIT_IMAGE} as ${mailpitContainerName} (http 127.0.0.1:${mailpitHttpPort}, smtp 127.0.0.1:${mailpitSmtpPort})...`,
      );
      const mailpitRun = runCommandSync('docker', [
        'run',
        '-d',
        '--name',
        mailpitContainerName,
        '--label',
        `rms.verification=${runId}`,
        '-p',
        `127.0.0.1:${mailpitHttpPort}:8025`,
        '-p',
        `127.0.0.1:${mailpitSmtpPort}:1025`,
        MAILPIT_IMAGE,
      ]);
      if (mailpitRun.code !== 0) {
        fail(`docker run Mailpit failed (first run may need to pull ${MAILPIT_IMAGE}):\n${mailpitRun.stderr.trim()}`);
      }
      let mailpitReady = false;
      for (let attempt = 0; attempt < 60; attempt += 1) {
        if (!containerRunning(mailpitContainerName)) {
          const logs = runCommandSync('docker', ['logs', mailpitContainerName]);
          fail(`Mailpit container exited during startup:\n${logs.stderr}\n${logs.stdout}`);
        }
        if ((await httpStatus(`http://127.0.0.1:${mailpitHttpPort}/api/v1/messages`)) === 200) {
          mailpitReady = true;
          break;
        }
        await sleep(300);
      }
      if (!mailpitReady) fail('Mailpit did not answer GET /api/v1/messages with HTTP 200.');
      log('Mailpit is ready.');
    }

    log('applying Prisma migrations to the disposable database...');
    const migrate = runCommandSync(process.execPath, [cli.prisma, 'migrate', 'deploy'], {
      cwd: REPO_ROOT,
      env: cleanEnv({ NODE_ENV: 'development', DATABASE_URL: dbUrl }),
    });
    if (migrate.code !== 0) fail(`prisma migrate deploy failed:\n${migrate.stdout}\n${migrate.stderr}`);

    log('seeding the 7 demo role accounts...');
    const seed = runCommandSync(process.execPath, ['scripts/database/seed-role-demo.mjs'], {
      cwd: REPO_ROOT,
      env: cleanEnv({ NODE_ENV: 'development', DATABASE_URL: dbUrl, SEED_DEMO_PASSWORD: demoPassword }),
    });
    if (seed.code !== 0) fail(`seed-role-demo failed:\n${seed.stdout}\n${seed.stderr}`);

    const apiEnv = cleanEnv({
      NODE_ENV: 'development',
      API_PORT: apiPort,
      PORT: apiPort,
      DATABASE_URL: dbUrl,
      WEB_ORIGIN: `http://127.0.0.1:${webPort}`,
      SESSION_SECRET: randomBytes(32).toString('hex'),
      CSRF_SECRET: randomBytes(32).toString('hex'),
      AUTH_TOKEN_ENCRYPTION_KEY: randomBytes(32).toString('hex'),
      SMTP_HOST: '127.0.0.1',
      SMTP_PORT: mailpitEnabled ? String(mailpitSmtpPort) : '1',
      SMTP_FROM: 'verify@rms.test',
      SCANNER_HOST: '127.0.0.1',
      SCANNER_PORT: '1',
      CV_STORAGE_DRIVER: 'local',
      CV_LOCAL_STORAGE_DIR: path.join(paths.runtime, 'cv'),
      JITSI_DOMAIN: '',
      JITSI_APP_ID: '',
      JITSI_APP_SECRET: '',
    });

    // tsx/esbuild does not emit design:paramtypes, so Nest DI needs the tsc build (same path CI uses).
    log('compiling API with tsc...');
    const apiBuild = runCommandSync(process.execPath, [cli.tsc, '-p', 'apps/api/tsconfig.build.json'], {
      cwd: REPO_ROOT,
      env: cleanEnv(),
    });
    if (apiBuild.code !== 0) {
      const output = `${apiBuild.stdout}\n${apiBuild.stderr}`.trim().split(/\r?\n/).slice(-40).join('\n');
      fail(`API build (tsc -p apps/api/tsconfig.build.json) failed:\n${output}`);
    }
    const apiEntry = path.join(REPO_ROOT, 'dist/api/apps/api/src/main.js');
    if (!existsSync(apiEntry)) fail(`API build did not produce ${apiEntry}.`);

    if (startWorker) {
      log('compiling worker with tsc...');
      const workerBuild = runCommandSync(process.execPath, [cli.tsc, '-p', 'apps/worker/tsconfig.build.json'], {
        cwd: REPO_ROOT,
        env: cleanEnv(),
      });
      if (workerBuild.code !== 0) {
        const output = `${workerBuild.stdout}\n${workerBuild.stderr}`.trim().split(/\r?\n/).slice(-40).join('\n');
        fail(`Worker build (tsc -p apps/worker/tsconfig.build.json) failed:\n${output}`);
      }
    }

    log(`starting NestJS API on http://127.0.0.1:${apiPort} (log: ${state.logs.api})...`);
    state.pids.api = await spawnDetached(process.execPath, [apiEntry], {
      cwd: REPO_ROOT,
      env: apiEnv,
      logFile: state.logs.api,
    });

    let apiReady = false;
    let lastLoginStatus = 0;
    for (let attempt = 0; attempt < 90; attempt += 1) {
      if (!isAlive(state.pids.api)) {
        fail(`API process exited during startup${exitDetail(state.pids.api)}. Log tail:\n${await tailLog(state.logs.api)}`);
      }
      lastLoginStatus = await httpStatus(`http://127.0.0.1:${apiPort}/api/auth/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', Origin: `http://127.0.0.1:${webPort}` },
        body: JSON.stringify({ email: 'recruiter.demo@example.test', password: demoPassword }),
      });
      if (lastLoginStatus === 200) {
        apiReady = true;
        break;
      }
      await sleep(700);
    }
    if (!apiReady) {
      fail(
        `API did not answer a demo login with HTTP 200 (last status: ${lastLoginStatus}). Log tail:\n${await tailLog(state.logs.api)}`,
      );
    }
    log('API is ready (demo login HTTP 200).');

    const webEnv = cleanEnv({
      NODE_ENV: 'development',
      // Vite treats stdin EOF as a parent shutdown signal unless CI=true; the detached dev server has no stdin.
      CI: 'true',
      VITE_ENABLE_DEMO_MOCKS: 'false',
      VITE_API_BASE_URL: '',
      VITE_API_PROXY_TARGET: `http://127.0.0.1:${apiPort}`,
    });
    log(`starting Vite web on http://127.0.0.1:${webPort} (log: ${state.logs.web})...`);
    state.pids.web = await spawnDetached(
      process.execPath,
      [cli.vite, '--host', '127.0.0.1', '--port', String(webPort), '--strictPort'],
      { cwd: path.join(REPO_ROOT, 'apps/web'), env: webEnv, logFile: state.logs.web },
    );

    let webReady = false;
    for (let attempt = 0; attempt < 80; attempt += 1) {
      if (!isAlive(state.pids.web)) {
        fail(`Web process exited during startup${exitDetail(state.pids.web)}. Log tail:\n${await tailLog(state.logs.web)}`);
      }
      if ((await httpStatus(`http://127.0.0.1:${webPort}/`)) === 200) {
        webReady = true;
        break;
      }
      await sleep(500);
    }
    if (!webReady) fail(`Vite did not serve HTTP 200. Log tail:\n${await tailLog(state.logs.web)}`);
    log('Web is ready.');

    if (startWorker) {
      state.logs.worker = path.join(paths.runtime, 'worker.log');
      log(`starting worker (polls outbox/email/expiry; log: ${state.logs.worker})...`);
      state.pids.worker = await spawnDetached(
        process.execPath,
        [path.join(REPO_ROOT, 'dist/worker/apps/worker/src/main.js')],
        { cwd: REPO_ROOT, env: apiEnv, logFile: state.logs.worker },
      );
      await sleep(1500);
      if (!isAlive(state.pids.worker)) {
        fail(`Worker exited during startup${exitDetail(state.pids.worker)}. Log tail:\n${await tailLog(state.logs.worker)}`);
      }
    }

    await writeFile(paths.stateFile, `${JSON.stringify(state, null, 2)}\n`);
    log(
      `stack ready: web http://127.0.0.1:${webPort} | api http://127.0.0.1:${apiPort}/api | db 127.0.0.1:${dbPort}/${DB_NAME}` +
        (mailpitEnabled ? ` | mailpit http://127.0.0.1:${mailpitHttpPort} (smtp ${mailpitSmtpPort})` : ''),
    );
    log(`state file: ${paths.stateFile}`);
    log(`evidence dir: ${paths.evidence}`);
    log(`next: doctor ${runId}  ->  drive ${runId} smoke  ->  cleanup ${runId}`);
  } catch (error) {
    await rollback(
      {
        pids: [state.pids.worker, state.pids.web, state.pids.api],
        containers: [containerName, mailpitContainerName],
      },
      paths,
    );
    throw error;
  }
}

async function doctor(runId) {
  const paths = getPaths(runId);
  const state = await readState(paths);
  if (!state) {
    console.log(
      JSON.stringify(
        { run_id: runId, ok: false, status: 'not_running', message: `No state file at ${paths.stateFile}` },
        null,
        2,
      ),
    );
    process.exitCode = 1;
    return;
  }

  const apiAlive = isAlive(state.pids?.api);
  const webAlive = isAlive(state.pids?.web);
  const workerAlive = state.pids?.worker ? isAlive(state.pids.worker) : null;
  const container = containerRunning(state.container);
  const dbPortOpen = await canConnect(state.ports.db);
  const sessionStatus = await httpStatus(`http://127.0.0.1:${state.ports.api}/api/auth/session`);
  const loginStatus = await httpStatus(`http://127.0.0.1:${state.ports.api}/api/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Origin: `http://127.0.0.1:${state.ports.web}` },
    body: JSON.stringify({ email: 'recruiter.demo@example.test', password: state.demoPassword }),
  });
  const webStatus = await httpStatus(`http://127.0.0.1:${state.ports.web}/`);
  const mailpit = state.mailpit ?? null;
  const mailpitContainer = mailpit ? containerRunning(mailpit.container) : null;
  const mailpitHttpStatus = mailpit ? await httpStatus(`${mailpit.httpUrl}/api/v1/messages`) : null;

  const ok =
    apiAlive &&
    webAlive &&
    container &&
    dbPortOpen &&
    sessionStatus === 401 &&
    loginStatus === 200 &&
    webStatus === 200 &&
    (workerAlive === null || workerAlive === true) &&
    (mailpit === null || (mailpitContainer === true && mailpitHttpStatus === 200));

  const report = {
    run_id: runId,
    ok,
    web_port: state.ports.web,
    api_port: state.ports.api,
    db_port: state.ports.db,
    api_pid: state.pids?.api ?? null,
    api_pid_alive: apiAlive,
    web_pid: state.pids?.web ?? null,
    web_pid_alive: webAlive,
    worker_pid_alive: workerAlive,
    container_running: container,
    mailpit_container_running: mailpitContainer,
    mailpit_http_port: mailpit?.httpPort ?? null,
    mailpit_smtp_port: mailpit?.smtpPort ?? null,
    mailpit_http_status: mailpitHttpStatus,
    db_port_open: dbPortOpen,
    api_session_http_status: sessionStatus,
    api_demo_login_http_status: loginStatus,
    web_root_http_status: webStatus,
    logs: state.logs,
    evidence_dir: paths.evidence,
  };
  console.log(JSON.stringify(report, null, 2));
  if (!ok) process.exitCode = 1;
}

function printRecipes() {
  console.log('Available drive recipes:');
  for (const [name, recipe] of Object.entries(RECIPES)) {
    console.log(`  ${name.padEnd(18)} ${recipe.summary}`);
  }
  console.log('\nUsage: drive <run_id> <recipe> [--project desktop|tablet|mobile] [--grep <pattern>] [--headed]');
  console.log('       junit/backend-java also accept --tests <surefire pattern> (e.g. --tests "ModuleAApiTest,*RulesTest")');
}

function parseJunitSummary(xml) {
  if (!xml) return null;
  const read = (attrs, name) => {
    const match = attrs.match(new RegExp(`\\b${name}="(\\d+)"`));
    return match ? Number(match[1]) : 0;
  };
  const rootMatch = xml.match(/<testsuites\b([^>]*)>/);
  if (rootMatch && /\btests="/.test(rootMatch[1])) {
    return {
      tests: read(rootMatch[1], 'tests'),
      failures: read(rootMatch[1], 'failures'),
      errors: read(rootMatch[1], 'errors'),
      skipped: read(rootMatch[1], 'skipped'),
    };
  }
  const totals = { tests: 0, failures: 0, errors: 0, skipped: 0 };
  for (const match of xml.matchAll(/<testsuite\b([^>]*)>/g)) {
    totals.tests += read(match[1], 'tests');
    totals.failures += read(match[1], 'failures');
    totals.errors += read(match[1], 'errors');
    totals.skipped += read(match[1], 'skipped');
  }
  return totals;
}

async function copyDirIfExists(src, dest) {
  if (!existsSync(src)) return false;
  await cp(src, dest, { recursive: true, force: true });
  return true;
}

async function findSurefireDirs(rootDir, depth = 0, found = []) {
  if (depth > 6 || !existsSync(rootDir)) return found;
  let entries;
  try {
    entries = await readdir(rootDir, { withFileTypes: true });
  } catch {
    return found;
  }
  for (const entry of entries) {
    if (!entry.isDirectory()) continue;
    if (entry.name === 'node_modules' || entry.name === '.git' || entry.name === 'classes') continue;
    const full = path.join(rootDir, entry.name);
    if (entry.name === 'surefire-reports') {
      found.push(full);
      continue;
    }
    await findSurefireDirs(full, depth + 1, found);
  }
  return found;
}

async function collectSurefire(rootDirs, evidenceDir) {
  const totals = { tests: 0, failures: 0, errors: 0, skipped: 0, files: 0 };
  const destRoot = path.join(evidenceDir, 'surefire');
  for (const rootDir of rootDirs) {
    const absRoot = path.join(REPO_ROOT, rootDir);
    const dirs = await findSurefireDirs(absRoot);
    for (const dir of dirs) {
      const moduleLabel = path.relative(absRoot, path.dirname(dir)).replace(/[\\/]/g, '_') || 'root';
      const dest = path.join(destRoot, moduleLabel);
      await mkdir(dest, { recursive: true });
      for (const file of await readdir(dir)) {
        if (!file.endsWith('.xml') && !file.endsWith('.txt')) continue;
        await cp(path.join(dir, file), path.join(dest, file), { force: true });
        if (!file.endsWith('.xml')) continue;
        const summary = parseJunitSummary(await readFile(path.join(dir, file), 'utf8'));
        if (summary) {
          totals.tests += summary.tests;
          totals.failures += summary.failures;
          totals.errors += summary.errors;
          totals.skipped += summary.skipped;
          totals.files += 1;
        }
      }
    }
  }
  return totals;
}

async function driveSmoke(ctx) {
  const { state, evidenceDir } = ctx;
  const webUrl = `http://127.0.0.1:${state.ports.web}`;
  const accounts = ['candidate', 'recruiter', 'admin'];
  const transcript = [];
  const artifacts = ['transcript.txt'];
  const startedAt = new Date().toISOString();
  let browser = null;
  let failed = 0;

  try {
    let chromium;
    try {
      ({ chromium } = await import('@playwright/test'));
    } catch (error) {
      throw new Error(
        `Cannot import @playwright/test (${error.message}). Run "npm ci" at the repo root first.`,
      );
    }
    try {
      browser = await chromium.launch({ headless: !ctx.flags.headed });
    } catch (error) {
      throw new Error(
        `Cannot launch Chromium: ${error.message}\nIf browsers are not installed run: npx playwright install chromium`,
      );
    }

    for (const account of accounts) {
      const context = await browser.newContext({
        viewport: { width: 1366, height: 768 },
        baseURL: webUrl,
      });
      const page = await context.newPage();
      try {
        await page.goto('/login', { waitUntil: 'domcontentloaded' });
        await page.locator('#login-email').fill(`${account}.demo@example.test`);
        await page.locator('#login-password').fill(state.demoPassword);
        const loginResponse = page.waitForResponse(
          (r) => r.url().endsWith('/api/auth/login') && r.request().method() === 'POST',
          { timeout: 20000 },
        );
        await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
        const response = await loginResponse;
        if (response.status() !== 200) throw new Error(`POST /api/auth/login -> HTTP ${response.status()}`);
        await page.waitForURL((url) => !url.pathname.startsWith('/login'), { timeout: 20000 });
        await page.waitForLoadState('domcontentloaded');
        await page.waitForLoadState('networkidle', { timeout: 5000 }).catch(() => {});
        const shot = `login-${account}.png`;
        const ariaFile = `login-${account}.aria.txt`;
        await page.screenshot({ path: path.join(evidenceDir, shot), fullPage: true });
        await writeFile(path.join(evidenceDir, ariaFile), await page.locator('body').ariaSnapshot());
        artifacts.push(shot, ariaFile);
        transcript.push(`[PASS] ${account}: login 200 -> ${page.url()} (${shot}, ${ariaFile})`);
      } catch (error) {
        failed += 1;
        transcript.push(`[FAIL] ${account}: ${error.message.split('\n')[0]}`);
        try {
          const shot = `login-${account}-failure.png`;
          await page.screenshot({ path: path.join(evidenceDir, shot), fullPage: true });
          artifacts.push(shot);
        } catch {
          /* page may be gone */
        }
      } finally {
        await context.close();
      }
    }
  } finally {
    if (browser) await browser.close();
  }

  transcript.unshift(`smoke run at ${startedAt} against ${webUrl}`);
  await writeFile(path.join(evidenceDir, 'transcript.txt'), `${transcript.join('\n')}\n`);
  console.log(transcript.join('\n'));
  return {
    exitCode: failed === 0 ? 0 : 1,
    command: 'builtin:smoke (Playwright Chromium, 1366x768, UI login + screenshot + aria snapshot)',
    artifacts,
    junit: null,
  };
}

async function drivePlaywright(ctx, spec) {
  const { state, evidenceDir, flags } = ctx;
  const cli = resolveCliPaths().playwright;
  if (!cli) fail('@playwright/test CLI not found. Run "npm ci" at the repo root.');
  const env = cleanEnv({
    E2E_BASE_URL: `http://127.0.0.1:${state.ports.web}`,
    E2E_API_URL: `http://127.0.0.1:${state.ports.api}/api`,
    DATABASE_URL: state.dbUrl,
    RMS_MODULE_C_DATABASE_URL: state.dbUrl,
    SEED_DEMO_PASSWORD: state.demoPassword,
    VITE_ENABLE_DEMO_MOCKS: 'false',
  });
  const args = [cli, 'test', spec.spec, '--project', flags.project ?? DEFAULTS.project];
  if (flags.grep) args.push('--grep', flags.grep);
  if (flags.headed) args.push('--headed');
  log(`running: node node_modules/@playwright/test/cli.js ${args.slice(1).join(' ')}`);
  const run = await runStreaming(process.execPath, args, {
    cwd: REPO_ROOT,
    env,
    logFile: path.join(evidenceDir, 'run.log'),
  });

  const artifacts = ['run.log'];
  let junit = null;
  const junitSrc = path.join(REPO_ROOT, 'reports/e2e/junit.xml');
  if (existsSync(junitSrc)) {
    await cp(junitSrc, path.join(evidenceDir, 'junit.xml'), { force: true });
    artifacts.push('junit.xml');
    junit = parseJunitSummary(await readFile(junitSrc, 'utf8'));
  }
  if (await copyDirIfExists(path.join(REPO_ROOT, 'reports/e2e/html'), path.join(evidenceDir, 'html'))) {
    artifacts.push('html');
  }
  if (await copyDirIfExists(path.join(REPO_ROOT, 'reports/e2e/artifacts'), path.join(evidenceDir, 'artifacts'))) {
    artifacts.push('artifacts');
  }
  return {
    exitCode: run.code,
    command: `node node_modules/@playwright/test/cli.js ${args.slice(1).join(' ')}`,
    artifacts,
    junit,
  };
}

async function driveNodeScript(ctx, spec) {
  const { state, evidenceDir } = ctx;
  const env = cleanEnv({ DATABASE_URL: state.dbUrl, SEED_DEMO_PASSWORD: state.demoPassword });
  log(`running: node ${spec.script}`);
  const run = await runStreaming(process.execPath, [spec.script], {
    cwd: REPO_ROOT,
    env,
    logFile: path.join(evidenceDir, 'run.log'),
  });
  const artifacts = ['run.log'];
  for (const rel of spec.artifacts ?? []) {
    const name = rel.replace(/[\\/]/g, '-');
    if (await copyDirIfExists(path.join(REPO_ROOT, rel), path.join(evidenceDir, name))) artifacts.push(name);
  }
  return { exitCode: run.code, command: `node ${spec.script}`, artifacts, junit: null };
}

async function driveMaven(ctx, spec) {
  const { state, evidenceDir } = ctx;
  const shell = process.platform === 'win32';
  const probe = runCommandSync('mvn', ['-v'], { shell });
  if (probe.code !== 0) {
    fail('Maven (mvn) was not found on PATH. Install Maven 3.9+ or run the lab command manually.');
  }
  const args = [...spec.mvnArgs(state)];
  if (ctx.flags.tests) args.push(`-Dtest=${ctx.flags.tests}`);
  const env = cleanEnv({
    SEED_DEMO_PASSWORD: state.demoPassword,
    DATABASE_URL: state.dbUrl,
    RMS_MODULE_C_DATABASE_URL: state.dbUrl,
  });
  log(`running: mvn ${args.join(' ')}`);
  const run = await runStreaming('mvn', args, {
    cwd: REPO_ROOT,
    env,
    shell,
    logFile: path.join(evidenceDir, 'run.log'),
  });
  const artifacts = ['run.log'];
  const surefire = await collectSurefire(spec.surefireRoots, evidenceDir);
  if (surefire.files > 0) artifacts.push('surefire');
  const junit = surefire.files > 0 ? { ...surefire } : null;
  return { exitCode: run.code, command: `mvn ${args.join(' ')}`, artifacts, junit };
}

async function drive(runId, recipeName, flags) {
  if (!recipeName) {
    printRecipes();
    return;
  }
  const recipe = RECIPES[recipeName];
  if (!recipe) fail(`Unknown recipe "${recipeName}". Run "drive ${runId} list" to see available recipes.`);
  const paths = getPaths(runId);
  const state = await readState(paths);
  if (!state) fail(`No run state at ${paths.stateFile}. Launch first: launch ${runId}`);

  if (!recipe.standalone) {
    if (!isAlive(state.pids?.api)) {
      fail(`API process is not alive. Run doctor ${runId} and inspect ${state.logs?.api}.`);
    }
    if (!isAlive(state.pids?.web)) {
      fail(`Web process is not alive. Run doctor ${runId} and inspect ${state.logs?.web}.`);
    }
  }
  if (recipe.requireWebPort && state.ports.web !== recipe.requireWebPort) {
    fail(
      `${recipeName} hardcodes http://127.0.0.1:${recipe.requireWebPort} for the web origin (run has web port ${state.ports.web}). Relaunch with --web-port ${recipe.requireWebPort}.`,
    );
  }
  if (recipe.requireApiPort && state.ports.api !== recipe.requireApiPort) {
    fail(
      `${recipeName} hardcodes http://127.0.0.1:${recipe.requireApiPort}/api (run has api port ${state.ports.api}). Relaunch with --api-port ${recipe.requireApiPort}.`,
    );
  }
  if (recipe.requireMailpitPort) {
    if (!state.mailpit) {
      fail(`${recipeName} needs the Mailpit stand-in. Relaunch without --no-mailpit.`);
    }
    if (state.mailpit.httpPort !== recipe.requireMailpitPort) {
      fail(
        `${recipeName} hardcodes http://127.0.0.1:${recipe.requireMailpitPort}/api/v1 for Mailpit (run has mailpit http port ${state.mailpit.httpPort}). Relaunch with --mailpit-http-port ${recipe.requireMailpitPort}.`,
      );
    }
  }
  if (recipe.requireWorker && !isAlive(state.pids?.worker)) {
    fail(`${recipeName} needs the worker running (it delivers auth emails from the outbox). Relaunch without --no-worker.`);
  }
  for (const key of recipe.requiredEnv ?? []) {
    if (!process.env[key]) {
      fail(
        `${recipeName} needs fixture env ${key}. See .agents/skills/verify-rms/features/${recipeName}.md and pass the fixtures from the shell that runs drive.`,
      );
    }
  }

  const evidenceDir = path.join(paths.evidence, recipeName);
  await mkdir(evidenceDir, { recursive: true });
  const startedAt = new Date().toISOString();
  const started = Date.now();
  const ctx = { state, paths, evidenceDir, flags };

  let result;
  if (recipe.kind === 'smoke') result = await driveSmoke(ctx);
  else if (recipe.kind === 'playwright') result = await drivePlaywright(ctx, recipe);
  else if (recipe.kind === 'node-script') result = await driveNodeScript(ctx, recipe);
  else if (recipe.kind === 'mvn') result = await driveMaven(ctx, recipe);
  else fail(`Recipe ${recipeName} has an unsupported kind: ${recipe.kind}`);

  const summary = {
    recipe: recipeName,
    run_id: runId,
    startedAt,
    finishedAt: new Date().toISOString(),
    durationMs: Date.now() - started,
    exitCode: result.exitCode,
    command: result.command,
    artifacts: result.artifacts,
    junit: result.junit ?? null,
  };
  await writeFile(path.join(evidenceDir, 'summary.json'), `${JSON.stringify(summary, null, 2)}\n`);
  log(`evidence saved to ${evidenceDir}`);
  console.log(JSON.stringify(summary, null, 2));
  if (result.exitCode !== 0) process.exitCode = result.exitCode || 1;
}

async function cleanup(runId) {
  const paths = getPaths(runId);
  const state = await readState(paths);
  if (!state) {
    log(`no state file for run "${runId}" at ${paths.stateFile}; nothing to clean.`);
    if (existsSync(paths.evidence)) log(`evidence directory: ${paths.evidence}`);
    return;
  }
  for (const role of ['web', 'worker', 'api']) {
    const pid = state.pids?.[role];
    if (pid && isAlive(pid)) {
      log(`stopping ${role} (PID ${pid})...`);
      await terminate(pid);
    }
  }
  const containers = [state.container, state.mailpit?.container].filter(Boolean);
  for (const container of containers) {
    if (!container.startsWith('rms-verify-pg-') && !container.startsWith('rms-verify-mailpit-')) continue;
    log(`removing disposable container ${container}...`);
    const rmResult = runCommandSync('docker', ['rm', '-f', container]);
    if (rmResult.code !== 0 && !rmResult.stderr.includes('No such container')) {
      log(`warning: docker rm reported: ${rmResult.stderr.trim()}`);
    }
  }
  await rm(paths.runtime, { recursive: true, force: true });
  log(`cleanup finished for run "${runId}".`);
  if (existsSync(paths.evidence)) log(`evidence preserved at: ${paths.evidence}`);
}

function printUsage() {
  console.log(`verify-rms — isolated RMS verification stack (disposable Postgres + NestJS API + Vite web)

Usage (node scripts/verify-rms.mjs <command> ...):
  launch  <run_id> [--web-port 5173] [--api-port 3000] [--db-port 55432] [--mailpit-http-port 8025] [--mailpit-smtp-port 1025]
          [--no-mailpit] [--no-worker] [--generate] [--demo-password <pw>]
  doctor  <run_id>
  drive   <run_id> <recipe> [--project desktop|tablet|mobile] [--grep <pattern>] [--headed] [--tests <pattern>]
  drive   <run_id> list
  cleanup <run_id>

Defaults: web 5173, api 3000, db 55432, mailpit http 8025 / smtp 1025 (all 127.0.0.1), worker on, demo password "DemoPassword123!" (override with --demo-password or SEED_DEMO_PASSWORD).
State lives in <tmp>/rms-verify-<run_id>/runtime/state.json; evidence in <tmp>/rms-verify-<run_id>/evidence/ (override with RMS_VERIFY_EVIDENCE_DIR).`);
}

async function main() {
  const { positional, flags } = parseOptions(process.argv.slice(2));
  const [command, ...rest] = positional;
  if (!command || flags.help || command === 'help') {
    printUsage();
    return;
  }
  if (command === 'list') {
    printRecipes();
    return;
  }
  if (command === 'drive' && rest[1] === 'list') {
    printRecipes();
    return;
  }
  switch (command) {
    case 'launch':
      validateRunId(rest[0]);
      await launch(rest[0], flags);
      break;
    case 'doctor':
      validateRunId(rest[0]);
      await doctor(rest[0]);
      break;
    case 'drive':
      validateRunId(rest[0]);
      await drive(rest[0], rest[1], flags);
      break;
    case 'cleanup':
      validateRunId(rest[0]);
      await cleanup(rest[0]);
      break;
    default:
      printUsage();
      fail(`Unknown command "${command}".`);
  }
}

main().catch((error) => {
  console.error(`[verify-rms] ${error.message}`);
  process.exit(1);
});
