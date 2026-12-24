# Chuyển toàn bộ backend RMS sang Java Spring Boot

**Đề xuất triển khai sau ngày 21/12/2026 • Chưa chuyển runtime.** Mốc khảo sát là working tree `integration/pr-16-19-local`, HEAD `8f45259` có thay đổi chưa commit. Khi bắt đầu phải chốt lại SHA tích hợp và tái kiểm kê. Không lấy kết quả test của nhánh khác làm bằng chứng tương thích.

[Danh mục 87 route có liên kết source](spring-boot-routes.md) · [Đặc tả](project-specification.md) · [Sổ tiến độ](../progress/README.md) · [Phân công nhóm](Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/TEAM_WORK_PLAN.md)

## 1. Quyết định thiết kế đề xuất

Giữ React/Vite, URL công khai, PostgreSQL 17.6, dữ liệu, kho CV, SMTP và Jitsi. Viết song song Java trong monorepo, kiểm thử trên bản sao cách ly, chuyển cả API và worker trong một cửa sổ bảo trì. Cách này tránh việc hai hệ thống cùng xử lý một đơn ứng tuyển hoặc gửi hai email. Đổi lại, cần duy trì hai bộ build trong giai đoạn đối chiếu và có thời gian ngừng ghi ngắn. Nếu không được phép ngừng ghi, phải thiết kế lại bước chuyển trước khi triển khai.

Dùng Java 21, Maven Wrapper, Spring Boot MVC, Security, Validation, JDBC, Flyway, Actuator và JUnit với Testcontainers PostgreSQL. Chốt phiên bản Spring Boot còn được hỗ trợ và tương thích JDK, driver, Flyway khi mở PR nền tảng. Giữ riêng môi trường Java của Lab tại `tests/junit`. Chọn JDBC để kiểm soát SQL, khóa và truy vấn báo cáo. Không bật tự sinh DDL. Không thêm queue ngoài PostgreSQL.

| Đường dẫn dự kiến | Trách nhiệm |
|---|---|
| `backend/pom.xml`, `backend/mvnw.cmd` | Quản lý dependency, compiler, Surefire, Failsafe, JaCoCo |
| `backend/core/src/main/java/vn/rms/<domain>` | Theo từng miền bên dưới, tách rule thuần, use case, cổng repository và tích hợp. Mỗi lệnh ghi có một biên giao dịch |
| `backend/adapters` | JDBC, mapper, clock, mail, storage, video, khóa và migration SQL |
| `backend/api` | Boot HTTP, filter, controller, DTO, ánh xạ lỗi và cấu hình. Không bật scheduler |
| `backend/worker` | Boot không mở HTTP công khai, chạy vòng xử lý nền, dùng chung core và adapters |
| `tests/parity` | Bộ gọi HTTP độc lập truyền base URL, cookie jar, đồng hồ và fixture, xuất diff đã ẩn dữ liệu nhạy cảm |

Quan hệ phụ thuộc là API và worker dùng core cùng adapters, adapters triển khai interface của core. Không gọi HTTP nội bộ giữa các miền. Không truyền entity DB trực tiếp ra JSON. Giữ `libs/contracts` và `contracts/` cho web, kiểm kê mọi import từ `libs/platform` trước khi dọn Node. Phạm vi cuối gồm cả migration, seed, tác vụ vận hành và CI backend. Node vẫn dùng cho web và Playwright.

## 2. Thứ tự thực hiện và giao việc

Ước lượng sơ bộ theo **ngày công**, gồm test và review, cần hiệu chỉnh sau lát cắt đầu tiên. Mỗi dòng là một nhóm PR. Mỗi PR phải có test đỏ trên phần còn thiếu, bản port, bằng chứng so sánh và người khác review. Nhóm A–D theo phân công hiện có, trưởng nhóm QA giữ ma trận và điều phối. Nhóm chọn một BE phụ trách nền tảng xuyên suốt.

