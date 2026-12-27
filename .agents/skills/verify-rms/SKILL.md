---
name: verify-rms
description: "Dựng, kiểm tra sức khỏe, điều khiển và thu bằng chứng cho một bản RMS cô lập (PostgreSQL 17 dùng xong bỏ + NestJS API + Vite web) bằng Playwright và JUnit. Dùng khi cần chứng minh luồng người dùng thật, tái hiện lỗi UI/API, hoặc chạy lại test của Module A/B/C/D trước khi ghi kết quả Labs."
---

# Verify RMS (Recruitment Management System)

Skill này là harness tự chứa để dựng một bản chạy thật của RMS trong môi trường tạm, kiểm tra nó còn sống,
lái nó như người dùng thật (browser Playwright hoặc HTTP/JUnit), và giữ lại bằng chứng sau khi dọn dẹp.
Nó không đụng tới DB dev `recruitment`/`recruitment_demo` ở cổng 5432, không dùng mock, không gọi dịch vụ ngoài.

## Surface and Stack

- **Web:** React 19 + Vite 7 (`apps/web`), dev server `--host 127.0.0.1`, proxy `/api` → API của harness.
  `VITE_ENABLE_DEMO_MOCKS=false` luôn được tiêm. Vite được spawn nền với `CI=true` để tiến trình không tự thoát
  khi stdin đóng (không có TTY).
- **API:** NestJS 11 (`apps/api`, biên dịch bằng `tsc -p apps/api/tsconfig.build.json` rồi chạy
  `node dist/api/apps/api/src/main.js`, cùng đường CI dùng, global prefix `/api`).
  Không có route `/health`; tín hiệu sẵn sàng là `GET /api/auth/session` → 401 và `POST /api/auth/login`
  bằng tài khoản demo → 200.
  *(Lưu ý: `tsx`/esbuild không emit `design:paramtypes` nên `tsx src/main.ts` làm Nest DI lỗi
  `UndefinedDependencyException`; harness vì vậy dùng bản build tsc.)*
- **DB:** container `postgres:17.6-alpine` dùng xong bỏ, tên `rms-verify-pg-<run_id>`, dữ liệu trên `--tmpfs`,
  DB `recruitment_demo`, chạy `prisma migrate deploy` + `scripts/database/seed-role-demo.mjs`.
- **Worker (mặc định bật, tắt bằng `--no-worker`):** `apps/worker` (`apps/worker/tsconfig.build.json` →
  `dist/worker/apps/worker/src/main.js`) chạy vòng poll outbox/email/hết hạn. Với email xác minh/đặt lại mật khẩu,
  worker giải mã envelope trong outbox event và gửi nội dung `Mã xác thực của bạn là: <token>` kèm
  `Liên kết thực hiện: <WEB_ORIGIN>/verify-email?token=...` (hoặc `/reset-password?token=...`), khớp hành vi
  worker Spring. `module-a` cần worker đang chạy.
- **Harness:** Node 24 chạy `scripts/verify-rms.mjs` (không cần cài thêm dependency), Playwright Chromium từ
  `@playwright/test`, Maven cho recipe JUnit.

### Thành phần thay thế (stand-in)

- **MinIO/S3:** không dùng; `CV_STORAGE_DRIVER=local`, `CV_LOCAL_STORAGE_DIR=<tmp>/rms-verify-<run_id>/runtime/cv`.
- **SMTP/Mailpit:** container `axllent/mailpit:v1.27.8` dùng xong bỏ `rms-verify-mailpit-<run_id>`,
  map `127.0.0.1:8025` (HTTP API/UI) và `127.0.0.1:1025` (SMTP); API/worker trỏ `SMTP_HOST=127.0.0.1`,
  `SMTP_PORT=1025`. Tắt bằng `--no-mailpit` (khi đó `SMTP_PORT=1`, không gửi mail ra ngoài).
- **Scanner:** `SCANNER_HOST=127.0.0.1`, `SCANNER_PORT=1`.
- **Jitsi:** `JITSI_DOMAIN/APP_ID/APP_SECRET` để trống.
- **Secrets:** `SESSION_SECRET`, `CSRF_SECRET`, `AUTH_TOKEN_ENCRYPTION_KEY` sinh ngẫu nhiên mỗi lần `launch`.
- **Tài khoản:** 7 tài khoản demo `<admin|owner|recruiter|interviewer|candidate|outsider|locked>.demo@example.test`,
  mật khẩu mặc định `DemoPassword123!` (đổi bằng `--demo-password` hoặc env `SEED_DEMO_PASSWORD`).

