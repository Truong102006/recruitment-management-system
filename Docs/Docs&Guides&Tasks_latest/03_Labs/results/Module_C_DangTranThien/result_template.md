# Kết quả kiểm thử Phân hệ C — Đặng Trần Thiện (24521657)

- Ngày kiểm thử **16/12/2026 (Asia/Saigon)**. Nhánh **`feat/module-c`**, kiểm chứng local, chờ review.
- **Cập nhật 22/12/2026 (Asia/Saigon):** tích hợp thật UI22 (`InterviewAttendance`, `EvaluationScorecard`) vào UI14/UI22 của Phân hệ C, chạy lại toàn bộ lab Phân hệ C và kiểm chứng live UI22 — xem mục 6. Trạng thái: thay đổi local chưa commit/push.
- **Cập nhật 27/12/2026 (Asia/Saigon):** xác minh lại BB-C09 bằng HTTP thật trên Spring Boot (clock DB cố định qua test tích hợp + lượt live trên PostgreSQL tạm) — xem mục 9. Lab 1 Phân hệ C: **10/10 Pass**. Không đổi mã sản phẩm.
- Phạm vi **UC08 / FR09 / BR10–BR11** và **UC03 / FR10 / BR12**, trên UI13–UI15/UI21. API `127.0.0.1:3000/api`, web `127.0.0.1:5173`, PostgreSQL `recruitment_demo` cổng `15432` và `VITE_ENABLE_DEMO_MOCKS=false`.
- Lịch cũ giữ chỗ trong khi lịch thay thế còn `PROPOSED`. Phản hồi `ACCEPTED` cuối cùng xác nhận lịch mới, chuyển lịch cũ sang `CANCELLED` với lý do `RESCHEDULED`, đổi reservation và cập nhật hồ sơ trong cùng transaction. Lịch mới trỏ `replaces_interview_id` về lịch cũ.
- Đã áp dụng sáu migration. PostgreSQL trả về extension `btree_gist` và constraint `ex_user_time` loại trừ khoảng `tstzrange(start_at, end_at, '[)')` trên các reservation chưa giải phóng.

## 1. Lab 1 — Black-Box Manual

Thao tác trực tiếp trên trình duyệt với các tài khoản demo. Đối chiếu các tác dụng phụ qua PostgreSQL, báo cáo tự động và outbox worker.

| TC ID | Ca kiểm thử | Kết quả | Ngày | Kết quả quan sát và bằng chứng |
| --- | --- | --- | --- | --- |
| BB-C01 | Đề xuất lịch từ SHORTLISTED | Pass | 16/12/2026 | Form nhận lịch 45 phút. Chi tiết hiển thị `PROPOSED` và hai phản hồi `PENDING`. PostgreSQL ghi hai thông báo cho sự kiện đề xuất của lịch `2f67359c-93ae-48c0-9ed8-2caf43ec21f1`. E2E-C01 xác nhận chưa có reservation lúc đề xuất. |
| BB-C02 | Biên 14/15/120/121 phút và giờ quá khứ | Pass | 16/12/2026 | UI chặn giờ quá khứ, 14 và 121 phút. Hai lịch 15 và 120 phút được tạo. API live retest trả 400 cho 14 và 121 phút, cùng giờ bắt đầu đã qua. |
| BB-C03 | Một người từ chối | Pass | 16/12/2026 | Ứng viên từ chối lịch 120 phút. Chi tiết hiển thị `DECLINED`. E2E-C01 kiểm tra không giữ chỗ. PostgreSQL xác nhận thông báo cho recruiter sau retest. |
| BB-C04 | Mọi người chấp nhận | Pass | 16/12/2026 | Ứng viên chấp nhận trước, interviewer chấp nhận sau. Chi tiết hiển thị `CONFIRMED` với hai `ACCEPTED`. E2E-C01 xác nhận hai reservation và hồ sơ lên `INTERVIEW_SCHEDULED`. |
| BB-C05 | Trùng slot và lịch nối tiếp | Pass | 16/12/2026 | Với lịch 18:00–18:15, UI báo trùng khi chốt 18:05–18:20. Lịch 18:15–18:30 chốt được. E2E-C02 xác nhận HTTP 409 `TIME_CONFLICT`, phản hồi cuối rollback về `PENDING` và lịch giữ `PROPOSED`. |
| BB-C06 | Đổi lịch nguyên tử | Pass | 16/12/2026 | Khi đề xuất thay thế còn chờ, lịch gốc vẫn hiển thị `CONFIRMED`. Sau hai phản hồi đồng ý, lịch mới được chốt và lịch gốc hiển thị đã hủy do đổi lịch. SQL và E2E-C03 xác nhận lý do `RESCHEDULED`, liên kết và nhả reservation. |
| BB-C07 | Hủy lịch xác nhận cuối | Pass | 16/12/2026 | Recruiter xác nhận hủy. Form xếp lịch hiển thị lại hồ sơ `SHORTLISTED`. SQL kiểm chứng lịch sử `INTERVIEW_SCHEDULED → SHORTLISTED` và không còn reservation hoạt động của các lịch trong ca. |
| BB-C08 | Mở phòng Jitsi trong cửa sổ hợp lệ | Pass | 16/12/2026 | Candidate và interviewer mở phòng qua API join. Quan sát màn hình tham gia từ `meet.jit.si`. JUnit live và E2E-C04 xác nhận TTL từ 1 đến 300 giây. Chưa kiểm chứng truyền âm thanh/hình ảnh hai chiều hay cơ chế thu hồi phiên đang kết nối ở Jitsi riêng. |
| BB-C09 | Quá sớm và quá hạn | Pass | 16/12/2026 | Nút vào phòng bị khóa với lịch tương lai xa, mở route phòng trực tiếp nhận thông báo quá sớm. Fixture lịch đã quá `end+30p` nhận thông báo hết hạn. JUnit kiểm đúng mốc loại trừ `end+30p`; Jest kiểm cả 999 ms cuối. |
| BB-C10 | Người ngoài, tài khoản khóa, công ty đình chỉ | Pass | 16/12/2026 | UI phòng báo từ chối với outsider và với ứng viên được phân công ở fixture công ty `SUSPENDED`. Tài khoản `LOCKED` không lấy được phiên đăng nhập. JUnit live xác nhận người ngoài bị HTTP 403. |