| PR | Phụ trách | Phụ thuộc | Bàn giao và điều kiện qua bước | Công |
|---|---|---|---|---|
| P0 | QA + A–D | SHA chốt | Đường chuẩn HTTP, DB, worker và danh sách sai khác có chủ xử lý | 3–5 |
| P1 | BE nền tảng | P0 | Hai JAR, DB mới và DB nâng cấp, CI, chạy xuyên suốt GET skills R81 | 4–6 |
| P2 | A + nền tảng | P1 | HTTP chung, auth R57–64, phiên dùng qua lại, audit và outbox ghi được trong cùng giao dịch | 4–6 |
| P3 | A | P2 | R01–10, R27–35, R73–80, kiểm tra tích hợp lệnh hủy lịch admin sau P5 | 5–8 |
| P4 | B | P2, dữ liệu công ty và tin | R11–20, R22–26, R36–46, kiểm tra rút đơn có lịch sau P5 | 7–10 |
| P5 | C | P2, fixture đơn P4 | R65–72, lifecycle dùng chung, hết hạn và đối soát | 5–8 |
| P6 | D | P2, P4–5 cho phần kết quả | R21, R47–56, R82–87, consumer, mail, báo cáo và phát lại sự kiện | 6–9 |
| P7 | QA + A–D | P3–6 | So sánh toàn hệ thống, tải, lỗi giữa chừng, diễn tập chuyển và quay lui | 4–7 |
| P8 | BE nền tảng + QA | P7 | Chuyển runtime, theo dõi, tách PR dọn Nest/Prisma khi hết hạn quay lui | 2–4 |

Tổng 40–63 ngày công, chưa tính sửa lỗi nghiệp vụ phát hiện ngoài phạm vi. Sau P2 có thể làm song song bằng fixture đã thống nhất. B sở hữu chuyển trạng thái đơn, C sở hữu lịch, D gọi hai cổng này khi chấm và chốt kết quả. A gọi cổng C khi hủy bảo mật. D chốt schema sự kiện cùng B/C tại P2. Không nghiệm thu tích hợp bằng cổng giả.

## 3. P0 — Đóng băng hành vi cần giữ

**Kết quả P0 ngày 21/12/2026.** Jest unit đạt 515/515 với coverage 87,35% dòng và 77,30% nhánh. Jest integration đạt 135/135 sau khi dùng mapped port PostgreSQL 55433 của Compose, contract đạt 25/25. Lần chạy integration đầu tiên dùng port 5432 trong `.env.test` và không xác thực được. Chưa chạy baseline Playwright E2E/Lab JUnit live. Hai lần gọi GET skills trực tiếp trả HTTP 200 nhưng dữ liệu khác số lượng vì trỏ vào hai DB khác nhau, chưa kết luận parity. Các route Java R57–R64 đã port và có 7 integration tests auth trên PostgreSQL Testcontainers; chưa so cùng fixture Nest, chưa có mail worker Java.

1. Lưu SHA, cấu hình đã che bí mật, phiên bản DB, timezone, danh sách migration và dữ liệu seed. Dựng môi trường cách ly theo [hướng dẫn](Docs&Guides&Tasks_latest/00_Installation_Guide/INSTALLATION_GUIDE.md). Chạy `npm run test:unit:ci`, `npm run test:integration:ci`, `npm run test:contract:ci`, `npm run test:web:ci`, JUnit live và `npm run test:e2e` với `VITE_ENABLE_DEMO_MOCKS=false`. Ghi cả lỗi, skip và cấu hình thực dùng.
2. So route thực đăng ký từ [AppModule](../apps/api/src/app.module.ts) và bootstrap với danh mục tĩnh, `contracts/openapi`, schema, fixture, client web, proxy và script. Tìm cả middleware, URL tải ký, callback và job ngoài controller. Bổ sung mọi mục phát hiện. Ghi rõ tính năng chỉ ở FE như trang nội dung nếu không gọi API.
3. Cho mỗi Rxx ghi UC/FR/BR, TC/EC hoặc BB/WB áp dụng, role, tenant, tiền điều kiện, method, URL, query lặp, body, header, cookie, phản hồi và thay đổi DB/file/event. Mỗi route có ca thành công, đầu vào sai, truy cập sai nếu có bảo vệ, tình huống dữ liệu thiếu hoặc xung đột nếu áp dụng. Ghi lý do nếu không áp dụng.
4. Khi SRS, test và runtime lệch, lưu cả ba, ví dụ BB-A01 có ghi nhận 201/202 trong sổ. Tái hiện ở SHA chốt. Giữ hành vi đang dùng làm chuẩn chuyển đổi, đưa sửa nghiệp vụ sang PR riêng đã thống nhất. Lỗi phân quyền hay rò dữ liệu chặn phát hành tới khi giải quyết. Không biến mock, fallback, test offline hoặc endpoint mới trên giấy thành tính năng đã chạy.
5. Tạo snapshot sạch cho từng bộ test. Hai DB, bucket/thư mục, hộp thư thử và video adapter độc lập. Chạy cùng chuỗi request theo vai trò, ánh xạ UUID bằng khóa logic, cố định clock, so độ dài TTL và thứ tự thời gian. Không bỏ qua trường động toàn cục. So cả số lần ghi, trạng thái sau lỗi và số email. Không phát lại request ghi trên dữ liệu thật.

