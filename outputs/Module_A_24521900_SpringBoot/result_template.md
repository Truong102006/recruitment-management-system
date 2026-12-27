# Kết quả kiểm thử Phân hệ A — Tô Quang Trường (24521900)

## Nghiệm thu Spring Boot ngày 24/12/2026 — IN_PROGRESS

**Tô Quang Trường · 24521900 · Nhóm 4 SE113**
Nhánh `feat/module-a-spring-qa`, nền `52ebadd` và thay đổi chưa commit. PR #16 thuộc lịch sử main. Các kết quả dưới đây được chạy lại trên bản Java. Bản ghi cũ được lưu riêng ở cuối.

**Môi trường** Java 21, Maven 3.9.11, Spring Boot API 3000, Java Worker, Mailpit 8025, PostgreSQL 17.6 trên loopback 55435, Flyway 7 migration, React 5173. Dữ liệu từ `scripts/database/seed-role-demo.mjs`. Tắt `VITE_ENABLE_DEMO_MOCKS`. Prisma chỉ phục vụ fixture và đối chiếu DB trong test. Không thao tác DB cloud.

### 1. Lab 1 — Black-box

**13 Pass, 1 Fail theo mẫu**. Chạy Chromium desktop qua Playwright với thao tác giao diện, API và DB hỗ trợ. Đây là kiểm thử trình duyệt có tự động hóa. Chưa có lượt kiểm tay độc lập bởi thành viên. Ảnh trong `Evidence/Screenshots/BB-A*.png` của bộ cá nhân.

| Mã | Kết quả | Quan sát thực tế |
|---|---|---|
| BB-A01 | Fail theo Lab | Đăng ký mới 201, có thông báo thành công, nhận thư xác minh và đăng nhập được sau xác minh. Mẫu đòi 202. JUnit xác nhận 202 cho email trùng. DEF-A-12. |
| BB-A02 | Pass | UI chặn 7 ký tự và 73 byte UTF-8. JUnit kiểm 400 cho dữ liệu sai. |
| BB-A03 | Pass | Candidate sai mật khẩu và LOCKED đều 401, cùng thông báo chung và không có phiên. |
| BB-A04 | Pass | Hai ngữ cảnh trình duyệt. Mở link reset Mailpit, đổi mật khẩu, session cũ 401, reload hồ sơ về login, mật khẩu mới đăng nhập được. |
| BB-A05 | Pass | Dùng mã QA duy nhất thay MST-999 để chạy lặp. Chuẩn hóa chữ hoa và khoảng trắng, PENDING và đúng một OWNER là người tạo trong DB. |
| BB-A06 | Pass | Chặn vô hiệu OWNER duy nhất, kiểm chuyển OWNER, điều khiển quản lý biến mất và chuyển trả quyền. |
| BB-A07 | Pass | UI chặn tiêu đề 9 ký tự, tạo và sửa nháp, công bố tin hợp lệ. API từ chối lương đảo, kiểm phiên bản cũ và trường cố định. |
| BB-A08 | Pass | Đóng có lý do. Công bố lại và sửa tin CLOSED đều 409. |
| BB-A09 | Pass | Lọc dữ liệu QA, 25 tin đủ điều kiện chia 20 và 5. Kiểm loại tin ẩn, kết hợp A10 và các truy vấn biên. |
| BB-A10 | Pass | Duyệt, đình chỉ, tin biến mất khỏi tìm kiếm, khôi phục và đối chiếu audit. Dữ liệu ban đầu bằng fixture. |
| BB-A11 | Pass | Khóa user đang đăng nhập, phiên cũ 401, từ chối khóa ADMIN cuối với 409. |
| BB-A12 | Pass | Đổi VI sang EN, tải lại /jobs vẫn EN và chuyển lại VI. |
| BB-A13 | Pass | Kiểm sáu chuyên mục, mở và đóng bài ở desktop và 390 px. |
| BB-A14 | Pass | MBTI chọn A cho ESTJ, kiểm câu hỏi Frontend và lộ trình Frontend Engineer. |

### 2. Lab 2 và 3A — Java, JUnit và API

| Bộ kiểm thử | Kết quả | Bằng chứng |
|---|---|---|
| Function1, JobPublicationRulesTest | 10/10, UTCID01–10 | Evidence/JUnit/TEST-com.rms.rules.JobPublicationRulesTest.xml |
| Function2, AuthRulesTest | 10/10, UTCID01–10 | Evidence/JUnit/TEST-com.rms.rules.AuthRulesTest.xml |
| ModuleAApiTest | 5/5 live, gồm 201/202 và CSRF ở session.data.csrfToken | Evidence/JUnit/TEST-com.rms.api.ModuleAApiTest.xml |
| Java backend A | 29/29 gồm 6 Admin, 2 Company, 7 Auth, 3 IdentityInputRules, 7 Jobs, 3 JobRules và 1 EmailDeliverySender | Evidence/SpringBoot/ |
| Maven toàn backend | 63 đạt, 0 lỗi, 1 S3 CV bị bỏ qua do RMS_MINIO_TESTS chưa bật | Evidence/final-verify.txt |
| JUnit Lab toàn nhóm | Offline 80/80. Lượt live toàn nhóm 85/92, A đạt 25/25 khi chạy riêng | Evidence/offline3.txt, live2.txt, finallive.txt |

