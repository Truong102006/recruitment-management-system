# Kết quả Kiểm thử — Phân hệ C (Đặng Trần Thiện — MSSV: 24521657)

- **Phạm vi:** `InterviewService`, `InterviewController` (`UC08`: propose, respond, confirm, reschedule, cancel), API `join` (`UC03`: cửa sổ `[start_at - 10p, end_at + 30p)`), bỏ mock FE `/interviews*`.
- **Trạng thái hoàn thiện code (`InterviewService/Controller`, nối FE thật, bỏ mock):** `[ ] Chưa xong  |  [ ] Đã hoàn tất`
- **Ngày thực hiện:** *(tự điền)*

## 1. Kết quả Lab 1 — Black-Box Manual trên Webapp chính (`Module_C`)
| TC ID | Mô tả ngắn | Result (`Pass`/`Fail`/`Blocked`) | Ngày test | Ghi chú / Bằng chứng |
| --- | --- | --- | --- | --- |
| BB-C01 | Đề xuất lịch PROPOSED từ SHORTLISTED | Untested | | |
| BB-C02 | Biên thời lượng 14/15/120/121p & start_at quá khứ | Untested | | |
| BB-C03 | Participant DECLINED kết thúc proposal | Untested | | |
| BB-C04 | Tất cả ACCEPTED -> CONFIRMED & reservation | Untested | | |
| BB-C05 | Chống trùng slot & cho phép lịch nối tiếp | Untested | | |
| BB-C06 | Đổi lịch nguyên tử (replaces_interview_id) | Untested | | |
| BB-C07 | Hủy lịch CONFIRMED cuối -> lùi SHORTLISTED | Untested | | |
| BB-C08 | Vào phòng Jitsi trong cửa sổ `[start-10p, end+30p)` | Untested | | |
| BB-C09 | Chặn vào phòng sớm >10p hoặc >= end+30p | Untested | | |
| BB-C10 | Chặn outsider / user LOCKED / company SUSPENDED | Untested | | |

## 2. Kết quả Lab 2 & Lab 3 — Java JUnit 5 (`Function5`, `Function6`, `ModuleCApiTest`)
- **Lệnh chạy thực tế:** `mvn -f tests/junit/pom.xml test -Dtest="*Interview*,*JoinAccess*,*ModuleCApi*" -Drms.api.enabled=true`
- **Function5 (`validateInterviewSchedule` — 10 UTC):** `UTCID01..UTCID10` -> *(điền P/F từng ID)*
- **Function6 (`checkInterviewJoinAccess` — 10 UTC):** `UTCID01..UTCID10` -> *(điền P/F từng ID)*
- **API Integration (`ModuleCApiTest`):** *(Pass/Fail + đường dẫn `target/surefire-reports/*.xml`)*

## 3. Kết quả Lab 3B — Playwright UI E2E Automation (`tests/e2e/module-c.spec.ts`)
- **Lệnh chạy thực tế:** `npx playwright test tests/e2e/module-c.spec.ts --project=desktop` (`VITE_ENABLE_DEMO_MOCKS=false`)

| Spec Case | Luồng giao diện E2E (`Module C`) | Result (`Pass`/`Fail`) | Báo cáo HTML / Ảnh chụp |
| --- | --- | --- | --- |
| E2E-C01 | Đề xuất lịch PROPOSED & phản hồi ACCEPTED -> CONFIRMED | Untested | |
| E2E-C02 | Kiểm tra cảnh báo UI 409 khi trùng slot lịch | Untested | |
| E2E-C03 | Đổi lịch nguyên tử & hủy lịch cuối lùi SHORTLISTED | Untested | |
| E2E-C04 | Vào phòng Jitsi trong cửa sổ hợp lệ `[start-10p, end+30p)` | Untested | |

## 4. Defect Log cập nhật & phát hiện mới — Bổ sung cho Lab 4
*(Nhớ cập nhật trạng thái xử lý `UT-DEF-02` và `ST-DEF-02` sau khi hoàn thiện `InterviewService/Controller` & bỏ mock FE)*

| Defect ID | Loại (`Unit`/`System`) | Mô tả (Steps / Expected / Actual) | Severity | Priority | Trạng thái (`Open`/`Fixed`/`Closed`) |
| --- | --- | --- | --- | --- | --- |
| UT-DEF-02 | Unit / Missing API | Thiếu `InterviewService` & `InterviewController` | Critical | High | Open -> cập nhật sau sửa |
| ST-DEF-02 | System / UI13-15,21 | FE Interview dùng dev mock do thiếu API BE | Critical | High | Open -> cập nhật sau sửa |

## 5. Static Testing, Code Review & Clean Code (`Lab4_Static_Testing_And_Code_Review_Defect_List.xlsx`)
*(Cập nhật `CR-DEF-04, 05` và tự rà soát ghi thêm 3–5 vấn đề Clean Code / Logic / Boundary trong Phân hệ C)*

| Defect ID | File Path & Line | Category (`Clean Code`/`Boundary Error`/`Missing Module`) | Mô tả & Cách đã sửa | Trạng thái (`Open`/`Fixed`/`Closed`) |
| --- | --- | --- | --- | --- |
| CR-DEF-04 | `apps/api/src/modules/interview/{controllers,services}/` | Missing Module | Triển khai `InterviewService` & `InterviewsController` | Open -> cập nhật sau sửa |
| CR-DEF-05 | `apps/api/src/modules/interview/rules/join-access.rules.ts:46-47` | Boundary Error | Chặn lỗi biên `<1s` trả về `ttlSeconds = 0` | Open -> cập nhật sau sửa |
| CR-C-NEW-01 | *(tự thêm 3-5 dòng)* | | | |
