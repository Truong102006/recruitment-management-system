# Kết quả kiểm thử Phân hệ A — Tô Quang Trường (24521900)

- Phạm vi: UC01, UC04, UC05, UC10, UC11; VI/EN, Blog và Tools.
- Trạng thái: **IN_PROGRESS**, nhánh `pr/module-a`, HEAD `2a1ba6e` cùng thay đổi local chưa commit, chưa gộp main.
- Thời gian: 14–15 và 21/12/2026 (Asia/Saigon). Môi trường QA: PostgreSQL riêng `127.0.0.1:55433/recruitment_demo`, API cổng 3000, FE cổng 5173, mock tắt.

## Cập nhật 21/12/2026

- Kiểm tra CI của PR #16 trước push: log cũ fail do coverage nhánh backend 69,88% dưới ngưỡng 70%. Thêm test cho mapper lương đưa coverage toàn backend local lên 70,23%. Test integration mã số thuế sửa dữ liệu thử từ `123` (hợp lệ theo rule source 1–50 ký tự) sang `12@3` để kiểm đầu vào sai. Sau sửa, unit 52 suite / 415 test, integration 18 / 135 và contract 2 / 25 đều đạt trên PostgreSQL container riêng. Chưa có CI GitHub mới, đang chờ push.
- Lượt tiếp tục lúc 15 giờ đã sửa lọc Blog, bổ sung đủ mô tả 16 nhóm MBTI, chuyển đổi lương API phẳng và cập nhật UI sau chuyển giao OWNER. Kết quả xác minh cuối là Playwright Module A 13/13, Jest A 265/265, Vitest A 128/128, JUnit offline 30/30 và live 35/35; lint, typecheck và build đạt. Build cảnh báo bundle lớn.
- Coverage tính từ các file A có trong báo cáo cấu hình: BE 90,93% dòng và 76,53% nhánh (`reports/backend/coverage/module-a/coverage-summary.json`), FE 88,53% dòng và 75,90% nhánh (`reports/frontend/coverage/coverage-summary.json`). FE chạy tập test A với ngưỡng toàn dự án đặt 0 để lấy số đo; các file bị cấu hình loại trừ không nằm trong mẫu. Kết quả này không phải coverage toàn dự án.
- Playwright lần đầu trỏ Prisma fixture tới cổng mặc định 5432 nên 6 ca lỗi ở bước DB/cleanup. Sau khi nạp `DATABASE_URL` trỏ DB QA `127.0.0.1:55433/recruitment_demo`, chạy lại 13/13 đạt. Tìm kiếm admin với 500 doanh nghiệp QA đi qua 11 request và 1134 ms ở một lượt local; fixture của lượt đạt đã được dọn, không đại diện tải production.
- Đã kiểm lại BB-A06 bằng thao tác chuyển giao OWNER trên browser. Tài khoản cũ tự cập nhật sang RECRUITER, các điều khiển OWNER biến mất ngay; chuyển giao ngược để trả fixture QA về trạng thái ban đầu. Ảnh `reports/manual-module-a/bb-a06-transfer.png` nằm local và bị Git bỏ qua.
- Kiểm tra FE toàn dự án trước đó có 272/274 ca đạt. Hai ca `interview-list-page.test.tsx` ngoài Phân hệ A lỗi cả khi chạy riêng, fixture dùng 01/12/2026 đã qua ngày chạy.
- Kết quả Lab cập nhật bên dưới gồm 12 ca đạt theo phạm vi ghi nhận, A01 lệch HTTP 201/202, A04 bị chặn do worker email. Các bước tự động và fixture DB được nêu riêng.
- Nhánh `pr/module-a`, HEAD `2a1ba6e` và thay đổi local chưa commit, chưa gộp main. PostgreSQL QA riêng 55433, API 3000, web 5173, mock tắt.
- Đã bổ sung lọc lương, chọn VND/USD và pageSize 10/20/50, đồng bộ URL, kiểm tra giới hạn và lịch sử trình duyệt. E2E bổ sung tìm kiếm với 25 tin phù hợp và các tin không đủ điều kiện, sửa tin, version cũ, đóng và từ chối mở lại, lỗi mạng auth/jobs/admin.
- Playwright `module-a.spec.ts` desktop đạt 10/10. Báo cáo `reports/e2e/html/index.html` và artifact là file local bị Git bỏ qua. Vitest liên quan đạt 103/103, Jest identity/company/job/admin đạt 264/264. Maven offline đạt 30/30, live đạt 35/35. `npm run lint`, `npm run typecheck`, `npm run build` đạt, build có cảnh báo bundle lớn. Chưa đo coverage.
- Suite bổ sung `auth-roles.spec.ts` đạt 8/9. Ca đăng ký RECRUITER thất bại trong bước dọn fixture vì khóa ngoại `email_delivery_event_id_fkey` khi worker đã tạo email delivery. Báo cáo local `reports/e2e/auth-roles-20261221-html/index.html`. Cần sửa thứ tự dọn fixture trong test chung và chạy lại.
- Tại lượt trước, Mailpit nhận thư nhưng không có link xác minh hoặc đặt lại mật khẩu. E2E reset lấy token từ outbox QA, chưa nghiệm thu việc giao link. Cần chủ worker xử lý. Khi đó chưa chạy thủ công 14 ca.

