# Kết quả Kiểm thử — Phân hệ D (Hồ Đình Phước Thịnh — MSSV: 24521679)

- **Ngày kiểm** 14–15/12/2026 (Asia/Saigon). Nhánh `feat/module-d` từ `a4be985`, chưa tích hợp main.
- **Phạm vi** UC09, UC13, UC15, UC16 và UI22–UI25. API và UI24/UI25 Recruiter đã được kiểm trên PostgreSQL 17.12 cục bộ với đủ 6 migration. Webapp chạy tại `http://127.0.0.1:5173` với `VITE_ENABLE_DEMO_MOCKS=false`.
- **Trạng thái sau đồng bộ 8dc61d3, PR #22** `IN_PROGRESS`. UI22–25 đã chạy trên NestJS + PostgreSQL. Còn thiếu preview trong dialog B, xác minh email thực và API công bố tương ứng trên Spring Boot.
- **Cổng chất lượng** `npm run db:generate` sinh Prisma 6.19.0. `npm run typecheck`, `npm run lint` và `npm run build` đã thoát mã 0. Vite báo cảnh báo kích thước bundle. Jest Notification + Application Transition đạt 40/40. Vitest UI24, UI25 và FE2 flows đạt 13/13.
- **Retest CI ngày 15/12/2026** Bổ sung 25 ca Jest Evaluation/Reporting, đạt 25/25. Coverage backend đạt 83,87% dòng và 72,77% nhánh, qua ngưỡng 80%/70%. Bộ kiểm kê test đạt. Jest toàn repo đạt 438/439. Ca còn lỗi nằm ở fixture công bố tin Phân hệ A với hạn nộp cố định 20/11/2026. Chi tiết tại `reports/backend/module-d-ci-retest.log` và `reports/backend/coverage/coverage-summary.json`.
- **Cập nhật hoàn thiện 16/12/2026** Sửa fixture deadline Phân hệ A (`apps/api/src/modules/job/tests/services.spec.ts`) theo PR #17 để mở khóa CI nhánh `feat/module-d`. Bổ sung tạo `email_delivery` trong worker cho `application.result_published` (`APPLICATION_RESULT_HIRED`/`APPLICATION_RESULT_REJECTED`, kiểm unit 3 ca qua `event-consumer.registry.spec.ts`; chưa chạy lại Mailpit live), test biên 1000/1001/3000 code point cho `PrismaNotificationRepository` (`prisma-notification.repository.spec.ts`), Vitest component test cho UI22/UI23 (`evaluations.test.tsx`, `result-publication.test.tsx`) và trang/API thống kê toàn hệ thống cho Admin (`AdminStatisticsPage` + `admin-statistics-page.test.tsx`, chưa gắn vào `admin.routes.tsx` để tránh xung đột trước khi merge). Kết quả thực chạy: `npm run typecheck`, `npm run lint` (0 warning), `npm run build` PASS; Jest toàn repo **57/57 suites, 445/445 tests PASS**, coverage **84,69% dòng / 73,30% nhánh**; Vitest nhóm D (`results`, `evaluations`, `statistics`, `notifications`) **5/5 files, 16/16 tests PASS**. Các ca `BB-D01..BB-D07` và `E2E-D01`, `E2E-D02 (Recruiter)` vẫn giữ `Blocked` / `Chờ tích hợp` do chờ PR #17 (Phân hệ B) và Phân hệ C merge `main`.

