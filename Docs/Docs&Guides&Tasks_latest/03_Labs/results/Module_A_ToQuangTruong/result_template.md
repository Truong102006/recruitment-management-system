# Kết quả kiểm thử Phân hệ A — Tô Quang Trường (24521900)

- Phạm vi: UC01, UC04, UC05, UC10, UC11; VI/EN, Blog và Tools.
- Trạng thái: **IN_PROGRESS**, nhánh `feat/module-a`, chưa gộp main.
- Thời gian: 14–15/12/2026 (Asia/Saigon). Môi trường QA: PostgreSQL riêng `127.0.0.1:55433/recruitment_demo`, API cổng 3000, FE cổng 5173, mock tắt.

## 1. Lab 1 — Black-box thủ công

Chưa chạy thủ công 14 ca. Các luồng Playwright ở phần 3 là tự động, không thay kết quả kiểm thử thủ công.

| Mã | Nội dung | Kết quả | Bằng chứng |
| --- | --- | --- | --- |
| BB-A01 | Đăng ký CANDIDATE | Untested | Browser tự động đã đăng ký; chưa kiểm email thực |
| BB-A02 | Biên mật khẩu | Untested | Browser/API tự động kiểm 7, 8 ký tự và 73 byte |
| BB-A03 | Sai mật khẩu và tài khoản LOCKED | Untested | `auth-roles.spec.ts` kiểm cả hai qua browser |
| BB-A04 | Reset mật khẩu và thu hồi session | Untested | Browser tự động lấy token từ outbox QA, chưa kiểm link email |
| BB-A05 | Tạo doanh nghiệp và mã số thuế | Untested | Browser tự động dùng mã 7 ký tự khác `MST-999`; unit kiểm `MST-999` |
| BB-A06 | Bảo vệ OWNER cuối | Untested | Browser tự động kiểm nút vô hiệu hóa OWNER cuối bị khóa |
| BB-A07 | Tạo và công bố tin | Untested | Browser tự động tạo/công bố; chưa chạy đủ các biên theo ca |
| BB-A08 | Đóng tin và chặn mở lại | Untested | Browser tự động đóng và kiểm không còn nút sửa; chưa thử mở lại qua API |
| BB-A09 | Tìm kiếm công khai và phân trang | Untested | HTTP test chỉ kiểm response danh sách; chưa kiểm đủ bộ lọc |
| BB-A10 | Duyệt và đình chỉ doanh nghiệp | Untested | Browser tự động kiểm duyệt, đình chỉ, audit và tin fixture bị ẩn khỏi tìm kiếm khi đình chỉ |
| BB-A11 | Khóa user và bảo vệ ADMIN cuối | Untested | Browser tự động kiểm khóa user, thu hồi phiên đang mở và chặn khóa ADMIN cuối |
| BB-A12 | Chuyển ngôn ngữ VI/EN | Untested | Browser tự động kiểm đổi ngôn ngữ và reload |
| BB-A13 | Lọc và đọc bài Blog | Untested | Browser tự động kiểm một bộ lọc và mở/đóng bài |
| BB-A14 | Các công cụ ứng viên | Untested | Browser tự động kiểm MBTI, lọc câu hỏi và chọn lộ trình Skills |

## 2. Lab 2 và Lab 3A — JUnit và API

- `mvn -f tests/junit/pom.xml test`: 30 test đạt, gồm 20 test A và 10 test mẫu B. API test không chạy khi chưa bật cờ.
- `mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api`: 35 test đạt, gồm 5 test HTTP thật, trong đó có biên password 7/8 ký tự và 73 byte. `SEED_DEMO_PASSWORD` được cấp qua môi trường local.
- Function1 `UTCID01..UTCID10`: P, P, P, P, P, P, P, P, P, P.
- Function2 `UTCID01..UTCID10`: P, P, P, P, P, P, P, P, P, P. Đây là test mô hình Java độc lập; không trực tiếp chạy quy tắc TypeScript.
- Kết quả XML: `tests/junit/target/surefire-reports/TEST-com.rms.rules.JobPublicationRulesTest.xml`, `TEST-com.rms.rules.AuthRulesTest.xml`, `TEST-com.rms.api.ModuleAApiTest.xml`.
- Login trả thông tin user trong `data`; CSRF token được đọc từ `GET /auth/session` tại `data.csrfToken`.
- Jest identity/company/job: 228/228 đạt sau khi sửa fixture deadline cố định đã quá hạn. Vitest auth/company/admin: 39/39 đạt. XML FE lần chạy gần nhất: `reports/frontend/junit.xml`.