## 2. Lab 2 và Lab 3A — Java JUnit 5

- `mvn -f tests/junit/pom.xml test` — **30 unit pass** (16/12/2026). Chạy lại **22/12/2026** trên cây mã hiện tại: **80 pass, 0 fail**, trong đó 20 ca Phân hệ C (`InterviewScheduleRulesTest` 10/10, `JoinAccessRulesTest` 10/10) và 60 ca của các phân hệ/mẫu khác. Bộ live API không chạy khi chưa bật cờ `-Drms.api.enabled=true`.
- `mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api` — **31 pass, 0 fail** (16/12/2026). Chạy lại **22/12/2026** với `-Dtest='InterviewScheduleRulesTest,JoinAccessRulesTest,ModuleCApiTest'`: **21 pass, 0 fail** (20 unit + 1 live API). Ca live dùng `SEED_DEMO_PASSWORD` với tài khoản `*.demo@example.test` trên database `recruitment_demo` và fixture `SHORTLISTED` sẵn có của candidate. Ca kiểm tra biên HTTP, đề xuất, phản hồi, xác nhận, overlap rollback, hai xác nhận cạnh tranh, join hợp lệ, outsider và hủy lịch cuối.
- Lưu ý 22/12/2026: chạy live toàn bộ Maven suite (không lọc `-Dtest`) cho 92 ca, 6 fail đều thuộc `ModuleBApiTest`/`ModuleDApiTest` do thiếu fixture riêng của phân hệ B/D, không liên quan Phân hệ C.
- `RmsApiClient` thực hiện đăng nhập và GET. Test dùng Java HTTP client gửi POST từ cùng phiên với CSRF lấy từ API session và `Idempotency-Key` khi đề xuất.

| ID | Function5 — Schedule | Function6 — Join |
| --- | --- | --- |
| UTCID01 | Pass — lịch 45 phút | Pass — TTL tối đa 300 giây |
| UTCID02 | Pass — giờ hiện tại/quá khứ | Pass — PROPOSED/CANCELLED/COMPLETED |
| UTCID03 | Pass — 14 phút | Pass — trước mốc mở 1 giây |
| UTCID04 | Pass — 121 phút | Pass — đúng mốc đóng |
| UTCID05 | Pass — 0 hoặc trên 10 interviewer | Pass — outsider |
| UTCID06 | Pass — interviewer lặp hoặc là candidate | Pass — tài khoản khóa |
| UTCID07 | Pass — trùng reservation | Pass — công ty đình chỉ |
| UTCID08 | Pass — hai slot nối tiếp | Pass — đúng mốc mở |
| UTCID09 | Pass — đúng 15 phút | Pass — còn 120 giây |
| UTCID10 | Pass — 120 phút, 10 interviewer | Pass — còn 120 giây, đúng 1 giây và dưới 1 giây (CR-DEF-05) |

