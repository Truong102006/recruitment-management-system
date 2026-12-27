# Kết quả Kiểm thử — Phân hệ D (Hồ Đình Phước Thịnh — MSSV: 24521679)

## Kiểm tra sau sửa ngày 27/12/2026, 21:06–21:18 (Asia/Saigon)

**Đã khắc phục bốn lỗi của lượt 20:36 trên nhánh local `feat/module-d`**, nền `090d206`. Mục 20:36 bên dưới giữ lại kết quả trước sửa. Chưa xác nhận tích hợp main hoặc đo lại coverage.

Đối chiếu Lab 4 trên nhánh này. UT-DEF-05 theo dõi R53–R56, ST-DEF-03 theo dõi UI23. ST-DEF-04 ghi nhận thư thiếu quyết định, ST-DEF-05 ghi nhận lỗi xử lý thông báo dài. Cả bốn mục đã đóng sau kiểm tra.

| Phạm vi | Bằng chứng sau sửa |
| --- | --- |
| UC13, R53 và R54 | Recruiter đọc phiếu được 200, ứng viên và người ngoài công ty nhận 404. Chốt hồ sơ đã HIRED trả 409. Testcontainers kiểm thêm thiếu phiếu, phiên bản cũ, chuyển INTERVIEWED thành công, tăng phiên bản và không ghi trùng lịch sử. |
| UC09/15, BB-D08 | Kiểm 7 hồ sơ Spring và 8 hồ sơ NestJS trong Mailpit. Mỗi hồ sơ có một thông báo, một bản ghi gửi thành công và một thư chứa quyết định cùng toàn văn công khai. Không thấy điểm, lý do riêng hoặc ID giao nhận trong nội dung. |
| Giới hạn thông điệp | Công bố và gửi lại tại 1.000, 1.001 (có emoji) và 3.000 điểm mã đều trả 200. 3.001 trả 400. Thông báo dài giữ 999 điểm mã rồi thêm …, email giữ toàn văn. |
| UC16, BR19 | Recruiter đúng công ty xem 366 ngày được 200, 367 hoặc 0 ngày nhận 400. Người ngoài công ty xem 366 ngày nhận 404. Khi vừa sai phạm vi vừa sai khoảng ngày, Spring trả 400, NestJS trả 404. Không trả dữ liệu. Chưa có quy định ưu tiên cho hai lỗi đồng thời. |
| JUnit và Maven | Spring HTTP ModuleDApiTest 5/5 (trước sửa 4/5). Maven Java 28/28 trong 8 lớp chọn lọc, gồm 2 core, 16 API, 10 worker. NestJS JUnit 25/25 tính theo log ba lớp của lần chạy này, bỏ XML cũ. |
| Playwright desktop, không mock | Mỗi backend đạt HIRED 6/6 và REJECTED 6/6 với dữ liệu riêng, gồm UI22–25 và NO_SHOW. Không cộng các lần chạy lại. Jest 43/43 và Vitest 30/30 gồm cả test liên quan ngoài D. |

Dùng `verify-rms` với d2106 (NestJS), ds2106 (Spring lần đầu) và df2115 (Spring sau khi đồng bộ dấu …). NestJS ban đầu quá 30 giây ở NO_SHOW, chạy lại trực tiếp spec với timeout 90 giây. Kiểm thư lần đầu gặp giới hạn đăng nhập 429. Sau khi đăng nhập được, phép so sánh 1.000 ký tự đầu không khớp quy tắc thêm dấu … của NestJS. Đã kiểm lại cùng dữ liệu theo quy tắc trong PrismaNotificationRepository và chạy Spring lần cuối trên DB mới.

Bằng chứng local tại `reports/dfix2106/`. Xem `nest/junit.log`, `nest/initial.log`, `nest/mail.log` (lần so sánh trước), `nest/recheck.log`, `jest.log`, `vitest.log`, `final/maven.log`, `final/spring/junit.log` và `final/spring/mail.log`. Hai thư mục `nest/` và `final/spring/` chứa HIRED.xml, REJECTED.xml và probe.log. Chỉ dùng Mailpit tạm, chưa kiểm hệ thống gửi thư bên ngoài.

## Kiểm tra lại Module D ngày 27/12/2026 lúc 20:36–20:46 (Asia/Saigon)

Nhánh `feat/module-d`, commit `090d206`. **Còn lỗi trên Spring Boot**. Các lượt đạt dưới đây không bao gồm nghiệm thu toàn hệ thống. Kết quả 12/12 của Lab 1 bên dưới là tổng hợp lịch sử trên NestJS, không áp dụng cho Spring Boot.