## 3. Lab 3B — Playwright UI E2E

Lệnh: `node --env-file=.env.local-demo node_modules/@playwright/test/cli.js test tests/e2e/module-a.spec.ts --project=desktop --workers=1`, với `DATABASE_URL` trỏ DB QA riêng và `VITE_ENABLE_DEMO_MOCKS=false`. HTML: `reports/e2e/html/index.html`; ảnh và trace: `reports/e2e/artifacts/`.

| Mã | Luồng | Kết quả |
| --- | --- | --- |
| E2E-A01 | Đăng ký, đăng nhập, guard và biên password 7/8 ký tự, 73 byte | Pass |
| E2E-A02 | Tạo, công bố và đóng tin | Pass |
| E2E-A03 | Duyệt, đình chỉ, khôi phục doanh nghiệp; thu hồi phiên user bị khóa; chặn khóa ADMIN cuối; kiểm audit | Pass |
| E2E-A04 | VI/EN, Blog, MBTI, câu hỏi phỏng vấn và Skills | Pass |
| UC11 bổ sung | Tạo doanh nghiệp PENDING và chuẩn hóa mã thuế | Pass |
| UC11 bổ sung | Thêm, vô hiệu hóa, kích hoạt thành viên; bảo vệ OWNER cuối | Pass |
| UC04 bổ sung | Reset mật khẩu 8 ký tự, phiên cũ bị thu hồi; token lấy từ outbox QA | Pass |
| CR-DEF-07 bổ sung | Ngắt request company và kiểm tra màn hình báo lỗi, không hiển thị mock | Pass |

Lượt chạy cuối 8/8 đạt, gồm tìm kiếm audit theo ID và lọc loại doanh nghiệp. Đợt kiểm audit UI đầu tiên lỗi locator trùng nhiều bản ghi, đã sửa locator theo ID và chạy lại đạt. Một lượt trước chạy đồng thời với `auth-roles.spec.ts` làm trùng thư mục trace và lỗi ENOENT; chạy lại tuần tự đã đạt. Bộ `auth-roles.spec.ts` desktop riêng đạt 9/9.

## 4. Defect log

| Mã | Loại | Mô tả | Severity / Priority | Trạng thái |
| --- | --- | --- | --- | --- |
| DEF-A-01 | System | Tin lương thỏa thuận gửi currency cùng min/max null khiến API trả 400; gửi cả ba null. | High / High | Fixed, E2E retest đạt |
| DEF-A-02 | System | Duyệt doanh nghiệp không gửi reason bắt buộc; UI yêu cầu nhập reason. | High / High | Fixed, E2E retest đạt |
| DEF-A-03 | System | Đình chỉ doanh nghiệp thiếu status trong PATCH; adapter gửi SUSPENDED. | High / High | Fixed, E2E retest đạt |
| DEF-A-04 | System | Mở sửa tin có lương 0–0 bị nhận nhầm thành thỏa thuận. | Medium / Medium | Fixed, Vitest retest đạt |
| DEF-A-05 | System | Tìm kiếm admin gửi `q` nhưng `AdminListDto` không cho phép, API trả 400; FE lọc trên các trang API hiện có. | Medium / Medium | Fixed, test phân trang và E2E tìm công ty đạt |
| DEF-A-06 | System | Khôi phục doanh nghiệp thiếu status và reason trong PATCH. | Medium / Medium | Fixed, E2E retest đạt |
| DEF-A-07 | System | Màn hình thành viên dùng version công ty cũ sau mutation, gây 409; lấy lại version trước mutation kế tiếp. | Medium / Medium | Fixed, E2E retest đạt |
| DEF-A-08 | System | Audit không hiển thị reason và không lọc đúng bản ghi `RESOURCE`; FE ánh xạ reason, phân loại theo action và lọc dữ liệu. | Medium / Medium | Fixed, Vitest và E2E retest đạt |