## 4. P1–P2 — Nền tảng và tương thích dữ liệu

### PostgreSQL

- Lập từ điển cho 25 model trong [schema](../prisma/schema.prisma) và 6 [migration SQL](../prisma/migrations). Đối chiếu tên thật, enum, null, UUID, kiểu tiền, timestamp, default, FK, cascade, unique có điều kiện, index và các giá trị Prisma tự đặt như thời điểm cập nhật. Dùng BigDecimal cho tiền, Instant cho thời điểm tuyệt đối, chuyển múi giờ tại đúng ranh giới thống kê. Khớp kiểu JSON số hoặc chuỗi với fixture.
- Đóng băng Prisma tại mốc bàn giao. Trên DB rỗng, chạy lại lịch sử bằng Prisma để tạo DB chuẩn. Tạo V1 Flyway tương đương từ SQL đã review, giữ thứ tự, quyền extension và dữ liệu backfill. So schema-only dump đã chuẩn hóa cùng dữ liệu mẫu giữa hai cách dựng. Trên DB có sẵn, chỉ baseline tại 1 sau khi kiểm tra lịch sử, drift và backup phục hồi được. Không chạy lại V1, không bật baseline tự động. Giữ bảng lịch sử Prisma. Từ V2 chỉ Flyway ghi schema qua một job riêng.
- Kiểm tra pgcrypto, btree_gist, exclusion `ex_user_time`, bất biến application/CV, history và audit append-only bằng SQL âm. Port [seed](../prisma/seed.ts) sang lệnh Java chỉ dành môi trường thử, đối chiếu sau hai lần chạy. Kiểm kê `scripts/database`, harness reset, import và bằng chứng CI. Chặn reset ngoài DB test.
- Mỗi use case ghi chạy trong một transaction Spring qua service bean. So phiên bản trong điều kiện UPDATE, kiểm tra số dòng, giữ thứ tự khóa như source. Ghi history, audit, outbox và kết quả idempotency cùng giao dịch nếu thuộc lệnh. Map SQLSTATE và tên constraint sang đúng mã lỗi hiện hữu. Kiểm tra rollback bằng lỗi chèn giữa các lần ghi. Không retry mù lệnh có tác dụng ngoài DB.

### HTTP và bảo mật

- Port [configure-api](../apps/api/src/common/bootstrap/configure-api.ts) theo thứ tự xử lý quan sát được. Giữ prefix /api, CORS preflight, Origin → Session → CSRF, route public, header an toàn, trace, giới hạn body, DTO transform/whitelist, UUID v4, quy tắc trim Unicode. Cấu hình Security trả JSON thay vì redirect. Tránh tạo thêm JSESSIONID. Kiểm tra lỗi xảy ra trước controller và lỗi validation nhiều trường.
- Sao chép chính xác status, mã lỗi, field errors, meta phân trang, null và trường bị lược bỏ. Chỉ bọc data một lần, giữ 204 trống, binary và Content-Disposition. Kiểm thử riêng PATCH bỏ trường, truyền null, rỗng và false. R81 là lát cắt xác nhận truy vấn, filter, serialization và CI trước khi nhân rộng.
- Giữ bcrypt tương thích bcryptjs, token hex và SHA-256 UTF-8, CSRF HMAC theo sessionId, header x-csrf-token, tên/path/domain/SameSite/Secure/HttpOnly và thời hạn cookie theo môi trường. Dùng cùng secret qua kho cấu hình, không ghi token vào log. Kiểm thử đăng ký, xác minh, gửi lại, đăng nhập, session, quên/đặt lại mật khẩu, logout, khóa tài khoản, token đã dùng và hết hạn. Tạo phiên bên Nest rồi ghi bên Java, làm chiều ngược lại và kiểm tra thu hồi.
- Với Idempotency-Key, chốt phạm vi khóa, fingerprint, canonical JSON, thời hạn, phản hồi replay và lỗi khác payload từ source. Chạy hai yêu cầu đồng thời và replay chéo runtime. Không để client retry sinh thêm đơn hoặc sự kiện.