| Phạm vi | Kết quả thực chạy |
| --- | --- |
| NestJS + PostgreSQL 17, JUnit | 25/25 gồm EvaluationRulesTest 10, CohortStatisticsRulesTest 10 và ModuleDApiTest 5. Recipe junit exitCode 0. summary.json cộng 85 từ 12 file gồm XML cũ nên chỉ tính 3 lớp theo log Maven. |
| Spring Boot 4.2.0, ModuleDApiTest HTTP | 4/5. completesAndPublishesHired dừng ở dòng 88 khi liệt kê phiếu. API chạy cổng 3394, Origin 5173 theo RmsApiClient. |
| Backend Java, Maven và Testcontainers | 25/25 trong 8 lớp chọn lọc, gồm 2 ca core, 15 ca API và 8 ca worker. Đây là bộ khác với ModuleDApiTest HTTP. |
| Playwright desktop, tắt mock | NestJS và Spring Boot đều đạt HIRED 6/6 và REJECTED 6/6 với fixture riêng. Mỗi XML có 0 lỗi, 0 bỏ qua. Lượt Nest ban đầu Vite dừng sau ca đầu, 5 lỗi hạ tầng, lượt REJECTED chưa khởi chạy. Đã khởi động lại Vite, dùng fixture mới và chạy trực tiếp spec trên stack verify-rms. |
| Jest và Vitest | Jest 43/43 (10 bộ), Vitest 30/30 (7 file), gồm cả test liên quan ngoài Module D. |
| Phân quyền và thống kê | Recruiter ghi phiếu nhận 403, ứng viên và outsider đọc evaluation-context nhận 404, outsider đọc hồ sơ nhận 404. Recruiter truy vấn 366 ngày đạt 200, 367 và 0 ngày nhận 400 trên cả hai backend. |
| NestJS worker và Mailpit | Đối chiếu 7 hồ sơ, mỗi hồ sơ có một thông báo và một email chứa trạng thái và thông điệp công khai. Không thấy điểm hay lý do nội bộ. |

### Lỗi và chênh lệch còn ghi nhận

- **R53, UC13**. Recruiter gọi GET `/api/applications/:id/evaluations` trên Spring nhận 404, NestJS trả 200. Lỗi này làm trượt một ca JUnit HTTP. **R54** POST `/api/applications/:id/mark-interviewed` chưa có mapping trên Spring. Gọi với hồ sơ đã HIRED nhận 404 thay vì 409 như NestJS. Luồng hoàn tất qua `/complete` vẫn hoạt động.
- **BB-D08, UC09**. Cả 4 thư ứng viên HIRED và REJECTED do Spring worker gửi chỉ gồm deliveryId và userId, thiếu quyết định và nội dung công khai. Lượt đầu bị từ chối kết nối SMTP do dùng cổng 1025. Đã kiểm lại đúng Mailpit cổng 1193 và loại thư thử kết nối khỏi kết luận. Chỉ điều chỉnh nextRetryAt của một thư HIRED trong DB tạm để thử lại ngay, không sửa nội dung hoặc trạng thái. Xem EmailDeliverySender.java dòng 91–95.
- **UC09/15, thông điệp dài**. Thử REJECTED với 1000, 1001, 3000 và 3001 ký tự. Hai API trả 200 cho ba mốc đầu và 400 cho mốc cuối. Gửi lại cùng nội dung hợp lệ trả 200. Spring worker tạo thông báo ở 1000, nhưng 1001 và 3000 gây DataIntegrityViolationException, sự kiện chờ xử lý lại, chưa có notification hoặc email_delivery. EventConsumerRegistry.java dòng 115–116 chuyển toàn bộ nội dung vào cột varchar(1000). NestJS giới hạn bản trích ở 1000 và gửi toàn văn qua email.

ST-DEF-03 đã đóng cho luồng UI22–25. E2E đọc thông báo seed sẵn, chưa chứng minh worker gửi thông báo mới. Cần kiểm riêng các lỗi nêu trên sau khi sửa. Chưa đo coverage mới. Không thay đổi Excel, Word hoặc mã sản phẩm.

Bằng chứng local trong `reports/verify-d2036/` gồm doctor.json, spring-doctor.json, junit.log, maven.log, jest.log, vitest.log, nest/ và spring/ (HIRED.xml, REJECTED.xml, probe.log, mail.log), spring/junit.log, spring/worker.log, spring/worker-retry.log, dbretry.log và final-mail.log. Hai run tạm là d2036 và ds2036.

### Các đợt kiểm tra trước