Surefire XML của [Function5](../../../../../tests/junit/target/surefire-reports/TEST-com.rms.rules.InterviewScheduleRulesTest.xml), [Function6](../../../../../tests/junit/target/surefire-reports/TEST-com.rms.rules.JoinAccessRulesTest.xml) và [API live](../../../../../tests/junit/target/surefire-reports/TEST-com.rms.api.ModuleCApiTest.xml) nằm trong `tests/junit/target/surefire-reports/`.

## 3. Lab 3B — Playwright UI E2E

`npx playwright test tests/e2e/module-c.spec.ts --project=desktop` — **4/4 pass** trên Chromium với API và PostgreSQL thật (16/12/2026; chạy lại **22/12/2026**: **4/4 pass**, 52.5 giây, với `SEED_DEMO_PASSWORD` và `RMS_MODULE_C_DATABASE_URL` trỏ `recruitment_demo`). Mỗi ca có ảnh đính kèm trong [báo cáo HTML](../../../../../reports/e2e/html/index.html). [JUnit XML](../../../../../reports/e2e/junit.xml).

| ID | Luồng | Kết quả | Ảnh đính kèm |
| --- | --- | --- | --- |
| E2E-C01 | Đề xuất, mọi người chấp nhận rồi xác nhận, và từ chối đề xuất khác | Pass | Confirmed interview |
| E2E-C02 | Cảnh báo trùng slot, rollback phản hồi cuối và chấp nhận slot liền kề | Pass | 409 conflict shown in the UI |
| E2E-C03 | Đổi lịch nguyên tử và hủy lịch xác nhận cuối để lùi hồ sơ | Pass | Confirmed replacement |
| E2E-C04 | Candidate và interviewer xin grant thật và mở Jitsi iframe | Pass | Jitsi embedded in the RMS room |

## 4. Lab 4 — Defect Log

| ID | Mức độ | Kết quả xử lý | Trạng thái / Retest |
| --- | --- | --- | --- |
| UT-DEF-02 | Critical / High | Bổ sung DTO, service và controller, nối repository, ApplicationPort, Audit, Outbox và VideoPort. | Closed local — ModuleCApiTest và E2E-C01–C04 pass. |
| ST-DEF-02 | Critical / High | Bỏ fallback mock runtime trong client phỏng vấn, nối UI13–UI15/UI21 tới API thật. | Closed local — bốn E2E và 10 ca Black-Box pass. |

## 5. Lab 4 — Static Testing và Code Review

| ID | File / điểm kiểm tra | Phát hiện và xử lý | Trạng thái / Retest |
| --- | --- | --- | --- |
| CR-DEF-04 | `interview/controllers/interviews.controller.ts`, `interview/services/interview.service.ts` | Thiếu lớp API điều phối. Đăng ký trong `InterviewModule` và xác minh route qua AppModule thật. | Closed local — API live và Playwright pass. |
| CR-DEF-05 | `interview/rules/join-access.rules.ts`, `remainingSeconds` | Phần giây cuối cho TTL 0. Từ chối bằng `TIME_CONFLICT` nếu còn dưới một giây. | Closed local — Jest và Function6 UTCID10 pass. |
| CR-C-NEW-01 | `prisma-interview.repository.ts`, `getEvidence` | Mã transaction tự sinh không khớp transaction của ApplicationPort. Dùng `tx.id`. | Closed local — API live và E2E-C03. |
| CR-C-NEW-02 | `prisma-interview.repository.ts`, truy vấn danh sách | Giá trị bộ lọc tùy chọn có thể truyền `undefined` vào raw SQL. Bind `null` nhất quán. | Closed local — tải danh sách UI trong Playwright. |
| CR-C-NEW-03 | `interview-detail-page.tsx`, `roomWindow` | Nút vào phòng còn bật ở biên đóng và chỉ nhìn giờ. Kiểm trạng thái/quyền và mốc TTL tối thiểu. | Closed local — FE24, BB-C08–C10. |
| CR-C-NEW-04 | `interview-list-page.tsx`, `loadData` | Kết quả từ lần tải cũ có thể xóa tùy chọn hồ sơ khi ngữ cảnh công ty vừa đổi. Chỉ áp dụng kết quả từ lần tải mới nhất. | Closed local — retest E2E-C04 và tải form trên trình duyệt. |
| CR-C-NEW-05 | `interview-list-page.tsx`, điều hướng lịch | Mục lịch chưa mở được chi tiết từ calendar/agenda. Nối callback điều hướng đến lịch tương ứng. | Closed local — thao tác qua agenda trong Lab 1. |

