# Module B — CV, ứng tuyển, duyệt hồ sơ (Lab 3B UI + Lab 3A JUnit)

Nguồn sự thật: `tests/e2e/module-b.spec.ts`,
`tests/junit/src/test/java/com/rms/api/ModuleBApiTest.java`, `CvUploadRulesTest.java`, `CvChangeRules.java`.

## Lệnh

```bash
scripts/launch.sh verify-b1
scripts/doctor.sh verify-b1
scripts/drive.sh verify-b1 module-b
scripts/drive.sh verify-b1 module-b --grep "E2E-B02"
scripts/drive.sh verify-b1 junit        # chạy chung rule tests + ModuleAApiTest/ModuleBApiTest...
scripts/cleanup.sh verify-b1
```

## Spec `module-b` (4 test, `test.describe.serial`)

- `E2E-B01` upload PDF hợp lệ; chặn sai định dạng và file > 10 MiB.
- `E2E-B02` ứng tuyển tin đã publish bằng CV thật; chặn nộp trùng.
- `E2E-B03` thay CV trực tiếp khi hồ sơ SUBMITTED; tạo yêu cầu thay CV khi SCREENING.
- `E2E-B04` recruiter duyệt hồ sơ, ứng viên rút hồ sơ, lưu/bỏ lưu tin.

Spec tự tạo job/cv qua API thật (`E2E_API_URL`) và UI (`E2E_BASE_URL`); dùng tài khoản `candidate`, `recruiter`, `owner`.
Không hardcode port — chạy được với mọi `--web-port/--api-port` vì harness tiêm env.

## Điều kiện đặc biệt

- `drive` tự tiêm: `E2E_BASE_URL`, `E2E_API_URL`, `SEED_DEMO_PASSWORD`, `DATABASE_URL`, `VITE_ENABLE_DEMO_MOCKS=false`.
- CV lưu ở driver `local` trong `<tmp>/rms-verify-<run_id>/runtime/cv` (không cần MinIO).
- Không cần `RMS_*` fixture; đăng nhập UI dùng helper `tests/e2e/support/login.ts` (tự chờ và thử lại khi API trả 429).

## Bằng chứng

`evidence/module-b/`: `run.log`, `junit.xml`, `html/`, `artifacts/`, `summary.json`.

## Hạn chế

- `ModuleBApiTest` (JUnit) chỉ chạy thật khi có `-Drms.api.enabled=true` (recipe `junit` đã bật).
- Mail thông báo không được kiểm chứng trong spec này; mail auth (worker) được kiểm ở `module-a` qua Mailpit tạm.