## 5. P3–P6 — Checklist triển khai theo phân hệ

### A · Công ty, tin và quản trị

1. Port truy vấn công ty, tạo, cập nhật, gửi duyệt lại. Tách role tài khoản và quyền membership theo công ty. Kiểm tra mã số thuế, chuẩn hóa tiếng Việt, trùng dữ liệu, trạng thái kiểm duyệt và tài khoản bị khóa.
2. Port danh sách, thêm, sửa thành viên, chuyển OWNER và khôi phục chủ sở hữu. Khóa bản ghi liên quan, thử hai chuyển giao đồng thời. Đối chiếu quyền của chủ cũ ngay trên phiên đang mở và lịch sử audit.
3. Port danh mục kỹ năng, tin theo công ty, tin công khai, tạo, sửa, đăng và đóng. So bộ lọc kết hợp, mức lương, deadline, sort khi bằng nhau, trang cuối, trạng thái hiển thị với khách và người tuyển dụng. Chạy đua đóng tin với nộp đơn.
4. Đối chiếu toàn bộ thao tác admin trên user, công ty, danh sách chủ hợp lệ, tin và security-cancel. Thử truy cập chéo tenant bằng ID thật. Kiểm tra ẩn dữ liệu, lý do thao tác, giải phóng lịch và audit.

### B · Hồ sơ, CV và ứng tuyển

1. Port profile, danh sách kỹ năng, saved jobs. Đối chiếu hồ sơ cũ sau backfill, PUT/DELETE lặp, tin đã đóng, phân trang và quyền sở hữu.
2. Giữ cả hai họ URL candidate/cvs và cv. Port multipart và quy trình khởi tạo → PUT nội dung → complete, tải trực tiếp, URL ký và xóa. Kiểm tra giới hạn byte đúng biên, PDF giả, tên Unicode, checksum, stream, thời hạn chữ ký và truy cập chéo. So byte tải lại và metadata.
3. Ánh xạ [storage](../libs/platform/storage) local và S3, key, vùng cách ly, quyền đọc và cách ký. Kiểm kê đường dẫn tạm trên máy Nest trước chuyển. Gắn cùng volume bền vững hoặc sao chép có manifest checksum và đồng bộ phần phát sinh khi khóa ghi. Kiểm tra URL ký cũ trên Java và ngược lại. Nếu ghi object thành công nhưng DB lỗi, đối soát object mồ côi, không xóa file đang được tham chiếu.
4. Lập bảng trạng thái từ service cho nộp, xem, lịch sử, review, rút, yêu cầu đổi CV, xem yêu cầu chờ, duyệt và từ chối. Mỗi dòng ghi actor, trạng thái nguồn, version, điều kiện tin/CV, đích, history, sự kiện và lỗi. Thử đổi CV sau khi nộp, hai lần duyệt, rút đồng thời chốt kết quả. Kiểm tra snapshot bất biến và không còn giữ chỗ sai sau rollback.

### C · Lịch và video

1. Port danh sách theo đơn, danh sách cá nhân, chi tiết, đề xuất, phản hồi, đổi, hủy và join. Chốt cách tính thời gian, ranh giới khoảng giữ chỗ, participant, trạng thái đơn và quyền từng người. Kiểm thử hai phiên tranh cùng người cùng giờ, hai lịch liền kề và đổi lịch thất bại vẫn giữ lịch cũ.
2. Dùng cùng cổng lifecycle cho rút đơn, hủy bảo mật và hết hạn. Giao dịch cập nhật lịch, reservation, history và outbox theo hành vi gốc. Thử phản hồi đúng lúc worker hết hạn bằng hai transaction có điểm đồng bộ.
3. Port [Jitsi](../libs/platform/video) theo cấu hình domain, room, claim, TTL, quyền moderator và thu hồi. Test trước/trong/sau cửa sổ join, TTL bằng 0, người ngoài, lịch bị hủy và lỗi provider. So claim đã giải mã trong test, không lưu token thật.

