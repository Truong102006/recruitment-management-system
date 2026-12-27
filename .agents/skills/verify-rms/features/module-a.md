# Module A — Identity, company, job (Lab 3B UI + Lab 3A JUnit)

Nguồn sự thật: `tests/e2e/module-a.spec.ts`, `tests/junit/src/test/java/com/rms/api/ModuleAApiTest.java`,
`tests/junit/src/test/java/com/rms/rules/AuthRulesTest.java`, `JobPublicationRulesTest.java`.

## Lệnh

```bash
# Web phải ở 5173 (mặc định của launch)
scripts/launch.sh verify-a1
scripts/doctor.sh verify-a1
scripts/drive.sh verify-a1 module-a            # Playwright UI, mặc định --project desktop
scripts/drive.sh verify-a1 module-a --project tablet
scripts/drive.sh verify-a1 module-a --grep "E2E-A01"
scripts/drive.sh verify-a1 module-a --headed
scripts/drive.sh verify-a1 auth-roles
scripts/drive.sh verify-a1 junit               # rule tests offline + toàn bộ Module*A ApiTest gọi API thật
scripts/drive.sh verify-a1 junit --tests "*RulesTest,ModuleAApiTest"   # chỉ chạy phần Module A
scripts/cleanup.sh verify-a1
```

## Spec `module-a` (16 `test()` top-level + vòng lặp 2 viewport cho blog/MBTI = 18 ca mỗi project)

- `E2E-A01` đăng ký → xác minh email (worker gửi mail thật vào Mailpit tạm; spec đọc token qua Mailpit HTTP 8025) → đăng nhập → guard.
- `BB-A03` sai mật khẩu và tài khoản LOCKED bị từ chối, không tạo phiên.
- `UC04` đặt lại mật khẩu và thu hồi phiên cũ.
- `E2E-A02` tạo → publish → close tin tuyển dụng.
- `E2E-A05` filter lương công khai, page size, ranh giới hiển thị.
- `UC11` tạo công ty PENDING với taxCode chuẩn hóa; cập nhật thành viên theo `version`, bảo vệ owner cuối; chuyển nhượng owner (`BB-A06`).
- `E2E-A03` admin duyệt/đình chỉ công ty, khóa người dùng; `UI25` admin xem thống kê thật.
- `E2E-A04` ngôn ngữ, blog, công cụ (MBTI) ở nhiều viewport.
- `CR-DEF-07` request lỗi hiển thị lỗi, không bị thay bằng dữ liệu mock.
- `UC05`, `UC01/11` kiểm biên query công khai, DTO draft/lương/công ty (gọi `/api/...` qua Vite proxy).

Tất cả đều dùng tài khoản demo thật (`candidate`, `owner`, `recruiter`, `admin`…) và ghi fixture vào DB cô lập qua Prisma.

## Điều kiện đặc biệt

- **Web port phải là 5173**: spec tạo page phụ với `baseURL: 'http://127.0.0.1:5173'` (2 chỗ).
- **Cần worker đang chạy** (mặc định bật) và **Mailpit HTTP port phải là 8025** (mặc định, SMTP 1025): spec đọc email
  xác minh/đặt lại mật khẩu do worker gửi vào Mailpit; thiếu worker hoặc sai cổng thì `drive` dừng ngay và nêu cách sửa.
- Email auth do worker NestJS dựng có 2 dòng: `Mã xác thực của bạn là: <token>` và
  `Liên kết thực hiện: <WEB_ORIGIN>/verify-email?token=...` (hoặc `/reset-password?token=...`).
- `drive` tự tiêm `E2E_BASE_URL`, `E2E_API_URL`, `DATABASE_URL` (DB cô lập), `SEED_DEMO_PASSWORD`, `VITE_ENABLE_DEMO_MOCKS=false`.
- Không cần `RMS_*` fixture.

## Bằng chứng

`evidence/module-a/`: `run.log`, `junit.xml`, `html/`, `artifacts/` (trace/screenshot khi fail), `summary.json`.
`evidence/junit/`: `run.log`, `surefire/` (XML từng test class), `summary.json` (tổng tests/failures/errors/skipped).

## Hạn chế cần nói thật khi báo cáo

- `junit` chỉ chạy khi máy có Maven (`mvn`) trên PATH. Offline rule tests kiểm các lớp rule Java trong
  `tests/junit/src/main/java/com/rms/rules/`, không phải code NestJS; nhánh NestJS do Jest trong CI chịu trách nhiệm.
- `ModuleAApiTest` bị *skipped* nếu thiếu `-Drms.api.enabled=true`; recipe `junit` đã bật sẵn và trỏ vào API của harness.
- CI evidence gate (`npm run verify:evidence`) là nguồn chính thức cho Lab 3A; recipe này bổ sung bằng chứng runtime.
- Mail xác minh chỉ đi tới Mailpit tạm (không gửi ra ngoài). Vòng lặp sai mật khẩu/khoá tài khoản tự chờ khi gặp 429
  của rate limiter đăng nhập (5 lần/60 giây), nên thời gian chạy có thể dài hơn khi đã login nhiều lần trước đó.