- **ST-DEF-03 Closed ngày 27/12/2026**. Trên feat/module-d, Spring Boot 4.2.0 đã xử lý xem trước và công bố kết quả. Lượt kiểm lại thay thế ghi nhận 404 trước đó. Xem kết quả tại mục 3.
- **Lab 1 sau kiểm lại 27/12/2026** Đạt 12/12 trên nhánh D với NestJS, gồm hai ca thủ công ngày 15/12. Chi tiết ở mục 1.
- **Đợt đầu** 14–15/12/2026 (Asia/Saigon). Nhánh `feat/module-d` từ `a4be985`, chưa tích hợp main.
- **Đối chiếu trước khi kiểm lại ngày 27/12/2026** tại `f890472` với bản ZIP cá nhân ngày 24/12. Lab 1 giữ 2 Pass, 7 Blocked và 3 Blocked một phần. Lab 2 và 3A khớp XML Surefire (20 ca quy tắc và 5 ca API đều đạt). Lab 3B thay kết quả 3/3 cũ bằng 6/6 mỗi lượt HIRED và REJECTED theo nhật ký 09:55. XML Playwright chỉ lưu lượt HIRED cuối. Lab 4 giữ ST-DEF-03 ở trạng thái Pending trong sổ cá nhân vì đã sửa trên NestJS nhưng chưa xác minh Spring Boot.
- **Phạm vi** UC09, UC13, UC15, UC16 và UI22–UI25. API và UI24/UI25 Recruiter đã được kiểm trên PostgreSQL 17.12 cục bộ với đủ 6 migration. Webapp chạy tại `http://127.0.0.1:5173` với `VITE_ENABLE_DEMO_MOCKS=false`.
- **Trạng thái sau đồng bộ 8dc61d3, PR #22** `IN_PROGRESS`. UI22–25 đã chạy trên NestJS + PostgreSQL. Xem mục 1 để biết kết quả kiểm lại UI23, email và Spring Boot.
- **Cổng chất lượng** `npm run db:generate` sinh Prisma 6.19.0. `npm run typecheck`, `npm run lint` và `npm run build` đã thoát mã 0. Vite báo cảnh báo kích thước bundle. Jest Notification + Application Transition đạt 40/40. Vitest UI24, UI25 và FE2 flows đạt 13/13.
- **Retest CI ngày 15/12/2026** Bổ sung 25 ca Jest Evaluation/Reporting, đạt 25/25. Coverage backend đạt 83,87% dòng và 72,77% nhánh, qua ngưỡng 80%/70%. Bộ kiểm kê test đạt. Jest toàn repo đạt 438/439. Ca còn lỗi nằm ở fixture công bố tin Phân hệ A với hạn nộp cố định 20/11/2026. Chi tiết tại `reports/backend/module-d-ci-retest.log` và `reports/backend/coverage/coverage-summary.json`.
- **Cập nhật hoàn thiện 16/12/2026** Sửa fixture deadline Phân hệ A (`apps/api/src/modules/job/tests/services.spec.ts`) theo PR #17 để mở khóa CI nhánh `feat/module-d`. Bổ sung tạo `email_delivery` trong worker cho `application.result_published` (`APPLICATION_RESULT_HIRED`/`APPLICATION_RESULT_REJECTED`, kiểm unit 3 ca qua `event-consumer.registry.spec.ts`; chưa chạy lại Mailpit live), test biên 1000/1001/3000 code point cho `PrismaNotificationRepository` (`prisma-notification.repository.spec.ts`), Vitest component test cho UI22/UI23 (`evaluations.test.tsx`, `result-publication.test.tsx`) và trang/API thống kê toàn hệ thống cho Admin (`AdminStatisticsPage` + `admin-statistics-page.test.tsx`, chưa gắn vào `admin.routes.tsx` để tránh xung đột trước khi merge). Kết quả thực chạy: `npm run typecheck`, `npm run lint` (0 warning), `npm run build` PASS; Jest toàn repo **57/57 suites, 445/445 tests PASS**, coverage **84,69% dòng / 73,30% nhánh**; Vitest nhóm D (`results`, `evaluations`, `statistics`, `notifications`) **5/5 files, 16/16 tests PASS**. Các ca `BB-D01..BB-D07` và `E2E-D01`, `E2E-D02 (Recruiter)` vẫn giữ `Blocked` / `Chờ tích hợp` do chờ PR #17 (Phân hệ B) và Phân hệ C merge `main`.

- **Cập nhật benchmark 24/12/2026** Bổ sung `scripts/performance/benchmark.mjs`, script `npm run test:performance` và job `benchmark` trong `.github/workflows/ci.yml` (PostgreSQL service → migrate → seed → chạy API thật → đo p50/p95/p99, throughput, error rate cho public job search, skills catalog và recruiter statistics; ngưỡng mặc định p95 ≤ 1500 ms, error rate ≤ 1%, CI dùng p95 ≤ 2000 ms). Đã chạy benchmark local với PostgreSQL Docker 17.6 cổng 5433 và API `:3000`: `public_job_search` p95 50,58 ms (277,34 req/s), `skills_catalog` p95 6,61 ms (963,56 req/s), `recruiter_statistics` p95 19,90 ms (302,06 req/s), 0 lỗi/60 request mỗi scenario; report `reports/performance/benchmark.json`. Đã chạy thêm `npm run verify:migrations` và 2 suite integration/API (21 test) trên PostgreSQL local — PASS.

## 1. Lab 1 — Black-Box Manual trên Webapp chính

### Kiểm tra toàn luồng ngày 27/12/2026 trên 8ee5848

Run `d27121716` dùng NestJS, worker, PostgreSQL 17, Mailpit và Chromium desktop tách biệt. Doctor đạt. Jest phạm vi D và worker 43/43, Vitest 19/19. Maven báo 25/25 cho ba lớp D, không bỏ qua ca nào. Không dùng tổng 85 trong summary.json vì gồm XML lưu từ lượt trước. Playwright HIRED 6/6 và REJECTED 6/6, exitCode 0 mỗi lượt. Đối chiếu 4 hồ sơ cho thấy mỗi hồ sơ có một sự kiện công bố, một thông báo và thư đúng nội dung công khai.

Trong lượt 17:21, BB-D06 vẫn Fail do UI23 thiếu xem trước dù API đạt. BB-D10 chặn mở lịch sau thu hồi quyền. Lượt bổ sung đầu timeout đăng nhập, sau đó script gửi version 0 cho hồ sơ version 1 nên trả 409. Chạy lại với version 1 đạt 409 khi HIRED sớm, 400 khi thiếu lý do và 200 khi từ chối hợp lệ. Không đổi kết quả thủ công. Log local `reports/full-d/` gồm doctor.log, junit.log, HIRED.log, REJECTED.log, mail.log, extra2.log, retry.log và UI23.png.

