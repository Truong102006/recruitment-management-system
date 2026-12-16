# Kết quả kiểm thử Phân hệ C — Đặng Trần Thiện (24521657)

- Ngày kiểm thử **16/12/2026 (Asia/Saigon)**. Nhánh **`feat/module-c`**, kiểm chứng local, chờ review.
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

- `mvn -f tests/junit/pom.xml test` — **30 unit pass**, gồm 20 ca C và 10 ca mẫu Function4. Bộ live API dừng theo `Assumptions` khi chưa bật cờ.
- `mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api` — **31 pass, 0 fail**, gồm 1 ca live. Ca live dùng `SEED_DEMO_PASSWORD` và `RMS_MODULE_C_APPLICATION_ID` với một fixture `SHORTLISTED` riêng, có recruiter, candidate và interviewer từ seed demo. Ca kiểm tra biên HTTP, đề xuất, phản hồi, xác nhận, overlap rollback, hai xác nhận cạnh tranh, join hợp lệ, outsider và hủy lịch cuối.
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

`npx playwright test tests/e2e/module-c.spec.ts --project=desktop` — **4/4 pass** trên Chromium với API và PostgreSQL thật. Mỗi ca có ảnh đính kèm trong [báo cáo HTML](../../../../../reports/e2e/html/index.html). [JUnit XML](../../../../../reports/e2e/junit.xml).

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

`npm run lint`, `npm run typecheck` và `npm run build` đều pass. Build Vite có cảnh báo bundle trên 500 kB. Jest chạy ba suite Phân hệ C, **29/29** pass. Vitest chạy bốn suite Phân hệ C và suite luồng FE2, **23/23** pass. Chưa đo coverage trong đợt này. Các báo cáo generated nằm trong workspace local.