Các số liệu 14–15/12 bên dưới là lịch sử. Bảng Lab 1 đã được cập nhật theo lượt kiểm tra ngày 21/12 ở phần tiếp theo.

## 1. Lab 1 — Black-box qua thao tác trình duyệt

Ngày 21/12/2026, Codex thao tác từng bước trên Chromium bằng agent-browser, PostgreSQL QA riêng cổng 55433, API 3000 và web 5173. Đây là kiểm tra có trợ giúp công cụ, ghi rõ các bước dựa vào Playwright hoặc fixture DB. Ảnh local trong `reports/manual-module-a/` bị Git bỏ qua. Ca A04 còn bị chặn bởi worker email.

| Mã | Nội dung | Kết quả | Bằng chứng |
| --- | --- | --- | --- |
| BB-A01 | Đăng ký CANDIDATE | Fail theo Lab | UI thành công, DB có user và token VERIFY_EMAIL; HTTP thực tế 201 trong khi Lab ghi 202. Đặc tả dự án ghi 201 cho đăng ký mới. `reports/manual-module-a/bb-a01.png`. |
| BB-A02 | Biên mật khẩu | Pass | UI chặn 7 ký tự và 73 byte Unicode, DB không có user thử sai. Ảnh `bb-a02.png`; đối chứng 8 ký tự có trong E2E. |
| BB-A03 | Sai mật khẩu và tài khoản LOCKED | Pass | Hai lần login trả 401 và cùng thông báo chung, ảnh `bb-a03.png`. |
| BB-A04 | Reset mật khẩu và thu hồi session | Blocked | Mailpit không có link reset. Playwright kiểm reset và thu hồi session bằng token từ outbox QA, chưa kiểm luồng email. |
| BB-A05 | Tạo doanh nghiệp và mã số thuế | Pass | Nhập ` mst-999 ` trên browser, DB lưu `MST-999`, PENDING và một OWNER active. Ảnh OWNER `bb-a06.png`. |
| BB-A06 | Bảo vệ OWNER cuối | Pass | OWNER duy nhất có nút vô hiệu hóa bị khóa, DB còn OWNER active; chuyển giao OWNER thành công, vai trò cũ đổi ngay sang RECRUITER và điều khiển OWNER biến mất. Chuyển lại để phục hồi fixture. Ảnh `bb-a06.png`, `bb-a06-transfer.png`. |
| BB-A07 | Tạo và công bố tin | Pass | Tạo nháp rỗng, thử công bố nhận 400. Form chặn title 9 ký tự và lương đảo. Tin hợp lệ PUBLISHED, DB lưu 10–20 triệu VND, `bb-a07.png`. |
| BB-A08 | Đóng tin và chặn mở lại | Pass có bổ trợ tự động | UI đóng có lý do, hiển thị CLOSED, tìm kiếm không còn tin, `bb-a08.png`. API từ chối mở lại 409 được kiểm trong Playwright, chưa thao tác API thủ công. |
| BB-A09 | Tìm kiếm công khai và phân trang | Pass có bổ trợ tự động | Trình duyệt lọc từ khóa, Hồ Chí Minh, REMOTE, VND, lương và chọn 20, thấy đúng tin và lương `bb-a09.png`. Playwright đối chiếu 25 ID, 20+5, nháp/đóng/hết hạn và A10 kiểm công ty đình chỉ. |
| BB-A10 | Duyệt và đình chỉ doanh nghiệp | Pass | Duyệt rồi đình chỉ MST-999 kèm lý do, DB có hai audit, tin QA được tạo trực tiếp trong DB hiện trước và ẩn sau đình chỉ, `bb-a10.png`. |
| BB-A11 | Khóa user và bảo vệ ADMIN cuối | Pass | Khóa user QA có phiên đang mở, request session sau đó 401. Khóa admin cuối trả 409 và hiện lỗi, ảnh `bb-a11-lock.png`, `bb-a11-last-admin.png`. |
| BB-A12 | Chuyển ngôn ngữ VI/EN | Pass | Đổi trên trang chủ, sang `/jobs`, reload vẫn EN rồi đổi về VI; menu và nhãn tìm kiếm quan sát đúng, `bb-a12-en.png`. |
| BB-A13 | Lọc và đọc bài Blog | Pass sau sửa | Kiểm sáu chuyên mục, mở/đóng bài trên desktop và 390px, ảnh `bb-a13-desktop.png`, `bb-a13-mobile.png`. Vitest đối chiếu toàn bộ bài theo chuyên mục. |
| BB-A14 | Các công cụ ứng viên | Pass trong phạm vi dữ liệu hiện có | Bốn câu trả lời A cho ESTJ và mô tả đúng, kiểm bộ câu hỏi Frontend và Skills, `bb-a14-mbti.png`. Vitest kiểm tất cả 16 tổ hợp; đây là bảng câu hỏi 4 câu, chưa xác thực độ tin cậy tâm lý. |