`npm run lint`, `npm run typecheck` và `npm run build` đều pass. Build Vite có cảnh báo bundle trên 500 kB. Jest chạy ba suite Phân hệ C, **29/29** pass. Vitest chạy bốn suite Phân hệ C và suite luồng FE2, **23/23** pass. Lượt 16/12 chưa đo coverage; số đo 22/12 ở mục 6. Các báo cáo generated nằm trong workspace local.

## 6. Cập nhật 22/12/2026 — Tích hợp UI22 và chạy lại lab

- **Tích hợp UI22 vào Phân hệ C:**
  - `apps/web/src/features/interviews/pages/interview-detail-page.tsx`: bỏ nút điểm danh cũ gọi API không tồn tại; khi `interview.canManage` (recruiter/owner) hiển thị `InterviewAttendance` (UI22) thật; nút mở phiếu đánh giá chỉ hiển thị với vai trò `INTERVIEWER`.
  - `apps/web/src/features/interviews/pages/interview-evaluation-page.tsx`: thay form cũ (`POST /interviews/:id/evaluation` sai contract) bằng `EvaluationScorecard` (UI22) gọi `GET/PUT /interviews/:id/evaluation` đúng version.
  - `apps/web/src/features/interviews/api/interviews.api.ts`: xóa `submitEvaluation`, `recordAttendance`, `SubmitEvaluationPayload` (dead code sai endpoint).
  - Cập nhật test: `interview-detail-page.test.tsx` (mount UI22 + PATCH điểm danh, ẩn khi không có quyền), `interview-evaluation-page.test.tsx` (GET/PUT scorecard, khóa khi không editable, lỗi tải), `interview-room-page.test.tsx`, `interview-list-page.test.tsx` (bỏ ngày cứng `2026-12-01`).
- **Môi trường lab:** tạo `.env.local-demo` (bị Git bỏ qua) trỏ `recruitment_demo` cổng `55432`; chạy `prisma migrate deploy` và `scripts/database/seed-role-demo.mjs`; API chạy với `DATABASE_URL` trỏ `recruitment_demo`.
- **Kết quả chạy lại:**
  - JUnit offline: `mvn -f tests/junit/pom.xml test` → **80 pass, 0 fail** (20 ca C).
  - JUnit live C: `SEED_DEMO_PASSWORD=... mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api -Dtest='InterviewScheduleRulesTest,JoinAccessRulesTest,ModuleCApiTest'` → **21 pass, 0 fail**.
  - Playwright: `npx playwright test tests/e2e/module-c.spec.ts --project=desktop` → **4/4 pass** (52.5 giây).
  - Kiểm chứng live UI22 trên trình duyệt với API/DB thật: recruiter lưu điểm danh interviewer `ATTENDED` → `PATCH /api/interviews/:id/attendance` HTTP 200, DB `attendance=ATTENDED, version=1`; interviewer mở `/interviews/:id/evaluation`, lưu phiếu (5/4/4, `HIRE`) → `PUT /api/interviews/:id/evaluation` HTTP 200, DB `evaluation` ghi đúng điểm, `version=0`; giao diện hiển thị "Đã lưu phiếu đánh giá." (ảnh chụp local ngoài repo).
  - `npm run lint` pass; `npm run typecheck` pass (backend + web); `npm run build --workspace @rms/web` pass (cảnh báo bundle >500 kB); `npx vitest run` trong `apps/web`: **53 file / 294 test pass**; bộ lọc Phân hệ C + evaluations + flows: **7 file / 30 test pass**.
- **Đo coverage Phân hệ C (22/12/2026):**
  - Backend Jest: `npx jest --config jest.config.cjs --coverage --runInBand --coverageDirectory=reports/backend/coverage/module-c --collectCoverageFrom='apps/api/src/modules/interview/**/*.ts' ... apps/api/src/modules/interview` → **4 suite / 80 test pass**. Phạm vi các file Phân hệ C theo `jest.config.cjs` (gồm `policies/`, `rules/`, `services/`; loại trừ `repository/controller/adapter/dto/module`): **100% dòng (299/299), 100% statement (324/324), 100% hàm (55/55), 100% nhánh (151/151)** — vượt ngưỡng 80% dòng / 70% nhánh. Đã bổ sung ca dùng `now` mặc định (bỏ trống `now`) cho `schedule.rules.spec.ts`, `join-access.rules.spec.ts` và ca `NODE_ENV=production` có đủ cấu hình Jitsi cho `interview.service.spec.ts` để phủ kín nhánh. Nếu tính cả các lớp bị cấu hình loại trừ (`controller/repository/adapter/dto`), module đạt 63,14% dòng và 64,19% nhánh; các lớp này được kiểm qua `ModuleCApiTest` live và Playwright, không phải unit Jest.
  - Frontend Vitest: `npx vitest run src/features/interviews --coverage --coverage.include='src/features/interviews/**/*.{ts,tsx}' ...` trong `apps/web` → **6 file / 24 test pass**; **81,17% dòng (1061/1307), 75,77% nhánh (147/194), 51,16% hàm (22/43)** — đạt ngưỡng 80% dòng / 70% nhánh nếu áp cùng ngưỡng. Đã bổ sung `interviews.api.test.ts` (4 ca cho toàn bộ wrapper API: phân trang, lọc, mapping, các route POST) và `interview.routes.test.tsx` (1 ca khai báo route). Chi tiết: `interview.routes.tsx` 100% dòng, `interviews.api.ts` 100% dòng (nhánh 92%, còn dòng 64-65), `interview-room-page.tsx` 100%, `interview-evaluation-page.tsx` 97,56%, `interview-list-page.tsx` 96,16%, `interview-detail-page.tsx` 60,13%. Bộ lọc Phân hệ C + evaluations + flows sau khi thêm test: **9 file / 35 test pass**; `npm run lint` và `npm run typecheck` đạt.
  - Báo cáo local (bị Git bỏ qua): `reports/backend/coverage/module-c/coverage-summary.json`, `reports/frontend/coverage/module-c/coverage-summary.json`.
