# Module D — Điểm danh, đánh giá, kết quả, thông báo, thống kê (Lab 3B UI + Lab 3A JUnit)

Nguồn sự thật: `tests/e2e/module-d.spec.ts`,
`tests/junit/src/test/java/com/rms/api/ModuleDApiTest.java`, `EvaluationRulesTest.java`, `CohortStatisticsRulesTest.java`.

## Lệnh

```bash
scripts/launch.sh verify-d1            # worker + Mailpit bật mặc định
scripts/doctor.sh verify-d1

# Spec KHÔNG tự tạo fixture — seed một bộ fixture mới vào DB cô lập của run:
DATABASE_URL="postgresql://rms:rms@127.0.0.1:55432/recruitment_demo" \
  node .agents/skills/verify-rms/scripts/seed-module-d.mjs --out "$TMP/fixtures-e2e.json" --shell > "$TMP/fixtures-e2e.sh"
. "$TMP/fixtures-e2e.sh"               # export RMS_D_* + RMS_MODULE_C_APPLICATION_ID

scripts/drive.sh verify-d1 module-d                       # biến thể HIRED (mặc định)
RMS_D_RESULT=REJECTED scripts/drive.sh verify-d1 module-d # biến thể REJECTED (cần bộ fixture MỚI)

scripts/cleanup.sh verify-d1
```

`seed-module-d.mjs` tạo trong một transaction: 1 `CvVersion` READY, 4 job + hồ sơ cho E2E (interview đã kết thúc
5 phút → điểm danh/đánh giá/chốt COMPLETED; interview kết thúc 2 phút → NO_SHOW còn trong hạn 30 phút phải 409;
interview kết thúc 90 phút → NO_SHOW được phép; hồ sơ SCREENING → HIRED 409/REJECTED cần lý do), 1 hồ sơ
SHORTLISTED cho `ModuleCApiTest`, 1 outbox event `DONE` + notification chưa đọc cho ứng viên, và 1 job + hồ sơ
2020 đã tới `INTERVIEW_SCHEDULED` cho thống kê cohort UI25. Mỗi lần gọi sinh ID mới; không dùng ID từ DB dev
`recruitment_demo` ở cổng 5432. Script chỉ chạy với DB loopback `/recruitment_demo` và `NODE_ENV != production`.

## Spec `module-d` (6 test)

- `E2E-D01` (serial) điểm danh, nộp phiếu đánh giá và chốt COMPLETED.
- `E2E-D02` công bố kết quả và kiểm tra dữ liệu ứng viên.
- `E2E-D01` ABSENT bắt buộc có lý do; NO_SHOW phải đợi 30 phút.
- `E2E-D04 Admin` xem thống kê toàn hệ thống.
- `E2E-D03` đọc và đánh dấu đã đọc thông báo thật.
- `E2E-D04` UI25 áp dụng ngày đã chọn, đếm riêng từng hồ sơ.

## Điều kiện đặc biệt

- Bắt buộc 5 biến `RMS_D_*` (`RMS_D_APPLICATION_ID`, `RMS_D_EARLY_NO_SHOW_ID`, `RMS_D_NO_SHOW_ID`,
  `RMS_D_INTERVIEW_ID`, `RMS_D_UI_NOTIFICATION_ID`) **trong shell chạy `drive`** (harness truyền tiếp env cho Playwright).
  Thiếu biến nào, `drive` dừng ngay và nêu tên biến thiếu.
- `RMS_D_RESULT`: `HIRED` (mặc định) hoặc `REJECTED`. Mỗi biến thể tiêu thụ một bộ fixture riêng — seed bộ mới trước
  lần chạy thứ hai (hồ sơ đã chốt kết quả không dùng lại được; các mốc thời gian interview cũng trôi theo giờ).
- `drive` tự tiêm: `E2E_BASE_URL`, `E2E_API_URL`, `DATABASE_URL`, `SEED_DEMO_PASSWORD`, `VITE_ENABLE_DEMO_MOCKS=false`.
- `ModuleDApiTest` (JUnit) cũng đọc `RMS_D_*`, `RMS_D_REJECTION_ID`, `RMS_D_NOTIFICATION_ID`, `RMS_D_COMPANY_ID`,
  `RMS_D_COHORT_JOB_ID` qua env khi recipe `junit` chạy; thiếu biến thì test **fail** với
  `Set RMS_D_<KEY> from the local Module D fixture` (không tự skip). Vì vậy hãy seed một bộ riêng cho JUnit
  (khác bộ E2E, vì E2E đã đổi trạng thái/điểm danh các interview của bộ mình). `ModuleCApiTest` dùng
  `RMS_MODULE_C_APPLICATION_ID` cũng từ script này.
- Đăng nhập UI dùng helper `tests/e2e/support/login.ts` (tự chờ và thử lại khi API trả 429).

## Bằng chứng

`evidence/module-d/`: `run.log`, `junit.xml`, `html/`, `artifacts/`, `summary.json`.

## Hạn chế

- Fixture của script lấy mốc giờ hiện tại (`Date.now()`) lúc seed. Interview "no-show sớm" kết thúc 2 phút trước khi seed,
  nên phải chạy `module-d` trong vòng ~28 phút sau khi seed; quá hạn thì seed bộ mới trước khi chạy.
- Trạng thái DB sau test không tự reset và mỗi bộ fixture thêm 5 job vào công ty demo (danh sách job recruiter
  phân trang 20 dòng); nên `launch` với `run_id` mới cho mỗi đợt chạy lại đầy đủ và không dùng lại bộ fixture cũ.
- Không dùng lại ID fixture từ DB dev `recruitment_demo` ở cổng 5432 — chúng không tồn tại trong DB cô lập.