### D · Đánh giá, kết quả, thông báo và thống kê

1. Port context, attendance, đọc/ghi đánh giá, hoàn tất, no-show, danh sách đánh giá theo đơn, mark-interviewed, preview và công bố. Test người chấm sai, điểm biên, thiếu đánh giá, lý do từ chối, ghi đè version cũ và hai lần công bố. Preview không làm đổi DB. Kiểm tra nội dung nội bộ không lộ cho ứng viên.
2. Đối chiếu danh sách thông báo, đánh dấu đọc, audit, tra cứu sự kiện, chi tiết và retry theo quyền. Test retry khi sự kiện đang có lease và replay khi đã gửi. So recipient, payload, thứ tự, số chưa đọc nếu có và dữ liệu được che.
3. Với statistics, giữ from/to ISO có timezone, companyId/jobId, phạm vi actor. So tập ID gốc trước khi so tổng, mẫu số, làm tròn, khoảng trống và ranh giới ngày. Fixture có một đơn nhiều lịch và nhiều evaluation để phát hiện đếm trùng.

### Worker dùng chung

- Bám [vòng chạy](../apps/worker/src/main.ts) và [cấu hình](../apps/worker/src/config/worker.config.ts). Chạy tuần tự dispatch outbox → gửi email → hết hạn đề xuất → đối soát reservation, nghỉ 5 giây sau tick. Batch outbox/mail 20, lease 120 giây, cấu hình heartbeat 30 giây. Kiểm tra job nào thực sự gia hạn lease. Giữ hành vi khi một bước lỗi và khi dừng tiến trình.
- Port [registry](../apps/worker/src/consumers/event-consumer.registry.ts) cho interview.proposed, interview.confirmed, interview.cancelled, interview.room_revoke_requested, application.result_published, auth.verification_requested, auth.password_reset_requested. Đối chiếu thêm mọi producer với consumer, event không biết, payload cũ và schema trong contracts/events.
- Kiểm tra cách claim, fencing theo chủ lease, backoff, giới hạn retry và trạng thái cuối từ repository. Chạy hai worker Java trên DB thử, giết một tiến trình sau claim, sau ghi notification và sau SMTP nhận nhưng trước ACK. Đối soát Message-ID và delivery trước khi phát lại ca không rõ kết quả. SMTP có thể gửi trùng ở cửa sổ này. Ghi rõ cách xử lý thủ công và bằng chứng, không cam kết exactly-once.

## 6. P7 — Cổng nghiệm thu

| Tầng | Thực hiện | Điều kiện đạt |
|---|---|---|
| Unit | Ánh xạ Jest rule sang JUnit parameterized, bảng trạng thái, clock cố định | Từng rule có ca đúng, sai và biên. Đo JaCoCo theo ngưỡng CI áp dụng, không cộng chung coverage hai ngôn ngữ |
| Integration | PostgreSQL thật qua Testcontainers, migration rỗng/nâng cấp, SMTP thử, local/S3, adapter Jitsi | Kiểm chứng khóa, trigger, rollback, lỗi mạng và dữ liệu cũ. Có smoke trên môi trường tích hợp cho provider |
| HTTP | Chạy cùng fixture hai lần, Nest tại 3000 và Java tại 3100 trên DB riêng | 100% route đã chốt có bằng chứng, không có sai khác chưa xử lý về status, header, body, quyền, DB, file hoặc event |
| UI và Lab | Cùng bản web, đổi proxy, tắt mock, JUnit live và Playwright A–D | Không skip luồng bắt buộc. Kiểm tra email xác minh, tải CV, join, kết quả và dashboard bằng tài khoản thật của môi trường thử |
| Vận hành | Cùng tài nguyên, dữ liệu, số kết nối và kịch bản tải, chạy lặp sau warm-up | Chốt ngưỡng theo baseline P0 trước khi đo Java. So p95, lỗi 5xx, lock wait, pool, heap, tuổi event lâu nhất, thời gian giải phóng lịch và thời gian quay lui |

**Kịch bản xuyên suốt bắt buộc** — Đăng ký và xác minh hai vai trò → duyệt công ty → đăng tin → lưu tin → tải CV → nộp và đổi CV → duyệt → lên lịch, đổi giờ, xác nhận và join → điểm danh, đánh giá, công bố → đọc thông báo, nhận thư, kiểm tra audit và thống kê. Tách nhánh rút, từ chối, no-show, hủy bảo mật và hết hạn từ cùng snapshot.