- **Giới hạn còn lại:** chưa kiểm chứng truyền âm thanh/hình ảnh hai chiều và thu hồi phiên đang kết nối trên Jitsi riêng (cần `JITSI_DOMAIN/APP_ID/APP_SECRET` và hai thiết bị). Các thay đổi đang để uncommitted, chưa commit/push.

## 7. Kiểm thử lại trên Spring Boot — 24/12/2026 (Asia/Saigon)

- Mã được kiểm: `4a0978b` của PR #21. Java 21, Spring Boot 4.2.0 API và worker, Vite tắt mock, PostgreSQL 18.4 QA riêng trên loopback (cổng 55476). Flyway áp dụng V1–V7 lên database trống. Vite cổng 5173 chuyển `/api` tới Spring Boot cổng 3000. Prisma chỉ chuẩn bị và đối soát fixture trong database QA.
- Kết quả 16/12 và 22/12 ở các mục trước là bằng chứng NestJS hoặc unit độc lập. Bảng dưới là kết quả khi HTTP thực sự đi qua Spring Boot.

### Lab 1 — Black-Box

Các ca nghiệp vụ chạy qua API công khai. BB-C08 còn có kiểm chứng Chromium trên hai tài khoản. Kết quả **4 Pass, 4 Fail, 2 chặn/một phần**. Excel dùng trạng thái `Untested` cho hai ca chưa hoàn tất và ghi lý do tại cột Note.

| Ca | Kết quả | Quan sát |
| --- | --- | --- |
| BB-C01 | Pass | Đề xuất từ SHORTLISTED trả 201 PROPOSED. Không có reservation, có 1 outbox event và worker ghi đủ 2 thông báo. |
| BB-C02 | Pass | Với các mốc 14/15/120/121 phút và giờ quá khứ, API trả lần lượt 400/201/201/400/400. |
| BB-C03 | Fail | `POST /interviews/:id/respond` với DECLINED trả 404. Chưa đến bước kiểm trạng thái và thông báo. |
| BB-C04 | Fail | `POST /interviews/:id/respond` với ACCEPTED trả 404. Chưa tạo được lịch xác nhận, reservation hoặc cập nhật hồ sơ qua luồng này. |
| BB-C05 | Blocked | `respond` trả 404 ở bước xác nhận. Chưa kiểm được xung đột 409, rollback và slot liền kề qua luồng thật. |
| BB-C06 | Fail | `POST /interviews/:id/reschedule` trả 404 trên fixture CONFIRMED. Chưa kiểm đổi lịch nguyên tử. |
| BB-C07 | Fail | `POST /interviews/:id/cancel` trả 404 trên fixture CONFIRMED. Chưa kiểm nhả reservation và lùi hồ sơ qua API. |
| BB-C08 | Pass | Với lịch CONFIRMED chuẩn bị sẵn, candidate và interviewer đều nhận HTTP 200, TTL 300 giây và thấy màn hình tham gia của `meet.jit.si` trong iframe. |
| BB-C09 | Một phần | Trước giờ mở và sau mốc đóng khoảng 2 giây đều trả 409 TIME_CONFLICT. Chưa kiểm HTTP đúng khoảnh khắc `end + 30 phút` vì runtime dùng đồng hồ thực, không cố định clock. |
| BB-C10 | Pass | Outsider 403, tài khoản LOCKED không đăng nhập được (401), người được phân công trong công ty SUSPENDED nhận 403. |