### Kiểm lại BB-D06 lúc 19:58 trên feat/module-d
Chromium desktop, NestJS và PostgreSQL 17, run d06preview. Playwright đạt 6/6 HIRED và 6/6 REJECTED. Vitest đạt 16/16. Xem các log local trong reports/full-d/preview-*.log và ba ảnh UI23 trong ZIP cá nhân. Chưa kiểm lại Spring Boot.

### Kết quả hiện tại trên feat/module-d

**12 Pass, 0 Fail** theo tiêu chí Excel. BB-D09 và BB-D11 giữ kết quả thủ công 15/12. Mười ca còn lại đã chạy qua Chromium, API NestJS, PostgreSQL và Mailpit ngày 27/12. BB-D06 đã đạt sau khi bổ sung xem trước lúc 19:58.

| TC ID | Result | Ngày test | Diễn biến và bằng chứng |
| --- | --- | --- | --- |
| BB-D01 | Pass | 27/12/2026 | Hai lần lưu ATTENDED trả 200. ABSENT thiếu lý do trả 400, thêm lý do trả 200. |
| BB-D02 | Pass | 27/12/2026 | API từ chối điểm 0 và 6 với HTTP 400. Interviewer lưu 4/5/4, HIRE và nhận xét trên UI. PostgreSQL lưu đúng ba điểm. |
| BB-D03 | Pass | 27/12/2026 | 16:25, Recruiter ghi phiếu trước và sau COMPLETED đều nhận 403. Interviewer sửa sau khi chốt nhận 409. PostgreSQL vẫn lưu đúng điểm 4/5/4. |
| BB-D04 | Pass | 27/12/2026 | Còn UNKNOWN hoặc thiếu phiếu đều trả 409. Sau khi đủ phiếu, hoàn tất trả 200, hồ sơ chuyển INTERVIEWED. |
| BB-D05 | Pass | 27/12/2026 | Hai lịch vắng sau giờ kết thúc khoảng 3 và 45 phút lần lượt trả 409 và 200. Lịch sau giải phóng cả 2 chỗ và không tạo phiếu. Chưa đo đúng giây thứ 1800. |
| BB-D06 | Pass | 27/12/2026 | UI23 hiển thị đúng thông điệp sau khi chỉnh sửa. PostgreSQL giữ INTERVIEWED, thời điểm công bố null và 0 sự kiện khi xem trước. Xác nhận lúc 19:58:52 chuyển HIRED, lưu thời điểm và tạo đúng 1 OutboxEvent. |
| BB-D07 | Pass | 27/12/2026 | Qua API trên hồ sơ SCREENING, HIRED trả 409, REJECTED thiếu lý do trả 400, bổ sung lý do trả 200. |
| BB-D08 | Pass | 27/12/2026 | 16:25, hai thư Mailpit có trạng thái HIRED hoặc REJECTED và đúng thông điệp công khai, không còn deliveryId, userId. UI và API chi tiết, lịch sử cùng email không lộ điểm, khuyến nghị, ghi chú hoặc lý do nội bộ. |
| BB-D09 | Pass | 15/12/2026 | Trên UI24 mở thông báo HIRED, số chưa đọc giảm 3 → 2. Mở lại cùng thông báo vẫn là 2. JUnit HTTP kiểm `readAt` lần đọc đầu được giữ nguyên. |
| BB-D10 | Pass | 27/12/2026 | Đánh dấu thông báo của người khác trả 404. Trước thu hồi, mở lịch trả 200. Sau thu hồi, bấm thông báo cũ trả 404, UI báo mất quyền và ở lại /notifications. Đã kích hoạt lại membership thử. |
| BB-D11 | Pass | 15/12/2026 | Recruiter chọn từ 01/01/2020 đến trước 01/02/2020. UI hiển thị 2 hồ sơ, 2 đạt mốc xếp lịch dù mỗi hồ sơ có mốc này hai lần. Khoảng không có hồ sơ cho thấy mẫu số 0 và tỷ lệ hiển thị dấu gạch. |
| BB-D12 | Pass | 27/12/2026 | API chấp nhận 366 ngày, trả 400 cho 367 ngày, ngày bằng nhau hoặc đảo ngược. UI Recruiter cảnh báo 367 ngày và ngày đảo. Admin xem bảng tổng hợp 4 hồ sơ, truy cập phiếu trả 404 và tải CV trả 403. |

**Kiểm tra riêng Spring Boot lúc 14:45.** Trên cổng 3100, đăng nhập, đọc session và hồ sơ đều trả 200. Cùng hồ sơ, POST tới ba đường dẫn dưới /api/applications/{id} gồm `/publish-result`, `/result/preview` và `/result` đều trả 404. Không tính thêm ca này vào 12 ca Lab 1.

Bằng chứng local trong `reports/labd-2712/` gồm `live.log` (Chromium, API, PostgreSQL và Mailpit), `spring-build.log` và `spring-live.log`. Các file này không được Git theo dõi.

### Kiểm lại sau sửa lúc 16:25–16:26 ngày 27/12/2026

Đã kiểm lại BB-D03, BB-D06 và BB-D08 trên hồ sơ mới. Hai ca chuyển từ Fail sang Pass. JUnit ModuleDApiTest đạt 5/5, không bỏ qua ca nào. Jest đạt 525/525 trong 64 bộ test, xem `reports/labd-fix/jest.log`. Bằng chứng local trong `reports/labd-fix/live.log` và `reports/labd-fix/junit.log`. Mailpit lưu thư HIRED `Rv36qzyVieRzruvvk7poiV` và REJECTED `JwBwwReXPzcq5yo6hrSeMg`. Kết quả chỉ áp dụng cho NestJS trên nhánh D, chưa xác nhận trên main hay Spring Boot.