## 5. Static testing và code review

| Mã | File | Mô tả | Trạng thái |
| --- | --- | --- | --- |
| CR-DEF-07 | `apps/web/src/lib/mocks/dev-mock-store.ts` | QA tắt flag mock; E2E ngắt API và xác nhận màn hình báo lỗi thay vì hiển thị mock. File mock dùng chung chưa tách. | Fixed trong phạm vi chống mock khi QA |
| CR-DEF-08 | `apps/api/src/modules/job/rules/publication.rules.ts` | Gom helper kiểm tra text và đặt tên giới hạn; Jest liên quan đạt. | Fixed |
| CR-DEF-10 | `tests/e2e/module-a.spec.ts` | Đã thêm và chạy 4 luồng Phân hệ A; các module khác và hướng dẫn browser ngoài phạm vi được giao. | IN_PROGRESS |
| CR-A-NEW-01 | `apps/web/src/features/jobs/recruiter/pages/job-form-page.tsx` | Sửa payload lương thỏa thuận, DEF-A-01. | Fixed |
| CR-A-NEW-02 | `apps/web/src/features/admin/pages/admin-companies-page.tsx` | Thu thập reason duyệt công ty, DEF-A-02. | Fixed |
| CR-A-NEW-03 | `apps/web/src/features/admin/api/admin.api.ts` | Bổ sung status đình chỉ, DEF-A-03. | Fixed |
| CR-A-NEW-04 | `apps/web/src/features/jobs/recruiter/pages/job-form-page.tsx` | Giữ lương 0–0 khi sửa, DEF-A-04. | Fixed |
| CR-A-NEW-05 | `apps/web/src/features/admin/api/admin.api.ts` | Tìm kiếm gửi tham số không hợp lệ, DEF-A-05. | Fixed |
| CR-A-NEW-06 | `apps/web/src/features/companies/pages/company-members-page.tsx` | Lấy version công ty mới trước khi cập nhật thành viên, DEF-A-07. | Fixed |
| CR-A-NEW-07 | `apps/web/src/features/auth/utils/validation.ts` | Xử lý returnTo mã hóa sai và đếm Unicode code point cho họ tên. | Fixed, Vitest retest đạt |

Người dùng đã chọn SRS COS/Lab: mật khẩu đăng ký và đặt lại tối thiểu 8 Unicode code point, tối đa 72 byte UTF-8. Code Phân hệ A và mô hình Java đã điều chỉnh; test API và browser đạt. `Docs/project-specification.md` vẫn ghi tối thiểu 10; người dùng yêu cầu giữ phạm vi file ban đầu, nên cần phối hợp cập nhật tài liệu ngoài phạm vi này.

BB-A05 dùng mã `MST-999` dài 7 ký tự; người dùng chọn ưu tiên tài liệu. DTO và quy tắc Phân hệ A đã điều chỉnh sang độ dài 1–50 ký tự theo SRS COS; unit và browser với mã dài 7 ký tự đạt. Đặc tả dự án cần được người phụ trách đồng bộ. Tìm kiếm admin hiện tải các trang về FE để lọc; với dữ liệu lớn cần hỗ trợ tìm kiếm phía server theo hợp đồng được thống nhất.

Kiểm tra worker riêng trên DB QA và Mailpit cho thấy mail mẫu đã đến Mailpit nhưng nội dung không có link xác minh hoặc đặt lại mật khẩu. Mã worker nằm ngoài phạm vi Phân hệ A; ca reset browser dùng token giải mã từ outbox QA để kiểm reset và thu hồi session, không chứng minh luồng gửi link qua email đã hoạt động.

Coverage: **chưa đo** trong đợt này. Kết quả Java độc lập không phản ánh coverage của NestJS.