### Lab 3A — API live

`mvn -B -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api -Dtest=ModuleCApiTest` → **1 chạy, 1 fail, 0 skip**. Surefire báo cleanup tại `cancel:167` nhận 404 thay vì 200. Kiểm riêng bằng Black-Box xác nhận `respond` cũng trả 404. Các bước xác nhận, xung đột lịch, join và hủy sau đó trong chính ca này chưa hoàn tất. Bổ sung `mvn -B -f backend/pom.xml -pl core -Dtest=InterviewRulesTest test` → **2/2 unit Pass** trên Java core.

### Lab 3B — Playwright

`npx playwright test tests/e2e/module-c.spec.ts --project=desktop --workers=1 --retries=0` → **0/4 Pass**, cả 4 ca đã được chạy. C03/C04 gặp giới hạn đăng nhập 429 ở lượt đầu. Chạy lại hai ca sau khi hết cửa sổ giới hạn đã qua đăng nhập và xác nhận cùng lỗi 404 như C01/C02.

| Ca | Kết quả | Bước cuối quan sát được |
| --- | --- | --- |
| E2E-C01 | Fail | Tạo lịch 201. Trace ghi `respond` 404, bản in lỗi ghi `cancel` 404 ở cleanup. |
| E2E-C02 | Fail | `respond` và `cancel` cleanup trả 404. Chưa đến kiểm rollback 409 hoặc slot liền kề. |
| E2E-C03 | Fail | Lượt chạy lại tạo lịch 201, `respond` và cleanup 404. Chưa đến đổi lịch. |
| E2E-C04 | Fail | Lượt chạy lại tạo lịch 201, `respond` và cleanup 404. Chưa đến bước mở phòng của suite gốc. Kiểm độc lập bằng lịch CONFIRMED đạt theo BB-C08. |

### Lab 4 — Giới hạn nghiệm thu

- UI22 trên Spring Boot: `GET evaluation-context`, `PATCH attendance` và `GET evaluation` trả 404 với phiên hợp lệ. Luồng lưu điểm danh/phiếu đánh giá chưa chạy được. Các mục đóng lỗi trong Lab 4 trước đây áp dụng cho NestJS.
- Jitsi: thấy màn hình tham gia ở cả hai vai trò. Chưa kiểm âm thanh/hình ảnh hai chiều và thu hồi phiên trên Jitsi riêng.
- Bằng chứng local: `tests/junit/target/surefire-reports/TEST-com.rms.api.ModuleCApiTest.xml`, `backend/core/target/surefire-reports/`, `.spring-lab-qa/blackbox.json`, `.spring-lab-qa/room-browser.json` và báo cáo/trace Playwright trong `.spring-lab-qa/`. Bảng trên ghi kết quả đã trích từ các báo cáo.

## 8. Kiểm thử lại sau khi bổ sung API Phân hệ C trên Spring Boot — 24/12/2026

Lượt này dùng Java 21, Spring Boot API/worker, PostgreSQL 18.4 QA qua loopback và Vite tắt mock. R69–R71 triển khai phản hồi, đổi và hủy lịch theo contract hiện hành. R47–R52 cung cấp ngữ cảnh đánh giá, điểm danh, đọc/lưu phiếu, hoàn tất và no-show cho UI22. Phần ghi lịch dùng khóa giao dịch, version và ràng buộc PostgreSQL để chống trùng giữa các request đồng thời.

### Lab 1 — Black-Box

**9 Pass, 0 Fail, 1 một phần (BB-C09).** Các ca nghiệp vụ dùng HTTP thực và kiểm dữ liệu trong PostgreSQL QA. BB-C08 có kiểm chứng Chromium riêng và cả trong Playwright.

| Ca | Kết quả | Quan sát |
| --- | --- | --- |
| BB-C01 | Pass | 201 PROPOSED, chưa giữ reservation. Spring worker ghi 2/2 thông báo. |
| BB-C02 | Pass | 14/15/120/121 phút và giờ quá khứ lần lượt trả 400/201/201/400/400. |
| BB-C03 | Pass | DECLINED trả 200, chưa giữ slot, recruiter nhận 1 thông báo. |
| BB-C04 | Pass | Hai lần chấp nhận xác nhận lịch, tạo 2 reservation, hồ sơ lên INTERVIEW_SCHEDULED. |
| BB-C05 | Pass | Slot trùng trả 409 TIME_CONFLICT, phản hồi cuối rollback; slot liền kề xác nhận được. |
| BB-C06 | Pass | Lịch cũ giữ slot đến khi lịch thay thế CONFIRMED. Sau đó lịch cũ CANCELLED/RESCHEDULED, nhả reservation trong cùng giao dịch. |
| BB-C07 | Pass | Hủy lịch xác nhận cuối trả 200, nhả reservation và đưa hồ sơ về SHORTLISTED. Join lịch đã hủy trả 409. |
| BB-C08 | Pass | Candidate và interviewer nhận join 200, TTL 300 giây, mở màn hình tham gia Jitsi. |
| BB-C09 | Một phần | HTTP quá sớm và sau mốc đóng khoảng hai giây đều trả 409 TIME_CONFLICT. Test Java core với clock cố định xác nhận đúng mốc end+30p. Chưa bắn HTTP đúng khoảnh khắc ranh giới bằng đồng hồ live. |
| BB-C10 | Pass | Outsider 403, đăng nhập tài khoản LOCKED 401, công ty SUSPENDED 403. |