### Chạy lại lúc 15:23–15:24 ngày 27/12/2026

Chạy lại 10 ca trên dữ liệu mới. Kết quả vẫn là 7 Pass và 3 Fail trong lượt này. BB-D03 vẫn trả 404 cho Recruiter, BB-D06 có preview API nhưng UI thiếu nút, BB-D08 nhận hai thư mới chỉ chứa ID. Spring Boot đang chạy ở cổng 3100 trả 200 cho đăng nhập, phiên và chi tiết hồ sơ, trả 404 cho cả ba POST. Bằng chứng local tại `reports/labd-1523/live.log` và `reports/labd-1523/spring-live.log`. Bộ dữ liệu riêng trong `reports/labd-1523/manual.env` dành cho thao tác tay, chưa tính vào kết quả.

### Lịch sử chạy tay ngày 15/12/2026

| TC ID | Result | Ngày test | Diễn biến và bằng chứng |
| --- | --- | --- | --- |
| BB-D01 | Blocked | 15/12/2026 | Chờ gắn điểm danh vào UI của C. API lưu ATTENDED, chặn ABSENT thiếu lý do qua JUnit. |
| BB-D02 | Blocked | 15/12/2026 | Chờ gắn phiếu đánh giá vào UI của C. API nhận điểm 1–5, chặn điểm 6. Biên 0 và thập phân được kiểm trong Function7. |
| BB-D03 | Blocked | 15/12/2026 | Chờ UI22. JUnit API chặn sửa phiếu sau COMPLETED. |
| BB-D04 | Blocked | 15/12/2026 | Chờ điểm gắn hoàn tất trên UI. JUnit API chặn thiếu phiếu, sau đó chốt COMPLETED và INTERVIEWED khi đủ. |
| BB-D05 | Blocked | 15/12/2026 | Chờ điểm gắn NO_SHOW trên UI. JUnit API kiểm trước/sau mốc 30 phút. SQL xác nhận hai reservation đã được giải phóng. |
| BB-D06 | Blocked | 15/12/2026 | Chờ dialog UI23 của B. JUnit API xác nhận preview giữ nguyên INTERVIEWED, công bố HIRED và replay cùng khóa chỉ tạo một OutboxEvent. |
| BB-D07 | Blocked | 15/12/2026 | Chờ dialog UI23. JUnit API trả 409 khi HIRED sớm, 400 khi REJECTED thiếu lý do và 200 khi đủ dữ liệu. |
| BB-D08 | Blocked một phần | 15/12/2026 | Trình duyệt ứng viên hiển thị thông điệp công khai cho cả HIRED và REJECTED. HTTP chi tiết/lịch sử không chứa điểm, khuyến nghị hay lý do nội bộ. Consumer hiện tạo thông báo trong ứng dụng. Chưa có email kết quả trong Mailpit. |
| BB-D09 | Pass | 15/12/2026 | Trên UI24 mở thông báo HIRED, số chưa đọc giảm 3 → 2. Mở lại cùng thông báo vẫn là 2. JUnit HTTP kiểm `readAt` lần đọc đầu được giữ nguyên. |
| BB-D10 | Blocked một phần | 15/12/2026 | HTTP đánh dấu hộ user khác trả 404. Vitest kiểm chặn điều hướng khi API đích trả 404. Chưa chạy tay trường hợp thu hồi membership của lịch phỏng vấn trên UI hiện tại. |
| BB-D11 | Pass | 15/12/2026 | Recruiter chọn từ 01/01/2020 đến trước 01/02/2020. UI hiển thị 2 hồ sơ, 2 đạt mốc xếp lịch dù mỗi hồ sơ có mốc này hai lần. Khoảng không có hồ sơ cho thấy mẫu số 0 và tỷ lệ hiển thị dấu gạch. |
| BB-D12 | Blocked một phần | 15/12/2026 | UI25 Recruiter chặn 367 ngày và ngày bằng nhau. API kiểm Admin tổng hợp, biên 366/367 ngày. Admin vào route hiện hữu của Recruiter nhận trang 403 vì thiếu route Admin. |

## 2. Lab 2 và Lab 3A — Java JUnit 5

Sau đồng bộ PR #22, Maven offline đạt 80/80 toàn nhóm, chạy riêng ModuleDApiTest live đạt 5/5 sau khi hết giới hạn đăng nhập 429. Jest đạt 521/521 (87,43% dòng, 77,43% nhánh), Vitest D đạt 16/16. Các số liệu 30/35 bên dưới thuộc lần chạy ban đầu.

