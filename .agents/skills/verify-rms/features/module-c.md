# Module C — Lịch phỏng vấn, thay thế, join grant (Lab 3B UI + Lab 3A JUnit)

Nguồn sự thật: `tests/e2e/module-c.spec.ts`,
`tests/junit/src/test/java/com/rms/api/ModuleCApiTest.java`, `InterviewScheduleRulesTest.java`, `JoinAccessRulesTest.java`.

## Lệnh

```bash
scripts/launch.sh verify-c1
scripts/doctor.sh verify-c1
scripts/drive.sh verify-c1 module-c
scripts/drive.sh verify-c1 module-c --grep "E2E-C02"
scripts/drive.sh verify-c1 junit
scripts/cleanup.sh verify-c1
```

## Spec `module-c` (4 test)

- `E2E-C01` đề xuất → chấp nhận → xác nhận → từ chối lịch.
- `E2E-C02` trùng lịch trả 409 kèm thông báo; khung liền kề vẫn đặt được.
- `E2E-C03` thay thế nguyên tử (atomic) và hủy lịch xác nhận cuối cùng.
- `E2E-C04` lấy join grant thật và mở Jitsi iframe (JITSI_* để trống → harness không gọi Jitsi ra ngoài).

Fixture được tạo trực tiếp trong DB cô lập qua Prisma (`cvVersion`, `application`, lịch…);
harness tiêm `RMS_MODULE_C_DATABASE_URL` = DB của stack nên **không đọc** `.env.local-demo` của máy bạn.
Đăng nhập UI dùng helper `tests/e2e/support/login.ts` (tự chờ và thử lại khi API trả 429).

## Điều kiện đặc biệt

- Không hardcode port — chạy với mọi `--web-port/--api-port`.
- `drive` tự tiêm: `RMS_MODULE_C_DATABASE_URL`, `DATABASE_URL`, `E2E_BASE_URL`, `E2E_API_URL`,
  `SEED_DEMO_PASSWORD`, `VITE_ENABLE_DEMO_MOCKS=false`.
## Ghi chú recipe `junit` (ModuleCApiTest)

`ModuleCApiTest` cần một hồ sơ **SHORTLISTED** của `candidate.demo@example.test`:
nó tự tìm qua `GET /applications?pageSize=100`, hoặc dùng ID truyền qua
`RMS_MODULE_C_APPLICATION_ID` / `-Drms.moduleC.applicationId`. DB seed mới **chưa có** hồ sơ nào,
nên nếu chạy `junit` khi chưa chạy `module-c` hoặc chưa truyền fixture thì test fail với thông báo
`Prepare a SHORTLISTED application ...`. Cách chạy gọn (một bộ fixture riêng cho JUnit):

```bash
DATABASE_URL="postgresql://rms:rms@127.0.0.1:55432/recruitment_demo" \
  node .agents/skills/verify-rms/scripts/seed-module-d.mjs --shell > /tmp/fixtures.sh
. /tmp/fixtures.sh                                  # có RMS_MODULE_C_APPLICATION_ID (+ RMS_D_*)
scripts/drive.sh verify-c1 module-c                  # tự tạo fixture + chứng minh UI
scripts/drive.sh verify-c1 junit --tests "*RulesTest,ModuleAApiTest,ModuleBApiTest,ModuleCApiTest"
```

## Bằng chứng

`evidence/module-c/`: `run.log`, `junit.xml`, `html/`, `artifacts/`, `summary.json`.

## Hạn chế

- Chưa kiểm chứng media/revocation của Jitsi thật (chỉ mở iframe + grant; Jitsi creds để trống).
