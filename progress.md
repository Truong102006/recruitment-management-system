# Phân hệ A — Đối chiếu 7 bước và kế hoạch nghiệm thu

Tô Quang Trường · 24521900 · Nhóm 4 SE113 · Rà soát bởi Codex ngày 21/12/2026 (Asia/Saigon)

**IN_PROGRESS.** Phần code thuộc Phân hệ A đã tiếp tục được sửa và kiểm thử. Lab 1 có 12 ca đạt theo phạm vi ghi nhận, A01 lệch mã HTTP và A04 bị chặn bởi link email. Bộ kiểm thử tự động A đã đạt sau lượt xác minh cuối. Chưa đủ căn cứ nghiệm thu toàn phân hệ.

Mốc source ban đầu là `2a1ba6e`. Các commit `1106c86`, `c52af29` và `8fdc0c9` đã push lên `origin/pr/module-a`, head `8fdc0c955567629adb3ad03ba5e2b1380636bcba`; PR #16 chưa gộp main.

## Cập nhật CI ngày 21/12/2026

- Log CI hiện có của PR #16 chạy trên SHA `2a1ba6e` fail do Jest coverage nhánh 69,88% so với ngưỡng 70%; `quality-gate` fail theo. Test mapper lương mới đưa coverage Jest toàn backend lên 70,23%.
- Local workflow sau các sửa: Jest 52 suite / 415 test; integration 18 suite / 135 test; contract 2 suite / 25 test. `typecheck`, `lint`, `build`, schema validate, migration và evidence tests đạt. Build cảnh báo bundle JS 1.567,14 kB.
- Test integration UC11 từng gửi `taxCode: '123'` và kỳ vọng 400 dù source cho phép mã từ 1 đến 50 ký tự. Fixture đã chuyển thành `12@3` để thử ký tự không được hỗ trợ; full integration chạy lại đạt 135/135.
- `npm run db:generate` tại Windows không thay được Prisma DLL vì tiến trình API/worker local đang dùng file. Không dừng các tiến trình này. GitHub Actions trên runner sạch đã chạy `db:generate` thành công.
- CI push run [50774854204](https://github.com/Truong102006/recruitment-management-system/actions/runs/50774854204) và pull request run [50774860279](https://github.com/Truong102006/recruitment-management-system/actions/runs/50774860279) đều pass backend và quality-gate trên SHA `8fdc0c955567629adb3ad03ba5e2b1380636bcba`. A01 và BB-A04 tiếp tục giữ trạng thái đã ghi trong bảng Lab, chưa kết luận toàn phân hệ DONE.

## Cập nhật 21/12/2026 — tiếp tục hoàn thiện

- Đã sửa Blog chỉ hiển thị bài thuộc chuyên mục được chọn, bổ sung đúng mô tả 16 nhóm MBTI và sửa FE đọc lương từ dữ liệu API phẳng ở tin public và recruiter. Mapper BE giữ lương 0 thay vì chuyển thành null. Các sửa code đã commit local `1106c86`, chưa push hoặc gộp main.
- BB-A06 đã kiểm tra thêm chuyển giao OWNER trên trình duyệt thật. Sau khi chuyển, tài khoản cũ nhận vai trò RECRUITER và nút quản lý thành viên biến mất ngay; chuyển lại OWNER để phục hồi trạng thái fixture QA. Bằng chứng local `reports/manual-module-a/bb-a06-transfer.png` bị Git bỏ qua.
- Lượt xác minh cuối: Playwright Module A 13/13; Jest A 265/265; Vitest A 128/128; JUnit 30/30 offline và 35/35 live; lint, typecheck, build đạt. Build có cảnh báo bundle lớn. Coverage trên tập file A theo cấu hình là BE 90,93% dòng / 76,53% nhánh và FE 88,53% dòng / 75,90% nhánh. Các số này không đại diện toàn repo; FE coverage chọn test A và đặt ngưỡng global về 0 để đo. Playwright lần đầu dùng cổng DB mẫu 5432 nên Prisma fixture lỗi; đặt `DATABASE_URL` về DB QA 55433 và chạy lại đạt 13/13. Tìm kiếm admin với 500 công ty QA trả đúng qua 11 request trong 1134 ms ở một lượt local. Phía FE hiện lọc các trang API, tối ưu server cần thống nhất hợp đồng và không phải kiểm thử tải production.
- Lượt test FE toàn dự án 272/274, hai ca phỏng vấn thuộc phân hệ C lỗi cả khi chạy riêng. Fixture đặt ngày 01/12/2026 đã qua ngày chạy 21/12/2026. Test `auth-roles.spec.ts` chung ở lượt trước 8/9 vì lỗi dọn fixture có khóa ngoại email delivery. Các file ngoài Phân hệ A được giữ nguyên.
- Cần chủ worker sửa link verify/reset, sau đó kiểm thư, mở link, token dùng lại và thu hồi phiên. Cần nhóm thống nhất mã 201/202 của đăng ký mới và cập nhật đặc tả password/mã thuế theo quyết định đã ghi. Không tự sửa worker, test chung hay tài liệu chung trong phạm vi được giao.

## Cập nhật triển khai 21/12/2026 — lịch sử trước lượt tiếp tục

Trên `pr/module-a` tại HEAD `2a1ba6e` cùng thay đổi local chưa commit, đã bổ sung lọc khoảng lương, tiền tệ VND/USD và chọn 10/20/50 tin mỗi trang. Bộ lọc được giữ trong URL, khi chuyển trang và khi dùng back/forward. Đã bổ sung kiểm thử vòng đời tin, dữ liệu tìm kiếm thật và lỗi mạng khi tắt mock. Các nhận xét thiếu tính năng trong phần rà soát bên dưới là trạng thái trước triển khai.

- PostgreSQL QA riêng cổng 55433, API và web local. Playwright Module A đạt 10/10, Vitest liên quan đạt 103/103, Jest identity/company/job/admin đạt 264/264, JUnit offline đạt 30/30 và live đạt 35/35. Lint, typecheck và build đạt. Build cảnh báo bundle lớn. Các kết quả là trên working tree, chưa tích hợp main và chưa đo coverage.
- Suite bổ sung `auth-roles.spec.ts` đạt 8/9. Ca đăng ký RECRUITER lỗi khi dọn fixture vì `email_delivery_event_id_fkey` tham chiếu outbox khi worker đang chạy. Báo cáo local `reports/e2e/auth-roles-20261221-html/index.html` bị Git bỏ qua. Cần sửa thứ tự dọn dữ liệu và chạy lại cùng worker.
- Mailpit nhận thư nhưng thư xác minh và đặt lại mật khẩu thiếu đường dẫn. Worker gửi nội dung chung, cần chủ worker xử lý và kiểm chứng mở link thật, từ chối token đã dùng và thu hồi phiên. E2E reset lấy token từ outbox QA, chưa kiểm việc giao link.
- Chưa chạy thủ công 14 ca Lab 1. Còn kiểm tính đúng MBTI, đủ sáu bộ lọc Blog và mobile, tải lớn của tìm kiếm admin và toàn bộ P1. Mật khẩu và mã thuế cần đồng bộ với đặc tả chung theo quyết định đã ghi trong báo cáo Lab. Chưa đủ căn cứ đánh dấu toàn phân hệ DONE.
- Xem [báo cáo kết quả](Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_A_ToQuangTruong/result_template.md) và [sổ chung](progress/README.md) để biết bằng chứng, hạn chế và bước tiếp theo.

## Đối chiếu từng bước — trạng thái tại lần rà soát ban đầu

| Bước | Đã làm và bằng chứng | Còn thiếu |
| --- | --- | --- |
| 1. Git và môi trường | Đang ở nhánh `pr/module-a`, [nhật ký](progress/README.md) 14–15/12, Prisma Client đã sinh và `apps/web/.env.local` đặt `VITE_ENABLE_DEMO_MOCKS=false`. | Không xác minh được lệnh pull/generate cũ từ sự tồn tại của file. Xác nhận lại mốc main và môi trường khi triển khai. |
| 2. FE, BE và review | Có các luồng UC04, UC11, UC01, UC05, UC10 và phần mở rộng. Xem chi tiết bên dưới. | UC05 thiếu điều khiển lọc, UC04 còn vướng mail. Chưa chứng minh đủ các nhánh lỗi trên DB thật. |
| 3. JUnit | [Rules Java](tests/junit/src/main/java/com/rms/rules) và [test](tests/junit/src/test/java/com/rms/rules) có đủ hai cặp JobPublicationRules và AuthRules, mỗi lớp test có 10 phương thức với DisplayName UTCID01–10. [ModuleAApiTest](tests/junit/src/test/java/com/rms/api/ModuleAApiTest.java) có 5 test HTTP, dùng RmsApiClient và assumeTrue trong BeforeAll. | Java mô phỏng quy tắc. Cần giữ test TypeScript và HTTP để phát hiện sai khác khi đổi nghiệp vụ. |
| 4. Playwright | [module-a.spec.ts](tests/e2e/module-a.spec.ts) có A01 đăng ký/login/guard, A02 tạo/publish/close, A03 quản trị và audit, A04 VI/EN, Blog, Tools. Thêm reset, tạo công ty, lỗi API khi tắt mock và quản lý thành viên. | Đã đủ tối thiểu 4 luồng. Bổ sung kiểm tra tìm việc và các biên còn thiếu khi sửa. |
| 5. Lab 1 và Baitap6 | [Báo cáo riêng](Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_A_ToQuangTruong/result_template.md) có 8 defect DEF-A-01..08 và 7 mục CR-A-NEW-01..07, nhiều mục trùng cùng một lỗi. Đủ số lỗi mới yêu cầu. | 0/14 ca có kết quả thủ công. Chưa có bằng chứng review toàn bộ từng file. |
| 6. Báo cáo | Đã có cả 5 mục gồm Lab 1, JUnit, E2E, defect và review. Có đường dẫn XML, HTML và thư mục ảnh. | Cập nhật kết quả thực chạy, ảnh từng ca, ngày và nhánh mới. Giữ nguyên lịch sử cũ. |
| 7. Xác minh và PR | Typecheck BE và FE đạt ngày 21/12. Đã có kết quả cũ của các nhóm test khác. | Chưa có bộ kết quả đồng thời cho HEAD hiện tại. Chưa đo coverage trong đợt này. |

## Kết quả kiểm chứng tại lần rà soát ban đầu

- **Chạy trong lượt này** — `npm run typecheck` trả mã 0. Kiểm tra cấu trúc source, Git, tài liệu Word/Excel, XML và dữ liệu nhúng trong HTML. Không chạy lại các suite tạo dữ liệu QA.
- **Đọc trực tiếp hiện vật local ngày 15/12** — `tests/junit/target/surefire-reports/TEST-com.rms.*.xml` có 10 Job + 10 Auth + 5 HTTP của A, không lỗi, không bỏ qua. Tổng 35 gồm 10 test mẫu B. `reports/e2e/html/index.html` chỉ chứa module-a.spec.ts, 8 đạt, 0 flaky, 0 bỏ qua. Có auth-guard.png, job-closed.png, admin-lock.png và tools.png trong cây reports. `reports/frontend/junit.xml` chỉ chứa 9 test đạt. Các hiện vật được tạo trước thời điểm commit, chưa chứng minh kết quả trên đúng SHA hiện tại.
- **Theo nhật ký và mẫu kết quả cũ** — PostgreSQL QA cổng 55433, API 3000, web 5173, lint/build đạt, Jest identity/company/job 228, Vitest auth/company/admin 39, Maven offline 30 gồm 10 mẫu. Không cộng 9 test XML vào 39 vì có thể trùng. Chưa có bằng chứng tương đương cho toàn bộ admin BE và jobs FE ở lần chạy đó.

## Đối chiếu source tại lần rà soát ban đầu

1. **UC04, BR15/18.** Function2 bao phủ email, mật khẩu 7/8 ký tự, 72/73 byte, role, LOCKED, chưa xác minh, tên trắng và khoảng trắng đầu mật khẩu. Login trả user trong data, test giữ cookie rồi đọc `data.csrfToken` từ GET /api/auth/session. Reset E2E lấy token từ outbox QA. Lần kiểm Mailpit cũ ghi nhận thiếu link verify/reset. Cần tái hiện trước khi kết luận worker hiện tại còn lỗi.
2. **UC11.** Có tạo công ty PENDING, chuẩn hóa mã thuế, lấy lại version khi sửa thành viên và bảo vệ OWNER cuối. Dữ liệu E2E dùng mã sinh riêng. Cần thử đúng đầu vào Lab và xác minh chặn ở API.
3. **UC01, BR03/04.** [Controller](apps/api/src/modules/job/controllers/jobs.controller.ts) có tạo, sửa, publish, close. Function1 kiểm tin hợp lệ, title 9, description 99, headcount 0/101, lương sai, deadline bằng now, trạng thái công ty, địa điểm trắng và headcount 1/100. Chưa chứng minh sửa tin thật và từ chối mở lại. Không thấy DELETE tại controller này. Đối chiếu chữ CRUD với BR04 trước khi đề xuất xóa, tránh tự thêm xóa cứng.
4. **UC05, BB-A09 — thiếu chức năng xác định được.** [JobListPage](apps/web/src/features/jobs/job-list-page.tsx#L54) có chuyển trang, từ khóa, địa điểm và hình thức làm việc. Request dòng 76 cố định pageSize bằng 10. Lương chỉ hiển thị trên thẻ tin. [Adapter](apps/web/src/features/jobs/public-jobs.api.ts) và [DTO](apps/api/src/modules/job/dto/job.dto.ts#L153) nhận salaryMin, salaryMax và pageSize 1–50. Lab yêu cầu đổi kích thước trang và nhắc mức lương trong mô tả.
5. **UC10, BR16.** Có duyệt, đình chỉ, khôi phục, khóa user, bảo vệ ADMIN cuối và kiểm audit. [Adapter admin](apps/web/src/features/admin/api/admin.api.ts) lọc nhiều trang ở FE. Đo số request với dữ liệu lớn trước khi đề xuất thay đổi API. Các sửa lỗi khác gồm reason, status, lương thỏa thuận và lương 0–0, version thành viên, returnTo sai mã hóa và Unicode.
6. **EXT-01..03.** A04 chạy được các trang và một số tương tác. Còn kiểm đủ hai chiều ngôn ngữ, sáu chuyên mục, mobile và tính đúng kết quả MBTI.

| Defect | Đánh giá theo prompt | Việc tiếp theo |
| --- | --- | --- |
| CR-DEF-07 | Đã có cờ tắt mock và test ngắt API công ty. File mock chung vẫn nguyên khối. | Đã kiểm lỗi mạng ở company/job/login/admin; E2E xác nhận hiện lỗi API, không dùng mock. Phần tách file mock chung ngoài phạm vi A. |
| CR-DEF-08 | [publication.rules.ts](apps/api/src/modules/job/rules/publication.rules.ts) đã gom validateText và đặt hằng title, description, location, headcount. | Giữ test sát hai đầu giới hạn khi refactor tiếp. |
| CR-DEF-10 | Đạt phần tách file A. Lab 4 còn yêu cầu phạm vi A–D và hướng dẫn Edge. | Nhóm phụ trách từng module và tài liệu xác nhận phần chung trước khi đóng mã toàn nhóm. |

## Kế hoạch triển khai theo thứ tự

### P0 — Chuẩn bị và gỡ phụ thuộc (môi trường local đã dùng; hai phụ thuộc còn mở)

1. Đã kiểm working tree ở `pr/module-a`, HEAD `2a1ba6e`, không fetch/pull/chuyển nhánh. Không đổi schema nên không chạy lại `db:generate`. QA PostgreSQL `127.0.0.1:55433/recruitment_demo`, API 3000, web 5173 và mock tắt đã dùng cho xác minh; Playwright runner được đặt rõ `DATABASE_URL` về 55433. JUnit live nhận `SEED_DEMO_PASSWORD` trong môi trường tiến trình.
2. **BLOCKED ngoài phạm vi A:** Mailpit nhận thư nhưng worker chưa đưa link verify/reset vào nội dung. E2E đã kiểm reset bằng token outbox, chưa kiểm mở link thư. Điều kiện gỡ là chủ worker sửa template/URL và nghiệm thu link, token dùng một lần, thu hồi session.
3. **Chờ phối hợp tài liệu chung:** đặc tả còn khác SRS COS/Lab về mật khẩu tối thiểu 8 Unicode code point/tối đa 72 byte và mã thuế 1–50. Source A theo lựa chọn đã ghi, nhưng không sửa đặc tả chung trong lượt này. Cần chủ tài liệu đồng bộ trước khi đóng hợp đồng.

### P1 — Hoàn thiện tìm việc và vòng đời tin (hoàn tất trên working tree)

1. Đã thêm pageSize 10/20/50, khoảng lương, tiền tệ, đồng bộ URL/back/forward, giữ lương 0 và xử lý giới hạn; text VI/EN đã có.
2. Vitest kiểm query, reload, back/forward và giới hạn; Playwright đối chiếu 25 tin phù hợp cùng tin draft/closed/expired và kiểm trạng thái công ty bị đình chỉ. E2E đạt.
3. E2E kiểm sửa nháp, sửa trường cho phép sau publish, version cũ, đóng tin và từ chối publish lại. Test Phân hệ A đạt 13/13.

### P2 — Chạy thủ công theo [Lab 1](Docs/Docs&Guides&Tasks_latest/03_Labs/Lab1_BlackBox_TestCases_RMS.xlsx) (đã ghi trạng thái đủ 14 ca)

Đây là kế hoạch ban đầu. Trạng thái mới nhất của từng ca ở bảng Lab 1 trong báo cáo riêng. Dùng http://127.0.0.1:5173 và dữ liệu QA riêng, ghi kết quả thực tế và tách ca bị chặn khỏi ca thất bại.

| Ca | Thao tác và điều kiện đạt |
| --- | --- |
| BB-A01 | Đăng ký CANDIDATE mới. Kiểm 202, thông báo, user và token VERIFY_EMAIL trong DB. |
| BB-A02 | Nhập 7 ký tự và chuỗi tiếng Việt 73 byte. Kiểm lỗi, không tạo user. Đối chứng 8 ký tự và 72 byte. |
| BB-A03 | Thử sai mật khẩu và tài khoản LOCKED đúng mật khẩu. Đối chiếu mã lỗi Lab, không tạo phiên. |
| BB-A04 | Đăng nhập trình duyệt A, reset ở B qua email, tải lại A và thử mật khẩu cũ/mới. |
| BB-A05 | Tạo với ` mst-999 ` trên dữ liệu sạch. Kiểm PENDING và MST-999 trong DB. |
| BB-A06 | Thử gỡ OWNER cuối trên UI và API. Kiểm còn OWNER, sau đó thử chuyển giao hợp lệ. |
| BB-A07 | Công ty APPROVED thử title 9 ký tự, lương đảo, sau đó dùng dữ liệu hợp lệ và kiểm PUBLISHED. |
| BB-A08 | Dùng tin A07, đóng có lý do, kiểm biến mất khỏi tìm kiếm và không thể mở lại. |
| BB-A09 | Dùng thêm tin đang mở, lọc từ khóa, thành phố, REMOTE, lương, đổi pageSize. Kiểm điều kiện công khai ở P1. |
| BB-A10 | Duyệt rồi đình chỉ công ty riêng có tin, kiểm reason, audit và tin bị ẩn. |
| BB-A11 | Khóa user đang đăng nhập, thử request tiếp theo, kiểm từ chối khóa ADMIN cuối. |
| BB-A12 | Đổi VI → EN → VI tại / và /jobs, kiểm menu, nhãn tin, tìm kiếm, reload và localStorage. |
| BB-A13 | Thử cả 6 bộ lọc /blog, mở/đóng bài nổi bật trên desktop và mobile. |
| BB-A14 | Dùng đáp án MBTI có kết quả dự kiến, kiểm nhóm tính cách, ngân hàng câu hỏi và lộ trình Skills. |

### P3 — Xác minh trước PR (đã chạy trên working tree, chưa gộp main)

Các lệnh sau đã chạy từ gốc repo trên cùng working tree. Trước Maven live, nạp `SEED_DEMO_PASSWORD` từ `.env.local-demo`; trước Playwright, đặt `DATABASE_URL` về cổng QA 55433 thay vì cổng mặc định 5432. Lưu report theo từng lượt trước khi chạy lệnh tiếp theo để tránh ghi đè XML.

```powershell
npm run lint
npm run typecheck
npm run build
npx jest --config jest.config.cjs --runInBand "modules/(identity|company|job|admin)/"
npm exec --workspace @rms/web -- vitest run src/features/auth src/features/companies src/features/jobs src/features/admin src/features/blog src/features/tools src/lib/i18n
mvn -f tests/junit/pom.xml test
mvn -f tests/junit/pom.xml test "-Drms.api.enabled=true" "-Drms.api.baseUrl=http://127.0.0.1:3000/api"
node --env-file=.env.local-demo node_modules/@playwright/test/cli.js test tests/e2e/module-a.spec.ts --project=desktop --workers=1
```

Kết quả cuối: lint/typecheck/build đạt; Jest A 265/265; Vitest A 128/128; JUnit offline 30/30 và live 35/35; Playwright 13/13 với DB QA port 55433. Coverage A BE 90,93% dòng/76,53% nhánh, FE 88,53% dòng/75,90% nhánh. Báo cáo Lab và sổ nhóm đã cập nhật. Tất cả 14 ca có trạng thái, nhưng A01 còn khác mã HTTP với Lab và A04 còn blocker worker nên chưa nghiệm thu toàn phân hệ. Không tự push.