## 2. Lab 2 và Lab 3A — JUnit và API

- `mvn -f tests/junit/pom.xml test`: 30 test đạt, gồm 20 test A và 10 test mẫu B. API test không chạy khi chưa bật cờ.
- `mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api`: 35 test đạt, gồm 5 test HTTP thật, trong đó có biên password 7/8 ký tự và 73 byte. `SEED_DEMO_PASSWORD` được cấp qua môi trường local.
- Function1 `UTCID01..UTCID10`: P, P, P, P, P, P, P, P, P, P.
- Function2 `UTCID01..UTCID10`: P, P, P, P, P, P, P, P, P, P. Đây là test mô hình Java độc lập; không trực tiếp chạy quy tắc TypeScript.
- Kết quả XML: `tests/junit/target/surefire-reports/TEST-com.rms.rules.JobPublicationRulesTest.xml`, `TEST-com.rms.rules.AuthRulesTest.xml`, `TEST-com.rms.api.ModuleAApiTest.xml`.
- Login trả thông tin user trong `data`; CSRF token được đọc từ `GET /auth/session` tại `data.csrfToken`.
- Lượt mới nhất trên Phân hệ A: Jest identity/company/job/admin 265/265; Vitest auth/company/jobs/admin/Blog/Tools/i18n 128/128. XML FE: `reports/frontend/junit.xml`.

## 3. Lab 3B — Playwright UI E2E

