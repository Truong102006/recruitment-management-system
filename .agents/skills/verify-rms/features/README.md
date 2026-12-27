# Recipes — verify-rms

Mỗi recipe là một cách "drive" (điều khiển) instance đang chạy để chứng minh hành vi thật.
Tất cả recipe đều chạy trên stack cô lập do `launch` dựng nên (xem `SKILL.md`):
web `http://127.0.0.1:<web_port>`, api `http://127.0.0.1:<api_port>/api`, DB dùng-xong-bỏ `recruitment_demo`.

## Điều kiện nền (baseline)

1. Đã chạy `launch <run_id>` thành công (worker + Mailpit bật mặc định) và `doctor <run_id>` trả `"ok": true`.
   Mailpit HTTP `http://127.0.0.1:8025` (SMTP `1025`) nằm trong container `rms-verify-mailpit-<run_id>`; tắt bằng `--no-mailpit`.
2. `VITE_ENABLE_DEMO_MOCKS=false` — harness luôn tiêm biến này cho Vite và cho Playwright;
   không bao giờ kiểm chứng auth/phân quyền với mock.
3. 7 tài khoản demo do `scripts/database/seed-role-demo.mjs` tạo, mật khẩu = `state.demoPassword`:
   `admin|owner|recruiter|interviewer|candidate|outsider|locked` + `.demo@example.test`.
   Tài khoản `locked` trạng thái `LOCKED`; công ty demo có `taxCode = DEMO-LOCAL-001`.
4. Playwright dùng Chromium của `@playwright/test` (cài bằng `npx playwright install chromium`).
5. API giới hạn đăng nhập 5 lần/60 giây theo IP+email. Các helper đăng nhập trong test
   (`tests/e2e/support/login.ts` cho Playwright, `RmsApiClient.loginWithRetry` cho JUnit) tự chờ và thử lại khi gặp 429,
   để nhiều recipe có thể dùng chung một API process mà không bị 429 giả.

## Quy ước drive

- Đăng nhập qua UI: `#login-email`, `#login-password`, nút role `button` tên `Đăng nhập`.
  Ưu tiên selector ổn định/ARIA (`getByRole`, `getByLabel`) như các spec sẵn có.
- Không sửa `tests/e2e/*.spec.ts` để "cho pass"; nếu spec cần env/fixture thì cung cấp env/fixture.
- Mỗi recipe đều để lại trong `evidence/<recipe>/`:
  - `run.log` (hoặc `transcript.txt` với `smoke`): log lệnh thực chạy / hành trình browser
  - `summary.json`: lệnh đã chạy, thời điểm, `exitCode`, `durationMs`, `junit` (nếu có)
  - `junit.xml`, `html/`, `artifacts/` (Playwright) hoặc `surefire/` (Maven) khi có
  - `smoke`: `login-<account>.png` + `login-<account>.aria.txt`
- Chỉ ghi nhận bằng chứng từ lần chạy thật. Không suy diễn pass từ việc đọc code.

## Danh sách recipe

| Recipe | Loại | Ghi chú |
| --- | --- | --- |
| `smoke` | Chromium built-in | Đăng nhập UI `candidate`, `recruiter`, `admin`; screenshot + ARIA + transcript |
| `auth-roles` | Playwright `tests/e2e/auth-roles.spec.ts` | Khách bị chặn, 7 vai trò, sai mật khẩu, tài khoản khóa, đăng ký |
| `module-a` | Playwright `tests/e2e/module-a.spec.ts` | **Cần web 5173 + worker + Mailpit HTTP 8025** (spec hardcode 2 chỗ `baseURL: 'http://127.0.0.1:5173'` và đọc mail xác minh từ Mailpit) |
| `module-b` | Playwright `tests/e2e/module-b.spec.ts` | Chỉ cần `E2E_BASE_URL` + `E2E_API_URL` do harness tiêm |
| `module-c` | Playwright `tests/e2e/module-c.spec.ts` | Harness tiêm `RMS_MODULE_C_DATABASE_URL` = DB cô lập; spec tự tạo fixture |
| `module-d` | Playwright `tests/e2e/module-d.spec.ts` | **Cần fixture `RMS_D_*`** tạo bằng `scripts/seed-module-d.mjs` — xem `module-d.md` |
| `auth-role-matrix` | `scripts/qa/auth-role-matrix.mjs` | **Cần api 3000 + web 5173** (script hardcode) |
| `junit` | `mvn -f tests/junit/pom.xml test` | Bật `-Drms.api.enabled=true` + `baseUrl` trỏ vào API của harness; `ModuleCApiTest`/`ModuleDApiTest` cần fixture từ `seed-module-d.mjs` |
| `backend-java` | `mvn -B -f backend/pom.xml verify` | Chạy độc lập (Testcontainers tự dựng DB), cần Docker + Java 21 |

## Ghi kết quả vào repo môn học

- Không sửa trực tiếp `Docs/Docs&Guides&Tasks_latest/03_Labs/*.xlsx` hoặc `*.docx`.
- Chỉ ghi kết quả thực chạy vào `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_X/result_template.md`.
- Cập nhật sổ `progress/README.md` theo mẫu ở đầu file (ID `YYYYMMDD-HHmm-ROLE-topic`, giờ Asia/Saigon).
- Không tạo số liệu pass/coverage/SHA/URL CI giả; chưa chạy thì ghi "chưa chạy" kèm lý do.
- Không tự commit/push/deploy chỉ để cập nhật tiến độ.

## Tài liệu theo module

- [module-a.md](module-a.md)
- [module-b.md](module-b.md)
- [module-c.md](module-c.md)
- [module-d.md](module-d.md)