## Launch

```bash
# Một lần cài đặt (nếu chưa có)
npm ci
npx playwright install chromium

# Dựng stack cô lập: web 5173, api 3000, db 55432 (cổng mặc định khớp tài liệu repo)
RUN_ID="verify-$(date +%s)"
.agents/skills/verify-rms/scripts/launch.sh "$RUN_ID"

# Tuỳ chọn: cổng riêng; worker + Mailpit bật mặc định
.agents/skills/verify-rms/scripts/launch.sh "$RUN_ID" --web-port 5273 --api-port 3100 --db-port 55433 \
  --mailpit-http-port 8026 --mailpit-smtp-port 1026

# Tắt worker/Mailpit khi chỉ cần UI/API tối giản
.agents/skills/verify-rms/scripts/launch.sh "$RUN_ID" --no-mailpit --no-worker

# Windows (Git Bash / PowerShell): gọi trực tiếp file Node
node .agents/skills/verify-rms/scripts/verify-rms.mjs launch "$RUN_ID"
```

Các bước `launch` làm: kiểm tra repo root, Node 24, `npm ci` đã chạy, Docker engine, cổng trống →
chạy container Postgres tạm → chờ `pg_isready` qua TCP → chạy Mailpit tạm (trừ `--no-mailpit`) → chờ
`GET /api/v1/messages` = 200 → `prisma migrate deploy` → seed 7 vai trò demo → compile API (và worker) bằng `tsc`
→ spawn API (`node dist/api/apps/api/src/main.js`, nền, log `runtime/api.log`) → poll login demo tới 200 →
spawn Vite (nền, log `runtime/web.log`) → poll web 200 → spawn worker (trừ `--no-worker`, log `runtime/worker.log`) →
ghi `runtime/state.json` (run_id, cổng, tên container, PID, log, evidence dir).
Nếu một bước lỗi, `launch` rollback: kill PID đã spawn, `docker rm -f` container của chính run này (Postgres + Mailpit), xoá `runtime/`.
State nằm ở `<tmp>/rms-verify-<run_id>/runtime/state.json` (Windows: `%TEMP%`).

**Cổng mặc định 5173/3000/55432:** nếu máy đang chạy dev server riêng, `launch` sẽ báo cổng bận.
Hãy tắt dev server hoặc chọn cổng khác — nhưng lưu ý `module-a` và `auth-role-matrix` hardcode 5173 (và 3000 cho matrix).

## Doctor

Kiểm tra chỉ đọc (trừ một lần login demo để chứng minh DB seed đúng), in JSON và exit 0 chỉ khi mọi thứ khỏe:

```bash
.agents/skills/verify-rms/scripts/doctor.sh "$RUN_ID"
```

Schema đầu ra:

```json
{
  "run_id": "verify-1735000000",
  "ok": true,
  "web_port": 5173,
  "api_port": 3000,
  "db_port": 55432,
  "api_pid": 12345,
  "api_pid_alive": true,
  "web_pid_alive": true,
  "worker_pid_alive": true,
  "container_running": true,
  "db_port_open": true,
  "mailpit_container_running": true,
  "mailpit_http_port": 8025,
  "mailpit_smtp_port": 1025,
  "mailpit_http_status": 200,
  "api_session_http_status": 401,
  "api_demo_login_http_status": 200,
  "web_root_http_status": 200,
  "logs": { "api": ".../runtime/api.log", "web": ".../runtime/web.log", "worker": null },
  "evidence_dir": ".../rms-verify-<run_id>/evidence"
}
```

`api_session_http_status` phải là **401** (không có cookie → chưa đăng nhập), `api_demo_login_http_status` phải là **200**.
Khi run có Mailpit (`--no-mailpit` không dùng), `mailpit_container_running` phải `true`, `mailpit_http_status` phải **200**.
`worker_pid_alive` là `null` nếu run không bật worker (`--no-worker`). Nếu `ok: false`, đọc `logs.api` / `logs.web`
/ `logs.worker` trước khi drive.

## Drive

