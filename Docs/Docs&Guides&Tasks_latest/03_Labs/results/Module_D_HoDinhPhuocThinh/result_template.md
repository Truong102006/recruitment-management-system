# Kết quả Kiểm thử — Phân hệ D (Hồ Đình Phước Thịnh — MSSV: 24521679)

- **Phạm vi:** `EvaluationModule` (`UC13`: attendance, scorecard 1–5, COMPLETED/NO_SHOW; `UC09`: preview & công bố `HIRED/REJECTED`), `ReportingModule` (`UC16`: cohort statistics), nối `Notification` (`UC15`), bỏ mock FE UI22–UI25.
- **Trạng thái hoàn thiện code (`EvaluationModule`, `ReportingModule`, bỏ mock FE):** `[ ] Chưa xong  |  [ ] Đã hoàn tất`
- **Ngày thực hiện:** *(tự điền)*

## 1. Kết quả Lab 1 — Black-Box Manual trên Webapp chính (`Module_D`)
| TC ID | Mô tả ngắn | Result (`Pass`/`Fail`/`Blocked`) | Ngày test | Ghi chú / Bằng chứng |
| --- | --- | --- | --- | --- |
| BB-D01 | Ghi nhận Attendance & bắt buộc lý do ABSENT | Untested | | |
| BB-D02 | Nộp phiếu điểm 1–5 & chặn biên 0, 6 | Untested | | |
| BB-D03 | Chặn sửa phiếu sau COMPLETED / sửa phiếu người khác | Untested | | |
| BB-D04 | Chốt COMPLETED & chặn khi thiếu phiếu/UNKNOWN | Untested | | |
| BB-D05 | Chốt NO_SHOW đúng mốc >= end_at + 30p | Untested | | |
| BB-D06 | Xem trước & công bố HIRED từ INTERVIEWED | Untested | | |
| BB-D07 | Chặn công bố HIRED sớm & bắt lý do REJECTED | Untested | | |
| BB-D08 | Bảo mật DTO: ứng viên không thấy điểm/note nội bộ | Untested | | |
| BB-D09 | Đọc thông báo, unread_count & mark-read | Untested | | |
| BB-D10 | Kiểm quyền target thông báo & chặn đọc chéo user | Untested | | |
| BB-D11 | Thống kê cohort & chống nhân bản đếm | Untested | | |
| BB-D12 | Biên >366 ngày, from>=to & phạm vi ADMIN | Untested | | |

## 2. Kết quả Lab 2 & Lab 3 — Java JUnit 5 (`Function7`, `Function8`, `ModuleDApiTest`)
- **Lệnh chạy thực tế:** `mvn -f tests/junit/pom.xml test -Dtest="*Evaluation*,*Cohort*,*ModuleDApi*" -Drms.api.enabled=true`
- **Function7 (`validateEvaluationAndCompletion` — 10 UTC):** `UTCID01..UTCID10` -> *(điền P/F từng ID)*
- **Function8 (`computeCohortStatistics` — 10 UTC):** `UTCID01..UTCID10` -> *(điền P/F từng ID)*
- **API Integration (`ModuleDApiTest`):** *(Pass/Fail + đường dẫn `target/surefire-reports/*.xml`)*

## 3. Kết quả Lab 3B — Playwright UI E2E Automation (`tests/e2e/module-d.spec.ts`)
- **Lệnh chạy thực tế:** `npx playwright test tests/e2e/module-d.spec.ts --project=desktop` (`VITE_ENABLE_DEMO_MOCKS=false`)

| Spec Case | Luồng giao diện E2E (`Module D`) | Result (`Pass`/`Fail`) | Báo cáo HTML / Ảnh chụp |
| --- | --- | --- | --- |
| E2E-D01 | Điểm danh & nộp phiếu đánh giá 1–5 điểm, chốt COMPLETED | Untested | |
| E2E-D02 | Công bố HIRED/REJECTED & kiểm UI ứng viên không lộ điểm nội bộ | Untested | |
| E2E-D03 | Hiển thị & đánh dấu đã đọc thông báo (`/notifications`) | Untested | |
| E2E-D04 | Thống kê Cohort tuyển dụng trên UI25 với DB thật | Untested | |

## 4. Defect Log cập nhật & phát hiện mới — Bổ sung cho Lab 4
*(Nhớ cập nhật trạng thái `UT-DEF-03`, `UT-DEF-04` và `ST-DEF-03` sau khi triển khai `EvaluationModule`, `ReportingModule` & nối FE thật)*

| Defect ID | Loại (`Unit`/`System`) | Mô tả (Steps / Expected / Actual) | Severity | Priority | Trạng thái (`Open`/`Fixed`/`Closed`) |
| --- | --- | --- | --- | --- | --- |
| UT-DEF-03 | Unit / Empty Module | `EvaluationModule` đang trống | Critical | High | Open -> cập nhật sau sửa |
| UT-DEF-04 | Unit / Empty Module | `ReportingModule` đang trống | Major | High | Open -> cập nhật sau sửa |
| ST-DEF-03 | System / UI22-23,25 | FE Đánh giá/Kết quả/Thống kê thiếu API BE | Critical | High | Open -> cập nhật sau sửa |

## 5. Static Testing, Code Review & Clean Code (`Lab4_Static_Testing_And_Code_Review_Defect_List.xlsx`)
*(Cập nhật `CR-DEF-01, 06` và tự rà soát ghi thêm 3–5 vấn đề Clean Code / Type Safety / Logic trong Phân hệ D)*

| Defect ID | File Path & Line | Category (`Static Analysis`/`Missing Module`/`Clean Code`) | Mô tả & Cách đã sửa | Trạng thái (`Open`/`Fixed`/`Closed`) |
| --- | --- | --- | --- | --- |
| CR-DEF-01 | `prisma-notification.repository.ts:59-69` & `audit/outbox repo` | Static Analysis | Chạy `npm run db:generate` + thêm explicit type fix 19 lỗi `tsc` | Open -> cập nhật sau sửa |
| CR-DEF-06 | `apps/api/src/modules/evaluation/` & `reporting/` | Missing Module | Triển khai đầy đủ `EvaluationModule` & `ReportingModule` | Open -> cập nhật sau sửa |
| CR-D-NEW-01 | *(tự thêm 3-5 dòng)* | | | |
