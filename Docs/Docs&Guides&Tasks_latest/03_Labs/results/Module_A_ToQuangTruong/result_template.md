# Kết quả Kiểm thử — Phân hệ A (Tô Quang Trường — MSSV: 24521900)

- **Phạm vi:** Auth (`UC04`), Company & Members (`UC11`), Job Posting & Search (`UC01, UC05`), Admin Moderation & Audit (`UC10`), Extended FE (`VI/EN, /blog, /tools`).
- **Trạng thái hoàn thiện code / sửa lỗi:** `[ ] Chưa xong  |  [ ] Đã hoàn tất`
- **Ngày thực hiện:** *(tự điền)*

## 1. Kết quả Lab 1 — Black-Box Manual trên Webapp chính (`Module_A`)
| TC ID | Mô tả ngắn | Result (`Pass`/`Fail`/`Blocked`) | Ngày test | Ghi chú / Bằng chứng |
| --- | --- | --- | --- | --- |
| BB-A01 | Đăng ký CANDIDATE hợp lệ | Untested | | |
| BB-A02 | Đăng ký password <8 ký tự & >72B UTF-8 | Untested | | |
| BB-A03 | Đăng nhập sai pass / tài khoản LOCKED | Untested | | |
| BB-A04 | Reset mật khẩu & thu hồi session cũ | Untested | | |
| BB-A05 | Tạo doanh nghiệp & chuẩn hóa tax_code | Untested | | |
| BB-A06 | Chuyển giao / bảo vệ OWNER cuối | Untested | | |
| BB-A07 | Tạo & công bố tin theo BR03 | Untested | | |
| BB-A08 | Đóng tin & chặn mở lại tin CLOSED | Untested | | |
| BB-A09 | Tìm kiếm công khai & phân trang | Untested | | |
| BB-A10 | Admin duyệt & đình chỉ doanh nghiệp | Untested | | |
| BB-A11 | Admin khóa user & bảo vệ ADMIN cuối | Untested | | |
| BB-A12 | Chuyển đổi ngôn ngữ VI \| EN | Untested | | |
| BB-A13 | Cẩm nang nghề nghiệp `/blog` | Untested | | |
| BB-A14 | Công cụ MBTI, Câu hỏi PV & Skills | Untested | | |

## 2. Kết quả Lab 2 & Lab 3 — Java JUnit 5 (`Function1`, `Function2`, `ModuleAApiTest`)
- **Lệnh chạy thực tế:** `mvn -f tests/junit/pom.xml test -Dtest="*JobPublication*,*Auth*,*ModuleAApi*" -Drms.api.enabled=true`
- **Function1 (`validateJobPublication` — 10 UTC):** `UTCID01..UTCID10` -> *(điền P/F từng ID)*
- **Function2 (`validateAuthCredentialsAndEmail` — 10 UTC):** `UTCID01..UTCID10` -> *(điền P/F từng ID)*
- **API Integration (`ModuleAApiTest`):** *(Pass/Fail + đường dẫn `target/surefire-reports/*.xml`)*
- **Jest / Vitest hiện có của Phân hệ A:** *(kết quả thực chạy)*

## 3. Kết quả Lab 3B — Playwright UI E2E Automation (`tests/e2e/module-a.spec.ts`)
- **Lệnh chạy thực tế:** `npx playwright test tests/e2e/module-a.spec.ts --project=desktop` (`VITE_ENABLE_DEMO_MOCKS=false`)

| Spec Case | Luồng giao diện E2E (`Module A`) | Result (`Pass`/`Fail`) | Báo cáo HTML / Ảnh chụp |
| --- | --- | --- | --- |
| E2E-A01 | Đăng ký & Đăng nhập tài khoản + phân quyền Guard | Untested | |
| E2E-A02 | Tạo, công bố & đóng tin tuyển dụng thật trên UI | Untested | |
| E2E-A03 | Admin duyệt/đình chỉ công ty & khóa user | Untested | |
| E2E-A04 | Đổi ngôn ngữ VI \| EN, `/blog` & `/tools/*` | Untested | |

## 4. Defect Log phát hiện mới (nếu có) — Bổ sung cho Lab 4
| Defect ID | Loại (`Unit`/`System`) | Mô tả (Steps / Expected / Actual) | Severity | Priority | Trạng thái (`Open`/`Fixed`/`Closed`) |
| --- | --- | --- | --- | --- | --- |
| DEF-A-01 | | | | | |

## 5. Static Testing, Code Review & Clean Code (`Lab4_Static_Testing_And_Code_Review_Defect_List.xlsx`)
*(Cập nhật 3 lỗi Code Review được giao `CR-DEF-07, 08, 10` và tự rà soát ghi thêm 3–5 vấn đề Clean Code / Logic / Bug trong Phân hệ A)*

| Defect ID | File Path & Line | Category (`Clean Code`/`Bug`/`Security`) | Mô tả & Cách đã sửa | Trạng thái (`Open`/`Fixed`/`Closed`) |
| --- | --- | --- | --- | --- |
| CR-DEF-07 | `apps/web/src/lib/mocks/dev-mock-store.ts` | Clean Code | God File 1514 dòng; tách/tắt mock fallback khi test QA | Open -> cập nhật sau sửa |
| CR-DEF-08 | `apps/api/src/modules/job/rules/publication.rules.ts:33-167` | Clean Code | Tách hằng số & helper kiểm tra chuỗi dùng chung | Open -> cập nhật sau sửa |
| CR-DEF-10 | `playwright.config.ts` & `tests/e2e/` | Clean Code | Tách E2E thành `module-a..d.spec.ts` | Open -> cập nhật sau sửa |
| CR-A-NEW-01 | *(tự thêm 3-5 dòng)* | | | |