| Bộ test | Kết quả | Báo cáo XML |
| --- | --- | --- |
| Function7 `EvaluationRulesTest` | `UTCID01 P, 02 P, 03 P, 04 P, 05 P, 06 P, 07 P, 08 P, 09 P, 10 P` | `tests/junit/target/surefire-reports/TEST-com.rms.rules.EvaluationRulesTest.xml` |
| Function8 `CohortStatisticsRulesTest` | `UTCID01 P, 02 P, 03 P, 04 P, 05 P, 06 P, 07 P, 08 P, 09 P, 10 P` | `tests/junit/target/surefire-reports/TEST-com.rms.rules.CohortStatisticsRulesTest.xml` |
| `ModuleDApiTest` | 5/5 Pass với NestJS + PostgreSQL thật. Kiểm COMPLETED/HIRED, NO_SHOW, REJECTED, bảo mật DTO, thông báo và cohort. | `tests/junit/target/surefire-reports/TEST-com.rms.api.ModuleDApiTest.xml` |

- `mvn -f tests/junit/pom.xml test` — 30 Pass, trong đó 20 ca của D. Lớp Live API dừng ở `@BeforeAll` khi cờ chưa bật.
- `mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api` — 35 Pass toàn suite, gồm 25 ca D. Hai ca công bố ở lượt live đầu trả 404 khi lời gọi đọc hồ sơ Recruiter thiếu `companyId`. Đã sửa test theo contract BE2 và retest bằng fixture mới.
- Bộ live dùng tài khoản demo và biến `RMS_D_*` cho các fixture tổng hợp. Script fixture và file biến ID từ đợt chạy nằm ở `reports/module-d-runtime/seed-d.mjs` và `reports/module-d-runtime/fixtures.env`. Lệnh Java và Playwright đọc `SEED_DEMO_PASSWORD` từ môi trường cục bộ. Chạy lại test mutation cần một bộ ID mới.

## 3. Lab 3B — Playwright UI E2E

### ST-DEF-03 — Spring Boot, 27/12/2026, 20:19–20:21 (Asia/Saigon)

Chromium desktop, Vite 5382 chuyển API sang Spring Boot 3382, tắt mock. Dữ liệu thử riêng trên PostgreSQL 17, không chạy worker. Lệnh `node node_modules/@playwright/test/cli.js test tests/e2e/module-d.spec.ts --project desktop --timeout 45000 --max-failures 1` đạt 6/6 HIRED và 6/6 REJECTED. Đã kiểm điểm danh, phiếu, hoàn tất, vắng mặt, xem trước và công bố, dữ liệu ứng viên, đọc thông báo có sẵn và thống kê Recruiter/Admin. Xem trước giữ INTERVIEWED và thời điểm công bố null. Mỗi hồ sơ sau xác nhận có thời điểm công bố và đúng một sự kiện application.result_published. Chưa kiểm email Spring Boot.

Testcontainers PostgreSQL với Flyway V1–V7 đạt 11/11 ApplicationApiIntegrationTest và 4/4 NotificationApiIntegrationTest. Hai lớp gồm cả kiểm thử hồi quy ngoài D. Đã kiểm API /result, chống gửi trùng, kiểm quyền, phiên bản, lý do từ chối và dữ liệu công khai. Bằng chứng local trong `reports/spring-d03/` gồm test.log, live.log, HIRED.xml, REJECTED.xml, HIRED.log và REJECTED.log.

### NestJS

Chạy `npx playwright test tests/e2e/module-d.spec.ts --project=desktop` với mock tắt, Chromium, NestJS và PostgreSQL local. Hai lượt độc lập với fixture mới đạt 6/6 HIRED và 6/6 REJECTED. Một lượt HIRED trung gian bị HTTP 429 do đăng nhập liên tiếp vượt 5 lần/phút, chạy lại sau cửa sổ giới hạn đạt. `reports/e2e/html/index.html` và `reports/e2e/junit.xml` ghi lượt HIRED cuối.

| Luồng | Kết quả | Ghi chú |
| --- | --- | --- |
| E2E-D01 — UI22 | Pass (2 ca) | ATTENDED, chặn chốt thiếu phiếu (409), lưu điểm 5/3/1 rồi COMPLETED. ABSENT thiếu lý do trả 400, NO_SHOW sau 3 phút bị chặn và sau 45 phút thành công. |
| E2E-D02 — Recruiter | Pass trên NestJS | Dialog UI23 thực công bố HIRED và REJECTED, chặn từ chối thiếu lý do. Đã kiểm tra xem trước và xác nhận riêng trên cả hai luồng. |
| E2E-D02 — Candidate (cùng ca) | Pass | Đúng trạng thái và thông điệp công khai. Kiểm trường điểm, lý do và dữ liệu đánh dấu nội bộ trong HTTP chi tiết và nội dung trang. |
| E2E-D03 — Thông báo | Pass | Mark-read từ UI24, số chưa đọc giảm, trạng thái đọc được giữ sau reload. |
| E2E-D04 — Cohort | Pass (2 ca) | Recruiter lọc theo ngày, đối chiếu PostgreSQL và kiểm cohort rỗng. Admin mở bảng toàn hệ thống. |

## 4. Defect Log — Lab 4

| Defect ID | Loại | Kết quả retest | Severity / Priority | Trạng thái |
| --- | --- | --- | --- | --- |
| UT-DEF-03 | Unit / Missing implementation | API Evaluation và Result chạy qua NestJS với PostgreSQL, JUnit Function7 và API xanh. | Critical / High | Closed trong phạm vi backend |
| UT-DEF-04 | Unit / Missing implementation | API cohort chạy SQL thật, kiểm 366/367 ngày, phạm vi Recruiter/Admin, DISTINCT và null. | Major / High | Closed |
| ST-DEF-03 | System / UI22–25 | Xem mục 3. NestJS và Spring Boot đạt 6/6 mỗi quyết định với PostgreSQL. | Critical / High | Closed 27/12/2026 trên feat/module-d |