### Lab 3 — API live và Playwright

- `mvn -B -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api -Dtest=ModuleCApiTest` → **1/1 đạt**. Ca kiểm cả 409 khi cạnh tranh xác nhận, join, outsider, rollback và cleanup. Lượt đầu một lịch QA giữ chỗ sau timeout trình duyệt làm API live gặp 409 sớm. Đã hủy lịch QA qua API rồi chạy lại bằng hồ sơ mới.
- `mvn -B -f backend/pom.xml -pl core -Dtest=InterviewRulesTest test` → **2/2 đạt**, gồm kiểm tra ranh giới join ở clock cố định.
- `npx playwright test tests/e2e/module-c.spec.ts --project=desktop --workers=1 --retries=0` → **4/4 đạt**. C01 phản hồi/decline, C02 rollback chống trùng, C03 đổi và hủy lịch, C04 mở iframe Jitsi. Đã sửa bộ chờ response C04 để so đường dẫn request và nhận đúng response khi dùng Vite proxy.

### Lab 4 — Kiểm lại UI22 và giới hạn

- API live UI22: context 200, điểm danh 200, phiên bản cũ 409, người ngoài phiếu 403, lưu/đọc lại phiếu 200, gỡ điểm danh sau khi có phiếu 409, hoàn tất 200 và trạng thái hồ sơ INTERVIEWED, no-show 200.
- Provider Jitsi công khai chỉ dùng để kiểm màn hình tham gia. Chưa kiểm âm thanh/hình ảnh hai chiều hoặc ngắt một phiên đang kết nối trên Jitsi riêng. Kiểm HTTP chỉ xác nhận quyền join bị chặn sau khi hủy.
- Bằng chứng local: Surefire tại `tests/junit/target/surefire-reports/` và `backend/core/target/surefire-reports/`, kết quả HTTP/Chromium và Playwright JSON tại `.spring-lab-qa/`. Báo cáo 24/12 trước khi triển khai ở mục 7 được giữ làm mốc đối chiếu.

## 9. Xác minh lại BB-C09 trên HTTP thật — 27/12/2026 (Asia/Saigon)

Mục 7 và 8 để BB-C09 ở trạng thái "một phần" vì khi đó chỉ bắn HTTP với đồng hồ thực (quá sớm và sau mốc đóng khoảng 2 giây); đúng khoảnh khắc `end_at + 30 phút` mới chỉ được kiểm bằng unit test Java core với clock cố định, chưa có bằng chứng HTTP đi hết controller, filter, service và PostgreSQL. Lượt này bổ sung bằng chứng đó, không sửa logic nghiệp vụ.

### Cách kiểm

- Test tích hợp HTTP mới `backend/api/src/test/java/vn/rms/api/interview/InterviewJoinWindowApiIntegrationTest.java` (Spring Boot Test, MockMvc, PostgreSQL `17.6-alpine` qua Testcontainers, Flyway V1–V7). Chỉ nguồn thời gian của join (`SELECT clock_timestamp()` truy vấn qua `JdbcTemplate`) được cố định bằng `@MockitoSpyBean`; mọi lệnh JDBC khác vẫn đi tới PostgreSQL thật. Nhờ vậy đã bắn HTTP đúng các mốc `start_at - 10 phút`, `start_at - 10 phút - 1 ms`, `end_at + 30 phút` và `end_at + 30 phút - 1 ms`.
- Lượt live: API Spring Boot thật (jar `rms-api-1.0.0-SNAPSHOT.jar`, Flyway V1–V7, `RMS_FLYWAY_ENABLED=true`) trên PostgreSQL `17.6-alpine` tạm cổng `55490`, API cổng `3100`, origin `http://127.0.0.1:5173`. Kịch bản gọi `POST /api/interviews/{id}/join` với phiên candidate hợp lệ (`Authorization: Bearer`, `Origin`, `X-CSRF-Token`) trên lịch `CONFIRMED` tạo bằng `clock_timestamp()` của database. Container và API tạm đã xóa sau khi chạy.