Lệnh: `node --env-file=.env.local-demo node_modules/@playwright/test/cli.js test tests/e2e/module-a.spec.ts --project=desktop --workers=1`, với `DATABASE_URL` được đặt riêng trong PowerShell trỏ tới DB QA `127.0.0.1:55433/recruitment_demo` (file `.env.local-demo` mặc định cổng 5432) và `VITE_ENABLE_DEMO_MOCKS=false`. Lượt cuối 13/13 đạt. HTML: `reports/e2e/html/index.html`; ảnh và trace: `reports/e2e/artifacts/`.

| Mã | Luồng | Kết quả |
| --- | --- | --- |
| E2E-A01 | Đăng ký, đăng nhập, guard và biên password 7/8 ký tự, 73 byte | Pass |
| E2E-A02 | Tạo, công bố và đóng tin | Pass |
| E2E-A03 | Duyệt, đình chỉ, khôi phục doanh nghiệp; thu hồi phiên user bị khóa; chặn khóa ADMIN cuối; kiểm audit | Pass |
| E2E-A04 | VI/EN, Blog, MBTI, câu hỏi phỏng vấn và Skills | Pass |
| E2E-A05 | Lọc lương và tiền tệ, giữ bộ lọc qua phân trang, loại nháp/đóng/hết hạn | Pass |
| UC11 bổ sung | Tạo doanh nghiệp PENDING và chuẩn hóa mã thuế | Pass |
| UC11 bổ sung | Thêm, vô hiệu hóa, kích hoạt thành viên; bảo vệ OWNER cuối | Pass |
| UC04 bổ sung | Reset mật khẩu 8 ký tự, phiên cũ bị thu hồi; token lấy từ outbox QA | Pass |
| CR-DEF-07 bổ sung | Ngắt request company và kiểm tra màn hình báo lỗi, không hiển thị mock | Pass |
| UC10 bổ sung | Tìm kiếm một công ty trong 500 fixture QA, 11 request, 1134 ms trong lượt local | Pass |

Lượt đầu của ngày 21/12 dùng port 5432 cho Prisma fixture nên 6 test lỗi ở bước DB/cleanup; lệnh được chạy lại với DB QA port 55433 và toàn bộ 13/13 đạt. Đợt kiểm audit UI cũ từng lỗi locator trùng nhiều bản ghi, đã sửa locator theo ID và chạy lại đạt. `auth-roles.spec.ts` là suite chung ngoài phạm vi A; lượt trước đạt 8/9, lỗi dọn fixture do `email_delivery_event_id_fkey` khi worker đã tạo email delivery.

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
| DEF-A-09 | System | API trả lương phẳng, FE đọc `salary` lồng nhau nên hiển thị thỏa thuận và nạp sai khi sửa. | High / High | Fixed trong working tree, kiểm browser và test hồi quy đạt |
| DEF-A-10 | System | Blog trộn bài của chuyên mục khác vào kết quả lọc. | Medium / Medium | Fixed trong working tree, Vitest sáu chuyên mục đạt |
| DEF-A-11 | System | 10 nhóm MBTI thiếu mô tả và bị thay bằng mô tả INTJ. | Medium / Medium | Fixed trong working tree, Vitest 16 tổ hợp đạt |
| DEF-A-12 | Contract | Lab yêu cầu 202 khi đăng ký mới, API trả 201 theo đặc tả dự án hiện hành. | Medium / Medium | Open, cần nhóm thống nhất Lab và hợp đồng trước khi đổi API |
| DEF-A-13 | UI | Sau chuyển OWNER, giao diện tài khoản cũ giữ vai trò OWNER và vẫn hiện điều khiển quản lý dù backend đã chuyển quyền. | Medium / Medium | Fixed trong working tree, invalidation membership query; Vitest và browser retest đạt |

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

Coverage của lượt lịch sử 14–15/12 trong mục này chưa đo. Số đo mới 21/12 được ghi ở phần cập nhật đầu báo cáo. Kết quả Java độc lập không phản ánh coverage của NestJS.