```bash
.agents/skills/verify-rms/scripts/drive.sh "$RUN_ID" list       # xem recipe
.agents/skills/verify-rms/scripts/drive.sh "$RUN_ID" smoke     # đăng nhập UI candidate/recruiter/admin + screenshot + ARIA
.agents/skills/verify-rms/scripts/drive.sh "$RUN_ID" auth-roles
.agents/skills/verify-rms/scripts/drive.sh "$RUN_ID" module-a  # cần web 5173 + worker + mailpit 8025
.agents/skills/verify-rms/scripts/drive.sh "$RUN_ID" module-b
.agents/skills/verify-rms/scripts/drive.sh "$RUN_ID" module-c
.agents/skills/verify-rms/scripts/drive.sh "$RUN_ID" module-d  # cần fixture RMS_D_* (xem seed-module-d.mjs)
.agents/skills/verify-rms/scripts/drive.sh "$RUN_ID" auth-role-matrix   # cần api 3000 + web 5173
.agents/skills/verify-rms/scripts/drive.sh "$RUN_ID" junit [--tests "*RulesTest,ModuleAApiTest"]
.agents/skills/verify-rms/scripts/drive.sh "$RUN_ID" backend-java       # standalone, cần Docker + Java 21
```

- Recipe Playwright chạy `node node_modules/@playwright/test/cli.js test tests/e2e/<spec> --project <desktop|tablet|mobile>`
  với `E2E_BASE_URL`, `E2E_API_URL`, `DATABASE_URL`/`RMS_MODULE_C_DATABASE_URL`, `SEED_DEMO_PASSWORD`,
  `VITE_ENABLE_DEMO_MOCKS=false` trỏ vào stack cô lập. Thêm `--grep "<pattern>"`, `--headed` khi cần.
- Recipe `junit` chạy `mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:<api_port>/api`
  (rule test offline + Module*A ApiTest gọi API thật). `ModuleCApiTest` cần hồ sơ SHORTLISTED (`RMS_MODULE_C_APPLICATION_ID`),
  `ModuleDApiTest` cần `RMS_D_*`; thiếu fixture thì các test đó **fail**, nên giới hạn bằng `--tests` hoặc chuẩn bị fixture trước.
- Fixture Module D + hồ sơ SHORTLISTED cho Module C được tạo bằng
  `node .agents/skills/verify-rms/scripts/seed-module-d.mjs --out <file>` (hoặc `--shell` để in `export KEY=value`)
  với `DATABASE_URL` trỏ vào DB cô lập của run. Script từ chối chạy ngoài loopback/`recruitment_demo`/production.
  Mỗi lần gọi tạo một bộ fixture **mới**, nên dùng bộ riêng cho `module-d` E2E và `junit`.
- Recipe `module-d` cần các biến `RMS_D_APPLICATION_ID`, `RMS_D_EARLY_NO_SHOW_ID`, `RMS_D_INTERVIEW_ID`,
  `RMS_D_NO_SHOW_ID`, `RMS_D_UI_NOTIFICATION_ID` trong shell chạy `drive`; bộ đầy đủ còn có `RMS_D_REJECTION_ID`,
  `RMS_D_NOTIFICATION_ID`, `RMS_D_COMPANY_ID`, `RMS_D_COHORT_JOB_ID`, `RMS_MODULE_C_APPLICATION_ID` (cho JUnit).
  Xem `features/module-d.md`.
- API giới hạn đăng nhập 5 lần/60 giây theo IP+email (bộ đếm trong bộ nhớ tiến trình API). Vì nhiều recipe dùng
  chung một API process, các helper đăng nhập của test (`tests/e2e/support/login.ts`, `RmsApiClient.loginWithRetry`)
  tự chờ theo thông báo `retry after` và thử lại khi gặp 429; hành vi sản phẩm không đổi.
- Chi tiết từng module, selector đăng nhập (`#login-email`, `#login-password`, nút `Đăng nhập`), hạn chế:
  `.agents/skills/verify-rms/features/README.md` và `features/module-{a,b,c,d}.md`.

## Evidence

Mọi artifact nằm trong `<tmp>/rms-verify-<run_id>/evidence/` (đổi bằng env `RMS_VERIFY_EVIDENCE_DIR`, dùng chung
với cleanup). Thư mục `evidence/` sống sót sau cleanup và là thứ duy nhất còn lại sau khi dọn.

- `smoke/`: `transcript.txt`, `login-<account>.png`, `login-<account>.aria.txt`, `summary.json`
- `module-*/`, `auth-roles/`: `run.log`, `junit.xml`, `html/` (báo cáo HTML Playwright), `artifacts/` (trace/screenshot khi fail), `summary.json`
- `auth-role-matrix/`: `run.log`, `reports-auth-roles/api-matrix.json`, `summary.json`
- `junit/`, `backend-java/`: `run.log`, `surefire/<module>/*.xml|*.txt`, `summary.json`