### Kết quả HTTP với clock DB cố định

`./backend/mvnw -B -f backend/pom.xml -pl api -am -Dtest=InterviewJoinWindowApiIntegrationTest -Dsurefire.failIfNoSpecifiedTests=false test` → **3 chạy, 3 đạt, 0 lỗi, 0 bỏ qua** (test class 23,10 giây; tổng 41,194 giây, `BUILD SUCCESS`).

| Ca | Thời điểm join so với cửa sổ `[start_at - 10p, end_at + 30p)` | Kết quả mong đợi | Kết quả thực tế qua HTTP |
| --- | --- | --- | --- |
| Quá sớm 15 phút | `start_at - 25 phút` | 409 `TIME_CONFLICT` | 409 `TIME_CONFLICT`, không có `token`/`roomConfig` |
| Sớm 1 ms | `start_at - 10 phút - 1 ms` | 409 `TIME_CONFLICT` | 409 `TIME_CONFLICT`, không có `token`/`roomConfig` |
| Đúng mốc mở | `start_at - 10 phút` | 200, TTL 300 | 200, `Cache-Control: no-store`, `ttlSeconds` 300, `roomName` `rms-<id>`, có `token` |
| Còn 1 giây | `end_at + 30 phút - 1 s` | 200, TTL 1 | 200, `ttlSeconds` 1, `expiresAt` = giờ cố định + 1 giây, có `token` |
| Đúng mốc đóng | `end_at + 30 phút` | 409 `TIME_CONFLICT` | 409 `TIME_CONFLICT`, không có `token`/`roomConfig` |
| Quá mốc đóng 1 ms | `end_at + 30 phút + 1 ms` | 409 `TIME_CONFLICT` | 409 `TIME_CONFLICT`, không có `token`/`roomConfig` |

### Kết quả HTTP với đồng hồ thực (API Spring Boot + PostgreSQL tạm)

| Kịch bản | Lệch so với cửa sổ | HTTP | Mã | Token/roomConfig | Ghi chú |
| --- | --- | --- | --- | --- | --- |
| Vào sớm 15 phút trước `start_at` (còn 5 phút mới mở cửa sổ) | trước mốc mở 5 phút | 409 | `TIME_CONFLICT` | Không | `Interview room is not open yet (opens 10 minutes before start)` |
| Join sau mốc đóng | +6 ms | 409 | `TIME_CONFLICT` | Không | `Interview room has expired (closes 30 minutes after end time)` |
| Join khi còn 14,994 giây tới mốc đóng | −14,994 s | 200 | — | Có | `Cache-Control: no-store`, `ttlSeconds` 14 |
| Cửa sổ vừa mở khoảng 2 giây | mới mở | 200 | — | Có | `ttlSeconds` 300 |

Thời điểm mốc đóng và thời điểm gọi được ghi theo `clock_timestamp()`/đồng hồ máy khi chạy; request live chạm +6 ms sau mốc đóng, còn đúng mốc tuyệt đối (+0 ms) được tái lập ổn định bằng test clock cố định ở trên. Cả hai nguồn đều cho cùng kết luận: tại và sau `end_at + 30 phút` bị từ chối 409, không cấp token.

### Cập nhật kết quả

- **Lab 1 Phân hệ C: 10/10 Pass, 0 Fail, 0 Untested/một phần.** BB-C09 chuyển `Untested` → `Pass` ngày `27/12/2026` trong sheet `Module_C` của `Lab1_BlackBox_TestCases_RMS.xlsx`; các ô đếm và sheet `Test Report` được cập nhật theo (Phân hệ C 10 Pass; toàn hệ thống 10 Pass / 38 Untested / 48 ca, coverage 20,83%).
- Dòng Phân hệ C trong `Lab4_Test_Report_And_RTM_RMS.docx` và `TEAM_WORK_PLAN.md` cập nhật theo kết quả trên.
- Không thay đổi mã sản phẩm, schema, migration hay API contract.

### Giới hạn còn lại

- Jitsi công khai mới kiểm màn hình tham gia; chưa kiểm âm thanh/hình ảnh hai chiều và thu hồi phiên trên Jitsi riêng.
- Chưa chạy lại toàn bộ `./backend/mvnw -B -f backend/pom.xml verify` trên nhánh này; CI `java-backend` của PR sẽ chạy đủ. Chưa đo coverage cho test mới. Không chạy lại Playwright/Jest của Phân hệ C vì lượt này không sửa mã sản phẩm.