- **Cập nhật benchmark 24/12/2026** Bổ sung `scripts/performance/benchmark.mjs`, script `npm run test:performance` và job `benchmark` trong `.github/workflows/ci.yml` (PostgreSQL service → migrate → seed → chạy API thật → đo p50/p95/p99, throughput, error rate cho public job search, skills catalog và recruiter statistics; ngưỡng mặc định p95 ≤ 1500 ms, error rate ≤ 1%, CI dùng p95 ≤ 2000 ms). Đã chạy benchmark local với PostgreSQL Docker 17.6 cổng 5433 và API `:3000`: `public_job_search` p95 50,58 ms (277,34 req/s), `skills_catalog` p95 6,61 ms (963,56 req/s), `recruiter_statistics` p95 19,90 ms (302,06 req/s), 0 lỗi/60 request mỗi scenario; report `reports/performance/benchmark.json`. Đã chạy thêm `npm run verify:migrations` và 2 suite integration/API (21 test) trên PostgreSQL local — PASS.

## 1. Lab 1 — Black-Box Manual trên Webapp chính

Bảng dưới lưu đợt thủ công 15/12. Kết quả tự động mới ở mục 3 đã kiểm các đường dẫn UI22–UI25, gồm Admin. Chưa chạy lại toàn bộ 12 ca thủ công nên giữ nguyên kết quả lịch sử.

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

Chạy `npx playwright test tests/e2e/module-d.spec.ts --project=desktop` với mock tắt, Chromium, NestJS và PostgreSQL local. Hai lượt độc lập với fixture mới đạt 6/6 HIRED và 6/6 REJECTED. Một lượt HIRED trung gian bị HTTP 429 do đăng nhập liên tiếp vượt 5 lần/phút, chạy lại sau cửa sổ giới hạn đạt. `reports/e2e/html/index.html` và `reports/e2e/junit.xml` ghi lượt HIRED cuối.

| Luồng | Kết quả | Ghi chú |
| --- | --- | --- |
| E2E-D01 — UI22 | Pass (2 ca) | ATTENDED, chặn chốt thiếu phiếu (409), lưu điểm 5/3/1 rồi COMPLETED. ABSENT thiếu lý do trả 400, NO_SHOW sau 3 phút bị chặn và sau 45 phút thành công. |
| E2E-D02 — Recruiter | Pass trên NestJS | Dialog UI23 thực công bố HIRED và REJECTED, chặn từ chối thiếu lý do. Chưa có preview trong dialog này. |
| E2E-D02 — Candidate (cùng ca) | Pass | Đúng trạng thái và thông điệp công khai. Kiểm trường điểm, lý do và dữ liệu đánh dấu nội bộ trong HTTP chi tiết và nội dung trang. |
| E2E-D03 — Thông báo | Pass | Mark-read từ UI24, số chưa đọc giảm, trạng thái đọc được giữ sau reload. |
| E2E-D04 — Cohort | Pass (2 ca) | Recruiter lọc theo ngày, đối chiếu PostgreSQL và kiểm cohort rỗng. Admin mở bảng toàn hệ thống. |

## 4. Defect Log — Lab 4

| Defect ID | Loại | Kết quả retest | Severity / Priority | Trạng thái |
| --- | --- | --- | --- | --- |
| UT-DEF-03 | Unit / Missing implementation | API Evaluation và Result chạy qua NestJS với PostgreSQL, JUnit Function7 và API xanh. | Critical / High | Closed trong phạm vi backend |
| UT-DEF-04 | Unit / Missing implementation | API cohort chạy SQL thật, kiểm 366/367 ngày, phạm vi Recruiter/Admin, DISTINCT và null. | Major / High | Closed |
| ST-DEF-03 | System / UI22–25 | Kiểm trên các route thật với mock tắt, xem mục 3. | Critical / High | Fixed trên NestJS, chưa xác minh Spring Boot |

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
- UI23 của B gọi `POST /api/applications/:id/publish-result` với `result, message, reason?, version`. Adapter NestJS của D ánh xạ vào cùng service công bố, tạo khóa ổn định theo actor, hồ sơ, phiên bản và nội dung nếu client không gửi khóa. Không thay đổi API /result gốc. Cần nhóm cập nhật đặc tả chung, gắn preview trong B, bổ sung đường dẫn này trên Spring Boot và kiểm Mailpit. UI22 và route /admin/statistics đã có trên main.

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