B và C lần lượt gặp đăng nhập 401 và thiếu ứng viên SHORTLISTED. D thiếu biến fixture. Không sửa test hoặc dữ liệu của các phân hệ khác. XML gốc ở `tests/junit/target/surefire-reports/` và `backend/*/target/surefire-reports/`. Bản chia sẻ bỏ properties môi trường và log console.

### 3. Lab 3B — Playwright và kiểm tra hồi quy

- `tests/e2e/module-a.spec.ts` đạt **18/18** desktop, gồm 16 ca trình duyệt và 2 ca bổ sung về truy vấn, request và phân quyền. E2E-A01..04 đều đạt. Tìm kiếm admin với 500 công ty QA dùng 11 request trong 1.118 ms ở lượt cuối. Đây là một phép đo local.
- Mở `Evidence/Playwright/index.html` hoặc `reports/e2e/html/index.html`. XML Playwright ở `reports/e2e/junit.xml`. Báo cáo phụ `auth-roles.spec.ts` đạt 8/9, lỗi dọn dữ liệu xem ST-A-J03.
- Vitest 20 file, 136/136. FE A 9.985/10.941 dòng (91,26%), 949/1.238 nhánh (76,65%). Gồm auth, admin, companies, jobs, blog, tools và i18n. Lint, typecheck và build đạt. Jest TypeScript cũ đạt 265/265 cho A, chỉ dùng đối chiếu.
- JaCoCo A gộp Maven và API chạy thật bằng dữ liệu thực thi cùng phiên bản lớp, 2.004/2.266 dòng (88,44%), 926/1.282 nhánh (72,23%). Phạm vi là các package identity, company, jobs, admin trong core/adapters/api và EmailDeliverySender, AuthTokenEnvelopeDecryptor của worker. Xem `Evidence/coverage-A.csv`. Không suy ra coverage toàn repo hoặc 100% C3.

### 4. Lab 4 — Defect và retest

| Mã | Phát hiện | Kết quả |
|---|---|---|
| DEF-A-12 | Lab 1 ô D10 yêu cầu 202. Đặc tả API tại Docs/project-specification.md dòng 3074 quy định 201 mới, 202 trùng. | Open. Nhóm cần thống nhất expected. Không đổi API hay mẫu chung. |
| ST-A-J01 | Hai constructor khiến Spring không khởi tạo EmailDeliverySender. | Fixed. Giữ một constructor. Worker verify, email xác minh và reset qua Mailpit đều đạt. |
| ST-A-J02 | Trang thống kê Admin chưa có route. | Fixed. Menu /admin/statistics, real API 200 và bảng UI25 đạt. |
| ST-A-J03 | auth-roles.spec.ts xóa outbox_event trước email_delivery, lỗi khóa ngoại tại afterAll. | Open. Suite dùng chung ngoài danh sách file test được sửa. Cần chủ suite dọn bản ghi phụ thuộc trước trong transaction. |
| UT-A-J01 | R10 luôn trả PENDING dù lịch PROPOSED đã thu hồi. | Fixed. Kiểm 2 trạng thái, giải phóng reservation, audit, outbox và từ chối cập nhật cũ. |
| UT-A-J02 | Lý do đóng tin quá dài bị báo lỗi bỏ trống. | Fixed. JobRulesTest kiểm 500/501 ký tự. |
| UT-A-J03 | AuthRules thiếu giới hạn email 254 và xử lý ký tự trắng Unicode. | Fixed. Đồng bộ Java API và Lab, kiểm cả biên UTF-8. |

### 5. Static testing và Code Review

| Mã | Bằng chứng |
|---|---|
| CR-DEF-07 | Đạt trong phạm vi QA. Tắt mock, ngắt API company, job, login và admin đều hiển thị lỗi. Giữ nguyên kho mock chung. |
| CR-DEF-08 | Đã đặt tên giới hạn trong JobRules.java và dùng helper validateText. Kiểm cả draft, publish, update và close. |
| CR-DEF-10 | Có module-a..d.spec.ts và hướng dẫn msedge trong INSTALLATION_GUIDE.md. Đã chạy riêng A. |
| CR-A-J01..05 | Năm phát hiện mới tương ứng ST-A-J01, UT-A-J01, ST-A-J02, UT-A-J02, UT-A-J03. Xem Code_Review_CleanCode dòng 14–18 bản cá nhân. |

**Bộ cá nhân** ở `outputs/Module_A_24521900_SpringBoot/`. Giữ nguyên Word và Excel chung. Hai mục Open ở trên ngăn kết luận hoàn thành 100%.