## 5. Static Testing, Code Review & Clean Code

| Defect ID | File / vị trí | Phát hiện và cách xử lý | Trạng thái |
| --- | --- | --- | --- |
| CR-DEF-01 | Các repository Notification, Outbox và Audit | Sinh lại Prisma Client và dùng kiểu model sinh sẵn cho mỗi callback. Typecheck thoát 0 sau generate. | Closed |
| CR-DEF-06 | `apps/api/src/modules/{evaluation,reporting}/` | Đăng ký controller/provider trong hai module hiện có. Nest khởi động và JUnit gọi route thật thành công. | Closed trong phạm vi backend |
| CR-D-NEW-01 | `notification/controllers/notifications.controller.ts` | `parseInt` chấp nhận tiền tố số và để giá trị không hợp lệ lọt xuống Prisma. Chặn phân trang không phải số nguyên dương hoặc vượt giới hạn. | Fixed |
| CR-D-NEW-02 | `notification/repositories/prisma-notification.repository.ts` | Nội dung kết quả có thể tới 3000 code point trong khi cột notification chỉ chứa 1000. Giới hạn đoạn trích theo code point, giữ thông điệp đầy đủ trong hồ sơ. Đã bổ sung `prisma-notification.repository.spec.ts` kiểm chứng biên 1000/1001/3000 code point (kể cả surrogate pair). | Closed |
| CR-D-NEW-03 | `features/statistics` | Bộ lọc cũ làm mất hai đầu ngày và hiển thị tỷ lệ không xác định như 0%. Gửi thời điểm cụ thể ở UTC+7, hiển thị null bằng dấu gạch. Playwright và kiểm tra thủ công đã xác nhận. | Closed |
| CR-D-NEW-04 | `features/statistics/pages/recruiter-statistics-page.tsx` | Request cũ có thể cập nhật giao diện sau khi đổi công ty hoặc khoảng ngày. Hủy request hết hiệu lực và chỉ hiển thị kết quả đúng phạm vi đang chọn. | Fixed |
| CR-D-NEW-05 | `features/notifications/notifications-page.tsx` | Màn hình cũ suy quyền từ chuỗi URL và chỉ dựa trên nội dung trang hiện tại để đếm thông báo. Dùng `meta.unreadCount`, preflight quyền tài nguyên đích và endpoint đọc idempotent. | Fixed, đã kiểm UI và Vitest phần trong phạm vi D |

### Hợp đồng thực thi và điểm bàn giao

- UC13 dùng `GET /api/interviews/:id/evaluation-context` cho Recruiter, `PATCH /api/interviews/:id/attendance` với `participantId, attendance, version, reason?`. `GET/PUT /api/interviews/:id/evaluation` dùng cho interviewer được phân công. Payload phiếu gồm `technicalScore, communicationScore, fitScore, recommendation, note, version?`. Lệnh chốt `POST /complete` hoặc `POST /no-show` nhận version lịch, với `reason` bắt buộc khi NO_SHOW.
- UC09 dùng `POST /api/applications/:id/result/preview` và `POST /api/applications/:id/result` với `result, publicMessage, internalReason?, version`. Lệnh công bố yêu cầu `Idempotency-Key`. REJECTED chặn khi còn CONFIRMED và chỉ hủy PROPOSED trong cùng transaction theo UC09. Mọi phiếu nội bộ do `GET /api/applications/:id/evaluations` giới hạn Recruiter đúng công ty.
- UC16 dùng `GET /api/statistics?from=…&to=…&companyId=…&jobId=…`. Recruiter phải chọn company trong membership còn hiệu lực. Admin có thể bỏ company để lấy tổng hợp. Response gồm `from, to, companyId, jobId, asOf, publishedJobs, denominator, stages`, mỗi stage có `status, count, rate`.
- UI23 của B gọi `POST /api/applications/:id/publish-result` với `result, message, reason?, version`. Adapter NestJS và Spring Boot của D ánh xạ vào cùng service công bố, tạo khóa ổn định theo actor, hồ sơ, phiên bản và nội dung nếu client không gửi khóa. Không thay đổi API /result gốc. Đã cập nhật đặc tả UC09 cho cả hai backend. UI22 và route /admin/statistics đã có trên main.

## 6. Đối chiếu chức năng — hàm test — file — lệnh chạy (yêu cầu nhóm trưởng)

### 6.1 Môi trường cần thiết để tự chạy test

- Tạo `.env` ở thư mục gốc từ `.env.example` (không commit); `DATABASE_URL` và `TEST_DATABASE_URL` phải trỏ PostgreSQL localhost. `scripts/database/test-environment.cjs` từ chối database không phải localhost.
- Cần PostgreSQL đã chạy và migrate (`npm run db:migrate:deploy`), seed dữ liệu demo (`SEED_DEMO_PASSWORD=... npm run db:seed`) khi chạy JUnit live API/Playwright/benchmark.
- Frontend dùng `apps/web/.env.local` với `VITE_API_BASE_URL=http://127.0.0.1:3000` và `VITE_ENABLE_DEMO_MOCKS=false`.
- JUnit unit offline không cần `.env`; JUnit live API và Playwright cần API `:3000`, web `:5173` và các biến fixture `RMS_D_*`.