Lệnh dự kiến sau khi tạo backend, chạy từ gốc trên PowerShell. Chạy JUnit lần nữa với port 3000. Kiểm tra cấu hình Playwright không tự khởi động Nest khi đang thử Java.

~~~powershell
.\backend\mvnw.cmd -f backend/pom.xml clean verify
mvn -f tests/junit/pom.xml test "-Drms.api.enabled=true" "-Drms.api.baseUrl=http://127.0.0.1:3100/api"
$env:VITE_ENABLE_DEMO_MOCKS="false"
npm run test:web:ci
npm run test:e2e
~~~

CI giữ job Nest làm đối chứng đến P8. Tách các suite import trực tiếp Nest/Prisma khỏi suite HTTP. Chuyển từng assertion sang Java hoặc HTTP trước khi bỏ job cũ. Lưu report Surefire/Failsafe, JaCoCo, diff đã che dữ liệu, Playwright trace đã kiểm tra bí mật và SHA. Theo AGENTS, chỉ ghi kết quả Lab thực chạy vào result_template.md từng module, giữ nguyên Word/Excel chung. Cập nhật progress và đặc tả khi có thay đổi contract.

## 7. P8 — Chuyển và quay lui

1. **Trước chuyển** — QA ký ma trận, BE kiểm tra restore trên bản sao, thời gian bảo trì và ngưỡng dừng. Chuẩn bị image Nest cũ, hai JAR, secrets tương thích, pool tổng API + worker, health nội bộ, dashboard và lệnh đổi upstream đã diễn tập. Cấm DDL phá tương thích trong cửa sổ quay lui.
2. **Khóa ghi** — Đưa ingress vào bảo trì, chờ request đang xử lý xong, dừng worker Nest sau tick, kiểm tra lease và thư chưa rõ ACK. Chụp backup, manifest file, số bản ghi, trạng thái queue và mốc thời gian. Nếu không giải thích được chênh lệch, mở lại Nest và hoãn chuyển.
3. **Chuyển** — Chạy job Flyway đã duyệt, khởi động API Java nội bộ với worker tắt. Kiểm tra phiên cũ, tìm tin, tải CV cũ, báo cáo và một giao dịch thử có kiểm soát. Đổi upstream giữ URL/cookie. Bật duy nhất worker Java, theo dõi một chu kỳ đầy đủ, kiểm tra backlog rồi mở lại lưu lượng.
4. **Quay lui ngay** nếu sai quyền, mất dữ liệu, ghi lặp, phiên cũ hỏng diện rộng, lịch trùng hoặc vượt ngưỡng P7. Khóa ghi, dừng Java và chờ lease, lưu diff, đối soát lệnh và email đã phát. Khởi động Nest trên DB và kho file hiện tại đã kiểm tra đọc được dữ liệu Java, đổi upstream, bật một worker Nest, smoke rồi mở ghi. Không phục hồi đè snapshot làm mất giao dịch mới. Nếu dữ liệu hỏng, giữ bảo trì, phục hồi sang bản riêng và đối soát delta trước khi mở.
5. **Kết thúc** — Đề xuất theo dõi ít nhất 48 giờ và đủ một chu kỳ hết hạn/retry dài nhất. Chỉ dọn sau khi QA xác nhận. Thay script dev/build/start, Docker/Compose, CI, env mẫu, seed, runbook, README và hướng dẫn cài đặt. Xóa apps/api, apps/worker và dependency Prisma/Nest bằng PR riêng sau khi quét mọi import, giữ lịch sử SQL và contract web cần. Thử clone sạch, dựng DB, seed, chạy API và worker không cần Node, rồi chạy lại web và Lab.

**Triển khai đang diễn ra** theo thứ tự P0–P8 trên nhánh tích hợp local, chưa thay NestJS runtime. R81 đã có smoke MockMvc, R57–R64 đã có lát cắt auth nhưng chưa đạt parity vì chưa chạy hai runtime trên cùng fixture. Tiếp tục giữ Jest làm đối chứng đến P8, chỉ gỡ sau khi các suite backend đã được chuyển và đối chiếu.