`summary.json` ghi `recipe`, `run_id`, thời điểm, `durationMs`, `exitCode`, lệnh đã chạy, danh sách artifact và tổng
`junit` (`tests`, `failures`, `errors`, `skipped`) khi parse được. Bằng chứng chỉ có giá trị từ lần chạy thật.

## Cleanup

```bash
.agents/skills/verify-rms/scripts/cleanup.sh "$RUN_ID"
```

- Chỉ kill đúng PID web/worker/api đã ghi trong `state.json` (POSIX: cả nhóm tiến trình; Windows: `taskkill /PID <pid> /T /F`).
- Chỉ `docker rm -f` đúng container tên `rms-verify-pg-<run_id>`; không bao giờ `docker system prune` hay `pkill node`.
- Xoá `runtime/` (state, log, CV tạm) và giữ nguyên `evidence/`; in đường dẫn evidence còn lại.
- Không xoá DB/cổng dev của bạn (cổng 5432 không bị đụng bởi harness).

## Helpers

Trong `.agents/skills/verify-rms/scripts/`:

- `verify-rms.mjs`: toàn bộ logic (`launch | doctor | drive | cleanup | list`), chạy trực tiếp bằng `node`.
- `seed-module-d.mjs [--out <file>] [--shell]`: seed bộ fixture Module D (+ hồ sơ SHORTLISTED Module C) vào DB
  cô lập; cần `DATABASE_URL` trỏ tới `127.0.0.1:<db_port>/recruitment_demo`.
- `launch.sh <run_id> [--web-port N] [--api-port N] [--db-port N] [--mailpit-http-port N] [--mailpit-smtp-port N] [--no-mailpit] [--no-worker] [--generate] [--demo-password pw]`
- `doctor.sh <run_id>`
- `drive.sh <run_id> <recipe> [--project ...] [--grep ...] [--headed] [--tests ...]`
- `cleanup.sh <run_id>`

Bốn file `.sh` chỉ là wrapper `exec node verify-rms.mjs <command> "$@"`, dùng giống nhau trên Linux/macOS/Git Bash.

## Ghi kết quả (quy tắc repo)

- Không sửa `Docs/Docs&Guides&Tasks_latest/03_Labs/*.xlsx|*.docx` (file chung).
- Kết quả thực chạy chỉ ghi vào `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_X/result_template.md`.
- Cập nhật sổ `progress/README.md` theo mẫu đầu file (ID `YYYYMMDD-HHmm-ROLE-topic`, giờ Asia/Saigon), ghi rõ
  lệnh đã chạy và đường dẫn bằng chứng (evidence ở thư mục tạm thì trích số liệu + `summary.json` vào kết quả,
  không nói quá thành pass nếu `exitCode != 0` hay test bị skipped).
- Không tạo pass/coverage/SHA/URL CI giả; chưa chạy thì ghi "chưa chạy" kèm lý do; không tự commit/push/deploy để cập nhật tiến độ.
- CI evidence gate (`npm run verify:evidence`) vẫn là nguồn chính thức cho Lab 3A; skill này bổ sung bằng chứng runtime.

## Giới hạn đã biết

- Cần Docker engine cho DB tạm + Mailpit tạm; cần `npm ci` + Chromium cho Playwright; `mvn` trên PATH cho recipe `junit`/`backend-java`.
- `launch` mất thêm ~20-40 giây để `tsc` build API (và worker) mỗi lần chạy; không dùng `tsx` vì Nest DI cần metadata từ tsc.
- `module-a` và `auth-role-matrix` hardcode web 5173 (matrix thêm API 3000), `module-a` hardcode Mailpit HTTP 8025
  → dùng cổng mặc định cho các recipe này.
- `module-d` (và `ModuleCApiTest`) không tự tạo fixture; phải chạy `seed-module-d.mjs` trên chính DB của run.
  DB không tự reset giữa các lần chạy test: nên `launch` run_id mới cho mỗi đợt chạy lại đầy đủ.
- Email chỉ được gửi tới Mailpit tạm (không gửi ra ngoài); không kiểm chứng media/revocation của Jitsi, không test AI/external services.
- Tìm kiếm việc làm của recruiter (`q` trên `GET /companies/:id/jobs`) hiện bị API bỏ qua — UI search box chưa lọc được;
  `auth-roles` vì vậy kiểm tra job seed qua trang sửa job thay vì danh sách.
- Skill không thay thế `npm run test:unit:ci|test:integration:ci|test:contract:ci` và evidence gate của CI.
