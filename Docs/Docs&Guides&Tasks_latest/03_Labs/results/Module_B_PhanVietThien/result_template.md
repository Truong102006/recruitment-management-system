# Kết quả Kiểm thử — Phân hệ B (Phan Viết Thiện — MSSV: 24521666)

- **Phạm vi:** Candidate Profile (`UC12`), Kho CV & `CvController` + Storage/PDF Validator (`UC06`), Nộp CV (`UC02`), Thay CV, Xét duyệt & Rút hồ sơ (`UC07`), Lưu tin (`UC14`).
- **Trạng thái hoàn thiện code (`CvController`, nối FE thật, bỏ mock):** `[ ] Chưa xong  |  [ ] Đã hoàn tất`
- **Ngày thực hiện:** *(tự điền)*

## 1. Kết quả Lab 1 — Black-Box Manual trên Webapp chính (`Module_B`)
| TC ID | Mô tả ngắn | Result (`Pass`/`Fail`/`Blocked`) | Ngày test | Ghi chú / Bằng chứng |
| --- | --- | --- | --- | --- |
| BB-B01 | Cập nhật Profile & giữ snapshot CV cũ | Untested | | |
| BB-B02 | Upload CV PDF hợp lệ (<10 MiB) | Untested | | |
| BB-B03 | Upload CV sai định dạng / 0B / >10 MiB / hỏng | Untested | | |
| BB-B04 | Chặn >20 CV & chặn xóa CV đang tham chiếu | Untested | | |
| BB-B05 | Nộp CV & chống trùng khi bấm đúp | Untested | | |
| BB-B06 | Chặn thành viên active tự ứng tuyển (BR05) | Untested | | |
| BB-B07 | Thay CV trực tiếp ở SUBMITTED | Untested | | |
| BB-B08 | Gửi đề nghị thay CV ở SCREENING & chặn trùng | Untested | | |
| BB-B09 | Recruiter duyệt APPROVE / REJECT đề nghị CV | Untested | | |
| BB-B10 | Xét duyệt đúng cạnh & chặn nhảy cóc | Untested | | |
| BB-B11 | Rút hồ sơ WITHDRAWN & hủy lịch/đề nghị | Untested | | |
| BB-B12 | Lưu tin & bỏ lưu (Idempotent) | Untested | | |

## 2. Kết quả Lab 2 & Lab 3 — Java JUnit 5 (`Function3`, `Function4`, `ModuleBApiTest`)
- **Lệnh chạy thực tế:** `mvn -f tests/junit/pom.xml test -Dtest="*Cv*,*ModuleBApi*" -Drms.api.enabled=true`
- **Function3 (`validateCvFileUpload` — 10 UTC):** `UTCID01..UTCID10` -> *(điền P/F từng ID)*
- **Function4 (`decideCvChangeRequest` — 10 UTC):** `UTCID01..UTCID10` -> *(điền P/F từng ID)*
- **API Integration (`ModuleBApiTest`):** *(Pass/Fail + đường dẫn `target/surefire-reports/*.xml`)*

## 3. Kết quả Lab 3B — Playwright UI E2E Automation (`tests/e2e/module-b.spec.ts`)
- **Lệnh chạy thực tế:** `npx playwright test tests/e2e/module-b.spec.ts --project=desktop` (`VITE_ENABLE_DEMO_MOCKS=false`)

| Spec Case | Luồng giao diện E2E (`Module B`) | Result (`Pass`/`Fail`) | Báo cáo HTML / Ảnh chụp |
| --- | --- | --- | --- |
| E2E-B01 | Upload PDF hợp lệ & chặn file sai định dạng / >10 MiB | Untested | |
| E2E-B02 | Ứng tuyển tin & kiểm tra chống nộp đúp | Untested | |
| E2E-B03 | Thay CV ở SUBMITTED & đề nghị thay CV ở SCREENING | Untested | |
| E2E-B04 | Recruiter xét duyệt hồ sơ, ứng viên rút & lưu tin | Untested | |

## 4. Defect Log cập nhật & phát hiện mới — Bổ sung cho Lab 4
*(Nhớ cập nhật trạng thái xử lý `UT-DEF-01` và `ST-DEF-01` sau khi bạn hoàn thiện `CvController` & nối FE thật)*

| Defect ID | Loại (`Unit`/`System`) | Mô tả (Steps / Expected / Actual) | Severity | Priority | Trạng thái (`Open`/`Fixed`/`Closed`) |
| --- | --- | --- | --- | --- | --- |
| UT-DEF-01 | Unit / Missing API | Thiếu `CvController` & Storage/PDF validator | Critical | High | Open -> cập nhật sau sửa |
| ST-DEF-01 | System / UI08 | `/candidate/cvs` chưa nối API thật | Critical | High | Open -> cập nhật sau sửa |

## 5. Static Testing, Code Review & Clean Code (`Lab4_Static_Testing_And_Code_Review_Defect_List.xlsx`)
*(Cập nhật `CR-DEF-02, 03, 09` và tự rà soát ghi thêm 3–5 vấn đề Clean Code / Logic / Security trong Phân hệ B)*

| Defect ID | File Path & Line | Category (`Clean Code`/`Bug`/`Security`) | Mô tả & Cách đã sửa | Trạng thái (`Open`/`Fixed`/`Closed`) |
| --- | --- | --- | --- | --- |
| CR-DEF-02 | `apps/api/src/modules/cv/controllers/` & `libs/platform/{storage,scanner}/` | Missing Module | Bổ sung `CvController` + Storage/PDF adapter | Open -> cập nhật sau sửa |
| CR-DEF-03 | `apps/api/src/modules/cv/cv-warehouse.service.ts:91-105, 171` | Security & Robustness | Guard quyền trước khi buffer 10MiB & kiểm tra `storageVersionId != null` | Open -> cập nhật sau sửa |
| CR-DEF-09 | `apps/api/src/modules/cv/cv-warehouse.service.ts:156-158` | Security & Robustness | Bắt `catch (err)` ghi log có cấu trúc thay vì nuốt lỗi im lặng | Open -> cập nhật sau sửa |
| CR-B-NEW-01 | *(tự thêm 3-5 dòng)* | | | |