### 6.2 Lab 1 — Black-box

| Chức năng | Test case / kiểm chứng | Hàm / file test | Lệnh chạy |
| --- | --- | --- | --- |
| UC13 điểm danh, đánh giá, COMPLETED/NO_SHOW | BB-D01–BB-D05 | `tests/junit/src/test/java/com/rms/api/ModuleDApiTest.java` (`noShowChecksAttendanceAndTime`, `completesAndPublishesHired`); UI22 dùng `InterviewAttendance`, `EvaluationScorecard` | `mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api` |
| UC09 công bố kết quả HIRED/REJECTED | BB-D06–BB-D08 | `ModuleDApiTest.java` (`rejectsWithInternalReason`); `apps/web/src/features/results/result-publication.test.tsx` | Lệnh JUnit live như trên; `npm exec --workspace @rms/web -- vitest run src/features/results/result-publication.test.tsx` |
| UC15 thông báo của chính mình | BB-D09–BB-D10 | `ModuleDApiTest.java` (`readsOnlyOwnedNotification`); `apps/web/src/features/notifications/notifications-contract.test.tsx` | JUnit live; `npm exec --workspace @rms/web -- vitest run src/features/notifications/notifications-contract.test.tsx` |
| UC16 thống kê cohort | BB-D11–BB-D12 | `apps/web/src/features/statistics/pages/recruiter-statistics-page.test.tsx`, `admin-statistics-page.test.tsx` | `npm exec --workspace @rms/web -- vitest run src/features/statistics` |

### 6.3 Lab 2 và Lab 3A — JUnit 5 / Jest

| Chức năng | Hàm test / file | Lệnh chạy |
| --- | --- | --- |
| Function7 — quy tắc phiếu đánh giá và hoàn tất | `EvaluationRules.validateScorecard`, `EvaluationRules.finish`; test `tests/junit/src/test/java/com/rms/rules/EvaluationRulesTest.java`; backend `apps/api/src/modules/evaluation/rules/evaluation.rules.ts` | `mvn -f tests/junit/pom.xml test -Dtest=EvaluationRulesTest` |
| Function8 — quy tắc cohort thống kê | `CohortStatisticsRules.compute`; test `tests/junit/src/test/java/com/rms/rules/CohortStatisticsRulesTest.java`; backend `apps/api/src/modules/reporting/services/reporting.service.ts` | `mvn -f tests/junit/pom.xml test -Dtest=CohortStatisticsRulesTest` |
| API live Module D | `tests/junit/src/test/java/com/rms/api/ModuleDApiTest.java` | `mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api` |
| Jest Evaluation/Reporting/Notification/Worker | `EvaluationPolicy` (`evaluation.policy.spec.ts`), `Evaluation completion rules` (`evaluation.rules.spec.ts`), `EvaluationService` (`evaluation.service.spec.ts`), `ReportingService` (`reporting.service.spec.ts`), `PrismaNotificationRepository` (`prisma-notification.repository.spec.ts`), `EventConsumerRegistry` (`event-consumer.registry.spec.ts`) | `npx jest --config jest.config.cjs <đường-dẫn-file.spec.ts>` |

### 6.4 Lab 3B — Playwright / Vitest

| Chức năng | Hàm / file test | Lệnh chạy |
| --- | --- | --- |
| UI22 — điểm danh, phiếu đánh giá | `apps/web/src/features/evaluations/evaluations.test.tsx` (`UI22 InterviewAttendance and EvaluationScorecard`) | `npm exec --workspace @rms/web -- vitest run src/features/evaluations/evaluations.test.tsx` |
| UI23 — công bố kết quả | `apps/web/src/features/results/result-publication.test.tsx` (`UI23 ResultPublication`) | `npm exec --workspace @rms/web -- vitest run src/features/results/result-publication.test.tsx` |
| UI24 — thông báo | `apps/web/src/features/notifications/notifications-contract.test.tsx` | `npm exec --workspace @rms/web -- vitest run src/features/notifications/notifications-contract.test.tsx` |
| UI25 — thống kê Recruiter/Admin | `apps/web/src/features/statistics/pages/recruiter-statistics-page.test.tsx`, `admin-statistics-page.test.tsx` | `npm exec --workspace @rms/web -- vitest run src/features/statistics` |
| E2E-D01–04 | `tests/e2e/module-d.spec.ts` | `npx playwright test tests/e2e/module-d.spec.ts --project=desktop`. Mỗi lượt cần fixture mới (mục 2), gồm lịch CONFIRMED có 2 người, lịch vắng sớm/muộn, thông báo chưa đọc và cohort 01/2020. Mặc định HIRED, đặt `RMS_D_RESULT=REJECTED` để kiểm từ chối. |

### 6.5 Lab 4 / Benchmark CI

| Hạng mục | File / lệnh | Kết quả |
| --- | --- | --- |
| Defect log và static/code review | Mục 4–5 của file này | Ghi theo bảng ở trên |
| Benchmark API (latency, throughput, error rate) | `scripts/performance/benchmark.mjs`; `npm run test:performance`; job `benchmark` trong `.github/workflows/ci.yml` | Đã chạy local 24/12/2026: 3 scenario PASS, p95 6,61–50,58 ms, 0 lỗi/60 request; report `reports/performance/benchmark.json`; job CI chờ chạy sau khi push |
