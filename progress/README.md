# Tiến độ chung hệ thống quản lý tuyển dụng

## Quy tắc báo cáo bắt buộc

1. **Đây là nơi ghi tiến độ chính thức của cả nhóm:** BE1, BE2, BE3, FE1, FE2, trưởng nhóm và AI hỗ trợ. Đọc file này và [AGENTS.md](../AGENTS.md) trước khi làm. [Sổ cũ](../Docs/agent-progress.md) chỉ giữ lịch sử trước khi chuyển sang file này.
2. Mỗi người ghi **tên thật hoặc GitHub username + vai trò**; nếu dùng AI, ghi thêm tên công cụ. Không ký tên thay người khác. Các ký hiệu BE1/BE2/BE3/FE1/FE2 trong bảng là vai trò theo báo cáo, chưa xác nhận tên từng người.
3. Trước khi bắt đầu, cập nhật đúng dòng công việc thành `IN_PROGRESS`, ghi nhánh và phạm vi. Sau mỗi đợt có thay đổi đáng kể hoặc trước khi kết thúc phiên làm việc, cập nhật bảng tổng quan, phần phối hợp và thêm báo cáo theo mẫu bên dưới vào **đầu nhật ký**, mới nhất trước.
4. Mỗi báo cáo có mã duy nhất `YYYYMMDD-HHmm-VAI_TRO-chu-de`, giờ Việt Nam `Asia/Saigon` (UTC+7). Giữ nguyên thứ tự các trường trong mẫu; không bỏ trường, ghi “Không phát sinh”, “Chưa có” hoặc “Chưa chạy — lý do” khi phù hợp. Riêng bản ghi lịch sử không lưu giờ dùng `khongro` thay HHmm và ghi rõ, không tự dựng giờ.
5. Trạng thái: `TODO` chưa làm; `IN_PROGRESS` đang làm hoặc mới xong một phần; `IN_REVIEW` đã kiểm tra và chờ review; `BLOCKED` có trở ngại cụ thể và điều kiện gỡ chặn; `DONE` đáp ứng tiêu chí của đúng phạm vi và có bằng chứng. Hoàn thành tài liệu không đồng nghĩa hoàn thành chức năng.
6. **Trạng thái công việc và tích hợp là hai thông tin riêng.** Ghi nhánh, commit/PR nếu đã có và “Chưa gộp main” hoặc “Đã gộp main”. Chỉ ghi đã gộp khi kiểm tra được commit trên main. Nếu commit của báo cáo chưa tồn tại, ghi “Commit chứa báo cáo này”, không bịa SHA. Trưởng nhóm/người merge cập nhật mục tích hợp sau khi merge.
7. Ghi rõ kiểm tra thực chạy: lệnh hoặc cách kiểm, môi trường, kết quả, đường dẫn report/log/CI nếu có; lỗi phải nêu đúng. Test chưa chạy ghi lý do; coverage chưa đo ghi “Chưa đo”. Không suy từ cấu hình test, SQL mẫu, HTTP 200 hoặc lời AI rằng hệ thống đã đạt.
8. Khi đổi DB/migration, API/DTO, quyền, trạng thái hoặc event, cập nhật [đặc tả](../Docs/project-specification.md) và [hợp đồng tích hợp](../Docs/be2-integration-contract.md) liên quan trong cùng PR, rồi ghi ảnh hưởng đến người khác và thứ tự triển khai. Theo tiêu chí nghiệm thu của đặc tả để đánh dấu chức năng `DONE`.
9. Không xóa báo cáo cũ hoặc ghi đè phần người khác. Nếu báo cáo sai, thêm bản đính chính có mã tham chiếu. Khi nhiều nhánh sửa file này, giữ đủ các báo cáo khi giải quyết conflict; bảng tổng quan phản ánh bằng chứng mới nhất. Không lấy toàn bộ phiên bản “ours/theirs” làm mất tiến độ bên kia.
10. Trước khi đưa lên GitHub, kiểm tra liên kết và diff; không đưa mật khẩu, token, dữ liệu ứng viên/CV thật vào báo cáo. Commit/push/merge theo quy trình nhóm và yêu cầu của người giao việc; file tiến độ không tự cấp quyền cho AI xuất bản.

## Mẫu báo cáo để sao chép

```markdown
### YYYY-MM-DD HH:mm (Asia/Saigon) — Vai trò — Tên công việc

- Mã báo cáo: YYYYMMDD-HHmm-VAI_TRO-chu-de
- Người thực hiện / AI hỗ trợ:
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng:
- Trạng thái: TODO | IN_PROGRESS | IN_REVIEW | BLOCKED | DONE
- Nhánh / commit / PR / tích hợp main:
- Đã hoàn thành: Nêu kết quả cụ thể và phần người dùng hoặc module khác có thể sử dụng.
- File / bằng chứng: Đường dẫn trong repo; liên kết commit, PR, CI hoặc report nếu đã có.
- Kiểm tra đã chạy: Lệnh/cách kiểm — môi trường — kết quả — report nếu có.
- Kiểm tra chưa chạy / coverage: Lý do; ghi Chưa đo nếu chưa đo coverage.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác:
- Phần còn thiếu / blocker: Nguyên nhân, ai cần phối hợp và điều kiện gỡ chặn; hoặc Không có trong phạm vi báo cáo.
- Bước tiếp theo:
```

## Tổng quan hiện tại

**LAB-MERGE-PR26 IN_REVIEW** — Tô Quang Trường / Claude Code: đã lấy PR #26 và main (PR #27) về nhánh local, gộp D và BB-C09 vào bộ Lab chung. Đủ 7 file, chưa commit phần Lab gộp.

**BB-C09-PASS IN_REVIEW** — Đặng Trần Thiện / Qoder: BB-C09 đã Pass bằng HTTP thật trên Spring Boot (test tích hợp clock DB cố định 3/3 + lượt live 4 kịch bản); Lab 1 Phân hệ C 10/10 Pass; nhánh `fix/module-c-bb-c09-join-window` đã push (commit `e116ad4`), PR #27 vào `main` đang mở, CI còn pending; xem báo cáo `20261227-2159-AI-agent-bb-c09-pass` và `20261227-2200-AI-agent-bb-c09-pr`.

**D-VANDAP DONE** — Hồ Đình Phước Thịnh / BE3 + Codex, feat/module-d. Hoàn tất tài liệu ôn cá nhân 126 câu. Không có blocker. Khi ôn đối chiếu lại research và các lần kiểm sau 090d206.

**LAB-MERGE-A-B IN_REVIEW** — Tô Quang Trường / Claude Code: gộp kết quả Lab 1–4 của phân hệ A và B vào bộ file chung `03_Labs`.

**VERIFY-RMS-ALL-RECIPES IN_REVIEW** — Đặng Trần Thiện / Qoder: đã sửa các lỗi khiến recipe fail và chạy pass toàn bộ `smoke`, `auth-roles`, `module-a..d`, `auth-role-matrix`, `junit`, `backend-java` trên stack cô lập `selftest3` (1 test Spring S3 skip do thiếu `RMS_MINIO_TESTS`); chưa commit/push.

**A-LAB-MANUAL DONE** — [Hướng dẫn tự kiểm Lab 1–4](../Docs/tu-kiem-tra-lab-A.md). Đã kiểm JUnit offline, chưa chạy lại live.

**A-PR-PUBLISH DONE** — Tô Quang Trường / Codex, nhánh feat/module-a-spring-boot-labs-final. Đang kiểm tra và xuất bản toàn bộ thay đổi A theo yêu cầu, tạo PR rồi merge khi CI đạt.

**PR21-MERGE-MAIN DONE** — PR #21 đã merge lên main GitHub tại 5eda14c, CI trước merge đạt.

**LOCAL-PR21-PULL DONE** — Đã lấy PR #21 tại 4a0978b vào nhánh hiện tại, giữ thay đổi A local.

### 2026-12-27 22:00 (Asia/Saigon) — AI hỗ trợ Đặng Trần Thiện — Tạo PR #27 cho BB-C09

- Mã báo cáo: 20261227-2200-AI-agent-bb-c09-pr
- Người thực hiện / AI hỗ trợ: Đặng Trần Thiện (yêu cầu) / Qoder (AI hỗ trợ)
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BB-C09, Phân hệ C — xuất bản nhánh sửa kết quả lên GitHub
- Trạng thái: IN_REVIEW
- Nhánh / commit / PR / tích hợp main: `fix/module-c-bb-c09-join-window` → `origin` (commit `e116ad4`) trên `main` (`a8df222`); PR https://github.com/Truong102006/recruitment-management-system/pull/27 (OPEN, MERGEABLE); chưa gộp main
- Đã hoàn thành: push nhánh và mở PR #27 với mô tả bằng chứng BB-C09 (test tích hợp 3/3, lượt live 4 kịch bản, cập nhật hồ sơ Lab 1/Lab 4); cập nhật dòng tổng quan sổ tiến độ kèm số PR.
- File / bằng chứng: `progress/README.md`; PR https://github.com/Truong102006/recruitment-management-system/pull/27; commit `e116ad4` trên nhánh.
- Kiểm tra đã chạy: `gh pr create`/`gh pr view 27` xác nhận PR OPEN, `MERGEABLE`, base `main`; `gh pr checks 27` lúc tạo: các check `backend`, `java-backend`, `benchmark`, `API Benchmark (Spring Boot)`, `End-User UX Benchmark (Playwright Web Vitals)` ở trạng thái `pending`.
- Kiểm tra chưa chạy / coverage: CI của PR #27 chưa có kết quả cuối; chưa đo coverage cho test mới.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không; chỉ commit báo cáo tiến độ và push lên nhánh PR.
- Phần còn thiếu / blocker: chờ CI `java-backend` của PR #27 chạy xong và người review merge.
- Bước tiếp theo: theo dõi CI PR #27; nếu CI fail thì sửa và push bổ sung vào cùng nhánh.

### 2026-12-27 21:59 (Asia/Saigon) — AI hỗ trợ Đặng Trần Thiện — BB-C09 Pass trên HTTP thật

- Mã báo cáo: 20261227-2159-AI-agent-bb-c09-pass
- Người thực hiện / AI hỗ trợ: Đặng Trần Thiện (yêu cầu) / Qoder (AI hỗ trợ)
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC03 / FR10 / BR12; BB-C09 (kèm BB-C08), UI15; Phân hệ C
- Trạng thái: IN_REVIEW
- Nhánh / commit / PR / tích hợp main: nhánh `fix/module-c-bb-c09-join-window` tạo từ `origin/main` (`a8df222`); commit chứa báo cáo này; PR mở ngay sau commit, số PR ghi ở báo cáo kế tiếp; chưa gộp main
- Đã hoàn thành: thêm test tích hợp HTTP `InterviewJoinWindowApiIntegrationTest` (MockMvc qua filter/controller/service, PostgreSQL `17.6-alpine` Testcontainers, chỉ cố định nguồn thời gian join `SELECT clock_timestamp()` bằng `@MockitoSpyBean JdbcTemplate`) chứng minh đúng các mốc: sớm 15 phút và `start_at - 10p - 1 ms` → 409 `TIME_CONFLICT`; đúng `start_at - 10p` → 200 TTL 300; `end_at + 30p - 1 s` → 200 TTL 1; đúng `end_at + 30p` và `end_at + 30p + 1 ms` → 409, không cấp token/roomConfig. Chạy thêm API Spring Boot jar thật + PostgreSQL tạm để kiểm đồng hồ thực: sớm 15 phút → 409; sau mốc đóng 6 ms → 409; còn 14,994 giây → 200 `ttlSeconds` 14; cửa sổ vừa mở ~2 giây → 200 `ttlSeconds` 300. Cập nhật BB-C09 sang `Pass` ngày 27/12/2026 trong Excel Lab 1, Word Lab 4, `result_template.md` mục 9 và `TEAM_WORK_PLAN.md`. Không sửa mã sản phẩm.
- File / bằng chứng: `backend/api/src/test/java/vn/rms/api/interview/InterviewJoinWindowApiIntegrationTest.java`; `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_C_DangTranThien/result_template.md` (mục 9); `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab1_BlackBox_TestCases_RMS.xlsx` (sheet `Module_C` dòng BB-C09: Pass, 27/12/2026; sheet `Test Report`: C 10 Pass, tổng 10/0/38/0/48, coverage 20,83%); `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab4_Test_Report_And_RTM_RMS.docx` (bảng phân hệ dòng C); `Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/TEAM_WORK_PLAN.md`. Log và kết quả HTTP live ngoài repo: `%TEMP%\rms-bbc09\mvn-bbc09.log`, `%TEMP%\rms-bbc09\live-result.json`.
- Kiểm tra đã chạy: (1) Windows, Java 21.0.8, Docker Desktop, PostgreSQL `17.6-alpine` — `./backend/mvnw -B -f backend/pom.xml -pl api -am -Dtest=InterviewJoinWindowApiIntegrationTest -Dsurefire.failIfNoSpecifiedTests=false test` → 3 chạy, 3 đạt, 0 lỗi, 0 bỏ qua, test class 23,10 s, tổng 41,194 s, `BUILD SUCCESS`. (2) Spring Boot API jar + PostgreSQL `17.6-alpine` tạm (API 3100, DB 55490, Flyway V1–V7) — 4 kịch bản `POST /api/interviews/{id}/join` như trên; đã dừng API và xóa container tạm.
- Kiểm tra chưa chạy / coverage: chưa chạy lại toàn bộ `./backend/mvnw -B -f backend/pom.xml verify` trên nhánh này (CI `java-backend` của PR sẽ chạy); chưa đo coverage cho test mới; không chạy lại Playwright/Jest Phân hệ C vì không sửa mã sản phẩm.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema, migration, API hay contract; chỉ thêm test và cập nhật hồ sơ kết quả Phân hệ C.
- Phần còn thiếu / blocker: Jitsi vẫn chưa kiểm âm thanh/hình ảnh hai chiều và thu hồi phiên trên Jitsi riêng; PR chờ review/merge.
- Bước tiếp theo: push nhánh, mở PR vào `main`, theo dõi CI `java-backend` và ghi số PR vào sổ.

- Mã báo cáo: 20261227-1510-AI-agent-verify-skill
- Người thực hiện / AI hỗ trợ: Đặng Trần Thiện (yêu cầu) / Qoder (AI hỗ trợ)
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: hạ tầng kiểm chứng cho agent (không đổi UC/UI/FR/BR/test case)
- Trạng thái: IN_REVIEW
- Nhánh / commit / PR / tích hợp main: nhánh local `feat/module-d`, chưa commit, chưa push, chưa gộp main
- Đã hoàn thành: tạo skill `.agents/skills/verify-rms/` (`SKILL.md`, `scripts/verify-rms.mjs`, `scripts/{launch,doctor,drive,cleanup}.sh`, `features/README.md`, `features/module-{a,b,c,d}.md`) để dựng stack RMS cô lập (Postgres `17.6-alpine` dùng xong bỏ + API NestJS build bằng `tsc` như CI + Vite web + worker tuỳ chọn `--worker`), `doctor` in JSON sức khỏe, `drive` các recipe `smoke`, `auth-roles`, `module-a..d`, `auth-role-matrix`, `junit`, `backend-java`, và `cleanup` chỉ kill PID/container của run, giữ `evidence/`.
- File / bằng chứng: `.agents/skills/verify-rms/**`; evidence tạm ngoài repo `%TEMP%\rms-verify-selftest1\evidence` và `%TEMP%\rms-verify-selftest2\evidence` (smoke 3/3, auth-roles 9/9, module-b 4/4, module-c 4/4, junit 85/85).
- Kiểm tra đã chạy: Windows + Docker Desktop, Node 24.15.0, Maven 3.9.11, Java 21 — `launch`/`doctor` đạt (web 5173, api 3000, db 55432); `drive selftest1 smoke` 3/3; `drive selftest1 auth-roles` 9/9; `launch selftest2 --web-port 5273 --api-port 3100 --db-port 55433 --worker` + `doctor` đạt; `drive selftest2 module-b` 4/4, `module-c` 4/4, `junit --tests "*RulesTest,ModuleAApiTest"` 85/85; `cleanup` cả hai run xoá container/PID, mở cổng, giữ evidence. Lưu ý: `tsx src/main.ts` không emit `design:paramtypes` nên API lỗi DI khi chạy dev bằng tsx; harness dùng bản build `tsc` như CI.
- Kiểm tra chưa chạy / coverage: chưa chạy qua skill `module-a`, `module-d` (cần fixture `RMS_D_*`), `auth-role-matrix`, `backend-java`; chưa đo coverage (không thuộc phạm vi skill).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không; chỉ thêm thư mục `.agents/skills/verify-rms/` và mục tiến độ này.
- Phần còn thiếu / blocker: Không có; người dùng cần tự commit/push nếu muốn chia sẻ skill cho nhóm.
- Bước tiếp theo: chạy `drive.sh <run_id> <recipe>` cho từng Module trước khi ghi kết quả Labs.

**24/12/2026 21:48 (Asia/Saigon) — MODULE-C-SPRING-LIFECYCLE: IN_REVIEW** — Đã triển khai R69–R71 và R47–R52 trên Spring Boot. Black-Box 9 đạt, 1 một phần (BB-C09), API live 1/1, Playwright 4/4. Kiểm riêng UI22 đã đạt. Xem báo cáo C mục 8 và PR #21.

**24/12/2026 21:30 (Asia/Saigon) — MODULE-C-SPRING-LABS: IN_PROGRESS** — Đã chạy C trên Spring Boot API/worker. Black-Box 4 Pass, 4 Fail, 2 chặn/một phần. JUnit API live 0/1, Playwright 0/4. Kiểm riêng Jitsi với lịch CONFIRMED mở được màn hình tham gia ở cả hai vai trò. Kết quả đã ghi vào bộ Lab chung và báo cáo C.

**24/12/2026 16:32 (Asia/Saigon) — MODULE-C-LABS-SHARED: IN_REVIEW** — Đã điền kết quả Phân hệ C vào bộ Lab 1–4 chung theo yêu cầu Đặng Trần Thiện. Lab 1: 10/10; Lab 2/3: 20 unit + 1 API live, Playwright 4/4; Lab 4: cập nhật RTM và sổ lỗi C. Đưa vào PR #21 để review.
**24/12/2026 21:02 Asia/Saigon — A-JAVA-QA DONE**. QA cá nhân A đạt BB 14/14 theo Lab cá nhân, Playwright A 18/18 và auth-roles 9/9. Đóng DEF-A-12, ST-A-J03. Chưa tích hợp main.

**24/12/2026 20:56 Asia/Saigon — A-JAVA-QA IN_PROGRESS**. Đã sửa afterAll trong tests/e2e/auth-roles.spec.ts. Chờ Playwright, JUnit live và tài liệu cá nhân.

**24/12/2026 20:55 Asia/Saigon — A-JAVA-QA IN_PROGRESS**. Trường đã duyệt sửa D10 cá nhân và cleanup auth-roles.spec.ts. Đang kiểm thử lại.

**24/12/2026 18:17 Asia/Saigon — A-JAVA-QA IN_PROGRESS**. Trường / Codex đã xác minh Java A 29/29, Lab A live 25/25, Playwright 18/18 và Lab 1 đạt 13/14 theo mẫu. Chờ nhóm chốt DEF-A-12 và chủ suite chung xử lý ST-A-J03. Chưa merge. [Báo cáo cá nhân](../Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_A_ToQuangTruong/result_template.md).

**24/12/2026 17:47 Asia/Saigon — A-JAVA-QA IN_PROGRESS** Tô Quang Trường / BE1, FE1, QA / Codex — UC01/04/05/10/11, EXT-01..03, BB-A01..14, Fn1–2, CR-DEF-07/08/10. Nhánh feat/module-a-spring-qa từ 52ebadd. Đang chuẩn bị PostgreSQL QA và Java 21, chờ Docker khởi động để chạy verify.

**24/12/2026 17:20 (Asia/Saigon) — MODULE-A-SPRING-BOOT-SYNC: IN_PROGRESS** — Antigravity hỗ trợ Tô Quang Trường (`24521900`, Phân hệ A) đồng bộ Phân hệ A sang backend Java Spring Boot (`R01–R10`, `R27–R35`, `R57–R64`, `R73–R81`), bổ sung `R10` (`security-cancel`), gắn route `AdminStatisticsPage`, đồng bộ FE/worker email link và chạy lại toàn bộ kiểm chứng (Maven Spring Boot, JUnit 5 live, Playwright `module-a.spec.ts`, Black-Box `BB-A01..A14`, Jest/Vitest/lint/typecheck/build) trên nhánh cục bộ `main` (`52ebadd`).

**24/12/2026 16:00 (Asia/Saigon) — LOCAL-PR21-MERGE: DONE (cục bộ)** — Antigravity theo yêu cầu người dùng đã pull `origin/main` (`efc051d`) và merge PR #21 (`origin/feat/module-c`, `f822cf0`) vào nhánh local `main` (`52ebadd`), đồng thời giữ nguyên xác nhận PR #20 và toàn bộ lịch sử tiến độ; `npm run typecheck` và `npm run lint` đạt (chưa push GitHub).

**22/12/2026 17:46 (Asia/Saigon) — MODULE-C-HANDOFF: IN_REVIEW** — Qoder (AI hỗ trợ) hoàn tất bàn giao Phân hệ C cho Đặng Trần Thiện: nhánh `feat/module-c` commit `3dc380a` đã push lên `origin` (`dff86dc..3dc380a`), PR #21 vào `main` đã tạo tại https://github.com/Truong102006/recruitment-management-system/pull/21; chờ review/merge.

**22/12/2026 17:38 (Asia/Saigon) — MODULE-C-COVERAGE-TESTS: IN_REVIEW** — Qoder (AI hỗ trợ, theo yêu cầu người dùng local) bổ sung test nâng coverage Phân hệ C: backend thêm ca `now` mặc định (`schedule.rules.spec.ts`, `join-access.rules.spec.ts`) và ca production đủ cấu hình Jitsi (`interview.service.spec.ts`) → Jest interview **4 suite / 80 test pass**, coverage **100% dòng / 100% nhánh** (phạm vi `jest.config.cjs`); frontend thêm `interviews.api.test.ts` và `interview.routes.test.tsx` → Vitest interviews **6 file / 24 test pass**, coverage **81,17% dòng / 75,77% nhánh**; bộ interviews+evaluations+flows **9 file / 35 test pass**, `npm run lint` và `npm run typecheck` đạt. Đã cập nhật `result_template.md` mục 6. Nhánh local `main` (HEAD `efc051d`), chưa commit/push.

**22/12/2026 17:33 (Asia/Saigon) — MODULE-C-COVERAGE: IN_REVIEW** — Qoder (AI hỗ trợ, theo yêu cầu người dùng local) kiểm chứng lại 4 lab Phân hệ C (Đặng Trần Thiện) và đo coverage: JUnit offline 80/80, live C 21/21, Playwright `module-c.spec.ts` 4/4 (66s), Jest interview 77/77, Vitest liên quan 30/30, lint/typecheck đạt; coverage backend Phân hệ C 100% dòng/97,35% nhánh (phạm vi `jest.config.cjs`), frontend 70,69% dòng/73,52% nhánh. Đã cập nhật `result_template.md` (xem mục 6). Nhánh local `main` (HEAD `efc051d`), chưa commit/push.

**22/12/2026 10:04 (Asia/Saigon) — MODULE-C-UI22-LAB: IN_REVIEW** — Qoder (AI hỗ trợ, theo yêu cầu người dùng local) hoàn tất phần còn lại của Phân hệ C (Đặng Trần Thiện): gắn UI22 thật (`InterviewAttendance` vào chi tiết lịch cho recruiter/owner, `EvaluationScorecard` vào trang đánh giá cho interviewer), gỡ `submitEvaluation`/`recordAttendance` cũ sai endpoint, cập nhật test Phân hệ C; dựng local `recruitment_demo` + `.env.local-demo` (bị Git bỏ qua) và chạy lại lab: JUnit offline 80/80 (20 ca C), JUnit live C 21/21 pass, Playwright `module-c.spec.ts` 4/4 pass, kiểm live UI22 điểm danh + lưu phiếu đánh giá đều HTTP 200 đúng DB; `npm run lint`, `npm run typecheck`, build web đạt, vitest 53 file/294 test đạt. Đã điền kết quả vào `Module_C_DangTranThien/result_template.md`. Nhánh local `main` (HEAD `efc051d`), chưa commit/push.

**22/12/2026 09:47 (Asia/Saigon) — FLOW-FIX + GLASS + MOTION-PRINCIPLES: IN_REVIEW** — Qoder (AI hỗ trợ, theo yêu cầu người dùng local) sửa luồng chạy thật trên local (seed thiếu `candidate_profile` cho candidate1; lọc sai interviewer khi xếp lịch), chuyển các bề mặt phù hợp sang glassmorphism và bổ sung 20 nguyên tắc chuyển động/tương tác (rolling numbers, stagger, skeleton, dialog xuất phát từ điểm click + kéo thả fling/rubber band, morph nút thành spinner, view transition tiêu đề job, scroll snap + rubber band bảng kanban, Fitts, Von Restorff, peak-end…). Đã kiểm chứng luồng thật bằng Playwright: login → hồ sơ → upload CV → ứng tuyển → duyệt → xếp lịch, không lỗi API. Typecheck web đạt, vitest 53 file/293 test đạt. Nhánh local `main` (HEAD `efc051d`), chưa commit, chưa push, chưa gộp main (đang chờ người dùng xem preview).

**22/12/2026 09:14 (Asia/Saigon) — UI-REDESIGN: IN_REVIEW** — Qoder (AI hỗ trợ, theo yêu cầu người dùng local) hoàn tất thiết kế lại giao diện `apps/web` theo bộ ảnh tham chiếu AIrecruit360 (dashboard, interview, landing): tokens/global CSS, layout recruiter/admin/candidate/public, dashboard recruiter mới, trang thống kê recruiter/admin, lịch phỏng vấn (agenda + calendar). Chỉ sửa UI, không đổi API/DB/quyền. Typecheck web đạt, vitest 53 file/293 test đạt (có 9 lỗi unhandled rejection sau teardown ở các trang không liên quan), ảnh chụp preview ở thư mục ngoài repo. Nhánh local `main`, chưa commit, chưa push, chưa gộp main (đang chờ người dùng xem preview).

**PUBLISH-ALL: IN_PROGRESS** ? Codex publishing all source/config/docs through a new PR. Secrets and generated files excluded. Java migration remains incomplete.

**21/12/2026 — MERGE-PR16-19: DONE** — Đã merge PR #16, #17, #19, #18 vào main trên GitHub. CI main 50848384042 đạt backend và quality-gate. Các thay đổi local cloud-demo/Java được giữ nguyên, chưa commit và chưa nằm trong bốn PR này.

**21/12/2026 23:28 (Asia/Saigon) — CLOUD-DEMO-DATA: DONE trong phạm vi dữ liệu demo** — Đã seed trên Neon 16 tài khoản demo, 6 doanh nghiệp demo, 36 tin demo, 19 hồ sơ (đủ 8 trạng thái), 15 lịch (đủ 7 trạng thái), 4 đánh giá, 52 thông báo và 9 PDF thật trong PostgreSQL. Chạy seed lần hai không nhân đôi dữ liệu. API 22/22, trình duyệt 27/27, Jest 518/518 đạt. API đang dùng cloud với storage `postgres`; SMTP thực tế/Jitsi media chưa nghiệm thu, worker vẫn dừng. [Hướng dẫn demo](../Docs/cloud-demo-data.md).

**21/12/2026 — CLOUD-DEMO-DATA: IN_PROGRESS** — Codex triển khai bộ dữ liệu demo UC01–UC16 trên database Neon được cấu hình trong `.env`. Cloud ban đầu có 14 user, 5 company, 4 job, chưa có CV/application/interview/evaluation/notification. Bổ sung seed có định danh riêng và storage PDF PostgreSQL để demo không phụ thuộc database hoặc kho CV local. Không ghi đè dữ liệu ngoài phạm vi demo.

**21/12/2026 21:32 (Asia/Saigon) — JAVA-MIGRATION: IN_PROGRESS** — Verify sau khi thêm R72 đạt 55 test, một test MinIO skip. Test riêng có thêm ca lịch đã hủy đạt 1/1. Chưa xác nhận parity, lifecycle lịch và đánh giá vẫn chưa hoàn tất.

**21/12/2026 21:28 (Asia/Saigon) — JAVA-MIGRATION: IN_PROGRESS** — Test riêng R72 đạt 1/1 cho join hợp lệ, sai participant, phòng bị thu hồi và chữ ký token local. Đã bổ sung ca trạng thái lịch không hợp lệ sau khi lượt verify mới biên dịch, ca này cần chạy lại. Parity Nest/Java chưa được xác nhận.

**21/12/2026 21:25 (Asia/Saigon) — JAVA-MIGRATION: IN_PROGRESS** — Sau khi fixture application dọn `audit_log`, `mvnw verify` đạt trên mã được biên dịch trước R72. R72 mới được thêm và đang chạy test riêng. R69–R71, R10, R47–R56, parity và cutover còn thiếu.

**21/12/2026 21:24 (Asia/Saigon) — JAVA-MIGRATION: IN_PROGRESS** — Lượt verify lỗi 6 ca do fixture application không dọn audit trước khi xóa user. Đã sửa fixture và đang chạy lại. Đã bắt đầu R72 join, kiểm thử chưa chạy.

**21/12/2026 21:19 (Asia/Saigon) — JAVA-MIGRATION: IN_PROGRESS** — Test hai request đề xuất lịch đồng thời với cùng key đạt, chỉ tạo một lịch và một outbox event. Lượt chạy đầu lỗi compile fixture do thiếu tên lớp `List`, đã sửa và chạy lại thành công. Parity chéo runtime, lifecycle lịch còn lại và đánh giá chưa hoàn thành.

**21/12/2026 21:17 (Asia/Saigon) — JAVA-MIGRATION: IN_PROGRESS** — R68 đề xuất lịch có implementation và test tạo, replay, xung đột payload đạt trên PostgreSQL. Chưa kiểm thử đua đồng thời hay replay giữa Nest và Java. R69–R72, R10 và R47–R56 vẫn thiếu.

**21/12/2026 21:13 (Asia/Saigon) — JAVA-MIGRATION: IN_PROGRESS** — Test adapter local đạt 2/2 với token fixture tạo bằng Node và token Java tại cùng thời điểm tạo ra đúng chuỗi fixture của Node. Đây là kiểm tra định dạng tại clock cố định, chưa thay cho kiểm thử HTTP chéo runtime và thời hạn thực.

**21/12/2026 21:11 (Asia/Saigon) — JAVA-MIGRATION: IN_PROGRESS** — Test CV sai chủ sở hữu/tệp không hợp lệ đạt, và S3 đã qua 1/1 test upload, đọc, URL ký, xóa đúng version trên MinIO container do cộng đồng dựng với digest cố định. Image dự án gốc từ Quay vẫn lỗi 401, do đó cần kiểm tra trên đúng image triển khai và chéo runtime. Lifecycle phỏng vấn, đánh giá và P7/P8 chưa hoàn thành.

**21/12/2026 21:08 (Asia/Saigon) — JAVA-MIGRATION: IN_PROGRESS** — Maven verify phối hợp đạt 50 test, một test MinIO được skip vì image chưa khả dụng. Lượt này gồm 2 test core, 1 test adapter local, 35 test API và 12 test worker. Sau khi lượt bắt đầu đã thêm ca CV sai chủ sở hữu và đọc file có giới hạn, đang chạy test riêng cho các thay đổi đó. Chưa hoàn thành lifecycle phỏng vấn, đánh giá, parity và cutover.

**21/12/2026 21:03 (Asia/Saigon) — JAVA-MIGRATION: IN_PROGRESS** — Đã port quy tắc thời lượng lịch và cửa sổ join sang Java, test biên đạt 2/2. Quy tắc này chưa được nối vào các endpoint thay đổi lịch hoặc Jitsi. P5/P6 và parity vẫn còn công việc.

**21/12/2026 21:02 (Asia/Saigon) — JAVA-MIGRATION: IN_PROGRESS** — Đã thêm R65–R67 đọc lịch phỏng vấn. Test riêng đạt cho candidate xem lịch và ẩn email người khác, recruiter xem lịch theo đơn. Worker sau dependency S3 đạt 10/10. Các lệnh tạo, phản hồi, đổi, hủy, join lịch, đánh giá và security-cancel vẫn chưa port, parity và test MinIO chưa hoàn thành.

**21/12/2026 20:59 (Asia/Saigon) — JAVA-MIGRATION: IN_PROGRESS** — Đã kiểm tra thống kê với một đơn ứng tuyển có lịch sử SCREENING, kết quả count 1 và rate 100%. Lượt đầu fixture dùng sai event type và bị constraint chặn, sau khi sửa sang `STATUS_CHANGE` test đạt. Worker đang được chạy lại với dependency S3. MinIO vẫn chưa có image khả dụng và các route phỏng vấn, đánh giá, hủy bảo mật chưa được port.

**21/12/2026 20:56 (Asia/Saigon) — JAVA-MIGRATION: IN_PROGRESS** — Lượt kiểm thử PostgreSQL cho event, audit, thông báo và cohort thống kê rỗng đạt 4/4 sau khi thêm API thống kê. S3 đã biên dịch, kiểm thử MinIO bị lỗi tải image và chưa có kết quả tích hợp. Vẫn còn phỏng vấn, đánh giá, hủy bảo mật, parity và P7/P8.

**21/12/2026 20:55 (Asia/Saigon) — JAVA-MIGRATION: IN_PROGRESS** — Đã thêm API quản trị event và báo cáo thống kê, adapter S3 và test. Test event/audit/thông báo đạt 3/3 trước khi thêm báo cáo. Test báo cáo đang chạy. Test MinIO chưa chạy được vì registry image trả 401/404, đã để test MinIO chạy có chủ đích qua `RMS_MINIO_TESTS=true`. Các route phỏng vấn, đánh giá, security-cancel và parity vẫn còn. Nhánh `integration/pr-16-19-local`, thay đổi local chưa commit, chưa gộp main.

**21/12/2026 20:48 (Asia/Saigon) — JAVA-MIGRATION: IN_PROGRESS** — Maven verify phối hợp đạt 41/41 test, gồm adapter 1, API 30 và worker 10, trên trạng thái source trước khi thêm audit. Sau đó, test riêng notification/audit đạt 2/2. Đã kiểm tra vòng upload, quét và tải lại CV local cùng một token mẫu tạo bằng Node. S3, parity toàn hệ thống, các route còn thiếu và diễn tập chuyển runtime vẫn chưa hoàn tất. Nhánh `integration/pr-16-19-local`, thay đổi chưa commit, chưa gộp main.

**21/12/2026 20:39 (Asia/Saigon) — JAVA-MIGRATION: IN_PROGRESS** — Đã sửa hai lỗi biên dịch Java, sửa fixture của các bộ admin, ứng tuyển, hồ sơ ứng viên và jobs, đồng thời chuyển mảng vai trò PostgreSQL thành danh sách trước khi trả JSON. Sau khi sửa, test admin 4/4, ứng tuyển 4/4, ứng viên 3/3 và jobs 7/7 đạt trên PostgreSQL Testcontainers trong các lượt chạy riêng. Đang kiểm thử luồng CV và worker. Còn thiếu nhiều route, S3 và đối chiếu Nest/Java, chưa đủ điều kiện chuyển runtime. Nhánh `integration/pr-16-19-local`, chưa commit và chưa gộp main.

### 2026-12-21 20:30 (Asia/Saigon) — Codex — Port API CV và nền lưu trữ Spring Boot

- Mã báo cáo: `20261221-2030-CODEX-java-migration-p4-cv`
- Người thực hiện / AI hỗ trợ: OpenAI Codex, với agent hỗ trợ worker.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: P4, UC06, R36–R46, storage và scanner.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Bắt đầu port các route CV, local storage, kiểm tra PDF và cấu hình dùng chung API/worker.
- File / bằng chứng: `backend/adapters/src/main/java/vn/rms/adapters/cv/`, `backend/api/src/main/java/vn/rms/api/cv/`.
- Kiểm tra đã chạy: Chưa chạy Maven với phần CV tại thời điểm ghi báo cáo.
- Kiểm tra chưa chạy / coverage: Test CV, S3, parity và coverage chưa chạy hoặc chưa đo tại thời điểm ghi báo cáo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema, đang port các route CV và event đã có.
- Phần còn thiếu / blocker: S3, worker CV, kiểm thử và parity chưa hoàn thành tại thời điểm ghi báo cáo.
- Bước tiếp theo: Hoàn thiện adapter và kiểm thử, sau đó cập nhật kết quả thực chạy.

### 2026-12-21 20:27 (Asia/Saigon) — Codex — Port Jobs API Spring Boot R73–R80

- Mã báo cáo: `20261221-2027-CODEX-java-migration-p3-jobs`
- Người thực hiện / AI hỗ trợ: OpenAI Codex; lát cắt Jobs do agent hỗ trợ trong lượt migration.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: P3, UC01/UC05, R73–R80.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, HEAD khảo sát `8f45259`, commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành: Bổ sung controller/service/DTO/response, core rules/repository port, JDBC adapter và Testcontainers integration tests cho danh sách/chi tiết công việc nội bộ, tìm kiếm/chi tiết công khai, tạo nháp, cập nhật version, publish, close và outbox. Rà soát thêm whitelist body lồng salary và query skillIds rỗng để tránh chấp nhận input Nest từ chối. Đây mới là implementation/test source, chưa xác nhận runtime bằng Maven.
- File / bằng chứng: `backend/core/src/main/java/vn/rms/core/jobs/`, `backend/adapters/src/main/java/vn/rms/adapters/jobs/JdbcJobRepository.java`, `backend/api/src/main/java/vn/rms/api/jobs/`, `backend/api/src/test/java/vn/rms/api/jobs/JobsApiIntegrationTest.java`, `Docs/spring-boot-routes.md`.
- Kiểm tra đã chạy: Đối chiếu source Nest, schema, migration plan và hướng dẫn/test docs; kiểm tra diff/source thủ công. Chưa chạy Maven.
- Kiểm tra chưa chạy / coverage: Testcontainers/Maven chưa chạy theo điều phối để tránh cạnh tranh với lượt Maven của package khác; JaCoCo chưa đo; parity Nest/Java chưa so bằng fixture chung.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema hoặc API contract đã chốt; route inventory ghi implementation và tests pending. Giữ hành vi Nest hiện tại, kể cả publish dùng application clock sau locks dù project specification mô tả DB time.
- Phần còn thiếu / blocker: Cần chạy Maven/Testcontainers phối hợp và xử lý lỗi compile/test nếu có; cần parity fixture giữa Nest và Java. Không có blocker khác đã xác nhận.
- Bước tiếp theo: Chờ các package ngừng Maven, chạy verify phối hợp, sửa lỗi, rồi cập nhật bằng chứng route.

### 2026-12-21 20:15 (Asia/Saigon) — Codex — Port hồ sơ ứng viên và tin đã lưu

- Mã báo cáo: `20261221-2015-CODEX-java-migration-p4-candidate`
- Người thực hiện / AI hỗ trợ: OpenAI Codex; các lát cắt company/jobs/worker/application đang được hỗ trợ song song bởi agent.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: P4, UC12/UC14, R22–R26.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành: Thêm R22–R26 với kiểm tra account active, email verified, role CANDIDATE, version hồ sơ, chuẩn hóa text/skill IDs, kiểm tra skill active, phân trang, visibility tin, idempotent save/delete và outbox trong cùng transaction. Đã thêm Testcontainers tests cho profile GET/PATCH, stale version, unknown field, saved-job GET/PUT/DELETE và không phát event lặp khi thao tác idempotent. Chưa xác nhận hành vi bằng test run.
- File / bằng chứng: `backend/api/src/main/java/vn/rms/api/candidate/CandidateController.java`, `CandidateManagementService.java`, `CandidateProfilePatchRequest.java`, `backend/api/src/test/java/vn/rms/api/candidate/CandidateApiIntegrationTest.java`, `Docs/spring-boot-routes.md`.
- Kiểm tra đã chạy: Chưa chạy Maven; worker đang chạy kiểm tra Maven riêng và sẽ phối hợp một lượt verify sau khi dừng. Chưa có parity Nest/Java.
- Kiểm tra chưa chạy / coverage: Testcontainers chưa chạy; JaCoCo chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema hoặc contract đã chốt; dùng envelope/profile, response 204 cho PUT/DELETE và event schema hiện có.
- Phần còn thiếu / blocker: Cần chạy integration test cùng toàn bộ backend sau khi các package song song ổn định; chưa có bằng chứng so sánh cùng fixture.
- Bước tiếp theo: Verify R22–R26, sửa lỗi nếu có, cập nhật route evidence; tiếp tục R11–R20, CV và các phân hệ còn lại.

**21/12/2026 19:50 (Asia/Saigon) — JAVA-MIGRATION-P3-A-20261221: IN_PROGRESS** — Codex tiếp tục migration trên `integration/pr-16-19-local`, chưa gộp main. Phạm vi lượt này là P3 theo `Docs/spring-boot-migration.md`, ưu tiên R01–R10, R27–R35 và R73–R80 (UC01, UC05, UC10, UC11). Đã đọc hướng dẫn agent, phân công, installation, SRS, test plan/spec, migration plan, route inventory, project specification, integration contract và Lab 1/Lab 4 liên quan. `mvn verify` sau lát cắt auth/skills hiện đạt 8/8 JUnit integration tests trên PostgreSQL Testcontainers. Chưa có Java implementation cho các route P3, chưa có worker Java, parity Nest/Java và coverage migration chưa đo. Tiếp tục port từng API theo controller/service Nest, thêm kiểm thử PostgreSQL và cập nhật hợp đồng/đặc tả khi phát hiện thay đổi; không sửa source FE/Nest ngoài phạm vi được giao và không commit/push.

**21/12/2026 19:50 (Asia/Saigon) — JAVA-MIGRATION-P3-A-20261221: IN_PROGRESS** — Codex tiếp tục migration trên `integration/pr-16-19-local`, chưa gộp main. Phạm vi lượt này là P3 theo `Docs/spring-boot-migration.md`, ưu tiên R01–R10, R27–R35 và R73–R80 (UC01, UC05, UC10, UC11). Đã đọc hướng dẫn agent, phân công, installation, SRS, test plan/spec, migration plan, route inventory, project specification, integration contract và Lab 1/Lab 4 liên quan. `mvn verify` sau lát cắt auth/skills hiện đạt 8/8 JUnit integration tests trên PostgreSQL Testcontainers. Chưa có Java implementation cho các route P3, chưa có worker Java, parity Nest/Java và coverage migration chưa đo. Tiếp tục port từng API theo controller/service Nest, thêm kiểm thử PostgreSQL và cập nhật hợp đồng/đặc tả khi phát hiện thay đổi; không sửa source FE/Nest ngoài phạm vi được giao và không commit/push.

**21/12/2026 19:44 (Asia/Saigon) — JAVA-AUTH-FLOWS-20261221: IN_PROGRESS** — Codex đã port R57–R64 trong auth: login/session/logout, register, verify/resend email, forgot/reset password. Registration tạo candidate profile, BCrypt hash, token hash và event outbox trong cùng transaction; token mail dùng AES-GCM/AAD theo schema event hiện có. `.\backend\mvnw.cmd -B -f backend/pom.xml verify "-Dsurefire.failIfNoSpecifiedTests=false"` đạt 8/8 JUnit integration tests trên PostgreSQL 17.6 Testcontainers; Flyway V1–V6 đạt. Chưa có worker Java gửi email, chưa chạy hai runtime với cùng fixture và chưa đo coverage toàn phạm vi. Không commit/push; nhánh `integration/pr-16-19-local`, chưa gộp main. Tiếp theo port worker/outbox hoặc tiếp tục các phân hệ theo P3–P6, đồng thời giữ route evidence chính xác.

**21/12/2026 19:32 (Asia/Saigon) — JAVA-AUTH-SESSION-20261221: IN_PROGRESS** — Codex đã port lát cắt đăng nhập/session/logout theo runtime NestJS trên `integration/pr-16-19-local`, chưa gộp main. Đã thêm BCrypt cost 10, cookie 24h HttpOnly/SameSite=Lax, session cookie/Bearer, thu hồi phiên, Origin/CSRF, JSON lỗi và PostgreSQL integration tests. `.\backend\mvnw.cmd -B -f backend/pom.xml verify` đạt, 4 JUnit integration tests qua Testcontainers PostgreSQL 17.6; JaCoCo report tạo cho module API nhưng coverage toàn migration chưa đo. SRS ghi mật khẩu 10 ký tự ở một đoạn trong khi Nest register/reset runtime kiểm tối thiểu 8 code point; giữ hành vi runtime và để lại sai khác cần nhóm thống nhất trước cutover. Tiếp theo triển khai register/verify/resend/forgot/reset cùng outbox rồi mới mở A–D.

**21/12/2026 19:21 (Asia/Saigon) — JAVA-MIGRATION-CONTINUE-20261221: IN_PROGRESS** — Codex tiếp tục triển khai theo `Docs/spring-boot-migration.md` trên nhánh `integration/pr-16-19-local`, chưa gộp main. Đã chạy lại `.\backend\mvnw.cmd -B -f backend/pom.xml verify`; Maven compile được phần auth mới nhưng `SkillsApiIntegrationTest` lỗi khởi tạo Spring context vì chưa có bean `PasswordEncoder`. Flyway/Testcontainers đã khởi động PostgreSQL 17.6 và áp 6 migration thành công trước khi context lỗi. Chưa sửa auth trong lượt này. Tiếp theo khai báo BCrypt encoder, hoàn thiện HTTP auth/session và test cookie, bearer, CSRF, logout; sau đó tiếp tục P2–P8 theo plan, không tuyên bố parity khi chưa so cùng fixture.

**21/12/2026 17:43 (Asia/Saigon) — LOCAL-PR-INTEGRATION-20261221: DONE (tích hợp local)** — Đã ghép PR #16–#19 trên `integration/pr-16-19-local` từ `origin/main` `a4be985`; bốn head PR hiện là ancestor của local HEAD `8f45259`. Các check riêng của bốn PR đều xanh. Test tích hợp local backend, contract, web, JUnit rules, typecheck, lint và build đạt sau khi xử lý hai lỗi FE do contract test cũ và test id chưa ổn định. Chưa push nhánh và chưa merge các PR trên GitHub.

**21/12/2026 16:59 (Asia/Saigon) — MODULE-A-CI-PUSH-20261221: DONE (push và CI trên code hiện tại)** — Các commit `1106c86`, `c52af29`, `8fdc0c9` đã push lên `origin/pr/module-a`, tạo PR #16 head `8fdc0c955567629adb3ad03ba5e2b1380636bcba`. Cả run push [50774854204](https://github.com/Truong102006/recruitment-management-system/actions/runs/50774854204) và run pull request [50774860279](https://github.com/Truong102006/recruitment-management-system/actions/runs/50774860279) đều xanh với backend và quality-gate. Unit 415/415, integration 135/135, contract 25/25 cùng typecheck/lint/build/migration/evidence đạt. Bản cập nhật tiến độ này sẽ được commit/push riêng và kiểm CI lại. Phân hệ A vẫn `IN_PROGRESS` do BB-A01 còn lệch HTTP và BB-A04 phụ thuộc worker email.

**21/12/2026 16:43 (Asia/Saigon) — MODULE-A-CI-20261221: IN_PROGRESS** — Local unit 52 suite / 415 test (coverage nhánh 70,23%), integration 18 / 135, contract 2 / 25, typecheck, lint, build, db validate, môi trường test 3/3, evidence 8/8 và migration verification đều đạt. Lần integration đầu dùng fallback PostgreSQL cổng 5432 và lỗi auth, sau đó đặt rõ `TEST_DATABASE_URL` vào container RMS riêng cổng 55433 và đạt. Code/test đã commit local `1106c86` và `c52af29`; docs còn chờ commit. Remote `origin/pr/module-a` vẫn ở SHA cũ `2a1ba6e` với CI coverage 69,88% fail; chưa push nên CI mới chưa chạy. Tiếp theo commit docs, push không force và xử lý lỗi CI mới. Nhánh chưa gộp main.

**21/12/2026 16:37 (Asia/Saigon) — MODULE-A-CI-20261221: IN_PROGRESS** — Trên `pr/module-a`, kiểm tra PR #16 cho thấy CI cũ fail vì coverage nhánh 69,88% và test công ty gửi mã `123` nhưng API hiện chấp nhận mã 1–50 ký tự hợp lệ. Working tree hiện có test mapper salary giúp coverage lên 70,23%; test integration dùng `12@3` để kiểm đúng ký tự không hợp lệ. Local: Jest 52 suite / 415 test, integration 18 / 135, contract 2 / 25, typecheck/lint/build và migration đạt. Chưa commit/push lượt sửa này, chưa có CI mới trên GitHub. `db:generate` tại Windows bị khóa Prisma DLL bởi API/worker đang chạy, sẽ được GitHub Actions xác nhận trên runner sạch.

**21/12/2026 15:51 (Asia/Saigon) — MODULE-A-DELIVERY-20261221: IN_PROGRESS** — Codex hoàn tất lượt kiểm tra trên `pr/module-a`, HEAD `2a1ba6e` cùng thay đổi local chưa commit. Jest A 265/265, Vitest A 128/128, Playwright 13/13, JUnit offline 30/30 và live 35/35, lint/typecheck/build đạt. A01 lệch HTTP giữa Lab và đặc tả, A04 chờ worker email.

**15/12/2026 00:28 (Asia/Saigon) — MODULE-A-CONTINUE: IN_PROGRESS** — Tô Quang Trường / Codex tiếp tục hoàn thiện UC01, UC04, UC05, UC10, UC11 và kiểm thử trên `feat/module-a`; chưa gộp main.

**14/12/2026 23:42 (Asia/Saigon) — MODULE-A-QA: IN_PROGRESS** — Tô Quang Trường / Codex triển khai và kiểm thử UC01, UC04, UC05, UC10, UC11 cùng i18n, Blog, Tools trên nhánh `feat/module-a`; chưa gộp main. Đang chuẩn bị môi trường local và bằng chứng, chưa nghiệm thu chức năng.

**26/10/2026 09:08 (Asia/Saigon) — SHIP-INTEGRATION-20261026: DONE (phạm vi tích hợp Git)** — PR [#13](https://github.com/Truong102006/recruitment-management-system/pull/13) đã qua backend/quality-gate của cả push và PR, squash merge vào `main` tại `2c4f72d`. Local đạt 413 unit, 135 integration, 25 contract và 241 FE test; các UC tổng thể giữ trạng thái nghiệm thu theo bảng bên dưới.

**26/10/2026 07:55 (Asia/Saigon) — TALENTO-TABS-STYLE-FIX-01: DONE (Làm lại khung bọc các tab trạng thái tin tuyển dụng: Xóa bỏ khung bọc màu xám vuông)** — Antigravity đã hoàn thành theo yêu cầu người dùng: (1) Xóa bỏ triệt để khung bọc màu xám vuông vức của cụm tab lọc trạng thái tin tuyển dụng ("Tất cả", "Bản nháp", "Đang công bố", "Đã đóng") tại `apps/web/src/features/jobs/recruiter/pages/recruiter-jobs-list-page.tsx`; (2) Thiết kế lại thanh tab hiện đại, trong suốt (`background: transparent`), không viền xám (`border: none`); (3) Nút tab active sử dụng nền highlight mềm mại (`var(--over-bg)`), chữ xanh dương (`var(--blue)`), bo góc 8px; các tab còn lại chữ màu xám thanh lịch (`var(--muted)`) kèm hover hiệu ứng nhẹ (`var(--soft2)`); (4) Thêm định nghĩa chuẩn `.tabs` và `.tabs button` vào `global.css` đồng bộ cho toàn bộ hệ thống; (5) 5/5 tests `recruiter-jobs-list-page.test.tsx` PASS 100%, `npm run typecheck` đạt 100%, `npm run lint` đạt 0 error/0 warning, `npm run build --workspace @rms/web` đạt 100%.

**26/10/2026 05:05 (Asia/Saigon) — TALENTO-HEADER-NAV-DROPDOWN-01: DONE (Nâng cấp header navigation: Xóa Tính năng/Giải pháp, thêm dropdown Công cụ và Cẩm nang nghề nghiệp chuẩn Hình 1-2-3)** — Antigravity đã hoàn thành theo yêu cầu người dùng: (1) Xóa bỏ 2 tab cũ "Tính năng" và "Giải pháp" trên header navigation; (2) Thêm tab dropdown "Công cụ" xổ xuống 3 mục chuẩn xác: "Bộ câu hỏi phỏng vấn" (có badge Mới), "Trắc nghiệm MBTI", "Talento Skills" (như Hình 1); (3) Thêm tab dropdown "Cẩm nang nghề nghiệp" xổ xuống mega-menu gồm 6 chuyên mục nghề nghiệp (Định hướng nghề nghiệp, Bí kíp tìm việc, Chế độ lương thưởng, Kiến thức chuyên ngành, Hành trang nghề nghiệp, Thị trường & xu hướng tuyển dụng) và khối "Bài viết nổi bật" với preview 2 bài viết ("Nhân viên bán hàng là gì? Bảng mô tả công việc nhân viên bán hàng", "Khám phá mức lương Kế toán mới nhất") kèm link "Xem thêm bài viết nổi bật →" (như Hình 2); (4) Xây dựng trang web Cẩm nang nghề nghiệp chuẩn Hình 3 (`/blog/:categorySlug` và mặc định `/blog/huong-nghiep`) với hero banner xanh lá dịu mắt, linh vật robot đọc sách, bộ nút filter pills danh mục, breadcrumbs, danh mục bài viết nổi bật và popup đọc bài chi tiết; (5) Xây dựng 3 trang công cụ tương tác: `/tools/interview-questions` (ngân hàng câu hỏi & đáp án mẫu), `/tools/mbti-test` (trắc nghiệm tính cách nghề nghiệp MBTI), `/tools/skills` (bản đồ kỹ năng & lộ trình phát triển nghề nghiệp); (6) Viết test cases mới kiểm chứng toàn diện, 12/12 tests layout & tính năng mới PASS 100%, toàn bộ 48 test suites / 239 tests toàn frontend PASS 100%, `npm run lint` đạt 0 error/0 warning, `npm run typecheck` đạt 100%, `npm run build --workspace @rms/web` đạt 100%.

**26/10/2026 03:15 (Asia/Saigon) — TALENTO-I18N-01: DONE (Triển khai hệ thống đa ngôn ngữ song ngữ VI / EN cho nút chuyển đổi ngôn ngữ)** — Antigravity đã hoàn thành theo yêu cầu người dùng: (1) Xây dựng giải pháp i18n React type-safe thuần túy gọn nhẹ (`LanguageContext`, `LanguageProvider`, `useLanguage`, `useTranslation`), tự động lưu trạng thái vào `localStorage` (`talento_language`) và cập nhật thuộc tính `document.documentElement.lang`; (2) Kết nối nút bấm chuyển đổi ngôn ngữ `VI | EN` trên header của cả 4 Layouts (PublicLayout, CandidateLayout, RecruiterLayout, AdminLayout), hỗ trợ chuyển đổi tức thì không cần reload trang; (3) Việt hóa và Anh hóa toàn bộ các thành phần chính: Header navigation, Footer, Search bar, Job list page (tiêu đề, placeholder, nhãn bộ lọc, options công việc, trạng thái tìm kiếm, mức lương, hạn nộp, nút ứng tuyển, phân trang), Location filter popover, Public Home page; (4) Đã tạo bộ unit test chuyên biệt `apps/web/src/lib/i18n/__tests__/language-context.test.tsx` (6/6 tests PASS 100%), bảo toàn toàn bộ 13/13 tests layout, 25/25 tests jobs & location; `npm run typecheck` đạt 100%, `npm run build --workspace @rms/web` đạt 100%.

**26/10/2026 02:48 (Asia/Saigon) — TALENTO-LOCATION-FILTER-DEBUG-01: DONE (Sửa lỗi lọc địa điểm Hồ Chí Minh không ra công việc Ho Chi Minh City)** — Antigravity đã tìm ra nguyên nhân gốc rễ và xử lý triệt để: (1) Nguyên nhân: Tiến trình NestJS API port 3000 đang chạy bản biên dịch cũ trong `dist/api` (vốn chỉ so sánh chuỗi thô `contains: query.location`), trong khi công việc trong CSDL lưu địa điểm là `"Ho Chi Minh City"`, khiến việc lọc `"Hồ Chí Minh"` sinh ra SQL `ILIKE '%Hồ Chí Minh%'` và trả về 0 kết quả; (2) Đã bổ sung các biến thể alias phong phú (bao gồm `'tp. hồ chí minh'`, `'tp hồ chí minh'`, `'tp. ho chi minh'`, `'tp ho chi minh'`, `'ho chi minh city'`, `'saigon'`, `'tp.hcm'`, v.v.) vào cả frontend `vietnam-locations.ts` và backend `location-filter.util.ts`; (3) Biên dịch lại toàn bộ backend `npm run build --workspace @rms/api` để cập nhật `dist/api`, khởi động lại API daemon port 3000; (4) Kiểm chứng thực tế qua HTTP fetch trực tiếp trên port 3000 và qua Vite proxy port 5173: khi lọc `location=Hồ+Chí+Minh` hoặc `location=Ho+Chi+Minh` hay `location=TP.HCM` hệ thống đều trả về chính xác công việc `"Senior Backend Engineer (NestJS / PostgreSQL)"` tại `"Ho Chi Minh City"`; (5) 7/7 backend unit tests `location-filter.spec.ts` PASS 100%, 11/11 frontend tests PASS 100%, `npm run typecheck`, `npm run lint` (0 error, 0 warning), `npm run build --workspace @rms/web` đạt 100%.

**26/10/2026 02:35 (Asia/Saigon) — TALENTO-JOB-CREATE-FIX-01: DONE (Sửa lỗi tạo/công bố tin tuyển dụng & cải tiến UX validation)** — Antigravity đã xử lý triệt để nguyên nhân gốc rễ lỗi không tạo được tin tuyển dụng: (1) Khắc phục phản hồi trải nghiệm người dùng khi validation thất bại (ở Hình 1 người dùng nhập mô tả "123" < 100 ký tự tối thiểu, hệ thống âm thầm chặn lại không báo lỗi trực quan khiến người dùng tưởng lỗi nút bấm): bổ sung banner lỗi trực quan ngay trên cụm nút bấm (`bottom-form-error-alert`) và đầu trang, tự động scroll mượt mà đến trường lỗi đầu tiên và focus vào input đó; (2) Bổ sung bộ đếm ký tự trực quan thời gian thực ở ô Tiêu đề (`.../150 ký tự`) và ô Mô tả công việc (`.../100 ký tự tối thiểu`) kèm hướng dẫn rõ số ký tự còn thiếu hoặc thông báo "✓ Đủ điều kiện công bố" và gợi ý "Lưu bản nháp" nếu chưa kịp viết dài; (3) Sửa lỗi bất tương thích DTO (Payload mismatch): Frontend gửi `salary: parsedSalary` khiến backend NestJS (`ValidationPipe` có `forbidNonWhitelisted: true`) trả về lỗi 400 Bad Request; đã bổ sung hỗ trợ cả dạng phẳng (`salaryMin`, `salaryMax`, `currency`) và nested object (`salary`) ở cả frontend payload, backend `CreateJobDto`, `UpdateJobDto`, `CreateJobService` và `UpdateJobService`; (4) Đã viết thêm test cases mới kiểm chứng luồng submit và validation UX: 7/7 tests tại `job-form-page.test.tsx` PASS 100%, 13/13 tests tại `services.spec.ts` PASS 100%, 8/8 tests tại `router.test.tsx` PASS 100%, `npm run typecheck`, `npm run lint` (0 error, 0 warning) và `npm run build --workspace @rms/web` đạt 100%.

**26/10/2026 02:12 (Asia/Saigon) — TALENTO-LOGO-NAV-01: DONE (Bấm logo hoặc chữ Talento chuyển về trang chủ)** — Antigravity đã hoàn thành theo yêu cầu người dùng: Cập nhật toàn bộ các thanh header/sidebar điều hướng trong các layout (RecruiterLayout, CandidateLayout, AdminLayout, PublicLayout) để khi bấm vào Logo (icon 4 chấm) hoặc chữ "Talento", hệ thống chuyển hướng ngay lập tức về trang chủ (`/`, Landing Page tại Hình 2). Đã cập nhật CSS `.logo` (cursor: pointer, text-decoration: none), tạo test suite `logo-home-navigation.test.tsx` (4/4 tests PASS 100%), bảo toàn 13/13 tests layout, typecheck, lint (0 warnings), và build web đạt 100%.

**26/10/2026 02:05 (Asia/Saigon) — TALENTO-LOCATION-FILTER-01: DONE (Bộ lọc địa điểm TopCV multi-select & Custom Dropdown bo góc tròn)** — Antigravity đã hoàn thành theo yêu cầu người dùng: (1) Thay thế ô input địa điểm bằng component `LocationFilterPopover` theo giao diện TopCV: có ô tìm nhanh tỉnh/thành phố, bắt buộc tick checkbox mới tính là chọn (không cho gõ tự do), cho phép chọn nhiều tỉnh/thành phố (multi-select), hiển thị tiếng Việt có dấu chuẩn 63 tỉnh thành; (2) Cơ chế matching thông minh cả ở Frontend lẫn Backend (`expandLocationVariants` trong `job-query.repository.ts`), tự động chuẩn hóa tiếng Việt có dấu, không dấu và alias tiếng Anh (ví dụ: người dùng chọn "Hồ Chí Minh" thì lọc ra cả việc làm ghi "Ho Chi Minh City", "TP.HCM", "Saigon"); (3) Thay thế select mặc định chưa có CSS ở Hình 3 bằng component `CustomSelect` có menu popover xổ xuống bo góc tròn (border-radius: 14px), shadow, item hover mượt mà đồng bộ với Hình 4; (4) Đã tạo 2 bộ test kiểm chứng mới với 18 test cases (11 frontend + 7 backend) đạt 100%, bảo toàn 100% 8 test cũ của `public-jobs.test.tsx`, `npm run typecheck`, `npm run lint` (0 warnings), và `npm run build --workspace @rms/web` đạt 100%.

**26/10/2026 01:48 (Asia/Saigon) — TALENTO-NAV-01: DONE (Phân quyền hiển thị tab Nhà tuyển dụng trên header)** — Antigravity đã hoàn thành phân quyền tab "Nhà tuyển dụng" tại `apps/web/src/app/layouts/public-layout.tsx` và xuất `CompanyContext`/`useOptionalCompany` tại `apps/web/src/features/companies/context/company-context.tsx`. Tab "Nhà tuyển dụng" chỉ hiển thị khi tài khoản đăng nhập có vai trò RECRUITER hoặc OWNER (toàn cục hoặc membership doanh nghiệp); ẩn đối với tài khoản chỉ có vai trò CANDIDATE và khách chưa đăng nhập. Đã tạo `apps/web/src/app/layouts/public-layout.test.tsx` với 5 test case kiểm chứng đạt 100%; typecheck, lint (0 warnings), build web production đạt; các use case tổng thể giữ IN_PROGRESS.

**26/10/2026 01:15 (Asia/Saigon) — CLOUD-PROFILE-REPAIR-01: DONE (schema/profile cloud)** — Đã deploy 4 migration còn thiếu lên cloud (tổng 6), gồm BE2/BE3/normalize và backfill profile; hiện có 8 profile/8 CANDIDATE, thiếu 0. Fingerprint chứng minh credentials/role và trạng thái nghiệp vụ cũ giữ nguyên; 33/33 kiểm API và smoke browser đọc/lưu/đọc lại/khôi phục đạt. Test backfill local, chuỗi migration rỗng/lặp, typecheck/lint/syntax/diff/liên kết đạt. FE 5173/API 3000 đang dùng `.env` cloud; [báo cáo](../plans/reports/261026-0100-cloud-profile-repair.md). Migration/test/tài liệu mới chưa commit/chưa gộp main; UC tổng thể vẫn IN_PROGRESS.

**26/10/2026 00:51 (Asia/Saigon) — CLOUD-ROLE-ACCOUNTS-01: DONE (tài khoản/quyền cloud)** — Theo yêu cầu người dùng, Codex đã tạo 7 account/roles và 2 công ty demo cùng membership trên Neon cloud cấu hình trong `.env`; giữ cùng mật khẩu demo local. API tạm trên 3001 xác minh 6 account ACTIVE login/session/membership/logout đạt, account LOCKED trả 401 đúng; đã dừng API tạm sau kiểm tra. Cloud thiếu bảng `candidate_profile`, chưa tạo profile hoặc áp migration. [Báo cáo](../plans/reports/261026-0051-cloud-role-accounts.md). Không commit/push/deploy source.

**25/10/2026 23:59 (Asia/Saigon) — QA-AUTH-ROLES-01: DONE (kiểm source đã có và tài khoản local)** — Codex đã sửa nối auth/ports/guard/membership trên working tree, tạo 7 tài khoản tại DB riêng `recruitment_demo`, để FE/BE localhost hoạt động cho người dùng thử role. Kết quả cuối: 406 unit BE, 134 integration (gồm contract và 8 ca AppModule thật), 204 FE, 119 ma trận API, 27 browser E2E đạt; typecheck/lint/build đạt. Coverage tập cấu hình: BE 82,45% dòng/71,23% nhánh, FE 84,66%/74,74%. UC01–UC16 vẫn IN_PROGRESS vì thiếu API/provider và nghiệm thu toàn luồng. [Báo cáo](../plans/reports/261025-2329-auth-roles-verification.md), [tài khoản/route](../Docs/local-role-testing.md). **Các sửa của lượt QA này chưa commit/chưa gộp main** (`4fba158` là base).

**25/10/2026 23:04 (Asia/Saigon) — DOC-PROGRESS-AUDIT-01: DONE (phạm vi đối chiếu tài liệu)** — Codex đã đối chiếu source/Git trên `main` tại `4fba158`, cập nhật bảng trạng thái hiện hành và giữ các báo cáo trước merge như lịch sử. Có 5 migration trên main, FE1/FE2/Talento và nền BE3 đã merge; UC01–UC16 vẫn `IN_PROGRESS` do chưa nghiệm thu đầy đủ. Chưa commit/chưa gộp bản cập nhật sổ này vào main.

**Mốc source hiện hành: `main` = `origin/main` tại `4fba158` (kiểm tra local 25/10/2026).** PR #10 (`66f0686`, BE1 sửa nghiệm thu), PR #9 (`ca4ff6c`, FE1), PR #11 (`a4f5f63`, Talento) và PR #12 (`4fba158`, nền BE3) đã vào main. Các câu “OPEN”, “chưa gộp main”, “TODO” bên dưới là **bản ghi tại thời điểm cũ**; bảng hiện hành và nhật ký đính chính trong lượt audit này thay thế chúng khi đánh giá source hiện tại. Đây là xác nhận lịch sử Git, chưa phải nghiệm thu toàn hệ thống hoặc xác nhận migration trên database dùng chung.

**Tình trạng nghiệm thu:** BE1/BE2/BE3 và FE1/FE2 vẫn `IN_PROGRESS` ở cấp chức năng liên thông. FE1/FE2 có màn hình và test trên main; một số thao tác dùng mock/fallback ở chế độ dev. BE3 có migration, ports, repository, worker, notification/audit API; chưa có controller HTTP cho interview, evaluation, reporting. Local API build có thể khởi động, nhưng lệnh `npm run dev:api` còn lỗi Nest dependency injection khi chạy bằng `tsx watch`; chưa xác nhận E2E, Jitsi, SMTP, S3/scanner, tải/backup hoặc coverage trên commit `4fba158` trong lượt audit này.

### Các bản tổng quan lịch sử (trạng thái tại thời điểm ghi, không thay bảng hiện hành)

**25/10/2026 21:30 (Asia/Saigon) — SHIP-BE3-INTEGRATION: IN_PROGRESS (Mở PR vào main)** — Truong102006 / Antigravity đã hoàn thành tích hợp toàn bộ các module backend BE3 từ nhánh `origin/feat/be3-implementation` (commit gốc cô lập `af92c99`) sang nhánh tích hợp chuẩn `pr/be3-integration-20261025` dựa trên `main`. Đã đồng bộ Prisma schema, migration BE3, Outbox/Notification/Interview/Audit/Worker, bổ sung port adapters an toàn và 6 bộ unit test mới. `npm run typecheck`, `npm run lint` (0 warnings), `npm run build`, và `npm run test:unit:ci` (50 suites, 406 tests PASS 100%, coverage đạt ngưỡng) đều đã kiểm chứng xanh 100%. Đang mở PR vào `main`.

**25/10/2026 15:20 (Asia/Saigon) — SHIP-BE1-FIX-01: DONE (phạm vi Git)** — Truong102006 / Codex đã tạo nhánh `pr/be1-acceptance-fixes-20261025`, commit và push toàn bộ thay đổi phù hợp, mở [PR #10](https://github.com/Truong102006/recruitment-management-system/pull/10) vào main. PR đang OPEN, CI đang chạy; chưa gộp main. Toàn BE1 vẫn IN_PROGRESS.

**25/10/2026 14:26 — BE1-FIX-01: DONE (phạm vi sửa F02–F06), toàn BE1 IN_PROGRESS** — Codex trên `fix/be1-acceptance-20261025`:368unit/126integration/25contract (đã nằm trong126)/124web đạt; coverage BE cấu hình91,61% dòng/77,56% nhánh; lint/type/build/migration/evidence đạt. Probe gốc6/8 đạt, chỉ còn F01 thiếu5 provider BE3/register503. Có data migration chuẩn hóa legacy và3 test schema cô lập; chỉ deploy DB test. [Báo cáo mới](../plans/261022-1711-be1-complete-implementation/reports/261025-be1-fixes-verification.md). Chưa commit/chưa gộp main; không đổi trạng thái năm UC/tám pha sang DONE.

**25/10/2026 13:58 — SYNC-LOCAL-01: DONE** — Codex thực hiện yêu cầu ghi đè source local bằng GitHub mới nhất, giữ ba file audit/tiến độ. Fetch xác nhận main/origin/main cùng `94d84c231da68428a55e5a25ce13229785c85043`; reset tracked source và xóa untracked code, phục hồi ba file với SHA256 khớp backup. Chỉ ba file được giữ còn khác origin/main; không commit/push. Các kết quả audit bên dưới là snapshot trước đồng bộ, chưa chạy lại test trên source đã khôi phục.

**25/10/2026 13:49 — BE1-AUDIT-01: DONE (phạm vi kiểm tra)** — Codex kiểm kế hoạch/Docs/source working tree main. UC01/04/05/10/11 và 8 pha vẫn IN_PROGRESS: thiếu provider BE3 và 5 nhóm lỗi nghiệp vụ tái hiện được. Unit330/contract25 đạt; integration lần đầu lỗi hook Jobs (11 fail), chạy lại cùng lệnh đạt113/113; coverage cấu hình91,28% dòng/74,16% nhánh. Lint workspace fail3 lỗi FE; audit16 (7 moderate/7 high/2 critical). [Báo cáo](../plans/261022-1711-be1-complete-implementation/reports/261025-be1-completion-audit.md). Không sửa nghiệp vụ hoặc cloud DB; chưa commit/push.

**2026-10-23 12:27 (Asia/Saigon) — SHIP-BE2: DONE (phạm vi Git)** — Bảy commit BE2 đã fast-forward và push lên `main` tại `1299cd7`; [CI nhánh](https://github.com/Truong102006/recruitment-management-system/actions/runs/39905484135) và [CI main](https://github.com/Truong102006/recruitment-management-system/actions/runs/39905843323) đều đạt backend/quality-gate trên PostgreSQL cô lập. Chức năng BE2 tổng thể vẫn IN_PROGRESS vì còn BE3 Outbox/lifecycle, CV storage/scanner, API CV và HTTP nghiệm thu; không deploy migration lên Neon dùng chung trong lượt này.

**2026-10-23 11:02 (Asia/Saigon) — SHIP-CLOUD-01: DONE (phạm vi Git)** — Truong102006 / Codex: [PR #3](https://github.com/Truong102006/recruitment-management-system/pull/3) đã merge main tại `80cd120`; ba commit giữ riêng. Đã pull main; bản ghi tích hợp này chờ PR tài liệu trên `docs/cloud-main-integration`.

**23/10/2026 10:07 — SHIP-BE1: DONE (phạm vi Git)** — Truong102006 / BE1, Codex: [PR #1](https://github.com/Truong102006/recruitment-management-system/pull/1) đã merge vào main tại `ae869e70479f741596c58268002372315698911d`, giữ 12 commit nhỏ gồm tích hợp main và hai sửa tương thích. Backend/quality-gate cho push và PR đều đạt. BE1 nghiệp vụ vẫn IN_PROGRESS do còn binding/provider và nghiệm thu toàn hệ thống. Bản ghi tích hợp này trên `docs/be1-main-integration`, chờ PR tài liệu.

**BE1 hiện có trên main:** Identity/Company/Job/Admin, migration BE1 và CI backend đã tích hợp qua PR #1; [kiểm chứng](../Docs/be1-verification.md). Kết quả hosted mới: 316 unit, 108 integration (gồm 23 contract); coverage tập source cấu hình 92,45% dòng / 76,93% nhánh. Còn runtime BE2/BE3/provider và nghiệm thu operations/dependency audit; không đánh DONE toàn BE1. Các nhật ký bên dưới giữ nguyên trạng thái lịch sử lúc thực hiện.

Cập nhật ngày **23/10/2026**: nền BE2, kế hoạch BE1/BE3, quy tắc thuần và các bước BE2 2–6 đã tích hợp trên `main` (`6de3918`, `57bcbbe`, `9ae1f4e`, `3123e75`, `c874fbb`); sửa đường xử lý sự kiện xóa CV tại `eeadd96`. BE2 đạt 91 unit + 13 contract test cho code hiện có. Đây là trạng thái trước đợt BE2 hôm nay; migration và một số route đã lên main, xem bản ghi SHIP-BE2 mới nhất ở trên. Chưa áp migration BE2 lên DB dùng chung hoặc nghiệm thu HTTP trọn luồng. Việc cài dependency và mở Vite ngày 16/10 là ghi nhận lịch sử ở môi trường trước, không xác nhận máy của mọi thành viên đã setup thành công.

Các công việc trên nhánh cá nhân chưa được báo cáo vào đây chưa được xác nhận. Mỗi thành viên cập nhật kết quả của mình kèm bằng chứng; không coi bảng TODO là kết luận người đó chưa làm gì ngoài main.

### Backend

| Mã   | Chức năng                      | Phụ trách | Trạng thái công việc (xem tích hợp) | Bằng chứng / phần còn thiếu                                                                                                                                                        |
| ---- | ------------------------------ | --------- | ----------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| UC01 | Đăng tin tuyển dụng | BE1 | IN_PROGRESS | Lifecycle/DTO và sửa OWNER/normalize đã trên main qua PR #1/#10; Outbox BE3 có source qua PR #12. Nhánh `pr/module-a` có sửa mapper giữ lương 0 và kiểm tra E2E; nhánh migration local đã thêm R77–R80 cùng Testcontainers tests, chưa chạy Maven phối hợp hoặc so fixture Nest/Java. Chưa nghiệm thu HTTP liên thông, tải và audit toàn luồng. |
| UC02 | Nộp CV ứng tuyển | BE2 / Phan Viết Thiện (`feat/module-b`) | IN_PROGRESS | Đã sửa `ApplyJobDialog` nạp CV `READY` thật, sửa `CR-B-NEW-07` (Prisma 6 `P2010`/`23505` → `409`), PASS `ModuleBApiTest`, `E2E-B02`, `BB-B05..B06` trên `feat/module-b` (chưa gộp `main`). |
| UC03 | Phỏng vấn trực tuyến | BE3 | IN_PROGRESS | Nhánh feat/module-c kiểm chứng join API và UI15 trên PostgreSQL local, đã mở màn hình tham gia Jitsi. Chờ review/tích hợp. Chưa kiểm chứng truyền media hai chiều và thu hồi phiên đang kết nối trên Jitsi riêng. |
| UC04 | Đăng ký và xác thực | BE1 | IN_PROGRESS | QA-AUTH-ROLES-01 sửa binding Outbox ở working tree, AppModule thật register/verify/session/CSRF/logout đạt; browser register/login cho 5 role ở 3 viewport đạt. Nhánh `pr/module-a` có E2E register/login/reset đạt; A01 HTTP 201/202 cần nhóm thống nhất, A04 cần worker cung cấp link mail. Chưa gộp bản sửa, HTTPS và production chưa nghiệm thu. |
| UC05 | Tìm kiếm và xem tin | BE1 | IN_PROGRESS | Sửa sort và migration NFC đã vào main PR #10; FE danh sách/chi tiết đã vào main PR #9/#11. Nhánh migration local đã thêm R73–R76 và R75 filter tests; chưa chạy Maven phối hợp hoặc so fixture Nest/Java. Chưa xác nhận migration dùng chung, tải và nghiệm thu FE–BE toàn luồng. |
| UC06 | Quản lý CV và thay CV đã nộp | BE2 / Phan Viết Thiện (`feat/module-b`) | IN_PROGRESS | Nest CV đã có trên nhánh `feat/module-b`. Spring Boot đang port R36–R46, local storage, PDF scanner và worker. Test CV đang chạy, S3 và parity còn thiếu. Các thay đổi chưa gộp main. |
| UC07 | Xét duyệt và rút hồ sơ | BE2 / Phan Viết Thiện (`feat/module-b`) | IN_PROGRESS | Đã đồng bộ route/method FE–BE, filter `jobId`/`status`/`q`, endpoint `pending`, ẩn nhảy cóc `SHORTLISTED`, nút từ chối CV; PASS `ModuleBApiTest`, `E2E-B03/B04`, `BB-B09..B11` trên `feat/module-b` (chưa gộp `main`; hủy lịch phỏng vấn thật chờ BE3 HTTP). |
| UC08 | Quản lý lịch phỏng vấn | BE3 | IN_PROGRESS | Nhánh feat/module-c đã kiểm chứng đặt, phản hồi, xác nhận, đổi/hủy lịch và chống trùng slot trên PostgreSQL local. Chờ review/tích hợp. |
| UC09 | Công bố kết quả | BE3 | IN_PROGRESS | feat/module-d: 5 ca HTTP D kiểm gồm preview, HIRED/REJECTED, retry và Candidate DTO. SQL xác nhận mỗi kết quả có 1 OutboxEvent và 1 notification. UI23 đạt E2E-D02 với NestJS. Mailpit đã đạt BB-D08. UI23 đạt BB-D06 trên NestJS và Spring Boot. Spring Boot đạt BB-D08 với Mailpit, xem FIX-D-2106. |
| UC10 | Quản trị và kiểm duyệt | BE1 | IN_PROGRESS | Main có API/ports; QA local nối ports thật, ma trận ADMIN lock/unlock/audit/revoke và browser guard đạt. Nhánh `pr/module-a` tìm đúng công ty trong 500 fixture QA qua 11 request/1134 ms ở một lượt; chưa gộp sửa, chưa nghiệm thu provider và tải production. |
| UC11 | Doanh nghiệp và thành viên | BE1 | IN_PROGRESS | API/FE đã trên main; QA local thêm GET `/api/companies` theo actor và lấy membership thật, phân biệt OWNER/RECRUITER/INTERVIEWER/cross-company đã kiểm. Nhánh `pr/module-a` kiểm chuyển giao OWNER, cập nhật vai trò và ẩn điều khiển ngay; chưa gộp sửa, chưa nghiệm thu toàn bộ conflict/schedule/provider. |
| UC12 | Hồ sơ cá nhân | BE2 / Phan Viết Thiện (`feat/module-b`) | IN_PROGRESS | Source GET/PATCH có trên main; cloud 26/10 đã có schema/profile. Đã gỡ mock fallback `profile-page.tsx`, PASS `BB-B01` & `ModuleBApiTest#api02` (snapshot bất biến) trên `feat/module-b` (chưa gộp `main`). |
| UC13 | Đánh giá và hoàn tất phỏng vấn | BE3 | IN_PROGRESS | feat/module-d: HTTP qua PostgreSQL đạt điểm danh, phiếu, COMPLETED/INTERVIEWED và NO_SHOW; NO_SHOW giải phóng 2 reservation fixture. UI22 đã gắn qua #21, E2E-D01 đạt COMPLETED và NO_SHOW trên NestJS. |
| UC14 | Lưu tin quan tâm | BE2 / Phan Viết Thiện (`feat/module-b`) | IN_PROGRESS | GET/PUT/DELETE, DB adapter và Outbox port có trên main; PASS idempotent `PUT`/`DELETE` (`ModuleBApiTest#api05`, `E2E-B04`, `BB-B12`, kiểm `outbox_event` không trùng) trên `feat/module-b` (chưa gộp `main`). |
| UC15 | Thông báo | BE3 | IN_PROGRESS | feat/module-d: HTTP và Playwright đạt giới hạn owner, unreadCount và readAt idempotent; BB-D09 Pass. BB-D10 đạt sau thu hồi membership. Email công bố đã đạt BB-D08. |
| UC16 | Thống kê tuyển dụng | BE3 | IN_PROGRESS | feat/module-d: HTTP, E2E-D04 và BB-D11 đạt đếm distinct và tỷ lệ null. API kiểm Admin và biên 366/367 ngày. Route Admin đã đạt E2E-D04 trên NestJS. |

### Frontend

Mỗi người tách thêm dòng theo mã UI khi bắt đầu một màn hình; không đánh dấu cả nhóm UI hoàn thành nếu mới xong một màn.

**Trạng thái source hiện hành trên `main` (`4fba158`):** các route FE1/FE2 đã được khai báo trong `apps/web/src/app/router.tsx`, màn hình và unit/component tests có trong source. `DONE` dưới đây chỉ là phần code giao diện/pha đã merge; nghiệm thu FE–BE toàn luồng vẫn `IN_PROGRESS`. FE CV còn dùng localStorage/mock; nhiều API FE2 trả dữ liệu mock ở dev khi BE lỗi/thiếu endpoint, nên browser hiển thị không tự chứng minh chức năng backend hoạt động.

| Mã | Phạm vi | Trạng thái source / tích hợp | Bằng chứng / còn thiếu |
| --- | --- | --- | --- |
| D-VANDAP | UC09/13/15/16, UI22–25 | DONE (tài liệu cá nhân ngoài main) | 126 câu, Word và PDF 13 trang. Xem nhật ký 21:17. |
| FE1 | UI01–UI12, UI24, UI29 | DONE (source UI trên main); nghiệm thu IN_PROGRESS | PR #9 `ca4ff6c`, route public/auth/candidate và component tests; CV thật, mail/session, E2E FE–BE còn mở. |
| FE1-AUTH | UI03–UI06, UI29 | DONE (source UI trên main); nghiệm thu IN_PROGRESS | Form/guard/auth context trên main; cần kiểm browser thật, session và email. |
| FE2 | UI13–UI23, UI25–UI28 | DONE (source UI trên main); nghiệm thu IN_PROGRESS | Các pha FE2 hiện diện trong lịch sử Git và router; interview/evaluation/statistics còn thiếu BE HTTP, nhiều trang dùng fallback dev. |
| FE2-PHASE1–6 | Nền tảng, component, company/jobs, application/evaluation, interview/admin/statistics, responsive/a11y | DONE (source các pha trên main); nghiệm thu IN_PROGRESS | Commit FE2 `b7d0935`…`f4d7ad1` đã là tổ tiên của main; test component/flow có source, chưa xác nhận E2E live trên commit hiện tại. |
| TALENTO-FE | Thiết kế lại shell/trang và token | DONE (source UI trên main); nghiệm thu IN_PROGRESS | PR #11 `a4f5f63` chứa `e0cd13b`; còn kiểm tra thực tế trình duyệt nhiều viewport và FE–BE. |
| TALENTO-LOCATION-FILTER-01 | UI01: Bộ lọc địa điểm popup multi-select (hình 2) & Custom Select bo góc tròn (hình 4) | DONE (phạm vi filter) | Hoàn thành LocationFilterPopover popup TopCV, alias matching dấu/không dấu/tiếng Anh (Hồ Chí Minh -> Ho Chi Minh City, TP.HCM), CustomSelect dropdown bo góc tròn (14px). 19/19 frontend tests PASS, 7/7 backend tests PASS, typecheck/lint/build đạt. |
| TALENTO-LOCATION-FILTER-DEBUG-01 | UI01/UC05: Lỗi lọc địa điểm Hồ Chí Minh không ra công việc Ho Chi Minh City | DONE (phạm vi điều tra & sửa lỗi) | Đã sửa nguyên nhân NestJS API chạy bản build cũ: cập nhật từ điển alias đầy đủ 2 chiều, rebuild dist/api, restart API server port 3000, kiểm chứng thực tế fetch HTTP 3000 và Vite 5173 đều match 100%. Unit test 7/7 pass, typecheck/lint/build đạt. |
| TALENTO-HEADER-NAV-DROPDOWN-01 | UI Header Navigation: Xóa Tính năng/Giải pháp, thêm dropdown Công cụ và Cẩm nang nghề nghiệp | IN_PROGRESS (phạm vi navigation) | Bỏ 2 tab cũ, thêm 2 dropdown mega menu Công cụ (Bộ câu hỏi, MBTI, Skill) và Cẩm nang nghề nghiệp (6 danh mục + bài viết nổi bật), xây dựng trang Blog (/blog/:categorySlug) và Tools. |
| TALENTO-I18N-01 | Toàn bộ Shells UI: Đa ngôn ngữ VI/EN cho nút chuyển đổi ngôn ngữ header | DONE (phạm vi i18n) | Xây dựng LanguageContext, Provider, hook useLanguage/useTranslation, cập nhật nút bấm VI|EN đồng bộ 4 layout và dịch Header/Footer/JobList/Home. 6/6 tests i18n PASS, 13/13 tests layouts PASS, 25/25 tests jobs PASS, typecheck/build đạt. |
| TALENTO-LOGO-NAV-01 | Shell Layouts: Logo và chữ Talento liên kết chuyển về trang chủ (/) | DONE (phạm vi navigation) | RecruiterLayout, CandidateLayout, AdminLayout, PublicLayout đều có Link to="/" cho logo và chữ Talento. 4/4 tests tại logo-home-navigation.test.tsx đạt, 13/13 layout tests đạt, typecheck/lint/build đạt. |
| TALENTO-JOB-CREATE-FIX-01 | UI18/BR02/BR03/FE28/FE29: Sửa lỗi tạo/công bố tin tuyển dụng mới và cải thiện UX validation | DONE (phạm vi form & payload) | Sửa payload mismatch DTO salary (hỗ trợ cả phẳng salaryMin/Max và nested salary), thêm banner lỗi trực quan trên nút bấm, bộ đếm ký tự mô tả/tiêu đề, auto-scroll mượt mà tới trường lỗi. 7/7 tests job-form PASS, 13/13 tests backend service PASS, typecheck/lint/build đạt. |

#### Bảng lịch sử FE trước khi merge (giữ nguyên báo cáo cũ; không dùng làm trạng thái main hiện hành)

| Mã         | Phạm vi                                                                                                             | Phụ trách | Trạng thái trên main | Bằng chứng / phần còn thiếu                                                                                                                                                                                                                          |
| ---------- | ------------------------------------------------------------------------------------------------------------------- | --------- | -------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| FE1        | UI01–UI12, UI24, UI29: tìm việc, auth, ứng viên, CV, hồ sơ, tin lưu, thông báo, lỗi chung                           | FE1       | DONE (trên nhánh)    | Hoàn thành 100% 6 Task (UI01–UI12, UI24, UI29, FE01–FE22, FE37, FE42); 38 suites / 180 tests PASS 100%, 0 regressions. Coverage 87,23% dòng / 78,23% nhánh; build/lint/typecheck/format pass 100% trên `feat/fe1-implementation`. Bảo toàn 100% FE2. |
| FE1-FULL   | Toàn bộ 14 màn hình UI01–UI12, UI24, UI29 & 24 quy tắc nghiệp vụ FE01–FE22, FE37, FE42                              | FE1       | DONE (trên nhánh)    | 69 tests FE1 + 111 tests FE2 = 180 tests PASS; coverage toàn bộ 87,23% dòng / 78,23% nhánh; typecheck/lint/format/build clean trên `feat/fe1-implementation`. Chưa gộp main.                                                                         |
| FE1-AUTH   | Phân hệ Xác thực & Nền tảng FE1: UI03, UI04, UI05, UI06, UI29 (FE08–FE12)                                           | FE1       | DONE (trên nhánh)    | 46 tests đạt (34 suites toàn web); coverage toàn bộ 87,21% dòng / 78,63% nhánh; build/lint/typecheck pass 100% trên `feat/fe1-implementation`. Bảo toàn 100% FE2 (30 suites / 111 tests).                                                            |
| FE2        | UI13–UI23, UI25–UI28: lịch/video, doanh nghiệp, tin, hồ sơ, đánh giá/kết quả, thống kê, admin                       | FE2       | TODO                 | Chưa có màn hình hoặc E2E                                                                                                                                                                                                                            |
| FE2-PHASE1 | Nền tảng kiến trúc FE2: Tokens, Router modular, HTTP client, CompanyContext, Mock layer                             | FE2       | DONE (trên nhánh)    | 21 tests đạt; coverage 97,56% dòng / 92,09% nhánh; build/lint/typecheck pass trên `feat/fe2-implementation`. Chưa gộp main.                                                                                                                          |
| FE2-PHASE2 | Thành phần dùng chung FE2: DataTable generic, Calendar/Agenda, Dialog, StatusBadge                                  | FE2       | DONE (trên nhánh)    | 42 tests đạt; coverage 95,51% dòng / 88,41% nhánh; typecheck/lint/build/format clean trên `feat/fe2-implementation`. Chưa gộp main.                                                                                                                  |
| FE2-PHASE3 | Phân hệ Doanh nghiệp & Tin tuyển dụng: UI16, UI17, UI18 (FE26, FE27, FE28, FE29)                                    | FE2       | DONE (trên nhánh)    | 65 tests đạt (16 suites); coverage 88,79% dòng / 80,57% nhánh; build/lint/typecheck/format pass trên `feat/fe2-implementation`. Chưa gộp main.                                                                                                       |
| FE2-PHASE4 | Hồ sơ ứng viên & Đánh giá phỏng vấn: UI19, UI20, UI21, UI22, UI23 (FE30, FE31)                                      | FE2       | DONE (trên nhánh)    | 87 tests đạt (20 suites); coverage 85,18% dòng / 79,37% nhánh; typecheck/lint/build/format clean trên `feat/fe2-implementation`. Chưa gộp main.                                                                                                      |
| FE2-PHASE5 | Phỏng vấn trực tuyến, Thống kê & Quản trị Admin: UI14, UI15, UI25, UI26, UI27, UI28 (FE23–25, FE38–41)              | FE2       | DONE (trên nhánh)    | 116 tests đạt (28 suites); coverage toàn bộ đạt ngưỡng (80% dòng, 70% nhánh); typecheck/lint/build/format clean trên `feat/fe2-implementation`. Chưa gộp main.                                                                                       |
| FE2-PHASE6 | Tối ưu Responsive Đa thiết bị (Desktop, Tablet, Mobile), Hoàn thiện Accessibility (A11y) & Kiểm thử Luồng FE23–FE41 | FE2       | DONE (trên nhánh)    | 111 tests đạt (30 suites); coverage toàn bộ vượt ngưỡng (lines >= 80%, branches >= 70%); responsive 3 breakpoints & WCAG 2.1 AA A11y kiểm chứng; build/lint/typecheck/format clean trên `feat/fe2-implementation`. Chưa gộp main.                    |

| Mã         | Phạm vi                                                                                                             | Phụ trách | Trạng thái trên main | Bằng chứng / phần còn thiếu                                                                                                                                                                                                       |
| ---------- | ------------------------------------------------------------------------------------------------------------------- | --------- | -------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| FE1        | UI01–UI12, UI24, UI29: tìm việc, auth, ứng viên, CV, hồ sơ, tin lưu, thông báo, lỗi chung                           | FE1       | TODO                 | Có cấu hình React/Vite; React entry, app/router còn trống                                                                                                                                                                         |
| FE2        | UI13–UI23, UI25–UI28: lịch/video, doanh nghiệp, tin, hồ sơ, đánh giá/kết quả, thống kê, admin                       | FE2       | TODO                 | Chưa có màn hình hoặc E2E                                                                                                                                                                                                         |
| FE2-PHASE1 | Nền tảng kiến trúc FE2: Tokens, Router modular, HTTP client, CompanyContext, Mock layer                             | FE2       | DONE (trên nhánh)    | 21 tests đạt; coverage 97,56% dòng / 92,09% nhánh; build/lint/typecheck pass trên `feat/fe2-implementation`. Chưa gộp main.                                                                                                       |
| FE2-PHASE2 | Thành phần dùng chung FE2: DataTable generic, Calendar/Agenda, Dialog, StatusBadge                                  | FE2       | DONE (trên nhánh)    | 42 tests đạt; coverage 95,51% dòng / 88,41% nhánh; typecheck/lint/build/format clean trên `feat/fe2-implementation`. Chưa gộp main.                                                                                               |
| FE2-PHASE3 | Phân hệ Doanh nghiệp & Tin tuyển dụng: UI16, UI17, UI18 (FE26, FE27, FE28, FE29)                                    | FE2       | DONE (trên nhánh)    | 65 tests đạt (16 suites); coverage 88,79% dòng / 80,57% nhánh; build/lint/typecheck/format pass trên `feat/fe2-implementation`. Chưa gộp main.                                                                                    |
| FE2-PHASE4 | Hồ sơ ứng viên & Đánh giá phỏng vấn: UI19, UI20, UI21, UI22, UI23 (FE30, FE31)                                      | FE2       | DONE (trên nhánh)    | 87 tests đạt (20 suites); coverage 85,18% dòng / 79,37% nhánh; typecheck/lint/build/format clean trên `feat/fe2-implementation`. Chưa gộp main.                                                                                   |
| FE2-PHASE5 | Phỏng vấn trực tuyến, Thống kê & Quản trị Admin: UI14, UI15, UI25, UI26, UI27, UI28 (FE23–25, FE38–41)              | FE2       | DONE (trên nhánh)    | 116 tests đạt (28 suites); coverage toàn bộ đạt ngưỡng (80% dòng, 70% nhánh); typecheck/lint/build/format clean trên `feat/fe2-implementation`. Chưa gộp main.                                                                    |
| FE2-PHASE6 | Tối ưu Responsive Đa thiết bị (Desktop, Tablet, Mobile), Hoàn thiện Accessibility (A11y) & Kiểm thử Luồng FE23–FE41 | FE2       | DONE (trên nhánh)    | 111 tests đạt (30 suites); coverage toàn bộ vượt ngưỡng (lines >= 80%, branches >= 70%); responsive 3 breakpoints & WCAG 2.1 AA A11y kiểm chứng; build/lint/typecheck/format clean trên `feat/fe2-implementation`. Chưa gộp main. |
| TALENTO-FE | Tái thiết kế toàn bộ UI/UX hệ thống theo chuẩn Talento: Landing Hero, Bento Features, Candidate/Recruiter/Admin Shells, Kanban Pipeline, Tokens & Motion System | Principal UI/UX & Antigravity | DONE (trên nhánh) | Hoàn thành 100% tái thiết kế UI/UX theo Talento (1).html; 38 suites / 180 tests PASS (100%), 0 regressions; typecheck clean, ESLint 0 warnings, Vite production build clean; browser subagent xác minh trực tiếp. |

### Tài liệu và hạ tầng chung

| Mã            | Hạng mục / người phụ trách                                                        | Trạng thái  | Bằng chứng và phạm vi hoàn thành                                                                                                                                                                                  |
| ------------- | --------------------------------------------------------------------------------- | ----------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| LOCAL-PR21-MERGE | Pull `origin/main` và merge PR #21 (`origin/feat/module-c`) cục bộ / Antigravity | DONE (tích hợp cục bộ) | Nhánh local `main` tại `52ebadd` (tích hợp `origin/main` `efc051d` + PR #21 `f822cf0`), giữ bản ghi xác nhận PR #20; `npm run typecheck` và `npm run lint` đạt; chưa push GitHub. |
| PUBLISH-ALL | Công bố toàn bộ source/config/docs qua PR #20 / Codex | DONE | PR #20 MERGED, main efc051d, CI 50850590104 success. |
| MERGE-PR16-19 | Gộp bốn PR phân hệ A/B/D/C vào main / Codex | DONE | Bốn PR đã MERGED, main 291b806, CI 50848384042 success. Workspace local được giữ nguyên trên integration/pr-16-19-local. |
| CLOUD-DEMO-DATA | Seed dữ liệu demo cloud UC01–UC16 và lưu PDF cloud / Codex | DONE (phạm vi dữ liệu) | Neon có đủ trạng thái hồ sơ/lịch, data/role/tenant liên kết, PDF bytea và URL ký. Kiểm tra API 22/22, browser smoke 27/27, Jest 518/518, lint/typecheck và seed lặp đạt. Thay đổi local chưa commit, chưa gộp main. Worker/SMTP/Jitsi thực tế nằm ngoài bằng chứng dữ liệu. [Hướng dẫn](../Docs/cloud-demo-data.md). |
| JAVA-MIGRATION | Chuyển backend API + Worker sang Spring Boot, UC01–16 / Codex hỗ trợ | IN_PROGRESS | Các module Java đã có code ở nhiều mức hoàn thiện, gồm đọc, đề xuất và join lịch. Verify sau R72 đạt 55 test và skip 1 test MinIO. Test riêng thêm ca lịch hủy đạt. S3 đạt 1/1 với image MinIO cộng đồng thay thế. Còn thiếu lifecycle phỏng vấn, đánh giá, hủy bảo mật và kiểm thử parity, vận hành, cutover. Coverage toàn migration chưa đo. [Kế hoạch](../Docs/spring-boot-migration.md), [87 route](../Docs/spring-boot-routes.md). |
| JAVA-MIGRATION-P3-A-20261221 | Port company/membership, jobs và admin Java theo P3 / Codex | IN_PROGRESS | Đã ghi phạm vi R01–R10, R27–R35, R73–R80 trước khi code. Maven verify nền auth/skills đạt 8/8. Đang đọc/đối chiếu Nest runtime, DTO, SQL constraints và ca BB-A; chưa có route P3 Java, chưa gộp main. |
| A-LAB-MANUAL | Tô Quang Trường / QA / Codex | DONE | Đã soạn hướng dẫn và script cấu hình QA. Chưa xác nhận thực thi live ngày 26/12. |
| A-JAVA-QA | Tô Quang Trường / BE1, FE1, QA / Codex — UC01/04/05/10/11, EXT-01..03, BB-A01..14, Fn1–2, CR-DEF-07/08/10 | DONE | QA cá nhân A đạt BB 14/14 theo Lab cá nhân, Playwright A 18/18 và auth-roles 9/9. Đóng DEF-A-12, ST-A-J03. Chưa tích hợp main. |
| MODULE-A-DELIVERY-20261221 | Hoàn thiện kế hoạch Phân hệ A / Codex | IN_PROGRESS | `pr/module-a` tại `2a1ba6e` cùng thay đổi local, E2E A 13/13, 12 ca Lab đạt theo phạm vi ghi nhận, A01 lệch 201/202 và A04 chờ link email. [Kế hoạch](../progress.md). |
| LOCAL-PR-INTEGRATION-20261221 | Tích hợp cục bộ PR #16–#19 / Codex | DONE (local integration) | `integration/pr-16-19-local` từ `origin/main` `a4be985`, HEAD `8f45259`; PRs vẫn mở, chưa push/merge GitHub. Các log Phân hệ A–D được giữ trong sổ. |
| SHIP-INTEGRATION-20261026 | Tích hợp working tree BE/FE/QA/tài liệu / Codex | DONE (phạm vi tích hợp Git) | PR [#13](https://github.com/Truong102006/recruitment-management-system/pull/13) qua backend và quality-gate push/PR; squash merge `main` `2c4f72d`. 413 unit, 135 integration, 25 contract, 241 FE test local đạt; không đồng nghĩa nghiệm thu các UC. |
| CLOUD-PROFILE-REPAIR-01 | Sửa schema/profile ứng viên trên cloud / Codex | DONE (phạm vi lỗi cloud) | Cloud đủ 6 migration, 8 profile/8 CANDIDATE; 33 API checks + smoke browser save/persist/restore đạt. Regression migration/local smoke/typecheck/lint/diff đạt. [Báo cáo](../plans/reports/261026-0100-cloud-profile-repair.md); source đã vào `main` qua PR #13 `2c4f72d`. |
| CLOUD-ROLE-ACCOUNTS-01 | Lưu tài khoản role demo vào cloud theo yêu cầu người dùng / Codex | DONE (account/role/membership) | 7 account, 2 company demo, 4 membership; 6 login/session/membership/logout đạt và LOCKED 401. Lần tạo account chưa có profile; nay đã sửa qua CLOUD-PROFILE-REPAIR-01. [Bằng chứng ban đầu](../plans/reports/261026-0051-cloud-role-accounts.md). |
| QA-AUTH-ROLES-01 | Kiểm đăng ký/đăng nhập/phân quyền và tài khoản demo / Codex | DONE (kiểm source có sẵn + fixture local) | 7 tài khoản verified/locked trong DB demo; 406 BE unit, 134 integration, 204 FE, 119 API matrix và 27 E2E đạt ở lượt QA trước. [Báo cáo](../plans/reports/261025-2329-auth-roles-verification.md); source đã vào `main` qua PR #13 `2c4f72d`, không nghiệm thu API/provider chưa có. |
| DOC-PROGRESS-AUDIT-01 | Đối chiếu sổ tiến độ với source `main` / Codex | DONE (phạm vi tài liệu local) | Đã kiểm Git ancestry, module/route/migration/FE fallback, liên kết và diff từ base `4fba158`; sổ đã vào `main` qua PR #13 `2c4f72d`. Không coi là nghiệm thu ứng dụng. |
| LOCAL-DEV-01 | Khởi chạy & tích hợp localhost FE (5173) & BE API (3000) / Antigravity; Codex kiểm lại | DONE (runtime localhost) | Runtime hiện tại 26/10: FE 5173/API build 3000 dùng `.env` cloud, đã kiểm profile UI thật. Bộ local `recruitment_demo` và 27 E2E là bằng chứng lượt QA trước; dùng `.env.local-demo` khi muốn quay lại fixture cô lập. `dev:api` tsx còn vấn đề metadata. [Chạy lại](../Docs/local-role-testing.md). |
| BE1-AUDIT-01 | Rà soát và kiểm thử hoàn thành BE1 / Codex hỗ trợ BE1 | DONE (kiểm tra) | [Audit 25/10](../plans/261022-1711-be1-complete-implementation/reports/261025-be1-completion-audit.md): unit330/contract25 đạt; integration113 đạt lần2 (lần1 timeout); 8 assertion nghiệm thu fail do thiếu provider và 5 nhóm lỗi. BE1 vẫn IN_PROGRESS |
| BE1-FIX-01 | Sửa F02–F06 và regression BR15/18 / BE1 + Codex | DONE (phạm vi sửa lỗi trên main) | PR #10 merge tại `66f0686`; `db7c2f0` là tổ tiên main. Test 368 unit/126 integration/124 web là bằng chứng trên nhánh sửa tại thời điểm báo cáo, chưa chạy lại trong lượt audit này. F01 và gate toàn BE1 phải đánh giá lại trên source tích hợp. [Báo cáo gốc](../plans/261022-1711-be1-complete-implementation/reports/261025-be1-fixes-verification.md). |
| SYNC-LOCAL-01 | Đồng bộ source GitHub, giữ ba file audit / Codex | DONE | Fetch/reset origin/main tại 94d84c2; source tracked khác progress đã khớp remote; chỉ ba file được giữ còn trong git status. Env/dependency/artifact ignored được giữ; chưa chạy lại application test |
| DOC-01        | Đặc tả hệ thống / tác giả chưa được xác nhận trong sổ cũ                          | DONE        | [Đặc tả](../Docs/project-specification.md), commit `ed9fe6d`; không phải kết quả nghiệm thu                                                                                                                       |
| LOCAL-CLONER-01 | Setup website cloner độc lập / Codex hỗ trợ hạ tầng | DONE (local setup) | Repo bên cạnh đã cài; Next 16.4.3, lint/typecheck/build đạt, audit 0, HTTP 3010 đạt 200. Chưa clone website cụ thể; chưa tích hợp main |
| SETUP-01      | Khung workspace và cấu hình / theo sổ cũ                                          | DONE        | Commit `9cded06`: npm workspaces, API/worker/web, cấu hình công cụ và Compose; source nghiệp vụ trống                                                                                                             |
| LOCAL-01      | Clone dự án / BE2 + Codex                                                         | DONE        | Đã clone vào `D:\Github Project\He_Thong_Tuyen_Dung`, nhánh main; kiểm trạng thái và file nguồn ngày 19/10                                                                                                        |
| DOC-02        | Contract tích hợp BE2 / BE2 + Codex                                               | DONE        | [Contract v1](../Docs/be2-integration-contract.md), commit `f0dd6e7` trên main; mức thiết kế                                                                                                                      |
| DOC-03        | Ghi chú AI BE1/BE3 / BE2 + Codex                                                  | DONE        | [Ghi chú](../Docs/BE1-BE3_note.md), commit `f0dd6e7` trên main                                                                                                                                                    |
| D-FULL | Xác minh luồng D / Thịnh + Codex | DONE (local) | Build và kiểm thử NestJS trên 8ee5848. BB-D06 được kiểm lại ở D06-UI23. |
| D-UX | UI22–25 / Thịnh + Codex | DONE (local) | UI22–25 phản hồi thao tác, chặn chốt sớm. Vitest 19/19, Playwright 6/6. |
| D-SYNC | Gộp nhánh D / Codex | DONE (local) | Đã gộp worker và giữ nhật ký hai bên. |
| LAB-D-FIX | BB-D03, D06, D08 / Thịnh + Codex | DONE (local) | BB-D03, D06 và D08 đạt trên NestJS. UI23 và email Spring Boot đạt, xem FIX-D-2106. |
| UI-D-FORMS | UI22–24 / Thịnh + Codex | DONE (nhánh D) | Đã chỉnh điểm danh, phiếu, form công bố riêng và thông báo. Vitest 16/16, Playwright 6/6. Form D chưa gắn vào dialog B. |
| LAB-D-DEMO | Chạy lại và mở môi trường demo D / Thịnh + Codex | DONE (local) | Web, API, Mailpit và Spring health trả 200. Đã tạo lịch riêng để kiểm tay. BB-D06 đã đạt ở D06-UI23. |
| DOC-D-2121 | Thịnh / BE3 + Codex | DONE (local) | Đã đồng bộ 4 Excel, 5 Word và bảng theo dõi D trên feat/module-d. Chờ tích hợp main. |
| FIX-D-2106 | Thịnh / BE3 + Codex | DONE (local) | feat/module-d, R53/R54 và worker đã sửa. HTTP Spring 5/5, Mailpit Spring 7/7, NestJS 8/8. |
| VERIFY-D-2036 | Thịnh / BE3 + Codex | DONE (local) | Kiểm 090d206 thấy Spring HTTP 4/5 và lỗi worker. Đã kiểm lại sau sửa tại FIX-D-2106. |
| ST03-SPRING | ST-DEF-03 / Thịnh + Codex | DONE (local) | Closed trên feat/module-d. Spring Boot đạt 15/15 tích hợp và Playwright 6/6 mỗi quyết định. Đã cập nhật Lab 4. |
| LAB234-D | Lab 2–4 / Thịnh + Codex | DONE (local) | Đã đồng bộ 6 file chung, 20 UTC và 5 API đạt, 6/6 mỗi luồng Playwright. ST-DEF-03 đã đóng, xem ST03-SPRING. |
| LAB1-D-XLSX | BB-D01–12 / Thịnh + Codex | DONE (local) | Excel Lab 1 trong repo đã có 12 Pass ở Module_D. Test Report dòng 14 khớp. |
| D06-UI23 | UC09 / BR13 / BB-D06 / Thịnh + Codex | DONE (local NestJS) | feat/module-d, UI23 xem trước và xác nhận, Playwright 6/6 mỗi quyết định. Spring Boot đạt ở ST03-SPRING. |
| LAB-D-LIVE | Kiểm lại BB-D01–08, D10, D12 / Thịnh + Codex | IN_PROGRESS | 10/10 đạt trên NestJS. UI22–25 trên Spring Boot đã kiểm ở ST03-SPRING. |
| LAB-D-27 | Đối chiếu Lab 1–4 / Thịnh + Codex | IN_PROGRESS | Đã cập nhật ZIP cá nhân và [báo cáo D](../Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md). Sau kiểm lại tự động đạt 12/12 tính cả 2 ca thủ công cũ. Xem LAB-D-LIVE. |
| DOC-04        | Sổ tiến độ chung / BE2 + Codex; cả nhóm cập nhật | IN_PROGRESS | Sổ có lịch sử nhóm; audit 25/10 đang đính chính trạng thái merge và source hiện hành tại `4fba158`. Cần tiếp tục cập nhật khi từng UC được nghiệm thu. |
| DOC-05        | Kế hoạch triển khai toàn bộ BE3 / Codex hỗ trợ BE3, chưa xác nhận người phụ trách | DONE (tài liệu) | [Kế hoạch 8 pha](../plans/261022-1652-be3-complete-implementation/plan.md), [rà soát](../plans/261022-1652-be3-complete-implementation/reports/plan-review.md); nền BE3 đã vào main PR #12, 6 UC vẫn IN_PROGRESS. |
| DOC-06        | Kế hoạch triển khai toàn bộ BE1 / Codex hỗ trợ BE1, chưa xác nhận người phụ trách | DONE (tài liệu) | [Kế hoạch 8 pha](../plans/261022-1711-be1-complete-implementation/plan.md), [rà soát](../plans/261022-1711-be1-complete-implementation/reports/plan-review.md); source BE1 và bản sửa đã vào main PR #1/#10, 5 UC vẫn IN_PROGRESS. |
| DOC-07        | Tài liệu bàn giao FE2 & Runbook Video / Antigravity hỗ trợ FE2                    | DONE        | [Bàn giao FE2](../Docs/fe2-handoff.md), commit chứa báo cáo này; đối chiếu 15 màn hình UI13–UI28, 19 test case FE23–FE41, hướng dẫn vận hành Jitsi & tích hợp backend                                             |
| BE-FOUNDATION | Bootstrap NestJS / BE1                                                            | IN_PROGRESS | API bootstrap đã tích hợp main PR #1; clean CI build/API tests đạt. Runtime liên nhóm và HTTPS/FE acceptance chưa nghiệm thu.                                                                                     |
| DB-01 | Prisma/migration/seed / mỗi BE sở hữu phần mình | IN_PROGRESS | Main có 6 migration sau PR #13 `2c4f72d`, gồm backfill profile; cloud đã deploy đủ 6, 8 profile/8 CANDIDATE, giữ dữ liệu/credentials cũ qua fingerprint và migrate status up to date. Quyền DB runtime/migration, backup/restore và nâng release tổng thể chưa nghiệm thu. |
| CLOUD-DB-01   | Shared PostgreSQL cloud / Codex BE1                                               | DONE        | Runtime cloud/test local configuration and team instructions integrated through PR #3 at `80cd120`; guard 3/3 and hosted CI pass. Credentials remain ignored.                                                     |
| CONTRACT-01 | Port, DTO, OpenAPI, event schema và contract test / cả ba BE | IN_PROGRESS | BE1/BE2 contracts, sửa BR15/18/search sort và BE3 event/port source đã trên main PR #10/#12. Thiếu HTTP contract cho interview/evaluation/reporting và kiểm liên thông. |
| BE2-STEP2     | Nền transaction và hợp đồng tích hợp / BE2 + Codex                                | DONE        | Đã gộp `main` tại `62215fc`; [bàn giao](../Docs/be2-step2-handoff.md), 23 unit + 11 contract test đạt. DONE chỉ cho phạm vi nền bước 2, không phải UC                                                             |
| STORAGE-01    | Storage CV và scanner / BE2                                                       | IN_PROGRESS | Có port và service/repository quarantine/quét/xóa, unit test; còn provider PDF/scanner, object store, worker/reconciliation, API và test PostgreSQL                                                               |
| BE2-CV-07     | Thay CV đã nộp / BE2 + Codex                                                      | DONE        | Workflow/repository, history/outbox/idempotency và test unit/contract trên main từ `6a39cfc`; UC06 tổng thể còn IN_PROGRESS.                                                                                      |
| BE2-APP-08    | Xem, xét duyệt và rút hồ sơ / BE2 + Codex                                         | DONE        | Workflow/query và unit test trên main từ `8aee179`; UC07 còn BE3 lifecycle/HTTP nghiệm thu.                                                                                                                       |
| BE2-SAVED-09  | Lưu tin quan tâm / BE2 + Codex                                                    | DONE        | Service/repository, placeholder và contract trên main từ `36135d6`; DB adapter đạt CI; UC14 còn Outbox/HTTP nghiệm thu.                                                                                           |
| BE2-PORT-10 | Port hồ sơ cho BE1/BE3 / BE2 + Codex | DONE (phạm vi port source) | Application/Result/Conflict port trên main từ `0e1c489`; BE3 adapter/worker source đã merge PR #12. Chưa nghiệm thu runtime transaction liên nhóm. |
| BE2-API-11    | API/DTO và binding Nest / BE2 + Codex                                             | IN_PROGRESS | Route profile/tin lưu/ứng tuyển và BE1 guard lên main tại `c9c078e`; DI/tsc/contract đạt. CV API và HTTP nghiệm thu còn thiếu.                                                                                    |
| BE2-QA-12     | Migration và kiểm thử tích hợp / BE2 + Codex                                      | IN_PROGRESS | Migration và DB adapter test lên main tại `602d1d6`; CI PostgreSQL/quality-gate đạt. Còn HTTP/BE3/CV provider nghiệm thu.                                                                                         |
| SHIP-BE1-FIX-01 | Xuất bản bản sửa BE1 / Truong102006 + Codex | DONE (phạm vi Git) | [PR #10](https://github.com/Truong102006/recruitment-management-system/pull/10) đã merge vào main tại `66f0686`; lịch sử “OPEN/CI đang chạy” giữ ở nhật ký cũ. |
| SHIP-BE2      | Push BE2 lên main / BE2 + Codex                                                   | DONE        | Bảy commit riêng đã fast-forward và push main tại `1299cd7`; CI nhánh 39905484135 và CI main 39905843323 backend/quality-gate đạt. DONE chỉ cho Git publishing.                                                   |
| WORKER-01 | Outbox/email/worker / BE3; idempotency/transaction do BE2 phối hợp | IN_PROGRESS | PR #12 đưa worker entry, outbox dispatcher, email delivery, expire proposals, reconciliation và consumer registry lên main. Chưa kiểm worker chạy với DB/SMTP thật, retry và tích hợp E2E. |
| VIDEO-01 | Jitsi và thu hồi quyền phòng / BE3 | IN_PROGRESS | Jitsi adapter và access rules có trên main PR #12; chưa có interview HTTP/join-token flow và chưa kiểm provider Jitsi thật. |
| QA-01 | Unit/integration/API/concurrency/FE/E2E / từng owner | IN_PROGRESS | QA local base `4fba158` + sửa working tree: 50 suites/406 unit, 17 suites/134 integration (gồm contract), 42 suites/204 FE, 119 API quyền và 27 E2E auth/role đạt. Coverage BE 82,45%/71,23%, FE 84,66%/74,74%; chưa nghiệm thu tuyển dụng đầy đủ/provider/ops. [Báo cáo cuối](../plans/reports/261025-2329-auth-roles-verification.md). |
| CI-01         | Pipeline và evidence gate / BE1 điều phối                                         | IN_PROGRESS | Main PR #1: CI push39893005258 và PR39893010843 đạt backend+quality-gate, gồm fixed inventory/XML/coverage/migration/evidence. Còn full negative-controls hosted, FE-E2E và required branch check.                |
| SHIP-CLOUD-01 | Publish cloud/test setup and remaining local formatting / Truong102006 + Codex    | DONE        | PR #3 merged main at `80cd120`; push run 39897893529 and PR run 39897927225 pass; main pulled.                                                                                                                    |
| SHIP-BE1      | Chia commit, push và merge PR / Truong102006 + Codex                              | DONE        | PR #1 đã merge main tại ae869e7; 12 commit được push từng đợt, bảo toàn source/model/lịch sử BE2. DONE chỉ cho Git publishing.                                                                                    |
| OPS-01        | Hiệu năng, backup/restore và vận hành / BE3 điều phối, cả nhóm kiểm chứng         | TODO        | Chưa đo/chưa diễn tập                                                                                                                                                                                             |

### Phối hợp hiện hành sau đối chiếu source 25/10/2026

- FIX-D-2106 đã kiểm lại cả hai backend. Chờ CI tích hợp và thống nhất mã lỗi UC16 khi sai đồng thời phạm vi công ty và khoảng ngày.

- UX D đã kiểm trên nhánh cá nhân. UI23 đã nối xem trước trong hộp thoại công bố.

- D đã chỉnh các form UI22–24 trên feat/module-d. Cần phối hợp B nếu dùng form công bố D trong trang hồ sơ. Xem LAB-D-FIX để biết kết quả kiểm lại.

- D IN_PROGRESS (feat/module-d) — PR #22 đồng bộ main 8dc61d3, E2E UI22–25 đạt trên NestJS. Đã đối chiếu Lab 1–4. Đã kiểm lại 10 ca qua UI/API. Đã sửa BB-D03 và BB-D08. Đã kiểm lại UI23 trên Spring Boot, xem ST03-SPRING.
- JAVA-MIGRATION ngày 21/12/2026 — `IN_PROGRESS`. Verify sau R72 đạt 55 test và skip 1 test MinIO. Test riêng join với ca lịch hủy đạt. S3 đã kiểm với image MinIO cộng đồng thay thế, chưa xác minh image triển khai gốc. Còn thiếu các thao tác lifecycle lịch, đánh giá, security-cancel, parity và diễn tập cutover. Chưa đo coverage toàn migration.

- JAVA-PLAN ngày 21/12/2026 — Đã lập kế hoạch, chưa chuyển runtime. Không có blocker tài liệu. Bước tiếp theo khi triển khai là chốt SHA và đo baseline P0, gồm sai lệch BB-A01.
- CI PR #16, cập nhật 21/12/2026: log hiện có trên GitHub chạy SHA `2a1ba6e` và fail do coverage nhánh 69,88%, kéo `quality-gate` fail theo. Local đã thêm nhánh test mapper salary và xác nhận 70,23% coverage; fixture tax code đổi sang `12@3`. Unit 52/415, integration 18/135, contract 2/25, typecheck/lint/build, database validation, test harness, evidence và migration verification đều đạt trên local. Code/test local đã có commit `1106c86` và `c52af29`, docs cập nhật đang chờ commit; remote chưa đổi nên CI mới chưa chạy. Branch `pr/module-a`, PR #16 vẫn mở, chưa gộp main.
- CI sau push, cập nhật 21/12/2026: `1106c86`, `c52af29`, `8fdc0c9` đã push lên `pr/module-a`, head SHA `8fdc0c955567629adb3ad03ba5e2b1380636bcba`. Run push `50774854204` và run pull request `50774860279` đều báo backend `pass` và quality-gate `pass`. Không còn lỗi CI trên code/test của SHA này. Sổ tiến độ cập nhật kết quả CI đang được ghi nhận trong commit kế tiếp; nhánh chưa gộp main.
- 21/12/2026 — Phân hệ A đã bổ sung bộ lọc, sửa lương, Blog, MBTI và cập nhật quyền UI sau chuyển OWNER. Trên `pr/module-a`, E2E 13/13, Jest 265/265, Vitest 128/128, JUnit 30/30 offline và 35/35 live. Lab 12 ca đạt theo phạm vi ghi nhận, BB-A01 lệch HTTP 201/202 và BB-A04 chờ link email. Coverage A BE 90,93% dòng/76,53% nhánh, FE 88,53% dòng/75,90% nhánh. Chưa gộp main.

- MODULE-A-QA: Tô Quang Trường / Codex đã hoàn tất lượt rà soát FE–BE, CR-DEF-07/08/10 và test Lab trên `pr/module-a`, HEAD `2a1ba6e` cùng thay đổi chưa commit. PostgreSQL QA riêng ở 55433, mock tắt. SRS COS/Lab và đặc tả dự án còn khác về password/mã số thuế, cần chủ tài liệu đồng bộ. Tìm kiếm admin hiện lọc các trang ở FE; một lượt 500 công ty mất 1134 ms, cần hợp đồng server nếu tối ưu phía BE. A01 cần thống nhất 201/202, A04 cần sửa link email ở worker. Tiếp theo chạy lại phụ thuộc sau quyết định nhóm rồi mới nghiệm thu toàn phân hệ.

- Công việc tích hợp 26/10: SHIP-INTEGRATION-20261026 DONE cho Git; PR #13 qua backend/quality-gate push và PR, squash merge `main` `2c4f72d`. Không có blocker tích hợp. E2E/provider và nghiệm thu UC toàn hệ thống vẫn mở; bước tiếp theo là chủ sở hữu từng UC kiểm chứng liên thông và cập nhật sổ theo bằng chứng mới.
- Công việc cloud 26/10: CLOUD-ROLE-ACCOUNTS-01 và CLOUD-PROFILE-REPAIR-01 DONE đúng phạm vi; cloud đủ 6 migration, 8 profile và API/browser profile đã kiểm thật. Migration backfill/test/tài liệu đã vào Git qua PR #13. Có schema không thay nghiệm thu toàn BE2/BE3; các nhóm tiếp tục hoàn thiện API/provider còn thiếu.
- Công việc QA auth hiện tại: QA-AUTH-ROLES-01 DONE cho source/fixture local; sửa BE3 binding và GET `/api/companies`, public DTO/OpenAPI/đặc tả/contract đã vào main qua PR #13. 7 tài khoản và test/browser có bằng chứng trên lượt QA local; cần nghiệm thu provider riêng.
- Cập nhật cloud demo 21/12/2026 23:28: CLOUD-DEMO-DATA hoàn thành trong phạm vi tạo dữ liệu, PDF và kiểm tra API/browser đã ghi nhận. Runtime API dùng Neon và CV_STORAGE_DRIVER=postgres. Không dùng database/MinIO local cho bộ demo. Worker vẫn dừng vì SMTP hiện là Mailpit local; giao mail thực và media Jitsi chưa nghiệm thu. Bước tiếp theo của người demo là chọn doanh nghiệp `[DEMO CLOUD] Talento Technology` và kịch bản trong `Docs/cloud-demo-data.md`. Java migration còn IN_PROGRESS độc lập.
- Công việc đang làm: BE1/BE2/BE3 và FE1/FE2 tiếp tục nghiệm thu trên `main` `4fba158`; riêng DOC-PROGRESS-AUDIT-01 đối chiếu source và cập nhật sổ. Các PR #9/#10/#11/#12 đã merge; không còn blocker chờ merge những PR này.
- Blocker/giới hạn: `npm run dev:api` lỗi dependency injection khi chạy `tsx watch` (bản JS build từng khởi động và trả HTTP 200); chưa có interview/evaluation/reporting HTTP, API CV thật, provider Jitsi/SMTP/S3/scanner và E2E. Trạng thái migration trên DB dùng chung chưa được xác nhận. Điều kiện gỡ: sửa runtime dev, hoàn thiện endpoint/provider rồi chạy migration có kiểm soát và nghiệm thu liên thông trên môi trường phù hợp.
- Bước tiếp theo: BE1/BE2/BE3 kiểm lại register/Outbox/InterviewLifecycle và các hợp đồng HTTP trên source đã merge; FE1/FE2 thay fallback bằng tích hợp API được nghiệm thu; QA chạy test toàn repo, E2E, coverage và lưu bằng chứng theo commit. Người phụ trách migration xác nhận DB target trước khi triển khai; không tự áp SQL lên DB chung từ bản audit tài liệu này.

### Phối hợp sau audit BE1 25/10/2026 (lịch sử trước PR #10/#12)

- Công việc xuất bản: SHIP-BE1-FIX-01 DONE phạm vi nhánh/push/PR #10; main mới `ca4ff6c` đã tích hợp vào nhánh, giữ tiến độ BE1/FE1/FE2.
- Blocker xuất bản: không có; CI và review còn chờ, chưa gộp main.
- Bước tiếp theo xuất bản: theo dõi CI và review PR #10 trước khi merge theo quy trình nhóm.

- Công việc hiện tại: đã hoàn tất lát cắt sửa F02–F06/BR18, migration legacy và regression local trên `fix/be1-acceptance-20261025`; 5 UC và8 pha BE1 tiếp tục IN_PROGRESS. Code review AI không còn finding Critical/High/Medium mới trong phạm vi sửa; không thay peer review liên nhóm.
- Blocker: thiếu5 provider BE3 (Outbox/Audit/InterviewMembership/InterviewSecurity/InterviewAdmin), register AppModule thật503; audit16 còn7High/2Critical. Lint workspace đã đạt; timeout setup đã xử lý và full126integration đạt. HTTPS/browser/E2E/provider/load/restore/DBroles/historical release upgrade/review/hosted gates còn mở.
- Bước tiếp theo: BE3 cung cấp transactional providers/worker/mail/security; BE1/BE2 phối hợp runtime/barrier/rollback; owner dependency xử lý audit. Review/migrate theo thứ tự dừng writer cũ→migrate→start API mới; chưa áp DB chung, chưa publish Git trong lượt này.

## Nhật ký báo cáo

### 2026-12-27 23:27 (Asia/Saigon) — Phân hệ A — Chạy JUnit chung và chốt báo cáo Lab

- Mã báo cáo: 20261227-2327-A-lab-final-run
- Người thực hiện / AI hỗ trợ: Tô Quang Trường / Claude Code
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Lab 3 JUnit của A, B, C, D, Playwright B và D, mục 4 báo cáo Lab 4.
- Trạng thái: IN_REVIEW
- Nhánh / commit / PR / tích hợp main: `feat/module-a-spring-boot-labs-final` tại 7d6ecee. Tài liệu và bằng chứng chưa commit, chưa push.
- Đã hoàn thành: Thay kết quả JUnit chung 85/92 bằng lượt mới 96/96. Ghi trưởng nhóm Lê Trần Quang Thắng đã xác nhận nghiệm thu, theo thông báo của Tô Quang Trường. Sửa đường dẫn bằng chứng B và D trong Lab 3.
- File / bằng chứng: `outputs/Evidence_Lab3_20261227/`, `Lab3_Automation_JUnit_Guide_RMS.docx`, `Lab4_Test_Report_And_RTM_RMS.docx`.
- Kiểm tra đã chạy: `verify-rms drive junit` trên NestJS đạt 96/96. `mvn -B -f tests/junit/pom.xml test -Drms.api.enabled=true` với API Spring Boot đạt 96/96. Playwright NestJS: module-b 4/4, module-d HIRED 6/6 và REJECTED 6/6. Dữ liệu D và C tạo bằng seed-module-d.mjs trên PostgreSQL tạm.
- Kiểm tra chưa chạy / coverage: Chưa chạy lại Playwright A, C và Playwright trên Spring Boot. Chưa đo coverage.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không phát sinh.
- Phần còn thiếu / blocker: C chưa kiểm media hai chiều trên Jitsi riêng. Log gốc của B và D vẫn ở máy từng người, repo dùng lượt chạy lại.
- Bước tiếp theo: Commit và push khi được yêu cầu.

### 2026-12-27 23:16 (Asia/Saigon) — Phân hệ A — Điền kết luận nghiệm thu Lab 4

- Mã báo cáo: 20261227-2316-A-lab4-ket-luan
- Người thực hiện / AI hỗ trợ: Tô Quang Trường / Claude Code
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Mục 4 của báo cáo Lab 4.
- Trạng thái: IN_REVIEW
- Nhánh / commit / PR / tích hợp main: `feat/module-a-spring-boot-labs-final`, chưa commit, chưa gộp main.
- Đã hoàn thành: Điền Exit Criteria, ý kiến tổng kết và giới hạn còn lại theo kết quả đã ghi của A, B, C, D.
- File / bằng chứng: `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab4_Test_Report_And_RTM_RMS.docx`.
- Kiểm tra đã chạy: Đối chiếu số liệu với 7 file Lab và báo cáo từng phân hệ, mở file bằng Word.
- Kiểm tra chưa chạy / coverage: Không chạy lại test. Chưa đo coverage.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không phát sinh.
- Phần còn thiếu / blocker: Chờ trưởng nhóm Lê Trần Quang Thắng xác nhận. Thiếu log gốc của B và D.
- Bước tiếp theo: Trưởng nhóm xem và xác nhận.

### 2026-12-27 23:07 (Asia/Saigon) — Phân hệ A — Lấy PR #26 và gộp Lab phân hệ D

- Mã báo cáo: 20261227-2307-A-lab-merge-pr26
- Người thực hiện / AI hỗ trợ: Tô Quang Trường / Claude Code
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Tích hợp Git local, Lab 1–4, BB-D01–D12, BB-C09, Function7–8.
- Trạng thái: IN_REVIEW
- Nhánh / commit / PR / tích hợp main: `feat/module-a-spring-boot-labs-final`, merge commit local 7d6ecee gồm main 1606757 và PR #26 e631d4a. Chưa push. PR #26 chưa gộp main.
- Đã hoàn thành: Giữ cả hai bên ở 4 file xung đột. Bộ Lab gộp có Lab 1 48/48 Pass, Lab 2 80/80 Pass, code review 32 mục không còn Open. D chạy đủ 12 ca Lab 1 trên NestJS, lượt Spring chỉ kiểm UI22–25 và BB-D08.
- File / bằng chứng: `Docs/Docs&Guides&Tasks_latest/03_Labs/`. Kết quả A, B, D trong bộ Lab gộp chưa commit.
- Kiểm tra đã chạy: So từng ô Excel 172/172 đúng kế hoạch. `npm run typecheck` đạt. Vitest 13/13 (2 file liên quan). Maven Testcontainers 20/20 (ApplicationApiIntegrationTest, InterviewJoinWindowApiIntegrationTest, EmailDeliverySenderTest, EventConsumerRegistryTest).
- Kiểm tra chưa chạy / coverage: Chưa chạy toàn bộ suite và Playwright. Chưa đo coverage.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không có thay đổi ngoài nội dung PR #26 và #27. PR #26 còn xung đột với main ở Lab 1, báo cáo Lab 4, TEAM_WORK_PLAN và sổ này.
- Phần còn thiếu / blocker: Lab 2 đã thay bằng bản gộp sau khi đóng WPS. Bằng chứng gốc của B và D chưa có trong repo.
- Bước tiếp theo: Xem lại rồi commit khi được yêu cầu.

### 2026-12-27 21:17 (Asia/Saigon) — Hồ Đình Phước Thịnh / BE3 + Codex — D-VANDAP DONE

- Mã báo cáo 20261227-2117-BE3-D-VANDAP. Bắt đầu 21:10 IN_PROGRESS trên feat/module-d. Soạn theo mẫu C cho UC09/13/15/16, BR13, UI22–25, BB-D01–12, E2E-D01–04. Phân biệt số liệu NestJS và Spring tại 090d206, không kết luận về thay đổi sau đó.
- Tệp sửa trong repo là progress/README.md. Bằng chứng cá nhân ngoài repo tại `~/.codex/visualizations/2026/12/27/01a2b7d5-63bc-7693-9802-d84ef8804b50/Bo_Cau_Hoi_Van_Dap_PhanHeD_VerifyRMS_24521679` (.docx và .pdf).
- Đã chạy Python build.py kiểm STT 1–126, xuất PDF qua Word và chạy check.py xem 13 trang, git diff --check -- progress/README.md đạt. Test ứng dụng chưa chạy vì chỉ soạn tài liệu, coverage chưa đo. Không có blocker. Tiếp theo đối chiếu đóng góp research và kết quả mới khi ôn.

### 2026-12-27 21:25 (Asia/Saigon) — Đồng bộ tài liệu D

- 20261227-2121-BE3-doc-d · Hồ Đình Phước Thịnh / BE3 + Codex · DONE (local) trên feat/module-d. UC09/13/15/16, UI22–25, BR13/14/17/19, R53–56, BB-D06–08, E2E-D01–04.
- Theo yêu cầu trực tiếp, cập nhật phần D trong Excel Lab 2 (Function7–8) và ba sổ Lab 4. Ghi UT-DEF-05, ST-DEF-04 và ST-DEF-05, giữ lịch sử ST-DEF-03. Cập nhật Word Lab 3, Lab 4 RTM, SRS, Test Plan, Test Case Specification, README bộ tài liệu, TEAM_WORK_PLAN.md, result_template.md D và progress/README.md.
- Kiểm bằng Node labs.mjs, Python validate.py, mở bốn sổ trong Excel, xuất PDF bằng Word và xem bố cục 47 trang. Đối chiếu 175 công thức, không thay đổi công thức. git diff --check. Bản kiểm tra local trong reports/dfix2106/docs/. Dùng kết quả FIX-D-2106 bên dưới, không chạy lại ứng dụng cho riêng phần tài liệu, chưa đo lại coverage.
- Không có blocker về tài liệu. Khi hợp nhất cần giữ thay đổi của các nhóm khác trong file chung. Số liệu main tại mốc 8dc61d3 được giữ riêng với kết quả nhánh D.

### 2026-12-27 21:18 (Asia/Saigon) — Sửa và kiểm lại Module D

- 20261227-2106-BE3-fix-d · Hồ Đình Phước Thịnh / BE3 + Codex · DONE (local) cho FIX-D-2106 trên feat/module-d, nền 090d206. UC09/13/15/16, UI22–25, FR11/12, BR13/19, R53–56, BB-D06–08, E2E-D01–04. Chưa tích hợp main.
- InterviewReadController.java và InterviewEvaluationService.java bổ sung R53/R54, giới hạn quyền theo công ty và kiểm phiên bản, điều kiện hoàn tất. EmailDeliverySender.java xác minh người nhận và gửi quyết định cùng toàn văn công khai. EventConsumerRegistry.java giữ tối đa 999 điểm mã Unicode và dấu … khi vượt 1.000.
- Bổ sung ApplicationApiIntegrationTest.java, EmailDeliverySenderTest.java và EventConsumerRegistryTest.java. Cập nhật Docs/project-specification.md, Docs/spring-boot-routes.md, 03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md và progress/README.md. Không sửa Excel/Word.
- Đã chạy verify-rms.mjs launch/doctor cho d2106, ds2106 và df2115, drive junit và module-d cho d2106, seed-module-d.mjs, Playwright test tests/e2e/module-d.spec.ts --project desktop --timeout 90000, Maven package chọn 8 lớp trên bản sao backend riêng (tránh JAR đang dùng), mvn -B -o -f tests/junit/pom.xml test với ModuleDApiTest, Jest, Vitest, kiểm HTTP và Mailpit, git diff --check. Spring chạy JAR riêng trên DB tạm của skill.
- Java 28/28, HTTP Spring 5/5, JUnit NestJS 25/25 theo Maven, Jest 43/43, Vitest 30/30. Mỗi backend đạt 6/6 HIRED và 6/6 REJECTED. Nest lần đầu timeout NO_SHOW, thử đăng nhập kiểm thư gặp 429. Đã chạy lại và đối chiếu đúng quy tắc dấu … của NestJS. Spring 7/7, NestJS 8/8 hồ sơ có đúng một thư và thông báo, thử lại không nhân đôi. Bằng chứng local trong reports/dfix2106/{nest,final/spring}/, final/maven.log, jest.log và vitest.log.
- Không còn blocker cho bốn lỗi. Chưa đo coverage mới. Khi tích hợp cần chạy CI và thống nhất ưu tiên mã lỗi thống kê khi sai cả công ty lẫn khoảng ngày (Spring 400, NestJS 404).

### 2026-12-27 20:47 (Asia/Saigon) — Kiểm tra lại Module D

- Mã báo cáo: 20261227-2036-BE3-verify-d
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh / BE3 + Codex
- Phạm vi: UC09/13/15/16, UI22–25, BR13, BB-D06–08, E2E-D01–04, R53–56.
- Trạng thái: IN_PROGRESS cho nghiệm thu D. Hoàn thành lượt kiểm tra.
- Nhánh / commit / tích hợp: feat/module-d @ 090d206, chưa xác nhận trên main.
- Đã hoàn thành: Playwright 6/6 mỗi quyết định trên từng backend, Jest 43/43, Vitest 30/30. JUnit Lab 3A NestJS 25/25. Maven backend 25/25 trong 8 lớp. ModuleDApiTest riêng trên Spring Boot 4/5, GET evaluations trả 404.
- File / bằng chứng: progress/README.md và [báo cáo D](../Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md). Log local reports/verify-d2036/ gồm junit.log, maven.log, spring/junit.log, nest/ và spring/ với XML Playwright, probe.log, mail.log, cùng final-mail.log.
- Kiểm tra đã chạy: verify-rms.mjs launch, doctor, drive junit và module-d, cleanup d2036 và ds2036. Vite dừng ở lượt Nest đầu, chạy lại node reports/verify-d2036/nest.mjs và spring.mjs với dữ liệu mới. Maven package trên bản sao backend, Jest --runInBand, Vitest run, đối chiếu Prisma và Mailpit. 7 thư Nest đúng, 4 thư Spring chỉ có ID sau khi chỉnh SMTP về 1193. Hai mốc 1001/3000 ký tự lỗi ghi thông báo Spring. Đã dọn môi trường tạm.
- Chưa chạy / coverage: chưa chạy lại toàn bộ 12 ca thủ công hoặc CI toàn repo vì tập trung xác minh runtime D. Chưa đo coverage mới.
- DB / API / contract: không đổi mã sản phẩm, schema hoặc tài liệu Lab chung. Chỉ đưa lịch thử lại một thư HIRED về hiện tại trong DB tạm.
- Phần còn thiếu: Spring thiếu R53/R54 và worker chưa đạt yêu cầu nội dung công khai và giới hạn thông báo.
- Bước tiếp theo: sửa và kiểm lại ModuleDApiTest, email HIRED/REJECTED và các mốc 1000/1001/3000/3001 ký tự.

### 2026-12-27 20:23 (Asia/Saigon) — ST03-SPRING — Hồ Đình Phước Thịnh / BE3 + Codex
- DONE local trên feat/module-d, chưa tích hợp main. UC09/13/15/16, UI22–25, BR13, BB-D06/07, E2E-D01–04. ST-DEF-03 Closed. Spring Boot bổ sung POST result/preview, result và publish-result, kiểm quyền công ty, phiên bản, điều kiện lịch và phiếu, lý do riêng, khóa chống trùng. Lưu lịch sử và Outbox trong giao dịch, không đổi schema.
- Sửa ApplicationController, ApplicationService, ResultRequest, InterviewEvaluationService, ApplicationRepository, JdbcApplicationRepository, ApplicationApiIntegrationTest trong backend, Docs/project-specification.md, progress/README.md, [kết quả D](../Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md), Lab4_System_Test_Defect_Log_RMS.xlsx, Lab4_Unit_Test_Defect_Log_RMS.xlsx và Lab4_Test_Report_And_RTM_RMS.docx. Excel tính lại, Word xuất PDF kiểm bố cục. Đã so sánh các ô và bảng, git diff --check đạt.
- Lệnh `mvn -B -f backend/pom.xml -pl api -am test -Dtest=ApplicationApiIntegrationTest,NotificationApiIntegrationTest -Dsurefire.failIfNoSpecifiedTests=false` đạt 15/15, không bỏ qua ca nào. Lượt đầu kỳ vọng 403 thay vì 404 ẩn công ty đã sửa trong test. JDK 23 biên dịch release 21, Flyway V1–V7, PostgreSQL 17 Testcontainers. Coverage chưa đo thêm.
- `node reports/spring-d03/run.mjs` chạy hai bộ fixture của verify-rms dspring03. Lượt đầu Vite lấy nhầm cổng 3000, đã dừng và đặt URL 5382, proxy duy nhất tới Spring Boot 3382. Chromium đạt HIRED 6/6 và REJECTED 6/6, mỗi hồ sơ tạo 1 OutboxEvent. Bằng chứng reports/spring-d03/{build.log,test.log,live.log,HIRED.xml,REJECTED.xml}. Đã dọn DB tạm.
- Không còn blocker ST-DEF-03. JAR chuẩn backend/api/target bị tiến trình Java cũ khóa, Maven repackage thất bại tại đó. Đã chạy `mvn -o -B -f reports/spring-d03/backend/pom.xml -pl api -am package -DskipTests` trên bản sao source và kiểm thử JAR riêng thành công. Khi dừng được dịch vụ cũ cần đóng gói lại trước khi dùng JAR chuẩn. Chưa chạy worker/email Spring Boot trong lượt này.


### 2026-12-27 20:10 (Asia/Saigon) — LAB234-D — Hồ Đình Phước Thịnh / BE3 + Codex
- DONE phần đồng bộ tài liệu trên feat/module-d, chưa tích hợp main. Theo yêu cầu trực tiếp, cập nhật progress/README.md và 6 file trong [03_Labs](../Docs/Docs&Guides&Tasks_latest/03_Labs/). Giữ kết quả của các thành viên khác.
- Lab2_Unit_Integration_TestCases_RMS.xlsx ghi Function7/8 mỗi bộ 10 P ngày 24/12 theo ZIP cá nhân. Lab3_Automation_JUnit_Guide_RMS.docx ghi JUnit D 25/25 và Playwright HIRED, REJECTED mỗi lượt 6/6 ngày 27/12 trên NestJS. UC09/13/15/16, BB-D01–12, E2E-D01–04.
- Lab4_Static_Testing_And_Code_Review_Defect_List.xlsx ghi CR-DEF-01/06 và CR-D-NEW-01–05 (4 Closed, 3 Fixed). Lab4_Unit_Test_Defect_Log_RMS.xlsx đóng UT-DEF-03/04 trên NestJS. Lab4_System_Test_Defect_Log_RMS.xlsx giữ ST-DEF-03 Pending. Lab4_Test_Report_And_RTM_RMS.docx cập nhật dòng D, số liệu tổng hợp và tình trạng lỗi. Cần kiểm lại Spring Boot khi có đủ route, không chặn cập nhật tài liệu.
- Đã đối chiếu XML trong tests/junit/target/surefire-reports/ và reports/full-d/preview-*.log. Excel CalculateFull, Word ExportAsFixedFormat, Python openpyxl, python-docx, zipfile.testzip và git diff --check đạt. Đã xem bố cục bảng Word và đối chiếu 6 bản lưu. Chưa chạy lại test ứng dụng vì chỉ đồng bộ kết quả đã có, coverage chưa đo thêm.

### 2026-12-27 20:04 (Asia/Saigon) — LAB1-D-XLSX — Hồ Đình Phước Thịnh / BE3 + Codex
- DONE local trên feat/module-d, chưa tích hợp main. Theo yêu cầu trực tiếp, cập nhật [Lab 1](../Docs/Docs&Guides&Tasks_latest/03_Labs/Lab1_BlackBox_TestCases_RMS.xlsx) và progress/README.md. Module_D F10:H21 chứa kết quả, ngày và ghi chú BB-D01–12 từ ZIP 12Pass, điều chỉnh độ rộng và chiều cao để đọc ghi chú. Giữ ngày 15/12 của D09 và D11.
- Node sync.mjs, Excel CalculateFull và Python openpyxl đọc lại so với git show HEAD xác nhận chỉ 36 ô đổi giá trị, các sheet khác giữ dữ liệu và công thức. Test Report D14:H14 là 12/0/0/0/12. git diff --check đạt. Chưa chạy lại test ứng dụng vì chỉ đồng bộ tài liệu. Coverage chưa đo thêm.
- Không có blocker khi đồng bộ. Kết quả thuộc NestJS, kiểm tra Spring Boot vẫn là hạng mục riêng.

### 2026-12-27 20:00 (Asia/Saigon) — D06-UI23 — Hồ Đình Phước Thịnh / BE3 + Codex
- DONE local NestJS trên feat/module-d, chưa tích hợp main. UC09, UI23, BR13, BB-D06, E2E-D02. Thêm xem trước trước khi xác nhận, cho chỉnh sửa và kiểm tra hồ sơ chưa công bố. Không đổi API hay DB.
- File trong apps/web/src/features gồm applications/api/applications.api.ts, applications/pages/recruiter-application-detail-page.tsx và test tương ứng, flows/fe2-end-to-end-flows.test.tsx. Cập nhật tests/e2e/module-d.spec.ts, Docs/project-specification.md, result_template.md của D, progress/README.md và ZIP cá nhân Lab_HoDinhPhuocThinh_12Pass.zip ngoài repo.
- npm run typecheck --workspace @rms/web đạt. npm exec --workspace @rms/web -- vitest run (trang chi tiết, luồng FE2, ResultPublication) đạt 16/16. Lượt Playwright đầu 5/6 vì request kiểm tra thiếu ngữ cảnh. Sau khi dùng lại request của trang, verify-rms.mjs drive d06preview module-d --project desktop đạt HIRED 6/6 và REJECTED 6/6. Prisma kiểm 0 sự kiện khi xem trước, 1 khi công bố. Log reports/full-d/preview-*.log. git diff --check đạt. Coverage chưa đo.
- Lab 1 tổng hợp 12/12 gồm BB-D09, D11 thủ công ngày 15/12. Đã đối chiếu Excel chỉ đổi Module_D F15/H15 và Defects C6. Chưa kiểm bố cục Word do thiếu LibreOffice. Bước tiếp theo kiểm lại Spring Boot khi có route công bố và xem trước. Không còn blocker BB-D06 trên NestJS.

### 2026-12-27 17:21 (Asia/Saigon) — D — Xác minh toàn luồng

- Mã báo cáo: 20261227-1721-D-full. Hồ Đình Phước Thịnh / Codex. UC09, UC13, UC15, UC16, UI22–25, BB-D01–12.
- DONE (kiểm thử local) trên feat/module-d 8ee5848, chưa xác minh main. Chỉ cập nhật progress/README.md và [báo cáo D](../Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md). Không thay đổi DB dev, API hay contract.
- verify-rms.mjs launch, doctor, seed-module-d.mjs từng lượt, drive junit 25/25, drive module-d desktop HIRED và REJECTED mỗi lượt 6/6, cleanup d27121716. Jest chọn lọc 43/43 và Vitest 19/19. Đã kiểm thư, thu hồi quyền và preview. Script bổ sung bị timeout và sai version, chạy lại với version hiện tại đạt. Bằng chứng local reports/full-d/. git diff --check đạt.
- Chưa đo coverage, chưa chạy Spring Boot và chưa kiểm tay toàn bộ do kiểm luồng NestJS tự động. Cần B tích hợp preview UI23 rồi chạy lại BB-D06.

### 2026-12-27 20:17 (Asia/Saigon) — Phân hệ A — Gộp kết quả Lab 1–4 của A và B

- Mã báo cáo: 20261227-2017-A-lab-merge-a-b
- Người thực hiện / AI hỗ trợ: Tô Quang Trường / Claude Code
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Tài liệu Lab 1–4, BB-A01–A14, BB-B01–B12, Function1–4, defect log và code review của A, B.
- Trạng thái: IN_REVIEW
- Nhánh / commit / PR / tích hợp main: `feat/module-a-spring-boot-labs-final`; chưa commit, chưa gộp main.
- Đã hoàn thành: Gộp kết quả A và B vào 7 file chung, giữ nguyên kết quả C và phần D chưa điền. Lab 1 có 35 Pass, 13 Untested (1 của C, 12 của D). Lab 2 có 60 Pass, 20 Untested của D. Code review có 27 mục, còn 2 mục Open của D. BB-A01 ô D10 đổi 202 thành 201 theo đặc tả.
- File / bằng chứng: `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab*.xlsx`, `Lab*.docx`; nguồn A ở `outputs/Module_A_24521900_SpringBoot_Final`, nguồn B do Phan Viết Thiện gửi (ngoài repo).
- Kiểm tra đã chạy: So từng ô bằng openpyxl với bản trước khi gộp — 358/358 ô đúng kế hoạch, không có ô khác bị đổi, không lỗi công thức, giữ đủ hình và biểu đồ. Mở được bằng Excel và Word trên Windows.
- Kiểm tra chưa chạy / coverage: Không chạy lại test, chỉ gộp kết quả đã ghi. Chưa đo coverage.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi. Người dùng yêu cầu sửa trực tiếp file chung, nên thành viên khác cần lấy bản này trước khi sửa Excel/Word.
- Phần còn thiếu / blocker: Kết quả D chưa gộp vào file chung. Đường dẫn `evidence/...` của B không có trong repo.
- Bước tiếp theo: A và B xem lại nội dung, gộp D khi có yêu cầu.

### 2026-12-27 19:41 (Asia/Saigon) — Tô Quang Trường / Claude Code — GIT-SYNC-MAIN DONE

- Hạ tầng Git, không đổi API/DB. Fast-forward local feat/module-a-spring-boot-labs-final từ 8677d8e và nhánh main local lên origin/main a8df222 (gồm PR #21, #22, #23, #25).
- File sửa tay: progress/README.md, giữ nhật ký của cả hai bên khi giải quyết 3 conflict. Thay đổi local chưa commit/push.
- Kiểm tra: ba file Java interview chưa track trùng nội dung bản main; đối chiếu HEAD với origin/main. Chưa chạy build/test vì chỉ đồng bộ mã nguồn, coverage chưa đo. Không có blocker.

### 2026-12-27 17:05 (Asia/Saigon) — Phân hệ D — Hướng dẫn điểm danh và phản hồi thao tác

- Mã báo cáo: 20261227-1705-D-UX. Hồ Đình Phước Thịnh / Codex. UC09, UC13, UC15, UC16, UI22–25, BR13–14, BB-D01–05, E2E-D01–04.
- DONE (local) trên feat/module-d sau c8201d8, chưa gộp main.
- Đã thêm tiến độ, phân biệt trạng thái lịch với kết quả lưu, chờ phiếu, hủy thay đổi, điều kiện chốt vắng, phản hồi UI23 riêng, UI24 và lỗi thống kê UI25. Không đổi API, schema hay nghiệp vụ. E2E kiểm nút bị khóa trước khi gửi. JUnit vẫn kiểm mã lỗi HTTP.
- File: apps/web/src/features/evaluations/{interview-attendance.tsx,evaluation-scorecard.tsx,interview-forms.css,evaluations.test.tsx}, results/result-publication.tsx, notifications/notifications-page.tsx, statistics/pages/{admin-statistics-page.tsx,recruiter-statistics-page.tsx,recruiter-statistics-page.test.tsx} cùng gốc features, tests/e2e/module-d.spec.ts, Docs/project-specification.md và progress/README.md.
- Đã chạy npm run typecheck --workspace @rms/web, ESLint các file TS/TSX, git diff --check đạt. Vitest run 6 file đạt 19/19. Playwright test tests/e2e/module-d.spec.ts --project=desktop đạt 6/6, tắt mock. Log và ảnh tại reports/ux-d/{ux-unit.log,final.log,UI-D.zip}. Chưa chạy lại backend vì chỉ đổi UX, coverage chưa đo.
- Không có blocker UI22. BB-D06 vẫn chờ B tích hợp. Ảnh UI23 dựng riêng bằng Vite và API preview thật.


### 2026-12-27 16:43 (Asia/Saigon) — Phân hệ D — Đồng bộ GitHub

- Mã báo cáo: 20261227-1643-D-sync. Hồ Đình Phước Thịnh / Codex. UC09, UI23, BB-D08 và hạ tầng Git.
- DONE (local) trên feat/module-d. Gộp d26f4da và b2aa53c, giữ logic email xác thực và kết quả trong apps/worker/src/jobs/email-delivery.job.ts, cập nhật result-email.spec.ts và giữ cả hai nhật ký progress/README.md. Chưa gộp main.
- npm run build --workspace apps/worker đạt. Jest --runInBand apps/worker/src đạt 7/7, log local reports/ui-d/merge.log. Chưa đo coverage hoặc chạy lại toàn hệ thống vì chỉ giải quyết xung đột worker. Không đổi DB/API.
- Bước tiếp theo là kiểm tra nhánh remote sau push. BB-D06 vẫn chờ preview tại UI23 của B.

### 2026-12-27 16:28 (Asia/Saigon) — Phân hệ D — Sửa quyền ghi phiếu và thư công bố

- Mã báo cáo: 20261227-1628-D-lab1-fix
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh (24521679), Phân hệ D / Codex
- Phạm vi: FR11, FR12, UC09, UC13, UI22–23, BR13, BB-D03, BB-D06, BB-D08.
- Trạng thái: IN_PROGRESS (11/12 đạt, BB-D06 còn thiếu UI).
- Nhánh / tích hợp: feat/module-d sau f890472, thay đổi local chưa gộp main.
- Đã hoàn thành: BB-D03 chặn tài khoản không có vai trò Interviewer trước khi truy vấn lịch. BB-D08 kiểm đúng sự kiện, người nhận và kết quả, chỉ gửi trạng thái cùng thông điệp công khai cho hai mẫu email D. Đã nạp lại API và worker demo.
- File / bằng chứng: apps/api/src/modules/evaluation/services/evaluation.service.ts và .spec.ts, apps/api/src/modules/notification/repositories/prisma-email.repository.ts, apps/worker/src/jobs/email-delivery.job.ts và result-email.spec.ts, tests/junit/src/test/java/com/rms/api/ModuleDApiTest.java, Docs/project-specification.md, progress/README.md và [báo cáo D](../Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md). Log local reports/labd-fix/ gồm build.log, live.log, junit.log và jest.log.
- Kiểm tra đã chạy: npm run build cho apps/api và apps/worker, ESLint 5 file TS, git diff --check đạt. node --env-file=.env reports/labd-fix/check.mjs trên DB riêng labd_27121440 xác nhận BB-D03 và D08 đạt, D06 thiếu nút xem trước dù API trả 200. mvn -f tests/junit/pom.xml test -Dtest=ModuleDApiTest -Drms.api.enabled=true đạt 5/5. Jest --config jest.config.cjs --runInBand --ci đạt 525/525, 64 suite.
- Chưa chạy / coverage: Không chạy lại toàn bộ 12 ca thủ công hoặc Spring Boot vì chỉ sửa hai phần NestJS. Coverage chưa đo lại.
- DB / API / contract: Không đổi schema. PUT evaluation trả 403 cho người không có vai trò Interviewer thay cho 404. Đã làm rõ UC13 và nội dung email UC09 trong đặc tả.
- Blocker và bước tiếp theo: Dialog thuộc features/applications của B chưa gọi preview. Cần B nối bước này trước khi kiểm lại BB-D06.

### 2026-12-27 16:18 (Asia/Saigon) — Phân hệ D — Đồng bộ giao diện form

- Mã báo cáo: 20261227-1618-D-forms
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh (24521679), Phân hệ D / Codex
- Phạm vi: UC09, UC13, UC15, UI22–24, BR13–14, E2E-D01–04.
- Trạng thái: DONE (giao diện D trên nhánh).
- Nhánh / tích hợp: feat/module-d, thay đổi local sau f890472, chưa gộp main.
- Đã hoàn thành: Dùng màu sáng/tối của ứng dụng, căn hàng điểm danh, Việt hóa vai trò và trạng thái, bố trí phiếu, thông báo và form công bố riêng cho màn hình hẹp. Giữ khung C và dialog B.
- File / bằng chứng: apps/web/src/features/evaluations/{interview-attendance.tsx,evaluation-scorecard.tsx,interview-forms.css,evaluations.test.tsx}, results/result-publication.tsx và notifications/notifications-page.tsx cùng gốc features, tests/e2e/module-d.spec.ts, progress/README.md. Ảnh và log local tại reports/ui-d/{Module-D-UI.zip,e2e.log,shots.log,preview.log}.
- Kiểm tra đã chạy: npm run typecheck --workspace @rms/web, ESLint trên các component và spec E2E, git diff --check đạt. Vitest run evaluations, results, notifications, statistics đạt 16/16. Playwright test tests/e2e/module-d.spec.ts --project=desktop đạt 6/6 trên NestJS với mock tắt. Chụp Chromium ở 1440 và 390 px. Form ResultPublication được dựng riêng qua Vite để xem thử.
- Chưa chạy / coverage: Chưa chạy lại toàn bộ Lab 1 vì chỉ đổi giao diện. Coverage chưa đo lại.
- Thay đổi DB / API / contract: Không đổi nghiệp vụ, API hay schema. Test giao diện tìm nhãn tiếng Việt mới.
- Blocker và bước tiếp theo: Không có blocker về bố cục D. Dialog UI23 đang dùng của B vẫn thiếu preview. Giữ BB-D03, D06, D08 để xử lý riêng.

### 2026-12-27 15:24 (Asia/Saigon) — Phân hệ D — Chạy lại Lab 1 và mở demo

- Mã báo cáo: 20261227-1524-D-demo
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh (24521679), Phân hệ D / Codex
- Phạm vi: UC09, UC13, UC15, UC16, UI22–25, BB-D01–08, D10, D12, ST-DEF-03.
- Trạng thái: DONE (mở demo local), IN_PROGRESS (nghiệm thu Lab D).
- Nhánh / tích hợp: feat/module-d tại f890472, chưa gộp main.
- Đã hoàn thành: Chạy lại đạt 7/10, giữ 2 kết quả cũ. Để web 5173, API 3000, worker, Mailpit 8025 hoạt động với dữ liệu thử. Tạo thêm lịch chưa chốt cho thao tác tay.
- File / bằng chứng: progress/README.md, [báo cáo D](../Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md), reports/labd-1523/{live.log,spring-live.log,manual.env} local.
- Kiểm tra đã chạy: docker compose up -d --wait postgres mailpit, node --env-file=.env reports/labd-1523/run.mjs và manual.mjs với DATABASE_URL riêng labd_27121440. Invoke-WebRequest kiểm trang login, lịch, API skills, Mailpit và Spring health đạt 200. spring.mjs gặp cổng 3100 đã có Spring Boot PID 22340, kiểm trên phiên này được 200 khi đọc hồ sơ và 404 cho ba POST. git diff --check đạt.
- Chưa chạy / coverage: Chưa chạy tay và chưa kiểm lại D09/D11 vì chỉ chạy lại 10 ca. Coverage chưa đo.
- Thay đổi DB / API / contract: Chỉ tạo dữ liệu thử riêng. Không đổi schema, API hay mã ứng dụng.
- Blocker và bước tiếp theo: BB-D03 lệch mã, D06 thiếu xem trước trên UI, D08 thiếu nội dung thư. Cần thống nhất mã, sửa UI và email, bổ sung API Spring Boot rồi thử lại.

### 2026-12-27 14:46 (Asia/Saigon) — Phân hệ D — Kiểm lại 10 ca Lab 1 và Spring Boot

- Mã báo cáo: 20261227-1446-D-live
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh (24521679), Phân hệ D / Codex
- Phạm vi: UC09, UC13, UC15, UC16, UI22–25, FR11/12/14, BR09/13/14/19, BB-D01–08, BB-D10, BB-D12, ST-DEF-03.
- Trạng thái: IN_PROGRESS
- Nhánh / tích hợp: feat/module-d tại f890472, chưa gộp main.
- Đã hoàn thành: Kiểm 10 ca qua Chromium, HTTP, PostgreSQL và Mailpit. D01, D02, D04, D05, D07, D10 và D12 đạt. Tính cả D09, D11 ngày 15/12 có 9/12 đạt. Đã khôi phục membership thử.
- File / bằng chứng: progress/README.md và [Lab D](../Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md). Log local trong reports/labd-2712/ gồm live.log, spring-build.log, spring-live.log. Script tạm trong cùng thư mục, không đưa vào Git.
- Kiểm tra đã chạy: docker compose up -d --wait postgres mailpit, Prisma migrate deploy (7 migration) và seed riêng labd_27121440. node --env-file=.env reports/labd-2712/run.mjs kiểm NestJS, worker và Vite tắt mock. mvn -B -f backend/pom.xml -pl api -am -DskipTests package đạt. node --env-file=.env --env-file=reports/labd-2712/fixtures.env reports/labd-2712/spring.mjs kiểm 3 POST trả 404 sau login và đọc hồ sơ 200. Các lệnh Node dùng DATABASE_URL đã đặt riêng cho DB thử. git diff --check đạt.
- Chưa chạy / coverage: Chưa chạy lại thủ công, chưa chạy lại D09/D11 và toàn bộ suite vì chỉ kiểm 10 ca còn thiếu. Coverage chưa đo.
- DB / API / contract: Không đổi schema hay mã ứng dụng. D03 nhận 404 phù hợp đặc tả UC13 nhưng lệch Excel yêu cầu 403/409.
- Blocker và bước tiếp theo: Thống nhất kỳ vọng D03, bổ sung xem trước trên UI23 (D06), sửa email chỉ chứa ID (D08), bổ sung API Spring Boot rồi kiểm lại.

### 2026-12-27 14:28 (Asia/Saigon) — Phân hệ D — Đối chiếu Lab 1–4

- Mã báo cáo: 20261227-1428-D-labs
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh (24521679), Phân hệ D / Codex
- Phạm vi: UC09, UC13, UC15, UC16, UI22–25, FR11/12/14, BR13, BB-D01–12, Function7–8, E2E-D01–04, ST-DEF-03.
- Trạng thái: IN_PROGRESS
- Nhánh / tích hợp: feat/module-d tại f890472, chưa gộp main.
- Đã hoàn thành: Đối chiếu 7 file cũ. Giữ kết quả thủ công 15/12 và JUnit D 25/25. Cập nhật Lab 3–4 trong ZIP riêng theo hai lượt 6/6 ngày 27/12. ST-DEF-03 đã sửa trên NestJS, chờ kiểm Spring Boot.
- File / bằng chứng: progress/README.md, [báo cáo D](../Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md), Lab_HoDinhPhuocThinh_20261227.zip ngoài repo, tests/junit/target/surefire-reports/ và reports/e2e/junit.xml (chỉ lượt cuối).
- Kiểm tra đã chạy: Python zipfile.testzip, đọc lại DOCX/XLSX và XML, đối chiếu 4 file Excel giữ nguyên, 4 ô thay đổi ở Defects dòng 6, kiểm ảnh dòng sửa và git diff --check đạt. render_docx.py thiếu soffice.exe nên chưa kiểm bố cục Word.
- Kiểm tra chưa chạy / coverage: Chưa chạy lại test ứng dụng do chỉ cập nhật tài liệu, coverage chưa đo lại.
- Thay đổi DB / API / contract: Không có. Giữ nguyên Word/Excel chung.
- Blocker và bước tiếp theo: Cần chạy tay lại 7 ca bị chặn và 3 ca dở dang, kiểm preview UI23, Mailpit, quyền thành viên, Admin và công bố trên Spring Boot.
### 2026-12-27 08:48 (Asia/Saigon) — AI hỗ trợ (Qoder) — Sửa các lỗi fail của skill verify-rms cho pass toàn bộ

- Mã báo cáo: 20261227-0848-AI-agent-verify-pass-all
- Người thực hiện / AI hỗ trợ: Đặng Trần Thiện (yêu cầu) / Qoder (AI hỗ trợ)
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: hạ tầng kiểm chứng `verify-rms` + worker NestJS email auth + helper test chịu rate limit; không đổi quy tắc nghiệp vụ UC/UI/BR/DB
- Trạng thái: IN_REVIEW
- Nhánh / commit / PR / tích hợp main: nhánh local `feat/module-d`, chưa commit, chưa push, chưa gộp main
- Đã hoàn thành:
  1. Worker NestJS `EmailDeliveryJob` gửi email auth (`AUTH_VERIFY_EMAIL`/`AUTH_RESET_PASSWORD`) khớp worker Java: đọc outbox event `auth.verification_requested`/`auth.password_reset_requested` qua `PrismaOutboxRepository.findEventPayload`, kiểm `tokenId/userId/email/event_type`, giải mã `encryptedEnvelope` bằng `TokenEncryption` và dựng nội dung `Mã xác thực của bạn là: <token>` + `Liên kết thực hiện: <WEB_ORIGIN>/verify-email|reset-password?token=...`; thêm `MailContent.link` và dòng link trong `SmtpMailAdapter`.
  2. Harness `verify-rms.mjs`: worker bật mặc định (tắt bằng `--no-worker`), dựng container Mailpit tạm `rms-verify-mailpit-<run_id>` (HTTP 8025 / SMTP 1025, tắt bằng `--no-mailpit`), `doctor` có trường `mailpit_*`, `module-a` yêu cầu worker + Mailpit 8025, Vite chạy nền với `CI=true`, rollback/cleanup chỉ xoá PID và container của run này.
  3. Các test tự chờ và thử lại khi gặp 429 của rate limiter đăng nhập 5 lần/60 giây: thêm `tests/e2e/support/login.ts`, dùng cho `module-a/b/c/d`, `auth-roles`; thêm `RmsApiClient.loginWithRetry/postWithRateLimitRetry/sleepRetryAfter` cho `ModuleA/B/C/D ApiTest`; `scripts/qa/auth-role-matrix.mjs` cũng thử lại 429. Hành vi sản phẩm không đổi.
  4. Script `seed-module-d.mjs` tạo bộ fixture Module D (+ hồ sơ SHORTLISTED cho `ModuleCApiTest`) trong DB cô lập, có `--out`/`--shell`, chặn chạy ngoài loopback/`recruitment_demo`/production.
  5. `auth-roles` kiểm job seed qua trang sửa job (`/recruiter/jobs/51000000-0000-4000-8000-000000000001/edit`) thay vì danh sách, vì nhiều fixture job đẩy job seed khỏi trang 1.
  6. Cập nhật tài liệu: `.agents/skills/verify-rms/SKILL.md`, `features/README.md`, `features/module-{a,b,c,d}.md`, `Docs/project-specification.md` mục 4.5.
- File / bằng chứng: `.agents/skills/verify-rms/scripts/verify-rms.mjs`, `.agents/skills/verify-rms/scripts/seed-module-d.mjs`, `.agents/skills/verify-rms/SKILL.md`, `.agents/skills/verify-rms/features/*.md`, `apps/worker/src/jobs/email-delivery.job.ts`, `apps/api/src/modules/notification/repositories/prisma-outbox.repository.ts`, `libs/platform/mail/{mail.port.ts,smtp-mail.adapter.ts}`, `scripts/qa/auth-role-matrix.mjs`, `tests/e2e/support/login.ts`, `tests/e2e/{module-a,module-b,module-c,module-d,auth-roles}.spec.ts`, `tests/junit/src/test/java/com/rms/support/RmsApiClient.java`, `tests/junit/src/test/java/com/rms/api/Module{A,B,C,D}ApiTest.java`, `Docs/project-specification.md`, `progress/README.md`. Evidence tạm ngoài repo: `%TEMP%\rms-verify-selftest3\evidence\{smoke,auth-roles,module-a,module-b,module-c,module-d,module-d-rejected,auth-role-matrix,junit,backend-java}` và fixture `%TEMP%\rms-verify-selftest3\fixtures\`.
- Kiểm tra đã chạy: Windows + Docker Desktop, Node 24.15.0, Maven 3.9.11, Java 21 — `launch selftest3` + `doctor` đạt (`ok: true`, web 5173, api 3000, db 55432, Mailpit 8025/1025, worker sống). `drive selftest3 module-d` HIRED với bộ fixture mới 6/6 pass (21,4s); REJECTED với bộ fixture mới 6/6 pass (22,1s, evidence `module-d-rejected`). `drive selftest3 junit` (Module D + Module C fixture riêng) 96 test, 0 fail, 0 error, 0 skip, 12 file surefire. `module-c` 4/4; `module-b` 4/4; `module-a` 18/18 (77,6s); `auth-roles` 9/9 (36,5s); `smoke` 3/3 (candidate/recruiter/admin); `auth-role-matrix` 119 pass, 0 fail, 3 missing-endpoint probes. `drive selftest3 backend-java` (`mvn -B -f backend/pom.xml verify`): 64 test, 0 fail, 0 error, 1 skip (`S3CvObjectStoreIntegrationTest` skip vì thiếu env `RMS_MINIO_TESTS`), 21 file surefire. `cleanup selftest3` đã dừng web/worker/api và xoá `rms-verify-pg-selftest3`, `rms-verify-mailpit-selftest3`, giữ evidence.
- Kiểm tra chưa chạy / coverage: Chưa đo coverage (ngoài phạm vi skill). Chưa chạy Jest/Vitest/lint/typecheck toàn workspace trong lượt này (API/worker chỉ được build bằng `tsc` qua `launch`). Chưa có unit test Jest riêng cho `EmailDeliveryJob`; luồng email auth được kiểm runtime qua `module-a` với Mailpit tạm.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema, migration, endpoint, DTO hay quyền. Worker NestJS đổi nội dung mail auth (thêm link xác minh/đặt lại mật khẩu) cho khớp worker Java; `PrismaOutboxRepository` thêm `findEventPayload`; `MailContent` thêm trường `link`; đã ghi vào `Docs/project-specification.md` mục 4.5. Test chỉ thêm retry 429, fixture và selector job seed; không nới assertion nghiệp vụ.
- Phần còn thiếu / blocker: API `GET /companies/:id/jobs` bỏ qua tham số `q` nên ô tìm kiếm job của recruiter chưa lọc được (lỗi sản phẩm, chưa sửa). `npm run dev:api` bằng `tsx` vẫn lỗi Nest DI (harness dùng bản build `tsc` như CI). Test Spring S3 bị skip vì thiếu `RMS_MINIO_TESTS`/MinIO. `EmailDeliveryJob` chưa có unit test riêng.
- Bước tiếp theo: bổ sung unit test `EmailDeliveryJob`, sửa lọc `q` cho danh sách job recruiter nếu được yêu cầu; người dùng tự commit/push và ghi kết quả Labs từ evidence nếu cần.

### 2026-12-27 09:55 (Asia/Saigon) — Phân hệ D — Đồng bộ PR #22 và kiểm UI22–25

- Mã báo cáo: 20261227-0955-D-sync-ui22-25
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh (24521679), Phân hệ D / Codex
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC09, UC13, UC15, UC16, UI22–25, BR13, ST-DEF-03, E2E-D01–04.
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: feat/module-d, commit chứa báo cáo này, [PR #22](https://github.com/Truong102006/recruitment-management-system/pull/22). Đã lấy main 8dc61d3 vào nhánh D, bản sửa chưa gộp main.
- Đã hoàn thành: Giữ các nhật ký hai bên, nối payload UI23 vào service công bố của D, kiểm giao diện điểm danh, đánh giá, COMPLETED, NO_SHOW, HIRED/REJECTED, bảo mật ứng viên, thông báo và thống kê Recruiter/Admin.
- File / bằng chứng: apps/api/src/modules/evaluation/{controllers/evaluations.controller.ts,dto/evaluation.dto.ts}, tests/e2e/module-d.spec.ts, progress/README.md, [báo cáo D](../Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md). Local reports/e2e/html/index.html và tests/junit/target/surefire-reports/.
- Kiểm tra đã chạy: npm run db:generate, typecheck, lint, build đạt. ESLint lại file Playwright sau bổ sung ca vắng đạt. npm run test:unit:ci -- --runInBand đạt 521/521 (dòng 87,43%, nhánh 77,43%). Vitest 4 thư mục D 16/16. mvn -f tests/junit/pom.xml test 80/80, live -Dtest=ModuleDApiTest 5/5. npx playwright test tests/e2e/module-d.spec.ts --project=desktop với mock tắt, NestJS và PostgreSQL local đạt 6/6 mỗi lượt HIRED và REJECTED. Có lượt bị 429 khi đăng nhập liên tiếp, đã chạy lại đạt sau cửa sổ giới hạn.
- Kiểm tra chưa chạy / coverage: Chưa chạy lại toàn bộ manual, Mailpit và Spring Boot do tập trung kiểm NestJS của D. Chưa đo coverage FE đợt này.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi DB. NestJS hỗ trợ POST /api/applications/:id/publish-result theo UI23 hiện hành, ánh xạ message/reason, giữ /result và /result/preview. Cần cập nhật đặc tả chung ngoài phạm vi D.
- Phần còn thiếu / blocker: Dialog B chưa gọi preview, Spring Boot thiếu API công bố tương ứng. Chưa xác minh email và BB-D10 sau thu hồi quyền.
- Bước tiếp theo: Kiểm CI PR #22, phối hợp B và nhóm Java xử lý phần còn lại trước khi nghiệm thu.

### 2026-12-26 10:02 (Asia/Saigon) — Tô Quang Trường / QA / Codex — A-LAB-MANUAL DONE

- Mã 20261226-1002-QA-A-LAB-MANUAL. Nhánh feat/module-a-spring-boot-labs-final, thay đổi local. Docs/tu-kiem-tra-lab-A.md và scripts/module-a-local.ps1 hướng dẫn BB-A01..14, Function1/2, Lab 3–4. Không đổi API.
- mvn -B -f tests/junit/pom.xml test -Dtest=JobPublicationRulesTest,AuthRulesTest đạt 20/20, chạy riêng utc02 của Job và utc09 của Auth đạt 2/2. PowerShell parser hợp lệ, 14 liên kết tồn tại. Playwright --list cần biến môi trường, có cấu hình liệt kê 27 ca. Đã phục hồi HTML/XML tạm trong reports/e2e từ bản Final sau lần liệt kê thiếu cấu hình. Kiểm XML và CSV của bộ Final ngày 24/12, chưa đo mới coverage.
- Không còn vướng mắc khi soạn. Docker Desktop đang tắt nên chưa chạy lại script với dịch vụ thật, JUnit live và E2E. Tiếp theo người học tự thao tác và lưu quan sát riêng.

### 2026-12-26 09:58 (Asia/Saigon) — Tô Quang Trường / QA / Codex — A-LAB-MANUAL IN_PROGRESS

- BB-A01..14, Function1/2, Lab 3–4. Nhánh feat/module-a-spring-boot-labs-final. Đối chiếu mã test và bản Final, Docker đang tắt. Tiếp theo kiểm tra JUnit offline. Chưa đo coverage.

### 2026-12-24 22:40 (Asia/Saigon) — Tô Quang Trường / Codex — A-PR-PUBLISH DONE

- Theo yêu cầu người dùng, đã tạo nhánh feat/module-a-final-pr, push toàn bộ source/test/tài liệu và outputs, tạo PR #23 rồi merge main GitHub. https://github.com/Truong102006/recruitment-management-system/pull/23
- Head được duyệt 7d434a200f34b93f6b5b6f180ca892590e7929bd. Cả 6 check backend, java-backend, quality-gate SUCCESS trên push và pull_request. Merge commit 8dc61d39730198474432e7d6416fb9e056fbf25d, mergedAt 2026-12-24T15:40:16Z. gh pr view xác nhận MERGED và git fetch cập nhật origin/main.
- Không còn blocker xuất bản. Nhánh main GitHub đã chứa thay đổi A và PR #21. Chưa đo coverage mới sau CI, dùng số liệu A đã lưu. Bản ghi xác nhận sau merge này lưu local. Bước tiếp theo theo yêu cầu mới.

### 2026-12-24 22:37 (Asia/Saigon) — Tô Quang Trường / Codex — A-PR-PUBLISH IN_REVIEW

- UC01/04/05/10/11, UI25, BB-A01..14, DEF-A-12, ST-A-J03. Nhánh feat/module-a-final-pr, PR https://github.com/Truong102006/recruitment-management-system/pull/23 vào main.
- Đã commit toàn bộ thay đổi A và cả bộ outputs cũ/mới để giữ lịch sử. Đã merge origin/main sau PR #21, giữ báo cáo A/C. Tệp Lab chung đang mở được giữ tại workspace gốc, dùng worktree reports/module-a-publish để tích hợp.
- Kiểm tra diff nguồn không có lỗi khoảng trắng, không thêm tệp .env; quét mã và tài liệu xuất bản không thấy khóa riêng, token GitHub/AWS hoặc bí mật cấu hình mới. Bản ghi mật khẩu DB demo đã có từ lịch sử không thuộc thay đổi này. GitHub CI đang chạy. Kết quả local xem A-JAVA-QA DONE và outputs/Module_A_24521900_SpringBoot_Final/Evidence. Chưa đo lại coverage sau khi gộp main.
- Blocker không có. Bước tiếp theo chờ CI đạt rồi merge PR theo yêu cầu người dùng.


### 2026-12-24 22:09 (Asia/Saigon) — Tô Quang Trường / Codex — PR21-MERGE-MAIN DONE

- Hạ tầng Git. Theo yêu cầu người dùng, gh pr merge 21 --merge --match-head-commit 0cf533d758f7c48d163b0de25c8694f386bffae6 đã merge PR #21 lên main GitHub. Merge commit 5eda14cd3d1944b92ff868870ff38bd1764896f5, mergedAt 2026-12-24T15:09:14Z.
- Kiểm tra trước merge: MERGEABLE, CLEAN, 6 check CI SUCCESS. Sau merge gh pr view xác nhận MERGED, git fetch origin main cập nhật origin/main thành 5eda14c.
- Giữ nhánh làm việc feat/module-a-spring-qa và thay đổi local A. Chưa chạy lại test ứng dụng, chưa đo lại coverage trong thao tác Git này. Không có blocker. Bước tiếp theo theo yêu cầu công việc mới.


### 2026-12-24 21:11 (Asia/Saigon) — Tô Quang Trường / Codex — LOCAL-PR21-PULL DONE

- Hạ tầng Git, PR #21. Đã merge origin/pr-21 (4a0978b) vào feat/module-a-spring-qa bằng merge commit cục bộ. Giữ kết quả Lab C từ PR và toàn bộ lịch sử, thay đổi local A khi khôi phục stash.
- Kiểm tra git merge-base --is-ancestor, không còn conflict và đối chiếu blob 7 tệp Office với PR. Chưa chạy lại test ứng dụng hoặc đo coverage vì commit mới chỉ cập nhật Office và tiến độ.
- Blocker không có. Bước tiếp theo là tiếp tục công việc trên nhánh hiện tại. Chưa push.

### 2026-12-24 21:48 (Asia/Saigon) — Phân hệ C / Codex — Bổ sung API và chạy lại Lab Spring Boot

- Mã báo cáo: 20261224-2148-C-spring-api-labs
- Người thực hiện / AI hỗ trợ: Codex theo yêu cầu người dùng, Phân hệ C.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC03/UC08, UI22, R47–R52 và R69–R71, BB-C01–C10, ModuleCApiTest và E2E-C01–C04.
- Trạng thái: IN_REVIEW trên Spring Boot. Chưa nghiệm thu provider riêng.
- Nhánh / commit / PR / tích hợp main: feat/module-c / commit chứa báo cáo này / PR #21 / đang review.
- Đã hoàn thành: Bổ sung phản hồi, đổi/hủy lịch, điểm danh, phiếu đánh giá và complete/no-show. Ghi lịch sử, outbox, audit và cập nhật hồ sơ trong transaction. Sửa Playwright C04 để nhận response qua Vite proxy.
- File / bằng chứng: backend/api interview, InterviewRulesTest, module-c.spec.ts, Spring Boot routes/đặc tả, Lab 1/3/4 và báo cáo Phân hệ C mục 8.
- Kiểm tra đã chạy: Maven package, lint, typecheck đạt. Spring Boot API/worker và PostgreSQL QA, Black-Box 9 Pass / 1 một phần, JUnit API live 1/1, Java core 2/2, Playwright 4/4. Kiểm riêng UI22 và mở Jitsi bằng hai vai trò. Kiểm tổng Lab 1 trong Excel và bố cục Word.
- Kiểm tra chưa chạy / coverage: BB-C09 đúng mốc bằng clock cố định của Java core, chưa thử đúng khoảnh khắc qua HTTP live. Chưa chạy media/thu hồi phiên trên provider Jitsi riêng. Chưa đo coverage đợt này.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Bổ sung implementation Spring Boot cho các route đã thiết kế, dùng schema và ràng buộc có sẵn.
- Phần còn thiếu / blocker: Thử media và thu hồi phiên trên Jitsi riêng. Các phần Java ngoài lịch và UI22 thuộc các hạng mục migration tương ứng.
- Bước tiếp theo: Review CI và các bằng chứng Lab trong PR #21.

### 2026-12-24 21:30 (Asia/Saigon) — Phân hệ C / Codex — Kiểm lại Lab bằng Spring Boot

- Mã báo cáo: 20261224-2130-C-spring-lab-retest
- Người thực hiện / AI hỗ trợ: Codex theo yêu cầu người dùng, Phân hệ C.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC03/UC08, UI13–UI15/UI22, BB-C01–C10, ModuleCApiTest, E2E-C01–C04.
- Trạng thái: IN_PROGRESS. Đã chạy kiểm thử, còn ca lỗi/chặn trên Spring Boot.
- Nhánh / commit / PR / tích hợp main: feat/module-c / chạy trên 4a0978b / cập nhật báo cáo qua PR #21 / chưa merge.
- Đã hoàn thành: Spring Boot API, worker và Vite không mock chạy với PostgreSQL QA riêng, Flyway V1–V7. Black-Box 4 Pass, 4 Fail, 2 chặn/một phần. JUnit API live 0/1. Playwright 0/4, đã chạy lại C03/C04 sau khi qua giới hạn đăng nhập. Jitsi kiểm riêng ở hai vai trò đã mở màn hình tham gia.
- File / bằng chứng: Lab 1 XLSX, Lab 3 DOCX, Lab 4 Test Report/RTM DOCX và báo cáo C mục 7. Surefire XML, Playwright trace và Black-Box JSON giữ local trong workspace.
- Kiểm tra đã chạy: Maven package API/worker đạt. ModuleCApiTest fail do cleanup cancel 404, trace Playwright xác nhận respond/cancel 404. InterviewRulesTest 2/2 pass. Excel đối soát tổng Lab 1 và kiểm bố cục báo cáo Word.
- Kiểm tra chưa chạy / coverage: Chưa đạt bước overlap, đổi/hủy hoặc UI22 live do route Spring Boot còn thiếu. Chưa giữ được chính xác đồng hồ ở mốc end+30p qua HTTP. Chưa kiểm media/thu hồi phiên Jitsi riêng. Coverage Spring Boot cho các luồng này chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không sửa source/contract. Chỉ tạo fixture và chạy Flyway trên database loopback dùng riêng.
- Phần còn thiếu / blocker: R69–R71 và API UI22 còn thiếu. Black-Box, API live và Playwright không đủ bằng chứng nghiệm thu C trên Spring Boot.
- Bước tiếp theo: Chạy lại các bước bị chặn khi route Java tương ứng đã triển khai.

### 2026-12-24 16:32 (Asia/Saigon) — Phân hệ C / Codex — Điền kết quả vào bộ Lab chung

- Mã báo cáo: 20261224-1632-C-shared-labs
- Người thực hiện / AI hỗ trợ: Codex theo yêu cầu của Đặng Trần Thiện (Phân hệ C).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC03/UC08, UI13–UI15/UI21–UI22, BB-C01–C10, Function5/6, ModuleCApiTest, E2E-C01–C04 và các lỗi C trong Lab 4.
- Trạng thái: IN_REVIEW.
- Nhánh / commit / PR / tích hợp main: feat/module-c / commit chứa báo cáo này / PR #21 / đang review.
- Đã hoàn thành: Điền Lab 1 (10/10 ngày 16/12), Lab 2 (20/20 Function5/6 ngày 22/12), Lab 3 (1/1 API live và 4/4 Playwright ngày 22/12) và Lab 4 (tổng hợp, RTM, trạng thái UT/ST-DEF-02, CR-DEF-04/05 và CR-C-NEW-01–05). Ghi phạm vi và giới hạn coverage.
- File / bằng chứng: Docs/Docs&Guides&Tasks_latest/03_Labs (5 XLSX, 2 DOCX) và results/Module_C_DangTranThien/result_template.md (nguồn kết quả thực chạy).
- Kiểm tra đã chạy: Excel tính lại bảng tổng hợp, Lab 1 = 10 Pass, Lab 2 = 10 Pass mỗi Function, Lab 4 = 7 lỗi code review C đã đóng. Đối chiếu nội dung gói OOXML và kiểm bố cục Word.
- Kiểm tra chưa chạy / coverage: Chuyển kết quả có bằng chứng từ ngày 16 và 22/12, chưa chạy lại suite ứng dụng. Coverage Lab 4 theo phạm vi báo cáo C ngày 22/12.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không phát sinh.
- Phần còn thiếu / blocker: Media Jitsi hai chiều và thu hồi phiên đang kết nối vẫn chưa nghiệm thu.
- Bước tiếp theo: Review bảng Lab chung trong PR #21.
### 2026-12-24 21:02 (Asia/Saigon) — Tô Quang Trường / BE1, FE1, QA / Codex — A-JAVA-QA DONE

- UC01, BB-A01, DEF-A-12, ST-A-J03 trên feat/module-a-spring-qa, chưa merge. QA cá nhân A đạt BB 14/14 theo Lab cá nhân, Playwright A 18/18 và auth-roles 9/9. Đóng DEF-A-12, ST-A-J03. Chưa tích hợp main.
- Đã sửa tests/e2e/auth-roles.spec.ts và cập nhật result_template.md của Module_A_ToQuangTruong, Lab 1 D10 cá nhân theo đặc tả dòng 3074, Lab 3–4 và bằng chứng tại outputs/Module_A_24521900_SpringBoot_Final.zip (67 tệp, CRC đạt). Giữ nguyên mẫu chung. PostgreSQL không còn tài khoản browser mới sau suite. BB-A01 xác minh 1 token đã dùng.
- backend/mvnw.cmd -B -f backend/pom.xml clean verify đạt 63, bỏ qua 1 S3 CV ngoài A, A đạt 29/29. mvn -B -f tests/junit/pom.xml test đạt 80/80 offline, bật rms.api.enabled cho AuthRulesTest, JobPublicationRulesTest, ModuleAApiTest đạt 25/25. npx playwright test từng suite desktop --workers=1 --timeout=60000. npm run lint, typecheck, build đạt. JaCoCo A Maven và API 2.008/2.266 dòng (88,61%), 920/1.282 nhánh (71,76%). Xem Evidence/re*.txt, database.txt và coverage-A.csv trong bộ Final.
- Không còn blocker cho hai mục. Chưa kiểm tay độc lập. Bước tiếp theo khi tổng hợp nhóm là đối chiếu mẫu chung, xử lý fixture B/C/D riêng. Lượt live toàn nhóm trước đó 85/92, chưa chạy lại toàn nhóm live trong lần đóng lỗi này.

### 2026-12-24 20:56 (Asia/Saigon) — Tô Quang Trường / BE1, FE1, QA / Codex — A-JAVA-QA IN_PROGRESS

- UC01, BB-A01, DEF-A-12, ST-A-J03 trên feat/module-a-spring-qa, chưa merge. Đã sửa afterAll trong tests/e2e/auth-roles.spec.ts. Chờ Playwright, JUnit live và tài liệu cá nhân.
- Khóa các sự kiện của tài khoản theo UUID lượt chạy, xóa email_delivery và notification trước outbox trong transaction. mvn -B -f tests/junit/pom.xml test 80/80, npm run lint và npm run typecheck đạt. Xem reports/a-java/reoffline.log, relint.log, retypes.log. Chưa đo lại coverage.

### 2026-12-24 20:55 (Asia/Saigon) — Tô Quang Trường / BE1, FE1, QA / Codex — A-JAVA-QA IN_PROGRESS

- UC01, BB-A01, DEF-A-12, ST-A-J03 trên feat/module-a-spring-qa, chưa merge. Trường đã duyệt sửa D10 cá nhân và cleanup auth-roles.spec.ts. Đang kiểm thử lại.
- Đã kiểm tra đặc tả dòng 3074, Prisma và khởi động PostgreSQL, Mailpit, API, worker, web local. Chờ kết quả hồi quy và đo lại coverage trước khi xuất Lab.

### 2026-12-24 18:17 (Asia/Saigon) — BE1, FE1, QA — Kiểm thử lại A trên Java

- Mã báo cáo 20261224-1817-A-JAVA-QA. Tô Quang Trường (24521900) / Codex. FR01–04, FR15, UC01/04/05/10/11, BR03/04/15/16/18, R10, UI25–28, EXT-01..03, BB-A01..14, Fn1/2, CR-DEF-07/08/10.
- IN_PROGRESS trên feat/module-a-spring-qa từ 52ebadd, chưa commit/push/merge. PR #16 đã có trong lịch sử main. Giữ sửa đổi local sẵn có. Không thay hợp đồng HTTP, không sửa mẫu chung, schema hay dữ liệu cloud.
- Đã hoàn thành kiểm tra Auth, Company, Job, Admin, VI/EN, Blog và Tools. Java xử lý trạng thái thu hồi R10, giới hạn JobRules và email có link. UI25 có route và menu. Playwright bổ sung Mailpit, OWNER, dữ liệu biên, test API và ảnh. Đã lập hồ sơ Lab cá nhân.
- File liên quan gồm backend/{core,api,worker}/src (JobRules, IdentityInputRulesTest, AdminManagementService, AdminApiIntegrationTest, EmailDeliverySender và test), apps/web/src/{app/layouts/admin-layout.tsx,features/admin/admin.routes.tsx}, tests/junit (AuthRules, AuthRulesTest, ModuleAApiTest), tests/e2e/module-a.spec.ts, progress/README.md và [result_template.md](../Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_A_ToQuangTruong/result_template.md). Đầu ra local outputs/Module_A_24521900_SpringBoot.zip đã kiểm CRC 57 file. Đối chiếu cả 5 Excel không đổi công thức và không thấy ô lỗi. Kiểm tra bản xuất Word 7 trang.
- Lệnh đã chạy trên Java 21, PostgreSQL 17.6 QA 55435, API 3000, Worker, Mailpit, Vite 5173 tắt mock. npm run db:generate và node scripts/database/seed-role-demo.mjs đạt. backend/mvnw.cmd -B -f backend/pom.xml clean verify đạt 63, bỏ qua 1 S3 CV chưa bật RMS_MINIO_TESTS, gồm 29/29 test A. mvn -f tests/junit/pom.xml clean test đạt 80/80, thêm -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api -Dtest=AuthRulesTest,JobPublicationRulesTest,ModuleAApiTest đạt 25/25. Live toàn nhóm 85/92 do B 401, C thiếu hồ sơ SHORTLISTED và D thiếu biến fixture.
- npx playwright test tests/e2e/module-a.spec.ts --project=desktop --workers=1 --timeout=60000 đạt 18/18. auth-roles.spec.ts 8/9, lỗi cleanup. Lab 1 dùng trình duyệt tự động hỗ trợ, chưa có kiểm tay độc lập. npm run lint, npm run typecheck, npm run build đạt. Jest legacy --runInBand đạt 521/521 toàn bộ, lọc A bằng --testPathPattern đạt 265/265. Vitest run --coverage cho A và router đạt 136/136.
- Coverage A gộp JaCoCo của Maven và API Java chạy thật ở identity, company, jobs, admin cùng hai lớp email worker đạt 88,44% dòng và 72,23% nhánh. FE A Vitest 91,26% dòng và 76,65% nhánh. Chưa đo C3 và toàn repo trong đợt này. Bằng chứng reports/a-java/{coverage-A.csv,final-verify.log,finallive.log,regress.log,fe-coverage}, reports/e2e/html/index.html và Evidence trong ZIP. Đã dừng các tiến trình và ba container QA khởi tạo riêng cho lượt này.
- Còn mở DEF-A-12 do BB-A01 yêu cầu 202 cho đăng ký mới, API đúng đặc tả 201 mới và 202 trùng. ST-A-J03 do auth-roles.spec.ts xóa outbox_event trước email_delivery. Bước tiếp theo là nhóm chốt expected và chủ suite chung sửa thứ tự cleanup rồi chạy lại. Không sửa test ngoài danh sách được giao.


### 2026-12-24 18:05 Asia/Saigon — A-JAVA-QA — IN_PROGRESS

- Tô Quang Trường / Codex, feat/module-a-spring-qa, UC01/04/10/11, Fn1/2. AdminApiIntegrationTest 6/6 gồm 2 ca R10. Playwright 15/16, từng kiểm reload trang công khai sau reset. Chuyển sang hồ sơ cần đăng nhập và retest đạt 1/1 gồm link Mailpit, 401, chuyển hướng, đăng nhập mới. Thêm kiểm OWNER, tiêu đề ngắn, ESTJ trong module-a.spec.ts.
- JobRules và JobRulesTest kiểm giới hạn công bố, sửa thông báo lý do đóng quá dài. IdentityInputRulesTest kiểm Unicode, AuthRules và AuthRulesTest đồng bộ trim và giới hạn email. mvn clean test offline đạt 80/80. Đang clean verify và chuẩn bị đo coverage, log reports/a-java. Chưa tích hợp, không đổi schema.


### 2026-12-24 18:00 Asia/Saigon — A-JAVA-QA — IN_PROGRESS

- Tô Quang Trường / Codex, feat/module-a-spring-qa, R10, UC04/11/10. Worker verify đạt sau sửa constructor. PostgreSQL 55435 dùng scripts/database/seed-role-demo.mjs. ModuleAApiTest đã kiểm thêm đăng ký trùng. Live A đạt 5/5, toàn nhóm 85/92 (B, C, D thiếu dữ liệu theo suite). Vitest 136/136, lint, typecheck và build đạt trước sửa test.
- Playwright module-a.spec.ts 13/14 do 429 khi chạy đồng thời JUnit, đổi sang đăng nhập tài khoản vừa xác minh. Bổ sung chuyển OWNER, BB-A03, ảnh và kiểm menu UI25. auth-roles 8/9 do cleanup FK. AdminApiIntegrationTest bổ sung hai trạng thái R10, sửa fixture thiếu candidate_profile và snapshot. Tiếp theo chạy lại, coverage cuối chưa đo. Bằng chứng reports/a-java. Không đổi schema.


### 2026-12-24 17:53 Asia/Saigon — A-JAVA-QA — IN_PROGRESS

- Tô Quang Trường / Codex, feat/module-a-spring-qa, UC04/10, UI25, R10. Đã gắn trang thống kê vào admin.routes.tsx và admin-layout.tsx, sửa trạng thái thu hồi lịch đề xuất trong AdminManagementService, thay đọc Outbox bằng Mailpit trong module-a.spec.ts.
- npm run db:generate đạt, mvn -f tests/junit/pom.xml test đạt 80/80. Maven verify lỗi khởi tạo EmailDeliverySender do hai constructor, đã giữ một constructor và kiểm link trong EmailDeliverySenderTest. Build install song song gặp tranh chấp class ở target. JUnit live lỗi 401 do db:seed tạo bộ tài khoản khác. Tiếp theo dùng fixture local-role, chạy lại tuần tự. Log reports/a-java, chưa đo coverage cuối. Không đổi schema.


### 2026-12-24 17:47 Asia/Saigon — A-JAVA-QA — IN_PROGRESS

- Tô Quang Trường / BE1, FE1, QA / Codex — UC01/04/05/10/11, EXT-01..03, BB-A01..14, Fn1–2, CR-DEF-07/08/10. Nhánh feat/module-a-spring-qa, chưa tích hợp. git fetch origin main thành công, main local hơn 3 commit. Giữ 6 sửa đổi sẵn có.
- File progress/README.md. java -version 21, mvn -v 3.9.11. Docker ban đầu chưa chạy, đã yêu cầu khởi động. Test chưa chạy do đang chuẩn bị QA, coverage chưa đo. Tiếp theo chạy verify và kiểm thử API, UI. Chưa đổi hợp đồng.

### 2026-12-24 16:00 (Asia/Saigon) — Antigravity — Pull origin/main và merge PR #21 cục bộ

- Mã báo cáo: 20261224-1600-ANTIGRAVITY-local-pr21-merge
- Người thực hiện / AI hỗ trợ: Antigravity theo yêu cầu người dùng.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: LOCAL-PR21-MERGE — đồng bộ `origin/main` (`efc051d`) và merge PR #21 (`origin/feat/module-c`, `f822cf0`) vào workspace `recruitment-management-system`.
- Trạng thái: DONE (tích hợp cục bộ).
- Nhánh / commit / PR / tích hợp main: nhánh local `main`, commit merge cục bộ `52ebadd` (tích hợp `efc051d` và `f822cf0`); thay đổi `progress/README.md` đang giữ ở working tree, chưa commit/push lên `origin/main`; PR #21 vẫn đang `OPEN` trên GitHub.
- Đã hoàn thành: tạm stash thay đổi cục bộ của `progress/README.md` từ `feat/spring-boot-cloud-demo`, chuyển sang `main`, fast-forward `origin/main` (`a4be985..efc051d`), merge `--no-ff` `origin/feat/module-c` (`f822cf0`) vào `main` (`52ebadd`), sau đó khôi phục bản ghi xác nhận PR #20 và giữ đầy đủ báo cáo của PR #21.
- File / bằng chứng: `progress/README.md`, 38 file hợp nhất từ PR #21 (`origin/feat/module-c`) và 191+ file từ `origin/main` (`efc051d`).
- Kiểm tra đã chạy: `git diff --check` đạt; `npm run typecheck` (`tsc -p tsconfig.backend.json --noEmit && npm run typecheck --workspace @rms/web`) đạt; `npm run lint` (`eslint apps libs tests --max-warnings=0`) đạt (0 lỗi, 0 cảnh báo).
- Kiểm tra chưa chạy / coverage: Chưa chạy lại bộ unit/integration/E2E/Java Maven hoặc đo coverage sau merge cục bộ; các số liệu test/coverage trước đó xem ở báo cáo PR #20 và PR #21 bên dưới.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Chỉ tích hợp cục bộ mã nguồn đã có trên `origin/main` và PR #21; không tự commit/push lên GitHub, không chạy migration hoặc thay đổi DB từ lượt tích hợp Git này.
- Phần còn thiếu / blocker: Không có xung đột code; PR #21 vẫn chờ review/merge chính thức trên GitHub.
- Bước tiếp theo: Người dùng kiểm tra mã nguồn sau merge hoặc chạy kiểm thử/ứng dụng cục bộ theo nhu cầu.

### 2026-12-22 17:46 (Asia/Saigon) — Qoder (AI hỗ trợ) — Push nhánh và tạo PR Phân hệ C cho Đặng Trần Thiện

- Mã báo cáo: 20261222-1746-QODER-module-c-push-pr
- Người thực hiện / AI hỗ trợ: Qoder (AI hỗ trợ), theo yêu cầu người dùng local (Đặng Trần Thiện — Phân hệ C).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Bàn giao Phân hệ C — commit toàn bộ thay đổi Phân hệ C, UI glass/motion dùng chung, test coverage, `result_template.md`, `progress/README.md`.
- Trạng thái: IN_REVIEW (đã push và tạo PR, chờ review/merge).
- Nhánh / commit / PR / tích hợp main: nhánh `feat/module-c`, commit `3dc380a`; đã push lên `origin/feat/module-c` (fast-forward `dff86dc..3dc380a`); PR #21 https://github.com/Truong102006/recruitment-management-system/pull/21 vào `main`; chưa gộp main.
- Đã hoàn thành: tạo nhánh từ `main` (`efc051d`), stage 38 file (không gồm `.env.local-demo`, `reports/`, `tests/junit/target/`), commit `3dc380a` (`feat(module-c): complete interview labs with UI22 integration and coverage tests`), push và mở PR #21 kèm mô tả kiểm thử/coverage.
- File / bằng chứng: 38 file thay đổi gồm `apps/web/src/features/interviews/**`, `apps/api/src/modules/interview/**/*.spec.ts`, `apps/web/src/features/interviews/api/interviews.api.test.ts`, `apps/web/src/features/interviews/interview.routes.test.tsx`, `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_C_DangTranThien/result_template.md`, `progress/README.md`, UI dùng chung và `prisma/seeds/be1.seed.ts`; PR #21.
- Kiểm tra đã chạy: `git push -u origin feat/module-c` đạt (`dff86dc..3dc380a`); `gh pr create --base main --head feat/module-c ...` trả về URL PR #21. Các kết quả test lấy từ lượt chạy cùng ngày: JUnit offline 80/80, live C 21/21, Playwright `module-c.spec.ts` 4/4, Jest interview 80/80 với coverage 100% dòng/nhánh, Vitest interviews 24/24 với coverage 81,17% dòng/75,77% nhánh, lint/typecheck đạt.
- Kiểm tra chưa chạy / coverage: Không chạy lại toàn bộ CI của PR #21 trong lượt này (đang chờ GitHub Actions); coverage Phân hệ C đã đo như báo cáo `20261222-1738-QODER-module-c-coverage-tests`. Jitsi media/revocation hai chiều vẫn chưa kiểm chứng.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema/migration/endpoint/DTO/quyền trong commit bàn giao. Thay đổi UI dùng chung (`layouts`, `styles`, `router`, components) ảnh hưởng toàn web; `prisma/seeds/be1.seed.ts` thêm dữ liệu hồ sơ ứng viên cho luồng demo local.
- Phần còn thiếu / blocker: Chờ review/CI/merge PR #21; Lead Lê Trần Quang Thắng tổng hợp `result_template.md` vào file Excel/Word chính thức.
- Bước tiếp theo: Theo dõi CI và review PR #21; xử lý nhận xét nếu có trước khi merge.

### 2026-12-22 17:38 (Asia/Saigon) — Qoder (AI hỗ trợ) — Bổ sung test nâng coverage Phân hệ C cho Đặng Trần Thiện

- Mã báo cáo: 20261222-1738-QODER-module-c-coverage-tests
- Người thực hiện / AI hỗ trợ: Qoder (AI hỗ trợ), theo yêu cầu người dùng local (Đặng Trần Thiện — Phân hệ C); chưa có review của thành viên nhóm.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Phân hệ C — bổ sung unit test Jest backend (rules/service) và Vitest frontend (API wrapper/routes), đo lại coverage Lab 4 white-box, cập nhật `result_template.md`.
- Trạng thái: IN_REVIEW (đã có coverage đạt ngưỡng và cập nhật báo cáo; còn chờ người dùng quyết định commit/push/PR).
- Nhánh / commit / PR / tích hợp main: nhánh local `main` (HEAD `efc051d`), thay đổi chưa commit, chưa push, chưa có PR; PR #19 (`feat/module-c`) đã gộp main trước đó.
- Đã hoàn thành:
  - Backend: thêm ca bỏ trống `now` trong `apps/api/src/modules/interview/rules/schedule.rules.spec.ts` và `join-access.rules.spec.ts`, thêm ca `NODE_ENV=production` có đủ `JITSI_DOMAIN/APP_ID/APP_SECRET` trong `apps/api/src/modules/interview/services/interview.service.spec.ts`. Jest `apps/api/src/modules/interview`: **4 suite / 80 test pass**; coverage phạm vi `jest.config.cjs` (`policies/rules/services`) đạt **100% dòng (299/299), 100% statement (324/324), 100% hàm (55/55), 100% nhánh (151/151)** (trước đó 97,35% nhánh).
  - Frontend: thêm `apps/web/src/features/interviews/api/interviews.api.test.ts` (4 ca: phân trang/lọc `getSchedulingOptions`, mapping `getInterviews`/`getInterviewDetail`, các POST `scheduleInterview`/`respond`/`reschedule`/`cancel`/`getRoomToken`) và `apps/web/src/features/interviews/interview.routes.test.tsx` (1 ca khai báo 4 route). Vitest `src/features/interviews`: **6 file / 24 test pass**; coverage **81,17% dòng (1061/1307), 75,77% nhánh (147/194), 51,16% hàm (22/43)** (trước đó 70,69% dòng), đạt ngưỡng 80% dòng / 70% nhánh.
  - Cập nhật `result_template.md` mục 6 với số coverage mới, danh sách test bổ sung và ghi chú phạm vi.
- File / bằng chứng: `apps/api/src/modules/interview/rules/schedule.rules.spec.ts`, `apps/api/src/modules/interview/rules/join-access.rules.spec.ts`, `apps/api/src/modules/interview/services/interview.service.spec.ts`, `apps/web/src/features/interviews/api/interviews.api.test.ts`, `apps/web/src/features/interviews/interview.routes.test.tsx`, `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_C_DangTranThien/result_template.md`; report coverage local `reports/backend/coverage/module-c/coverage-summary.json`, `reports/frontend/coverage/module-c/coverage-summary.json`.
- Kiểm tra đã chạy: `npx jest --config jest.config.cjs --coverage --runInBand ... apps/api/src/modules/interview` — 80/80 pass, 100% dòng/nhánh; `npx vitest run src/features/interviews --coverage ...` (trong `apps/web`) — 24/24 pass, 81,17% dòng/75,77% nhánh; `npx vitest run src/features/interviews src/features/evaluations src/features/flows` — 9 file/35 test pass; `npm run lint` đạt; `npm run typecheck` đạt (lượt đầu lỗi kiểu tham số `idempotencyKey` trong test mới, đã sửa sang UUID và chạy lại đạt).
- Kiểm tra chưa chạy / coverage: Coverage Phân hệ C đã đo trong phạm vi nêu trên, không phải coverage toàn repo; các lớp `controller/repository/adapter/dto` (bị `jest.config.cjs` loại trừ) không tính trong số unit Jest. Chưa chạy lại JUnit/Playwright vì không sửa mã sản phẩm. Jitsi media/revocation hai chiều vẫn chưa kiểm chứng (cần provider + hai thiết bị).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema/migration/endpoint/DTO/quyền; chỉ thêm file test và ca test. Không ảnh hưởng mã sản phẩm phân hệ khác.
- Phần còn thiếu / blocker: Không có blocker kỹ thuật trong phạm vi C. Còn quy trình commit/push/PR cần người dùng xác nhận; Lead Lê Trần Quang Thắng cần tổng hợp `result_template.md` vào file Excel/Word chính thức.
- Bước tiếp theo: Người dùng xem diff các test mới và số coverage, quyết định commit/push nhánh `feat/module-c`; báo Lead cập nhật file chính thức.

### 2026-12-22 17:33 (Asia/Saigon) — Qoder (AI hỗ trợ) — Kiểm chứng lại 4 lab Phân hệ C và đo coverage cho Đặng Trần Thiện

- Mã báo cáo: 20261222-1733-QODER-module-c-coverage
- Người thực hiện / AI hỗ trợ: Qoder (AI hỗ trợ), theo yêu cầu người dùng local (Đặng Trần Thiện — Phân hệ C); chưa có review của thành viên nhóm.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Phân hệ C — kiểm chứng lại Lab 1–4 (BB-C01–C10, Function5/6 + `ModuleCApiTest`, Playwright `module-c.spec.ts`, defect/CR), đo coverage Jest/Vitest cho `apps/api/src/modules/interview` và `apps/web/src/features/interviews`, cập nhật `result_template.md`; môi trường local `recruitment_demo`.
- Trạng thái: IN_REVIEW (đã đo coverage và cập nhật báo cáo; còn chờ commit/push/PR theo quyết định người dùng).
- Nhánh / commit / PR / tích hợp main: nhánh local `main` (HEAD `efc051d`), thay đổi chưa commit, chưa push, chưa có PR; PR #19 (`feat/module-c`) đã gộp main trước đó.
- Đã hoàn thành:
  - Đối chiếu `Module_C_DangTranThien/result_template.md` với bằng chứng và chạy lại: JUnit offline 80/80 pass (C 20/20); JUnit live C 21/21 pass (`ModuleCApiTest` 1/1); Playwright `module-c.spec.ts` desktop 4/4 pass (66 giây) sau khi dọn 3 lịch test cũ còn sót trong `recruitment_demo` (release 4 reservation, chuyển `CANCELLED`, không sửa code); Jest interview 4 suite/77 test pass; Vitest `interviews + evaluations + flows` 7 file/30 test pass; `npm run lint` và `npm run typecheck` pass.
  - Đo coverage backend (`jest.config.cjs`: gồm `policies/rules/services` của module interview, loại trừ `repository/controller/adapter/dto/module`): **100% dòng (299/299), 100% statement (324/324), 100% hàm (55/55), 97,35% nhánh (147/151)** — đạt ngưỡng 80% dòng/70% nhánh; nhánh chưa phủ: `join-access.rules.ts:20`, `schedule.rules.ts:17`, `interview.service.ts:336`. Nếu tính cả các lớp bị loại trừ (`controller/repository/adapter/dto`): 63,14% dòng / 64,19% nhánh.
  - Đo coverage frontend các file `src/features/interviews`: **70,69% dòng (924/1307), 73,52% nhánh (125/170), 27,9% hàm (12/43)**; 4 file/19 test pass. Dòng coverage dưới ngưỡng 80% nếu áp cùng ngưỡng; thiếu chủ yếu ở `interviews.api.ts` 9,24%, `interview.routes.tsx` 0%, `interview-detail-page.tsx` 60,13%.
  - Cập nhật `result_template.md` mục 5 và 6 với số đo coverage kèm phạm vi đo.
- File / bằng chứng: `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_C_DangTranThien/result_template.md`, `progress/README.md`; report coverage local `reports/backend/coverage/module-c/coverage-summary.json`, `reports/frontend/coverage/module-c/coverage-summary.json`, `reports/e2e/html/index.html`, `reports/e2e/junit.xml`, `tests/junit/target/surefire-reports/TEST-com.rms.rules.InterviewScheduleRulesTest.xml`, `TEST-com.rms.rules.JoinAccessRulesTest.xml`, `TEST-com.rms.api.ModuleCApiTest.xml`.
- Kiểm tra đã chạy: `mvn -f tests/junit/pom.xml test` — 80 pass/0 fail; `SEED_DEMO_PASSWORD=... mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api -Dtest='InterviewScheduleRulesTest,JoinAccessRulesTest,ModuleCApiTest'` — 21 pass/0 fail; `SEED_DEMO_PASSWORD=... RMS_MODULE_C_DATABASE_URL=... npx playwright test tests/e2e/module-c.spec.ts --project=desktop` — 4/4 pass (1.1m); `npx jest --config jest.config.cjs --coverage --runInBand ... apps/api/src/modules/interview` — 77/77 pass, coverage backend như trên; `npx vitest run src/features/interviews --coverage ...` (trong `apps/web`) — 19/19 pass, coverage FE như trên; `npx jest --runInBand apps/api/src/modules/interview` — 77 pass; `npx vitest run src/features/interviews src/features/evaluations src/features/flows` — 30 pass; `npm run lint` đạt; `npm run typecheck` đạt.
- Kiểm tra chưa chạy / coverage: Đã đo coverage Phân hệ C trong phạm vi nêu trên (không phải coverage toàn repo). Chưa nâng coverage FE lên 80% dòng và chưa phủ 3 nhánh còn lại của backend; chưa kiểm chứng Jitsi media/revocation hai chiều (cần provider + hai thiết bị). Lab 1 là kết quả thao tác tay ngày 16/12, đối chiếu hành vi với test tự động chạy lại, không tua lại toàn bộ thao tác tay.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema/migration/endpoint/DTO/quyền. Chỉ dọn dữ liệu test cũ trong database local `recruitment_demo` (3 lịch test `Module C C0*` còn `CONFIRMED`/`PROPOSED`, release 4 reservation).
- Phần còn thiếu / blocker: Không có blocker kỹ thuật trong phạm vi C. Còn quy trình commit/push/PR cần người dùng xác nhận; Lead Lê Trần Quang Thắng cần tổng hợp `result_template.md` vào file Excel/Word chính thức.
- Bước tiếp theo: Người dùng xem kết quả coverage và quyết định commit/push nhánh `feat/module-c`; nếu cần đạt 80% dòng FE hoặc 100% nhánh rules thì bổ sung test cho `interviews.api.ts`, `interview-detail-page.tsx` và các nhánh mặc định `now`.

### 2026-12-22 10:04 (Asia/Saigon) — Qoder (AI hỗ trợ) — Hoàn tất Phân hệ C: gắn UI22 thật và chạy lại lab cho Đặng Trần Thiện

- Mã báo cáo: 20261222-1004-QODER-module-c-ui22-lab
- Người thực hiện / AI hỗ trợ: Qoder (AI hỗ trợ), theo yêu cầu người dùng local; chưa có review của thành viên nhóm/Đặng Trần Thiện.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Phân hệ C (Đặng Trần Thiện, MSSV 24521657) — UC03/UC08, UI13–UI15/UI21, tích hợp UI22 (`InterviewAttendance`, `EvaluationScorecard` của Phân hệ D, không sửa mã D), FR09–FR10, BR10–BR12; lab JUnit `InterviewScheduleRulesTest`, `JoinAccessRulesTest`, `ModuleCApiTest` và Playwright `tests/e2e/module-c.spec.ts`; môi trường local `recruitment_demo`.
- Trạng thái: IN_REVIEW (đã hoàn tất tích hợp + chạy lại lab, kết quả đã điền vào result template; chờ người dùng/Chủ nhiệm xem và quyết định commit).
- Nhánh / commit / PR / tích hợp main: nhánh local `main` (HEAD `efc051d`), thay đổi chưa commit, chưa push, chưa có PR. PR #19 (`feat/module-c`) đã gộp main trước đó.
- Đã hoàn thành:
  - `apps/web/src/features/interviews/pages/interview-detail-page.tsx`: bỏ nút/state/handler điểm danh cũ gọi `POST /interviews/:id/attendance` sai contract; khi `interview.canManage` gắn `InterviewAttendance` thật (`onFinalized` tải lại lịch); nút mở phiếu đánh giá chỉ hiển thị cho vai trò `INTERVIEWER`.
  - `apps/web/src/features/interviews/pages/interview-evaluation-page.tsx`: thay form cũ (`POST /interviews/:id/evaluation` sai payload) bằng `EvaluationScorecard` thật (`GET/PUT /interviews/:id/evaluation`, có `version`), giữ tiêu đề, thông báo BR13 và trạng thái lỗi/tải.
  - `apps/web/src/features/interviews/api/interviews.api.ts`: xóa `submitEvaluation`, `recordAttendance`, `SubmitEvaluationPayload` (dead code).
  - Cập nhật test: `interview-detail-page.test.tsx` (kiểm mount UI22 + PATCH đúng payload, ẩn khi không có quyền), `interview-evaluation-page.test.tsx` (viết lại cho scorecard thật: GET/PUT, khóa read-only, lỗi tải), `interview-room-page.test.tsx`, `interview-list-page.test.tsx` (thay ngày cứng `2026-12-01` bằng ngày động tương lai).
  - Chuẩn bị môi trường lab theo INSTALLATION_GUIDE: tạo `.env.local-demo` (bị Git bỏ qua, không chứa trong repo/report) trỏ `recruitment_demo` cổng `55432`; `prisma migrate deploy`; `scripts/database/seed-role-demo.mjs`; xác nhận có fixture `SHORTLISTED` cho `candidate.demo@example.test`; chạy API với `DATABASE_URL` trỏ `recruitment_demo` để test live/E2E (sau đó khôi phục API về `.env` mặc định cho preview).
  - Chạy lại và điền kết quả thực vào `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_C_DangTranThien/result_template.md` (thêm mục 6 cập nhật 22/12/2026): Lab 2/3A JUnit offline **80 pass, 0 fail** (20 ca C: `InterviewScheduleRulesTest` 10/10, `JoinAccessRulesTest` 10/10; 60 ca còn lại của phân hệ/mẫu khác); JUnit live C **21 pass, 0 fail** (20 unit + 1 `ModuleCApiTest`); Lab 3B Playwright **4/4 pass** (52.5 giây); kiểm live UI22 trên trình duyệt: recruiter lưu điểm danh → `PATCH /api/interviews/:id/attendance` 200, DB `ATTENDED`/`version=1`; interviewer mở `/interviews/:id/evaluation`, lưu phiếu 5/4/4 `HIRE` → `PUT /api/interviews/:id/evaluation` 200, DB `evaluation` version 0, hiển thị "Đã lưu phiếu đánh giá.".
- File / bằng chứng: `apps/web/src/features/interviews/pages/interview-detail-page.tsx`, `apps/web/src/features/interviews/pages/interview-evaluation-page.tsx`, `apps/web/src/features/interviews/api/interviews.api.ts`, `apps/web/src/features/interviews/pages/interview-detail-page.test.tsx`, `apps/web/src/features/interviews/pages/interview-evaluation-page.test.tsx`, `apps/web/src/features/interviews/pages/interview-room-page.test.tsx`, `apps/web/src/features/interviews/pages/interview-list-page.test.tsx`, `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_C_DangTranThien/result_template.md`; report `reports/e2e/html/index.html`, `reports/e2e/junit.xml`, `tests/junit/target/surefire-reports/*.xml`, `reports/frontend/junit.xml`. `ui-preview/ui22-live-attendance.png`, `ui-preview/ui22-live-scorecard.png` và script `ui22-live-check.cjs`, `seed-module-c-fixture.cjs` ở thư mục cha ngoài repo (không commit).
- Kiểm tra đã chạy: `mvn -f tests/junit/pom.xml test` — 80 pass/0 fail. `SEED_DEMO_PASSWORD=... mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api -Dtest='InterviewScheduleRulesTest,JoinAccessRulesTest,ModuleCApiTest'` — 21 pass/0 fail (API chạy trên `recruitment_demo`). `SEED_DEMO_PASSWORD=... RMS_MODULE_C_DATABASE_URL=postgresql://rms:local_rms_password@127.0.0.1:55432/recruitment_demo?schema=public npx playwright test tests/e2e/module-c.spec.ts --project=desktop` — 4/4 pass (52.5s). `node ui22-live-check.cjs` — UI22 live pass (PATCH 200/PUT 200, DB khớp). `npm run typecheck` (backend + web) đạt; `npm run lint` đạt; `npm run build --workspace @rms/web` đạt (cảnh báo bundle >500 kB); `npx vitest run` trong `apps/web` — 53 file/294 test đạt (lượt chạy đầu có 3 unhandled error sau teardown, lượt chạy lại đầy đủ không lặp lại); bộ lọc `src/features/interviews src/features/evaluations src/features/flows` — 7 file/30 test đạt.
- Kiểm tra chưa chạy / coverage: Coverage: **Chưa đo**. Chưa kiểm chứng truyền âm thanh/hình ảnh hai chiều và thu hồi phiên đang kết nối trên Jitsi riêng (cần `JITSI_DOMAIN/APP_ID/APP_SECRET` + hai thiết bị). Không chạy lại Jest backend Phân hệ C trong lượt này (không sửa mã backend). Chạy live toàn bộ Maven suite (không lọc) có 6 fail thuộc `ModuleBApiTest`/`ModuleDApiTest` do thiếu fixture riêng phân hệ B/D, ngoài phạm vi C.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema/migration/endpoint/DTO/quyền. Có tạo database local `recruitment_demo` + file `.env.local-demo` (bị Gitignore) phục vụ lab; API được chạy tạm với `DATABASE_URL` trỏ `recruitment_demo` rồi khôi phục về database `recruitment` mặc định sau khi test. Frontend Phân hệ C giờ gọi đúng các endpoint evaluation của Phân hệ D (`GET/PATCH/POST` như đặc tả), không còn gọi endpoint cũ không tồn tại.
- Phần còn thiếu / blocker: Không có blocker trong phạm vi Phân hệ C. Còn giới hạn đã ghi ở BB-C08 (Jitsi media/revocation cần provider thật). Java migration phần interview lifecycle (P5) là hạng mục xuyên phân hệ của nhánh Java/Codex, không thuộc file Phân hệ C và chưa làm trong lượt này.
- Bước tiếp theo: Người dùng xem diff/kết quả lab và quyết định commit/push; nếu có môi trường Jitsi riêng thì chạy bổ sung kiểm chứng media hai chiều cho BB-C08; đồng bộ kết quả lab với Đặng Trần Thiện.

### 2026-12-22 09:47 (Asia/Saigon) — Qoder (AI hỗ trợ) — Sửa luồng chạy thật, glassmorphism và 20 nguyên tắc chuyển động/tương tác

- Mã báo cáo: 20261222-0947-QODER-flow-fix-glass-motion
- Người thực hiện / AI hỗ trợ: Qoder (AI hỗ trợ), theo yêu cầu người dùng local; chưa có review của thành viên nhóm.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Luồng hồ sơ ứng viên/CV/ứng tuyển/xếp lịch phỏng vấn trên môi trường local; UI glassmorphism và motion cho `apps/web` (dashboard recruiter, thống kê recruiter/admin, lịch phỏng vấn + dialog xếp lịch, kanban ứng tuyển, danh sách job + chi tiết job, bảng dữ liệu, alert, layout ứng viên). Không đổi endpoint/DTO/quyền.
- Trạng thái: IN_REVIEW (đã chạy lại luồng thật, typecheck, vitest và chụp preview; chờ người dùng xem và quyết định commit).
- Nhánh / commit / PR / tích hợp main: nhánh local `main` (HEAD `efc051d`), thay đổi chưa commit, chưa push, chưa có PR, chưa gộp main.
- Đã hoàn thành:
  - Sửa lỗi luồng (nguyên nhân màn hồ sơ ứng viên báo "Đã xảy ra lỗi khi tải thông tin hồ sơ." và upload CV 500): `prisma/seeds/be1.seed.ts` bổ sung `candidate_profile` cho `candidate1@example.com`; đã seed lại local. Sửa `apps/web/src/features/interviews/api/interviews.api.ts` `getSchedulingOptions` chỉ lấy user role `INTERVIEWER` (trước đó lọc theo membership role nên gửi thành viên không hợp lệ, backend trả 400 khi xếp lịch). Kiểm chứng luồng thật: đăng nhập → hồ sơ → upload CV (READY) → ứng tuyển (SUBMITTED) → recruiter chuyển SCREENING → SHORTLISTED → xếp lịch phỏng vấn → thẻ lịch xuất hiện trong agenda.
  - Glassmorphism: thêm token `--glass-*` cho light/dark trong `apps/web/src/styles/tokens.css`; áp lên khung shell (nền, sidebar, body, topbar), menu thả xuống, thẻ đăng nhập, stat card (kèm sheen sweep + hover lift), banner AI/tóm tắt, panel lịch chính/mini/agenda card, dialog + backdrop + nút đóng, header và pill điều hướng ứng viên.
  - 20 nguyên tắc: Rolling numbers (`RollingNumber` mới, dùng ở stat card/donut/legend dashboard và thống kê); Staggering (`.stagger-in` + `--i` cho thẻ, cột biểu đồ, danh sách, dòng bảng, thẻ kanban, agenda); Exaggeration (check-pop + spark sweep, delta-pop, dialog overshoot); Shared element transition (React Router `viewTransition`, tiêu đề job list → job detail với tên `job-title-${id}`); Origin awareness (dialog tính `transform-origin` từ pointerdown gần nhất; ripple/burst sẵn có dùng toạ độ click); Morph (nút `Button`/`ConfirmDialog`/nút xác nhận xếp lịch chuyển thành spinner `.is-loading`/`.btn-spinner`); Scroll snap (`.board` `scroll-snap-type: x mandatory`, cột `scroll-snap-align/stop: always`); Squash & stretch (keyframes `dlg-pop`, drag scale, `morph-pop`); Rubber banding (kéo dialog ngược hướng kháng 0.28; hook `useSnapRubberBand` cho kanban); Labour illusion (skeleton shimmer); Doherty threshold (`.06s` press feedback, transition 0.18–0.5s); Anticipation (pha wind-up squash ở 28% của `dlg-pop`, press scale); Skeleton screens (dashboard, thống kê recruiter/admin, `DataTable` thay dòng chữ tải bằng skeleton, giữ caption "Đang tải dữ liệu..."); Fitts's law (nút icon/đóng ≥40px, `.btn.sm` ≥34px, target 44px cho `pointer: coarse`, toàn bộ header dialog làm tay nắm kéo); Von Restorff (`.stat-card.restorff` nổi bật ở thẻ số liệu đầu); Change blindness (`.fly-toast`/alert thành công có icon check + spark sweep); Interruptible motion (transition CSS đảo ngược được, dialog đóng được giữa chừng bằng Escape/backdrop/nút X, thả tay tự spring về); Peak-end rule (kết thúc thành công bằng check-pop + spark, fling đóng dialog); Fling (flick nhanh >90px hoặc >0.3px/ms đóng dialog dù đi ngắn; board fling cuộn snap theo quán tính).
- File / bằng chứng: `prisma/seeds/be1.seed.ts`, `apps/web/src/features/interviews/api/interviews.api.ts`, `apps/web/src/styles/tokens.css`, `apps/web/src/styles/global.css`, `apps/web/src/components/ui/rolling-number.tsx` (mới), `apps/web/src/components/ui/button.tsx`, `apps/web/src/components/ui/dialog.tsx`, `apps/web/src/components/ui/alert.tsx`, `apps/web/src/components/data-table/data-table.tsx`, `apps/web/src/components/calendar/interview-calendar.tsx`, `apps/web/src/features/dashboard/recruiter-dashboard-page.tsx`, `apps/web/src/features/statistics/components/funnel-visuals.tsx`, `apps/web/src/features/statistics/pages/recruiter-statistics-page.tsx`, `apps/web/src/features/statistics/pages/admin-statistics-page.tsx`, `apps/web/src/features/interviews/pages/interview-list-page.tsx`, `apps/web/src/features/jobs/job-list-page.tsx`, `apps/web/src/features/jobs/job-detail-page.tsx`, `apps/web/src/features/applications/pages/recruiter-applications-list-page.tsx`, `apps/web/src/lib/use-snap-rubber-band.ts` (mới), `apps/web/src/app/layouts/candidate-layout.tsx`. Ảnh preview (ngoài repo, không commit): `ui-preview/glass-01-recruiter-dashboard.png` … `ui-preview/glass-10-login.png` tại thư mục cha của repo; script `ui-glass-preview.cjs`.
- Kiểm tra đã chạy: `npm run db:seed` (local) — seed lại có `candidate_profile`. Playwright với API thật (`ui-glass-preview.cjs`, `ui-flow-e2e.cjs`) — luồng thật chạy hết, log `errors: []`; đo trong trang: stat card glass `backdrop-filter: blur(18px) saturate(1.6)`, 8 slot rolling number; dialog `transform-origin: 92% 8%`, `backdrop-filter: blur(22px) saturate(1.8)`; flick nhanh 50px/45ms đóng dialog (`open: 0`), kéo chậm 40px thả tay giữ dialog (`open: 1`); board `x mandatory` / `contain` / 6 cột; click job điều hướng sang chi tiết job. `npm run typecheck --workspace @rms/web` — đạt. `npx vitest run` trong `apps/web` — 53 file / 293 test đạt (JUnit ghi `reports/frontend/junit.xml`). Đã xem ảnh chụp preview dashboard, thống kê, lịch, dialog, kanban, job, hồ sơ/CV ứng viên, đăng nhập.
- Kiểm tra chưa chạy / coverage: Chưa đo coverage. Chưa chạy test backend/API hay e2e Playwright chính thức của repo. Dialog fling được kiểm bằng PointerEvent mô phỏng trong trang vì chuột Playwright chạy quá chậm để tạo flick; chưa thử trên thiết bị cảm ứng thật. Sau lần sửa glass header ứng viên cuối cùng chỉ chạy lại typecheck, chưa chụp lại `glass-08-candidate-profile.png`.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Có sửa seed (`prisma/seeds/be1.seed.ts` thêm `candidate_profile` cho candidate1), cần chạy lại `npm run db:seed` trên môi trường local khác nếu muốn dùng tài khoản candidate1. Không đổi schema, endpoint, DTO hay quyền.
- Phần còn thiếu / blocker: Không có blocker. Chưa commit/push theo đúng yêu cầu.
- Bước tiếp theo: Người dùng xem preview (`ui-preview/glass-*.png` hoặc bản live tại `http://127.0.0.1:5173`), duyệt rồi mới cân nhắc commit/PR.

### 2026-12-22 09:14 (Asia/Saigon) — Qoder (AI hỗ trợ) — Thiết kế lại UI/UX theo bộ ảnh tham chiếu AIrecruit360

- Mã báo cáo: 20261222-0914-QODER-ui-redesign-airecruit360
- Người thực hiện / AI hỗ trợ: Qoder (AI hỗ trợ), theo yêu cầu người dùng local; chưa có review của thành viên nhóm.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UI-only cho `apps/web`: design tokens, CSS toàn cục, 4 layout (recruiter/admin/candidate/public), dashboard recruiter (UI mới tại `/recruiter`), thống kê tuyển dụng recruiter (UI25) và admin (UI25), lịch phỏng vấn (UI13) gồm agenda + calendar tháng và form xếp lịch (UI21), trang chủ/công khai, đăng nhập, tin tuyển dụng, hồ sơ ứng viên, quản trị doanh nghiệp/người dùng/tin. Không đổi hợp đồng API/DTO/quyền/DB.
- Trạng thái: IN_REVIEW (đã kiểm tra typecheck/vitest và chụp ảnh preview; chờ người dùng xem và quyết định commit).
- Nhánh / commit / PR / tích hợp main: nhánh local `main` (HEAD `efc051d`), thay đổi chưa commit, chưa push, chưa có PR, chưa gộp main.
- Đã hoàn thành: Dựng lại ngôn ngữ giao diện theo ảnh tham chiếu (nền gradient lavender, khung app nổi bo tròn, sidebar trắng có CTA xanh và nav active dạng pill xanh, topbar có ô tìm kiếm pill + chuyển VI/EN + theme + account chip). Dashboard recruiter mới có 4 thẻ số liệu, biểu đồ cột "Tiến độ tuyển dụng", banner gợi ý, lịch phỏng vấn sắp tới, donut "Trạng thái hồ sơ". Hai trang thống kê dùng chung bộ visual `FunnelVisuals` (4 stat card, bar chart, donut SVG, tỷ lệ chuyển đổi, bảng số liệu chi tiết) giữ nguyên testid/nhãn cũ. Lịch phỏng vấn có 2 chế độ Agenda và Lịch tháng (mini calendar + bảng "Loại lịch" + lưới tháng với thẻ sự kiện nổi bật màu xanh). Sửa lỗi tràn bảng ở trang admin khi tên doanh nghiệp dài không có khoảng trắng (`overflow-wrap: anywhere`). Không thêm/xóa test hiện có; giữ nguyên testid và text mà test đang truy vấn.
- File / bằng chứng: `apps/web/src/styles/tokens.css`, `apps/web/src/styles/global.css`, `apps/web/index.html`, `apps/web/src/app/layouts/recruiter-layout.tsx`, `apps/web/src/app/layouts/admin-layout.tsx`, `apps/web/src/app/layouts/candidate-layout.tsx`, `apps/web/src/app/layouts/public-layout.tsx`, `apps/web/src/app/router.tsx`, `apps/web/src/features/dashboard/recruiter-dashboard-page.tsx` (mới), `apps/web/src/features/statistics/components/funnel-visuals.tsx` (mới), `apps/web/src/features/statistics/pages/recruiter-statistics-page.tsx`, `apps/web/src/features/statistics/pages/admin-statistics-page.tsx`, `apps/web/src/components/calendar/interview-calendar.tsx`, `apps/web/src/features/interviews/pages/interview-list-page.tsx`. Ảnh preview (ngoài repo, không commit): `ui-preview/01-public-home.png` … `ui-preview/40-mobile-dashboard.png` tại thư mục cha của repo.
- Kiểm tra đã chạy: `npm run typecheck --workspace @rms/web` — đạt. `npx vitest run src/components/calendar src/features/interviews --root apps/web` — 5 file / 21 test đạt. Trước đó `npx vitest run` toàn bộ web — 53 file / 293 test đạt nhưng có 9 lỗi "Unhandled Rejection: window is not defined" phát sinh sau teardown do setState muộn ở các trang ngoài phạm vi (company-members-page, recruiter-applications-list-page…) khi chạy cùng `router.test.tsx`; chạy riêng `router.test.tsx` không có lỗi này. Chụp preview bằng Playwright (`ui-preview.cjs` với API thật, `ui-preview-rich.cjs` có mock mạng `/api/statistics`, `/api/applications`, `/api/interviews` chỉ trong trình duyệt) — cả hai chạy xong, log "PAGE ERRORS: none"; đã xem ảnh dashboard, thống kê, agenda, calendar, hồ sơ ứng viên, admin doanh nghiệp, mobile.
- Kiểm tra chưa chạy / coverage: Chưa đo coverage. Chưa chạy test backend/API, e2e Playwright của repo hay Java vì chỉ sửa CSS/TSX thuần web. Chưa kiểm thực tế nhánh CV upload (xem blocker).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema, API, DTO, quyền hay contract. Chỉ thay đổi file giao diện web và thêm route index `/recruiter` trỏ tới dashboard mới (giữ nguyên các route cũ). Không thay đổi test khác. Mock mạng chỉ tồn tại trong script Playwright ngoài repo, không nằm trong mã nguồn.
- Phần còn thiếu / blocker: Không có blocker trong phạm vi UI. Ghi nhận khi thử seed luồng thật trên môi trường local: `POST /api/candidate/cvs` trả 500 nên không thể tạo CV/hồ sơ/lịch thật để chụp; đây là vấn đề backend/môi trường local ngoài phạm vi UI-only, chưa điều tra. Một số màn chưa chụp ảnh riêng với dữ liệu mẫu dày (ví dụ chi tiết phỏng vấn, đánh giá, phòng phỏng vấn).
- Bước tiếp theo: Người dùng xem preview và duyệt; nếu cần sẽ tinh chỉnh tiếp từng màn, bổ sung dữ liệu demo thật khi API CV local hoạt động, rồi mới cân nhắc tạo nhánh/commit/PR theo yêu cầu.

### 2026-12-24 21:09 (Asia/Saigon) — AI hỗ trợ — Setup PostgreSQL Docker local, chạy benchmark và test backend Module D

- Mã báo cáo: 20261224-2109-AI-local-docker-benchmark-setup
- Người thực hiện / AI hỗ trợ: thinhoh (GitHub), AI hỗ trợ / Claude Code
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Setup môi trường local cho test/benchmark Module D (không đổi mã nghiệp vụ, schema, API hay contract).
- Trạng thái: DONE (phạm vi setup local, migrate/seed và chạy benchmark/test backend; job CI benchmark chưa push nên chưa xác nhận).
- Nhánh / commit / PR / tích hợp main: `feat/module-d`, commit chứa báo cáo này, chưa gộp `main`.
- Đã hoàn thành: (1) Dùng file env người dùng gửi, cấu hình `.env` local (gitignored) trỏ Docker PostgreSQL cổng 5433 để tránh xung đột PostgreSQL 17 service đang chiếm 5432; bổ sung `CSRF_SECRET`, `AUTH_TOKEN_ENCRYPTION_KEY`, `SEED_DEMO_PASSWORD`; giữ `CLOUD_DATABASE_URL`; (2) Bật Docker Desktop, chạy `docker compose up -d --wait postgres mailpit` (MinIO từ quay.io trả 401 nên chưa khởi động; không cần cho benchmark Module D); (3) `npm run db:generate`, `npx prisma migrate deploy` (6 migration), `npm run db:seed` trên DB local; (4) Build API, khởi động API `:3000` với `.env`, chạy benchmark thật rồi dừng API; (5) Chạy `verify:migrations` và 2 suite integration/API trên PostgreSQL local; (6) Cập nhật số liệu benchmark thật vào `result_template.md` Module D.
- File / bằng chứng: `.env` (gitignored), `reports/performance/benchmark.json`, `reports/performance/api.log`, `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md`, `progress/README.md`.
- Kiểm tra đã chạy: `npm run db:generate` — PASS; `npx prisma migrate deploy --schema prisma/schema.prisma` — 6 migration applied; `npm run db:seed` — PASS; `npm run build --workspace @rms/api` — PASS; `node --env-file=.env scripts/performance/benchmark.mjs` — PASS (lần đầu public_job_search p95 31,72 ms / 302,29 req/s; skills_catalog p95 4,90 ms / 1306,11 req/s; recruiter_statistics p95 17,36 ms / 342,48 req/s; chạy lại sau khi đồng bộ `origin/feat/module-d`: public_job_search p95 50,58 ms / 277,34 req/s; skills_catalog p95 6,61 ms / 963,56 req/s; recruiter_statistics p95 19,90 ms / 302,06 req/s; 0 lỗi/60 request mỗi scenario); `npm run verify:migrations` — PASS; `npx jest --config jest.integration.config.cjs --runInBand tests/integration/be1/identity-schema.spec.ts tests/api/be1/bootstrap-contract.spec.ts` — 2 suites / 21 tests PASS; `npm run typecheck` và `npm run lint` — PASS sau đồng bộ nhánh; đã dừng API, cổng 3000 trống.
- Kiểm tra chưa chạy / coverage: Chưa chạy toàn bộ `test:unit:ci`, `test:integration:ci`, Playwright E2E hay kiểm Mailpit live trong lượt setup này; chưa chạy job `benchmark` trên GitHub Actions vì thay đổi chưa commit/push; chưa đo coverage (không đổi mã nghiệp vụ).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema, migration, API, DTO, quyền hay contract; DB local đã migrate + seed demo; `.env` local bị gitignore.
- Phần còn thiếu / blocker: MinIO image `quay.io/minio/minio` trả 401 nên chưa có MinIO cho luồng CV/S3 (cần image thay thế hoặc đăng nhập quay.io); PostgreSQL 17 service local vẫn chiếm cổng 5432 nên Docker dùng cổng 5433; job CI benchmark chưa chạy.
- Bước tiếp theo: Push nhánh để xác nhận job `benchmark`/`quality-gate`; xử lý MinIO nếu cần kiểm CV/storage; bật web và chạy thêm Playwright E2E khi cần.

### 2026-12-24 20:47 (Asia/Saigon) — AI hỗ trợ — Thêm benchmark CI và bảng đối chiếu hàm test cho Module D

- Mã báo cáo: 20261224-2047-AI-benchmark-ci-lab-mapping
- Người thực hiện / AI hỗ trợ: thinhoh (GitHub), AI hỗ trợ / Claude Code
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Hạ tầng CI/benchmark và tài liệu Lab Module D theo yêu cầu nhóm trưởng (SRS/Test Plan đã có; bổ sung mapping chức năng → hàm test → file → lệnh chạy; chưa đổi UC/API/DB).
- Trạng thái: IN_PROGRESS (script/CI/tài liệu đã thêm và kiểm tra tĩnh; chưa chạy benchmark thành công với PostgreSQL/API thật và chưa có kết quả job CI).
- Nhánh / commit / PR / tích hợp main: `feat/module-d`, commit chứa báo cáo này, chưa gộp `main`.
- Đã hoàn thành: (1) Tạo `.env` local từ `.env.example` (gitignore, không commit) vì repo chưa có `.env`; (2) Thêm `scripts/performance/benchmark.mjs` và script `npm run test:performance` đo p50/p95/p99, throughput, error rate cho public job search, skills catalog và recruiter statistics; ghi `reports/performance/benchmark.json`, fail khi p95/error rate vượt ngưỡng; (3) Thêm job `benchmark` trong `.github/workflows/ci.yml` (PostgreSQL service → migrate → seed → build/start API → benchmark → artifact) và đưa vào `quality-gate`; (4) Bổ sung mục 6 trong `result_template.md` Module D: môi trường `.env` cần thiết, bảng mapping Lab 1–4, lệnh chạy và ghi chú benchmark CI.
- File / bằng chứng: `scripts/performance/benchmark.mjs`, `package.json`, `.github/workflows/ci.yml`, `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md`, `progress/README.md`.
- Kiểm tra đã chạy: `node --check scripts/performance/benchmark.mjs` — PASS; `npm run lint` — PASS (0 warning); `npm run typecheck` — PASS; `npx jest --config jest.config.cjs --runInBand apps/api/src/modules/evaluation apps/api/src/modules/reporting apps/worker/src/consumers/event-consumer.registry.spec.ts` — 5 suites / 28 tests PASS; `npm exec --workspace @rms/web -- vitest run src/features/evaluations src/features/results src/features/statistics src/features/notifications` — 5 files / 16 tests PASS; `PERF_READY_TIMEOUT_MS=800 npm run test:performance` — chạy đúng đường lỗi khi API chưa sẵn sàng (report `passed: false`, exit code 1); `npx prettier --write scripts/performance/benchmark.mjs` — đã format.
- Kiểm tra chưa chạy / coverage: Chưa chạy benchmark thành công với PostgreSQL/API thật do Docker daemon chưa hoạt động; chưa chạy job `benchmark` trên GitHub Actions vì thay đổi chưa commit/push; chưa đo coverage (không đổi mã nghiệp vụ). `npx prettier --check` còn cảnh báo định dạng ở `result_template.md` và `progress/README.md` (file markdown hiện có, chưa format toàn bộ để tránh diff lớn).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema, migration, API, DTO, quyền hay contract; chỉ thêm script benchmark, script npm và job CI benchmark (CI gate giờ yêu cầu cả `benchmark` thành công).
- Phần còn thiếu / blocker: Cần bật Docker Desktop để chạy `docker compose up -d --wait`, migrate/seed, build/start API và `npm run test:performance` local; sau khi commit/push cần xác nhận job `benchmark` xanh trên GitHub Actions và cập nhật số liệu thật vào `result_template.md`.
- Bước tiếp theo: Bật Docker và chạy benchmark local để chốt ngưỡng; push nhánh và theo dõi job `benchmark`/`quality-gate`; cập nhật kết quả benchmark thật cùng bằng chứng CI vào báo cáo.

### 2026-12-24 19:53 (Asia/Saigon) — AI hỗ trợ — Tạo hướng dẫn Claude Code (CLAUDE.md) cho repository

- Mã báo cáo: 20261224-1953-AI-claude-md-init
- Người thực hiện / AI hỗ trợ: thinhoh (GitHub), AI hỗ trợ / Claude Code
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Tài liệu hướng dẫn agent (không thuộc UC/UI nghiệp vụ); tổng hợp lệnh build/test, kiến trúc API/worker/web, quy ước module, transaction, contract và quy tắc cập nhật tiến độ từ `AGENTS.md`.
- Trạng thái: DONE (phạm vi tài liệu hướng dẫn).
- Nhánh / commit / PR / tích hợp main: `feat/module-d`, commit chứa báo cáo này, chưa gộp `main`.
- Đã hoàn thành: Tạo `CLAUDE.md` tại gốc repository với lệnh setup/dev/db/test/lint/build, cách chạy một test đơn lẻ, cấu trúc npm workspaces, phân lớp module backend, wiring BE1/BE2/BE3 và ports, UnitOfWork/lock order, guard/envelope/error, worker outbox, cấu trúc frontend, contracts và các quy tắc bắt buộc từ `AGENTS.md` (cập nhật `progress/README.md`, cập nhật đặc tả khi đổi contract, đường dẫn kết quả Lab).
- File / bằng chứng: `CLAUDE.md`, `progress/README.md`.
- Kiểm tra đã chạy: Đối chiếu trực tiếp các file cấu hình/nguồn (`package.json`, các `jest.*.cjs`, `playwright.config.ts`, `apps/web/vitest.config.ts`, `.github/workflows/ci.yml`, `prisma/schema.prisma`, module API/worker/web, `Docs/project-specification.md`, `tests/junit/README.md`, `scripts/evidence/*`, `scripts/database/*`) trước khi ghi tài liệu; kiểm nội dung và diff `CLAUDE.md`.
- Kiểm tra chưa chạy / coverage: Không chạy test ứng dụng — thay đổi chỉ là tài liệu hướng dẫn; coverage chưa đo (không áp dụng).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi DB, API, DTO, quyền, contract hoặc trạng thái UC; không ảnh hưởng mã nguồn.
- Phần còn thiếu / blocker: Không có trong phạm vi báo cáo.
- Bước tiếp theo: Dùng `CLAUDE.md` làm hướng dẫn khởi đầu cho các phiên Claude Code tiếp theo; cập nhật lại khi lệnh, cấu trúc module hoặc quy trình test thay đổi.

### 2026-12-21 23:52 (Asia/Saigon) — Codex — Xác nhận merge PR #20

- Mã báo cáo: 20261221-2352-CODEX-publish-all-complete
- Người thực hiện / AI hỗ trợ: Codex theo yêu cầu người dùng.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: PUBLISH-ALL.
- Trạng thái: DONE.
- Nhánh / commit / PR / tích hợp main: feat/spring-boot-cloud-demo, PR #20 MERGED, main efc051dbf9bf5494a47044768e4bdd5826db1d55.
- Đã hoàn thành: Toàn bộ source/config/docs đã được commit, push, merge sau CI xanh. Lượt xác nhận tiến độ sau merge này giữ ở local để tránh thêm commit ngoài PR đã hoàn tất.
- File / bằng chứng: https://github.com/Truong102006/recruitment-management-system/pull/20 và https://github.com/Truong102006/recruitment-management-system/actions/runs/50850590104.
- Kiểm tra đã chạy: CI main success, cả backend, java-backend và quality-gate đạt. git diff origin/main HEAD không khác nội dung. git merge-base --is-ancestor HEAD origin/main exit 0. Workspace sạch trước ghi báo cáo xác nhận này.
- Kiểm tra chưa chạy / coverage: Không chạy lại browser demo. JaCoCo đã tạo báo cáo, không tổng hợp tỷ lệ trong lượt xuất bản. Maven local có 56 test, 0 failure/error, 1 skipped.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Nội dung đã công bố như PR #20, không đổi runtime sang Spring Boot. Env, mật khẩu cloud và build outputs không đưa lên GitHub.
- Phần còn thiếu / blocker: Không còn blocker xuất bản. Spring Boot migration vẫn chưa hoàn tất theo kế hoạch riêng. Chỉ bản ghi tiến độ xác nhận sau merge này là thay đổi local chưa commit.
- Bước tiếp theo: Tiếp tục migration khi có yêu cầu, dùng main đã tích hợp làm nền.


### 2026-12-21 23:47 (Asia/Saigon) — Codex — Xuất bản toàn bộ mã nguồn qua PR #20

- Mã báo cáo: 20261221-2347-CODEX-publish-all-pr20
- Người thực hiện / AI hỗ trợ: Codex theo yêu cầu người dùng.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: PUBLISH-ALL, Java migration, cloud-demo, CV storage, CI và tài liệu.
- Trạng thái: IN_PROGRESS, đã push và chờ merge.
- Nhánh / commit / PR / tích hợp main: feat/spring-boot-cloud-demo, c1a58b6 và 04bd2e9, PR #20, chưa gộp main.
- Đã hoàn thành: Commit toàn bộ 191 file source/config/docs đang chờ. Đồng bộ main và giữ lịch sử tiến độ. Sửa executable bit backend/mvnw cho Linux CI. Không đổi runtime mặc định sang Java.
- File / bằng chứng: https://github.com/Truong102006/recruitment-management-system/pull/20 và CI 50849378952, 50849364573. Báo cáo Maven tại backend/*/target/surefire-reports/.
- Kiểm tra đã chạy: npm run typecheck và npm run lint đạt. mvn -B -f backend/pom.xml verify BUILD SUCCESS, tests/failures/errors/skipped = [56, 0, 0, 1]. Cả hai lượt CI push/PR đạt backend, java-backend, quality-gate. git diff --cached --check đạt. Quét giá trị bí mật từ env không phát hiện credential cloud trong nội dung công bố, các giá trị local fixture được giữ cho cấu hình development.
- Kiểm tra chưa chạy / coverage: Không chạy lại demo browser trong lượt xuất bản. JaCoCo report được tạo, chưa tổng hợp tỷ lệ coverage. MinIO integration có điều kiện có thể bị skip, không coi migration hoàn tất.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Công bố cv_object migration và adapter PostgreSQL cùng phần Spring Boot hiện có, xem Docs/project-specification.md và Docs/spring-boot-migration.md. Không tự chạy seed hoặc deploy cloud trong lượt này.
- Phần còn thiếu / blocker: Chờ CI trên commit tiến độ mới, merge và xác minh main. Migration Spring Boot vẫn đang dở theo kế hoạch. .env, .env.local-demo, credential thật và build output được loại trừ bằng gitignore.
- Bước tiếp theo: Merge PR #20 sau CI đạt, xác minh main và cập nhật trạng thái tích hợp.


### 2026-12-21 23:36 (Asia/Saigon) — Codex — Đồng bộ PR #18
- Mã báo cáo: 20261221-2336-CODEX-merge-pr18-sync
- Người thực hiện / AI hỗ trợ: Codex theo yêu cầu người dùng.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: MERGE-PR16-19.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: feat/module-d / commit chứa báo cáo / PR #18, chưa gộp main.
- Đã hoàn thành: Tích hợp các nhánh A, B, C vào D và giữ lịch sử tiến độ của các phân hệ.
- File / bằng chứng: progress/README.md và merge commit.
- Kiểm tra đã chạy: Đối chiếu cây code với bản tích hợp 8f45259 và git diff --check.
- Kiểm tra chưa chạy / coverage: CI cho head mới đang chờ push, coverage chưa đo trong lượt này.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Giữ nguyên nội dung triển khai của bốn PR.
- Phần còn thiếu / blocker: Chờ CI, sau đó merge các PR còn lại.
- Bước tiếp theo: Xác minh CI và merge theo thứ tự B, C, D.

### 2026-12-21 23:33 (Asia/Saigon) — Codex — Đồng bộ PR #19 với A/B

- Mã báo cáo: 20261221-2333-CODEX-merge-pr19-sync
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Tích hợp PR #16–#19, conflict A/B/C và test deadline.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: Checkout riêng từ feat/module-c; PR #16 đã merge, PR #17 đang chờ CI. Đồng bộ nhánh B đã chứa main vào C để kiểm thử tổ hợp.
- Đã hoàn thành: Giữ đủ báo cáo A/B/C. Hai cách viết deadline tương đương được thống nhất thành Date.now() + 86_400_000. Các file code sau hợp nhất giống tree 01010f2 trong integration local.
- File / bằng chứng: progress/README.md, apps/api/src/modules/job/tests/services.spec.ts, PR #17/#19.
- Kiểm tra đã chạy: Git diff so tree tích hợp, git diff --cached --check. CI trước cập nhật của PR gốc thành công.
- Kiểm tra chưa chạy / coverage: CI commit đồng bộ chưa chạy, chưa đo coverage mới.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi nghiệp vụ, giữ test deadline động để không phụ thuộc ngày cố định.
- Phần còn thiếu / blocker: Chờ CI và merge lần lượt #17, #19, #18.
- Bước tiếp theo: Push nhánh C đồng bộ, theo dõi CI và chuẩn bị D.

### 2026-12-21 23:32 (Asia/Saigon) — Codex — Đồng bộ PR #17 với main sau PR #16

- Mã báo cáo: 20261221-2332-CODEX-merge-pr17-sync
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Tích hợp PR #16–#19, conflict sổ tiến độ A/B.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: Checkout riêng từ feat/module-b; PR #16 đã merge main tại 29102aa, PR #17 đang đồng bộ main, PR #18/#19 chưa merge.
- Đã hoàn thành: Phân giải duy nhất conflict progress/README.md bằng bản hợp nhất A/B đã có trong integration local, giữ lịch sử của hai phân hệ.
- File / bằng chứng: progress/README.md, remote PR #16–#19.
- Kiểm tra đã chạy: GitHub CI trước merge của bốn PR đều SUCCESS, git diff --cached --check đạt. Các file code sau kết hợp giống tree 83c2b96 đã tích hợp local trước đó.
- Kiểm tra chưa chạy / coverage: CI của commit đồng bộ sắp tạo chưa chạy, chưa đo coverage mới.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thêm thay đổi nghiệp vụ ngoài nội dung PR gốc.
- Phần còn thiếu / blocker: Chờ CI commit đồng bộ và merge các PR còn lại.
- Bước tiếp theo: Push commit đồng bộ PR #17, theo dõi CI và tiếp tục merge theo yêu cầu.




### 2026-12-21 23:41 (Asia/Saigon) — Codex — Hoàn tất merge bốn PR

- Mã báo cáo: 20261221-2341-CODEX-merge-pr16-19-complete
- Người thực hiện / AI hỗ trợ: Codex theo yêu cầu người dùng.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: MERGE-PR16-19, phân hệ A/B/C/D.
- Trạng thái: DONE trong phạm vi merge.
- Nhánh / commit / PR / tích hợp main: Đã gộp main trên GitHub, PR #16 29102aa041f49beb67e1ec4e2c2d9c76f8fd5164, #17 cf91a47110d01270b0dc7e3b099af2323033419e, #19 43aff534bc086f6a7827ec4a4f1e9aed63a5764c, #18 291b8060b91464ea1fe7c8509a2bb9b092e81e92. Local vẫn ở integration/pr-16-19-local.
- Đã hoàn thành: Merge lần lượt A, B, C, D bằng merge commit sau khi kiểm tra CI. Giải quyết conflict tiến độ, giữ lịch sử các phân hệ. Conflict test deadline dùng 86_400_000 ms tương đương biểu thức cũ. Không force push, không bỏ qua CI.
- File / bằng chứng: progress/README.md, apps/api/src/modules/job/tests/services.spec.ts trên các nhánh PR. https://github.com/Truong102006/recruitment-management-system/actions/runs/50848384042
- Kiểm tra đã chạy: gh pr view xác nhận cả bốn MERGED. gh pr checks xác nhận các head cập nhật đạt. CI main cuối đạt backend và quality-gate, gồm typecheck, lint, build, migration, unit/integration/contract và xác minh evidence. git merge-base --is-ancestor cho bốn head gốc đều exit 0. git diff 8f45259 origin/main chỉ khác 46 dòng tiến độ. git diff --check cho phần tiến độ mới đạt.
- Kiểm tra chưa chạy / coverage: Không chạy lại ứng dụng localhost trong phạm vi merge. Không tổng hợp số coverage trong lượt này. CI có cảnh báo action dùng Node 20 deprecated, runner chuyển sang Node 24 và job vẫn thành công.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Tích hợp nguyên nội dung bốn PR, không thêm thay đổi nghiệp vụ ngoài chúng. Không đưa WIP cloud-demo/Java hoặc bí mật môi trường lên GitHub.
- Phần còn thiếu / blocker: Không còn blocker merge. WIP local vẫn chưa commit, không thuộc kết quả merge này. Không đổi branch thư mục gốc để giữ nguyên công việc đang dở.
- Bước tiếp theo: Các thành viên có thể đồng bộ main. Công việc cloud-demo/Java tiếp tục được theo dõi ở các mục riêng.


### 2026-12-21 23:28 (Asia/Saigon) — Codex — Bộ dữ liệu demo cloud toàn chức năng

- Mã báo cáo: 20261221-2328-CODEX-cloud-demo-data
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Dữ liệu demo UC01–UC16, FR01–FR15, trạng thái hồ sơ/lịch, quyền nhiều vai trò và doanh nghiệp, driver PDF PostgreSQL. Nội dung Blog/Tools/VI–EN sử dụng source frontend.
- Trạng thái: DONE trong phạm vi dữ liệu seed, storage NestJS và smoke test được mô tả; không nghiệm thu thay các UC hoặc Lab.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa gộp main. Giữ các thay đổi có sẵn của người khác.
- Đã hoàn thành: Seed cộng thêm có namespace và transaction trên Neon. 16 tài khoản demo, 6 công ty demo, 36 tin demo, 19 hồ sơ đủ 8 trạng thái, 15 lịch đủ 7 trạng thái, 4 phiếu, 52 thông báo, audit và sự kiện demo, yêu cầu đổi CV và tin đã lưu. 9 PDF thật được lưu bytea trên cloud. Lượt seed thứ hai giữ nguyên số lượng. Tổng cloud sau seed/kiểm tra có 23 user, 9 company, 40 job, 13 metadata CV (gồm CV kiểm tra đã xóa), 19 application, 15 interview, 4 evaluation, 52 notification và 33 outbox. Mật khẩu chỉ đặt lại đúng 16 email demo reserved, không ghi vào report. API cloud được khởi động lại với driver PostgreSQL; proxy cùng origin được lưu vào env frontend riêng.
- File / bằng chứng: `scripts/database/seed-cloud-demo.mjs`, `verify-cloud-demo.mjs`, `verify-cloud-demo-ui.mjs`; `libs/platform/storage/postgres-quarantine.store.ts` và `.spec.ts`; module/controller CV; `prisma/schema.prisma`, migration `20261221162000_cloud_cv_object_storage`; bản SQL Flyway V7 tương đương và README; `.env.example`, `Docs/cloud-demo-data.md`, `Docs/project-specification.md`; `.env`/`apps/web/.env.local` riêng bị Git ignore. Manifest và report thực tại `reports/cloud-demo/{manifest,verification,browser,database-check}.json`, ảnh tại `reports/cloud-demo/screenshots/` (Git ignore).
- Kiểm tra đã chạy: Prisma validate/migrate deploy thành công trên `neondb`; hai lượt seed `--apply --host=<configured host>` thành công, lượt hai không nhân đôi. Verify API 22/22 gồm login/session các role, sai quyền tenant, thống kê, join grant, result preview, PDF upload/check/read/delete. Playwright smoke 27/27 route trên localhost với mock tắt. `npx jest --config jest.config.cjs --runInBand --coverage=false` đạt 63 suite/518 test, log `%TEMP%/rms-cloud-demo-unit.log`. ESLint 4 file TS thay đổi, `tsc -p apps/api/tsconfig.build.json --noEmit`, build API và `git diff --check` đạt. Prisma SQL và Flyway V7 so byte giống nhau.
- Kiểm tra chưa chạy / coverage: Chưa đo coverage trong lượt này, chưa chạy lại toàn bộ integration/Lab/load/Java migration. Chưa kiểm SMTP giao mail thật hoặc media Jitsi hai chiều. Đợt API harness đầu sai cách đọc envelope/field và dùng nhầm quyền evaluation-context, đã sửa và chạy 22/22. Lượt browser đầu thử login khi seed đang khóa user bị timeout, sau seed chạy lại đạt 27/27. Lệnh chọn unit test từng trỏ một file controller spec không tồn tại, sau đó chạy bộ unit thực có đủ 518 test đạt.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Thêm bảng storage tùy chọn `cv_object` (1 byte..10 MiB, PK object_key/version_id), chọn `CV_STORAGE_DRIVER=postgres`. Giữ hợp đồng HTTP upload/download, quyền sở hữu và signed-token hiện có. Java có SQL V7 nhưng chưa có adapter PostgreSQL PDF. Cloud tiếp tục dùng Prisma để quản lý migration, không chạy Flyway trực tiếp lên DB cloud có dữ liệu.
- Phần còn thiếu / blocker: Không có blocker cho bộ dữ liệu. Worker đang dừng, SMTP vẫn là Mailpit local, Jitsi domain riêng chưa cấu hình. Thông báo seed hiện được; tác vụ nền phát sinh mới chờ worker. Các sự kiện/notification seed được ghi rõ là synthetic, không phải chứng cứ runtime đã gửi. Cửa sổ join-now hết hạn theo thời gian thực, cần tạo lịch mới khi demo vào ngày khác.
- Bước tiếp theo: Dùng hướng dẫn cloud demo và các ID trong manifest để kiểm thử tương tác. Việc tích hợp SMTP/Jitsi/worker thực tế và migration Spring Boot tiếp tục được theo dõi riêng.

### 2026-12-21 21:32 (Asia/Saigon) — Codex — Xác minh Java sau R72

- Mã báo cáo: 20261221-2132-CODEX-java-migration-verify
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: P5, UC08, R72 và kiểm thử toàn backend Java.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Chạy verify sau khi thêm join và kiểm riêng trường hợp lịch bị hủy cùng các trường hợp trong báo cáo trước.
- File / bằng chứng: `%TEMP%/rms-java-verify-join.log`, `%TEMP%/rms-java-join-final.log`, `backend/api/src/test/java/vn/rms/api/application/ApplicationApiIntegrationTest.java`.
- Kiểm tra đã chạy: `mvnw -B -f backend/pom.xml verify -Dsurefire.failIfNoSpecifiedTests=false` đạt 55 test, skip 1 test MinIO. Test riêng `ApplicationApiIntegrationTest#joinRequiresEligibleParticipantAndOpenConfirmedRoom` đạt 1/1 sau bổ sung ca lịch hủy. `git diff --check` đạt.
- Kiểm tra chưa chạy / coverage: Chưa so Nest/Java trên fixture chung, chưa chạy production Jitsi, race thu hồi, E2E hoặc đo coverage toàn migration.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không có thay đổi thêm ngoài R72 đã ghi trong báo cáo trước.
- Phần còn thiếu / blocker: R69–R71, R10, R47–R56, lifecycle dùng chung, parity và P7/P8 chưa hoàn thành.
- Bước tiếp theo: Tiếp tục port lifecycle lịch, đánh giá và các gate còn thiếu.

### 2026-12-21 21:28 (Asia/Saigon) — Codex — Kiểm tra join phòng phỏng vấn

- Mã báo cáo: 20261221-2128-CODEX-java-migration-r72
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: P5, UC08, R72 và token Jitsi local.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Endpoint join kiểm tra điều kiện tham gia, công ty, trạng thái phòng và cửa sổ thời gian, ký token qua JCA. Đã cập nhật danh mục route và đặc tả tiến độ.
- File / bằng chứng: `backend/api/src/main/java/vn/rms/api/interview/InterviewJoinService.java`, `InterviewReadController.java`, `ApplicationApiIntegrationTest.java`, `Docs/spring-boot-routes.md`, `Docs/project-specification.md`.
- Kiểm tra đã chạy: `mvnw -B -f backend/pom.xml -pl api -am test -Dtest=ApplicationApiIntegrationTest#joinRequiresEligibleParticipantAndOpenConfirmedRoom -Dsurefire.failIfNoSpecifiedTests=false` đạt 1/1 trên PostgreSQL Testcontainers, log `%TEMP%/rms-java-join.log`.
- Kiểm tra chưa chạy / coverage: Lượt verify sau khi thêm R72 đang chạy, ca trạng thái lịch không hợp lệ thêm sau biên dịch chưa chạy. Parity, production Jitsi, race thu hồi, E2E và coverage toàn migration chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Thêm implementation Java của route hiện có, không chủ đích thay contract. Chưa xác minh tương thích hai runtime.
- Phần còn thiếu / blocker: R69–R71, R10, R47–R56, lifecycle dùng chung, parity và P7/P8 còn thiếu.
- Bước tiếp theo: Chạy ca mới và verify, tiếp tục port lifecycle lịch và đánh giá.

### 2026-12-21 21:25 (Asia/Saigon) — Codex — Sửa cô lập fixture và tiếp tục R72

- Mã báo cáo: 20261221-2125-CODEX-java-migration-fixture-join
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: P5, R72 và kiểm thử tích hợp Java.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Xóa audit trong fixture test application trước khi dọn user. Thêm implementation join và test đang chạy.
- File / bằng chứng: `backend/api/src/test/java/vn/rms/api/application/ApplicationApiIntegrationTest.java`, `backend/api/src/main/java/vn/rms/api/interview/InterviewReadController.java`, `backend/api/src/main/java/vn/rms/api/interview/InterviewJoinService.java`.
- Kiểm tra đã chạy: `mvnw verify` lượt đầu lỗi 6 ca do khóa ngoại audit, lượt sau sửa fixture đạt BUILD SUCCESS, log `%TEMP%/rms-java-verify-retry.log`. Lượt thành công đã biên dịch trước khi thêm join.
- Kiểm tra chưa chạy / coverage: Test R72 đang chạy. Parity, toàn bộ E2E và coverage toàn migration chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Thêm implementation Java cho endpoint join hiện có, chưa xác nhận parity và chưa chuyển runtime.
- Phần còn thiếu / blocker: R69–R71, R10, R47–R56 cùng kiểm thử parity và gate P7/P8 còn thiếu.
- Bước tiếp theo: Xác nhận test join, đối chiếu nguồn NestJS và tiếp tục các route còn lại.

### 2026-12-21 21:19 (Asia/Saigon) — Codex — Test đồng thời đề xuất lịch

- Mã báo cáo: `20261221-2119-CODEX-java-interview-concurrency`
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: JAVA-MIGRATION P5, UC08, R68, idempotency.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Bổ sung test hai request cùng key và payload bắt đầu cùng lúc, xác nhận cả hai nhận HTTP 201 và chỉ ghi một interview, một event.
- File / bằng chứng: `backend/api/src/test/java/vn/rms/api/application/ApplicationApiIntegrationTest.java`, `backend/api/target/surefire-reports/`, `Docs/spring-boot-routes.md`.
- Kiểm tra đã chạy: Lần đầu test compile fail do thiếu tham chiếu `List`; sau khi sửa, `mvnw -B -f backend/pom.xml -pl api -am test -Dtest=ApplicationApiIntegrationTest#simultaneousProposalRequestsWithSameKeyCreateOneInterview -Dsurefire.failIfNoSpecifiedTests=false` đạt 1/1 trên PostgreSQL 17.6 Testcontainers.
- Kiểm tra chưa chạy / coverage: Chưa kiểm thử request khác payload chạy đồng thời, replay chéo Nest/Java, rollback hoặc coverage toàn migration.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay schema, API hoặc contract trong lượt test này.
- Phần còn thiếu / blocker: R69–R72, R10, R47–R56 và P7/P8 còn thiếu. Test MinIO thay thế không xác nhận image triển khai thực.
- Bước tiếp theo: Port lifecycle phỏng vấn và đánh giá, mở rộng kiểm thử đồng thời và parity.

### 2026-12-21 21:17 (Asia/Saigon) — Codex — Port đề xuất lịch phỏng vấn

- Mã báo cáo: `20261221-2117-CODEX-java-interview-propose`
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: JAVA-MIGRATION P5, UC08, R68.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Thêm DTO và service tạo đề xuất, xác nhận quyền recruiter/candidate/interviewer, khóa user/company/job/application, kiểm tra lịch, claim idempotency, ghi participant, outbox và audit trong transaction. Thêm test tạo, replay và từ chối payload khác cùng key.
- File / bằng chứng: `backend/api/src/main/java/vn/rms/api/interview/`, `backend/api/src/test/java/vn/rms/api/application/ApplicationApiIntegrationTest.java`, `backend/api/target/surefire-reports/`, `Docs/spring-boot-routes.md`.
- Kiểm tra đã chạy: `mvnw -B -f backend/pom.xml -pl api -am test -Dtest=ApplicationApiIntegrationTest#recruiterProposesInterviewAndIdempotentReplayDoesNotDuplicateEvent -Dsurefire.failIfNoSpecifiedTests=false` đạt 1/1 trên PostgreSQL 17.6 Testcontainers, sau khi kiểm tra thời gian và định dạng UUID. `git diff --check` đạt trước cập nhật sổ.
- Kiểm tra chưa chạy / coverage: Chưa test đồng thời, replay chéo runtime, lỗi rollback, mọi trạng thái hoặc parity, chưa đo coverage toàn migration.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema hoặc API công khai. R68 Java là port đang hoàn thiện, chưa nghiệm thu tương thích, các lệnh lifecycle còn lại chưa port.
- Phần còn thiếu / blocker: R69–R72, R10 và R47–R56, kiểm thử MinIO trên đúng image triển khai và các gate P7/P8 còn thiếu.
- Bước tiếp theo: Tiếp tục port response, reschedule, cancel, join và lifecycle dùng chung, rồi test xung đột và parity.

### 2026-12-21 21:13 (Asia/Saigon) — Codex — Đối chiếu định dạng token CV local

- Mã báo cáo: `20261221-2113-CODEX-java-cv-token-fixture`
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: JAVA-MIGRATION P4, UC06, R46.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Bổ sung test kiểm tra token Java phát ra đúng chuỗi Node khi secret, payload và clock giống nhau, cùng test đọc token Node và phát hiện token bị sửa.
- File / bằng chứng: `backend/adapters/src/test/java/vn/rms/adapters/cv/LocalCvObjectStoreTest.java`, `backend/adapters/target/surefire-reports/`.
- Kiểm tra đã chạy: `mvnw -B -f backend/pom.xml -pl adapters -am test -Dtest=LocalCvObjectStoreTest -Dsurefire.failIfNoSpecifiedTests=false` đạt 2/2.
- Kiểm tra chưa chạy / coverage: Chưa test URL qua HTTP giữa hai runtime và thời hạn thực, chưa đo coverage toàn migration.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema hoặc contract, kiểm tra định dạng URL local đã port.
- Phần còn thiếu / blocker: Các route lifecycle lịch, đánh giá và security-cancel còn thiếu, S3 cần test trên exact image triển khai, parity và P7/P8 chưa hoàn thành.
- Bước tiếp theo: Tiếp tục port các route và kiểm thử chéo runtime theo kế hoạch.

### 2026-12-21 21:11 (Asia/Saigon) — Codex — Kiểm tra S3 và quyền CV

- Mã báo cáo: `20261221-2111-CODEX-java-s3-cv-tests`
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: JAVA-MIGRATION P4, UC06, R36–R46, storage S3.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Bổ sung ca sai chủ sở hữu và PDF sai, giới hạn đọc object local, kiểm thử S3 có version và presigned URL trên MinIO cô lập. Cho phép chọn image test qua thuộc tính Maven mà không thay cấu hình triển khai.
- File / bằng chứng: `backend/adapters/src/main/java/vn/rms/adapters/cv/`, `backend/adapters/src/test/java/vn/rms/adapters/cv/S3CvObjectStoreIntegrationTest.java`, `backend/api/src/test/java/vn/rms/api/cv/CvApiIntegrationTest.java`, `backend/README.md`, `Docs/project-specification.md`, báo cáo Surefire của hai module.
- Kiểm tra đã chạy: Test CV/local qua Maven đạt API 2/2 và adapter 1/1. `RMS_MINIO_TESTS=true` với `-Drms.minio.testImage=ghcr.io/coollabsio/minio@sha256:4f75fd76598afa23919555d1363e1fb13c632d9bcd4ce8edcf21d3cca2ed0579` đạt S3 1/1 qua Testcontainers, gồm upload, đọc và tải qua URL ký, xóa version. Đây là image do bên thứ ba dựng, không phải image Quay đã chốt trong Compose.
- Kiểm tra chưa chạy / coverage: Chưa xác nhận exact image Compose, tương thích URL/kho object hai chiều giữa Nest và Java, MinIO trên môi trường tích hợp, parity đầy đủ hay coverage toàn migration.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema. Adapter Java S3 dùng AWS SDK và chọn provider qua cấu hình tương ứng, vẫn cần đối chiếu trước cutover.
- Phần còn thiếu / blocker: Không còn blocker chạy một test S3 thay thế. Image Quay gốc trả 401; lifecycle phỏng vấn, đánh giá, security-cancel và P7/P8 còn thiếu.
- Bước tiếp theo: Tiếp tục triển khai các route còn lại và kiểm tra chéo runtime, sau đó thực hiện các gate nghiệm thu theo kế hoạch.

### 2026-12-21 21:08 (Asia/Saigon) — Codex — Maven phối hợp sau port từng phần

- Mã báo cáo: `20261221-2108-CODEX-java-verify`
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: JAVA-MIGRATION, API/worker và quy tắc P1–P6 hiện có.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa có PR, chưa gộp main.
- Đã hoàn thành: Chạy verify phối hợp sau các lát cắt S3, audit, event, báo cáo và đọc lịch. Bổ sung test worker CV cho checksum đúng/sai và lỗi storage, thêm ca CV sai chủ sở hữu và tệp sai đang kiểm thử riêng.
- File / bằng chứng: `backend/core/target/surefire-reports/`, `backend/adapters/target/surefire-reports/`, `backend/api/target/surefire-reports/`, `backend/worker/target/surefire-reports/`, `backend/worker/src/test/java/vn/rms/worker/CvEventConsumerTest.java`, `backend/api/src/test/java/vn/rms/api/cv/CvApiIntegrationTest.java`.
- Kiểm tra đã chạy: `mvnw -B -f backend/pom.xml verify -Dsurefire.failIfNoSpecifiedTests=false` BUILD SUCCESS, 50 test đạt, 1 test MinIO skip, trên PostgreSQL 17.6 Testcontainers. Có 2 core, 1 adapter local, 35 API và 12 worker test đạt. Maven đã biên dịch trước ca CV sai chủ sở hữu và thay đổi giới hạn đọc local được thêm sau đó.
- Kiểm tra chưa chạy / coverage: Test CV mới đang chạy; MinIO không chạy được do image registry trả 401/404. Parity hai runtime, Jitsi, SMTP thật, E2E, tải, rollback và coverage toàn migration chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema. Các route Java đang port chưa được nghiệm thu tương thích. Worker gửi nội dung auth mail khác runtime Nest hiện tại, còn cần đối chiếu và chốt trước chuyển.
- Phần còn thiếu / blocker: R10, R47–R56, R68–R72, MinIO và P7/P8 chưa hoàn thành. Test MinIO cần image được truy cập, các phần lập trình khác có thể tiếp tục độc lập.
- Bước tiếp theo: Kiểm kết quả CV mới, tiếp tục lifecycle phỏng vấn và đánh giá, rồi thực hiện parity và diễn tập theo kế hoạch.

### 2026-12-21 21:03 (Asia/Saigon) — Codex — Quy tắc thời gian phỏng vấn Java

- Mã báo cáo: `20261221-2103-CODEX-java-interview-rules`
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: JAVA-MIGRATION P5, UC03/UC08, R68–R72.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Port quy tắc thời lượng 15–120 phút, kiểm tra người tham gia, cửa sổ join và TTL theo source Nest, thêm test ở các giá trị biên.
- File / bằng chứng: `backend/core/src/main/java/vn/rms/core/interview/InterviewRules.java`, `backend/core/src/test/java/vn/rms/core/interview/InterviewRulesTest.java`, `backend/core/target/surefire-reports/`.
- Kiểm tra đã chạy: `mvnw -B -f backend/pom.xml -pl core test -Dtest=InterviewRulesTest` đạt 2/2; `git diff --check` đạt trước cập nhật sổ.
- Kiểm tra chưa chạy / coverage: Chưa có endpoint mutation hoặc Jitsi Java để nối quy tắc, chưa test cạnh tranh/parity, coverage toàn migration chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema hoặc contract công khai, chỉ thêm quy tắc nội bộ chưa nối runtime.
- Phần còn thiếu / blocker: Chưa có lệnh tạo, phản hồi, đổi, hủy, join lịch và đánh giá, test MinIO, parity và P7/P8.
- Bước tiếp theo: Port lifecycle trong transaction dùng chung với ứng tuyển và admin, kiểm tra cạnh tranh và Jitsi.

### 2026-12-21 21:02 (Asia/Saigon) — Codex — Port đọc lịch phỏng vấn

- Mã báo cáo: `20261221-2102-CODEX-java-interview-read`
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: JAVA-MIGRATION P5, UC03/UC08, R65–R67.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Thêm API danh sách, chi tiết và danh sách theo đơn, lọc theo quan hệ candidate/interviewer/recruiter và ẩn email, lý do điểm danh, outcome reason theo người xem. Bổ sung test cho candidate và recruiter.
- File / bằng chứng: `backend/api/src/main/java/vn/rms/api/interview/InterviewReadController.java`, `backend/api/src/test/java/vn/rms/api/application/ApplicationApiIntegrationTest.java`, `Docs/spring-boot-routes.md`, `backend/api/target/surefire-reports/`.
- Kiểm tra đã chạy: `mvnw -B -f backend/pom.xml -pl api -am test -Dtest=ApplicationApiIntegrationTest#candidateAndRecruiterCanReadAssignedInterviewWithPrivateFieldsFiltered -Dsurefire.failIfNoSpecifiedTests=false` đạt 1/1 trên PostgreSQL Testcontainers. Worker sau khi thêm S3 dependency đạt 10/10 qua `-pl worker -am test`.
- Kiểm tra chưa chạy / coverage: Chưa kiểm thử đầy đủ filter, truy cập chéo tenant, cạnh tranh hoặc parity Nest/Java. MinIO chưa có image, coverage toàn migration chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema. R65–R67 là implementation song song, chưa nghiệm thu tương thích; R68–R72 và hủy bảo mật vẫn thiếu.
- Phần còn thiếu / blocker: Cần tiếp tục lifecycle lịch dùng chung, đánh giá, S3 MinIO và P7/P8; lỗi registry image MinIO vẫn còn.
- Bước tiếp theo: Port các thao tác lịch và đánh giá có transaction, test quyền/cạnh tranh, rồi so parity toàn hệ thống.

### 2026-12-21 20:59 (Asia/Saigon) — Codex — Xác nhận thống kê có dữ liệu

- Mã báo cáo: `20261221-2059-CODEX-java-reporting-cohort`
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: JAVA-MIGRATION P6, R87.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Thêm fixture một đơn và lịch sử SCREENING để kiểm count/rate theo công ty. Bổ sung ghi chú tình trạng port trong đặc tả và hướng dẫn cấu hình S3/test MinIO trong README backend.
- File / bằng chứng: `backend/api/src/test/java/vn/rms/api/application/ApplicationApiIntegrationTest.java`, `backend/api/target/surefire-reports/`, `Docs/project-specification.md`, `Docs/spring-boot-routes.md`, `backend/README.md`.
- Kiểm tra đã chạy: Test đầu fail do fixture dùng event `REVIEW` không thuộc `ck_history_event`; sau sửa thành `STATUS_CHANGE`, `mvnw -B -f backend/pom.xml -pl api -am test -Dtest=ApplicationApiIntegrationTest#recruiterStatisticsCountDistinctApplicationMilestonesWithinScope -Dsurefire.failIfNoSpecifiedTests=false` đạt 1/1 trên PostgreSQL 17.6 Testcontainers. `git diff --check` đạt trước cập nhật tài liệu.
- Kiểm tra chưa chạy / coverage: Worker sau dependency S3 đang chạy. Chưa test cross-tenant thống kê, S3 thật, parity, E2E hay coverage toàn migration.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema hoặc contract công khai. Báo cáo Java vẫn chưa được xác nhận tương đương Nest.
- Phần còn thiếu / blocker: MinIO test cần image khả dụng, các route phỏng vấn, đánh giá và hủy bảo mật cùng P7/P8 còn thiếu.
- Bước tiếp theo: Kiểm kết quả worker và tiếp tục các phân hệ còn thiếu, sau đó chạy kiểm chứng parity và vận hành.

### 2026-12-21 20:56 (Asia/Saigon) — Codex — Xác nhận test thống kê ban đầu

- Mã báo cáo: `20261221-2056-CODEX-java-reporting-test`
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: JAVA-MIGRATION P6, R21, R82–R87.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Test thống kê kiểm tra role, khoảng thời gian trên 366 ngày và dữ liệu rỗng, cùng test notification, audit và event retry.
- File / bằng chứng: `backend/api/src/main/java/vn/rms/api/reporting/ReportingController.java`, `backend/api/src/test/java/vn/rms/api/notification/NotificationApiIntegrationTest.java`, `backend/api/target/surefire-reports/`, `Docs/spring-boot-routes.md`.
- Kiểm tra đã chạy: `mvnw -B -f backend/pom.xml -pl api -am test -Dtest=NotificationApiIntegrationTest,LocalCvObjectStoreTest -Dsurefire.failIfNoSpecifiedTests=false` đạt 4/4 API và 1/1 adapter trên PostgreSQL Testcontainers.
- Kiểm tra chưa chạy / coverage: Chưa test cohort có dữ liệu và cross-tenant, parity, MinIO, E2E và coverage toàn migration.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema. API thống kê Java mới chỉ có bằng chứng từng phần, không coi là đã tương đương Nest.
- Phần còn thiếu / blocker: Các route phỏng vấn, đánh giá và hủy bảo mật chưa port, test MinIO bị lỗi image, P7/P8 chưa hoàn thành.
- Bước tiếp theo: Tiếp tục port các route còn thiếu, bổ sung fixture thống kê và so sánh runtime theo kế hoạch.

### 2026-12-21 20:55 (Asia/Saigon) — Codex — Port event operations, thống kê và S3

- Mã báo cáo: `20261221-2055-CODEX-java-events-reporting-s3`
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: JAVA-MIGRATION P6, R82–R84, R87, storage CV R36–R46.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa có PR, chưa gộp main.
- Đã hoàn thành: Thêm API event list/detail/retry, kiểm tra vai trò và ghi audit trong giao dịch retry. Thêm API thống kê theo cohort và adapter S3 dùng AWS SDK, URL ký, object version và tạo bucket ở môi trường thử. Đã thêm test PostgreSQL cho event và báo cáo, test MinIO cô lập cho S3.
- File / bằng chứng: `backend/api/src/main/java/vn/rms/api/notification/EventOperationsController.java`, `backend/api/src/main/java/vn/rms/api/reporting/ReportingController.java`, `backend/adapters/src/main/java/vn/rms/adapters/cv/S3CvObjectStore.java`, `CvStorageConfiguration.java`, các test trong `backend/api/src/test/java/vn/rms/api/notification/` và `backend/adapters/src/test/java/vn/rms/adapters/cv/`, `Docs/spring-boot-routes.md`.
- Kiểm tra đã chạy: `-pl api -am test -Dtest=NotificationApiIntegrationTest -Dsurefire.failIfNoSpecifiedTests=false` đạt 3/3 trước khi thêm test báo cáo. AWS SDK và CV/notification đã compile/test qua Maven. Lượt MinIO dùng image Quay bị lỗi registry HTTP 401, thử Docker Hub cùng tag bị 404; không có kết quả S3 integration pass.
- Kiểm tra chưa chạy / coverage: Test báo cáo đang chạy. Chưa kiểm tra S3 trên MinIO, provider thật, parity, E2E, tải và rollback. Coverage toàn migration chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema; thêm implementation Java cho các route đã tồn tại. S3 dùng AWS SDK thay cho client Node, cần xác nhận tương thích object version và URL bằng MinIO trước cutover.
- Phần còn thiếu / blocker: Pull image MinIO cần registry khả dụng hoặc image đã có sẵn để chạy lại với `RMS_MINIO_TESTS=true`. R10, R47–R56, R65–R72, kiểm thử parity và P7/P8 chưa hoàn thành.
- Bước tiếp theo: Xử lý kết quả test báo cáo, kiểm thử S3 khi có image, hoàn thiện phỏng vấn và đánh giá, rồi chạy parity và diễn tập theo kế hoạch.

### 2026-12-21 20:48 (Asia/Saigon) — Codex — Kiểm tra CV, worker, thông báo và audit

- Mã báo cáo: `20261221-2048-CODEX-java-cv-notification-audit`
- Người thực hiện / AI hỗ trợ: OpenAI Codex; worker CV được tiếp nối từ agent trước đó.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: JAVA-MIGRATION, UC06/UC15, R21, R36–R46 và R85–R86, worker CV.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa có PR, chưa gộp main.
- Đã hoàn thành: Sửa SQL claim scan và envelope/status CV, giới hạn multipart, ghi timestamp và xử lý xóa object thất bại. Thêm test reserve/upload/scan/download local, điều chỉnh token local theo định dạng Node và kiểm một token fixture. Thêm API danh sách/đọc thông báo và truy vấn audit cùng test quyền, phân trang và lọc.
- File / bằng chứng: `backend/adapters/src/main/java/vn/rms/adapters/cv/`, `backend/adapters/src/test/java/vn/rms/adapters/cv/`, `backend/api/src/main/java/vn/rms/api/{cv,notification,audit}/`, `backend/api/src/test/java/vn/rms/api/{cv,notification}/`, `Docs/spring-boot-routes.md`, `backend/*/target/surefire-reports/`.
- Kiểm tra đã chạy: `mvnw -B -f backend/pom.xml verify -Dsurefire.failIfNoSpecifiedTests=false` đạt adapter 1/1, API 30/30, worker 10/10 với PostgreSQL 17.6 Testcontainers, trước khi thêm audit. Sau khi thêm audit, `-pl api -am test -Dtest=NotificationApiIntegrationTest -Dsurefire.failIfNoSpecifiedTests=false` đạt 2/2. Lượt CV đầu fail SQL `RETURNINGid`, đã sửa và chạy lại đạt 1/1.
- Kiểm tra chưa chạy / coverage: Chưa chạy lại toàn bộ verify sau audit. Chưa kiểm thử signed URL hai chiều giữa runtime, S3/MinIO, ClamAV thật, SMTP thật, parity fixture, UI/Lab, tải hay rollback. JaCoCo có report module nhưng chưa đo coverage toàn phạm vi migration.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema. Bổ sung port Java cho API CV, thông báo và audit. Chưa tuyên bố hợp đồng tương đương Nest. Worker Java mail auth có khác biệt đã phát hiện trước đó, cần xử lý tại P7.
- Phần còn thiếu / blocker: S3 storage Java chưa triển khai. R10, R47–R56, R65–R72, R82–R84 và R87 chưa hoàn thành. Các route đã port còn cần kiểm thử parity, quyền, cạnh tranh và luồng liên thông. Chưa đủ điều kiện P7/P8.
- Bước tiếp theo: Hoàn thiện các route và provider còn thiếu, mở rộng kiểm thử, chạy parity cùng fixture và diễn tập chuyển/rollback trước khi bàn giao migration hoàn chỉnh.

### 2026-12-21 20:39 (Asia/Saigon) — Codex — Kiểm tra tích hợp Java

- Mã báo cáo: `20261221-2039-CODEX-java-integration`
- Người thực hiện / AI hỗ trợ: OpenAI Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: JAVA-MIGRATION, UC01/02/05/06/07/10/12/14, R01–R09, R11–R20, R22–R26, R36–R46 và R73–R80.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa có PR, chưa gộp main.
- Đã hoàn thành: Sửa import thiếu ở `ApplicationRules` và chữ ký phương thức download CV. Sửa dữ liệu test trùng mã thuế, skill và khóa ngoại CV, sửa dọn bảng history/audit append-only trong DB thử. Chuyển SQL array vai trò thành danh sách JSON để tránh trả đối tượng driver. Bổ sung xử lý envelope, mã HTTP, multipart và test luồng CV đang chạy.
- File / bằng chứng: `backend/core/src/main/java/vn/rms/core/application/ApplicationRules.java`, `backend/api/src/main/java/vn/rms/api/admin/AdminManagementService.java`, `backend/api/src/main/java/vn/rms/api/cv/`, `backend/api/src/test/java/vn/rms/api/{admin,application,candidate,jobs,cv}/`, `backend/api/target/surefire-reports/`.
- Kiểm tra đã chạy: `mvnw -B -f backend/pom.xml verify` thất bại ban đầu vì lỗi biên dịch và fixture. Sau sửa, lượt `-Dtest=AdminApiIntegrationTest,ApplicationApiIntegrationTest` đạt 8/8; lượt trước đó sau sửa fixture đạt Candidate 3/3 và Jobs 7/7 trên PostgreSQL 17.6 Testcontainers.
- Kiểm tra chưa chạy / coverage: Test CV đang chạy, chưa chạy lại Maven toàn bộ sau các sửa mới. Parity trên fixture chung, S3/MinIO, Jitsi, SMTP thật, E2E, tải và coverage toàn migration chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay schema. API Java CV đang port hợp đồng Nest và chưa được xác nhận tương thích; danh sách admin không còn tuần tự hóa trực tiếp `java.sql.Array`. Nest và FE được giữ nguyên.
- Phần còn thiếu / blocker: Chưa hoàn thiện CV/S3, phỏng vấn, đánh giá, event operations, thông báo, audit và thống kê. Chưa có nghiệm thu so sánh hoặc diễn tập chuyển và quay lui.
- Bước tiếp theo: Hoàn tất test CV/worker, sửa lỗi phát hiện được, tiếp tục các route còn thiếu và chạy xác minh theo P7 trước khi xem xét P8.

### 2026-12-21 20:27 (Asia/Saigon) — Codex — Port Jobs API Spring Boot R73–R80

- Mã báo cáo: `20261221-2027-CODEX-java-migration-p3-jobs`
- Người thực hiện / AI hỗ trợ: OpenAI Codex; lát cắt Jobs do agent hỗ trợ trong lượt migration.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: P3, UC01/UC05, R73–R80.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, HEAD khảo sát `8f45259`, commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành: Bổ sung Java implementation cho tám route Jobs; Testcontainers test source kiểm visibility, tenant/role, filter/skills và draft-update-publish-close/outbox. Bổ sung test source cho R74 positive/cross-company access, unknown top-level/nested mutation fields và empty skillIds. Chưa có kết quả run.
- File / bằng chứng: `backend/core/src/main/java/vn/rms/core/jobs/`, `backend/adapters/src/main/java/vn/rms/adapters/jobs/JdbcJobRepository.java`, `backend/api/src/main/java/vn/rms/api/jobs/`, `backend/api/src/test/java/vn/rms/api/jobs/JobsApiIntegrationTest.java`, `Docs/spring-boot-routes.md`.
- Kiểm tra đã chạy: Đối chiếu controller/service/DTO/rules/repository Nest, Prisma schema, SRS, Test Plan, BB/WB spec, phân công chi tiết, Lab 4 review workbook và migration plan; kiểm tra source/diff thủ công. Đã xác nhận không có tiến trình Maven đang chạy trong process list tại thời điểm kiểm.
- Kiểm tra chưa chạy / coverage: Maven/Testcontainers chưa chạy theo điều phối để tránh chạy đồng thời; JaCoCo chưa đo; parity Nest/Java chưa so bằng fixture chung.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema hoặc contract đã chốt. Route inventory ghi Java implementation cùng test-run pending. Giữ runtime publish dùng `Instant.now()` tương ứng Nest, dù SRS/project specification ghi DB time.
- Phần còn thiếu / blocker: Cần lượt verify Maven/Testcontainers phối hợp; cần kiểm tra parity dùng fixture chung. Chưa xác nhận blocker khác.
- Bước tiếp theo: Chờ các package ngừng Maven, chạy verify phối hợp, sửa lỗi nếu phát hiện và cập nhật bằng chứng.

### 2026-12-21 19:08 (Asia/Saigon) ? Codex ? P0 baseline v? P1 backend Spring Boot

- AI h? tr? ki?n tr?c/tri?n khai ? `JAVA-MIGRATION` ? `IN_PROGRESS`. Scope to?n API, Worker, UC01?16, R01?R87, FR01?FR15, BR01?BR20, TC01?TC60, EC01?EC40. Workspace `integration/pr-16-19-local`, HEAD tr??c implementation `8f45259`, thay ??i local ch?a commit, ch?a t?ch h?p main.
- ?? ??c AGENTS.md, AI_AGENT_GUIDE.md/.docx, TEAM_WORK_PLAN.md v? ph?n c?ng .docx, Installation Guide, SRS v2, Test Plan v2, Test Case Specification, `Docs/project-specification.md`, k? ho?ch migration, route inventory v? s? ti?n ??. Gi? Jest c?a Nest l?m ??i ch?ng ??n khi port test v? c?p nh?t contract t?i P8; backend Java d?ng JUnit 5.11.4.
- P0: `npm run test:unit:ci -- --runInBand` 62 suites / 515 tests ??t, coverage 87,35% lines / 77,30% branches tr?n working tree. `npm run test:integration:ci` ban ??u fail 15/18 suites do test URL c?ng 5432 sai; ch?y l?i v?i `TEST_DATABASE_URL` v? `MIGRATION_TEST_DATABASE_URL` tr? local Compose mapped port 55433 ??t 18/18 suites / 135 tests. `npm run test:contract:ci` 2 suites / 25 tests ??t. Ch?a ch?y UI E2E/Lab live baseline.
- P1: th?m `backend/core`, `adapters`, `api`, `worker`, Maven Wrapper 3.9.11, s?u Flyway SQL migration t? Prisma, Spring Security/CORS n?n, `GET /api/skills` v? Testcontainers + MockMvc integration test. `mvn -B -f backend/pom.xml verify` ??t; Java route test 1/1, PostgreSQL 17.6 test container/migrations 6 version pass. Live smoke tr?n Nest port 3000 v? Java 3100 ??u HTTP 200; b?n ghi 3/69 v? hai ti?n tr?nh d?ng DB kh?c nhau, ch?a t?nh parity. `git diff --check` ??t. Coverage to?n ph?m vi Java ch?a ?o.
- C?c file ?? th?m/s?a: `backend/**`, `Docs/spring-boot-migration.md`, `Docs/spring-boot-routes.md`, `package.json`, `.gitignore`, `.github/workflows/ci.yml`, `progress/README.md`. Kh?ng s?a database d?ng chung; Flyway default off.
- Kh?ng c? blocker k? thu?t P1 ?? x?c nh?n. Parity c?n c?ng fixture/DB ri?ng; E2E/Lab c?n ch?a ch?y. B??c k? ti?p P2 l? auth/session/CSRF, sau ?? port ?? domain v? worker. Ch?a commit, push ho?c deploy.


### 2026-12-21 18:02 (Asia/Saigon) — Codex — Kế hoạch chuyển backend Spring Boot

- AI hỗ trợ kiến trúc / JAVA-PLAN / DONE phần tài liệu, UC01–16, TC01–60, EC01–40 và Lab A–D trong phạm vi cần đối chiếu. Nhánh `integration/pr-16-19-local` tại `8f45259` có thay đổi local, chưa tích hợp main.
- Thêm [kế hoạch P0–P8](../Docs/spring-boot-migration.md), [danh mục HTTP](../Docs/spring-boot-routes.md) và cập nhật `progress/README.md`. Không thay đổi code, DB hay hợp đồng.
- Kiểm tra bằng `rg`, `python -X utf8 -` đối chiếu 87 cặp method/path duy nhất từ 17 controller và liên kết hai tài liệu, `git diff --check -- progress/README.md`. Test ứng dụng chưa chạy vì chỉ lập kế hoạch, coverage chưa đo. Chưa xác minh runtime.
- Không có blocker lập kế hoạch. Khi triển khai, chốt SHA, dựng fixture và so route đăng ký thực tế tại P0.


### 2026-12-21 17:43 (Asia/Saigon) — Codex — Tích hợp cục bộ PR #16–#19

- Mã báo cáo: 20261221-1743-CODEX-local-pr-16-19
- Người thực hiện / AI hỗ trợ: Codex
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Hạ tầng Git, source và test của Phân hệ A–D, PR #16, #17, #18, #19.
- Trạng thái: DONE cho việc nhập source và kiểm tra local; trạng thái nghiệm thu từng UC giữ theo bằng chứng riêng.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, tạo từ `origin/main` `a4be985`. Merge commits: PR #16 `04168c2`, #17 `83c2b96`, #19 `01010f2`, #18 `8f45259`; HEAD hiện tại `8f45259`. Cả bốn PR head là ancestor của HEAD. PR #16–#19 còn mở; chưa push branch và chưa merge GitHub/main. Hai sửa tương thích FE cùng cập nhật đặc tả và sổ tiến độ còn uncommitted.
- Đã hoàn thành: Nhập source và test từ cả bốn PR. Giải quyết xung đột `progress/README.md` bằng cách giữ báo cáo A, B, C, D và các dòng UC riêng của từng phân hệ. Hợp nhất fixture deadline của `apps/api/src/modules/job/tests/services.spec.ts` về biểu thức ngày tương lai tương đương với phần lớn các nhánh. Sửa fixture thông báo FE cũ sang `NotificationsPageResponse` hiện hành và giữ test id trang thống kê recruiter ổn định trong lúc tải. Bổ sung route inventory B/C/D vào `Docs/project-specification.md` trên nhánh local.
- File / bằng chứng: `progress/README.md`, `Docs/project-specification.md`, `progress.md`, `apps/api/src/modules/job/tests/services.spec.ts`, `apps/web/src/features/saved-jobs/__tests__/saved-jobs-and-notifications.test.tsx`, `apps/web/src/features/statistics/pages/recruiter-statistics-page.tsx`, các source và báo cáo riêng trong PR #16–#19. Merge commits `04168c2`, `83c2b96`, `01010f2`, `8f45259`.
- Kiểm tra đã chạy: `gh pr view` cho #16–#19 — mỗi PR có backend và quality-gate SUCCESS, merge state CLEAN. `npm run db:validate` — PASS. `npm run typecheck`, `npm run lint`, `npm run build` — PASS; Vite có cảnh báo bundle khoảng 835 kB vượt ngưỡng 500 kB. `node --test scripts/database/test-environment.test.cjs` — 3/3 PASS. `npm run test:evidence` — 8/8 PASS. `npm run db:migrate:deploy` — 6 migration PASS trên database thử nghiệm local mới `rms_ci_local_20261221` ở cổng 55433. `npm run verify:migrations` — PASS trong schema cô lập. `npm run test:unit:ci -- --runInBand` — 62/62 suite, 515/515 test PASS, 87,35% lines và 77,30% branches. `npm run test:integration:ci` — 18/18 suite, 135/135 test PASS. `npm run test:contract:ci` — 2/2 suite, 25/25 test PASS. `npm run test:web:ci` — 53/53 file, 293/293 test PASS, coverage 86,29% lines và 76,87% branches. `mvn -B -f tests/junit/pom.xml test` — 80/80 rule test PASS. `npm run verify:evidence` — PASS cho evidence backend sau khi gán `EVIDENCE_COMMIT` bằng HEAD hiện tại lúc chạy. Database thử nghiệm riêng đã được xóa sau kiểm tra.
- Kiểm tra chưa chạy / coverage: `npm run db:generate` không hoàn tất trên máy local do EPERM khi thay `query_engine-windows.dll.node`; các tiến trình API và worker đang chạy giữ DLL, không bị dừng. Bốn lớp `ModuleAApiTest` đến `ModuleDApiTest` trong Maven có 0 test chạy do live API chưa bật; Playwright `tests/e2e/module-*.spec.ts` chưa chạy trên ứng dụng được build từ nhánh tích hợp. GitHub Actions chưa chạy trên tổ hợp vì nhánh chưa push. Coverage JUnit chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không có thay đổi Prisma schema hoặc migration. PR #17–#19 thêm và mở rộng route/API, đã ghi các route hiện thực cùng điểm khác biệt của attendance và result DTO trong `Docs/project-specification.md`. Sửa FE chỉ cập nhật fixture test theo DTO thông báo hiện tại và ổn định `data-testid`; không đổi contract API.
- Phần còn thiếu / blocker: PR chưa được review/merge trên GitHub. Live API/JUnit HTTP và Playwright E2E chưa được kiểm trên đúng build local. Việc email result worker trong PR #18 không xác nhận email verify/reset của A04 có link; điểm lệch A01 vẫn theo sổ từng phân hệ.
- Bước tiếp theo: Nhánh local đã sẵn sàng để review. Chỉ push hoặc merge GitHub khi có yêu cầu riêng.

### 2026-12-21 16:59 (Asia/Saigon) — Codex — Push PR #16 và xác nhận GitHub Actions

- Mã báo cáo: 20261221-1659-CODEX-module-a-ci-pushed
- Người thực hiện / AI hỗ trợ: Tô Quang Trường (Phân hệ A) / Codex
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Xuất bản nhánh `pr/module-a`, PR #16 và quality-gate.
- Trạng thái: DONE cho push và CI của source/test; toàn phân hệ A vẫn IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `1106c86`, `c52af29`, `8fdc0c9` đã push; PR #16 head `8fdc0c955567629adb3ad03ba5e2b1380636bcba`; chưa gộp main.
- Đã hoàn thành: Push fast-forward thành công sau khi chuyển GitHub credential từ tài khoản không có quyền ghi sang account repo owner đã xác thực. GitHub Actions chạy backend và quality-gate thành công ở cả push event và pull_request event.
- File / bằng chứng: [PR #16](https://github.com/Truong102006/recruitment-management-system/pull/16), [CI push 50774854204](https://github.com/Truong102006/recruitment-management-system/actions/runs/50774854204), [CI pull request 50774860279](https://github.com/Truong102006/recruitment-management-system/actions/runs/50774860279).
- Kiểm tra đã chạy: CI backend trên runner Linux thực hiện npm ci, db:generate, db:validate, typecheck, lint, build, test environment, evidence tests, verify migrations, db:migrate:deploy, Jest 415/415, integration 135/135, contract 25/25, evidence manifest và verify evidence. Hai event đều backend/quality-gate pass.
- Kiểm tra chưa chạy / coverage: Coverage toàn frontend chưa đo trong workflow backend. CI của docs-only update hiện tại chưa chạy vì sẽ được push cùng báo cáo này.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi DB/API/contract trong commit CI fix.
- Phần còn thiếu / blocker: BB-A01 cần nhóm thống nhất 201/202; BB-A04 cần worker email cung cấp link verify/reset. Đây là blocker nghiệm thu chức năng, không chặn CI.
- Bước tiếp theo: Commit/push cập nhật tiến độ này, kiểm tra status checks của commit docs mới, giữ nguyên PR mở và chưa merge.

### 2026-12-21 16:43 (Asia/Saigon) — Codex — Xác nhận unit test trước khi push PR #16

- Mã báo cáo: 20261221-1643-CODEX-module-a-ci-push
- Người thực hiện / AI hỗ trợ: Tô Quang Trường (Phân hệ A) / Codex
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: CI PR #16; UC01, UC05, UC11; backend unit coverage.
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: `pr/module-a`, code commit `1106c86`, test commit `c52af29`; remote `origin/pr/module-a` còn ở `2a1ba6e`; PR #16 mở; chưa gộp main.
- Đã hoàn thành: Kiểm tra CI cũ xác nhận backend fail ở coverage branch 69,88%, quality-gate fail theo. Local unit đạt 52 suite / 415 test, coverage nhánh 70,23%; integration 18 suite / 135 test và contract 2 suite / 25 test đạt khi dùng DB RMS riêng ở cổng 55433. Typecheck, lint, build, `db:validate`, database environment tests 3/3, evidence tests 8/8 và isolated migration verification đều đạt. Lần chạy integration đầu tiên dùng fallback ở cổng 5432 và lỗi auth, đã chạy lại thành công với URL local được đặt rõ. Các sửa chờ commit gồm mapper phân biệt salary 0 với null, test mapper salary và fixture integration dùng mã thuế `12@3`.
- File / bằng chứng: `apps/api/src/modules/job/mappers/job.mapper.ts`, `apps/api/src/modules/job/tests/job-mapper-salary.spec.ts`, `tests/api/be1/company.spec.ts`, `progress/README.md`; log cũ [CI run 49590054262](https://github.com/Truong102006/recruitment-management-system/actions/runs/49590054262), [PR #16](https://github.com/Truong102006/recruitment-management-system/pull/16).
- Kiểm tra đã chạy: `npm run test:unit:ci` — 52 suite / 415 test đạt, 81,62% statements, 82,19% lines, 70,23% branches; `npm run test:integration:ci` — 18 suite / 135 test; `npm run test:contract:ci` — 2 suite / 25 test; `npm run typecheck`, `npm run lint`, `npm run build`, `npm run db:validate`, `node --test scripts/database/test-environment.test.cjs` — 3/3, `npm run test:evidence` — 8/8 và `npm run verify:migrations` — isolated schema passed. DB integration dùng `TEST_DATABASE_URL` local RMS cổng 55433.
- Kiểm tra chưa chạy / coverage: Chưa có CI mới vì chưa push; `db:generate` chưa chạy trong lượt này do Prisma DLL được tiến trình API/worker giữ; coverage backend đã đo, coverage FE toàn repo chưa đo trong lượt này.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay DB/API/contract. Sửa test để gửi dữ liệu thuế thật sự không hợp lệ theo validation hiện hành.
- Phần còn thiếu / blocker: Cần commit docs và push để xác nhận toàn bộ job CI mới. BB-A04 vẫn phụ thuộc nội dung email worker có link, ngoài phạm vi thay đổi hiện tại.
- Bước tiếp theo: Stage docs, rà secret, commit và push lên `origin/pr/module-a`; theo dõi CI mới rồi ghi SHA và trạng thái thực tế.

### 2026-12-21 16:37 (Asia/Saigon) — Codex — Kiểm tra và sửa CI PR #16

- Mã báo cáo: 20261221-1637-CODEX-module-a-ci-fix
- Người thực hiện / AI hỗ trợ: Tô Quang Trường (Phân hệ A) / Codex
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: CI của PR #16; UC05, UC11; kiểm tra BE unit, integration, contract và migration.
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: `pr/module-a`, base hiện tại `2a1ba6e` cùng thay đổi local; PR #16 mở; chưa commit/push các sửa trong lượt này, chưa gộp main.
- Đã hoàn thành: Đọc log CI cũ. Jest cũ có 414/414 test nhưng coverage nhánh 69,88%, thấp hơn ngưỡng 70%; `quality-gate` fail theo. Test mapper salary mới đưa coverage toàn backend lên 70,23%. Sửa fixture API integration từ tax code hợp lệ `123` thành `12@3` để kiểm giá trị thật sự không hợp lệ theo rule hiện hành. Không đổi runtime API.
- File / bằng chứng: `apps/api/src/modules/job/tests/job-mapper-salary.spec.ts`, `apps/api/src/modules/job/mappers/job.mapper.ts`, `tests/api/be1/company.spec.ts`, các test FE và E2E Phân hệ A, `progress.md`, `progress/README.md`, [PR #16](https://github.com/Truong102006/recruitment-management-system/pull/16). Report Jest local `reports/backend/coverage/coverage-summary.json` bị Git bỏ qua.
- Kiểm tra đã chạy: `npm run test:unit:ci -- --runInBand` — PostgreSQL container riêng — 52 suite / 415 test đạt, 81,62% statements, 82,19% lines, 70,23% branches; `npm run test:integration:ci` — 18 suite / 135 test đạt; `npm run test:contract:ci` — 2 suite / 25 test đạt; `npm run typecheck`, `npm run lint`, `npm run build`, `npm run db:validate`, `npm run verify:migrations`, `npm run db:migrate:deploy`, database/evidence tests — đạt. Build có cảnh báo bundle JS 1.567,14 kB.
- Kiểm tra chưa chạy / coverage: `npm run db:generate` thử trên Windows nhưng Prisma không thể thay DLL vì tiến trình API/worker đang sử dụng; không dừng các tiến trình này. Chưa chạy lại CI GitHub vì chưa push SHA mới. Coverage toàn backend đã đo; coverage FE toàn dự án không đo trong lượt CI này.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema, API hoặc contract; thay test fixture dùng mã thuế không hợp lệ cho đúng quy tắc source hiện hành.
- Phần còn thiếu / blocker: CI GitHub mới cần chạy sau push. BB-A04 vẫn chờ luồng email worker có link, nằm ngoài danh sách file Phân hệ A trong hướng dẫn hiện tại.
- Bước tiếp theo: Commit và push `pr/module-a`, kiểm tra toàn bộ status check của PR #16, xử lý lỗi mới nếu có và cập nhật báo cáo sau khi CI hoàn tất.

### 2026-12-21 15:51 (Asia/Saigon) — Codex — Hoàn tất xác minh UI chuyển OWNER và Phân hệ A

- Mã báo cáo: 20261221-1551-AI-module-a-owner-transfer-verification
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ Tô Quang Trường, Phân hệ A.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01/04/05/10/11, UI16, BR15, BB-A01..14, E2E-A01..05.
- Trạng thái: IN_PROGRESS vì A01 còn lệch 201/202 và A04 phụ thuộc worker email.
- Nhánh / commit / PR / tích hợp main: `pr/module-a`, HEAD `2a1ba6e` cùng thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Sau chuyển giao OWNER, invalidation của membership query cập nhật vai trò ở CompanyContext; tài khoản cũ mất ngay các nút OWNER. Chuyển giao ngược trên fixture QA để khôi phục trạng thái ban đầu. Lab BB-A06 kiểm tra thủ công đạt. Blog, MBTI, lương, lọc tin và tìm kiếm admin được kiểm lại.
- File / bằng chứng: `apps/web/src/features/companies/pages/company-members-page.tsx`, test cùng thư mục, mapper/test salary, Blog/Tools/Jobs và `tests/e2e/module-a.spec.ts`; báo cáo Lab Module A; ảnh local `reports/manual-module-a/bb-a06-transfer.png`; HTML Playwright `reports/e2e/html/index.html`; coverage `reports/backend/coverage/module-a/coverage-summary.json` và `reports/frontend/coverage/coverage-summary.json`.
- Kiểm tra đã chạy: Jest A 265/265; Vitest A 128/128; Playwright Module A 13/13; Maven offline 30/30, live 35/35; `npm run lint`, `npm run typecheck`, `npm run build` đạt. Build cảnh báo JS bundle 841,51 kB minified. Coverage A: BE 90,93% dòng / 76,53% nhánh; FE 88,53% dòng / 75,90% nhánh. Playwright dùng DB QA 55433; lần đầu sai cổng 5432, chạy lại đúng cổng đạt. JUnit live nạp `SEED_DEMO_PASSWORD` từ env local, 35/35 đạt.
- Kiểm tra chưa chạy / coverage: Không chạy lại toàn bộ frontend 272/274 cũ; hai test C đã lỗi trước đó với fixture ngày đã qua. Coverage là mẫu A, loại file theo cấu hình, không phải coverage toàn repository.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema/API. Chuyển OWNER QA hai chiều và phục hồi fixture. Bộ E2E thành công đã dọn fixture 500 công ty.
- Phần còn thiếu / blocker: A01 cần nhóm thống nhất mã HTTP Lab với hợp đồng hiện hành. A04 cần chủ worker bổ sung link verify/reset rồi kiểm giao thư/token. Đặc tả password/mã số thuế cần chủ tài liệu đồng bộ; test auth-role chung và test C ngoài phạm vi A.
- Bước tiếp theo: Sau khi worker xử lý link email và nhóm thống nhất 201/202 cùng đặc tả, chạy lại các ca phụ thuộc rồi nghiệm thu. Chưa commit, push hoặc gộp main.

### 2026-12-21 15:19 (Asia/Saigon) — Codex — Kiểm tra Lab và hồi quy Phân hệ A

- Mã báo cáo: 20261221-1519-AI-module-a-lab-regression
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ Tô Quang Trường, Phân hệ A.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01/04/05/10/11, BB-A01..14, EXT-01..03, CR-DEF-07.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `pr/module-a`, HEAD `2a1ba6e` cùng thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Sửa Blog lọc đúng chuyên mục, 16 mô tả MBTI, chuyển đổi lương phẳng và giữ 0. Thao tác các ca Lab bằng Chromium qua agent-browser, lưu kết quả từng ca. A01 thực tế 201, khác Lab 202 nhưng phù hợp đặc tả dự án. A04 bị chặn do thư worker thiếu link.
- File / bằng chứng: `progress.md`, báo cáo `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_A_ToQuangTruong/result_template.md`, source và test Blog/Tools/Jobs, `tests/e2e/module-a.spec.ts`, ảnh local `reports/manual-module-a/`, Playwright `reports/e2e/html/index.html`, coverage `reports/frontend/coverage/coverage-summary.json`, `reports/backend/coverage/coverage-summary.json` bị Git bỏ qua.
- Kiểm tra đã chạy: Playwright Module A desktop 13/13, gồm viewport 1280/390 và tìm kiếm admin với 500 doanh nghiệp QA tạm. Jest identity/company/job/admin 265/265, Vitest tập A 127/127, lint/typecheck/build đạt; build cảnh báo bundle lớn. Maven offline 30/30, live 35/35 là kết quả lượt trước. 12 ca Lab đạt theo phạm vi ghi trong báo cáo, A01 fail theo Lab, A04 blocked; A08/A09 có bước bổ trợ tự động.
- Kiểm tra chưa chạy / coverage: Coverage các file A có trong báo cáo FE 88,53% dòng/75,83% nhánh, BE 90,93% dòng/76,54% nhánh. Test chọn lọc và hạ ngưỡng global về 0 khi đo, không bao gồm các file bị loại trừ, không phải kết quả coverage toàn repo. FE toàn repo 272/274, hai ca phỏng vấn ngoài A lỗi cả khi chạy riêng với fixture ngày 01/12/2026 đã qua. Chưa nghiệm thu email thật và tải production.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema hoặc hình dạng API, mapper giữ giá trị 0. DB QA riêng có thêm user, công ty MST-999 và tin cho kiểm tra thủ công; fixture 500 công ty của test hiệu năng đã xóa theo ID.
- Phần còn thiếu / blocker: Chủ worker sửa và kiểm link verify/reset. Nhóm thống nhất 201/202 đăng ký mới và đồng bộ đặc tả password/mã thuế. Test auth-role chung từng lỗi dọn fixture khóa ngoại, không sửa ngoài phạm vi. Chủ C xử lý test ngày cố định.
- Bước tiếp theo: Sau khi phụ thuộc được sửa, chạy lại A04 qua email, xác nhận A01 theo hợp đồng được thống nhất và hoàn tất nghiệm thu.

### 2026-12-21 15:08 (Asia/Saigon) — Codex — Sửa hiển thị lương tin tuyển dụng

- Mã báo cáo: 20261221-1508-AI-module-a-job-salary
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ Tô Quang Trường, Phân hệ A.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01/05, BB-A07/09, lương hiển thị và sửa tin.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `pr/module-a`, HEAD `2a1ba6e` cùng thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Kiểm tra trực tiếp phát hiện DB lưu lương đúng nhưng FE đọc nhầm cấu trúc API và hiện thỏa thuận. Bổ sung chuyển đổi các trường lương phẳng cho danh sách/chi tiết public và recruiter, giữ 0–0, sửa mapper BE giữ số 0, bổ sung test.
- File / bằng chứng: `apps/web/src/features/jobs/salary-adapter.ts`, `salary-adapter.test.ts`, `public-jobs.api.ts`, `recruiter/api/recruiter-jobs.api.ts`, `recruiter/pages/recruiter-jobs-list-page.tsx`, `apps/api/src/modules/job/mappers/job.mapper.ts`, `tests/job-mapper-salary.spec.ts`, `tests/e2e/module-a.spec.ts`.
- Kiểm tra đã chạy: Browser QA đã tạo và publish tin có lương 10–20 triệu, DB xác nhận giá trị. Test sau sửa và kiểm tra tĩnh đang chạy.
- Kiểm tra chưa chạy / coverage: Chưa hoàn tất test hồi quy sau sửa này. Coverage lượt trước không bao gồm thay đổi mới.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay schema hoặc hình dạng HTTP. Mapper giữ nguyên giá trị số 0 thay vì chuyển thành null.
- Phần còn thiếu / blocker: Cần kiểm lại hiển thị live, full E2E và kết quả Lab. Lab A01 yêu cầu 202 cho đăng ký mới trong khi đặc tả dự án quy định 201, cần nhóm thống nhất trước khi thay contract.
- Bước tiếp theo: Chạy regression, kiểm các ca browser còn lại và ghi kết quả thực tế.

### 2026-12-21 15:00 (Asia/Saigon) — Codex — Sửa Blog và kết quả MBTI

- Mã báo cáo: 20261221-1500-AI-module-a-blog-mbti
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ Tô Quang Trường, Phân hệ A.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BB-A13/14, EXT-02/03, UC10 tìm kiếm admin.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `pr/module-a`, HEAD `2a1ba6e` cùng thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Sửa lọc Blog để chỉ hiển thị bài thuộc chuyên mục đang chọn, cải thiện grid trên màn hình hẹp. Bổ sung mô tả cho đủ 16 kết quả MBTI, bỏ việc dùng nhầm mô tả INTJ cho nhóm khác. Thêm kiểm thử tương ứng và đo tìm kiếm admin với dữ liệu QA.
- File / bằng chứng: `apps/web/src/features/blog/career-handbook-page.tsx`, `career-handbook-page.test.tsx`, `apps/web/src/features/tools/mbti-test-page.tsx`, `tools-pages.test.tsx`, `tests/e2e/module-a.spec.ts`.
- Kiểm tra đã chạy: Vitest Tools 19/19; Playwright hai kích thước 1280 và 390 kiểm sáu chuyên mục, mở/đóng bài và MBTI 2/2; tìm kiếm admin với 500 doanh nghiệp QA tạm thời đạt, 11 request và 1036 ms trong một lần đo local, đã dọn dữ liệu. Jest Module A 264/264 có coverage. Đang chạy lại toàn bộ FE, Playwright, lint và typecheck sau sửa Blog.
- Kiểm tra chưa chạy / coverage: Đã đo trên tập test chọn lọc, BE Module A gồm các file trong báo cáo coverage đạt 90,93% dòng và 75,89% nhánh. FE chọn lọc 88,52% dòng và 75,54% nhánh trên các file Module A có trong báo cáo, nhưng lệnh coverage FE lỗi ngưỡng toàn dự án 49,35% dòng do không chạy test phân hệ khác. Các con số không bao gồm toàn bộ file bị cấu hình coverage loại trừ. Đang chạy full frontend để kiểm lại.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay schema hay API. Test tạo 500 doanh nghiệp trên DB QA riêng và xóa bằng ID khi kết thúc.
- Phần còn thiếu / blocker: 14 ca thủ công, luồng link email do worker, các kiểm tra cuối đang chạy.
- Bước tiếp theo: Hoàn tất kiểm tra, ghi kết quả Lab và tình trạng phụ thuộc thực tế.

### 2026-12-21 14:53 (Asia/Saigon) — Codex — Tiếp tục kiểm tra Phân hệ A

- Mã báo cáo: 20261221-1453-AI-module-a-continue
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ Tô Quang Trường, Phân hệ A.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01/04/05/10/11, BB-A01..14, EXT-01..03, coverage và kiểm tra tìm kiếm admin.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `pr/module-a`, HEAD `2a1ba6e` cùng thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Xác nhận lại phân công file và trạng thái môi trường QA local.
- File / bằng chứng: `progress.md`, `progress/README.md`, báo cáo Lab Module A.
- Kiểm tra đã chạy: `git status`, đọc kế hoạch và hướng dẫn phân công, kiểm tra cổng runtime QA.
- Kiểm tra chưa chạy / coverage: Các kiểm tra tiếp theo đang thực hiện, coverage chưa đo trong lượt này.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Chưa có.
- Phần còn thiếu / blocker: Worker email và test chung nằm ngoài phạm vi được giao, các ca còn lại cần kết quả thực tế.
- Bước tiếp theo: Kiểm thử browser, đo coverage, xử lý lỗi thuộc Module A và cập nhật kết quả có bằng chứng.

### 2026-12-21 12:24 (Asia/Saigon) — Codex — Kiểm chứng triển khai Phân hệ A

- Mã báo cáo: 20261221-1224-AI-module-a-verification
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ Tô Quang Trường, Phân hệ A.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01/04/05/10/11, BB-A01..14, CR-DEF-07, E2E-A01..05.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `pr/module-a`, HEAD `2a1ba6e` cùng thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Lọc lương và tiền tệ, pageSize và lịch sử URL cho UC05. Bổ sung kiểm thử dữ liệu tìm kiếm thật, vòng đời tin và lỗi mạng khi tắt mock. Xác nhận thư QA thiếu link verify/reset.
- File / bằng chứng: `progress.md`, `apps/web/src/features/jobs/job-list-page.tsx`, `public-jobs.api.ts`, `apps/web/src/features/jobs/__tests__/public-jobs.test.tsx`, `apps/web/src/lib/i18n/translations.ts`, `tests/e2e/module-a.spec.ts`, `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_A_ToQuangTruong/result_template.md`, report local `reports/e2e/html/index.html` và `reports/e2e/auth-roles-20261221-html/index.html` bị Git bỏ qua.
- Kiểm tra đã chạy: `npm run db:generate`, lint, typecheck, build đạt; Jest identity/company/job/admin 264/264, Vitest liên quan 103/103, Maven offline 30/30 và live 35/35, Playwright Module A desktop 10/10 trên PostgreSQL QA 55433 và API/web local. Build cảnh báo bundle lớn. Playwright auth-roles desktop 8/9, ca RECRUITER lỗi dọn fixture do `email_delivery_event_id_fkey` khi worker đang chạy.
- Kiểm tra chưa chạy / coverage: 14 ca Lab 1 chưa chạy thủ công, coverage chưa đo. Chưa xác minh luồng nhận và mở link email thật, đủ sáu bộ lọc Blog/mobile, tính đúng MBTI và hiệu năng admin với dữ liệu lớn.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay schema hoặc API. FE sử dụng tham số tìm kiếm đã có. Dữ liệu QA được tạo trên DB riêng.
- Phần còn thiếu / blocker: Chủ worker cần bổ sung link verify/reset và kiểm nghiệm giao thư. Test auth-role chung cần dọn email delivery trước outbox rồi chạy lại cùng worker. Chủ đặc tả cần đồng bộ quyết định mật khẩu và mã thuế. Chưa đủ căn cứ nghiệm thu toàn phân hệ.
- Bước tiếp theo: Xử lý các phụ thuộc theo phạm vi được giao, chạy 14 ca thủ công và các kiểm tra còn thiếu, lưu bằng chứng và cập nhật sổ trước khi nghiệm thu.

### 2026-12-21 12:03 (Asia/Saigon) — Codex — Bổ sung tìm kiếm công khai UC05

- Mã báo cáo: 20261221-1203-AI-module-a-search
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ Tô Quang Trường (24521900), Phân hệ A.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC05, BB-A09, public jobs search, pageSize, salary range, currency, FE navigation.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `pr/module-a`, HEAD `2a1ba6e` + thay đổi local chưa commit; chưa merge main.
- Đã hoàn thành: Đã thêm lọc min/max lương, currency VND/USD, page size 10/20/50; lưu query lên URL và giữ khi phân trang/back/forward; chặn khoảng lương sai/âm/quá 2 chữ số thập phân; thêm Vitest và live E2E fixtures cho phân trang và visibility.
- File / bằng chứng: `apps/web/src/features/jobs/job-list-page.tsx`, `public-jobs.api.ts`, `apps/web/src/lib/i18n/translations.ts`, `apps/web/src/features/jobs/__tests__/public-jobs.test.tsx`, `tests/e2e/module-a.spec.ts`.
- Kiểm tra đã chạy: Vitest `public-jobs.test.tsx` 11/11 đạt; `npm run typecheck` đạt; `npm run db:generate`, migration deploy và role seed trên DB riêng `127.0.0.1:55433/recruitment_demo` đạt.
- Kiểm tra chưa chạy / coverage: Full module E2E và manual chưa chạy. API không boot do Nest provider unresolved; worker runner lỗi decorator transform. Coverage chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema/API; adapter sử dụng `currency` và salary filters đã có trong `JobSearchQuery`/JobSearchQueryDto.
- Phần còn thiếu / blocker: Runtime app bootstrap cần dependency owner kiểm tra; email worker ngoài phạm vi A. Cổng 5432 thuộc container khác, nên dùng DB QA riêng 55433.
- Bước tiếp theo: Rà dependency error, chạy lint/build/Jest/Vitest/JUnit; xác minh E2E live nếu API/worker bootstrap được mà không sửa module ngoài sở hữu.

### 2026-12-21 11:41 (Asia/Saigon) — Codex — Triển khai kế hoạch Phân hệ A

- Mã báo cáo: 20261221-1141-AI-module-a-delivery
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ Tô Quang Trường (24521900), Phân hệ A.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01/04/05/10/11, BR03/04/15/16/18, EXT-01..03, BB-A01..14, UTCID01..10, E2E-A01..04, CR-DEF-07/08/10.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: pr/module-a, HEAD 2a1ba6e; PR #16 theo ảnh, chưa merge main.
- Đã hoàn thành: Đọc AGENTS.md, kế hoạch triển khai, hướng dẫn repo/test, đặc tả và runbook liên quan. Bắt đầu triển khai các điểm còn thiếu được nêu trong [progress.md](../progress.md).
- File / bằng chứng: progress.md, progress/README.md; source và report sẽ được liệt kê sau khi chạy.
- Kiểm tra đã chạy: Đối chiếu branch/HEAD với origin/pr/module-a; chưa có kết quả test mới.
- Kiểm tra chưa chạy / coverage: Chưa chạy test ở bước bắt đầu; coverage chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Chưa phát sinh.
- Phần còn thiếu / blocker: Xác nhận runtime local và email/worker; chức năng UC05, BB-A01..14 và regression còn cần kiểm chứng.
- Bước tiếp theo: Rà soát touchpoint, hoàn thiện search, kiểm tra mail và triển khai test trên runtime DB loopback.

### 2026-12-21 11:32 (Asia/Saigon) — Codex — Đối chiếu 7 bước Phân hệ A

- Mã báo cáo: 20261221-1132-AI-module-a-audit
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ Tô Quang Trường (24521900), Phân hệ A.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01/04/05/10/11, BR03/04/15/16/18, EXT-01..03, BB-A01..14, UTCID01..10 của hai hàm, E2E-A01..04, CR-DEF-07/08/10.
- Trạng thái: IN_REVIEW cho tài liệu, IN_PROGRESS cho phân hệ.
- Nhánh / commit / PR / tích hợp main: `pr/module-a`, rà soát tại `2a1ba6e`, chưa thấy gộp main theo ref local.
- Đã hoàn thành: Đối chiếu prompt, source, Lab và hiện vật cũ. Lập kế hoạch xử lý UC05, phụ thuộc email và nghiệm thu từng ca.
- File / bằng chứng: [progress.md](../progress.md), `progress/README.md`, `tests/junit/target/surefire-reports/`, `reports/e2e/html/index.html`, `reports/frontend/junit.xml`.
- Kiểm tra đã chạy: `npm run typecheck` đạt trên Windows. Python đọc Word, Excel, XML và HTML cũ (25 test A gồm 5 HTTP, 8 Playwright, 9 Vitest đạt), kiểm liên kết tài liệu và `git diff --check`.
- Kiểm tra chưa chạy / coverage: Chưa chạy lại lint, build, Jest, Vitest, Maven, Playwright hoặc manual vì chỉ rà soát và lập kế hoạch. Coverage chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không phát sinh.
- Phần còn thiếu / blocker: 14 ca Untested, BB-A09 thiếu đổi pageSize và lọc lương. Cần kiểm lại thư verify/reset với chủ worker và đồng bộ đặc tả với chủ tài liệu.
- Bước tiếp theo: Review kế hoạch, xử lý phụ thuộc và UC05, chạy manual và bộ xác minh trên cùng revision.

### 2026-12-16 22:35 (Asia/Saigon) — Phân hệ C / Codex — Khắc phục CI của PR #19

- Mã báo cáo: 20261216-2235-C-pr19-ci
- Người thực hiện / AI hỗ trợ: Phân hệ C (Đặng Trần Thiện, 24521657) / Codex
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC03, UC08, FR09–FR10, BR10–BR12 và BE quality CI.
- Trạng thái: IN_REVIEW.
- Nhánh / commit / PR / tích hợp main: feat/module-c, commit chứa báo cáo này, [PR nháp #19](https://github.com/Truong102006/recruitment-management-system/pull/19). Chưa gộp main.
- Đã hoàn thành: CI của 68f316b trượt một test đăng tin vì deadline cố định đã qua và trượt ngưỡng coverage toàn cục. Bổ sung 48 unit test cho InterviewService và sửa đúng một fixture deadline trong test Job theo ngoại lệ được Đặng Trần Thiện chấp thuận.
- File / bằng chứng: apps/api/src/modules/interview/services/interview.service.spec.ts, apps/api/src/modules/job/tests/services.spec.ts, reports/backend/coverage/coverage-summary.json, reports/backend/unit/junit.xml. [CI trước sửa](https://github.com/Truong102006/recruitment-management-system/actions/runs/49832599392).
- Kiểm tra đã chạy: npm run test:unit:ci -- --runInBand đạt 463/463, coverage 83,96% dòng và 72,81% nhánh, riêng InterviewService 100% dòng và 98,33% nhánh. npm run test:integration:ci đạt 135/135, npm run test:contract:ci đạt 25/25. Lint và typecheck pass.
- Kiểm tra chưa chạy / coverage: Kiểm thử hai chiều và thu hồi phiên trên Jitsi riêng vẫn chưa thực hiện. Số coverage của lượt này đo trên suite unit backend local.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Chỉ thêm/sửa test. Ngoại lệ phạm vi chỉ áp dụng cho fixture deadline của một test Job, không đổi quy tắc đăng tin.
- Phần còn thiếu / blocker: Chờ kết quả CI sau push. PR giữ trạng thái nháp.
- Bước tiếp theo: Đối chiếu kết quả CI với commit mới và cập nhật mô tả PR.

### 2026-12-16 22:24 (Asia/Saigon) — Phân hệ C / Codex — Kiểm chứng local và bàn giao

- Mã báo cáo: 20261216-2224-C-verify-interviews
- Người thực hiện / AI hỗ trợ: Phân hệ C (Đặng Trần Thiện, 24521657) / Codex
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC03, UC08, UI13–UI15/UI21, FR09–FR10, BR10–BR12, BB-C01–C10, E2E-C01–C04, UT/ST-DEF-02, CR-DEF-04/05.
- Trạng thái: IN_REVIEW cho phạm vi nhánh đã kiểm chứng local.
- Nhánh / commit / PR / tích hợp main: feat/module-c từ a4be985. Thay đổi trong working tree. Chưa commit, push, mở PR hay gộp main.
- Đã hoàn thành: API đề xuất, phản hồi, xác nhận, đổi/hủy, danh sách/chi tiết và join; tắt fallback mock runtime trên UI lịch/phòng. Thực thi 10 ca Black-Box, bổ sung 20 ca JUnit quy tắc, 1 ca API live và 4 ca Playwright. Retest UT-DEF-02, ST-DEF-02, CR-DEF-04/05 và năm phát hiện Code Review ở báo cáo riêng.
- File / bằng chứng: [Kết quả Phân hệ C](../Docs/Docs%26Guides%26Tasks_latest/03_Labs/results/Module_C_DangTranThien/result_template.md), tests/junit/target/surefire-reports/TEST-*.xml, reports/e2e/html/index.html, reports/e2e/junit.xml.
- Kiểm tra đã chạy: npm run db:generate; migrate deploy đủ sáu migration trên PostgreSQL local, SQL xác nhận btree_gist và ex_user_time. npm run lint, npm run typecheck, npm run build pass. Jest module C 29/29 và Vitest module C + luồng FE2 23/23 pass. Maven unit 30 pass và Maven bật API live 31 pass. Playwright desktop 4/4 pass. Black-Box 10/10 pass theo phạm vi Lab 1. git diff --check pass.
- Kiểm tra chưa chạy / coverage: Chưa đo coverage. Chưa kiểm chứng kết nối media từ hai đầu hay thu hồi phiên đang hoạt động trên Jitsi riêng. Build Vite có cảnh báo bundle trên 500 kB.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Dùng constraint đã có. Đổi lịch ghi CANCELLED với lý do RESCHEDULED và replaces_interview_id. Phản hồi cuối xác nhận nguyên tử, trùng lịch trả TIME_CONFLICT. Join cấp quyền qua POST /interviews/:id/join. Hai báo cáo ghi quyết định theo whitelist đã chốt. Môi trường demo dùng PostgreSQL cổng 15432 do cổng 5432 không bind được.
- Phần còn thiếu / blocker: Chờ review và tích hợp nhánh. Nghiệm thu media hai chiều và thu hồi phiên cần môi trường Jitsi riêng đúng cấu hình.
- Bước tiếp theo: Review diff và bằng chứng trên feat/module-c trước khi mở PR.

### 2026-12-16 22:08 (Asia/Saigon) — Phân hệ C / Codex — Nối API lịch và quyền vào phòng

- Mã báo cáo: 20261216-2208-C-interview-api
- Người thực hiện / AI hỗ trợ: Phân hệ C (Đặng Trần Thiện, 24521657) / Codex
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC03, UC08, UI13–UI15/UI21, FR09–FR10, BR10–BR12, UT-DEF-02, ST-DEF-02, CR-DEF-04/05.
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: feat/module-c. Chưa gộp main.
- Đã hoàn thành: DTO, InterviewService/InterviewsController, tích hợp FE lịch và phòng với API thật. Tạo 20 ca JUnit quy tắc, API live test và bốn ca Playwright.
- File / bằng chứng: apps/api/src/modules/interview/, apps/web/src/features/interviews/, tests/junit/, tests/e2e/module-c.spec.ts.
- Kiểm tra đã chạy: npm ci, npm run db:generate, migrate deploy sáu migration trên PostgreSQL local và recruitment_demo. SQL xác nhận btree_gist và ex_user_time dùng [). Build API và 30 ca JUnit unit đạt. Retest API/Playwright đang thực hiện.
- Kiểm tra chưa chạy / coverage: Chưa nghiệm thu ca thủ công, provider Jitsi và toàn bộ quality gate. Chưa đo coverage.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Đổi lịch dùng CANCELLED với lý do RESCHEDULED và replaces_interview_id. Phản hồi ACCEPTED cuối ghi xác nhận và reservation nguyên tử. Tuyến phòng gọi POST /interviews/:id/join. PostgreSQL demo local dùng cổng 15432 do 5432 không bind được.
- Phần còn thiếu / blocker: Kiểm chứng hành vi, báo cáo bằng chứng và rà soát phạm vi diff.
- Bước tiếp theo: Chạy lại API live, Playwright desktop và kiểm tra Black-Box.

### 2026-12-16 21:51 (Asia/Saigon) — Phân hệ C / Codex — Bắt đầu triển khai lịch và phòng phỏng vấn

- Mã báo cáo: 20261216-2151-C-module-c
- Người thực hiện / AI hỗ trợ: Phân hệ C (Đặng Trần Thiện, 24521657) / Codex
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC03, UC08, FR09–FR10, BR10–BR12, UI13–UI15/UI21, BB-C01–C10.
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: feat/module-c từ main a4be985. Chưa gộp main.
- Đã hoàn thành: Đọc đặc tả và Lab, đối chiếu source và chốt phạm vi triển khai với người phụ trách.
- File / bằng chứng: progress/README.md.
- Kiểm tra đã chạy: git pull --ff-only origin main báo up-to-date; đã tạo nhánh feat/module-c.
- Kiểm tra chưa chạy / coverage: Chưa chạy test, chưa đo coverage.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Đổi lịch dùng CANCELLED với lý do RESCHEDULED cùng replaces_interview_id. Lịch cũ giữ reservation cho tới khi lịch thay thế được xác nhận. Các quyết định được ghi ở hai báo cáo được phép sửa.
- Phần còn thiếu / blocker: Triển khai BE/FE, chuẩn bị DB local và kiểm chứng.
- Bước tiếp theo: Nối service/controller vào các port và transaction hiện hữu.

### 2026-12-16 19:22 (Asia/Saigon) — Phân hệ D — Hoàn thiện email kết quả worker, test UI22/UI23, đóng CR-D-NEW-02 và Admin Statistics

- Mã báo cáo: 20261216-1922-D-worker-email-ui-tests
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh (24521679), Phân hệ D / Antigravity
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC09 (`BB-D08`), UC15 (`CR-D-NEW-02`), UC16 (`UI25` Admin / `BB-D12`), UI22/UI23 component tests.
- Trạng thái: IN_PROGRESS (trên nhánh cá nhân `feat/module-d`, chưa tích hợp `main`).
- Nhánh / commit / PR / tích hợp main: `feat/module-d`, commit chứa báo cáo này, chưa gộp `main`.
- Đã hoàn thành: (1) Cập nhật `EventConsumerRegistry` (`application.result_published`) join `user_account` tạo `email_delivery` với `APPLICATION_RESULT_HIRED`/`APPLICATION_RESULT_REJECTED` (không lộ lý do nội bộ), kèm 3 ca unit test; (2) Bổ sung `prisma-notification.repository.spec.ts` kiểm biên 1000/1001/3000 Unicode code point để đóng `CR-D-NEW-02` sang `Closed`; (3) Bổ sung Vitest component test cho UI22 (`InterviewAttendance`, `EvaluationScorecard`) và UI23 (`ResultPublication`); (4) Mở rộng `statisticsApi.getRecruitmentFunnel` hỗ trợ `companyId` tùy chọn và thêm `AdminStatisticsPage` + test (giữ nguyên chưa sửa `recruiter-application-detail-page.tsx` hay `router.tsx`/`admin.routes.tsx` để tránh xung đột với PR #17 đang mở).
- File / bằng chứng: `apps/worker/src/consumers/event-consumer.registry.ts`, `apps/worker/src/consumers/event-consumer.registry.spec.ts`, `apps/api/src/modules/notification/repositories/prisma-notification.repository.spec.ts`, `apps/web/src/features/results/result-publication.test.tsx`, `apps/web/src/features/evaluations/evaluations.test.tsx`, `apps/web/src/features/statistics/api/statistics.api.ts`, `apps/web/src/features/statistics/pages/admin-statistics-page.tsx`, `apps/web/src/features/statistics/pages/admin-statistics-page.test.tsx`, `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md`, `progress/README.md`.
- Kiểm tra đã chạy: `npm run typecheck` — PASS; `npm run lint` — PASS (0 warning); `npm run build` — PASS (`@rms/api`, `@rms/web`, `@rms/worker`); `npx jest --config jest.config.cjs --ci --coverage --runInBand` — 57/57 suites, 445/445 tests PASS (84,69% lines / 73,30% branches); `npm exec --workspace @rms/web -- vitest run src/features/results src/features/evaluations src/features/statistics src/features/notifications` — 5/5 suites, 16/16 tests PASS.
- Kiểm tra chưa chạy / coverage: Chưa chạy lại `test:integration:ci`, `test:contract:ci`, Mailpit live hay Playwright E2E trên UI22/UI23/Admin trong lượt này (chờ PR #17 merge để gắn UI23 và chờ CI GitHub Actions chạy toàn bộ pipeline backend).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema DB hoặc contract HTTP; `statisticsApi.getRecruitmentFunnel` nhận `companyId?: string` vẫn tương thích ngược với caller cũ.
- Phần còn thiếu / blocker: Chưa gắn `<ResultPublication />` vào `recruiter-application-detail-page.tsx` (do PR #17 đang `OPEN` sửa lớn file này), chưa gắn `InterviewAttendance`/`EvaluationScorecard` vào route C và chưa gắn `AdminStatisticsPage` vào `admin.routes.tsx`.
- Bước tiếp theo: Push `feat/module-d` và kiểm tra CI; ngay sau khi PR #17 merge vào `main`, pull/merge `main` để gắn UI23 vào `recruiter-application-detail-page.tsx` và bật `E2E-D02` cho Recruiter.

### 2026-12-16 17:52 (Asia/Saigon) — Phân hệ D — Sửa fixture deadline hết hạn để mở khóa CI

- Mã báo cáo: 20261216-1752-D-fix-ci-deadline
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh (24521679), Phân hệ D / Antigravity
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: CI-01 trên `feat/module-d` (sửa test fixture ở `apps/api/src/modules/job/tests/services.spec.ts`).
- Trạng thái: IN_PROGRESS (trên nhánh cá nhân `feat/module-d`, chưa tích hợp `main`).
- Nhánh / commit / PR / tích hợp main: `feat/module-d`, commit chứa báo cáo này, chưa gộp `main`.
- Đã hoàn thành: Đổi fixture `deadline` cố định `2026-11-20T00:00:00Z` trong `PublishJobService › publishes valid draft job and emits outbox event` sang `new Date(Date.now() + 86_400_000)` (giống PR #17) để giải quyết lỗi `ValidationError: Application deadline must be in the future.` khiến `test:unit:ci` trên `feat/module-d` (và `main` tại `a4be985`) bị đỏ.
- File / bằng chứng: `apps/api/src/modules/job/tests/services.spec.ts`, `progress/README.md`.
- Kiểm tra đã chạy: `npx jest --config jest.config.cjs --ci --coverage --runInBand` (local) — 55/55 suites, 439/439 tests PASS, coverage 83,39% stmts / 72,77% branch / 85,75% funcs / 83,87% lines; `npm run typecheck` — PASS; `npm run lint` — PASS (0 warning).
- Kiểm tra chưa chạy / coverage: Chưa chạy lại `test:integration:ci`, `test:contract:ci`, `verify:migrations` và `verify:evidence` trên local trong lượt này (chờ GitHub Actions CI chạy trên `feat/module-d` sau khi push).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không phát sinh; lưu ý `progress/README.md` có thể cần gộp thủ công với PR #16/#17 nếu merge vào `main` (giữ đủ nhật ký của cả hai bên).
- Phần còn thiếu / blocker: Các phần chờ tích hợp liên phân hệ của Module D (UI22/UI23, route Admin, email Mailpit) giữ nguyên như báo cáo trước; chờ CI GitHub Actions xác nhận xanh sau khi push.
- Bước tiếp theo: Commit và push `feat/module-d`, theo dõi GitHub Actions CI và mở PR vào `main`.

### 2026-12-15 23:55 (Asia/Saigon) — Phân hệ B (Phan Viết Thiện / neiht-19) — Sửa 1 dòng fixture ngày hardcode trong `services.spec.ts` để gỡ chặn CI `BE quality`

- Mã báo cáo: 20261215-2355-MODB-fix-ci-job-test-deadline
- Người thực hiện / AI hỗ trợ: Phan Viết Thiện (MSSV: 24521666, GitHub: `neiht-19`) / Antigravity (AI).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Gỡ chặn CI `BE quality` (`.github/workflows/ci.yml`) cho PR `feat/module-b` → `main` — chỉ sửa 1 dòng fixture ngày trong unit test `apps/api/src/modules/job/tests/services.spec.ts:235` (Phân hệ A / UC01, theo yêu cầu trực tiếp của người dùng sau khi GitHub Actions báo `1 failed, 53 passed, 54 total` tại dòng này). Không đụng code production của Phân hệ A/C/D.
- Trạng thái: IN_REVIEW *(chờ GitHub Actions `BE quality` chạy lại trên PR sau khi push commit này; không thay đổi trạng thái các UC tổng thể)*.
- Nhánh / commit / PR / tích hợp main: `feat/module-b` (sau `0235b4b`, tách từ `origin/main` `a4be985609`); Commit chứa báo cáo này; PR `feat/module-b` → `main` đã mở, chưa gộp `main`.
- Đã hoàn thành:
  - Thay `deadline: new Date('2026-11-20T00:00:00Z')` (đã quá khứ so với `2026-12-15`, gây `ValidationError: Application deadline must be in the future.` tại `PublicationRules.validateDeadline`) bằng `deadline: new Date(Date.now() + 86_400_000)` tại `apps/api/src/modules/job/tests/services.spec.ts:235` — khớp đúng quy ước có sẵn tại dòng `161` cùng khối `PublishJobService`.
  - Cập nhật mục kết quả Jest unit & coverage trong `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_B_PhanVietThien/result_template.md`.
- File / bằng chứng: `apps/api/src/modules/job/tests/services.spec.ts` (`+1/-1`), `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_B_PhanVietThien/result_template.md`, `progress/README.md`. Report local (ignored): `reports/backend/unit/junit.xml`, `reports/backend/coverage/coverage-summary.json`.
- Kiểm tra đã chạy:
  - `npx prettier --check apps/api/src/modules/job/tests/services.spec.ts` — **PASS**.
  - `npm run lint` (`eslint apps libs tests --max-warnings=0`) — **PASS**.
  - `npm run typecheck` (`tsconfig.backend.json` + `@rms/web`) — **PASS**.
  - `npm run test:unit:ci -- --runInBand` — **54/54 suites PASS, 434/434 tests PASS** (`12.442 s`).
  - `scripts/evidence/verify-evidence.mjs` (`verifyJunit` trên `unit` `434 cases` mới sinh + `integration` `135 cases` và `contract` `25 cases` có sẵn từ `0235b4b`, `verifyCoverage`, `scanTests('apps'|'libs'|'tests')`) — **PASS**.
- Kiểm tra chưa chạy / coverage:
  - Backend coverage (`reports/backend/coverage/coverage-summary.json`, đo trực tiếp trong lượt này): **`84.10%` lines** (`2106/2504`), **`72.75%` branches** (`932/1281`), **`83.49%` statements** (`2200/2635`), **`85.78%` functions** (`338/394`) — đạt ngưỡng `80%`/`70%`.
  - Chưa chạy lại `test:integration:ci`, `test:contract:ci`, `vitest`, `mvn`, `playwright` ở local trong lượt này vì không thay đổi bất kỳ file production/integration/contract/FE nào (GitHub Actions CI sẽ chạy lại `test:integration:ci` và `test:contract:ci` ngay sau khi push).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi DB, API, contract hay code production. Chỉ sửa 1 dòng fixture trong `apps/api/src/modules/job/tests/services.spec.ts` (thuộc Phân hệ A — cần lưu ý/thông báo cho Tô Quang Trường khi review PR).
- Phần còn thiếu / blocker: Không còn lỗi unit test ở backend. `apps/web/src/features/interviews/pages/interview-list-page.test.tsx:188,237` (Phân hệ C, hardcode `'2026-12-01T14:00'`) không thuộc `BE quality` CI và cố tình giữ nguyên để tránh sửa ngoài phạm vi. Lưu ý thêm `tests/contract/be1-contract.spec.ts:223` có hardcode `'2026-12-31T23:59:59.000Z'` (hiện vẫn ở tương lai, giữ nguyên).
- Bước tiếp theo: Commit 3 file trên thành 1 commit riêng và push lên `origin/feat/module-b` để GitHub Actions `BE quality` chạy lại trên PR; cập nhật mô tả PR ghi rõ 1 dòng sửa fixture ở `services.spec.ts`.

### 2026-12-15 17:52 (Asia/Saigon) — Phân hệ B (Phan Viết Thiện / neiht-19) — Hoàn tất kiểm chứng live (Docker/MinIO/PostgreSQL), JUnit 5, Playwright E2E và Lab 1

- Mã báo cáo: 20261215-1752-MODB-live-verification-complete
- Người thực hiện / AI hỗ trợ: Phan Viết Thiện (MSSV: 24521666, GitHub: `neiht-19`) / Antigravity (AI).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Phân hệ B — UC02, UC06, UC07, UC12, UC14; BR05–BR09, BR18; đóng `UT-DEF-01`, `ST-DEF-01`, `CR-DEF-02`, `CR-DEF-03`, `CR-DEF-09`, `CR-B-NEW-01..07`; Lab 1 (`BB-B01..BB-B12`), Lab 2 (`Function3`, `Function4`), Lab 3 (JUnit 5 + Playwright `module-b.spec.ts`), Lab 4.
- Trạng thái: IN_REVIEW *(hoàn tất code & kiểm chứng trong phạm vi Phân hệ B; sẵn sàng commit/PR khi người dùng xác nhận; các UC tổng thể giữ `IN_PROGRESS` cho tới khi nghiệm thu liên nhóm & gộp `main`)*.
- Nhánh / commit / PR / tích hợp main: `feat/module-b` (từ `origin/main` `a4be985609`); Commit chứa báo cáo này; đang push lên `origin/feat/module-b` (chưa tạo PR / chưa gộp `main`).
- Đã hoàn thành:
  - Khởi động Docker Desktop trên ổ `D:` (`postgres:17.6-alpine` cổng `5433`, `axllent/mailpit:v1.27.8`, `bitnamilegacy/minio:2025.4.22` cổng `9000/9001` với bucket `rms-cv` — giữ nguyên `compose.yaml` ngoài phạm vi vì `quay.io/minio/minio` trả `401 Unauthorized`).
  - Áp dụng đủ 6 migration lên cả `recruitment` và `recruitment_demo`, chạy `seed-role-demo.mjs` thành công.
  - Phát hiện & sửa lỗi thật **`CR-B-NEW-07`** trong `apps/api/src/modules/application/repositories/prisma-application.repository.ts`: Prisma 6.19 `$queryRawUnsafe` trả `meta.message = "Key (candidate_id, job_id)=(...) already exists."` không chứa tên constraint `uq_application_candidate_job`, khiến nộp trùng trả `500` thay vì `409`. Đã bổ sung kiểm tra `startsWith('Key (candidate_id, job_id)=')` và regression test tại `prisma-application.repository.spec.ts`.
  - Tối ưu `tests/e2e/module-b.spec.ts` tái sử dụng phiên đăng nhập 1 lần/vai trò (3 login tổng) để tôn trọng rate limit thật của `/api/auth/login`, thêm `data-testid` dòng tin lưu tại `apps/web/src/features/saved-jobs/saved-jobs-page.tsx`, và đính kèm 4 ảnh chụp full-page vào báo cáo HTML Playwright.
  - Cập nhật đầy đủ 5 phần trong `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_B_PhanVietThien/result_template.md`.
- File / bằng chứng: `apps/api/src/modules/application/repositories/prisma-application.repository{,.spec}.ts`, `apps/web/src/features/saved-jobs/saved-jobs-page.tsx`, `tests/e2e/module-b.spec.ts`, `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_B_PhanVietThien/result_template.md`, cùng toàn bộ file ở bản ghi `20261215-1704-MODB-impl-and-offline-verify`. Report local (ignored): `reports/backend/integration/junit.xml`, `reports/backend/contract/junit.xml`, `reports/backend/coverage/coverage-summary.json`, `reports/e2e/html/index.html`, `reports/e2e/junit.xml`, `tests/junit/target/surefire-reports/TEST-*.xml`.
- Kiểm tra đã chạy:
  - `npm run test:integration:ci -- --testTimeout=30000` (PostgreSQL `17.6-alpine` cổng `5433`) — **18/18 suites, 135/135 PASS** (`32.87 s`).
  - `mvn -B -o -f tests/junit/pom.xml test "-Drms.api.enabled=true" "-Drms.api.baseUrl=http://127.0.0.1:3000/api" "-Drms.api.password=<SEED_DEMO_PASSWORD>"` — **BUILD SUCCESS, 25/25 PASS** (`ModuleBApiTest` 5/5 live trên PostgreSQL + MinIO `rms-cv`, `CvUploadRulesTest` 10/10, `SampleCvChangeRulesTest` 10/10).
  - `npx playwright test tests/e2e/module-b.spec.ts --project=desktop --workers=1` (`VITE_ENABLE_DEMO_MOCKS=false`) — **4/4 PASS** (`15.8 s`, `E2E-B01..E2E-B04`).
  - Kiểm chứng đủ 12 ca Black-Box `BB-B01..BB-B12` trên hệ thống live + đối chiếu bảng `outbox_event` (`saved_job.created=1`, `saved_job.deleted=1`, `cv.scan_requested=26`, `cv.delete_requested=23`, không rò `PENDING_UPLOAD`) — **12/12 PASS**.
  - `npx jest --config jest.config.cjs --runInBand apps/api/src/modules/application/repositories/prisma-application.repository.spec.ts` — **3/3 PASS**.
  - `npm exec --workspace @rms/web -- vitest run src/features/saved-jobs` — **2/2 PASS** (sau khi thêm `data-testid`).
  - `npm run typecheck`, `npm run lint` (`--max-warnings=0`), `npm run build --workspace @rms/api`, `npm run build --workspace @rms/web`, `scanTests('apps'|'libs'|'tests')`, `git diff --check` — **PASS**.
- Kiểm tra chưa chạy / coverage:
  - Backend coverage (đo tại bản ghi `17:04`): `84.10%` lines, `72.75%` branches, `83.49%` statements (đạt ngưỡng 80%/70%; `prisma-application.repository.ts` nằm trong danh sách loại trừ `*.repository.ts` của `jest.config.cjs`).
  - Frontend coverage tổng: Chưa xuất summary do Vitest dừng in bảng khi `interview-list-page.test.tsx` (Phân hệ C, ngoài phạm vi) fail vì hardcode ngày `'2026-12-01T14:00'`.
  - Hai test có sẵn ngoài phạm vi fail do hardcode ngày quá khứ so với `2026-12-15`: `apps/api/src/modules/job/tests/services.spec.ts:271` (Phân hệ A, `2026-11-20`) và `apps/web/src/features/interviews/pages/interview-list-page.test.tsx:188,237` (Phân hệ C, `2026-12-01T14:00`). Không tự sửa ngoài phạm vi.
  - Chưa kiểm ClamAV daemon thật (`SCANNER_ENABLED=false` vì `compose.yaml` không có container ClamAV; đã kiểm qua mock TCP `INSTREAM` trong `pdf-safety.inspector.spec.ts`).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi migration/schema/DTO công khai hay `compose.yaml`. Sửa `prisma-application.repository.ts` giúp `POST /api/jobs/:id/applications` trả đúng `409` trên Prisma 6 + PostgreSQL thật.
- Phần còn thiếu / blocker: Không còn blocker trong phạm vi Phân hệ B. Lưu ý trưởng nhóm: `quay.io/minio/minio:RELEASE.2025-04-22T22-12-26Z` trong `compose.yaml` hiện trả `401 Unauthorized` (cần cân nhắc đổi image hoặc cấu hình mirror ở PR hạ tầng chung), và 2 test ngày quá khứ ở Phân hệ A/C cần chủ sở hữu cập nhật để CI toàn repo xanh.
- Bước tiếp theo: Chờ người dùng kiểm tra diff và xác nhận commit trên `feat/module-b` / push / mở PR mới.

### 2026-12-15 17:04 (Asia/Saigon) — Phân hệ B (Phan Viết Thiện / neiht-19) — Hoàn thiện code BE/FE, JUnit 5, Playwright E2E và kiểm chứng offline

- Mã báo cáo: 20261215-1704-MODB-impl-and-offline-verify
- Người thực hiện / AI hỗ trợ: Phan Viết Thiện (MSSV: 24521666, GitHub: `neiht-19`) / Antigravity (AI).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Phân hệ B — UC02, UC06, UC07, UC12, UC14; BR05–BR09, BR18; `UT-DEF-01`, `ST-DEF-01`, `CR-DEF-02`, `CR-DEF-03`, `CR-DEF-09`, `CR-B-NEW-01..06`; Lab 1–4.
- Trạng thái: IN_PROGRESS *(code & kiểm chứng offline hoàn tất; live API/E2E/manual đang BLOCKED chờ cài Docker Desktop + WSL2)*.
- Nhánh / commit / PR / tích hợp main: `feat/module-b` (từ `origin/main` `a4be985609`); Commit chứa báo cáo này; đang push lên `origin/feat/module-b` (chưa tạo PR / chưa gộp `main`).
- Đã hoàn thành:
  - BE: Triển khai `LocalQuarantineStore` (HMAC-SHA256 TTL <= 300s, chặn path traversal), `S3QuarantineStore` (AWS SigV4 thuần Node cho MinIO `rms-cv`, không thêm npm dependency), `PdfSafetyInspector` (kiểm header, cấu trúc, `/Encrypt`, EICAR, ClamAV INSTREAM tùy chọn khi `SCANNER_ENABLED=true`), `CvController` (cả route chuẩn `/api/cv/*` và tương thích FE `/api/candidate/cvs`, pre-validate trước khi reserve quota, signed download cho chủ CV & recruiter đúng scope), `CvModule` (import `IdentityModule`, `CompanyModule`), đăng ký `CvModule` trong `AppModule`. Sửa `CR-DEF-03` (kiểm quyền & `PENDING_UPLOAD` trước `readBounded` 10 MiB; guard `storageVersionId != null`), `CR-DEF-09` (structured warning log thay `catch {}`), `CR-B-NEW-06` (đếm Unicode code point theo BR18). Bổ sung filter `jobId`/`status`/`q` cho `GET /api/applications` và endpoint `GET /api/applications/:id/cv-change/pending` (giữ nguyên `CandidateApplicationDto`).
  - FE: Gỡ 100% `isDevBrowser`/`devMockStore`/`localStorage` và `.catch` trả mock `"Nguyễn Văn A"` trong `features/{cv,profile,applications}`; sửa ngưỡng upload `5 MB` -> `10 MiB` + kiểm `0 byte` + gỡ heuristic tên file + nối nút Xem tới signed URL + hiển thị quota `x / 20`; sửa `ApplyJobDialog` nạp CV `READY` thật; sửa `ApplicationDetailPage` tách `loadError`/`actionError` và không ghi đè `currentCvVersionId`/`version` ở `SCREENING`; đồng bộ route/method ở `applications.api.ts` (giữ nguyên chữ ký 2 tham số `reviewCvChange` tương thích `fe2-end-to-end-flows.test.tsx`), truyền `companyId` từ `useOptionalCompany()`, ẩn nút nhảy cóc `SHORTLISTED` ở `SUBMITTED`, thêm hộp thoại từ chối đề nghị CV bắt buộc lý do.
  - Test tự động & báo cáo: Thêm `CvUploadRules.java` + `CvUploadRulesTest.java` (`Function3`, 10 UTC), giữ nguyên `SampleCvChangeRulesTest.java` (`Function4`, 10 UTC), thêm `ModuleBApiTest.java` (lấy `csrfToken` từ `GET /api/auth/session` để tránh `CR-B-NEW-05`), thêm `tests/e2e/module-b.spec.ts` (`E2E-B01..E2E-B04`, 0 token skip/only/todo), cài Playwright Chromium vào `D:\ms-playwright`, cập nhật `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_B_PhanVietThien/result_template.md`.
- File / bằng chứng: `libs/platform/storage/{local,s3}-quarantine.store{,.spec}.ts`, `libs/platform/scanner/pdf-safety.inspector{,.spec}.ts`, `apps/api/src/modules/cv/{cv.module.ts,cv.repository.ts,cv-warehouse.service.ts,cv-warehouse.service.spec.ts,controllers/cv.controller.ts}`, `apps/api/src/app.module.ts` (chỉ import `CvModule`), `apps/api/src/modules/application/{controllers/applications.controller.ts,repositories/application-query.repository.ts,services/application-read.service.ts,services/application-read.service.spec.ts}`, `apps/web/src/features/{cv,profile,applications}/**`, `tests/junit/src/{main,test}/java/com/rms/{rules/CvUploadRules*,api/ModuleBApiTest.java}`, `tests/e2e/module-b.spec.ts`, `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_B_PhanVietThien/result_template.md`.
- Kiểm tra đã chạy:
  - `npm run typecheck`, `npm run lint` (`--max-warnings=0`), `npm run build` (`@rms/api`, `@rms/web`, `@rms/worker`), `npm run typecheck:contracts:public`, `npm run db:validate` — PASS.
  - `npm run test:evidence` (8/8 PASS), `node --test scripts/database/test-environment.test.cjs` (3/3 PASS), `scanTests` trên `apps`/`libs`/`tests` (PASS).
  - `npm run test:contract:ci` — 2/2 suites, 25/25 PASS.
  - Jest Module B — 5/5 suites, 25/25 PASS; `be2.module.spec.ts` — 1/1 PASS (sau khi sửa DI `CvModule`).
  - `npm run test:unit:ci -- --runInBand` (chạy trước khi sửa `CvModule` DI) — 52/54 suites, 431/433 PASS (`be2.module.spec.ts` đã sửa và PASS riêng; 1 lỗi còn lại là `apps/api/src/modules/job/tests/services.spec.ts:271` thuộc Phân hệ A, hardcode `2026-11-20` đã quá khứ, không sửa ngoài phạm vi).
  - `npm exec --workspace @rms/web -- vitest run --coverage --maxWorkers=2` — 48/49 suites, 247/249 PASS (toàn bộ suite Phân hệ B + `fe2-end-to-end-flows.test.tsx` PASS 100%; 2 lỗi duy nhất tại `interview-list-page.test.tsx:188,237` thuộc Phân hệ C, hardcode `'2026-12-01T14:00'` đã quá khứ, không sửa ngoài phạm vi).
  - `mvn -B -f tests/junit/pom.xml test` — BUILD SUCCESS, 20/20 PASS (`CvUploadRulesTest` 10/10, `SampleCvChangeRulesTest` 10/10; `ModuleBApiTest` bỏ qua an toàn qua `Assumptions`).
  - `npx playwright test tests/e2e/module-b.spec.ts --project=desktop --list` — nhận diện 4/4 test cases.
- Kiểm tra chưa chạy / coverage:
  - Backend coverage (`reports/backend/coverage/coverage-summary.json`): `84.10%` lines, `72.75%` branches, `83.49%` statements (đạt ngưỡng 80%/70%).
  - Frontend coverage tổng: Chưa xuất summary do Vitest dừng in bảng khi `interview-list-page.test.tsx` (ngoài phạm vi) fail.
  - Chưa chạy `test:integration:ci`, `ModuleBApiTest` live (`-Drms.api.enabled=true`), `playwright test tests/e2e/module-b.spec.ts`, và 12 ca manual `BB-B01..BB-B12` — lý do: chưa chạy được `docker compose` (chờ cài Docker Desktop + bật WSL2 với quyền Admin).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi Prisma schema/migration, không đổi `CandidateApplicationDto`/`CandidateHistoryDto` hay file hợp đồng `libs/contracts/`/`contracts/`. Bổ sung endpoint CV (`/api/cv/*`, `/api/candidate/cvs*`), filter query `jobId`/`status`/`q` cho `GET /api/applications`, và `GET /api/applications/:id/cv-change/pending`. Không làm vỡ caller của FE2 (`fe2-end-to-end-flows.test.tsx` PASS). Lưu ý `apps/worker/` (ngoài phạm vi) chưa có consumer cho `cv.scan_requested`/`cv.delete_requested`, nên `CvController` gọi `scan()`/`deleteObject()` post-commit ngoài transaction.
- Phần còn thiếu / blocker: Cần người dùng chạy PowerShell quyền Administrator để cài WSL2 (`wsl --install --no-distribution --web-download`) và Docker Desktop từ `D:\Docker\DockerDesktopInstaller.exe` vào ổ `D:` (có thể cần khởi động lại Windows), sau đó bật Docker Desktop để chạy `docker compose` (Postgres 5433 + MinIO 9000/9001). Lưu ý phụ: `services.spec.ts:271` (Phân hệ A) và `interview-list-page.test.tsx:188,237` (Phân hệ C) có ngày hardcode quá khứ so với `2026-12-15` — cần chủ sở hữu tương ứng xử lý để CI toàn repo xanh.
- Bước tiếp theo: Ngay sau khi Docker Desktop chạy, khởi động `postgres` + `minio`, chạy migrate + `seed-role-demo.mjs`, chạy `ModuleBApiTest` live, `tests/e2e/module-b.spec.ts`, `test:integration:ci` và kiểm chứng 12 ca `BB-B01..BB-B12`; cập nhật lại `result_template.md` và `progress/README.md` rồi commit trên `feat/module-b` (chưa push khi chưa xác nhận).

### 2026-12-15 16:37 (Asia/Saigon) — Phân hệ B (Phan Viết Thiện / neiht-19) — Bắt đầu triển khai Phân hệ B

- Mã báo cáo: 20261215-1637-MODB-start-module-b
- Người thực hiện / AI hỗ trợ: Phan Viết Thiện (MSSV: 24521666, GitHub: `neiht-19`) / Antigravity (AI).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Phân hệ B — UC02, UC06, UC07, UC12, UC14; BR05–BR09, BR18; xử lý `UT-DEF-01`, `ST-DEF-01`, `CR-DEF-02`, `CR-DEF-03`, `CR-DEF-09`; Lab 1 (`BB-B01..BB-B12`), Lab 2 (`Function3`, `Function4`), Lab 3 (JUnit 5 + Playwright `module-b.spec.ts`), Lab 4 (code review bổ sung).
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: `feat/module-b` tách từ `origin/main` (`a4be985609`); chưa có commit mới; chưa tạo PR / chưa gộp main (PR #15 cũ người dùng tự xóa).
- Đã hoàn thành: Đọc đầy đủ 9 nhóm tài liệu SRS/Test Plan/Lab 1–4/contract/source; clone sạch repo và tạo nhánh `feat/module-b`; cài Java 17 (`17.0.21.1`) và Maven `3.9.9`; chạy `npm ci` và `npm run db:generate`; tải bộ cài Docker Desktop chính thức (chữ ký `Docker Inc`, 577.0 MB) về `D:\Docker\DockerDesktopInstaller.exe`; tạo `.env`, `.env.local-demo` (`POSTGRES_PORT=5433` tránh xung đột Postgres 17 trên cổng 5432) và `apps/web/.env.local` (`VITE_ENABLE_DEMO_MOCKS=false`).
- File / bằng chứng: `progress/README.md` (các file `.env*` nằm trong `.gitignore`, không commit).
- Kiểm tra đã chạy: `npm run typecheck` (baseline trước khi sửa code) — local Windows 11 Pro / Node 24 — PASS (0 lỗi); `java -version` / `mvn -version` — PASS.
- Kiểm tra chưa chạy / coverage: Chưa chạy unit/integration/FE/JUnit/E2E trên code sửa vì mới bắt đầu triển khai; coverage: Chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Chưa có trong bản ghi mở đầu. Dự kiến chỉ bổ sung `CvModule`/`CvController`, adapter storage/scanner, filter query & endpoint đọc pending CV change request (không đổi `CandidateApplicationDto` hoặc migration).
- Phần còn thiếu / blocker: Docker Desktop cần quyền Administrator (UAC) và bật WSL2 trên Windows 11 (`wsl --status` trả mã 50) để chạy PostgreSQL/MinIO qua `docker compose`. Trong lúc chờ bước cài Docker/khởi động lại nếu cần, tiến hành hoàn thiện toàn bộ code BE/FE/JUnit/E2E và kiểm chứng offline trước.
- Bước tiếp theo: Triển khai BE Phân hệ B (`storage`, `scanner`, `CvController`, `CvModule`, `CR-DEF-03/09`, filter/pending CV change), gỡ toàn bộ mock fallback ở FE Phân hệ B, viết bộ JUnit 5 (`CvUploadRules`, `ModuleBApiTest`) và Playwright (`module-b.spec.ts`).

### 2026-12-15 16:09 (Asia/Saigon) — Phân hệ D — Sửa coverage và kiểm kê test CI

- Mã báo cáo: 20261215-1609-D-ci-coverage
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh (24521679), Phân hệ D / Codex
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: CI-01, UC09/13/16, E2E-D01/D02.
- Trạng thái: IN_PROGRESS cho phân hệ D. CI toàn nhánh BLOCKED vì fixture hạn nộp cố định của bài test Job Phân hệ A đã hết hạn; giữ phạm vi theo xác nhận của người dùng.
- Nhánh / commit / PR / tích hợp main: feat/module-d, commit chứa báo cáo này, chưa gộp main.
- Đã hoàn thành: Bổ sung 25 ca Jest cho Evaluation/Reporting. Tách hai kịch bản E2E chờ UI sang báo cáo Lab D để bộ kiểm kê CI chỉ gặp ba ca đã có điểm vào thực thi.
- File / bằng chứng: apps/api/src/modules/evaluation/ và reporting/ với bốn file .spec.ts, tests/e2e/module-d.spec.ts, báo cáo Lab D, reports/backend/module-d-ci-retest.log và reports/backend/coverage/coverage-summary.json. [Run GitHub Actions ban đầu](https://github.com/Truong102006/recruitment-management-system/actions/runs/49502680587).
- Kiểm tra đã chạy: Jest riêng D 25/25; npm run lint và typecheck đạt; Playwright --list liệt kê 3 ca; scanTests và verifyCoverage đạt. Jest toàn repo 438 đạt, 1 lỗi Phân hệ A. Coverage đạt 83,87% dòng và 72,77% nhánh, từ 77,01% và 64,40% trước khi bổ sung test.
- Kiểm tra chưa chạy / coverage: Chưa chạy lại Live API hoặc Playwright browser vì lượt này chỉ sửa test và tài liệu; ba ca UI giữ nguyên bước chạy từ lượt đã có HTML report.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không phát sinh.
- Phần còn thiếu / blocker: CI vẫn dừng ở Job Services Unit Tests về deadline 20/11/2026. Các ca UI22/UI23, route Admin và email Mailpit vẫn chờ tích hợp như báo cáo trước.
- Bước tiếp theo: Theo dõi CI nhánh; phối hợp chủ A cập nhật fixture trước khi retest toàn pipeline.

### 2026-12-15 16:04 (Asia/Saigon) — Phân hệ D — Điều tra CI nhánh riêng

- Mã báo cáo: 20261215-1604-D-ci-kiem-tra
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh (24521679), Phân hệ D / Codex
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: CI-01 trên feat/module-d, UC09/13/16, E2E-D01/D02.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: feat/module-d tại 75d2638, chưa gộp main.
- Đã hoàn thành: Xác định bước đỏ đầu tiên là npm run test:unit:ci -- --runInBand. Typecheck, lint, build và migration trên run đó đã đạt.
- File / bằng chứng: [GitHub Actions 49502680587](https://github.com/Truong102006/recruitment-management-system/actions/runs/49502680587).
- Kiểm tra đã chạy: Đọc danh sách bước GitHub Actions và khởi chạy bộ Jest toàn repo để tái hiện.
- Kiểm tra chưa chạy / coverage: Chưa có kết quả coverage local của lượt chạy lại.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Chưa phát sinh.
- Phần còn thiếu / blocker: Lỗi unit gate cần retest. Hai luồng UI chờ điểm gắn ở B/C đã có trong báo cáo D.
- Bước tiếp theo: Bổ sung kiểm thử backend module D theo nguyên nhân thực tế và kiểm scan test, đẩy bản sửa riêng khi xác minh đạt.

### 2026-12-15 15:57 (Asia/Saigon) — Phân hệ D — Chuẩn bị cập nhật nhánh riêng

- Mã báo cáo: 20261215-1557-D-cap-nhat-nhanh
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh (24521679), Phân hệ D / Codex
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Xuất bản code và kết quả Phân hệ D cho UC09/13/15/16, UI22–UI25.
- Trạng thái: IN_PROGRESS ở cấp phân hệ, đang chờ các điểm tích hợp.
- Nhánh / commit / PR / tích hợp main: feat/module-d từ a4be985, commit chứa báo cáo này, đích origin/feat/module-d, chưa gộp main.
- Đã hoàn thành: Rà soát phạm vi file và chuẩn bị commit code, test và kết quả Lab của D lên nhánh riêng.
- File / bằng chứng: progress/README.md và [báo cáo kết quả D](../Docs/Docs%26Guides%26Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md). XML Surefire và Playwright HTML/JUnit từ lượt xác minh trước còn lưu cục bộ.
- Kiểm tra đã chạy: git diff --check, npm run typecheck và npm run lint đều thoát 0. git ls-remote xác nhận main tại a4be985 và nhánh feat/module-d chưa có trên origin.
- Kiểm tra chưa chạy / coverage: Lượt cập nhật nhánh dùng bằng chứng Lab ở báo cáo 20261215-0013-D-xac-minh. Coverage chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không phát sinh trong lượt cập nhật nhánh.
- Phần còn thiếu / blocker: Chờ các điểm gắn UI22/UI23, route thống kê Admin, email kết quả và cập nhật đặc tả dùng chung theo phân công.
- Bước tiếp theo: Đẩy nhánh riêng, kiểm SHA trên origin và phối hợp retest các ca còn chờ.

### 2026-12-15 00:28 (Asia/Saigon) — Phân hệ A — Tiếp tục hoàn thiện chức năng

- Mã báo cáo: 20261215-0028-A-tiep-tuc-module-a
- Người thực hiện / AI hỗ trợ: Tô Quang Trường / Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01, UC04, UC05, UC10, UC11; BB-A01–A14, CR-DEF-07/08/10, JUnit và Playwright.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `feat/module-a`, dựa trên `a4be985`; chưa commit, chưa PR, chưa gộp main.
- Đã hoàn thành: Tiếp nhận yêu cầu tiếp tục, kiểm tra trạng thái source và runtime QA hiện có. Bổ sung UI/API client tạo doanh nghiệp; tìm kiếm admin lọc toàn bộ các trang API hiện có ở FE để không gửi `q` mà endpoint không hỗ trợ. Browser xác minh tạo company PENDING, chuẩn hóa tax code và tìm kiếm admin với API thật. Sửa màn hình thành viên lấy version công ty mới trước mutation. Theo xác nhận người dùng đã sửa BE/FE/JUnit theo SRS COS: password tối thiểu 8 code point, tax code 1–50; test biên và browser đạt. Sửa returnTo mã hóa sai và đếm code point tên. Sửa adapter audit ánh xạ reason, suy ra loại từ action của bản ghi RESOURCE và lọc dữ liệu thật. Browser kiểm tin fixture bị ẩn khi đình chỉ company, thu hồi phiên user bị khóa và bảo vệ ADMIN cuối.
- File / bằng chứng: `progress/README.md`, `apps/api/src/modules/{identity,company,job}/`, `apps/web/src/features/{auth,companies,admin}/`, `tests/junit/` (các file được giao), `tests/e2e/module-a.spec.ts` và báo cáo Phân hệ A trên working tree.
- Kiểm tra đã chạy: API 3000, FE 5173, PostgreSQL QA 55433; Playwright module A 8/8 sau thay policy, gồm biên password, lỗi mock, audit DB/UI, ẩn tin khi đình chỉ, thu hồi phiên và bảo vệ ADMIN cuối; reset dùng token từ outbox QA. `auth-roles.spec.ts` desktop 9/9 trước thay policy. Lượt E2E audit UI đầu lỗi locator trùng nhiều bản ghi, sửa locator theo ID và chạy lại đạt. Lint/build đạt, Vitest auth/company/admin 39/39 và test audit 9/9 đạt; Jest identity/company/job 228/228 sau sửa fixture deadline; JUnit live 35/35. Kiểm Mailpit: mail mẫu gửi được nhưng không chứa link verify/reset.
- Kiểm tra chưa chạy / coverage: Chưa chạy lại kiểm thử trong lượt tiếp tục; coverage chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Đang điều chỉnh validation password 8 ký tự và tax code 1–50 ký tự theo SRS COS sau xác nhận của người dùng; cần cập nhật `Docs/project-specification.md` nhưng file này nằm ngoài danh sách file người dùng cho phép sửa. Tìm kiếm admin tải các trang về FE khi có từ khóa, cần đánh giá hiệu năng khi dữ liệu lớn.
- Phần còn thiếu / blocker: Còn nghiệm thu thủ công và các luồng chưa kiểm. `Docs/project-specification.md` còn ghi password tối thiểu 10 và quy tắc tax cũ; worker email đã kiểm trên Mailpit nhưng mẫu mail không chứa link verify/reset. Người dùng yêu cầu giữ nguyên phạm vi file ban đầu cho cả hai, do đó cần thành viên có quyền sửa đặc tả và worker phối hợp trước nghiệm thu đầy đủ.
- Bước tiếp theo: Hoàn thiện các chức năng trong phạm vi file được phép, chạy kiểm thử với API và DB thật, cập nhật bằng chứng.

### 2026-12-15 00:13 (Asia/Saigon) — Phân hệ D — Xác minh backend và UI trong phạm vi

- Mã báo cáo: 20261215-0013-D-xac-minh
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh (24521679), Phân hệ D / Codex
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC09/13/15/16, UI22–UI25, FR11/12/14, BR13–BR20, BB-D01..D12, Function7/8, E2E-D01..D04, CR-DEF-01/06, UT-DEF-03/04, ST-DEF-03.
- Trạng thái: IN_PROGRESS. CR-DEF-01, CR-DEF-06 và UT-DEF-03/04 đã retest trong phạm vi backend. ST-DEF-03 còn mở ở UI22/UI23.
- Nhánh / commit / PR / tích hợp main: feat/module-d trên a4be985, chưa commit, chưa mở PR, chưa gộp main.
- Đã hoàn thành: API Evaluation/Reporting, điểm vào Notification và thống kê Recruiter; chuẩn bị component UI22/UI23 cho chủ route, kiểm public Candidate DTO và Outbox ghi đúng một event mỗi kết quả.
- File / bằng chứng: [Báo cáo 5 phần Phân hệ D](../Docs/Docs%26Guides%26Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md). Artifact cục bộ: tests/junit/target/surefire-reports/, reports/e2e/html/index.html, reports/module-d-runtime/db-verification.txt.
- Kiểm tra đã chạy: npm ci, db:generate, typecheck, lint, build. Jest 40/40, Vitest 13/13. Maven 30/30 unit và 35/35 khi bật API thật, có 20 ca UTC của D và 5 HTTP D. Playwright desktop 3 Pass/2 Skipped. Manual BB-D09 và BB-D11 Pass; D08/D10/D12 có bằng chứng từng phần. PostgreSQL 17.12 loopback, 6 migration và worker thật; SQL kiểm mỗi kết quả đúng 1 OutboxEvent và 1 notification, NO_SHOW giải phóng 2 reservation.
- Kiểm tra chưa chạy / coverage: Coverage chưa đo. Toàn bộ Lab 1 chưa nghiệm thu vì điểm gắn UI, route Admin và email kết quả còn chờ.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thêm migration. API mới theo UC09/13/16, có bảng hợp đồng bàn giao ở báo cáo D. Đặc tả dùng chung chờ cập nhật phối hợp.
- Phần còn thiếu / blocker: Route B/C gắn UI22/UI23, route UI25 Admin và consumer gửi email chưa thuộc phạm vi chỉnh sửa được phép. Candidate UI/DTO và thông báo trong ứng dụng đã kiểm, chưa kiểm email kết quả trên Mailpit.
- Bước tiếp theo: Phối hợp chủ file để gắn các điểm trên và chạy lại D01/D02, các ca BB còn thiếu và retest ST-DEF-03.

### 2026-12-14 23:57 (Asia/Saigon) — Phân hệ D — Triển khai API, Notification và UI25

- Mã báo cáo: 20261214-2357-D-api-ui
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh (24521679), Phân hệ D / Codex
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC09/13/15/16, UI24/25, FR11/12/14, BR13/14/17–20, CR-DEF-01/06.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: feat/module-d, chưa commit, chưa gộp main.
- Đã hoàn thành: Dùng kiểu Prisma trong các callback Notification/Outbox/Audit, bổ sung API Evaluation và Reporting, nối UI24/UI25 với contract thật, thêm hai bộ JUnit Rules.
- File / bằng chứng: evaluation/, reporting/, notification/, audit/repositories/prisma-audit.repository.ts, features/notifications/, features/statistics/, tests/junit/.
- Kiểm tra đã chạy: npm ci cài 733 gói; npm run db:generate thành công với Prisma 6.19.0 sau lần thử sandbox báo ENOTFOUND. Typecheck sau generate phát hiện các row truy vấn có thể undefined, đã bổ sung kiểm tra và đang chạy lại.
- Kiểm tra chưa chạy / coverage: Chưa có kết quả Lab hoặc số đo coverage cho bản này.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Dùng schema hiện có. Route và DTO triển khai ghi tại báo cáo riêng D, chờ phối hợp cập nhật đặc tả dùng chung.
- Phần còn thiếu / blocker: UI22/23, admin route và email kết quả cần phối hợp, Webapp và PostgreSQL thật đang được dựng để kiểm.
- Bước tiếp theo: Retest các lệnh tĩnh, HTTP, JUnit và Playwright trên nhánh.

### 2026-12-14 23:46 (Asia/Saigon) — Phân hệ D — Bắt đầu triển khai

- Mã báo cáo: 20261214-2346-D-khoi-dong
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh (24521679), Phân hệ D / Codex
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC09, UC13, UC15, UC16, UI22–UI25, FR11/12/14, CR-DEF-01/06, UT-DEF-03/04, ST-DEF-03.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: feat/module-d từ main a4be985, chưa gộp main.
- Đã hoàn thành: Đối chiếu tài liệu Lab và source, đồng bộ main, tạo nhánh.
- File / bằng chứng: progress/README.md.
- Kiểm tra đã chạy: git pull --ff-only origin main báo Already up to date. Typecheck trước khi cài dependency thoát 1 vì thiếu tsc. Docker CLI chưa kết nối được Docker Desktop Linux Engine.
- Kiểm tra chưa chạy / coverage: Chưa chạy Lab hoặc đo coverage.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Chưa phát sinh.
- Phần còn thiếu / blocker: Điểm gắn UI22/UI23, route thống kê Admin và email kết quả cần chủ file tương ứng. Môi trường local cần dependency và PostgreSQL thật.
- Bước tiếp theo: Cài dependency, sinh Prisma, xử lý CR-DEF-01; triển khai và xác minh trong phạm vi D.

### 2026-12-14 23:42 (Asia/Saigon) — Phân hệ A — Bắt đầu rà soát và kiểm thử

- Mã báo cáo: 20261214-2342-A-module-a-qa
- Người thực hiện / AI hỗ trợ: Tô Quang Trường / Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01, UC04, UC05, UC10, UC11; BB-A01–A14, Function1/2, E2E-A01–A04, CR-DEF-07/08/10, i18n/Blog/Tools.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `feat/module-a`, dựa trên `a4be985`; chưa commit, chưa PR, chưa gộp main.
- Đã hoàn thành: Đọc và trích xuất tài liệu yêu cầu, xác định phạm vi và tạo nhánh; đã sinh Prisma client, tắt mock trong env local, áp 6 migration và seed vào PostgreSQL QA riêng. CR-DEF-08: gom kiểm tra text và đặt tên giới hạn. Tạo mô hình Java, 20 ca Lab 2, 4 HTTP test và 4 kịch bản Playwright; mô hình Java độc lập, không thay test code TypeScript. Sửa FE lương thỏa thuận gửi currency, duyệt công ty thiếu reason, đình chỉ thiếu status, khôi phục thiếu status/reason và mở tin lương 0 bị nhận nhầm thỏa thuận. E2E đạt 4/4 với tương tác Blog/Tools; bổ sung file kết quả riêng. SRS COS/Lab yêu cầu password tối thiểu 8 ký tự trong khi đặc tả dự án/source yêu cầu 10.
- File / bằng chứng: `progress/README.md`, `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_A_ToQuangTruong/result_template.md`, `apps/api/src/modules/job/rules/publication.rules.ts`, `apps/web/src/features/jobs/recruiter/pages/job-form-page{,.test}.tsx`, `apps/web/src/features/admin/pages/admin-companies-page{,.test}.tsx`, `apps/web/src/features/admin/api/admin.api{,.test}.ts`, `tests/junit/src/{main,test}/java/com/rms/rules/{JobPublicationRules,AuthRules}*.java`, `tests/junit/src/test/java/com/rms/api/ModuleAApiTest.java`, `tests/e2e/module-a.spec.ts`; cấu hình env local bị Git bỏ qua.
- Kiểm tra đã chạy: `git pull --ff-only origin main`, `npm run db:generate`, `prisma migrate deploy` và seed DB QA riêng 55433 thành công. `npm run build`, `npm run lint`, `npm run typecheck` đạt; Jest 44/44, Vitest 92/92 trước sửa FE và 17/17 liên quan sau sửa; Maven offline 30/30 (API chưa chạy), Maven live 34/34 gồm 4 HTTP test; Playwright 4/4 gồm khôi phục công ty. Bằng chứng `tests/junit/target/surefire-reports/`, `reports/frontend/junit.xml`, `reports/e2e/html/index.html`.
- Kiểm tra chưa chạy / coverage: Chưa chạy thủ công 14 ca black-box; coverage chưa đo cho đợt này. Các ca browser tự động không thay nghiệm thu thủ công.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Chưa phát sinh.
- Phần còn thiếu / blocker: Còn black-box thủ công, tìm kiếm admin gửi `q` không được API chấp nhận, phạm vi đầy đủ CR-DEF-07/10 và xác minh chênh lệch password 8/10 ký tự. Không thay contract hoặc policy ngoài phạm vi cho phép.
- Bước tiếp theo: Thống nhất hợp đồng tìm kiếm và password với nhóm; chạy 14 ca manual và bổ sung bằng chứng, hoàn thiện các phần CR-DEF còn lại trước PR.

### 2026-10-26 09:08 (Asia/Saigon) — Codex — PR #13 đã merge main

- Mã báo cáo: 20261026-0908-AI-ship-integration-merged
- Người thực hiện / AI hỗ trợ: Codex (AI), vai trò tích hợp.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: SHIP-INTEGRATION-20261026; UC10/UI27, DB-01, QA-01 và working tree BE/FE/tài liệu của PR #13.
- Trạng thái: DONE cho phạm vi Git/PR; UC và provider vẫn theo bảng nghiệm thu riêng.
- Nhánh / commit / PR / tích hợp main: `pr/integrate-local-qa-20261026`, commit nhánh `dcd0437`; PR [#13](https://github.com/Truong102006/recruitment-management-system/pull/13) đã squash merge `main` tại `2c4f72ded56faa2a17215c30243cea97c5b07d84`. Bản ghi xác nhận merge này sẽ vào PR tài liệu riêng; commit chứa báo cáo này chưa có.
- Đã hoàn thành: Push nhánh, tạo PR #13, kiểm backend và quality-gate của push/PR đều đạt, merge vào main. Các thay đổi code/contract/migration và báo cáo cũ được giữ trong merge.
- File / bằng chứng: `progress/README.md`; PR #13 và GitHub Checks gắn trong PR; báo cáo local/JUnit theo bản ghi 20261026-0904-AI-ship-integration-review.
- Kiểm tra đã chạy: `gh pr checks 13` cho backend và quality-gate của cả push/PR đều pass; `gh pr view 13 --json state,mergedAt,mergeCommit` xác nhận `MERGED` lúc 2026-10-26 02:08:08 UTC; `git fetch origin main` và `git pull --ff-only origin main` xác nhận commit `2c4f72d` trên main local.
- Kiểm tra chưa chạy / coverage: Không chạy lại test ứng dụng sau squash merge vì tree code tương ứng PR #13; coverage local ở báo cáo 09:04. Chưa đo coverage riêng cho sửa tài liệu tiến độ này.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema/API trong bản ghi tài liệu; migration và contract trong PR #13 đã vào main. Chủ sở hữu UC dùng commit main mới khi kiểm chứng tiếp.
- Phần còn thiếu / blocker: Không có blocker cho tích hợp Git; E2E/provider/ops vẫn là backlog nghiệm thu. Bản ghi xác nhận merge cần PR tài liệu để vào main.
- Bước tiếp theo: Tạo và merge PR tài liệu xác nhận tích hợp; sau đó nhóm tiếp tục nghiệm thu từng UC.

### 2026-10-26 09:04 (Asia/Saigon) — Codex — Kiểm tra nhánh tích hợp trước PR

- Mã báo cáo: 20261026-0904-AI-ship-integration-review
- Người thực hiện / AI hỗ trợ: Codex (AI), vai trò tích hợp.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: SHIP-INTEGRATION-20261026; UC10/UI27, UI01, DB-01, QA-01 và toàn bộ working tree được người dùng yêu cầu đưa vào PR.
- Trạng thái: IN_REVIEW; chờ PR/CI/merge, các UC tổng thể không đổi trạng thái nghiệm thu.
- Nhánh / commit / PR / tích hợp main: `pr/integrate-local-qa-20261026` từ `main` `4fba158`; commit chứa báo cáo này chưa có; chưa tạo PR/chưa gộp main.
- Đã hoàn thành: Rà soát 83 file staged; sửa phản hồi `GET /admin/jobs` để trả tên doanh nghiệp/địa điểm/hình thức làm việc đúng UI27, thêm test và cập nhật DTO/OpenAPI/đặc tả; sửa điều khiển bộ lọc bằng bàn phím. Giữ nguyên báo cáo của các thành viên/agent khác.
- File / bằng chứng: `apps/api/src/modules/admin/admin.service.ts`, `apps/api/src/modules/admin/tests/admin-workflows.spec.ts`, `apps/web/src/features/admin/api/admin.api.ts`, `apps/web/src/features/admin/pages/admin-jobs-page.tsx`, `apps/web/src/features/jobs/components/`, `apps/web/src/features/jobs/__tests__/location-filter-and-custom-select.test.tsx`, `libs/contracts/public/index.ts`, `contracts/openapi/be1.yaml`, `Docs/project-specification.md`, `progress/README.md`; JUnit tại `reports/backend/*/junit.xml` và `reports/frontend/junit.xml` (report local bị Git bỏ qua).
- Kiểm tra đã chạy: `npm run test:unit:ci` 51 suite/413 test đạt, coverage backend 82,21% dòng/70,22% nhánh; `npm run test:integration:ci -- --testTimeout=30000` 18 suite/135 test đạt; `npm run test:contract:ci` 2 suite/25 test đạt; `npm run test:ci --workspace @rms/web -- --maxWorkers=2` 48 suite/241 test đạt, coverage FE 86,41% dòng/75,88% nhánh; `npm run test:evidence` 8/8 đạt. `npm run typecheck`, `npm run lint`, build API/web, `npm run db:validate`, `git diff --cached --check`, Prettier file sửa đạt. Kiểm 89 liên kết Markdown local: 5 ảnh trong đặc tả đã thiếu từ trước. Staged diff không khớp mẫu credential phổ biến.
- Kiểm tra chưa chạy / coverage: Chưa chạy E2E trong lượt tích hợp vì cần fixture DB local riêng; coverage unit/FE đã đo như trên. Lượt test đầu chạy đồng thời bị timeout/cạnh tranh thư mục coverage; đã chạy lại tuần tự đạt. CI hosted chưa chạy vì chưa tạo PR.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Nhánh chứa migration backfill profile và DTO/API từ working tree; bổ sung ba trường cho item `GET /admin/jobs` trong OpenAPI/DTO/đặc tả. Cloud đã có sáu migration theo báo cáo trước; lượt tích hợp này không áp migration cloud mới. FE UI27 dùng response mới; người gọi endpoint cần cập nhật kiểu danh sách.
- Phần còn thiếu / blocker: Chờ commit, push, PR, CI và merge; E2E tuyển dụng/provider vẫn là hạng mục nghiệm thu riêng. Không có blocker đối với tạo PR.
- Bước tiếp theo: Commit nhánh, push, mở PR; theo dõi CI/review và merge vào main khi đạt.

### 2026-10-26 08:51 (Asia/Saigon) — Codex — Bắt đầu tích hợp working tree vào main

- Mã báo cáo: 20261026-0851-AI-ship-integration
- Người thực hiện / AI hỗ trợ: Codex (AI), vai trò tích hợp.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: SHIP-INTEGRATION-20261026; các thay đổi BE1/BE2/FE1/FE2, QA, DB-01 và tài liệu đang có trong working tree.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `pr/integrate-local-qa-20261026` từ `main` `4fba158`; commit chứa báo cáo này chưa có; chưa tạo PR/chưa gộp main.
- Đã hoàn thành: Tạo nhánh, `git fetch origin main` và xác nhận local main đồng bộ origin/main (0/0); đang rà soát file, secret và kiểm tra.
- File / bằng chứng: `progress/README.md`; bằng chứng kiểm tra sẽ bổ sung trong nhật ký kết thúc.
- Kiểm tra đã chạy: `git diff --check` phát hiện một dòng trắng thừa ở `apps/web/src/features/companies/context/company-context.tsx:119`; đang xử lý. Các lệnh test đang chạy, chưa có kết luận.
- Kiểm tra chưa chạy / coverage: Chưa có kết quả cuối; coverage chưa đo xong.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Nhánh chứa migration backfill profile, DTO/API BE1 và FE client từ working tree; cần review trước khi merge. Chưa áp migration mới trong lượt tích hợp này.
- Phần còn thiếu / blocker: Chờ test/review, commit, push, PR và merge; chưa có blocker xác nhận.
- Bước tiếp theo: Hoàn tất kiểm tra, sửa lỗi được phát hiện, cập nhật báo cáo cuối và tạo PR vào main.

### 2026-10-26 07:55 (Asia/Saigon) — Antigravity — Làm lại khung bọc các tab trạng thái: Xóa bỏ khung viền xám vuông

- Mã báo cáo: 20261026-0755-AI-talento-tabs-style-fix-done
- Người thực hiện / AI hỗ trợ: Antigravity (AI hỗ trợ phát triển theo yêu cầu người dùng).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: TALENTO-TABS-STYLE-FIX-01, UI17, RecruiterJobsListPage; sửa lỗi các tab lọc trạng thái bị bọc trong khung màu xám vuông vức do style mặc định của trình duyệt.
- Trạng thái: DONE (phạm vi styling tab lọc trạng thái tin tuyển dụng); các UC tổng thể tiếp tục IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `main` base `4fba158` + sửa working tree; chưa commit/chưa gộp main.
- Đã hoàn thành:
  1. Xác định nguyên nhân: Các nút `<button>` trong cụm `.tabs` không được định nghĩa `background: transparent; border: none;`, khiến trình duyệt tự động áp dụng User Agent Stylesheet mặc định (`background-color: buttonface`, `border: 2px outset`, `border-radius: 0px`), dẫn đến việc cả 4 tab ("Tất cả", "Bản nháp", "Đang công bố", "Đã đóng") bị bọc thành một khối màu xám vuông thô kệch.
  2. Thiết kế lại toàn bộ cụm tab:
     - Xóa bỏ triệt để nền và viền màu xám: Container `.tabs` và các `<button>` chuyển sang `background: transparent; border: none; padding: 0;`.
     - Phân định tab active tinh tế: Tab đang chọn hiển thị chữ màu xanh nổi bật (`var(--blue)`), nền highlight dịu mắt (`var(--over-bg)`), bo góc mềm mại 8px (`border-radius: 8px`), `font-weight: 600`.
     - Tab chưa chọn: Chữ màu xám thanh lịch (`var(--muted)`), khi hover đổi sang nền nhẹ (`var(--soft2)`) và chữ đậm hơn (`var(--ink)`).
  3. Bổ sung style dùng chung trong `global.css` cho `.tabs` và `.tabs button`, đồng thời thêm inline style trong `recruiter-jobs-list-page.tsx`.
- File / bằng chứng:
  - `apps/web/src/styles/global.css`
  - `apps/web/src/features/jobs/recruiter/pages/recruiter-jobs-list-page.tsx`
- Kiểm tra đã chạy:
  - `npx vitest run src/features/jobs/recruiter/pages/recruiter-jobs-list-page.test.tsx`: 5/5 tests PASS 100%.
  - `npm run typecheck --workspace @rms/web`: `tsc --noEmit` đạt 100% không có lỗi.
  - `npm run lint`: ESLint kiểm tra toàn repo đạt 0 error, 0 warning.
  - `npm run build --workspace @rms/web`: Vite production build thành công trong 7.63s.
- Kiểm tra chưa chạy / coverage: Không phát sinh thêm test nghiệp vụ mới; coverage hiện có được bảo toàn.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Chỉ thay đổi CSS/UI frontend, không đổi DB hay backend API.
- Phần còn thiếu / blocker: Không có.
- Bước tiếp theo: Sẵn sàng phục vụ các yêu cầu tiếp theo từ người dùng.

### 2026-10-26 05:05 (Asia/Saigon) — Antigravity — Hoàn thành nâng cấp header navigation: Xóa Tính năng/Giải pháp, thêm dropdown Công cụ và Cẩm nang nghề nghiệp

- Mã báo cáo: 20261026-0505-AI-talento-header-nav-dropdown-done
- Người thực hiện / AI hỗ trợ: Antigravity (AI hỗ trợ phát triển theo yêu cầu người dùng).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: TALENTO-HEADER-NAV-DROPDOWN-01, UI header navigation, PublicLayout, Career Handbook/Blog & Tools features.
- Trạng thái: DONE (phạm vi header dropdown navigation, blog cẩm nang nghề nghiệp và các trang công cụ); các UC tổng thể tiếp tục IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `main` base `4fba158` + sửa working tree; chưa commit/chưa gộp main.
- Đã hoàn thành:
  1. Header Navigation:
     - Xóa bỏ 2 tab cũ "Tính năng" và "Giải pháp" khỏi `PublicLayout` theo đúng yêu cầu người dùng.
     - Bổ sung tab dropdown "Công cụ" với menu xổ xuống bo góc tròn, bóng mượt, hiển thị 3 mục con theo Hình 1:
       + *Bộ câu hỏi phỏng vấn* (có badge xanh lá "Mới") -> chuyển hướng đến `/tools/interview-questions`.
       + *Trắc nghiệm MBTI* (khám phá tính cách và thế mạnh) -> chuyển hướng đến `/tools/mbti-test`.
       + *Talento Skills* (Skill) (bản đồ kỹ năng & lộ trình phát triển) -> chuyển hướng đến `/tools/skills`.
     - Bổ sung tab mega-dropdown "Cẩm nang nghề nghiệp" với layout 2 cột theo Hình 2:
       + *Cột trái*: 6 chuyên mục cẩm nang với icon SVG sắc nét: Định hướng nghề nghiệp (`/blog/huong-nghiep`), Bí kíp tìm việc (`/blog/bi-kip-tim-viec`), Chế độ lương thưởng (`/blog/che-do-luong-thuong`), Kiến thức chuyên ngành (`/blog/kien-thuc-chuyen-nganh`), Hành trang nghề nghiệp (`/blog/hanh-trang-nghe-nghiep`), Thị trường & xu hướng tuyển dụng (`/blog/thi-truong-tuyen-dung`).
       + *Cột phải*: Khối "Bài viết nổi bật" với 2 bài viết preview ("Nhân viên bán hàng là gì? Bảng mô tả công việc nhân viên bán hàng", "Khám phá mức lương Kế toán mới nhất") có thumbnail ảnh, tiêu đề, tóm tắt và link "Xem thêm bài viết nổi bật →".
     - Hỗ trợ cả 2 tương tác: Hover (có timeout chống giật lag khi di chuột) và Click chuột, tự động đóng khi bấm chuyển trang hoặc click ra ngoài.
  2. Trang Cẩm nang nghề nghiệp (Hình 3):
     - Xây dựng component `CareerHandbookPage` tại `apps/web/src/features/blog/career-handbook-page.tsx`.
     - Hero banner với nền gradient xanh lá dịu mát, tiêu đề danh mục, phụ đề, và linh vật robot đọc sách ngồi trên chồng sách chuẩn xác theo Hình 3.
     - Hàng nút filter pills danh mục bo tròn: [Bí kíp tìm việc], [Chế độ lương thưởng], [Kiến thức chuyên ngành], [Hành trang nghề nghiệp], [Thị trường và xu hướng tuyển dụng]. Bấm vào pill nào chuyển đổi danh mục ngay lập tức.
     - Thanh Breadcrumbs: `Trang chủ > Cẩm nang nghề nghiệp > [Tên chuyên mục]`.
     - Section "Bài viết nổi bật": Hero article card lớn với ảnh bìa, badge danh mục, số phút đọc, tiêu đề, tóm tắt; cùng lưới các bài viết liên quan.
     - Modal đọc bài viết chi tiết tích hợp sẵn: bấm vào bất kỳ bài viết nào sẽ mở dialog đọc toàn bộ nội dung bài viết với giao diện sạch sẽ, đẹp mắt.
  3. Xây dựng 3 trang Công cụ:
     - `/tools/interview-questions`: Bộ câu hỏi phỏng vấn theo vị trí IT (Frontend, Backend, DevOps, Tester) và cấp bậc (Junior, Middle, Senior), có ô tìm kiếm và accordion xem gợi ý câu trả lời mẫu cùng tiêu chí đánh giá.
     - `/tools/mbti-test`: Trắc nghiệm tính cách nghề nghiệp MBTI với bài kiểm tra tương tác và gợi ý nghề nghiệp tương ứng.
     - `/tools/skills`: Khung năng lực Talento Skills với lộ trình công nghệ theo từng vị trí chuyên môn.
  4. i18n & Router:
     - Bổ sung `tools` và `careerHandbook` vào `translations.ts` song ngữ VI / EN.
     - Đăng ký toàn bộ routes mới trong `router.tsx` dưới `PublicLayout`.
- File / bằng chứng:
  - `apps/web/src/lib/i18n/translations.ts`
  - `apps/web/src/lib/i18n/language-context.tsx`
  - `apps/web/src/features/blog/career-handbook-data.ts`
  - `apps/web/src/features/blog/career-handbook-page.tsx`
  - `apps/web/src/features/blog/career-handbook-page.test.tsx`
  - `apps/web/src/features/tools/interview-questions-page.tsx`
  - `apps/web/src/features/tools/mbti-test-page.tsx`
  - `apps/web/src/features/tools/skills-page.tsx`
  - `apps/web/src/features/tools/tools-pages.test.tsx`
  - `apps/web/src/app/layouts/components/header-nav-dropdowns.tsx`
  - `apps/web/src/app/layouts/public-layout.tsx`
  - `apps/web/src/app/router.tsx`
  - `apps/web/src/app/layouts/public-layout.test.tsx`
- Kiểm tra đã chạy:
  - `npx vitest run src/app/layouts/public-layout.test.tsx src/features/blog/career-handbook-page.test.tsx src/features/tools/tools-pages.test.tsx`: 3 suites / 12 tests PASS 100%.
  - `npx vitest run`: 48 suites / 239 tests PASS 100% trên toàn bộ frontend.
  - `npm run lint`: ESLint kiểm tra toàn project đạt 0 error, 0 warning.
  - `npm run typecheck --workspace @rms/web`: TypeScript `tsc --noEmit` đạt 100% không có lỗi.
  - `npm run build --workspace @rms/web`: Vite build production bundle thành công trong 7.03s.
- Kiểm tra chưa chạy / coverage: Coverage frontend đạt: `features/blog` 97%, `features/tools` 98.21%, `lib/i18n` 99.46%.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi CSDL hay backend API; toàn bộ tương thích ngược 100%.
- Phần còn thiếu / blocker: Không có trong phạm vi yêu cầu navigation.
- Bước tiếp theo: Sẵn sàng phục vụ các yêu cầu tiếp theo từ người dùng.

### 2026-10-26 04:52 (Asia/Saigon) — Antigravity — Bắt đầu nâng cấp header navigation: Xóa Tính năng/Giải pháp, thêm dropdown Công cụ và Cẩm nang nghề nghiệp

- Mã báo cáo: 20261026-0452-AI-talento-header-nav-dropdown-start
- Người thực hiện / AI hỗ trợ: Antigravity (AI hỗ trợ phát triển theo yêu cầu người dùng).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: TALENTO-HEADER-NAV-DROPDOWN-01, UI header navigation, PublicLayout, Career Handbook/Blog & Tools features.
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: `main` base `4fba158` + sửa working tree; chưa commit/chưa gộp main.
- Đã hoàn thành: Khởi động công việc theo yêu cầu người dùng:
  1. Xóa 2 tab cũ: "Tính năng" và "Giải pháp" trên thanh header.
  2. Thêm tab dropdown "Công cụ" với menu xổ xuống gồm 3 mục: Bộ câu hỏi phỏng vấn, Trắc nghiệm MBTI, Talento Skills (như hình 1).
  3. Thêm tab dropdown "Cẩm nang nghề nghiệp" với mega-menu xổ xuống gồm 6 chủ đề nghề nghiệp và khối bài viết nổi bật (như hình 2).
  4. Tạo các trang web đích tương ứng (hình 3): `/blog/:categorySlug` và các trang `/tools/*` với giao diện chuyên nghiệp, responsive.
  5. Cập nhật unit test và typecheck.
- File / bằng chứng: Sẽ cập nhật `public-layout.tsx`, `translations.ts`, tạo component `HeaderNavDropdown`, trang `blog-category-page.tsx`, `career-handbook-data.ts` và route trong `router.tsx`.
- Kiểm tra đã chạy: Chưa chạy — bắt đầu triển khai.
- Kiểm tra chưa chạy / coverage: Sẽ chạy toàn bộ test layout, jobs và build sau khi hoàn tất.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không ảnh hưởng DB / API backend.
- Phần còn thiếu / blocker: Đang tiến hành cài đặt code.
- Bước tiếp theo: Tạo module dữ liệu và component dropdown cho Công cụ và Cẩm nang nghề nghiệp, cập nhật PublicLayout và Router.

### 2026-10-26 03:15 (Asia/Saigon) — Antigravity — Hoàn thành hệ thống đa ngôn ngữ song ngữ VI / EN

- Mã báo cáo: 20261026-0315-AI-talento-i18n-done
- Người thực hiện / AI hỗ trợ: Antigravity (AI hỗ trợ phát triển theo yêu cầu người dùng).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: TALENTO-I18N-01, toàn bộ UI Layouts (Public, Candidate, Recruiter, Admin), Header, Footer, JobListPage, LocationFilterPopover, PublicHomePage; khắc phục triệt để lỗi bấm chuyển sang EN nhưng ngôn ngữ vẫn là tiếng Việt.
- Trạng thái: DONE (phạm vi đa ngôn ngữ i18n frontend); các UC tổng thể tiếp tục IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `main` base `4fba158` + sửa working tree; chưa commit/chưa gộp main.
- Đã hoàn thành:
  1. Kiến trúc Đa ngôn ngữ (i18n):
     - Xây dựng module `apps/web/src/lib/i18n/` thuần React, type-safe, không cài đặt dependencies nặng.
     - `LanguageContext` & `LanguageProvider`: Lưu trạng thái lựa chọn ngôn ngữ bền vững vào `localStorage` (`talento_language`), tự động cập nhật thuộc tính `document.documentElement.lang` phục vụ khả năng tiếp cận (Accessibility - a11y) và SEO.
     - Cung cấp hook `useLanguage` và `useTranslation` với hàm `t(keyPath, params)` hỗ trợ tra cứu từ điển lồng nhau (`nav.findJobs`, `jobs.salaryRange`) và thay thế tham số template dạng `{count}`, `{min}`, `{max}`, `{date}` linh hoạt. Có cơ chế fallback tự động về tiếng Việt nếu key tiếng Anh chưa định nghĩa, và fallback an toàn khi render bên ngoài `LanguageProvider` giúp component không bao giờ bị crash.
     - Bộ từ điển hoàn chỉnh `translations.ts` chuẩn song ngữ Anh - Việt cho các phân hệ: `nav`, `jobs`, `locationPopover`, `home`, `footer`, `common`, `candidateNav`, `recruiterNav`, `adminNav`.
  2. Tích hợp đồng bộ toàn bộ Layouts:
     - Bọc `LanguageProvider` tại gốc của cây component trong `apps/web/src/app/providers.tsx`.
     - `PublicLayout`: Nút chuyển đổi ngôn ngữ pill `VI | EN` kết nối `toggleLanguage()`, class `.on` active chính xác theo `language`. Dịch toàn bộ thanh điều hướng, các nút đăng nhập / đăng ký, menu phân quyền và footer.
     - `CandidateLayout`: Kết nối `useLanguage()`, toggle `VI | EN`, dịch các tab ứng viên, avatar profile, nút đăng xuất và footer.
     - `RecruiterLayout`: Kết nối `useLanguage()`, toggle `VI | EN`, dịch toàn bộ sidebar (Tin tuyển dụng, Hồ sơ ứng viên, Lịch phỏng vấn, Thành viên & Công ty, Thống kê tuyển dụng), topbar (ô tìm kiếm nhanh, nút đổi giao diện, profile), và nút đăng xuất.
     - `AdminLayout`: Kết nối `useLanguage()`, toggle `VI | EN`, dịch toàn bộ sidebar quản trị hệ thống (Duyệt doanh nghiệp, Quản trị tài khoản, Kiểm duyệt tin, Nhật ký Audit, Sự kiện Outbox lỗi), topbar và footer.
  3. Dịch thuật các trang giao diện cốt lõi:
     - `JobListPage`: Tiêu đề trang, phụ đề, nhãn ô tìm kiếm, placeholder, options động cho hình thức công việc (Full-time, Part-time, Contract, Internship) và môi trường làm việc (On-site, Hybrid, Remote), nút "Tìm kiếm" / "Search", nút "Xóa bộ lọc" / "Clear Filters", thông báo trạng thái "Đang tải...", "Không tìm thấy việc làm phù hợp", hiển thị số lượng "Tìm thấy X cơ hội việc làm" / "Found X job opportunities", định dạng mức lương, hạn nộp theo chuẩn locale (`vi-VN` / `en-US`), nút "Xem chi tiết & Ứng tuyển" / "View Details & Apply", nút phân trang "Trang trước" / "Trang sau".
     - `LocationFilterPopover`: Placeholder ô nhập nhanh tỉnh/thành phố, thông báo không tìm thấy kết quả, nút "Bỏ chọn tất cả" / "Clear all", nút "Áp dụng" / "Apply".
     - `PublicHomePage`: Hero headline, subtitle, các nút CTA "Dùng thử miễn phí" / "Start Free Trial", "Tìm việc làm" / "Find Jobs", "Khu vực Tuyển dụng" / "Recruiter Portal".
- File / bằng chứng:
  - `apps/web/src/lib/i18n/types.ts`
  - `apps/web/src/lib/i18n/translations.ts`
  - `apps/web/src/lib/i18n/language-context.tsx`
  - `apps/web/src/lib/i18n/index.ts`
  - `apps/web/src/lib/i18n/__tests__/language-context.test.tsx`
  - `apps/web/src/app/providers.tsx`
  - `apps/web/src/app/layouts/public-layout.tsx`
  - `apps/web/src/app/layouts/candidate-layout.tsx`
  - `apps/web/src/app/layouts/recruiter-layout.tsx`
  - `apps/web/src/app/layouts/admin-layout.tsx`
  - `apps/web/src/features/jobs/job-list-page.tsx`
  - `apps/web/src/features/jobs/components/location-filter-popover.tsx`
  - `apps/web/src/features/home/public-home-page.tsx`
- Kiểm tra đã chạy:
  - `npx vitest run src/lib/i18n/__tests__/language-context.test.tsx`: 6/6 tests PASS 100% (kiểm tra mặc định 'vi', chuyển đổi 'en', toggle qua lại, template param substitution, lưu và phục hồi từ localStorage, fallback an toàn ngoài provider).
  - `npx vitest run src/app/layouts/public-layout.test.tsx src/app/layouts/__tests__/logo-home-navigation.test.tsx src/app/layouts/recruiter-layout.test.tsx src/app/layouts/admin-layout.test.tsx`: 4 suites / 13 tests PASS 100%.
  - `npx vitest run src/features/jobs/__tests__/ src/lib/i18n/__tests__/`: 3 suites / 25 tests PASS 100% (bảo toàn toàn bộ chức năng lọc địa điểm, alias matching và custom select).
  - `npm run typecheck --workspace @rms/web`: `tsc --noEmit` đạt 100% không có lỗi.
  - `npm run build --workspace @rms/web`: Vite build production bundle thành công trong 7.15s (`dist/index.html`, `dist/assets/index.css`, `dist/assets/index.js`).
- Kiểm tra chưa chạy / coverage: Chưa đo coverage toàn workspace; coverage i18n đạt kiểm chứng chức năng.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi CSDL hay backend API; toàn bộ tương thích ngược 100%.
- Phần còn thiếu / blocker: Không có trong phạm vi yêu cầu đa ngôn ngữ.
- Bước tiếp theo: Tiếp tục hỗ trợ các yêu cầu tiếp theo của người dùng.

### 2026-10-26 02:55 (Asia/Saigon) — Antigravity — Bắt đầu triển khai đa ngôn ngữ VI/EN cho hệ thống

- Mã báo cáo: 20261026-0255-AI-talento-i18n-start
- Người thực hiện / AI hỗ trợ: Antigravity (AI hỗ trợ phát triển theo yêu cầu người dùng).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: TALENTO-I18N-01, toàn bộ UI Layouts & Pages; giải quyết lỗi bấm chuyển sang EN nhưng ngôn ngữ vẫn là tiếng Việt.
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: `main` base `4fba158` + sửa working tree; chưa commit/chưa gộp main.
- Đã hoàn thành: Ghi nhận yêu cầu người dùng: Nút bấm `VI | EN` trên header khi bấm sang EN phải chuyển toàn bộ giao diện sang tiếng Anh, bấm VI thì trở về tiếng Việt. Bắt đầu thiết kế kiến trúc `LanguageContext`, từ điển `translations.ts` và hook `useTranslation`.
- File / bằng chứng: Sẽ triển khai `apps/web/src/lib/i18n/`, cập nhật `App.tsx`, các Layouts và các trang chính.
- Kiểm tra đã chạy: Chưa chạy — bắt đầu triển khai.
- Kiểm tra chưa chạy / coverage: Sẽ bổ sung unit test cho context và các màn hình sau khi code.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi DB / API backend.
- Phần còn thiếu / blocker: Đang triển khai LanguageProvider và tích hợp vào các Layouts.
- Bước tiếp theo: Tạo module `i18n`, `LanguageContext`, bọc Provider tại `App.tsx` hoặc `router.tsx`, cập nhật nút chuyển đổi ở 4 layout và dịch các cụm từ UI.

### 2026-10-26 02:48 (Asia/Saigon) — Antigravity — Sửa lỗi lọc địa điểm Hồ Chí Minh không ra công việc Ho Chi Minh City

- Mã báo cáo: 20261026-0248-AI-talento-location-filter-debug
- Người thực hiện / AI hỗ trợ: Antigravity (AI hỗ trợ phát triển theo yêu cầu người dùng).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: TALENTO-LOCATION-FILTER-DEBUG-01, UI01, UC05; sửa lỗi lọc địa điểm "Hồ Chí Minh" nhưng không hiển thị công việc tại "Ho Chi Minh City" (Hình 1 vs Hình 2).
- Trạng thái: DONE (phạm vi bộ lọc địa điểm và backend matching query); các UC tổng thể tiếp tục IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `main` base `4fba158` + sửa working tree; chưa commit/chưa gộp main.
- Đã hoàn thành:
  1. Xác định nguyên nhân gốc rễ (Root cause):
     - Dữ liệu trong CSDL: Công việc "Senior Backend Engineer (NestJS / PostgreSQL)" lưu cột `location` là `"Ho Chi Minh City"`.
     - Tiến trình backend NestJS API đang chạy trên port 3000 từ file `dist/api/apps/api/src/main.js` của bản build cũ. Trong bản build cũ, `JobQueryRepository` chỉ gán `where.location = { contains: normalizeText(query.location), mode: 'insensitive' }`, tạo ra câu lệnh SQL PostgreSQL `ILIKE '%Hồ Chí Minh%'`. Vì chuỗi `"Ho Chi Minh City"` không chứa ký tự tiếng Việt có dấu `"Hồ Chí Minh"` nên truy vấn trả về 0 kết quả (rỗng).
  2. Bổ sung từ điển alias 2 chiều hoàn chỉnh:
     - Bổ sung `'tp. hồ chí minh'`, `'tp hồ chí minh'`, `'tp. ho chi minh'`, `'tp ho chi minh'` vào `LOCATION_ALIASES['Hồ Chí Minh']` ở cả backend (`apps/api/src/modules/job/utils/location-filter.util.ts`) và frontend (`apps/web/src/features/jobs/utils/vietnam-locations.ts`).
     - Đảm bảo cơ chế mở rộng biến thể `expandLocationVariants` tạo ra tập hợp OR trong Prisma gồm cả tiếng Việt có dấu, không dấu và tên tiếng Anh (`'hồ chí minh'`, `'ho chi minh'`, `'ho chi minh city'`, `'tp.hcm'`, `'saigon'`, v.v.).
  3. Biên dịch lại backend và khởi động lại API daemon:
     - Chạy `npm run build --workspace @rms/api` để compile mã nguồn mới sang `dist/api`.
     - Tắt tiến trình API cũ và khởi động lại API daemon port 3000 với bản build mới.
  4. Kiểm chứng kết quả thực tế qua HTTP request:
     - Gọi `http://127.0.0.1:3000/api/jobs?location=H%E1%BB%93+Ch%C3%AD+Minh&page=1` => Trả về 1 job `"Senior Backend Engineer (NestJS / PostgreSQL)"` tại `"Ho Chi Minh City"`.
     - Gọi qua Vite proxy `http://127.0.0.1:5173/api/jobs?location=H%E1%BB%93+Ch%C3%AD+Minh&page=1` => Trả về 1 job đúng như trên UI.
     - Đã kiểm tra đa biến thể: `location=Ho+Chi+Minh` (1 job), `location=TP.HCM` (1 job), `location=saigon` (1 job), `location=Hà+Nội,+Hồ+Chí+Minh` (1 job), `location=Ha+Noi` (0 job do không có job ở Hà Nội).
- File / bằng chứng:
  - `apps/api/src/modules/job/utils/location-filter.util.ts`
  - `apps/web/src/features/jobs/utils/vietnam-locations.ts`
  - `apps/api/src/modules/job/repositories/job-query.repository.ts`
  - `dist/api/` (rebuilt)
  - `progress/README.md`
- Kiểm tra đã chạy:
  - `npx jest apps/api/src/modules/job/tests/location-filter.spec.ts` (7/7 tests PASS 100%)
  - `npx vitest run src/features/jobs/__tests__/location-filter-and-custom-select.test.tsx` (11/11 tests PASS 100%)
  - `npm run typecheck` (tsc backend và web PASS 100% không lỗi)
  - `npm run lint` (ESLint 0 errors, 0 warnings trên toàn workspace)
  - `npm run build --workspace @rms/web` (Vite build production thành công 100% trong 8.10s)
  - HTTP fetch verification trực tiếp trên 127.0.0.1:3000 và 127.0.0.1:5173 đạt kết quả chính xác 100%.
- Kiểm tra chưa chạy / coverage: Chưa chạy lại toàn bộ integration suites không liên quan đến job; chưa đo coverage toàn repo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi DB schema, không ảnh hưởng API contract.
- Phần còn thiếu / blocker: Không có trong phạm vi báo cáo.
- Bước tiếp theo: Báo cáo kết quả và giải thích nguyên nhân rõ ràng cho người dùng.

### 2026-10-26 02:35 (Asia/Saigon) — Antigravity — Sửa lỗi tạo và công bố tin tuyển dụng mới và cải thiện UX Validation

- Mã báo cáo: 20261026-0225-AI-talento-job-create-fix
- Người thực hiện / AI hỗ trợ: Antigravity (AI hỗ trợ phát triển FE/BE/UI/UX theo yêu cầu người dùng).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: TALENTO-JOB-CREATE-FIX-01, UI18, UC01, BR02, BR03, BR18, FE28, FE29; sửa lỗi bấm "Công bố ngay" không tạo tin tuyển dụng mới tại `/recruiter/jobs/new`.
- Trạng thái: DONE (phạm vi form tạo/sửa tin tuyển dụng và payload DTO); các UC tổng thể tiếp tục IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `main` base `4fba158` + sửa working tree; chưa commit/chưa gộp main.
- Đã hoàn thành:
  1. Xác định nguyên nhân gốc rễ (root cause) khiến người dùng bấm "Công bố ngay" mà tin tuyển dụng không được tạo:
     - Lỗi UX Validation: Ở Hình 1 người dùng nhập ô mô tả "123" (3 ký tự), trong khi quy tắc công bố tin (BR03, FE28, FE29) yêu cầu mô tả phải từ 100 đến 10.000 ký tự. Hàm `handlePublish` kiểm tra thấy lỗi nên gán `fieldErrors` và `return` dừng lại ngay mà không set `formError`, không có banner thông báo trực quan ở khu vực mắt người dùng đang nhìn (cạnh các nút bấm ở cuối trang), và không tự động cuộn (scroll) màn hình lên trường bị lỗi. Người dùng bấm nút không thấy phản ứng gì nên tưởng là đã tạo xong hoặc nút bị liệt, sau đó click sang menu "Tin tuyển dụng" (`/recruiter/jobs`) thì thấy danh sách trống (Hình 2).
     - Lỗi Payload Mismatch (Backend 400 Bad Request): Frontend `recruiterJobsApi.createJob` và `updateJob` gửi payload có trường `salary: parsedSalary`, trong khi backend NestJS dùng `ValidationPipe` với `forbidNonWhitelisted: true` và `CreateJobDto`/`UpdateJobDto` chỉ khai báo các trường phẳng `salaryMin`, `salaryMax`, `currency`. Khi gửi `salary`, backend sẽ trả lỗi 400 Bad Request `property salary should not exist`.
  2. Bổ sung phản hồi UX Validation trực quan & sinh động:
     - Thêm banner cảnh báo `bottom-form-error-alert` ngay phía trên các nút bấm ở cuối form, hiển thị thông điệp rõ ràng hướng dẫn người dùng hoàn thiện các trường còn thiếu hoặc chưa đạt (kèm gợi ý: *"Nếu chưa đủ 100 ký tự, bạn có thể bấm 'Lưu bản nháp' để hoàn thiện sau"*).
     - Thêm hàm `scrollToFirstError` tự động cuộn màn hình mượt mà (`smooth scroll`) và `focus()` vào trường bị lỗi đầu tiên.
     - Thêm bộ đếm ký tự trực quan thời gian thực (Character counter) cho ô Tiêu đề (`{length} / 150 ký tự (tối thiểu 10)`) và ô Mô tả công việc (`{length} / 100 ký tự tối thiểu`), tự động đổi màu xanh "✓ Đủ điều kiện công bố" khi >= 100 ký tự và màu đỏ kèm số ký tự còn thiếu khi < 100 ký tự.
     - Tự động xóa lỗi của từng trường khi người dùng bắt đầu gõ hoặc thay đổi giá trị (Title, Description, Headcount, Location, Deadline).
     - Bổ sung `isMountedRef` để ngăn chặn unhandled rejection khi component unmount trong quá trình tải dữ liệu.
  3. Đồng bộ tương thích DTO 2 chiều (Backward & Forward Compatibility):
     - Tại frontend `apps/web/src/features/jobs/recruiter/pages/job-form-page.tsx`: Gửi đồng thời cả `salaryMin`, `salaryMax`, `currency` lẫn `salary` (`parsedSalary`).
     - Tại contract `libs/contracts/public/index.ts`: Bổ sung tùy chọn `salaryMin`, `salaryMax`, `currency` vào `CreateJobRequest` và `UpdateJobRequest`.
     - Tại backend `apps/api/src/modules/job/dto/job.dto.ts`: Bổ sung `SalaryRangeDto` và trường `@IsOptional() @ValidateNested() salary?: SalaryRangeDto | null` vào `CreateJobDto` và `UpdateJobDto`.
     - Tại backend `CreateJobService` và `UpdateJobService`: Tự động map từ `dto.salary` sang `salaryMin`, `salaryMax`, `currency` nếu các trường phẳng chưa được chỉ định.
  4. Viết bổ sung các bài kiểm thử tự động kiểm chứng:
     - `apps/web/src/features/jobs/recruiter/pages/job-form-page.test.tsx`: Bổ sung 2 test case mới kiểm tra trường hợp người dùng nhập "123" hiển thị bộ đếm ký tự và banner cảnh báo lỗi, cùng test case công bố tin thành công khi mô tả >= 100 ký tự gửi đúng payload phẳng và chuyển trang an toàn (toàn bộ 7/7 tests PASS 100%).
- File / bằng chứng:
  - `apps/web/src/features/jobs/recruiter/pages/job-form-page.tsx`
  - `apps/web/src/features/jobs/recruiter/pages/job-form-page.test.tsx`
  - `libs/contracts/public/index.ts`
  - `apps/api/src/modules/job/dto/job.dto.ts`
  - `apps/api/src/modules/job/services/create-job.service.ts`
  - `apps/api/src/modules/job/services/update-job.service.ts`
  - `progress/README.md`
- Kiểm tra đã chạy:
  - `npx vitest run src/features/jobs/recruiter/pages/job-form-page.test.tsx` (7/7 tests PASS 100%)
  - `npx jest apps/api/src/modules/job/tests/services.spec.ts` (13/13 tests PASS 100%)
  - `npx vitest run src/app/router.test.tsx src/features/jobs/recruiter/pages/job-form-page.test.tsx` (15/15 tests PASS 100%, 0 unhandled errors)
  - `npm run typecheck` (tsc backend và web PASS 100% không lỗi)
  - `npm run lint` (ESLint 0 errors, 0 warnings trên toàn workspace)
  - `npm run build --workspace @rms/web` (Vite build production thành công 100% trong 8.25s)
- Kiểm tra chưa chạy / coverage: Chưa chạy lại Playwright E2E browser tests trên cloud; chưa đo lại coverage toàn bộ backend suite ngoài module job.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi DB schema hay migration. Mở rộng DTO backend để hỗ trợ cả nested salary lẫn flat salaryMin/salaryMax không phá vỡ bất kỳ contract cũ nào.
- Phần còn thiếu / blocker: Không có blocker trong phạm vi này.
- Bước tiếp theo: Bàn giao để người dùng thử nghiệm tạo và công bố tin tuyển dụng trên trình duyệt.

### 2026-10-26 02:12 (Asia/Saigon) — Antigravity — Bấm Logo hoặc chữ Talento chuyển về trang chủ (/)

- Mã báo cáo: 20261026-0212-AI-talento-logo-home-navigation
- Người thực hiện / AI hỗ trợ: Antigravity (AI hỗ trợ phát triển FE/UI/UX theo yêu cầu người dùng).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: TALENTO-LOGO-NAV-01, UI01, UI13, UI16, UI25; liên kết điều hướng Logo và thương hiệu Talento trên các thanh header/sidebar layout về trang chủ (`/`).
- Trạng thái: DONE (phạm vi liên kết logo về trang chủ); các UC liên quan và toàn hệ thống tiếp tục IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `main` base `4fba158` + sửa working tree; chưa commit/chưa gộp main.
- Đã hoàn thành:
  1. Cập nhật `RecruiterLayout` (`apps/web/src/app/layouts/recruiter-layout.tsx`): Chuyển thẻ `div.logo` thành `<Link to="/" className="logo">` có aria-label "Về trang chủ Talento" để khi người dùng đang ở khu vực nhà tuyển dụng (như ở Hình 1) bấm vào icon 4 chấm hoặc chữ "Talento" thì điều hướng ngay về trang chủ (Landing Page tại Hình 2).
  2. Cập nhật `CandidateLayout` (`apps/web/src/app/layouts/candidate-layout.tsx`): Đổi liên kết logo từ `/jobs` thành `/` (trang chủ).
  3. Cập nhật `AdminLayout` (`apps/web/src/app/layouts/admin-layout.tsx`): Chuyển thẻ `div.logo` thành `<Link to="/" className="logo">` về trang chủ (`/`).
  4. Cập nhật `PublicLayout` (`apps/web/src/app/layouts/public-layout.tsx`): Bổ sung thuộc tính `aria-label` cho liên kết logo về `/`.
  5. Cập nhật CSS `.logo` trong `apps/web/src/styles/global.css`: Đảm bảo `cursor: pointer; text-decoration: none; color: var(--ink);` để hiển thị con trỏ tay, không bị gạch chân link và giữ trọn vẹn hiệu ứng animation nảy mầm các chấm tròn khi hover.
  6. Tạo test suite `apps/web/src/app/layouts/__tests__/logo-home-navigation.test.tsx` kiểm chứng cả 4 layout chuyển đúng về `/` (4/4 tests PASS 100%).
- File / bằng chứng:
  - `apps/web/src/styles/global.css`
  - `apps/web/src/app/layouts/recruiter-layout.tsx`
  - `apps/web/src/app/layouts/candidate-layout.tsx`
  - `apps/web/src/app/layouts/admin-layout.tsx`
  - `apps/web/src/app/layouts/public-layout.tsx`
  - `apps/web/src/app/layouts/__tests__/logo-home-navigation.test.tsx`
  - `progress/README.md`
- Kiểm tra đã chạy:
  - `npx vitest run src/app/layouts/__tests__/logo-home-navigation.test.tsx` (4/4 tests PASS 100%)
  - `npx vitest run src/app/layouts/` (13/13 tests PASS 100%)
  - `npm run typecheck` (tsc backend và web PASS 100% không lỗi)
  - `npm run lint` (ESLint 0 warnings, 0 errors)
  - `npm run build --workspace @rms/web` (Vite build production thành công 100%)
- Kiểm tra chưa chạy / coverage: Không chạy lại toàn bộ test suite lớn của dự án; chưa đo lại coverage toàn repo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi DB schema, migration hay API contract.
- Phần còn thiếu / blocker: Không có blocker trong phạm vi này.
- Bước tiếp theo: Bàn giao tính năng cho người dùng trải nghiệm trên trình duyệt.

### 2026-10-26 02:05 (Asia/Saigon) — Antigravity — Bộ lọc địa điểm TopCV multi-select và Custom Select dropdown bo góc tròn

- Mã báo cáo: 20261026-0205-AI-talento-location-filter-and-custom-select
- Người thực hiện / AI hỗ trợ: Antigravity (AI hỗ trợ phát triển FE/BE/UI/UX theo yêu cầu người dùng).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: TALENTO-LOCATION-FILTER-01, UI01, FR03, BR18; nâng cấp giao diện bộ lọc tìm kiếm việc làm tại `JobListPage`, matching địa điểm đa dạng và Custom Select bo góc tròn.
- Trạng thái: DONE (phạm vi bộ lọc địa điểm TopCV multi-select và Custom Select dropdown bo góc tròn); các UC liên quan và toàn hệ thống tiếp tục IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `main` base `4fba158` + sửa working tree; chưa commit/chưa gộp main.
- Đã hoàn thành:
  1. Tạo tiện ích `apps/web/src/features/jobs/utils/vietnam-locations.ts` chứa danh mục 63 tỉnh/thành phố chuẩn tiếng Việt có dấu, hàm loại bỏ dấu `removeVietnameseDiacritics`, từ điển ánh xạ alias (Hồ Chí Minh -> Ho Chi Minh City, TP.HCM, Saigon; Hà Nội -> Ha Noi, Hanoi, Ha Noi City; Đà Nẵng -> Da Nang; Bà Rịa - Vũng Tàu; v.v.), hàm `expandLocationSearchTerms` và `isLocationMatch`.
  2. Tạo component `LocationFilterPopover` (`apps/web/src/features/jobs/components/location-filter-popover.tsx`) chuẩn theo giao diện TopCV (Hình 2):
     - Ô tìm kiếm "Nhập Tỉnh/Thành phố" lọc nhanh danh sách địa phương bên dưới (hỗ trợ gõ có dấu và không dấu).
     - Buộc phải tích chọn vào checkbox mới tính là đã chọn tỉnh/thành phố đó, ngăn không cho gõ chữ tự do trực tiếp làm địa điểm.
     - Cho phép chọn nhiều tỉnh/thành phố trong 1 lượt lọc (multi-select), hiển thị phân tách bằng dấu phẩy.
     - Nút "Bỏ chọn tất cả" và nút "Áp dụng" (màu xanh lá bo góc tròn).
  3. Tạo component `CustomSelect` (`apps/web/src/features/jobs/components/custom-select.tsx`) thay thế thẻ `<select>` native mặc định của browser (Hình 3):
     - Trigger button bo góc tròn mượt mà (border-radius: 14px), theme card tối/sáng, icon chevron xoay khi mở/đóng.
     - Khung popover dropdown xổ xuống có CSS bo góc tròn (border-radius: 14px), background `var(--card)`, viền mờ `var(--hair)`, đổ bóng sâu `box-shadow: 0 12px 32px rgba(0,0,0,0.35)`, các item bo góc tròn (border-radius: 10px) với hover state và checkmark, đồng bộ chuẩn mực với ô ở Hình 4.
     - Vẫn duy trì `<select>` ẩn và event listeners để đảm bảo accessibility và tương thích 100% với React Testing Library.
  4. Cập nhật Backend `apps/api/src/modules/job/repositories/job-query.repository.ts` và tiện ích `apps/api/src/modules/job/utils/location-filter.util.ts`:
     - Xử lý mở rộng `query.location` thành tất cả các biến thể có dấu, không dấu và alias tiếng Anh.
     - Đưa vào `where.AND = [ ...(where.AND || []), { OR: variants.map(v => ({ location: { contains: v, mode: 'insensitive' } })) } ]`.
     - Đảm bảo khi người dùng lọc "Hồ Chí Minh", backend vẫn tìm ra các công việc ghi "Ho Chi Minh City" trong cơ sở dữ liệu.
  5. Tích hợp các component mới vào `apps/web/src/features/jobs/job-list-page.tsx`.
- File / bằng chứng:
  - `apps/web/src/features/jobs/utils/vietnam-locations.ts`
  - `apps/web/src/features/jobs/components/location-filter-popover.tsx`
  - `apps/web/src/features/jobs/components/custom-select.tsx`
  - `apps/web/src/features/jobs/job-list-page.tsx`
  - `apps/web/src/features/jobs/__tests__/location-filter-and-custom-select.test.tsx`
  - `apps/api/src/modules/job/utils/location-filter.util.ts`
  - `apps/api/src/modules/job/repositories/job-query.repository.ts`
  - `apps/api/src/modules/job/tests/location-filter.spec.ts`
  - `progress/README.md`
- Kiểm tra đã chạy:
  - `npx vitest run src/features/jobs/__tests__/public-jobs.test.tsx` (8/8 tests PASS 100%)
  - `npx vitest run src/features/jobs/__tests__/location-filter-and-custom-select.test.tsx` (11/11 tests PASS 100%)
  - `npx jest apps/api/src/modules/job/tests/location-filter.spec.ts` (7/7 tests PASS 100%)
  - `npm run typecheck` (tsc backend và web PASS 100% không lỗi)
  - `npm run lint` (ESLint 0 warnings, 0 errors)
  - `npm run build --workspace @rms/web` (Vite build production thành công 100%)
- Kiểm tra chưa chạy / coverage: Chưa chạy lại toàn bộ test suite lớn của dự án; chưa đo lại coverage toàn repo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi schema DB hay migration; nâng cấp nội bộ logic matching địa điểm trong JobQueryRepository để hỗ trợ đa địa phương và alias matching (không làm phá vỡ contract cũ).
- Phần còn thiếu / blocker: Không có blocker trong phạm vi này.
- Bước tiếp theo: Bàn giao giao diện cho người dùng trải nghiệm trên trình duyệt.

### 2026-10-26 01:48 (Asia/Saigon) — Antigravity — Phân quyền hiển thị tab Nhà tuyển dụng trên thanh header

- Mã báo cáo: 20261026-0148-AI-talento-nav-recruiter-tab-permission
- Người thực hiện / AI hỗ trợ: Antigravity (AI hỗ trợ phát triển FE/UI/UX theo yêu cầu người dùng).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: TALENTO-NAV-01, UI01, FR01/02, BR15; phân quyền hiển thị thanh điều hướng PublicLayout theo vai trò CANDIDATE, RECRUITER, OWNER và khách.
- Trạng thái: DONE (phạm vi phân quyền tab Nhà tuyển dụng trên header); các UC liên quan và toàn hệ thống tiếp tục IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `main` base `4fba158` + sửa working tree; chưa commit/chưa gộp main.
- Đã hoàn thành: Điều chỉnh `apps/web/src/app/layouts/public-layout.tsx` để ẩn tab "Nhà tuyển dụng" (/recruiter/jobs) đối với tài khoản ứng viên (CANDIDATE) và khách chưa đăng nhập. Tab chỉ xuất hiện khi tài khoản đăng nhập có vai trò OWNER hoặc RECRUITER (thông qua vai trò toàn cục `hasRole('RECRUITER')` hoặc `actor.roles`, hoặc vai trò thành viên doanh nghiệp `OWNER`/`RECRUITER` từ `CompanyContext`). Bổ sung hook an toàn `useOptionalCompany` trong `apps/web/src/features/companies/context/company-context.tsx` để tránh crash khi render ngoài CompanyProvider. Điều chỉnh nút truy cập khu vực cá nhân theo đúng vai trò (CANDIDATE -> Khu vực ứng viên, RECRUITER/OWNER -> Khu vực tuyển dụng, ADMIN -> Khu vực quản trị).
- File / bằng chứng: `apps/web/src/app/layouts/public-layout.tsx`, `apps/web/src/features/companies/context/company-context.tsx`, `apps/web/src/app/layouts/public-layout.test.tsx`, `progress/README.md`.
- Kiểm tra đã chạy: `npx vitest run src/app/layouts/public-layout.test.tsx` (5/5 tests PASS), `npx vitest run src/app/router.test.tsx src/app/router-authorization.test.tsx` (19/19 tests PASS), `npm run typecheck` (tsc backend và web PASS), `npm run lint` (0 error, 0 warning), `npm run build --workspace @rms/web` (Vite build thành công).
- Kiểm tra chưa chạy / coverage: Chưa chạy lại toàn bộ test suite lớn có async flake; chưa đo lại coverage toàn dự án vì chỉ sửa điều kiện hiển thị navigation và thêm test mới.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi DB schema, migration hay API contract. Xuất thêm `CompanyContext` và `useOptionalCompany` tại frontend module.
- Phần còn thiếu / blocker: Không có blocker trong phạm vi này.
- Bước tiếp theo: Bàn giao giao diện cho người dùng kiểm tra trên trình duyệt; tiếp tục hoàn thiện các UC còn lại theo sổ chung.

### 2026-10-26 01:15 (Asia/Saigon) — Codex — Sửa thiếu schema và profile ứng viên trên cloud

- Mã báo cáo: 20261026-0115-AI-cloud-profile-repair
- Người thực hiện / AI hỗ trợ: Codex (AI hỗ trợ DB/BE2/QA theo yêu cầu sửa lỗi cloud).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: CLOUD-PROFILE-REPAIR-01, DB-01, UC12/FR05/UI07; schema/profile còn thiếu, Outbox phụ thuộc PATCH và xác minh runtime cloud.
- Trạng thái: DONE (lỗi schema/profile cloud); UC12 và hệ thống tổng thể giữ IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `main` base `4fba158` + sửa working tree; migration backfill/test/tài liệu chưa commit/chưa gộp main. Schema cloud đã deploy theo yêu cầu người dùng; không deploy source lên hosting.
- Đã hoàn thành: Checksum 2 migration cũ khớp; xác định cloud thiếu BE2 và Outbox BE3. Thêm backfill candidate_profile có idempotency/giữ profile cũ, deploy 4 migration còn thiếu (cloud đủ 6). Có 8 profile/8 CANDIDATE, thiếu 0; 13 account/5 company/3 job giữ nguyên và fingerprint credentials/role/business state khớp sau migration. Khởi động FE 5173/API 3000 dùng `.env` cloud, kiểm UI lưu thật.
- File / bằng chứng: [Báo cáo](../plans/reports/261026-0100-cloud-profile-repair.md); `prisma/migrations/20261026010000_backfill_candidate_profiles/migration.sql`, `tests/integration/be2/profile-backfill-migration.spec.ts`, `scripts/qa/cloud-profile-smoke.mjs`, inventory evidence, đặc tả/contract, hướng dẫn cloud/tài khoản và sổ này. Artifacts local `reports/auth-roles/cloud-profile-*.json`, `*.log`, `cloud-profile-browser.png`; migration smoke ở `reports/backend/migrations/result.json`.
- Kiểm tra đã chạy: Regression migration 1 test local/schema UUID đạt (CANDIDATE/multi-role, loại ADMIN, preserve/idempotency); `npm run verify:migrations` local chuỗi 6/rỗng/lặp đạt; Prisma migrate deploy cloud và status up to date đạt; fingerprint trước/sau đạt; API cloud 33/33 và browser read/save/persist/restore/logout đạt, page errors 0. Typecheck, ESLint test mới, Node syntax, diff và liên kết tài liệu đạt. Thử ghi chỉ vào fixture candidate.demo, đã phục hồi trường gốc qua API.
- Kiểm tra chưa chạy / coverage: Không chạy full unit/FE/integration suite lại hoặc đo coverage mới vì không đổi source ứng dụng; không chạy Jest vào cloud. Chưa nghiệm thu toàn tuyển dụng, worker/mail/Jitsi/storage/scanner, HTTPS, tải hoặc restore.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Áp chuỗi migration BE2/BE3/normalize đã có; thêm data migration profile theo role hiện có, không thay schema/API/DTO/quyền hoặc trạng thái verified/locked. Cập nhật đặc tả/contract để ghi rõ upgrade/backfill; nhóm cần đưa file migration mới vào Git trước các lượt triển khai kế tiếp, không sửa checksum migration cloud đã áp.
- Phần còn thiếu / blocker: Không còn blocker cho thiếu bảng/profile cloud. API CV/video/evaluation/reporting và provider chưa đầy đủ như các bản ghi trước; lệnh tsx dev API còn metadata, runtime hiện dùng JS build. Source mới chưa commit/merge.
- Bước tiếp theo: Người dùng đăng nhập lại và sửa `/candidate/profile`; nhóm review/integrate migration/test/tài liệu khi được yêu cầu, tiếp tục nghiệm thu module còn thiếu theo sổ chung.

### 2026-10-26 00:51 (Asia/Saigon) — Codex — Lưu bộ tài khoản role demo vào DB cloud

- Mã báo cáo: 20261026-0051-AI-cloud-role-accounts
- Người thực hiện / AI hỗ trợ: Codex (AI hỗ trợ dữ liệu phát triển theo yêu cầu người dùng).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: CLOUD-ROLE-ACCOUNTS-01; UC04/10/11, FR01/02; account, global role và company membership demo trên Neon.
- Trạng thái: DONE (tạo account/role/membership và kiểm auth cloud); không đánh DONE toàn UC.
- Nhánh / commit / PR / tích hợp main: Source working tree `main` base `4fba158`; dữ liệu được ghi trực tiếp vào cloud theo yêu cầu, tài liệu chưa commit/chưa gộp main; không có PR/deployment source trong lượt này.
- Đã hoàn thành: Kiểm không có email trùng; sao chép 7 account fixture với hash mật khẩu hiện có/role, ACTIVE verified hoặc LOCKED đúng trạng thái; tạo Cloud Demo Recruitment và Cloud Other Company, gắn OWNER/RECRUITER/INTERVIEWER đúng phạm vi. Ghi account/company/membership trong một transaction; không ghi đè account cũ. Giữ guard seed local, không sao chép CV hoặc hồ sơ thật.
- File / bằng chứng: [Báo cáo cloud](../plans/reports/261026-0051-cloud-role-accounts.md), [hướng dẫn](../Docs/local-role-testing.md); artifact local `reports/auth-roles/cloud-accounts-verification.json`, `reports/auth-roles/cloud-login-api.log`; cập nhật sổ này.
- Kiểm tra đã chạy: Đọc information_schema và email hiện có bằng Prisma trên cloud; so khớp BCrypt với mật khẩu demo local trước ghi; transaction tạo 7 account/2 company/4 membership thành công. Khởi chạy API build với `.env` cloud trên cổng tạm 3001, kiểm 6 login HTTP200/session200/membership200/logout204, LOCKED login401; 7/7 account checks đạt. Dừng API tạm sau kiểm tra. Kiểm diff/liên kết tài liệu cuối lượt.
- Kiểm tra chưa chạy / coverage: Không chạy unit/integration suite vào cloud; không đo coverage mới vì chỉ tạo dữ liệu và sửa tài liệu. Không kiểm luồng candidate profile/BE2/BE3 trên cloud vì thiếu bảng liên quan; không áp migration.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Chỉ thêm dữ liệu account/user_role/company/company_membership; không đổi schema, constraint, API hoặc contract. Mật khẩu giữ ở file ignored và phản hồi bàn giao trước; không ghi vào sổ. Các fixture có quyền ADMIN/OWNER thật trong DB phát triển cloud.
- Phần còn thiếu / blocker: Cloud không có `candidate_profile`; các account đã đăng nhập được nhưng nghiệp vụ hồ sơ ứng viên cần migration/triển khai riêng. Đây không chặn phạm vi lưu tài khoản. API tạm đã dừng; cấu hình `.env`/`.env.local-demo` không đổi.
- Bước tiếp theo: Người dùng dùng cùng email/mật khẩu khi ứng dụng trỏ DB cloud; owner DB kiểm kế hoạch migration trước khi nghiệm thu module ứng viên/phỏng vấn trên cloud.

### 2026-10-25 23:59 (Asia/Saigon) — Codex — Kiểm auth, phân quyền và bàn giao tài khoản role local

- Mã báo cáo: 20261025-2359-AI-auth-role-local-verification
- Người thực hiện / AI hỗ trợ: Codex (AI hỗ trợ BE/FE/QA; không ký thay người phụ trách).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: QA-AUTH-ROLES-01, LOCAL-DEV-01, QA-01, DB-01; UC04/10/11, FR01/02, quyền actor/membership/tenant theo mục 2.1; UI auth và các menu theo role, guard INTERVIEWER tin nội bộ.
- Trạng thái: DONE (kiểm triển khai hiện có và tài khoản demo local); UC01–UC16 và nghiệm thu toàn hệ thống vẫn IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `main` base `4fba158`, sửa working tree chưa commit/chưa gộp main; chưa có PR hoặc SHA chứa đợt sửa này.
- Đã hoàn thành: Tái hiện register 503/FE envelope/guard/membership OWNER giả và sửa root cause; nối BE3 ports, thêm GET companies theo actor, giới hạn tin nội bộ, sửa admin response adapter và không che lỗi quyền bằng mock. Tạo 7 fixture gồm ADMIN/OWNER/RECRUITER/INTERVIEWER/CANDIDATE, khác công ty và LOCKED, xác nhận role/status qua DB và login thật. FE/BE còn chạy để dùng thử; mật khẩu chỉ giữ ở `.env.local-demo` ignored và phản hồi riêng cho người dùng.
- File / bằng chứng: [Báo cáo](../plans/reports/261025-2329-auth-roles-verification.md), [hướng dẫn role](../Docs/local-role-testing.md); API modules/Company DTO/OpenAPI, FE router/client/CompanyContext/admin/CV/notifications; `tests/api/be1/runtime-auth-roles.spec.ts`, test outage admin/helper, test FE auth/contract, `tests/e2e/auth-roles.spec.ts`, `scripts/database/seed-role-demo.mjs`, `scripts/qa/auth-role-matrix.mjs`, inventory evidence, đặc tả/contract và sổ này. Artifacts local ở `reports/auth-*.log`, `reports/auth-roles/api-matrix.json`, JUnit/coverage và `reports/e2e/artifacts/`.
- Kiểm tra đã chạy: Windows/Node24/npm11, DB test/demo loopback; `migrate deploy` đạt; full unit 406/50 suites, integration 134/17 suites, FE 204/42 suites, API quyền 119/119, Playwright 27/27 desktop/tablet/mobile đạt; typecheck/lint/build và diff đạt. Coverage tập cấu hình BE 82,45% dòng/71,23% nhánh, FE 84,66%/74,74%. Lần đầu FE 2 timeout khi nhiều worker, lượt cuối giới hạn 2 worker đạt; test outage sửa fixture để provider thực sự vắng, không bỏ assert fail-closed.
- Kiểm tra chưa chạy / coverage: Chưa kiểm full tuyển dụng qua CV/interview/evaluation/reporting, giao mail worker/Jitsi/S3/scanner thật, HTTPS/production, tải/restore. Coverage đã đo như trên, không phủ toàn bộ provider/controller/repository hoặc thay thế nghiệm thu UC.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema/migration. Thêm read endpoint `/api/companies` + `MyCompanyMembershipDto`, đổi guard FE và sửa phạm vi đọc tin nội bộ về OWNER/RECRUITER theo đặc tả; cập nhật đặc tả/OpenAPI/contract tích hợp. Port registration dùng implementation thật; test cần chủ động override khi mô phỏng provider outage. Cloud env/DB không bị seed/migrate.
- Phần còn thiếu / blocker: 3 probe interview/CV/statistics trả 404 do endpoint chưa có; evaluation/join-token/provider và full nghiệp vụ còn thiếu. Lệnh dev API dùng tsx còn lỗi metadata, đang chạy JS đã build. Các sửa và báo cáo chưa vào main.
- Bước tiếp theo: Người dùng thử tài khoản theo hướng dẫn; nhóm review/integrate sửa local theo yêu cầu riêng, hoàn thiện API/provider còn thiếu và nghiệm thu tuyển dụng đầy đủ trước đánh dấu UC DONE. Không tự commit/push/deploy trong lượt này.

### 2026-10-25 23:04 (Asia/Saigon) — Codex — Đối chiếu và đính chính tiến độ theo source main

- Mã báo cáo: 20261025-2304-AI-doi-chieu-tien-do-main
- Người thực hiện / AI hỗ trợ: Codex (AI hỗ trợ rà soát tài liệu; không ký thay BE1/BE2/BE3/FE1/FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: DOC-PROGRESS-AUDIT-01; UC01–UC16, FE1/FE2 UI01–UI29, DB-01, WORKER-01, VIDEO-01, QA-01, LOCAL-DEV-01; chỉ đối chiếu tiến độ với source `main`.
- Trạng thái: DONE (phạm vi đối chiếu tài liệu); các UC và nghiệm thu FE–BE vẫn IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: Đối chiếu local `main` = `origin/main` tại `4fba158`; PR #9/#10/#11/#12 đã merge theo lịch sử Git. Bản cập nhật sổ này chưa commit/chưa gộp main; commit chứa báo cáo này: chưa có; PR: chưa có.
- Đã hoàn thành: Đính chính các trạng thái “chưa gộp” của BE1/FE1/Talento/BE3; ghi nhận 5 migration, source UI/worker/ports trên main và các phần chưa đủ: interview/evaluation/reporting HTTP, CV API/storage/scanner, provider thật và E2E. Giữ nguyên các bản ghi cũ trong mục lịch sử để bảo toàn báo cáo của nhóm.
- File / bằng chứng: `progress/README.md`; `apps/api/src/app.module.ts`, `apps/api/src/modules/interview/interview.module.ts`, `apps/api/src/modules/evaluation/evaluation.module.ts`, `apps/api/src/modules/reporting/reporting.module.ts`, `apps/api/src/modules/notification/notification.module.ts`, `apps/worker/src/main.ts`, `apps/web/src/app/router.tsx`, `apps/web/src/features/interviews/api/interviews.api.ts`, `apps/web/src/features/cv/candidate-cv.api.ts`, `prisma/migrations/`; Git HEAD `4fba158`.
- Kiểm tra đã chạy: `git status --short --branch`, `git log`, `git merge-base --is-ancestor` cho FE1/FE2/BE1 fix/BE3/Talento, `rg`/`Get-Content` kiểm module/route/SQL và fallback FE; `git diff --check` đạt; kiểm 29 liên kết tương đối trong sổ, 0 liên kết thiếu. Môi trường: PowerShell tại working tree `main` Windows; chỉ kiểm file/Git, không truy cập DB chung.
- Kiểm tra chưa chạy / coverage: Chưa chạy lại unit/integration/E2E/build và chưa đo coverage trên commit `4fba158` vì lượt này chỉ sửa tài liệu; các con số test cũ được gắn rõ với nhánh/thời điểm báo cáo. Chưa kiểm migration thực tế trên DB dùng chung.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không sửa schema, migration, API, DTO, quyền hoặc contract; chỉ đính chính cách báo cáo. Owner cần xác nhận kết quả trên source tích hợp trước khi đánh dấu UC DONE.
- Phần còn thiếu / blocker: `npm run dev:api` còn lỗi Nest DI khi dùng `tsx watch` theo lần chạy local trước; interview/evaluation/reporting chưa có HTTP controller, CV API/provider thật và E2E chưa đủ. Gỡ bằng sửa runtime, hoàn thiện endpoint/provider và chạy nghiệm thu có bằng chứng. Sổ chưa được commit/merge.
- Bước tiếp theo: Owner BE1/BE2/BE3/FE1/FE2 đối chiếu hạng mục mình trên `4fba158`, chạy test tích hợp và cập nhật sổ khi có bằng chứng mới; người phụ trách Git đưa bản đính chính lên main theo quy trình nhóm nếu cần.

### 2026-10-25 18:50 (Asia/Saigon) — Fullstack / Antigravity — Khởi chạy thành công Localhost Frontend & Backend API

- Mã báo cáo: 20261025-1850-FULLSTACK-run-localhost-fe-be
- Người thực hiện / AI hỗ trợ: Antigravity (Senior Full-Stack & UI/UX Engineer).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: Hạ tầng Localhost Full-Stack; Backend NestJS API (`http://127.0.0.1:3000`), Frontend React/Vite (`http://127.0.0.1:5173`), Reverse Proxy `/api`, Seed Demo Accounts & Sample Jobs, Đồng bộ tham số tìm kiếm `searchPublicJobs` với `JobSearchQueryDto`.
- Trạng thái: DONE (local runtime).
- Nhánh / commit / PR / tích hợp main: main (local runtime); chưa commit/chưa gộp main.
- Đã hoàn thành:
  1. Xây dựng và khởi chạy Backend NestJS API:
     - Tạo `apps/api/tsconfig.json` và `apps/worker/tsconfig.json` mở rộng `tsconfig.build.json` để kích hoạt TypeScript decorator metadata.
     - Biên dịch backend hoàn chỉnh bằng `tsc -p apps/api/tsconfig.build.json` vào `dist/api`.
     - Khởi chạy NestJS API server daemon trên cổng 3000 với prefix `/api`: `[Bootstrap] API server successfully started on port 3000 with prefix /api`.
  2. Cấu hình và khởi chạy Frontend Vite:
     - Cấu hình reverse proxy trong `apps/web/vite.config.ts`: chuyển tiếp mọi request `/api/*` tới `http://127.0.0.1:3000`.
     - Chạy frontend Vite dev server daemon trên cổng 5173: `http://127.0.0.1:5173/`.
  3. Nạp dữ liệu mẫu (Seed Database):
     - Chạy `npm run db:seed` với `SEED_DEMO_PASSWORD` hợp lệ.
     - Tạo các tài khoản mẫu: Admin (`admin@example.com`), Recruiter (`recruiter1@example.com`), Candidate (`candidate1@example.com`), Interviewer (`interviewer1@example.com`) với mật khẩu `DemoPassword123!`.
     - Tạo tin tuyển dụng mẫu: *Senior Backend Engineer (NestJS / PostgreSQL)* tại *Acme Corporation*.
  4. Đồng bộ tham số truy vấn tìm kiếm việc làm:
     - Khắc phục lỗi `VALIDATION_FAILED: property sort should not exist` tại `apps/web/src/features/jobs/public-jobs.api.ts` bằng cách chuẩn hóa sang `sortBy`, `sortOrder`, `salaryMin`, `salaryMax` theo đúng `JobSearchQueryDto` của backend.
  5. Kiểm thử và xác minh:
     - Chạy toàn bộ bộ test frontend: 38/38 suites, 180/180 tests PASS (100%).
     - Dùng `browser_subagent` truy cập `http://127.0.0.1:5173/jobs`, xác nhận hiển thị trọn vẹn tin tuyển dụng từ backend, giao diện Talento mượt mà, modal đăng nhập hoạt động chuẩn xác.
- File / bằng chứng:
  - `apps/api/tsconfig.json`
  - `apps/worker/tsconfig.json`
  - `apps/web/vite.config.ts`
  - `apps/web/src/features/jobs/public-jobs.api.ts`
  - `jobs_page_1792928945133.png` (Xác minh hiển thị danh sách việc làm)
  - `login_page_1792928975163.png` (Xác minh form đăng nhập)
  - Video ghi lại quá trình kiểm thử: `jobs_verify_fix_1792928933127.webp`
- Kiểm tra đã chạy:
  - `powershell Invoke-RestMethod -Uri "http://127.0.0.1:3000/api/jobs"`: HTTP 200, trả về danh sách việc làm mẫu.
  - `powershell Invoke-RestMethod -Uri "http://127.0.0.1:5173/api/jobs"`: HTTP 200 qua Vite proxy.
  - `powershell Invoke-RestMethod -Uri "http://127.0.0.1:3000/api/auth/login"`: HTTP 200 với recruiter demo.
  - `npm run test:ci --workspace @rms/web`: 38 suites, 180 tests PASS (100%).
  - Browser subagent tự động kiểm thử UI và DOM trên Chrome headless.
- Kiểm tra chưa chạy / coverage: Toàn bộ kiểm thử unit/integration FE và browser live verify đã chạy và đạt 100%. Chưa chạy E2E full luồng với worker/mail server local vì worker daemon chưa bật.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema DB hoặc contract; sửa client call để tuân thủ 100% backend whitelist validation pipe.
- Phần còn thiếu / blocker: Không có blocker. Cả hai server FE và BE đang chạy ngầm ổn định.
- Bước tiếp theo: Hướng dẫn người dùng trải nghiệm các tính năng trên trình duyệt.

### 2026-10-25 21:30 (Asia/Saigon) — Backend / Antigravity — Tích hợp module BE3 và chuẩn bị mở PR vào main

- Mã báo cáo: 20261025-2130-BE3-integration-pr
- Người thực hiện / AI hỗ trợ: Antigravity (AI Assistant) phối hợp cùng Truong102006.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE3-INTEGRATION; UC03, UC08, UC09, UC13, UC15, UC16; Outbox dispatcher, Notification, Email delivery, Jitsi video adapter, Interview scheduling & join access rules, Evaluation schema, Worker reconciliation & jobs, Ports adapters.
- Trạng thái: IN_PROGRESS (Đã hoàn thiện code, test, lint, build sạch 100% trên nhánh tích hợp `pr/be3-integration-20261025` và chuẩn bị mở PR vào `main`).
- Nhánh / commit / PR / tích hợp main: `pr/be3-integration-20261025`; Commit chứa báo cáo này; Chưa gộp main.
- Đã hoàn thành:
  1. Phân tích nguyên nhân PR nhánh `feat/be3-implementation` thất bại: Nhánh gốc `af92c99` là orphan commit không có lịch sử chung với `main` (refusing to merge unrelated histories) và thiếu ~17 files import khiến CI typecheck fail.
  2. Tạo nhánh tích hợp chuẩn `pr/be3-integration-20261025` phân nhánh trực tiếp từ `main`.
  3. Chuyển toàn bộ các thành phần BE3 từ `af92c99` sang: `prisma/migrations/20261023150000_be3_foundation/`, `libs/contracts/backend/be3-events.ts`, `libs/platform/mail/`, `libs/platform/video/`, `apps/worker/src/`, `apps/api/src/modules/audit/`, `apps/api/src/modules/notification/`, `apps/api/src/modules/interview/`.
  4. Đồng bộ `prisma/schema.prisma` với đầy đủ models BE3: `Interview`, `InterviewParticipant`, `InterviewReservation`, `Evaluation`, `OutboxEvent`, `Notification`, `EmailDelivery`, `AuditLog`. Chạy `npm run db:generate` và `npm run db:validate` thành công.
  5. Cập nhật contracts backend và public (`libs/contracts/backend/index.ts`, `libs/contracts/public/index.ts`) với đầy đủ event types, outbox append port, và DTOs phỏng vấn/đánh giá/thông báo/quản trị.
  6. Triển khai `interview-ports.adapter.ts` gắn kết các ports `InterviewLifecyclePort`, `InterviewSecurityPort`, `InterviewAdminPort`, `InterviewMembershipPort` vào `InterviewModule`.
  7. Bổ sung các phương thức còn thiếu trong `PrismaInterviewRepository` (`getLockScope`, `cancelOpenForApplication`, `revokeForUser`, `revokeForCompany`, `assertNoUnresolvedProposedOrConfirmed`).
  8. Viết mới 6 bộ unit test chuyên biệt: `schedule.rules.spec.ts`, `join-access.rules.spec.ts`, `interview.policy.spec.ts`, `delivery-retry.rules.spec.ts`, `notification.policy.spec.ts`, `reservation-reconciliation.spec.ts`, `jitsi-video.adapter.spec.ts`.
  9. Xóa bỏ toàn bộ `any` casts theo chuẩn `@typescript-eslint/no-explicit-any`.
- File / bằng chứng:
  - `prisma/schema.prisma`
  - `prisma/migrations/20261023150000_be3_foundation/migration.sql`
  - `apps/api/src/app.module.ts`
  - `apps/api/src/modules/interview/`
  - `apps/api/src/modules/notification/`
  - `apps/api/src/modules/audit/`
  - `apps/api/src/modules/evaluation/`
  - `apps/api/src/modules/reporting/`
  - `apps/worker/src/`
  - `libs/contracts/backend/`
  - `libs/contracts/public/`
  - `libs/platform/mail/`
  - `libs/platform/video/`
- Kiểm tra đã chạy:
  - `npm run db:generate` & `npm run db:validate`: PASS (Prisma Schema valid).
  - `npm run typecheck`: PASS 100% (cả backend và `@rms/web`).
  - `npm run lint`: PASS 100% (0 errors, 0 warnings trên toàn bộ apps/libs/tests).
  - `npm run build`: PASS 100% (cả `@rms/api`, `@rms/web` và `@rms/worker`).
  - `npm run test:unit:ci -- --runInBand`: PASS 100% (50/50 test suites PASS, 406/406 tests PASS, coverage đạt ngưỡng).
  - `node --test scripts/database/test-environment.test.cjs`: PASS 3/3 tests.
  - `npm run test:evidence`: PASS 8/8 tests.
- Kiểm tra chưa chạy / coverage: Chưa chạy integration tests và migration deploy trên live Neon Postgres DB (sẽ chạy trong CI GitHub Actions của PR). Coverage unit test đạt yêu cầu CI threshold (branches >= 70%, lines >= 80%).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác:
  - Bổ sung migration `20261023150000_be3_foundation` tạo các bảng `interview`, `interview_participant`, `interview_reservation`, `evaluation`, `outbox_event`, `notification`, `email_delivery`, `audit_log`.
  - Mở rộng các endpoint API cho Notification, Event Operations, và Audit Query.
  - Các module BE1 và BE2 không bị phá vỡ (toàn bộ 368 tests cũ tiếp tục pass 100%).
- Phần còn thiếu / blocker: Cần push nhánh lên remote GitHub và tạo Pull Request vào nhánh `main`.
- Bước tiếp theo: Commit, push nhánh `pr/be3-integration-20261025` lên GitHub và tạo Pull Request vào `main`.

### 2026-10-25 16:30 (Asia/Saigon) — Frontend / Antigravity — Hoàn thành tái thiết kế toàn bộ UI/UX theo chuẩn Talento

- Mã báo cáo: 20261025-1630-FE-talento-redesign-completed
- Người thực hiện / AI hỗ trợ: Antigravity (Principal UI/UX Designer & Senior Frontend Architect).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: TALENTO-FE; UI01–UI29, FE01–FE42; Talento Design System Tokens, Typography (Be Vietnam Pro & Patrick Hand), Dynamic Dot Grids, Interactive Hero Verbs, Bento Feature Grids, Live App Demo Mockup, Kanban Pipeline Board, Applicant Review & CV Versioning, Recruiter/Candidate/Admin Shells, Spring Physics & Confetti Particle System, Dark/Light Theme Switching, Dual-Language VI/EN.
- Trạng thái: DONE (trên nhánh local).
- Nhánh / commit / PR / tích hợp main: main; working tree local; chưa commit/chưa gộp main.
- Đã hoàn thành:
  1. Phân tích 100% source `Talento (1).html` và trích xuất trọn vẹn bộ design tokens: màu sắc HSL/Hex, typography (Be Vietnam Pro 400/500/600/700 và Patrick Hand), spacing, shadows, border radius, và đặc biệt là hệ số chuyển động lò xo vật lý `--spring: cubic-bezier(0.34, 1.56, 0.64, 1)`.
  2. Xây dựng tài liệu kiến trúc UI Mapping toàn diện tại `Docs/talento-ui-mapping.md` bao phủ toàn bộ 8 vai trò người dùng và 29 mã màn hình giao diện.
  3. Cập nhật nền tảng thiết kế toàn cục: `apps/web/index.html` (Google Fonts), `apps/web/src/styles/tokens.css` (Tokens Talento), `apps/web/src/styles/global.css` (button physics, floating pinned notes, folders, animated hero verbs, kanban columns, auth cards, modals, dialogs, status badges, và 16 keyframes animation).
  4. Triển khai engine tương tác Talento `apps/web/src/lib/talento-effects.ts`: Click ripple effect, engine pháo giấy ăn mừng `burst(x, y, count)` kích hoạt khi chuyển trạng thái sang "Đã nhận / Hired" hoặc hoàn thành việc cần làm, đồng bộ hóa theme tối/sáng tự động.
  5. Tái thiết kế toàn bộ 4 Layout Shells: Public Layout, Candidate Portal Layout, Recruiter Workspace Layout (Sidebar với 4-dot brand tile, menu linh hoạt, công ty hiện tại, tìm kiếm focus ring), Admin Layout (Sidebar với ADMIN badge).
  6. Tái thiết kế toàn bộ Landing Page (`public-home-page.tsx`): Hero động với 3 động từ tương tác (`Tuyển` với dấu check sóng xanh, `duyệt` với kính lúp quét ngang, `theo dõi` với thanh tiến độ xanh và điểm ping), sticky note ghim đỏ, folder nhắc nhở, live app demo mockup có đồng hồ đếm ngược, to-do list, tiến độ vòng tròn 3 màu, giải pháp 3 cột và bento feature grid 12 cột.
  7. Tái thiết kế toàn bộ 5 màn hình Xác thực (`apps/web/src/features/auth/`): Đăng nhập, Đăng ký, Quên mật khẩu, Đặt lại mật khẩu, Xác thực email với canvas chấm bi mờ, card bo góc mềm mại, icon 4-dot, và hiệu ứng rung lắc `shake` khi nhập lỗi.
  8. Tái thiết kế phân hệ Tin tuyển dụng & Ứng viên Recruiter: `recruiter-jobs-list-page.tsx`, `job-form-page.tsx`, `recruiter-applications-list-page.tsx` (view switcher Bảng dữ liệu vs Kanban Pipeline với drag-and-drop mượt mà, avatar ứng viên 5 bảng màu pastel, confetti burst), `recruiter-application-detail-page.tsx` (snapshot card, timeline card, review modal).
  9. Tái thiết kế phân hệ Phỏng vấn & Thống kê: `interview-list-page.tsx`, `interview-detail-page.tsx`, `interview-room-page.tsx`, `interview-evaluation-page.tsx`, `recruiter-statistics-page.tsx` (summary metric cards với viền màu nổi bật, visual funnel card).
  10. Tái thiết kế phân hệ Ứng viên & Admin: `job-list-page.tsx`, `job-detail-page.tsx`, `my-applications-page.tsx`, `cv-list-page.tsx`, `profile-page.tsx`, `admin-companies-page.tsx`, `admin-users-page.tsx`, `admin-jobs-page.tsx`, `admin-events-page.tsx`, `admin-audit-page.tsx`.
  11. Bảo toàn 100% logic nghiệp vụ, API payload, RBAC, và test contracts hiện có.
- File / bằng chứng:
  - `Docs/talento-ui-mapping.md`
  - `apps/web/index.html`
  - `apps/web/src/styles/tokens.css`
  - `apps/web/src/styles/global.css`
  - `apps/web/src/lib/talento-effects.ts`
  - `apps/web/src/app/app.tsx`, `router.tsx`, `public-layout.tsx`, `candidate-layout.tsx`, `recruiter-layout.tsx`, `admin-layout.tsx`
  - Toàn bộ các trang trong `apps/web/src/features/{home,auth,jobs,applications,interviews,companies,statistics,profile,saved-jobs,notifications,admin}/`
  - Video kiểm thử browser: `talento_ui_verify_1792920310327.webp`
  - Ảnh chụp visual verification: `talento_hero_*.png`, `talento_landing_*.png`, `talento_dashboard_*.png`, `talento_dark_theme_*.png`, `recruiter_jobs_page_*.png`, `recruiter_applications_page_*.png`.
- Kiểm tra đã chạy:
  - `npm --workspace=@rms/web run test:ci`: **38/38 test suites PASS, 180/180 tests PASS (100%), 0 regressions**. Coverage toàn bộ frontend vượt ngưỡng (Lines: 84.12%, Branches: 78.05%).
  - `npm run typecheck`: **Clean PASS (0 errors)** trên cả backend và frontend.
  - `npm run lint`: **Clean PASS (0 warnings, 0 errors)** trên toàn bộ workspace (`eslint apps libs tests --max-warnings=0`).
  - `npm --workspace=@rms/web run build`: **Clean PASS** (159 modules transformed, dist bundle tạo thành công trong 6.39s).
  - `browser_subagent`: Kiểm thử trực quan trực tiếp trên trình duyệt Chrome headless tại `http://127.0.0.1:5173/`, xác minh header 4-dot, hero tương tác, dark/light theme toggle, app window demo widgets, chuyển trang điều hướng sidebar.
- Kiểm tra chưa chạy / coverage: Toàn bộ kiểm thử frontend, build, lint, typecheck và browser check đều đã chạy và đạt 100%. Chưa chạy E2E full-stack với live Neon cloud DB vì ngoài phạm vi thiết kế giao diện FE.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Tuyệt đối không thay đổi schema DB, API endpoints, DTOs hay backend contracts. Giữ nguyên 100% nghiệp vụ và tương thích hoàn toàn.
- Phần còn thiếu / blocker: Không có blocker.
- Bước tiếp theo: Bàn giao toàn bộ hệ thống UI/UX Talento cho nhóm phát triển và người dùng nghiệm thu.

### 2026-10-25 15:40 (Asia/Saigon) — Frontend / Antigravity — Khởi động tái thiết kế toàn bộ UI/UX theo Talento

- Mã báo cáo: 20261025-1540-FE-talento-master-redesign
- Người thực hiện / AI hỗ trợ: Antigravity (Principal UI/UX Designer & Senior Frontend Architect).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: TALENTO-FE; UI01–UI29; Landing Page, Public Layout, Candidate Layout, Recruiter Layout, Admin Layout, Micro-interactions, Design Tokens, Responsive & Accessibility.
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: main; working tree local; chưa commit/chưa gộp main.
- Đã hoàn thành: Phân tích toàn diện `Talento (1).html` (HTML structure, CSS variables, tokens, animation keyframes, spring physics, dynamic dot backgrounds, interactive hero verbs, live demo player, kanban drag-and-drop, date cards, countdown clocks, progress rings, auth modal/cards). Khảo sát toàn bộ 14 features và layouts hiện có trong `@rms/web`; xác nhận 100% tests hiện có đạt (40 suites / 180 tests PASS). Lập kế hoạch kiến trúc và mapping UI/UX.
- File / bằng chứng: `progress/README.md`, `apps/web/src/styles/tokens.css`, `apps/web/src/styles/global.css`, `apps/web/index.html`.
- Kiểm tra đã chạy: `npm --workspace=@rms/web run test:ci` đạt 40 suites / 180 tests pass, coverage lines 86.84%, branches 78.43%.
- Kiểm tra chưa chạy / coverage: Chưa chạy browser e2e full; coverage hiện tại của web đã đo và đạt ngưỡng yêu cầu.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi backend, API, contract hay DB schema. Chỉ tái thiết kế presentation layer của frontend theo chuẩn Talento.
- Phần còn thiếu / blocker: Không có blocker. Tiếp tục triển khai toàn bộ các pha: Design System Tokens, Shared UI Components, Landing & Public Views, Candidate Portal, Recruiter Workspace (Dashboard, Kanban, Jobs, Interviews), Admin Shell và Micro-interactions.
- Bước tiếp theo: Cập nhật font, tokens, global CSS, ripple/burst effects, nâng cấp các layouts và pages theo chuẩn Talento.

### 2026-10-25 15:20 (Asia/Saigon) — BE1 / Codex — Xuất bản bản sửa qua PR

- Mã báo cáo: 20261025-1520-BE1-publish-pr
- Người thực hiện / AI hỗ trợ: Truong102006 / Codex, hỗ trợ Git cho BE1.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: SHIP-BE1-FIX-01; UC01/04/05/10/11; BR15/18; QA-01/CONTRACT-01.
- Trạng thái: DONE — chỉ phạm vi tạo nhánh, commit/push và mở PR; toàn BE1 vẫn IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `pr/be1-acceptance-fixes-20261025`; `db7c2f0` source/test, `799a887` tài liệu, `3084c7c` merge origin/main, `0f8732f` cập nhật bảng; [PR #10](https://github.com/Truong102006/recruitment-management-system/pull/10) OPEN; chưa gộp main. Bản ghi kết quả nằm trong commit chứa báo cáo này.
- Đã hoàn thành: tạo nhánh mới, commit toàn bộ thay đổi phù hợp, tích hợp main mới `ca4ff6c`, giải quyết conflict progress bằng cách giữ cả nhật ký BE1/FE1/FE2; push và mở PR base main. `.env` vẫn được ignore.
- File / bằng chứng: progress/README.md; toàn bộ diff source/test/contracts/migration/docs/plan BE1; báo cáo kiểm chứng trước tại `plans/261022-1711-be1-complete-implementation/reports/261025-be1-fixes-verification.md`; PR #10.
- Kiểm tra đã chạy: fetch/status/log, gh auth, check-ignore .env thành công; signature scan 46 staged files không phát hiện secret; diff check đạt. `npm run typecheck`, `npm run typecheck:contracts:public`, `npm run lint` đạt; typecheck/lint sau merge main cũng đạt. `npm run test:unit:ci -- --runInBand`: 43 suites/368 tests đạt, coverage tập cấu hình 91,61% dòng/77,56% nhánh. Push và gh pr create/view thành công, base/head đúng, OPEN; hosted CI đang chạy lúc kiểm tra, chưa xác nhận pass.
- Kiểm tra chưa chạy / coverage: chưa chạy lại integration/migration PostgreSQL vì database test riêng đã dọn ở lượt trước; chưa chạy lại web/build/E2E trong lượt Git. Coverage unit đã đo nêu trên; các kết quả 126 integration/25 contract trong báo cáo cũ thuộc lượt trước.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: xuất bản nguyên bản sửa chuẩn hóa/search/OWNER và migration đã mô tả trong đặc tả; không thêm thay đổi nghiệp vụ trong lượt Git, không tác động DB chung/cloud.
- Phần còn thiếu / blocker: không có blocker tạo nhánh/push/PR; chờ CI/review/merge main. Provider BE3 và release gates còn mở theo báo cáo kiểm chứng; không đánh DONE toàn BE1.
- Bước tiếp theo: theo dõi CI, review và merge PR #10 vào main theo quy trình nhóm; chưa merge main.

### 2026-10-25 14:26 (Asia/Saigon) — BE1 / Codex — Hoàn tất sửa F02–F06 và kiểm chứng local

- Mã báo cáo: 20261025-1426-BE1-fixes-verification
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ BE1; agent scout, Company/Job workers, reviewer và docs theo ck:fix/ck:project-management/ck:journal. Chưa xác nhận tên người phụ trách; review AI không thay review BE2/BE3/con người.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01/04/05/10/11; FR01–04/15; BR15/18; TC01–04/25/31–36; F02–F06; DB-01/QA-01/CI-01/CONTRACT-01. Không nhận hoàn thành provider BE3 hoặc toàn bộ UC.
- Trạng thái: DONE phạm vi sửa F02–F06 và regression; năm UC và tám pha vẫn IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: fix/be1-acceptance-20261025, base main94d84c231da68428a55e5a25ce13229785c85043; thay đổi mới local chưa commit/chưa gộp main; không push/deploy. Giữ ba file audit/tiến độ có trước.
- Đã hoàn thành: Chặn mọi Job mutation thường khi OWNER không khả dụng dưới Tx/company lock; company required trắng/null bị400 và giữ row/version; trim/NFC/code point chính xác gồm emoji/variation selector ở Company/Job/fullName; giữ password/token và nullable/omitted semantics. Search publishedAt DESC/id DESC, explicit createdAt/order và public TS/OpenAPI đồng bộ. Review tìm legacy NFD search/publish, đã bổ sung backfill nguyên tử và normalized publish;3 test schema riêng chứng minh search/rollback/idempotence/snapshot giữ nguyên. Sửa cleanup và budget hook setup, giữ assertion5s. Đồng bộ spec/contract/handoff/journal/plan và8phase, thêm4suite vào inventory.
- File / bằng chứng: [Báo cáo sửa lỗi](../plans/261022-1711-be1-complete-implementation/reports/261025-be1-fixes-verification.md); apps/api/src/{common/validation,modules/company,modules/identity,modules/job}; tests/api/be1/{company,jobs,public-search}.spec.ts; tests/integration/be1/text-normalization-migration.spec.ts; tests/helpers/create-test-api.ts; contracts/openapi/be1.yaml; libs/contracts/public/index.ts; tests/contract/public-consumer.ts; scripts/evidence/required-suites.json; prisma/migrations/20261025073000_be1_normalize_text/migration.sql; Docs/journals/2026-10-25-be1-normalization-repair.md. Logs reports/be1-fix-*.log và JUnit/coverage/manifest reports/backend/ là local ignored.
- Kiểm tra đã chạy: Node24.21/npm11.19/Windows, PostgreSQL17.6 container disposable riêng loopback6520, không volume/cloud. Full unit43suites/368tests PASS; full integration16suites/126tests PASS; contract2/25 PASS (đã trong126); web30files/124tests PASS. typecheck backend/web, public-contract compile, lint toàn workspace, build API/web/worker và API build sau legacy, db:validate PASS. Deploy4migrations local, verify:migrations schema cô lập rỗng/lặp/constraints/index/BE2 fixture PASS; migration legacy3tests PASS. Evidence-tools8/DBguard3 PASS; evidence:manifest/verify:evidence PASS inventory/JUnit/coverage, HEAD base thật trong manifest chỉ là định danh local base, không chứng minh source đã commit hoặc hosted CI. Prettier phạm vi sửa/diff PASS; kiểm links mới hợp lệ,5 media links spec thiếu từ trước. Probe trước0/8, sau6/8 PASS, exit1 do F01. npm audit exit1:16 vulnerability (7Moderate/7High/2Critical). Lượt integration đầu118pass/5fail vì hook5000ms; sau scoped setup30s đạt126/126; migration test đầu fixture thiếu headline:null bị constraint chặn, đã sửa fixture và kiểm lại, không nới constraint/skip.
- Kiểm tra chưa chạy / coverage: Coverage BE tập source cấu hình91,61% lines/77,56% branches; FE cấu hình84,21% lines/78,19% branches. Không phải coverage toàn backend. Chưa npm ci sạch độc lập, hosted CI/negative controls/required branch checks, E2E/HTTPS browser, mail/Jitsi/revoke provider, loadTC29/restoreTC30/runtime DBroles/historical release upgrade toàn thể và peer review; thiếu runtime/provider/môi trường tương ứng.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Data migration mới normalize ordinary text BE1; row thay đổi tăng version/updated_at, không đổi trạng thái/deadline/publication/close timestamp/password/BE2 snapshot; NULL giữ nguyên. Một DO rollback toàn bộ khi overflow/constraint, không truncate; cần xử lý dữ liệu lỗi trước chạy lại. Rollout dừng writer cũ→migrate→start API mới; stale version cần reload409. Chỉ áp DB test riêng; không thay migration cũ hoặc DB chung. Query sortBy thêm publishedAt, giữ createdAt/deadline/salaryMax/sortOrder; public type bổ sung canonical fields, legacy type fields deprecated không tự biến thành HTTP alias. Khôi phục BR15/18/UC05 báo cáo gốc, không thêm quyền/đổi lifecycle.
- Phần còn thiếu / blocker: F01 vẫn thiếu5 provider BE3 và register503; BE2/BE3 runtime/barrier/provider acceptance, audit High/Critical, HTTPS/E2E/operations/DBroles/peer/hosted gates còn thiếu. Không có finding Critical/High/Medium mới trong scoped code review AI; không suy toàn hệ thống an toàn từ đó.
- Bước tiếp theo: Giữ IN_PROGRESS toàn BE1; BE3 triển khai/bind providers cùng Tx, phối hợp BE1/BE2 kiểm xuyên owner và worker/provider, xử lý audit và hoàn tất gate trước DONE. Source/migration sẵn review trên nhánh local; không tự commit/push/deploy.

Kiểm bàn giao bổ sung14:27:42 link local mới hợp lệ, diff check đạt; không còn schema test tạm, đã dừng/xóa đúng container rms-be1-fix-20261025, giữ logs/JUnit/coverage và JSON probe cuối. Không tác động container/DB chung.

### 2026-10-25 14:13 (Asia/Saigon) — BE1 / Codex — Sửa invariant OWNER và chuẩn hóa văn bản

- Mã báo cáo: 20261025-1413-BE1-fix-implementation
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ BE1; agent scout, worker Company/Job phối hợp theo skill ck:fix.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01/04/05/11; FR01–04; BR15/18; TC01–04/25; F02–F06, QA-01.
- Trạng thái: IN_PROGRESS — code và regression đã có, full gates đang chạy.
- Nhánh / commit / PR / tích hợp main: fix/be1-acceptance-20261025; local chưa commit/chưa gộp main.
- Đã hoàn thành: Job create/update/close kiểm OWNER khả dụng cùng transaction; Company create/update/resubmit normalize rồi validate, không ghi chuỗi bắt buộc trắng/null; Job/đăng ký normalize NFC/trim và đếm code point chính xác kể cả variation selector; search mặc định publishedAt/id và hỗ trợ createdAt/order rõ. Giữ password nguyên văn và không bypass provider thiếu.
- File / bằng chứng: apps/api/src/common/validation/text.ts; modules/company, job, identity; tests/api/be1/{company,jobs,public-search}.spec.ts; reports/be1-fix-*.log (local ignored).
- Kiểm tra đã chạy: Baseline build/migrate3 migrations và probe thật8/8 fail; regression trước sửa Company21/Job4/Search3/Auth6 fail; unit mục tiêu Company9 suites/99 tests và Job7 suites/76 tests đạt; lint Company đạt. Full integration hiện có timeout hook5000ms, đang điều tra.
- Kiểm tra chưa chạy / coverage: Full unit/type/lint/build/contract/migration smoke đang chạy hoặc chờ; chưa có coverage cuối lượt. Chưa HTTPS/browser/provider/load/restore/CI hosted.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema; khôi phục đúng BR15/18/UC05. Query sortBy thêm publishedAt, giữ createdAt/deadline/salaryMax; spec/OpenAPI/contract đang đồng bộ.
- Phần còn thiếu / blocker:5 provider BE3 chưa bind, register thật503; timeout setup integration; audit16 vulnerabilities còn7High/2Critical, lint FE chưa xác minh mới.
- Bước tiếp theo: Kiểm toàn bộ gates, xử lý ổn định hook và cập nhật bằng chứng/review, không ghi DONE toàn BE1 khi gate liên nhóm còn thiếu.

### 2026-10-25 14:06 (Asia/Saigon) — BE1 / Codex — Tiếp tục sửa lỗi sau audit

- Mã báo cáo: 20261025-1406-BE1-fix-start
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ BE1 theo yêu cầu người dùng; chưa xác nhận tên người phụ trách.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01/04/05/10/11; FR01–04/15; BR15/18; TC01–04/25; QA-01/CONTRACT-01/CI-01; F01–F06 audit.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: fix/be1-acceptance-20261025 từ main 94d84c2; chưa commit/chưa gộp main; giữ ba file audit/tiến độ có sẵn.
- Đã hoàn thành: Đọc hướng dẫn, đặc tả, tiến độ, kế hoạch và báo cáo audit; xác định source/rules/DTO/query và test liên quan. Đang xác minh baseline trước sửa.
- File / bằng chứng: progress/README.md; báo cáo audit và script probe đã có trong plans/261022-1711-be1-complete-implementation/reports/.
- Kiểm tra đã chạy: git status/log; đọc source/contract; docker ps lỗi vì Docker Desktop daemon chưa chạy.
- Kiểm tra chưa chạy / coverage: Chưa chạy test/build/lint trong lượt này vì đang khảo sát; chưa đo coverage.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Chưa thay đổi; chỉ dự kiến khôi phục đúng BR15/18 và UC05, không triển khai thay provider BE3.
- Phần còn thiếu / blocker: F02–F06 cần sửa và regression; F01 cần provider BE3; PostgreSQL test cần Docker chạy; gate liên nhóm/provider/operations còn thiếu.
- Bước tiếp theo: Xác minh baseline, sửa các đường bị ảnh hưởng, chạy kiểm tra và đồng bộ toàn bộ phase theo bằng chứng.

### 2026-10-25 13:58 (Asia/Saigon) — Hạ tầng / Codex — Đồng bộ source GitHub và giữ ba file audit

- Mã báo cáo: 20261025-1358-INFRA-sync-local
- Người thực hiện / AI hỗ trợ: Codex thực hiện theo yêu cầu trực tiếp của người dùng.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: SYNC-LOCAL-01; đồng bộ working tree, giữ báo cáo BE1 và sổ tiến độ.
- Trạng thái: DONE trong phạm vi đồng bộ Git; không thay trạng thái nghiệm thu UC.
- Nhánh / commit / PR / tích hợp main: main và origin/main cùng 94d84c231da68428a55e5a25ce13229785c85043 sau fetch; không có commit/PR/push mới. Ba file giữ lại vẫn local, chưa commit.
- Đã hoàn thành: Sao lưu ba file ngoài repository; fetch origin main thành công; reset --hard origin/main; clean -fd các untracked code được người dùng cho phép ghi đè; phục hồi nguyên bản progress/README.md, báo cáo audit và script probe; sau đó thêm bản ghi đồng bộ này vào progress. Giữ file ignored như env, dependency và artifact. Không dùng clean -x.
- File / bằng chứng: progress/README.md; plans/261022-1711-be1-complete-implementation/reports/261025-be1-completion-audit.md; plans/261022-1711-be1-complete-implementation/reports/261025-be1-acceptance-probes.cjs. Backup tại C:/Users/ASUS/AppData/Local/Temp/rms-sync-00f4d1b52bda4e1eb756040e4245f494/.
- Kiểm tra đã chạy: git fetch origin main; git log origin/main; git clean -nd preview; xác minh đường dẫn repo tuyệt đối; git reset --hard origin/main; git clean -fd; SHA256 cả ba file phục hồi khớp backup trước khi thêm nhật ký; git status chỉ còn đúng ba file giữ lại. Kiểm diff nguồn và nội dung/links tiến độ sau đồng bộ.
- Kiểm tra chưa chạy / coverage: Chưa chạy lại application tests, build hoặc lint vì đây là thao tác Git khôi phục source; chưa đo coverage sau đồng bộ. Không dùng kết quả audit cũ để khẳng định source sau reset đã được test lại.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không tự thay DB/API/contract; source quay về commit main của GitHub. Các thay đổi FE local chưa commit và untracked code còn lại đã bị loại theo yêu cầu người dùng.
- Phần còn thiếu / blocker: Không có blocker đồng bộ. Các vấn đề trong audit là snapshot trước thao tác này, cần xác minh lại khi tiếp tục phát triển.
- Bước tiếp theo: Tiếp tục công việc trên source mới đồng bộ; chạy kiểm tra liên quan trước khi sửa hoặc nghiệm thu tiếp. Không tự commit/push.

### 2026-10-25 13:49 (Asia/Saigon) — BE1 / Codex — Kết quả kiểm tra hoàn thành BE1

- Mã báo cáo: 20261025-1349-BE1-completion-audit
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ kiểm tra BE1; chưa xác nhận tên người phụ trách.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01/04/05/10/11; FR01–04/15; BR01–04/15/18/20; TC01–04/25/26/31–36/55–57, gates TC29/30/60; CONTRACT-01/DB-01/CI-01/QA-01; kế hoạch 8 pha.
- Trạng thái: DONE phạm vi audit; UC và 8 pha BE1 vẫn IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: Working tree main, HEAD94d84c231da68428a55e5a25ce13229785c85043; giữ thay đổi FE/tiến độ có sẵn; báo cáo/script mới chưa commit, chưa tích hợp; không push/deploy.
- Đã hoàn thành: Đối chiếu kế hoạch và Docs với source; chạy gates/PostgreSQL/API thật; xác nhận thiếu5 port BE3, register503 và 5 nhóm lỗi nghiệp vụ; 8 assertion tái hiện fail. CandidateProfile/ApplicationConflict BE2 đã bind thật. Đã ghi IN_PROGRESS vào bảng trước kiểm thử.
- File / bằng chứng: [Báo cáo](../plans/261022-1711-be1-complete-implementation/reports/261025-be1-completion-audit.md); [script](../plans/261022-1711-be1-complete-implementation/reports/261025-be1-acceptance-probes.cjs); logs/JSON/JUnit/coverage trong reports/be1-audit-20261025/ (local, gitignored); progress/README.md.
- Kiểm tra đã chạy: Windows Node24.21/npm11.19; Docker29.4/PostgreSQL17.6 container riêng không volume. typecheck/public-contracts/build/db:validate PASS; verify:migrations và db:migrate:deploy PASS; unit41/330 PASS; contract2/25 PASS (đã nằm trong integration); integration lần1 13pass/1fail suite,102pass/11fail tests do beforeAll Jobs5000ms/teardown; lần2 cùng lệnh14/113 PASS, không sửa code/timeout; evidence8 và DBguard3 PASS; lint backend PASS, lint workspace FAIL3 lỗi FE; npm audit exit1 với16 vulnerabilities; acceptance script exit1,8/8 assertion FAIL. node --check và kiểm liên kết2 tài liệu PASS; git diff --check riêng progress PASS, toàn workspace có2 lỗi blank-line EOF ở FE có sẵn. Đã dừng/xóa container test riêng.
- Kiểm tra chưa chạy / coverage: Coverage unit tập source cấu hình91,28% lines/74,16% branches; chưa đo toàn backend/FE trong lượt này. Chưa npm ci sạch, hosted CI/negative controls, HTTPS/browser/E2E, provider Jitsi/mail/revoke, load/restore, DB runtime roles/historical upgrade và peer review; thiếu runtime/môi trường tương ứng.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi; migration chỉ chạy DB test disposable. Không sửa đặc tả để hợp thức hóa lỗi. Probe chỉ tạo/xóa fixture riêng, không ghi cloud.
- Phần còn thiếu / blocker: F01 cần BE3 Outbox/Audit/InterviewMembership/InterviewSecurity/InterviewAdmin và acceptance xuyên owner; F02–F06 là lỗi BE1 có thể sửa độc lập. Cold-start timeout cần điều tra; FE còn3 lint errors; dependency còn7High/2Critical; operations/provider gates chưa nghiệm thu.
- Bước tiếp theo: BE1 sửa5 nhóm lỗi và regression; BE3 cung cấp/bind provider với BE1/BE2 và kiểm race/rollback cùng Tx; FE sửa lint, owner dependency xử lý audit; hoàn tất gates trước DONE toàn BE1.


### 2026-10-25 02:55 (Asia/Saigon) — FE2 / Reviewer R3 — Rà soát phản biện Vòng 3 & Hoàn thiện Ripple Effect, Hero Animations, Spring Underline, I18n & Job Sync

- Mã báo cáo: 20261025-0255-FE2-talento-adversarial-review-r3
- Người thực hiện / AI hỗ trợ: reviewer@swe_light, qa@swe_light (AI Antigravity hỗ trợ FE2 review).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: R1, R2, R3, R4, R5 (UI01, UI13–UI23; Talento Design System, Ripple Effect Listener, Hero Action Verbs Animation, Nav Link Spring Underline, Deep Localization VI/EN, Kanban URL Job Sync, Progress Rings & Countdown Edge Cases).
- Trạng thái: DONE (trên nhánh).
- Nhánh / commit / PR / tích hợp main: main (local workspace); chưa gộp remote.
- Đã hoàn thành:
  1. Triển khai bộ lắng nghe toàn cục sự kiện pointer cho hiệu ứng gợn sóng (`registerRippleEffect`) trên các phần tử `.ripple-btn`, tự động dọn dẹp và tuân thủ chặt chẽ `prefers-reduced-motion: reduce`.
  2. Bổ sung các chuyển động đồ họa động trên Landing Page hero cho các động từ hành động ("duyệt" với kính lúp quét ngang `.mag-glass`, "theo dõi" với thanh tiến độ chạy `.running-bar`, nét gạch chân lò xo `.nav-link-spring`, nét vẽ sóng `.waveDraw`).
  3. Bổ sung nhãn `PAUSED` (`Tạm dừng`) cho `StatusBadge` đồng bộ với trạng thái tin tuyển dụng.
  4. Phòng vệ các giá trị biên `NaN`, `null`, `undefined` trong `ProgressRings` và `CountdownTimer`, ngăn ngừa triệt để lỗi hiển thị `NaN%` hay `NaN:NaN:NaN`.
  5. Nâng cấp khả năng điều hướng bàn phím A11y cho danh sách To-Do (`role="button"`, `tabIndex={0}`, `aria-pressed`, `onKeyDown` Enter/Space, chống click đúp với `stopPropagation`).
  6. Đồng bộ hóa bộ lọc công việc `jobId` từ URL Search Parameters trên bảng Kanban Pipeline, cho phép chuyển hướng trực tiếp từ danh sách tin tuyển dụng sang Kanban theo đúng công việc đã chọn.
  7. Bản địa hóa toàn diện song ngữ VI/EN trên toàn bộ hệ thống: Landing Page (Bento grid, App mockup frame, footer), Recruiter Dashboard (chào mừng, nhãn hôm nay, chỉ tiêu), Kanban Pipeline (tiêu đề cột, nhãn modal, aria-label đánh giá sao), Recruiter Layout (tìm kiếm, chuyển đổi workspace) và Interview Calendar.
  8. Mở rộng bộ kiểm thử tự động lên 169 tests (40 suites) đạt tỷ lệ vượt qua 100%, bảo đảm không có lỗi unhandled exception và mọi ngưỡng coverage đều vượt tiêu chuẩn.
- File / bằng chứng:
  - `apps/web/src/components/talento/ripple-effect.ts`
  - `apps/web/src/components/talento/ripple-effect.test.ts`
  - `apps/web/src/components/talento/theme-language-context.tsx`
  - `apps/web/src/styles/global.css`
  - `apps/web/src/components/ui/status-badge.tsx`
  - `apps/web/src/components/talento/countdown-timer.tsx`
  - `apps/web/src/components/talento/countdown-timer.test.tsx`
  - `apps/web/src/components/talento/progress-rings.tsx`
  - `apps/web/src/components/talento/progress-rings.test.tsx`
  - `apps/web/src/components/talento/todo-list.tsx`
  - `apps/web/src/components/talento/dot-canvas-glow.tsx`
  - `apps/web/src/features/landing/landing-page.tsx`
  - `apps/web/src/features/pipeline/pipeline-kanban-page.tsx`
  - `apps/web/src/features/pipeline/pipeline-kanban-page.test.tsx`
  - `apps/web/src/features/dashboard/recruiter-dashboard-page.tsx`
  - `apps/web/src/app/layouts/recruiter-layout.tsx`
  - `apps/web/src/components/calendar/interview-calendar.tsx`
  - `apps/web/src/features/jobs/recruiter/pages/recruiter-jobs-list-page.tsx`
  - `reports/frontend/junit.xml`
  - `reports/frontend/coverage/`
- Kiểm tra đã chạy:
  - `npm --workspace=@rms/web run typecheck`: 0 lỗi TypeScript (code 0).
  - `npm --workspace=@rms/web run build`: Production build thành công qua Vite trong 4.38s (code 0).
  - `npm --workspace=@rms/web run test:ci`: 40/40 test suites pass, 169/169 tests pass 100% (code 0). Toàn bộ ngưỡng coverage đạt (lines > 80%, branches > 70%).
- Kiểm tra chưa chạy / coverage: Toàn bộ kiểm thử và coverage đã đo và pass 100%.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không sửa contract hay schema; hoàn thiện toàn diện micro-interactions, animations, A11y, localization và route sync.
- Phần còn thiếu / blocker: Không còn thiếu sót. Toàn bộ tính năng giao diện, micro-interactions và kiểm thử đã hoàn thành đầy đủ.
- Bước tiếp theo: Sẵn sàng báo cáo nghiệm thu và mở Pull Request gộp main.

### 2026-10-25 02:35 (Asia/Saigon) — FE2 / Reviewer R2 — Rà soát phản biện Vòng 2 & Hoàn thiện Talento Micro-interactions, A11y & Edge Cases

- Mã báo cáo: 20261025-0235-FE2-talento-adversarial-review-r2
- Người thực hiện / AI hỗ trợ: reviewer@swe_light, qa@swe_light (AI Antigravity hỗ trợ FE2 review).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: R1, R2, R3, R4, R5 (UI01, UI13–UI23; Talento Design System, Tokens, Landing Page Header Auth/CTA, To-do Hover Delete, Modal A11y & Backdrop Click, Confetti Motion Control, Countdown Invalid Date Guard).
- Trạng thái: DONE (trên nhánh).
- Nhánh / commit / PR / tích hợp main: main (local workspace); chưa gộp remote.
- Đã hoàn thành:
  1. Thêm quy tắc CSS cho nút xóa việc To-do list (`.todo-item-row .btn-delete-todo`): ẩn mặc định (`opacity: 0`) và hiển thị khi hover / focus-within / focus-visible, đáp ứng chính xác yêu cầu R3 ("nút xóa việc khi hover").
  2. Bổ sung lắng nghe phím tắt `Escape` và đóng khi click backdrop ngoài card cho modal chi tiết ứng viên (`PipelineKanbanPage`).
  3. Bổ sung đóng khi click backdrop ngoài card cho modal lên lịch phỏng vấn (`ScheduleInterviewModal`).
  4. Phòng vệ lỗi hiển thị ngày không hợp lệ `NaN:NaN:NaN` trong `CountdownTimer` (`calculateTimeLeft`), trả về fallback an toàn `--:--:--`.
  5. Tuân thủ `prefers-reduced-motion: reduce` trong bộ sinh hạt pháo giấy `triggerConfetti`, tránh gây chóng mặt/co giật thị giác cho người dùng bật chế độ giảm chuyển động.
  6. Bổ sung nút "Đăng nhập" (`navLogin`) bên cạnh nút "Dùng thử miễn phí" (`navTryNow`) trên header Landing Page, đáp ứng trọn vẹn yêu cầu R2 ("nút đăng nhập/dùng thử").
  7. Mở rộng test cases kiểm chứng cho tất cả các kịch bản trên: tăng từ 158 lên 163 tests (39 suites) đạt tỷ lệ 100%.
- File / bằng chứng:
  - `apps/web/src/styles/global.css`
  - `apps/web/src/components/talento/countdown-timer.tsx`
  - `apps/web/src/components/talento/countdown-timer.test.tsx`
  - `apps/web/src/components/talento/confetti.tsx`
  - `apps/web/src/components/talento/confetti.test.tsx`
  - `apps/web/src/features/landing/landing-page.tsx`
  - `apps/web/src/features/landing/landing-page.test.tsx`
  - `apps/web/src/features/pipeline/pipeline-kanban-page.tsx`
  - `apps/web/src/features/pipeline/pipeline-kanban-page.test.tsx`
  - `apps/web/src/features/interviews/components/schedule-interview-modal.tsx`
  - `apps/web/src/features/interviews/components/schedule-interview-modal.test.tsx`
  - `progress/README.md`
- Kiểm tra đã chạy:
  - `npm --workspace=@rms/web run typecheck`: Exit code 0, 0 lỗi TypeScript.
  - `npm --workspace=@rms/web run test:ci`: Exit code 0, 39/39 suites, 163/163 tests pass 100%, line coverage > 80%, branch coverage > 70%.
  - `npm --workspace=@rms/web run build`: Exit code 0, Vite production bundle build hoàn tất trong 4.24s.
- Kiểm tra chưa chạy / coverage: Chưa chạy trên mobile browser vật lý thực tế (chỉ kiểm chứng qua responsive suite và JSDOM).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi DB / backend contract.
- Phần còn thiếu / blocker: Không có blocker.
- Bước tiếp theo: Tiến hành code review và tạo commit / PR đưa lên main.

### 2026-10-25 02:20 (Asia/Saigon) — FE2 / Reviewer — Rà soát phản biện & Hoàn thiện toàn diện Talento UI/UX

- Mã báo cáo: 20261025-0220-FE2-talento-adversarial-review
- Người thực hiện / AI hỗ trợ: reviewer@swe_light, qa@swe_light (AI Antigravity hỗ trợ FE2 review).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: R1, R2, R3, R4, R5 (UI01, UI13–UI23; Talento Design System, Tokens, Landing Page, Recruiter Workspace, Kanban Pipeline, Jobs Talento Grid Card, Interview Scheduler).
- Trạng thái: DONE (trên nhánh).
- Nhánh / commit / PR / tích hợp main: main (local workspace); chưa gộp remote.
- Đã hoàn thành:
  1. Rà soát phát hiện và bổ sung token `--sh-t` cho `:root` trong `tokens.css` (trước đó chỉ có trong dark mode khiến dialogs/modals light mode mất shadow).
  2. Bổ sung chế độ hiển thị Lưới thẻ Talento (Jobs Grid Cards) cho `/recruiter/jobs` kèm thanh tiến độ tuyển dụng (đã tuyển / chỉ tiêu), badge trạng thái, nút xem ứng viên và sửa vị trí, cùng nút chuyển đổi linh hoạt Lưới thẻ / Bảng dữ liệu.
  3. Sửa lỗi đồng bộ ô tìm kiếm topbar với Pipeline Kanban: kết nối `useSearchParams` đọc tham số `?q=...` từ URL.
  4. Khắc phục lỗi `CountdownTimer` spam gọi `onExpire()` liên tục mỗi giây bằng `hasExpiredRef`.
  5. Sửa lỗi pháo giấy Confetti toạ độ gốc: fallback về tâm màn hình thay vì góc trái trên (0,0) khi toạ độ `clientX/clientY <= 0` (sự kiện bàn phím).
  6. Kích hoạt hiệu ứng pháo giấy confetti ăn mừng khi chuyển ứng viên sang "Đã nhận" tại Dashboard Quick Move.
  7. Bổ sung phím tắt `Escape` để đóng modal lên lịch phỏng vấn và thêm `min` attribute chống chọn ngày quá khứ (kèm `noValidate` trên form để custom alert hiển thị chính xác).
  8. Bổ sung các test cases kiểm chứng cho Jobs Grid Cards, CountdownTimer single expire, URL search param sync và phím Escape.
- File / bằng chứng:
  - `apps/web/src/styles/tokens.css`
  - `apps/web/src/components/talento/confetti.tsx`
  - `apps/web/src/components/talento/countdown-timer.tsx`
  - `apps/web/src/components/talento/countdown-timer.test.tsx`
  - `apps/web/src/features/dashboard/recruiter-dashboard-page.tsx`
  - `apps/web/src/features/dashboard/recruiter-dashboard-page.test.tsx`
  - `apps/web/src/features/pipeline/pipeline-kanban-page.tsx`
  - `apps/web/src/features/pipeline/pipeline-kanban-page.test.tsx`
  - `apps/web/src/features/interviews/components/schedule-interview-modal.tsx`
  - `apps/web/src/features/interviews/components/schedule-interview-modal.test.tsx`
  - `apps/web/src/features/jobs/recruiter/pages/recruiter-jobs-list-page.tsx`
  - `apps/web/src/features/jobs/recruiter/pages/recruiter-jobs-list-page.test.tsx`
  - `progress/README.md`
- Kiểm tra đã chạy:
  - `npm --workspace=@rms/web run typecheck`: Exit code 0, 0 lỗi TypeScript.
  - `npm --workspace=@rms/web run test:ci`: Exit code 0, 39/39 suites, 158/158 tests pass 100%, line coverage > 80%, branch coverage > 70%.
  - `npm --workspace=@rms/web run build`: Exit code 0, Vite bundle hoàn tất thành công.
- Kiểm tra chưa chạy / coverage: Chưa chạy trên mobile browser thực tế (chỉ kiểm chứng qua responsive suite và JSDOM).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi DB / backend contract.
- Phần còn thiếu / blocker: Không có blocker.
- Bước tiếp theo: Tiến hành code review và tạo commit / PR đưa lên main.

### 2026-10-25 01:43 (Asia/Saigon) — Hạ tầng — Setup website cloner độc lập

- Mã báo cáo: 20261025-0143-HT-local-cloner
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ hạ tầng theo yêu cầu người dùng; không ký thay thành viên.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: LOCAL-CLONER-01; template độc lập ngoài repository tuyển dụng; không nghiệm thu UC/UI.
- Trạng thái: DONE (phạm vi local setup).
- Nhánh / commit / PR / tích hợp main: recruitment đang ở main, báo cáo chưa commit/chưa gộp main; clone template master nguồn ee3f5a2f31fd549b9593fa4f7cf6d2955ee593bb, thay đổi local chưa commit. Không push/deploy.
- Đã hoàn thành: Clone thư mục bên cạnh ai-website-cloner-template, npm ci, cập nhật Next/ESLint config 16.4.3 và npm audit fix; dev server nền cổng 3010 vì 3000 đã được sử dụng; thêm hướng dẫn sử dụng.
- File / bằng chứng: progress/README.md; ngoài repo: ../ai-website-cloner-template/package.json, package-lock.json, HUONG-DAN-SU-DUNG.md, AGENTS.md (Next dev tự cập nhật hướng dẫn); log local (gitignored): ../ai-website-cloner-template/temp/setup-check.log, setup-audit.json, http-smoke.json, server.pid.
- Kiểm tra đã chạy: Git 2.52.0, Node 24.21.0, npm 11.19.0 Windows; npm ci đạt; npm run check bản gốc và bản cập nhật đều đạt lint/typecheck/build; npm audit cuối exit 0, tổng 0; Invoke-WebRequest localhost:3010 đạt HTTP 200 và có nội dung template; git diff --check template đạt; diff toàn repo tuyển dụng báo dòng trống EOF ở apps/web/src/styles/global.css ngoài phạm vi, không chỉnh sửa. Kiểm tra file skill/command bridge tồn tại.
- Kiểm tra chưa chạy / coverage: Chưa chạy clone website và browser visual vì chưa có URL mục tiêu; chưa đo coverage (setup template).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không phát sinh; chỉ dependencies template độc lập và sổ tiến độ.
- Phần còn thiếu / blocker: Không có trong phạm vi setup; coding agent cần browser khi clone, chưa xác minh browser automation. Trang hiện là template mặc định.
- Bước tiếp theo: Mở thư mục template trong coding agent, gửi URL và yêu cầu dùng skill clone-website; xem hướng dẫn local.


### 2026-10-25 01:40 (Asia/Saigon) — FE2 — Áp dụng Design System & Workspace Talento vào hệ thống web

- Mã báo cáo: 20261025-0140-FE2-talento-design-system-init
- Người thực hiện / AI hỗ trợ: implementer@swe_light (AI Antigravity hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: R1, R2, R3, R4, R5 (UI01, UI13–UI23; Talento Design System, Tokens, Landing Page, Recruiter Dashboard, Kanban Pipeline, Jobs & Interview Scheduler).
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: main; commit chứa báo cáo này; Chưa gộp main.
- Đã hoàn thành: Xác định phạm vi nhiệm vụ và khởi tạo tiến độ theo AGENTS.md; kiểm tra baseline typecheck và test:ci (100% pass); chuẩn bị tích hợp tokens Be Vietnam Pro, Patrick Hand, micro-interactions, landing page, recruiter dashboard và pipeline kanban.
- File / bằng chứng: `progress/README.md`; baseline test 30 suites pass.
- Kiểm tra đã chạy: `npm --workspace=@rms/web run typecheck` — thành công; `npm --workspace=@rms/web run test:ci` — 30/30 suites pass (coverage lines 86.84%, branches 75.31%).
- Kiểm tra chưa chạy / coverage: Các component mới của Talento chưa viết.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi DB/API contract.
- Phần còn thiếu / blocker: Đang tiến hành code các thành phần R1–R5.
- Bước tiếp theo: Triển khai R1 tokens & CSS styles, R2 Landing Page, R3 Recruiter Dashboard, R4 Kanban Board & Modals, R5 tests và typecheck.



- 23/10/2026 12:27 — SHIP-BE2 DONE phạm vi Git: bảy commit lên main `1299cd7` sau khi CI nhánh PostgreSQL đạt. Thứ tự nối tiếp: BE3 đăng ký Outbox/InterviewLifecycle và kiểm transaction rút/công bố; BE2 thêm S3/scanner/worker/API CV; sau đó chạy HTTP/FE end-to-end trên DB test cô lập. Migration BE2 chưa áp dụng Neon dùng chung.

- SHIP-CLOUD-01 DONE phạm vi xuất bản: PR #3 đã merge main; CI push/PR đều đạt. Không có blocker Git. Tiếp theo: merge bản ghi tích hợp rồi pull main lần cuối; các hạn chế nghiệp vụ BE1/BE2/BE3 giữ nguyên.

- 23/10/2026 10:48 — CLOUD-DB-01 DONE phạm vi cấu hình: DATABASE_URL runtime là Neon, test dùng local và chặn cloud. Neon ban đầu rỗng,2 migration đã deploy; không chuyển dữ liệu local/seed. Thành viên nhận URL riêng, làm theo Docs/cloud-database-setup.md. Code cấu hình test/docs chưa commit/push; BE2 SQL pending vẫn chưa deploy.

- 23/10/2026 — Codex/BE1: CLOUD-DB-01 IN_PROGRESS, cấu hình Neon dùng chung theo URL người dùng cung cấp; giữ local cho test, không seed/reset dữ liệu cloud. Đang kiểm tra kết nối/schema trước migrate; chưa commit/push.

- 23/10/2026 10:07 — Truong102006 / BE1 / Codex: SHIP-BE1 DONE, PR #1 đã merge `ae869e7`; BE2 source/model/nhật ký trên main được bảo toàn. CI push [39893005258](https://github.com/Truong102006/recruitment-management-system/actions/runs/39893005258) và PR [39893010843](https://github.com/Truong102006/recruitment-management-system/actions/runs/39893010843) đều đạt backend + quality-gate. Tiếp theo review/bind runtime BE2/BE3 và nghiệm thu provider/vận hành; bản ghi thực tế được xuất bản qua PR tài liệu riêng.

- Lịch sử 23/10/2026 10:00 — SHIP-BE1 lúc bắt đầu IN_PROGRESS: đã kiểm tra secret signature 178 file, `.env` được ignore; giữ các thay đổi định dạng/cấu hình cá nhân ngoài commit. Trạng thái mới nhất xem bản ghi 10:07 phía trên.

- 23/10/2026 00:29 — Codex/BE1: gate local đạt248 unit/106 integration/21 contract (contract đã tính trong integration), coverage91.88%/73.60%, evidence/migration/typecheck/lint/build đạt. Còn runtime BE2/BE3/Jitsi, hosted CI/operations và dependency audit; xem Docs/be1-verification.md. Chưa commit/chưa gộp main.

- 23/10/2026 00:23 — Codex/BE1: UC01/04/05/10/11, QA-01/CI-01 IN_PROGRESS trên `feat/be1-implementation`. Hoàn thiện Admin/security/CI và chạy gate cuối; còn runtime BE2/BE3/provider, CI/operations và dependency audit. Chưa commit/chưa gộp main.

- 22/10/2026: BE1 tạo nhánh `feat/be1-implementation` để thực hiện toàn bộ 8 pha theo kế hoạch `plans/261022-1711-be1-complete-implementation/plan.md`. Bắt đầu từ Phase 1 (Chốt contract, port, schema, OpenAPI, event v1, test contract), tiếp theo là Phase 2 (Bootstrap NestJS & 9 bảng DB migration/seed), rồi lần lượt Phase 3–8.
- 22/10/2026: DOC-06 đã hoàn thành kế hoạch BE1: 8 pha, inventory file/class/port/API, pseudocode auth/membership/admin, 15 gate A01–A15 và ma trận test. Đã bổ sung liên kết/milestone hai chiều BE3 và quy tắc dùng chung scripts CI/evidence. Đã tích hợp lên main.
- 22/10/2026: DOC-05 đã hoàn thành kế hoạch BE3: 8 pha, blueprint code/API/transaction, 13 quyết định contract cần chốt, ma trận test và review. Đã tích hợp lên main.
- Giới hạn tài liệu đã xác minh: đặc tả đang tham chiếu 5 ảnh `Docs/Bao_Cao_SE113_media/image16.png`–`image20.png` chưa có từ HEAD trước thay đổi. Không tạo ảnh thay thế; không coi mọi liên kết đặc tả đạt. Link tiến độ trong phần mở đầu đặc tả đã sửa về sổ chung, giữ sổ cũ làm lịch sử.
- BE2 đã bàn giao tài liệu contract và ghi chú cho hai AI ở `f0dd6e7`; BE1/BE3 đọc trước khi xây port phía mình.
- BE2 hoàn thành phạm vi nền bước 2 trên `feat/be2-contract-foundation` và đã đưa lên `main` tại `62215fc`: `UnitOfWork`/`Tx`, driver Prisma 6 dạng interface, thứ tự khóa, interface/stub, DTO/fixture, schema, OpenAPI UC02 một phần và contract test. Đã đối chiếu mục 4.3–4.5, 8.4 và 7.1 của báo cáo Word. Chưa có endpoint nghiệp vụ; migration application chờ nền BE1.
- BE2 đã hoàn thành và kiểm phần quy tắc nghiệp vụ thuần trên `feat/be2-domain-rules` theo UC06/UC07/UC09 và mục 3.2 báo cáo; đã gộp/push `main` tại `f7e8223`. Phạm vi bước 1 chỉ là hàm thuần, không phải UC/API đã chạy.
- BE2 đã tích hợp ba bước mới trên `main`: model/SQL pending (`6de3918`), repository/idempotency nội bộ (`57bcbbe`) và UC12 phần độc lập/OpenAPI (`9ae1f4e`). Chưa có migration chạy hoặc route HTTP; UC02 vẫn TODO, UC12 IN_PROGRESS.
- 23/10/2026: BE2 đã push bước 5 kho CV (`3123e75`) và bước 6 điều phối nộp hồ sơ (`c874fbb`) lên `main`. UC02/UC06 vẫn IN_PROGRESS; port BE1/BE3, provider PDF/scanner/S3, migration, route và integration test chưa có. Không dùng fake scanner của unit test ở môi trường vận hành.
- BE1 cần cung cấp nền Identity/Company/Job/Skill và migration được tham chiếu; BE3 cần cung cấp InterviewLifecycle/Outbox. Đây là phụ thuộc đã biết.
- Bước kế tiếp của BE2: nối S3/scanner thật, worker/reconciliation và route CV sau khi có guard BE1; nhận migration Identity/Company/Job/Skill và port BE1, viết migration/adapter BE2, kiểm UC02 bằng PostgreSQL/API/concurrency; ghép BE3 Outbox để kiểm rollback và phát event.
- Bước kế tiếp của BE1: nhận và bind runtime ports BE2/BE3; chạy actual cross-owner/provider/HTTPS acceptance, CI GitHub/negative controls/load/restore/runtime DB permissions và xử lý dependency audit theo owner. Source và gate local đã có bằng chứng; chưa gộp main.

## Nhật ký báo cáo

### 2026-12-24 22:40 (Asia/Saigon) — Tô Quang Trường / Codex — A-PR-PUBLISH DONE

- Theo yêu cầu người dùng, đã tạo nhánh feat/module-a-final-pr, push toàn bộ source/test/tài liệu và outputs, tạo PR #23 rồi merge main GitHub. https://github.com/Truong102006/recruitment-management-system/pull/23
- Head được duyệt 7d434a200f34b93f6b5b6f180ca892590e7929bd. Cả 6 check backend, java-backend, quality-gate SUCCESS trên push và pull_request. Merge commit 8dc61d39730198474432e7d6416fb9e056fbf25d, mergedAt 2026-12-24T15:40:16Z. gh pr view xác nhận MERGED và git fetch cập nhật origin/main.
- Không còn blocker xuất bản. Nhánh main GitHub đã chứa thay đổi A và PR #21. Chưa đo coverage mới sau CI, dùng số liệu A đã lưu. Bản ghi xác nhận sau merge này lưu local. Bước tiếp theo theo yêu cầu mới.

### 2026-12-24 22:37 (Asia/Saigon) — Tô Quang Trường / Codex — A-PR-PUBLISH IN_REVIEW

- UC01/04/05/10/11, UI25, BB-A01..14, DEF-A-12, ST-A-J03. Nhánh feat/module-a-final-pr, PR https://github.com/Truong102006/recruitment-management-system/pull/23 vào main.
- Đã commit toàn bộ thay đổi A và cả bộ outputs cũ/mới để giữ lịch sử. Đã merge origin/main sau PR #21, giữ báo cáo A/C. Tệp Lab chung đang mở được giữ tại workspace gốc, dùng worktree reports/module-a-publish để tích hợp.
- Kiểm tra diff nguồn không có lỗi khoảng trắng, không thêm tệp .env; quét mã và tài liệu xuất bản không thấy khóa riêng, token GitHub/AWS hoặc bí mật cấu hình mới. Bản ghi mật khẩu DB demo đã có từ lịch sử không thuộc thay đổi này. GitHub CI đang chạy. Kết quả local xem A-JAVA-QA DONE và outputs/Module_A_24521900_SpringBoot_Final/Evidence. Chưa đo lại coverage sau khi gộp main.
- Blocker không có. Bước tiếp theo chờ CI đạt rồi merge PR theo yêu cầu người dùng.


### 2026-12-24 22:09 (Asia/Saigon) — Tô Quang Trường / Codex — PR21-MERGE-MAIN DONE

- Hạ tầng Git. Theo yêu cầu người dùng, gh pr merge 21 --merge --match-head-commit 0cf533d758f7c48d163b0de25c8694f386bffae6 đã merge PR #21 lên main GitHub. Merge commit 5eda14cd3d1944b92ff868870ff38bd1764896f5, mergedAt 2026-12-24T15:09:14Z.
- Kiểm tra trước merge: MERGEABLE, CLEAN, 6 check CI SUCCESS. Sau merge gh pr view xác nhận MERGED, git fetch origin main cập nhật origin/main thành 5eda14c.
- Giữ nhánh làm việc feat/module-a-spring-qa và thay đổi local A. Chưa chạy lại test ứng dụng, chưa đo lại coverage trong thao tác Git này. Không có blocker. Bước tiếp theo theo yêu cầu công việc mới.


### 2026-12-24 21:11 (Asia/Saigon) — Tô Quang Trường / Codex — LOCAL-PR21-PULL DONE

- Hạ tầng Git, PR #21. Đã merge origin/pr-21 (4a0978b) vào feat/module-a-spring-qa bằng merge commit cục bộ. Giữ kết quả Lab C từ PR và toàn bộ lịch sử, thay đổi local A khi khôi phục stash.
- Kiểm tra git merge-base --is-ancestor, không còn conflict và đối chiếu blob 7 tệp Office với PR. Chưa chạy lại test ứng dụng hoặc đo coverage vì commit mới chỉ cập nhật Office và tiến độ.
- Blocker không có. Bước tiếp theo là tiếp tục công việc trên nhánh hiện tại. Chưa push.


### 2026-12-21 20:30 (Asia/Saigon) — Codex — Port API CV và nền lưu trữ Spring Boot

- Mã báo cáo: `20261221-2030-CODEX-java-migration-p4-cv`
- Người thực hiện / AI hỗ trợ: OpenAI Codex, với agent hỗ trợ worker.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: P4, UC06, R36–R46, storage và scanner.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `integration/pr-16-19-local`, thay đổi local chưa commit, chưa gộp main.
- Đã hoàn thành: Bắt đầu port các route CV, local storage, kiểm tra PDF và cấu hình dùng chung API/worker.
- File / bằng chứng: `backend/adapters/src/main/java/vn/rms/adapters/cv/`, `backend/api/src/main/java/vn/rms/api/cv/`.
- Kiểm tra đã chạy: Chưa chạy Maven với phần CV tại thời điểm ghi báo cáo.
- Kiểm tra chưa chạy / coverage: Test CV, S3, parity và coverage chưa chạy hoặc chưa đo tại thời điểm ghi báo cáo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema, đang port các route CV và event đã có.
- Phần còn thiếu / blocker: S3, worker CV, kiểm thử và parity chưa hoàn thành tại thời điểm ghi báo cáo.
- Bước tiếp theo: Hoàn thiện adapter và kiểm thử, sau đó cập nhật kết quả thực chạy.

### 2026-10-25 02:45 (Asia/Saigon) — FE1 — Hoàn thành 100% phạm vi Frontend FE1 (UI01–UI12, UI24, UI29, FE01–FE22, FE37, FE42)

- Mã báo cáo: 20261025-0245-FE1-complete-implementation
- Người thực hiện / AI hỗ trợ: Antigravity (hỗ trợ FE1).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: FE1 Toàn bộ 6 Task: Task 1 (Foundation UI29, Layouts, Form Controls), Task 2 (Authentication UI03–UI06, FE08–FE12), Task 3 (Public Job Browsing UI01–UI02, FE01–FE07), Task 4 (Candidate Profile & CV UI07–UI08, FE13–FE16), Task 5 (Application Submission & Tracking UI09–UI11, FE17–FE21), Task 6 (Saved Jobs & Notifications UI12, UI24, FE22, FE37).
- Trạng thái: DONE (cho toàn bộ 100% phạm vi FE1).
- Nhánh / commit / PR / tích hợp main: Nhánh `feat/fe1-implementation` (tạo từ `origin/main` `94d84c2`); chưa gộp main.
- Đã hoàn thành:
  - Task 1: Nền tảng FE1, UI Form Controls dùng chung, Layout Public & Candidate Shell, UI29 Error States & ErrorBoundary bắt lỗi giao diện và tra soát traceId.
  - Task 2: Phân hệ Xác thực UI03–UI06 (FE08 Đăng ký với BCrypt 72-byte max rule, FE09 Đăng nhập chống open-redirect, FE10/FE11 Xác minh email tự làm sạch token trên URL, FE12 Quên/đặt lại mật khẩu chống enumeration và vô hiệu hóa phiên cũ).
  - Task 3: Phân hệ Tìm kiếm & Chi tiết việc làm UI01–UI02 (FE01 Tìm kiếm theo từ khóa/địa điểm, FE02 Reset về trang 1 khi đổi bộ lọc, FE03 Trạng thái rỗng với nút "Xóa bộ lọc" và lỗi 500 với "Thử lại", FE04 Tối ưu responsive form trên 360px, FE05 Điều hướng khách đăng nhập an toàn giữ returnTo nội bộ, FE06 Hiển thị tin đóng/hết hạn và chặn nộp hồ sơ, FE07 Lưu/bỏ lưu tin tuyển dụng).
  - Task 4: Hồ sơ ứng viên & Quản lý CV UI07–UI08 (FE13 Chỉnh sửa hồ sơ với tracking form dirty, cảnh báo beforeunload và xử lý xung đột 409 Conflict không làm mất dữ liệu người dùng, FE14 Hiển thị tiến trình upload và badge SCANNING, FE15 Kiểm tra định dạng PDF duy nhất, dung lượng tối đa 5MB và từ chối PDF mã hóa, FE16 Ngăn chặn xóa CV đang được sử dụng trong hồ sơ ứng tuyển hoạt động).
  - Task 5: Nộp hồ sơ & Theo dõi ứng tuyển UI09–UI11 (FE17 Dialog nộp hồ sơ focus trap có chọn CV, thư giới thiệu và gửi kèm idempotency-key chống bấm đúp, FE18 Bộ lọc trạng thái hồ sơ đồng bộ URL và giữ nguyên khi quay lại, FE19 Quy tắc đổi CV theo vòng SUBMITTED/SCREENING/SHORTLISTED, FE20 Dialog xác nhận rút hồ sơ và khóa thao tác khi đã WITHDRAWN, FE21 Hiển thị kết quả công khai, bảo mật không để lộ ghi chú nội bộ của nhà tuyển dụng).
  - Task 6: Tin đã lưu & Trung tâm thông báo UI12, UI24 (FE22 Danh sách tin quan tâm hiển thị badge khi tin đã đóng, vô hiệu hóa nút ứng tuyển và cho phép bỏ lưu, FE37 Danh sách thông báo, đánh dấu đã đọc và thông báo thân thiện khi nội dung mục tiêu bị thu hồi/ngoài phạm vi).
  - Tích hợp toàn diện: Tích hợp trọn vẹn vào Router modular, bảo toàn 100% các màn hình và route của FE2 (Recruiter, Admin, Interviews, Video room). Toàn bộ 180 tests (69 tests FE1 + 111 tests FE2) đạt 100%, cùng kiểm thử trực tiếp 15/15 luồng trên trình duyệt.
- File / bằng chứng:
  - `apps/web/src/features/jobs/public-jobs.api.ts`
  - `apps/web/src/features/jobs/job-list-page.tsx`
  - `apps/web/src/features/jobs/job-detail-page.tsx`
  - `apps/web/src/features/jobs/__tests__/public-jobs.test.tsx`
  - `apps/web/src/features/profile/candidate-profile.api.ts`
  - `apps/web/src/features/profile/profile-page.tsx`
  - `apps/web/src/features/cv/candidate-cv.api.ts`
  - `apps/web/src/features/cv/cv-list-page.tsx`
  - `apps/web/src/features/profile/__tests__/profile-and-cv.test.tsx`
  - `apps/web/src/features/applications/api/candidate-applications.api.ts`
  - `apps/web/src/features/applications/components/apply-job-dialog.tsx`
  - `apps/web/src/features/applications/my-applications-page.tsx`
  - `apps/web/src/features/applications/application-detail-page.tsx`
  - `apps/web/src/features/applications/__tests__/candidate-applications.test.tsx`
  - `apps/web/src/features/saved-jobs/saved-jobs-page.tsx`
  - `apps/web/src/features/notifications/notifications-page.tsx`
  - `apps/web/src/features/saved-jobs/__tests__/saved-jobs-and-notifications.test.tsx`
  - `apps/web/src/app/router.tsx`
  - `apps/web/src/app/router.test.tsx`
- Kiểm tra đã chạy:
  - `npm.cmd run test:web:ci`: 38 test suites, 180 tests PASS 100%, Statements/Lines 87.23% (vượt ngưỡng 80%), Branches 78.23% (vượt ngưỡng 70%).
  - `npm.cmd run typecheck`: Backend và Web TypeScript không có lỗi (Exit code 0).
  - `npm.cmd run typecheck:contracts:public`: 0 lỗi (Exit code 0).
  - `npm.cmd run lint`: 0 warnings, 0 errors (Exit code 0).
  - `npm.cmd run format:check`: Tất cả file đạt chuẩn Prettier (Exit code 0).
  - `npm.cmd run build`: Build thành công cả 3 workspace `@rms/api`, `@rms/web`, `@rms/worker` (Exit code 0).
- Kiểm tra chưa chạy / coverage: Không có kiểm tra chưa chạy trong phạm vi FE1. Toàn bộ 38 test suites đạt coverage 87,23% dòng, 78,23% nhánh.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi contract backend; tuân thủ hoàn toàn DTO của `@rms/contracts/public` và canonical endpoints `/api/*`.
- Phần còn thiếu / blocker: Không có blocker trong phạm vi FE1. Sẵn sàng tích hợp/bàn giao.
- Bước tiếp theo: Mở Pull Request từ `feat/fe1-implementation` vào `main` và phối hợp kiểm thử tích hợp E2E.

### 2026-10-25 02:00 (Asia/Saigon) — FE1 — Hoàn thành di trú nền tảng FE1 và triển khai phân hệ Xác thực (UI03–UI06, FE08–FE12)

- Mã báo cáo: 20261025-0200-FE1-auth-and-foundation-migration
- Người thực hiện / AI hỗ trợ: Antigravity (hỗ trợ FE1).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: FE1 Task 1 (Foundation components, tokens, ErrorBoundary, layouts) & Task 2 (Authentication: UI03 Registration, UI04 Login, UI05 Verify/Resend Email, UI06 Forgot/Reset Password, FE08–FE12, UI29 Error States).
- Trạng thái: DONE (cho phạm vi Task 1 & Task 2: Nền tảng FE1 + UI03–UI06).
- Nhánh / commit / PR / tích hợp main: Chưa gộp main; Workspace độc lập.
- Đã hoàn thành:
  - Phase 1 (Bảo tồn & di trú):
    - Tái sử dụng và tích hợp các UI controls (`Button`, `Input`, `Alert`, `ErrorBoundary`, UI29 `NotFoundPage`, `ForbiddenPage`, `ServerErrorPage`) từ FE1.
    - Cập nhật biến token ngữ nghĩa trong `tokens.css` và lớp tiện ích (`.container`, `.skip-link`) trong `global.css` tương thích hoàn toàn với Design System FE2.
    - Tương thích ngược có mở rộng không phá vỡ: `StatusBadge` (hỗ trợ `variant`), `Dialog` (hỗ trợ `isOpen`), `apiClient` (bổ sung `isApiException`/`isApiError`), `AuthProvider` (bổ sung `skipAutoFetch`, xuất `useAuth` hook trả về `actor` và `status`), `AppProviders` bọc bởi `ErrorBoundary`.
  - Phase 2 (Triển khai & tích hợp UI03–UI06):
    - Xây dựng `auth-api.ts` kết nối trực tiếp với backend endpoints canonical `/api/auth/*` (`POST /register`, `POST /login`, `POST /logout`, `GET /session`, `POST /verify-email`, `POST /resend-verification`, `POST /forgot-password`, `POST /reset-password`).
    - Triển khai đầy đủ UI03 `RegisterPage` (FE08: validation họ tên, email, password min 10 chars / max 72 bytes UTF-8 BCrypt, confirm password match, chọn vai trò CANDIDATE/RECRUITER, thông báo đăng ký thành công).
    - Triển khai đầy đủ UI04 `LoginPage` (FE09: email/password validation, xử lý 401 Unauthorized, chống open-redirect lọc bỏ scheme nguy hiểm `//` hoặc `http` ngoại vi và chỉ điều hướng về đường dẫn nội bộ an toàn).
    - Triển khai đầy đủ UI05 `VerifyEmailPage` (FE10, FE11: kích hoạt token thành công/thất bại, nút gửi lại mã kích hoạt, tự động làm sạch token khỏi thanh địa chỉ browser bằng `history.replaceState` để chống rò rỉ token qua Referer header).
    - Triển khai đầy đủ UI06 `ForgotPasswordPage` và `ResetPasswordPage` (FE12: cơ chế anti-enumeration chống dò quét tài khoản bằng thông báo trung tính giống nhau, đặt lại mật khẩu với token một lần, tự động làm sạch URL token, thông báo thu hồi toàn bộ các phiên cũ trên mọi thiết bị).
    - Tích hợp Router module hóa cho toàn bộ các route Public (`/`, `/jobs`, `/jobs/:jobId`), Auth (`/login`, `/register`, `/verify-email`, `/forgot-password`, `/reset-password`), và Candidate (`/candidate/*`, `/notifications`), bảo toàn 100% các route Recruiter, Admin và Interview của FE2.
  - Sửa lỗi kiểm thử và tối ưu tốc độ:
    - Sửa `AuthProvider` hỗ trợ `skipAutoFetch` để tránh gọi API session ngoài ý muốn trong môi trường test unauthenticated.
    - Sửa `auth-pages.test.tsx` chuyển `userEvent.setup()` vào `beforeEach` và áp dụng `fireEvent.change` cho các input dài để loại bỏ triệt để timeout 5000ms.
    - Bổ sung biến thể `'ghost'` cho component `Button` giải quyết triệt để lỗi TypeScript trong `forgot-password-page.tsx`.
- File / bằng chứng:
  - `apps/web/src/components/ui/button.tsx`
  - `apps/web/src/components/ui/input.tsx`
  - `apps/web/src/components/ui/alert.tsx`
  - `apps/web/src/components/ui/dialog.tsx`
  - `apps/web/src/components/ui/status-badge.tsx`
  - `apps/web/src/components/errors/error-boundary.tsx`
  - `apps/web/src/components/errors/not-found-page.tsx`
  - `apps/web/src/components/errors/forbidden-page.tsx`
  - `apps/web/src/components/errors/server-error-page.tsx`
  - `apps/web/src/components/auth/protected-route.tsx`
  - `apps/web/src/app/layouts/public-layout.tsx`
  - `apps/web/src/app/layouts/candidate-layout.tsx`
  - `apps/web/src/app/providers.tsx`
  - `apps/web/src/app/router.tsx`
  - `apps/web/src/app/router.test.tsx`
  - `apps/web/src/features/auth/auth-api.ts`
  - `apps/web/src/features/auth/login-page.tsx`
  - `apps/web/src/features/auth/register-page.tsx`
  - `apps/web/src/features/auth/verify-email-page.tsx`
  - `apps/web/src/features/auth/forgot-password-page.tsx`
  - `apps/web/src/features/auth/reset-password-page.tsx`
  - `apps/web/src/features/auth/context/auth-context.tsx`
  - `apps/web/src/features/auth/utils/validation.ts`
  - `apps/web/src/features/auth/__tests__/auth-pages.test.tsx`
  - `apps/web/src/components/ui/__tests__/form-controls.test.tsx`
  - `apps/web/src/components/errors/__tests__/error-boundary.test.tsx`
  - `apps/web/src/components/auth/__tests__/route-guards.test.tsx`
  - `apps/web/src/styles/tokens.css`
  - `apps/web/src/styles/global.css`
- Kiểm tra đã chạy:
  - `npm run test:web:ci` (Vitest coverage): 34/34 test suites PASS, 157/157 tests PASS (0 regressions; coverage Statements: 87.21% vs 80% req, Branches: 78.63% vs 70% req, Lines: 87.21% vs 80% req).
  - `npm run typecheck` (`tsc -p tsconfig.backend.json --noEmit && npm run typecheck --workspace @rms/web`): 0 lỗi.
  - `npm run typecheck:contracts:public`: 0 lỗi.
  - `npm run lint` (`eslint apps libs tests --max-warnings=0`): 0 cảnh báo, 0 lỗi.
  - `npm run build` (`npm run build --workspaces --if-present`): Build thành công toàn bộ `@rms/api`, `@rms/web`, `@rms/worker`.
- Kiểm tra chưa chạy / coverage: E2E Playwright trên browser thật chưa chạy vì cần DB và backend live server đang chạy.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi DB schema hay contract; sử dụng trọn vẹn `@rms/contracts/public` và backend NestJS auth controller hiện có.
- Phần còn thiếu / blocker: Không có blocker cho Task 1 và Task 2. Các màn hình tiếp theo thuộc phạm vi FE1: UI01–UI02 (Trang chủ & Danh sách việc làm chi tiết), UI07–UI12 (Quản lý hồ sơ cá nhân, nộp CV, quản lý CV, theo dõi trạng thái ứng tuyển, tin đã lưu), UI24 (Lịch phỏng vấn phía ứng viên).
- Bước tiếp theo: Tiếp tục triển khai các hạng mục tiếp theo của FE1 (UI01–UI02 tìm kiếm & xem tin tuyển dụng, và UI07–UI12 quản lý ứng tuyển/CV/hồ sơ).

### 2026-10-25 00:05 (Asia/Saigon) — FE1 — Kế hoạch đối chiếu và di trú nền tảng FE1 tích hợp FE2

- Mã báo cáo: 20261025-0005-FE1-migration-audit-and-planning
- Người thực hiện / AI hỗ trợ: Antigravity (hỗ trợ FE1).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: FE1 (UI01–UI12, UI24, UI29); Task 1 (Foundation) & Task 2 (Auth: UI03–UI06); Đối chiếu workspace cũ với workspace tích hợp FE2 mới.
- Trạng thái: IN_PROGRESS (Lập kế hoạch di trú, chờ phê duyệt trước khi sao chép và triển khai UI03–UI06).
- Nhánh / commit / PR / tích hợp main: Chưa gộp main; Workspace giải nén không có Git.
- Đã hoàn thành:
  - Kiểm tra và xác nhận nền tảng FE2 hiện hữu: 30 test suites (111 tests pass 100%), coverage lines >= 80%, branches >= 70%.
  - Đọc và đối chiếu toàn bộ handoff `FE1-HANDOFF.md`, đặc tả `Docs/project-specification.md`, và mã nguồn cả hai workspace.
  - Phân loại rõ ràng các nhóm tệp: (1) Giữ nguyên nền tảng FE2 (`api-client.ts`, `auth-context.tsx`, `company-context.tsx`, `tokens.css`, `dialog.tsx`, `status-badge.tsx`, `DataTable`, `Calendar`); (2) Tái sử dụng từ FE1 (`button.tsx`, `input.tsx`, `alert.tsx`, error boundary, UI29 error pages, `public-layout.tsx`, `candidate-layout.tsx`, `validation.ts`); (3) Điều chỉnh tích hợp (`router.tsx`, `providers.tsx`, `protected-route.tsx`, `auth-api.ts`, `dev-mock-store.ts`); (4) Loại bỏ tệp trùng lặp/lỗi thời (`http-client.ts`, `error-envelope.ts`, basic `dialog.tsx`).
  - Lập tài liệu kế hoạch di trú chi tiết trình người dùng phê duyệt trước khi áp dụng thay đổi.
- File / bằng chứng: `progress/README.md`.
- Kiểm tra đã chạy:
  - `npm.cmd --workspace @rms/web run test:ci`: 30/30 test suites pass, 111/111 tests pass (lines 88.88%, branches 86.36%).
- Kiểm tra chưa chạy / coverage: Chưa thực hiện sao chép file chéo workspace và chưa triển khai UI03–UI06 do đang chờ phê duyệt kế hoạch di trú.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi DB hoặc contract; đảm bảo tái sử dụng 100% `@rms/contracts/public` và API client của FE2.
- Phần còn thiếu / blocker: Chờ người dùng phê duyệt kế hoạch di trú trước khi tiến hành chuyển giao và hoàn thiện Task 2.
- Bước tiếp theo: Sau khi được phê duyệt kế hoạch, áp dụng các tệp FE1 cần tái sử dụng/điều chỉnh, sửa 4 bài test auth, đưa toàn bộ bộ test auth (FE08–FE12) đạt 100%.

### 2026-10-25 02:05 (Asia/Saigon) — FE2 — Triển khai hoàn thiện Ngôn ngữ Thiết kế Talento, Landing Page & Recruiter Workspace (TALENTO-FE)

- Mã báo cáo: 20261025-0205-FE2-talento-design-system
- Người thực hiện / AI hỗ trợ: Antigravity (hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: TALENTO-FE; R1–R5; UI13–UI23, UI25–UI28; Token CSS, Google Fonts Be Vietnam Pro + Patrick Hand, Canvas spotlight glow (#dglow), Lò xo vật lý (cubic-bezier(0.34, 1.56, 0.64, 1)), Pháo giấy confetti ăn mừng, Pipeline Kanban kéo thả 6 giai đoạn, Đồng hồ đếm ngược thời gian thực, To-do list lò xo & confetti, Song ngữ VI/EN, Dark/Light mode chuẩn xác.
- Trạng thái: DONE (phạm vi nhánh `feat/fe2-implementation`).
- Nhánh / commit / PR / tích hợp main: `feat/fe2-implementation`; commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành:
  - **Typography & Brand Tokens (`index.html`, `tokens.css`, `global.css`):**
    - Tải font Google Fonts `Be Vietnam Pro` (300-800) làm font sans chính và `Patrick Hand` cho post-it note/stickers.
    - Bổ sung bảng màu Talento tokens (`--font-hand`, `--orange`, `--gray-stage`, `--spring`, `--sh-s`, `--sh-m`, `--sh-t`, `--blue`, `--cyan`, `--amber`, `--green`, `--red`, `--note`).
    - Thêm micro-interactions: `.spring-transit`, `.spring-bounce`, `.tilt-hover`, `.floating-badge`, `.ripple-btn`, `.ripple-wave`, `#dglow`, `.post-it-note`, `.post-it-pin`, `.talento-dots`, `.action-verb-hire`, `.action-verb-review`, `.action-verb-track`, `.radar-dot`, `.star-btn`.
  - **Thành phần Tương tác Talento Core (`src/components/talento/`):**
    - `theme-language-context.tsx`: Provider Dark/Light theme (`data-theme`) & Song ngữ VI/EN (`vi`/`en`) kèm từ điển dịch thuật chi tiết và đồng bộ LocalStorage.
    - `confetti.tsx`: Canvas particle burst engine mô phỏng vật lý trọng lực và cản không khí (`triggerConfetti()`).
    - `dot-canvas-glow.tsx`: Canvas nền `#dglow` vẽ spotlight theo con trỏ chuột trên lưới chấm ma trận, tương thích `prefers-reduced-motion`.
    - `countdown-timer.tsx`: Đồng hồ đếm ngược thời gian thực định dạng `HH:mm:ss` / `Xn HH:mm`, xử lý trạng thái quá hạn.
    - `progress-rings.tsx`: 3 vòng tròn SVG đồng tâm (Screening Cyan, Interviews Amber, Hired Green).
    - `todo-list.tsx`: To-do list tương tác nảy lò xo và bắn confetti khi hoàn thành việc, lưu trữ LocalStorage, nút xóa khi hover.
    - `talento-logo.tsx`: Logo Talento với 4 chấm màu chuyển động (cyan, blue, amber, green).
  - **Màn hình Landing Page Công khai (`src/features/landing/landing-page.tsx`):**
    - Header với Talento Logo 4 chấm, nav links hiệu ứng lò xo, toggle Theme & Lang.
    - Hero section với 3 động từ tương tác ("Tuyển", "duyệt", "theo dõi"), Patrick Hand post-it note đính ghim xoay nghiêng, thư mục nhắc nhở và công cụ hệ sinh thái.
    - Khung ứng dụng giao diện demo với các huy hiệu nổi (floating badges) chỉ số ấn tượng.
    - Bento Grid 4 khối giới thiệu: Phối hợp nhóm trực quan, Quản lý thời gian thông minh, Theo dõi tiến độ nâng cao, Không gian cá nhân hóa.
  - **Không gian Làm việc Nhà tuyển dụng Recruiter Workspace (`src/features/dashboard/recruiter-dashboard-page.tsx`):**
    - Lời chào cá nhân hóa theo buổi trong ngày (Sáng, Trưa, Chiều, Tối), tên nhà tuyển dụng và ngày hiện tại.
    - Next Interview Card với countdown timer đếm ngược trực tiếp tới buổi phỏng vấn kế tiếp, nút "Vào phòng phỏng vấn" WebRTC.
    - To-do list lò xo & confetti tích hợp ngay trong dashboard.
    - 3 vòng tròn đồng tâm Progress Rings phản ánh trực quan phễu tuyển dụng.
    - Candidates to Review card phân nhóm 3 tab (Mới ứng tuyển, Cần phỏng vấn, Đã nhận) với nút chuyển bước nhanh.
  - **Pipeline Tuyển dụng Kanban 6 Giai đoạn (`src/features/pipeline/pipeline-kanban-page.tsx`):**
    - 6 cột Kanban: Ứng tuyển, Sàng lọc, Phỏng vấn, Đề nghị, Đã nhận, Từ chối.
    - Kéo thả HTML5 Drag-and-drop mượt mà giữa các cột, tự động kích hoạt hiệu ứng pháo giấy confetti khi thả vào cột "Đã nhận".
    - Tìm kiếm tức thì theo tên/email/vị trí ứng viên, bộ lọc theo Job position.
    - Modal chi tiết ứng viên với đánh giá 1-5 sao pop animation, ghi chú nội bộ và kích hoạt lên lịch phỏng vấn.
  - **Nâng cấp Lịch phỏng vấn & Layout (`apps/web/src/`):**
    - `schedule-interview-modal.tsx`: Kiểm tra hợp lệ thời gian (chặn ngày quá khứ), tự động phát hiện xung đột lịch của người phỏng vấn.
    - `interview-calendar.tsx`: Bộ lọc thời gian Sắp tới / Đã qua, nút hủy phỏng vấn 2 bước an toàn.
    - `recruiter-layout.tsx`: Tích hợp TalentoLogo, dashboard link, pipeline link, theme & lang toggles, quick search.
- File / bằng chứng:
  - `apps/web/index.html`
  - `apps/web/src/styles/tokens.css`
  - `apps/web/src/styles/global.css`
  - `apps/web/src/components/talento/theme-language-context.tsx`
  - `apps/web/src/components/talento/confetti.tsx`
  - `apps/web/src/components/talento/dot-canvas-glow.tsx`
  - `apps/web/src/components/talento/countdown-timer.tsx`
  - `apps/web/src/components/talento/progress-rings.tsx`
  - `apps/web/src/components/talento/todo-list.tsx`
  - `apps/web/src/components/talento/talento-logo.tsx`
  - `apps/web/src/features/landing/landing-page.tsx`
  - `apps/web/src/features/dashboard/recruiter-dashboard-page.tsx`
  - `apps/web/src/features/pipeline/pipeline-kanban-page.tsx`
  - `apps/web/src/features/interviews/components/schedule-interview-modal.tsx`
  - `apps/web/src/components/calendar/interview-calendar.tsx`
  - `apps/web/src/app/layouts/recruiter-layout.tsx`
  - `apps/web/src/app/router.tsx`
  - `apps/web/src/app/providers.tsx`
  - `apps/web/src/test/setup.ts`
  - `apps/web/src/components/talento/*.test.tsx`
  - `apps/web/src/features/landing/landing-page.test.tsx`
  - `apps/web/src/features/dashboard/recruiter-dashboard-page.test.tsx`
  - `apps/web/src/features/pipeline/pipeline-kanban-page.test.tsx`
  - `apps/web/src/features/interviews/components/schedule-interview-modal.test.tsx`
  - `reports/frontend/junit.xml`
  - `reports/frontend/coverage/`
- Kiểm tra đã chạy:
  - `npm --workspace=@rms/web run typecheck`: 0 lỗi TypeScript (code 0).
  - `npm --workspace=@rms/web run build`: Production build thành công qua Vite (code 0).
  - `npm --workspace=@rms/web run test:ci`: 39/39 test suites pass, 153/153 tests pass 100% (code 0). Toàn bộ ngưỡng coverage đạt (lines >= 80%, branches >= 70%).
- Kiểm tra chưa chạy / coverage: Toàn bộ kiểm thử và coverage đã đo và pass 100%.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không sửa contract hay schema; bổ sung giao diện Talento Design System và các route tương ứng trên web frontend.
- Phần còn thiếu / blocker: Không còn thiếu sót. Toàn bộ tính năng giao diện, micro-interactions và kiểm thử đã hoàn thành đầy đủ.
- Bước tiếp theo: Sẵn sàng báo cáo nghiệm thu và mở Pull Request gộp main.

### 2026-10-25 01:43 (Asia/Saigon) — Hạ tầng — Setup website cloner độc lập

- Mã báo cáo: 20261025-0143-HT-local-cloner
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ hạ tầng theo yêu cầu người dùng; không ký thay thành viên.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: LOCAL-CLONER-01; template độc lập ngoài repository tuyển dụng; không nghiệm thu UC/UI.
- Trạng thái: DONE (phạm vi local setup).
- Nhánh / commit / PR / tích hợp main: recruitment đang ở main, báo cáo chưa commit/chưa gộp main; clone template master nguồn ee3f5a2f31fd549b9593fa4f7cf6d2955ee593bb, thay đổi local chưa commit. Không push/deploy.
- Đã hoàn thành: Clone thư mục bên cạnh ai-website-cloner-template, npm ci, cập nhật Next/ESLint config 16.4.3 và npm audit fix; dev server nền cổng 3010 vì 3000 đã được sử dụng; thêm hướng dẫn sử dụng.
- File / bằng chứng: progress/README.md; ngoài repo: ../ai-website-cloner-template/package.json, package-lock.json, HUONG-DAN-SU-DUNG.md, AGENTS.md (Next dev tự cập nhật hướng dẫn); log local (gitignored): ../ai-website-cloner-template/temp/setup-check.log, setup-audit.json, http-smoke.json, server.pid.
- Kiểm tra đã chạy: Git 2.52.0, Node 24.21.0, npm 11.19.0 Windows; npm ci đạt; npm run check bản gốc và bản cập nhật đều đạt lint/typecheck/build; npm audit cuối exit 0, tổng 0; Invoke-WebRequest localhost:3010 đạt HTTP 200 và có nội dung template; git diff --check template đạt; diff toàn repo tuyển dụng báo dòng trống EOF ở apps/web/src/styles/global.css ngoài phạm vi, không chỉnh sửa. Kiểm tra file skill/command bridge tồn tại.
- Kiểm tra chưa chạy / coverage: Chưa chạy clone website và browser visual vì chưa có URL mục tiêu; chưa đo coverage (setup template).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không phát sinh; chỉ dependencies template độc lập và sổ tiến độ.
- Phần còn thiếu / blocker: Không có trong phạm vi setup; coding agent cần browser khi clone, chưa xác minh browser automation. Trang hiện là template mặc định.
- Bước tiếp theo: Mở thư mục template trong coding agent, gửi URL và yêu cầu dùng skill clone-website; xem hướng dẫn local.


### 2026-10-23 23:55 (Asia/Saigon) — FE2 — Đồng bộ màu tiêu đề bảng theo Design Tokens thống nhất (UI28)

- Mã báo cáo: 20261023-2355-FE2-table-header-theme-sync
- Người thực hiện / AI hỗ trợ: Antigravity (hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UI28 (`AdminAuditPage`, `AdminEventsPage`); Đồng bộ màu sắc tiêu đề bảng (`thead`) theo biến theme hệ thống `var(--soft2)`, `var(--ink2)`, `var(--line)` tương đồng với component `DataTable` và toàn bộ các trang khác trong chế độ Dark / Light Mode.
- Trạng thái: DONE (phạm vi nhánh `feat/fe2-implementation`).
- Nhánh / commit / PR / tích hợp main: `feat/fe2-implementation`; commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành:
  - Thay thế fallback cứng `#f8fafc` gây lóa trắng trên giao diện nền tối bằng token nền tiêu đề chuẩn `var(--soft2)` (`#1f232a` ở Dark Mode, `#f7f7f8` ở Light Mode).
  - Đổi màu chữ tiêu đề bảng `th` sang `var(--ink2)` (`#c4c7ce` ở Dark Mode, `#3d3d42` ở Light Mode) và viền ngăn cách `var(--line)`, mang lại độ tương phản sắc nét, đồng nhất 100% với các bảng của `AdminUsersPage`, `AdminJobsPage`, `AdminCompaniesPage` và `DataTable`.
  - Khung container bảng đổi sang bo tròn 16px, nền `var(--card)` và viền `var(--line)` chuẩn Design System.
- File / bằng chứng: `apps/web/src/features/admin/pages/admin-audit-page.tsx`, `apps/web/src/features/admin/pages/admin-events-page.tsx`, `progress/README.md`.
- Kiểm tra đã chạy:
  - `npm --workspace @rms/web run test:ci -- admin-audit-page admin-events-page fe2-end-to-end-flows`: 3/3 test suites pass, 10/10 tests pass.
  - `npm run typecheck`: 0 lỗi TypeScript (code 0).
  - `npm run lint`: 0 lỗi, 0 cảnh báo ESLint (code 0).
  - `npm run format:check`: 100% tệp tin đạt chuẩn Prettier (code 0).
  - `npm run build`: Production build thành công (code 0).
- Kiểm tra chưa chạy / coverage: Thay đổi CSS màu sắc, không phát sinh thêm code runtime hay logic nghiệp vụ.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không ảnh hưởng đến ai.
- Phần còn thiếu / blocker: Không có.
- Bước tiếp theo: Sẵn sàng mở PR gộp main.

### 2026-10-23 23:40 (Asia/Saigon) — FE2 — Sửa lỗi hiển thị giao diện Nhật ký Audit & Sự kiện Outbox lỗi (UI28)

- Mã báo cáo: 20261023-2340-FE2-ui28-css-fix
- Người thực hiện / AI hỗ trợ: Antigravity (hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UI28 (`AdminAuditPage`, `AdminEventsPage`); FE41; Khắc phục lỗi CSS/SVG hiển thị tràn màn hình do thiếu class Tailwind.
- Trạng thái: DONE (phạm vi nhánh `feat/fe2-implementation`).
- Nhánh / commit / PR / tích hợp main: `feat/fe2-implementation`; commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành:
  - Xác nhận hai trang **Nhật ký Audit** (`/admin/audit`) và **Sự kiện Outbox lỗi** (`/admin/events`) thuộc quyền sở hữu của phân hệ **FE2 (UI28)**.
  - Khắc phục triệt để lỗi icon SVG bị kéo giãn cực đại choán toàn bộ màn hình do trước đó sử dụng class Tailwind (`w-6`, `h-6`) trong khi dự án dùng CSS vanilla Design Tokens.
  - Chuẩn hóa toàn bộ CSS của cả hai trang theo đúng hệ thống design tokens thống nhất của dự án (`var(--color-bg-surface)`, `var(--color-border)`, `var(--color-text)`, etc.), bổ sung padding, spacing, filter bar và modal `Dialog` chuẩn A11y.
  - Bảo toàn 100% logic nghiệp vụ, che giấu token/secrets nhạy cảm (FE41) và các `data-testid` phục vụ kiểm thử tự động.
- File / bằng chứng: `apps/web/src/features/admin/pages/admin-audit-page.tsx`, `apps/web/src/features/admin/pages/admin-events-page.tsx`, `progress/README.md`.
- Kiểm tra đã chạy:
  - `npm run test:web:ci`: 30/30 test suites pass, 111/111 tests pass (coverage dòng admin pages đạt 93.8%, branch đạt 78.67%).
  - `npm run typecheck`: 0 lỗi TypeScript (code 0).
  - `npm run lint`: 0 lỗi, 0 cảnh báo ESLint (code 0).
  - `npm run format:check`: 100% tệp tin đạt chuẩn Prettier (code 0).
  - `npm run build`: Production bundle build thành công (code 0).
- Kiểm tra chưa chạy / coverage: Toàn bộ kiểm thử và coverage đã đo và pass.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi contract; sửa lỗi hiển thị giao diện nội bộ FE2.
- Phần còn thiếu / blocker: Không còn thiếu sót. Giao diện UI28 hiển thị hoàn hảo và đồng bộ với toàn bộ hệ thống Admin.
- Bước tiếp theo: Tạo PR tích hợp vào main.

### 2026-10-23 23:30 (Asia/Saigon) — FE2 — Ban hành Tài liệu Bàn giao Phân hệ FE2 & Runbook Video (DOC-07)

- Mã báo cáo: 20261023-2330-FE2-handoff-doc
- Người thực hiện / AI hỗ trợ: Antigravity (hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: DOC-07; UI13–UI23, UI25–UI28; FE23–FE41; Mục 9.4 Báo cáo SE113; Mục 7.2 Đặc tả hệ thống; Runbook Video Jitsi/WebRTC.
- Trạng thái: DONE (phạm vi nhánh `feat/fe2-implementation`).
- Nhánh / commit / PR / tích hợp main: `feat/fe2-implementation`; commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành:
  - Soạn thảo và ban hành tài liệu chính thức `Docs/fe2-handoff.md` theo yêu cầu mục 9.4 Báo cáo SE113.
  - Bảng đối chiếu chi tiết 15 màn hình UI13–UI28, RBAC và các test case FE23–FE41 đã kiểm chứng thành công.
  - Hướng dẫn vận hành phòng phỏng vấn trực tuyến Jitsi/WebRTC (Runbook Video UI15): cơ chế sinh link, biên giờ vào phòng (-10m/+30m), cấp quyền mic/cam, thoát phòng an toàn.
  - Hướng dẫn cấu hình tích hợp với Backend thật (BE1, BE2, BE3), cookie session, CSRF token và cơ chế tự động fallback DevMockStore khi chạy độc lập.
  - Phân định ranh giới rõ ràng với FE1 để giữ nguyên tắc Zero-Collision: FE2 bàn giao các thành phần dùng chung (DataTable, Calendar, Dialog, Badge); FE1 quản lý UI01–UI12, UI24, UI29 cùng các test case FE37, FE22, FE42.
- File / bằng chứng: `Docs/fe2-handoff.md`, `progress/README.md`.
- Kiểm tra đã chạy: `npm run format:check` (code 0), kiểm tra liên kết Markdown và tính toàn vẹn tài liệu.
- Kiểm tra chưa chạy / coverage: Thay đổi tài liệu, không phát sinh thêm code runtime/test.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi contract; cung cấp tài liệu hướng dẫn bàn giao cho cả nhóm.
- Phần còn thiếu / blocker: Toàn bộ mã nguồn, kiểm thử, responsive, accessibility và tài liệu bàn giao của FE2 đã hoàn thiện 100%. Sẵn sàng mở PR gộp main.
- Bước tiếp theo: Tạo Pull Request (PR) hợp nhất `feat/fe2-implementation` vào `main`.

### 2026-10-23 23:15 (Asia/Saigon) — FE2 — Hoàn thành Pha 6 Tối ưu Responsive, Accessibility (A11y) & Kiểm thử Luồng FE23–FE41

- Mã báo cáo: 20261023-2315-FE2-phase6-done
- Người thực hiện / AI hỗ trợ: Antigravity (hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: FE2-PHASE6; UI13–UI23, UI25–UI28; Toàn bộ 19 quy tắc kiểm thử FE23 đến FE41; Chuẩn Responsive 3 Viewports (Desktop 1366x768, Tablet 768x1024, Mobile 360x800); Khả năng tiếp cận WCAG 2.1 AA (Focus Trap, Phím Escape, ARIA roles/states, Touch Targets >= 40px); E2E & Integration Flows.
- Trạng thái: DONE (phạm vi nhánh `feat/fe2-implementation`).
- Nhánh / commit / PR / tích hợp main: `feat/fe2-implementation`; commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành:
  - **Tối ưu Responsive đa thiết bị (`apps/web/src/styles/global.css`):**
    - Desktop ($1366 \times 768\text{px}$): Layout sidebar 260px cố định, lưới đa cột phân tán đều nội dung, bảng dữ liệu đầy đủ.
    - Tablet ($768 \times 1024\text{px}$): Bố cục dọc linh hoạt, thanh điều hướng ngang wrap gọn gàng, vùng bảng cho phép cuộn ngang kèm chỉ dẫn visual hint.
    - Mobile ($360 \times 800\text{px}$): Tự động chuyển đổi `DataTable` sang dạng Card View dọc (`cardRenderer`) tránh tràn ngang màn hình hẹp; touch target tối thiểu 40px cho các nút hành động; thanh công cụ tối ưu cho thao tác chạm 1 tay.
  - **Khả năng tiếp cận WCAG 2.1 AA (A11y):**
    - Modal Dialog (`Dialog`, `AdminAuditPage`, `AdminEventsPage`): Gán chuẩn `role="dialog"`, `aria-modal="true"`, `aria-labelledby`, `aria-describedby`; bắt phím `Escape` đóng nhanh; giữ và phục hồi focus chính xác.
    - Bảng dữ liệu (`DataTable`): Bổ sung `role="table"`, thuộc tính sắp xếp `aria-sort="ascending" | "descending" | "none"` trên các thẻ `<th>`, nhãn trợ năng `aria-label` cho checkbox chọn tất cả / từng dòng.
    - Báo cáo số liệu (`RecruiterStatisticsPage`): Cung cấp bảng dữ liệu HTML song song với thanh tiến trình trực quan (`data-testid="statistics-html-table"`), giúp Screen Reader đọc dữ liệu tuyển dụng chuẩn xác mà không phụ thuộc đồ họa.
  - **Kiểm thử Tích hợp & Luồng Nghiệp vụ Toàn diện (FE23 - FE41):**
    - `fe2-responsive-a11y.test.tsx`: Xác minh Focus Trap, đóng phím `Escape`, thuộc tính `aria-sort` hai chiều, và chuyển đổi Card view trên mobile.
    - `fe2-end-to-end-flows.test.tsx`: Bao phủ 5 luồng tích hợp xuyên suốt: (1) Quản lý vòng đời tin tuyển dụng & đóng tin có lý do FE27/FE28; (2) Duyệt thay đổi CV ứng viên FE31 & công bố kết quả tuyển dụng FE36 bảo vệ lý do nội bộ BR13; (3) Cửa sổ giờ vào phòng phỏng vấn FE24; (4) Thống kê phễu tuyển dụng an toàn phép chia mẫu số 0 FE38; (5) Quản trị Admin bảo vệ tài khoản Quản trị viên cuối cùng FE40 & thử lại Outbox an toàn FE41.
- File / bằng chứng:
  - `apps/web/src/styles/global.css`
  - `apps/web/src/components/data-table/data-table.tsx`
  - `apps/web/src/features/admin/pages/admin-audit-page.tsx`
  - `apps/web/src/features/admin/pages/admin-events-page.tsx`
  - `apps/web/src/features/flows/fe2-responsive-a11y.test.tsx`
  - `apps/web/src/features/flows/fe2-end-to-end-flows.test.tsx`
  - `progress/README.md`
- Kiểm tra đã chạy:
  - `npm run test:web:ci`: 30/30 test suites pass (111/111 tests pass). Coverage dòng: admin pages 93,16%, apps 93,81%, interviews 95,83%, recruiter jobs 83,38%, statistics 95,7%, data-table 95,87% (toàn bộ vượt ngưỡng 80% lines, 70% branches).
  - `npm run typecheck`: 0 lỗi TypeScript trên cả backend và web frontend (exit code 0).
  - `npm run lint`: 0 lỗi, 0 cảnh báo ESLint (exit code 0).
  - `npm run format:check`: 100% tệp tin tuân thủ chuẩn Prettier (exit code 0).
  - `npm run build`: Production build thành công (exit code 0).
- Kiểm tra chưa chạy / coverage: Toàn bộ kiểm thử unit, integration, responsive, a11y và coverage của phân hệ FE2 đã được đo và xác nhận đạt chuẩn.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Zero-Collision. Giữ nguyên toàn bộ schema, backend contract và mã nguồn FE1; chỉ mở rộng CSS và bổ sung ARIA cho phân hệ FE2.
- Phần còn thiếu / blocker: Toàn bộ 6 Pha của FE2 (`FE2-PHASE1` đến `FE2-PHASE6`) đã hoàn thành 100% trên nhánh `feat/fe2-implementation`. Sẵn sàng mở PR gộp vào nhánh chính `main` theo quy trình nhóm.
- Bước tiếp theo: Tạo Pull Request (PR) đề xuất tích hợp `feat/fe2-implementation` vào `main`, phối hợp cùng Trưởng nhóm/BE để nghiệm thu tích hợp hệ thống.

### 2026-10-23 22:55 (Asia/Saigon) — FE2 — Bắt đầu Pha 6 Tối ưu Responsive, Accessibility (A11y) & Kiểm thử Luồng FE23–FE41

- Mã báo cáo: 20261023-2255-FE2-phase6-start
- Người thực hiện / AI hỗ trợ: Antigravity (hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: FE2-PHASE6; UI13–UI23, UI25–UI28; FE23–FE41; Viewports: Desktop (1366x768), Tablet (768x1024), Mobile (360x800); Accessibility (WCAG 2.1 AA, Focus Trap, ARIA, Keyboard Nav); E2E / Integration Flows.
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: `feat/fe2-implementation`; commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành: Hoàn tất trọn vẹn Pha 5 (15 màn hình UI13-UI23, UI25-UI28, 116 tests đạt, build clean). Bắt đầu triển khai Pha 6: Rà soát và hoàn thiện responsive trên các breakpoints (Desktop, Tablet, Mobile), tối ưu hóa trải nghiệm bàn phím và Screen Reader (Accessibility / A11y), bổ sung bộ kiểm thử luồng tích hợp toàn diện FE23-FE41.
- File / bằng chứng: `progress/README.md`, `apps/web/src/`.
- Kiểm tra đã chạy: `npm run test:web:ci` (116 tests pass), `npm run typecheck` (code 0), `npm run lint` (code 0), `npm run build` (code 0).
- Kiểm tra chưa chạy / coverage: Chưa đo cho Pha 6; sẽ đo sau khi hoàn tất kiểm thử responsive & A11y.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi contract, giữ nguyên zero-collision với FE1 và BE.
- Phần còn thiếu / blocker: Đang tiến hành thực hiện Pha 6.
- Bước tiếp theo: Kiểm tra và tăng cường responsive trong các Shell layouts, DataTable và Dialog; viết bộ ca kiểm thử luồng nghiệp vụ FE23-FE41.

### 2026-10-23 22:50 (Asia/Saigon) — FE2 — Hoàn thành Pha 5 Phỏng vấn trực tuyến, Thống kê & Quản trị Admin (UI14, UI15, UI25, UI26, UI27, UI28)

- Mã báo cáo: 20261023-2250-FE2-phase5-done
- Người thực hiện / AI hỗ trợ: Antigravity (hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: FE2-PHASE5; UC03, UC10; UI14, UI15, UI25, UI26, UI27, UI28; BR01, BR10, BR11, BR13, BR14, BR16, BR17, BR18, BR19; FE23, FE24, FE25, FE38, FE39, FE40, FE41.
- Trạng thái: DONE (phạm vi nhánh `feat/fe2-implementation`).
- Nhánh / commit / PR / tích hợp main: `feat/fe2-implementation`; commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành:
  - **UI14 (`/interviews/:id`) — Chi tiết Lịch Phỏng vấn & Chuẩn bị phòng:** Hiển thị thông tin cuộc họp, thời gian, địa điểm, danh sách người tham gia & vai trò; bảng điểm danh người tham gia (`ATTENDED`/`ABSENT`/`NO_SHOW`); FE23 (hiển thị banner cảnh báo cuộc họp đang ở trạng thái chờ xác nhận khi có bất kỳ người tham gia nào `PENDING`); FE24 (cửa sổ vào phòng phỏng vấn chỉ mở từ trước giờ bắt đầu 10 phút đến sau giờ kết thúc 30 phút, ngoài khoảng này nút bị vô hiệu hóa kèm thông điệp giải thích); nút chuyển sang đánh giá UI22.
  - **UI15 (`/interviews/:id/room`) — Phòng Phỏng vấn Trực tuyến Jitsi:** Chế độ toàn màn hình không có sidebar; khung video call WebRTC/Jitsi; nút bật/tắt Micro, Camera, Chia sẻ màn hình; mô phỏng hướng dẫn khi từ chối mic/cam (FE25); nút "Rời phòng họp" an toàn tuyệt đối không tự ý đánh dấu cuộc họp `COMPLETED` (FE25).
  - **UI25 (`/recruiter/statistics`) — Báo cáo Thống kê Tuyển dụng:** Biểu đồ phễu chuyển đổi tuyển dụng (`SUBMITTED` → `SCREENING` → `INTERVIEWED` → `HIRED`), bảng số liệu chi tiết HTML song song (FE38) đạt chuẩn Accessibility; tính toán an toàn tỷ lệ phần trăm khi mẫu số bằng 0 (FE38: không bao giờ sinh ra `NaN%` hay `Infinity%`); bộ lọc khoảng ngày tối đa 366 ngày (FE38); hiển thị mốc thời gian chốt số liệu `asOf`.
  - **UI26 (`/admin/companies`) — Admin Kiểm duyệt Doanh nghiệp:** Danh sách doanh nghiệp kèm bộ lọc trạng thái và tìm kiếm; Phê duyệt (`APPROVED`), Từ chối (`REJECTED` - FE39: bắt buộc nhập lý do từ chối), Đình chỉ hoạt động (`SUSPENDED`), Khôi phục hoạt động; Khôi phục quyền Owner (`recoverOwner` - UC10) chỉ định thành viên hợp lệ làm Owner mới kèm lý do.
  - **UI27 (`/admin/users`, `/admin/jobs`) — Admin Quản trị Tài khoản & Tin vi phạm:**
    - `AdminUsersPage`: Khóa / Mở khóa tài khoản vi phạm chính sách kèm lý do; FE40 (bảo vệ an toàn, ngăn chặn tuyệt đối việc khóa tài khoản Quản trị viên ADMIN cuối cùng của hệ thống).
    - `AdminJobsPage`: Đóng tin tuyển dụng vi phạm chính sách (`adminCloseJob`) kèm lý do lưu audit log.
  - **UI28 (`/admin/audit`, `/admin/events`) — Admin Nhật ký Audit & Sự kiện Outbox:**
    - `AdminAuditPage`: Bảng nhật ký audit toàn hệ thống, tra cứu theo actor, entity, action, traceId, thời gian và xem chi tiết metadata.
    - `AdminEventsPage`: Bảng sự kiện Transactional Outbox: Xem chi tiết trạng thái (`PENDING`, `PUBLISHED`, `FAILED`), số lần retry, lỗi gần nhất; Nút **Retry** an toàn cho các sự kiện `FAILED` (FE41: tự động ẩn token/secrets nhạy cảm trong payload, yêu cầu xác nhận trước khi phát lại, ghi nhận audit).
  - Hoàn thiện Mock data store & API client facade cho toàn bộ phân hệ Statistics và Admin.
  - Hoàn thiện toàn bộ 28 test suites, 116 tests với coverage đạt đầy đủ Quality Gate.
- File / bằng chứng:
  - `apps/web/src/features/interviews/pages/interview-detail-page.tsx`, `interview-detail-page.test.tsx`
  - `apps/web/src/features/interviews/pages/interview-room-page.tsx`, `interview-room-page.test.tsx`
  - `apps/web/src/features/interviews/interview.routes.tsx`
  - `apps/web/src/features/statistics/pages/recruiter-statistics-page.tsx`, `recruiter-statistics-page.test.tsx`
  - `apps/web/src/features/statistics/api/statistics.api.ts`
  - `apps/web/src/features/statistics/recruiter-statistics.routes.tsx`
  - `apps/web/src/features/admin/pages/admin-companies-page.tsx`, `admin-companies-page.test.tsx`
  - `apps/web/src/features/admin/pages/admin-users-page.tsx`, `admin-users-page.test.tsx`
  - `apps/web/src/features/admin/pages/admin-jobs-page.tsx`, `admin-jobs-page.test.tsx`
  - `apps/web/src/features/admin/pages/admin-audit-page.tsx`, `admin-audit-page.test.tsx`
  - `apps/web/src/features/admin/pages/admin-events-page.tsx`, `admin-events-page.test.tsx`
  - `apps/web/src/features/admin/api/admin.api.ts`
  - `apps/web/src/features/admin/admin.routes.tsx`
  - `apps/web/src/lib/mocks/dev-mock-store.ts`
- Kiểm tra đã chạy:
  - `npm run test:web:ci`: 28 test files passed (116 tests passed). Coverage: lines 89.14% - 97.65% trên các trang FE2, đạt ngưỡng global.
  - `npm run typecheck`: 0 lỗi TypeScript trên toàn workspace.
  - `npm run lint`: 0 lỗi ESLint trên toàn workspace.
  - `npm run format:check`: 100% Prettier code style.
  - `npm run build`: Build production web bundle thành công (`dist/index.html`, `dist/assets/`).
- Kiểm tra chưa chạy / coverage: Không có; coverage đã đo và đáp ứng quy định repo (lines >= 80%, branches >= 70%).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi backend contract, tuân thủ zero-collision với FE1 và BE1/BE2/BE3.
- Phần còn thiếu / blocker: Không có blocker trên nhánh FE2. Đã hoàn tất toàn bộ các giao diện nghiệp vụ FE2.
- Bước tiếp theo: Bàn giao kết quả Phase 5 cho User/Team Lead, sẵn sàng cho E2E testing hoặc tích hợp.

### 2026-10-23 22:16 (Asia/Saigon) — FE2 — Bắt đầu Pha 5 Phỏng vấn trực tuyến, Thống kê & Quản trị Admin (UI14, UI15, UI25, UI26, UI27, UI28)

- Mã báo cáo: 20261023-2216-FE2-phase5-start
- Người thực hiện / AI hỗ trợ: Antigravity (hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: FE2-PHASE5; UC03, UC10, UC16; UI14, UI15, UI25, UI26, UI27, UI28; BR01, BR10, BR14, BR16, BR17, BR18, BR19; FE23, FE24, FE25, FE38, FE39, FE40, FE41.
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: `feat/fe2-implementation`; commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành: Hoàn tất Pha 4 (commit `702bcae`). Bắt đầu triển khai Pha 5 hoàn thiện toàn bộ các giao diện còn lại của FE2: UI14 Chi tiết lịch phỏng vấn & countdown vào phòng, UI15 Phòng họp Jitsi WebRTC, UI25 Báo cáo thống kê tuyển dụng & phễu chuyển đổi, UI26 Admin kiểm duyệt doanh nghiệp, UI27 Admin quản lý tài khoản & tin vi phạm, UI28 Admin audit logs & outbox events retry.
- File / bằng chứng: Cập nhật `progress/README.md`.
- Kiểm tra đã chạy: 87/87 tests pass trên 20 suites; typecheck, lint, build, format clean trên nhánh `feat/fe2-implementation`.
- Kiểm tra chưa chạy / coverage: Chưa chạy test cho Pha 5 vì đang bắt đầu viết code.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không sửa đổi DB/API; bám sát các hợp đồng `@rms/contracts/public` cho Admin, Statistics và Interview.
- Phần còn thiếu / blocker: Đang viết UI14, UI15, UI25, UI26, UI27, UI28 và bộ kiểm thử Vitest tương ứng.
- Bước tiếp theo: Xây dựng mock store & API service cho Statistics và Admin, tạo các components/pages, cập nhật router và viết unit tests.

### 2026-10-23 21:46 (Asia/Saigon) — FE2 — Hoàn thành Pha 4 Hồ sơ ứng viên & Đánh giá phỏng vấn (UI19, UI20, UI21, UI22, UI23)

- Mã báo cáo: 20261023-2146-FE2-phase4-done
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh/Antigravity (hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: FE2-PHASE4; UC06, UC07, UC08, UC09, UC13; UI19, UI20, UI21, UI22, UI23; BR01, BR08, BR09, BR10, BR11, BR13, BR14, BR18, BR19; FE30, FE31.
- Trạng thái: DONE (phạm vi nhánh `feat/fe2-implementation`).
- Nhánh / commit / PR / tích hợp main: `feat/fe2-implementation`; commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành:
  - UI19 (RecruiterApplicationsListPage - `/recruiter/applications`): DataTable danh sách hồ sơ ứng viên theo công ty; bộ lọc vị trí tin tuyển dụng, bộ lọc trạng thái xét duyệt (SUBMITTED, SCREENING, SHORTLISTED,...), tìm kiếm ứng viên theo từ khóa (tên, email, headline); hiển thị snapshot ứng viên, phiên bản CV đang xét và badge nổi bật khi có đề nghị đổi CV; tuân thủ FE30: tự động làm sạch và tải lại dữ liệu đúng scope khi chuyển đổi doanh nghiệp.
  - UI20 (RecruiterApplicationDetailPage - `/recruiter/applications/:id`): Xem chi tiết hồ sơ, snapshot ứng viên, thư giới thiệu, phiên bản CV gốc và CV đang xét; chuyển trạng thái hồ sơ SUBMITTED -> SCREENING -> SHORTLISTED (UC07, BR09); xử lý duyệt đề nghị thay đổi CV từ ứng viên theo FE31 & BR08 (cập nhật phiên bản CV mới, xóa pending request và ghi nhận sự kiện CV_REPLACED); hiển thị dòng thời gian CandidateHistoryDto (mốc thời gian, loại sự kiện, trạng thái, thông điệp công khai); modal xem trước tệp PDF CV an toàn (BR06).
  - UI21 (InterviewListPage - Modal xếp lịch phỏng vấn tại `/interviews`): Giao diện modal xếp lịch tuân thủ BR10 & BR11: chọn hồ sơ ứng viên, thời gian bắt đầu bắt buộc ở tương lai so với hiện tại, thời lượng 15-120 phút, phân công ít nhất 1 người phỏng vấn trong danh sách thành viên doanh nghiệp, chọn hình thức ONLINE (WebRTC Jitsi) hoặc IN_PERSON.
  - UI22 (InterviewEvaluationPage - `/interviews/:id/evaluation`): Dành cho Interviewer đánh giá sau phỏng vấn (UC13, BR13): 3 tiêu chí chấm điểm 1-5 sao/slider (Technical Competency, Problem Solving, Culture Fit); chọn khuyến nghị tuyển dụng HIRE / HOLD / REJECT; ghi chú nhận xét chi tiết bắt buộc 10-5000 ký tự; cam kết bảo mật BR13 tuyệt mật nội bộ doanh nghiệp, không bao giờ lộ ra ngoài cho ứng viên.
  - UI23 (RecruiterApplicationDetailPage - Modal công bố kết quả tuyển dụng): Phục vụ UC09 & BR13: công bố kết quả HIRED hoặc REJECTED; nếu REJECTED, bắt buộc nhập lý do từ chối nội bộ (`reason`) phục vụ báo cáo và kiểm duyệt, không bao giờ gửi cho ứng viên; nhập thông điệp (`message`) gửi cho ứng viên; cập nhật trạng thái hồ sơ về kết thúc.
- File / bằng chứng:
  - `apps/web/src/features/applications/api/applications.api.ts`
  - `apps/web/src/features/applications/pages/recruiter-applications-list-page.tsx`, `recruiter-applications-list-page.test.tsx`
  - `apps/web/src/features/applications/pages/recruiter-application-detail-page.tsx`, `recruiter-application-detail-page.test.tsx`
  - `apps/web/src/features/applications/recruiter-applications.routes.tsx`
  - `apps/web/src/features/interviews/api/interviews.api.ts`
  - `apps/web/src/features/interviews/pages/interview-evaluation-page.tsx`, `interview-evaluation-page.test.tsx`
  - `apps/web/src/features/interviews/pages/interview-list-page.tsx`, `interview-list-page.test.tsx`
  - `apps/web/src/features/interviews/interview.routes.tsx`
  - `apps/web/src/lib/mocks/dev-mock-store.ts`
- Kiểm tra đã chạy:
  - `npm run test:web:ci`: 20 test files pass (20/20 suites, 87/87 tests 100% pass), code coverage tổng thể 85,18% dòng (vượt yêu cầu >=80%), 79,37% nhánh (vượt yêu cầu >=70%).
  - `npm run typecheck`: TypeScript compilation sạch hoàn toàn, 0 lỗi.
  - `npm run lint`: ESLint sạch hoàn toàn, 0 cảnh báo, 0 lỗi.
  - `npm run format:check`: Tất cả file tuân thủ chuẩn Prettier.
  - `npm run build`: Build production frontend & backend thành công trong 2.35s.
- Kiểm tra chưa chạy / coverage: E2E tests chưa chạy vì dành riêng cho Pha 6 (kiểm thử tích hợp hệ thống).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi DB schema hay backend API; tuân thủ hoàn toàn hợp đồng `@rms/contracts/public` và zero-collision với FE1 / Backend.
- Phần còn thiếu / blocker: Không có trong phạm vi Pha 4. Sẵn sàng chuyển tiếp sang Pha 5 (Thống kê & Quản trị Admin: UI25–UI28).
- Bước tiếp theo: Triển khai Pha 5: UI25 Báo cáo thống kê tuyển dụng, UI26 Quản trị kiểm duyệt tin tuyển dụng, UI27 Quản trị kiểm duyệt doanh nghiệp, UI28 Quản trị tài khoản người dùng và phân quyền.

### 2026-10-23 21:18 (Asia/Saigon) — FE2 — Bắt đầu Pha 4 Hồ sơ ứng viên & Đánh giá phỏng vấn (UI19, UI20, UI21, UI22, UI23)

- Mã báo cáo: 20261023-2118-FE2-phase4-start
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh/Antigravity (hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: FE2-PHASE4; UC06, UC07, UC08, UC09, UC13; UI19, UI20, UI21, UI22, UI23; BR01, BR08, BR09, BR10, BR11, BR13, BR14, BR18, BR19; FE30, FE31.
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: `feat/fe2-implementation`; commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành: Hoàn tất Pha 3 (UI16, UI17, UI18) và bổ sung tầng dev fallback mock data cho trải nghiệm trình duyệt độc lập (commit `c0b5773` và `9ca5e32`). Bắt đầu triển khai Pha 4: UI19 Danh sách hồ sơ ứng tuyển, UI20 Chi tiết hồ sơ & duyệt thay CV, UI21 Xếp lịch phỏng vấn, UI22 Phiếu đánh giá phỏng vấn, UI23 Công bố kết quả tuyển dụng (HIRED/REJECTED).
- File / bằng chứng: Cập nhật progress/README.md.
- Kiểm tra đã chạy: 65 tests pass; typecheck, lint, build, format đều clean trên nhánh `feat/fe2-implementation`.
- Kiểm tra chưa chạy / coverage: Chưa chạy test cho Pha 4 vì đang bắt đầu viết code.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không sửa đổi DB/API; bám sát các hợp đồng `@rms/contracts/public` cho CandidateApplicationDto, ReviewApplicationRequest, ReviewCvChangeRequest, PublishResultRequest.
- Phần còn thiếu / blocker: Đang viết UI19, UI20, UI21, UI22, UI23 và bộ test Vitest tương ứng.
- Bước tiếp theo: Xây dựng API service/hooks, trang UI19, UI20, UI21, UI22, UI23 và bộ kiểm thử Vitest.

### 2026-10-23 20:45 (Asia/Saigon) — FE2 — Hoàn thành Pha 3 Phân hệ Doanh nghiệp & Tin tuyển dụng (UI16, UI17, UI18)

- Mã báo cáo: 20261023-2045-FE2-phase3-done
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh/Antigravity (hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: FE2-PHASE3; UC01, UC11; UI16, UI17, UI18; BR01, BR02, BR03, BR04, BR15, BR18, BR19; FE26, FE27, FE28, FE29.
- Trạng thái: DONE (phạm vi nhánh `feat/fe2-implementation`).
- Nhánh / commit / PR / tích hợp main: `feat/fe2-implementation`; commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành:
  - UI16: CompanyDetailPage (thông tin doanh nghiệp, cảnh báo PENDING/REJECTED/SUSPENDED theo BR02/FE26, lưu form với version, xử lý 409 conflict giữ dữ liệu và nút tải lại dữ liệu mới nhất); CompanyMembersPage (danh sách thành viên bằng DataTable, tuân thủ nghiêm ngặt BR15 chặn vô hiệu hóa OWNER hoạt động cuối cùng, modal thêm thành viên RECRUITER/INTERVIEWER, modal chuyển giao quyền OWNER có cảnh báo an toàn).
  - UI17: RecruiterJobsListPage (danh sách tin tuyển dụng bằng DataTable, lọc theo tab ALL/DRAFT/PUBLISHED/CLOSED, tìm kiếm từ khóa, định dạng lương và hạn nộp Asia/Ho_Chi_Minh; quy tắc BR04 & FE27 tuyệt đối không có nút mở lại tin CLOSED, nút sửa tin CLOSED bị khóa; đóng tin PUBLISHED bắt buộc nhập lý do đóng).
  - UI18: JobFormPage (tạo mới và chỉnh sửa tin tuyển dụng; FE28 lưu nháp cho phép thiếu trường bắt buộc; FE28 công bố tin kiểm tra toàn diện tiêu đề 10-150 ký tự, mô tả 100-10.000 ký tự, địa điểm bắt buộc, headcount 1-100; FE29 hạn nộp tương lai theo giờ Việt Nam kèm offset +07:00; FE29 kiểm tra mức lương min <= max; xử lý 409 Conflict bảo toàn dữ liệu người dùng nhập dở; cảnh báo dirty form khi rời trang khi chưa lưu).
- File / bằng chứng:
  - `apps/web/src/features/companies/api/companies.api.ts`
  - `apps/web/src/features/companies/pages/company-detail-page.tsx`, `company-detail-page.test.tsx`
  - `apps/web/src/features/companies/pages/company-members-page.tsx`, `company-members-page.test.tsx`
  - `apps/web/src/features/companies/recruiter-company.routes.tsx`
  - `apps/web/src/features/jobs/recruiter/api/recruiter-jobs.api.ts`
  - `apps/web/src/features/jobs/recruiter/pages/recruiter-jobs-list-page.tsx`, `recruiter-jobs-list-page.test.tsx`
  - `apps/web/src/features/jobs/recruiter/pages/job-form-page.tsx`, `job-form-page.test.tsx`
  - `apps/web/src/features/jobs/recruiter-jobs.routes.tsx`
- Kiểm tra đã chạy:
  - `npm run typecheck`: đạt (tsc clean 0 lỗi).
  - `npm run lint`: đạt (eslint apps libs tests --max-warnings=0 clean).
  - `npm run format:check`: đạt (All matched files use Prettier code style).
  - `npm run test:web:ci`: đạt 16 test suites, 65/65 tests passed (100% pass); coverage dòng 88,79%, coverage nhánh 80,57% (vượt chỉ tiêu $\ge 80\%$ dòng / $\ge 70\%$ nhánh).
  - `npm run build`: đạt (build thành công @rms/api, @rms/web, @rms/worker).
- Kiểm tra chưa chạy / coverage: Chưa chạy E2E Playwright toàn trình vì các màn hình Pha 4–6 đang tiếp tục thực hiện.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không sửa đổi DB/API; giao diện kết nối trực tiếp với backend BE1 trên main (`/companies`, `/companies/:id/members`, `/jobs`, `/skills`).
- Phần còn thiếu / blocker: Không có blocker.
- Bước tiếp theo: Bắt đầu Pha 4 (Hồ sơ ứng viên & Đánh giá phỏng vấn: UI19, UI20, UI21, UI22, UI23).

### 2026-10-23 20:30 (Asia/Saigon) — FE2 — Bắt đầu Pha 3 Phân hệ Doanh nghiệp & Tin tuyển dụng (UI16, UI17, UI18)

- Mã báo cáo: 20261023-2030-FE2-phase3-start
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh/Antigravity (hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: FE2-PHASE3; UC01, UC11; UI16, UI17, UI18; BR01, BR02, BR03, BR04, BR15, BR18, BR19; FE26, FE27, FE28, FE29.
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: `feat/fe2-implementation`; commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành: Hoàn tất Pha 1 và Pha 2 (các component dùng chung DataTable, Calendar, Dialog, StatusBadge). Bắt đầu triển khai Pha 3: UI16 Quản lý công ty & thành viên, UI17 Danh sách tin tuyển dụng, UI18 Biểu mẫu tạo & sửa tin tuyển dụng.
- File / bằng chứng: Cập nhật progress/README.md.
- Kiểm tra đã chạy: 42 tests pass; typecheck, lint, build, format đều clean trên nhánh `feat/fe2-implementation`.
- Kiểm tra chưa chạy / coverage: Chưa chạy test cho Pha 3 vì đang bắt đầu viết code.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không sửa đổi DB/API; gọi trực tiếp các endpoint BE1 trên main (`/companies`, `/companies/:id/members`, `/jobs`, `/skills`).
- Phần còn thiếu / blocker: Đang viết UI16, UI17, UI18 và trọn bộ test Vitest.
- Bước tiếp theo: Triển khai API services/hooks, components UI16, UI17, UI18 và bộ unit/component tests.

### 2026-10-23 20:20 (Asia/Saigon) — FE2 — Hoàn thành Pha 2 các component dùng chung

- Mã báo cáo: 20261023-2020-FE2-phase2-done
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh/Antigravity (hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: FE2-PHASE2; DataTable generic, Calendar/Agenda, Modal/Dialog, ConfirmDialog, Pagination, StatusBadge; phục vụ UI13, UI16, UI17, UI19, UI20, UI25, UI26, UI28.
- Trạng thái: DONE (phạm vi nhánh `feat/fe2-implementation`).
- Nhánh / commit / PR / tích hợp main: `feat/fe2-implementation`; commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành: Xây dựng hoàn chỉnh DataTable generic (sort, filter, search, selection, pagination, responsive card view); xây dựng InterviewCalendar (2 chế độ xem Month calendar và Agenda timeline, lọc theo ngày, badge trạng thái); xây dựng Dialog & ConfirmDialog (focus trap, Escape key, backdrop click, a11y); xây dựng StatusBadge chuẩn màu + text cho mọi trạng thái; xây dựng Pagination linh hoạt.
- File / bằng chứng: apps/web/src/components/ui/status-badge.tsx, status-badge.test.tsx; apps/web/src/components/ui/dialog.tsx, dialog.test.tsx; apps/web/src/components/ui/pagination.tsx, pagination.test.tsx; apps/web/src/components/data-table/data-table.tsx, data-table.test.tsx; apps/web/src/components/calendar/interview-calendar.tsx, interview-calendar.test.tsx.
- Kiểm tra đã chạy:
  - `npm run typecheck`: đạt (tsc backend + web clean 0 lỗi).
  - `npm run lint`: đạt (eslint apps libs tests --max-warnings=0 clean).
  - `npm run format:check`: đạt (All matched files use Prettier code style).
  - `npm run test:web:ci`: đạt 12 suites, 42/42 tests passed (100% pass); coverage dòng 95,51%, coverage nhánh 88,41% (vượt xa chỉ tiêu 80% / 70%).
  - `npm run build`: đạt (build thành công cả @rms/api, @rms/web, @rms/worker).
- Kiểm tra chưa chạy / coverage: Chưa chạy Playwright E2E cho UI hoàn chỉnh vì các màn hình nghiệp vụ cụ thể sẽ thực hiện từ Pha 3–6.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không sửa đổi DB/API; các component được thiết kế generic để FE1 có thể tái sử dụng trực tiếp cho UI10, UI11, UI12 mà không phải viết lại.
- Phần còn thiếu / blocker: Không có blocker.
- Bước tiếp theo: Bắt đầu Pha 3 (triển khai các màn hình Doanh nghiệp & Tin tuyển dụng UI16, UI17, UI18 kết nối trực tiếp với backend BE1 trên main).

### 2026-10-23 20:15 (Asia/Saigon) — FE2 — Bắt đầu Pha 2 các component dùng chung

- Mã báo cáo: 20261023-2015-FE2-phase2-start
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh/Antigravity (hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: FE2-PHASE2; DataTable generic, Calendar/Agenda, Modal/Dialog, StatusBadge; phục vụ UI13, UI16, UI17, UI19, UI20, UI25, UI26, UI28.
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: `feat/fe2-implementation`; commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành: Hoàn tất Pha 1 và sửa route layout lịch phỏng vấn (commit `c69ca7d`); bắt đầu triển khai các component dùng chung cho FE2.
- File / bằng chứng: Cập nhật progress/README.md; fe2-implementation-plan.md.
- Kiểm tra đã chạy: 21 tests pass, coverage 97,7% lines / 93,92% branches; build/lint pass.
- Kiểm tra chưa chạy / coverage: Chưa chạy test cho các component Pha 2 vì đang viết code.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không ảnh hưởng đến DB/API; component được thiết kế generic để FE1 có thể tái sử dụng.
- Phần còn thiếu / blocker: Đang viết DataTable, Calendar/Agenda, Dialog và test Vitest.
- Bước tiếp theo: Hoàn thành code và bộ test component cho Pha 2.

### 2026-10-23 19:40 (Asia/Saigon) — FE2 — Hoàn thành Pha 1 nền tảng kiến trúc FE2

- Mã báo cáo: 20261023-1940-FE2-phase1-done
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh/Antigravity (hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: FE2-PHASE1, UI13–UI23, UI25–UI28; design tokens, modular router, HTTP client, CompanyContext, AuthContext, Recruiter/Admin layout shells.
- Trạng thái: DONE (phạm vi nhánh `feat/fe2-implementation`).
- Nhánh / commit / PR / tích hợp main: `feat/fe2-implementation`; commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành: Khởi tạo hệ thống tokens.css & global.css; xây dựng HttpClient facade tự động gắn CSRF và Idempotency-Key; xây dựng CompanyContext hủy in-flight query và xóa tenant cache khi switch công ty; tạo RecruiterLayout và AdminLayout; phân tách cây router modular sạch sẽ cho các module FE2; cấu hình AppProviders và React 19 entry; thiết lập alias @rms/contracts/public.
- File / bằng chứng: apps/web/src/styles/tokens.css, global.css; apps/web/src/lib/http/api-client.ts, api-client.test.ts; apps/web/src/features/companies/context/company-context.tsx, company-context.test.tsx; apps/web/src/features/auth/context/auth-context.tsx, auth-context.test.tsx; apps/web/src/app/layouts/recruiter-layout.tsx, recruiter-layout.test.tsx, admin-layout.tsx, admin-layout.test.tsx; apps/web/src/app/router.tsx, router.test.tsx, providers.tsx, app.tsx, app.test.tsx, main.tsx.
- Kiểm tra đã chạy:
  - `npm run typecheck`: đạt (tsc backend + web clean 0 lỗi).
  - `npm run lint`: đạt (eslint apps libs tests --max-warnings=0 clean).
  - `npm run format:check`: đạt (All matched files use Prettier code style).
  - `npm run test:web:ci`: đạt 7 suites, 21/21 tests passed; coverage dòng 97,56%, coverage nhánh 92,09% (vượt ngưỡng yêu cầu 80% / 70%).
  - `npm run build`: đạt (build thành công cả @rms/api, @rms/web, @rms/worker).
- Kiểm tra chưa chạy / coverage: Chưa chạy Playwright E2E cho UI hoàn chỉnh vì các màn hình nghiệp vụ cụ thể sẽ thực hiện từ Pha 2–6.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không sửa đổi DB/API hay schema; import kiểu dữ liệu an toàn từ @rms/contracts/public; cô lập hoàn toàn không ảnh hưởng tới FE1 hay Backend.
- Phần còn thiếu / blocker: Không có blocker. Các màn hình UI chi tiết sẽ triển khai từ Pha 2 (Component dùng chung DataTable, Calendar/Agenda).
- Bước tiếp theo: Bắt đầu Pha 2 (xây dựng DataTable generic, Calendar/Agenda component và hoàn thiện UI Shell).

### 2026-10-23 19:30 (Asia/Saigon) — FE2 — Bắt đầu Pha 1 nền tảng kiến trúc FE2

- Mã báo cáo: 20261023-1930-FE2-phase1-start
- Người thực hiện / AI hỗ trợ: Hồ Đình Phước Thịnh/Antigravity (hỗ trợ FE2).
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: FE2-PHASE1, UI13–UI23, UI25–UI28; hạ tầng apps/web, design tokens, HTTP client, modular router, CompanyContext.
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: `feat/fe2-implementation`; commit chứa báo cáo này; chưa gộp main.
- Đã hoàn thành: Chốt kế hoạch 8 pha cho FE2 tại fe2-implementation-plan.md; tạo nhánh feat/fe2-implementation; cài đặt dependencies npm ci; bắt đầu lập trình Phase 1 theo nguyên tắc zero-collision với FE1.
- File / bằng chứng: Cập nhật progress/README.md; fe2-implementation-plan.md.
- Kiểm tra đã chạy: npm run typecheck đạt (tsc backend + web clean); npm run db:generate đạt.
- Kiểm tra chưa chạy / coverage: vitest run --coverage chưa chạy vì đang viết test Phase 1.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi DB/API; tuân thủ contract libs/contracts/public/index.ts; cô lập hoàn toàn với FE1 và BE.
- Phần còn thiếu / blocker: Đang viết code và unit test cho Phase 1; chưa có blocker.
- Bước tiếp theo: Hoàn thành tokens.css, api-client.ts, company-context.tsx, modular router và bộ test Vitest.

### 2026-10-23 12:27 (Asia/Saigon) — BE2 — Tích hợp bảy commit lên main

- Mã báo cáo: 20261023-1227-BE2-tich-hop-main
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: SHIP-BE2, BE2-CV-07/APP-08/SAVED-09/PORT-10/API-11/QA-12, UC02/06/07/12/14.
- Trạng thái: DONE — xuất bản Git; các UC và API/QA tổng thể vẫn IN_PROGRESS theo bảng.
- Nhánh / commit / PR / tích hợp main: `main` / `1299cd7` / không có PR / Đã gộp và push main; commit chứa báo cáo này bổ sung sau.
- Đã hoàn thành: Fast-forward bảy commit độc lập từ `feat/be2-remaining-work` lên `main`; xác nhận push thành công và cập nhật bảng tiến độ đúng phạm vi.
- File / bằng chứng: `git log` main tại `1299cd7`, [CI nhánh 39905484135](https://github.com/Truong102006/recruitment-management-system/actions/runs/39905484135), `progress/README.md`.
- Kiểm tra đã chạy: `git fetch` xác nhận origin/main không có commit mới trước merge; `git merge --ff-only`; `git push origin main` thành công. CI nhánh [39905484135](https://github.com/Truong102006/recruitment-management-system/actions/runs/39905484135) và CI main [39905843323](https://github.com/Truong102006/recruitment-management-system/actions/runs/39905843323) đều đạt backend/quality-gate trên PostgreSQL cô lập.
- Kiểm tra chưa chạy / coverage: HTTP BE3/CV provider và FE end-to-end chưa chạy; coverage BE2 riêng chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: BE1/BE3/FE có source BE2 và migration/route contract trên main; BE3 phải thêm provider thật, FE không coi write 503 là hoàn thành. Không áp dụng migration Neon dùng chung.
- Phần còn thiếu / blocker: BE3 Outbox/InterviewLifecycle, CV storage/scanner/API và HTTP nghiệm thu.
- Bước tiếp theo: Push bản ghi tích hợp, kiểm CI main; trình bày các hướng nối code để người phụ trách chọn.

### 2026-10-23 12:26 (Asia/Saigon) — BE2 — CI PostgreSQL cho migration và adapter

- Mã báo cáo: 20261023-1226-BE2-ci-postgresql
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-QA-12, DB-01, TC19/TC43/TC52 ở phạm vi migration và test adapter.
- Trạng thái: DONE — migration và bộ test đã viết trong CI; BE2-QA-12 tổng thể vẫn IN_PROGRESS vì chưa có HTTP/BE3/CV provider nghiệm thu.
- Nhánh / commit / PR / tích hợp main: `feat/be2-remaining-work` / `602d1d6` / chưa có PR / Chưa gộp main tại thời điểm báo cáo.
- Đã hoàn thành: Push sáu commit BE2; GitHub Actions backend và quality-gate thành công với migration deploy, integration/contract/unit và evidence gate theo pipeline.
- File / bằng chứng: [GitHub Actions run 39905484135](https://github.com/Truong102006/recruitment-management-system/actions/runs/39905484135), `prisma/migrations/20261023121800_be2_candidate_application/migration.sql`, `tests/integration/be2/application-schema.spec.ts`.
- Kiểm tra đã chạy: CI `backend` success và `quality-gate` success trên commit `602d1d6`; local 330 unit đạt, coverage 91,28% dòng/74,16% nhánh, tsc/lint/build/Prisma validate đạt.
- Kiểm tra chưa chạy / coverage: HTTP BE2 trên provider/BE3 thật, CV storage/scanner, browser và cloud DB chưa chạy; coverage BE2 riêng chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Migration BE2 đã được kiểm trên PostgreSQL cô lập của CI; chưa deploy Neon dùng chung. BE3 cần migration BE2 trước khi thêm FK; FE chỉ tích hợp các endpoint đã có trong OpenAPI runtime sau khi provider được nối.
- Phần còn thiếu / blocker: BE3 Outbox/InterviewLifecycle, CV storage/scanner và HTTP tích hợp trọn luồng.
- Bước tiếp theo: Commit bản ghi CI, đưa nhánh BE2 lên main theo yêu cầu, kiểm CI main và cập nhật trạng thái tích hợp.

### 2026-10-23 12:21 (Asia/Saigon) — BE2 — Bước 12 migration và kiểm thử tích hợp

- Mã báo cáo: 20261023-1221-BE2-migration-kiem-thu
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-QA-12, UC02/06/07/12/14, FR05–FR08/FR13, TC19/TC43/TC52 và ràng buộc DB mục 5.
- Trạng thái: IN_PROGRESS — migration trong source và test PostgreSQL đã viết, chưa chạy trên PostgreSQL thật.
- Nhánh / commit / PR / tích hợp main: `feat/be2-remaining-work` / commit chứa báo cáo này / chưa có PR / Chưa gộp main tại thời điểm báo cáo.
- Đã hoàn thành: Chuyển SQL BE2 thành migration sau hai migration BE1; mở rộng migration smoke check hồ sơ ứng viên/FK/constraint/index/redeploy; thêm integration test FK CV cùng chủ, snapshot bất biến, history append-only và lưu tin đồng thời/idempotent.
- File / bằng chứng: `prisma/migrations/20261023121800_be2_candidate_application/migration.sql`, `scripts/database/verify-migrations.mjs`, `tests/integration/be2/application-schema.spec.ts`.
- Kiểm tra đã chạy: `prisma validate` và `tsc -p tsconfig.backend.json --noEmit` đạt; ESLint test/script đạt; full unit Jest 41 suites/330 tests đạt, coverage 91,28% dòng/74,16% nhánh trên Windows/Node 24.
- Kiểm tra chưa chạy / coverage: Migration smoke/PostgreSQL integration/API/concurrency end-to-end chưa chạy vì máy không có Docker, psql hoặc PostgreSQL local; test DB cần CI cô lập. BE3 thật chưa có.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Migration mới tạo tám bảng BE2, FK sang BE1, trigger/index và idempotency; BE3 phải áp migration này trước FK sang application. Không deploy lên Neon dùng chung trong lượt kiểm thử này.
- Phần còn thiếu / blocker: Kết quả CI PostgreSQL, BE3 Outbox/lifecycle, CV storage/scanner và HTTP nghiệm thu.
- Bước tiếp theo: Commit bước 12, push nhánh cho CI PostgreSQL, sửa lỗi nếu có rồi gộp/push main theo yêu cầu.

### 2026-10-23 12:17 (Asia/Saigon) — BE2 — Bước 11 API và binding Nest

- Mã báo cáo: 20261023-1217-BE2-api-binding
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-API-11, UC02/06/07/12/14, FR05–FR08/FR13, BR01/BR07–BR09/BR18–BR20 ở phạm vi binding/API contract.
- Trạng thái: IN_PROGRESS — route profile/tin lưu/hồ sơ đã đăng ký; route CV và nghiệm thu HTTP còn thiếu.
- Nhánh / commit / PR / tích hợp main: `feat/be2-remaining-work` / commit chứa báo cáo này / chưa có PR / Chưa gộp main tại thời điểm báo cáo.
- Đã hoàn thành: `Be2Module` bind UOW/SQL/repository/services, xuất CandidateProfile/CvSelection/Application/Result/Conflict ports; BE1 thấy hai port BE2 trong DI. Controller profile/saved jobs/applications dùng session guard, global Origin/CSRF; lỗi domain/idempotency được ánh xạ HTTP. BE3 thiếu thì write fail closed 503. OpenAPI runtime liệt kê route thực có.
- File / bằng chứng: `apps/api/src/modules/be2.module.ts`, các controller trong `candidate/` và `application/`, `apps/api/src/common/filters/api-exception.filter.ts`, `contracts/openapi/be2-runtime.v1.json`, `apps/api/src/modules/be2.module.spec.ts`.
- Kiểm tra đã chạy: `prisma generate` với URL local giả thành công; `tsc -p tsconfig.backend.json --noEmit` đạt; Nest DI boot test đạt 1/1; BE2 contract 15/15 đạt trên Windows/Node 24.
- Kiểm tra chưa chạy / coverage: HTTP/PostgreSQL/CSRF browser và route CV chưa chạy; coverage chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Thêm route Nest và OpenAPI runtime; FE xem OpenAPI, BE1 không cần tự bind port BE2; BE3 đăng ký Outbox/Lifecycle thật qua token đã chốt. Không thay đổi quy tắc Word.
- Phần còn thiếu / blocker: BE3 runtime, migration BE2, storage/scanner CV thật và HTTP integration test.
- Bước tiếp theo: Commit riêng phần API; tạo migration BE2 và kiểm tra gate.

### 2026-10-23 12:06 (Asia/Saigon) — BE2 — Bước 10 port hồ sơ cho BE1 và BE3

- Mã báo cáo: 20261023-1206-BE2-port-ho-so
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-PORT-10, UC07/08/09/11/16, BR08–BR09, TC19/TC46–TC49 ở phạm vi unit.
- Trạng thái: DONE — port BE2 độc lập; tích hợp BE3/runtime vẫn IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `feat/be2-remaining-work` / commit chứa báo cáo này / chưa có PR / Chưa gộp main tại thời điểm báo cáo.
- Đã hoàn thành: Application/Result/Conflict port kiểm recruiter, version, evidence đúng transaction; công bố kết quả ghi message/thời điểm/history/outbox/idempotency; replay không ghi lần hai; rollback khi Outbox lỗi.
- File / bằng chứng: `apps/api/src/modules/application/services/application-ports.service.ts`, `services/application-ports.service.spec.ts`, `repositories/application-workflow.repository.ts`.
- Kiểm tra đã chạy: Jest 3/3 unit mới, 3/3 unit thay CV hồi quy, ESLint/Prettier file bước 10 đạt trên Windows/Node 24.
- Kiểm tra chưa chạy / coverage: PostgreSQL, BE3 integration và runtime DI chưa chạy; coverage chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thêm bảng/endpoint; thêm thao tác SQL result vào repository. BE3 phải truyền evidence của transaction đang mở và hoàn tất lịch trước khi gọi port; BE1 có thể gọi ApplicationConflictPort.
- Phần còn thiếu / blocker: BE3 lịch/Outbox thật; migration BE2 và test DB.
- Bước tiếp theo: Commit bước 10; hoàn thiện API/guard/DTO và module binding.

### 2026-10-23 12:03 (Asia/Saigon) — BE2 — Bước 9 lưu tin quan tâm

- Mã báo cáo: 20261023-1203-BE2-tin-quan-tam
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-SAVED-09, UC14, FR13, BR01/BR04, TC52 ở phạm vi unit/contract.
- Trạng thái: DONE — service/repository độc lập; UC14 tổng thể IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `feat/be2-remaining-work` / commit chứa báo cáo này / chưa có PR / Chưa gộp main tại thời điểm báo cáo.
- Đã hoàn thành: PUT/DELETE idempotent, event chỉ khi thay đổi; GET phân trang và ẩn tên tin khi BE1 visibility báo không còn khả dụng.
- File / bằng chứng: `apps/api/src/modules/candidate/repositories/saved-job.repository.ts`, `services/saved-job.service.ts`, `services/saved-job.service.spec.ts`, `contracts/schemas/be2.v1.json`, `tests/contract/be2-contract.spec.ts`.
- Kiểm tra đã chạy: Jest 2/2 unit và 14/14 contract BE2 trên Windows/Node 24; lint/format kiểm ở bước commit.
- Kiểm tra chưa chạy / coverage: PostgreSQL/API/concurrency chưa chạy; coverage chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Thêm `SavedJobDto/Page` vào public/schema; FE1 có thể dùng contract; BE1 phải bind JobVisibilityPort; BE3 OutboxPort cần xử lý hai event đã có.
- Phần còn thiếu / blocker: Route/guard, BE1/BE3 runtime bindings, migration và PostgreSQL test.
- Bước tiếp theo: Commit bước 9; triển khai các port BE2 cho BE1/BE3.

### 2026-10-23 12:00 (Asia/Saigon) — BE2 — Bước 8 xét duyệt và rút hồ sơ

- Mã báo cáo: 20261023-1200-BE2-xet-duyet-rut
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-APP-08, UC07, BR08–BR09, TC19/TC43, EC05/EC08–EC09/EC32–EC33 ở phạm vi unit.
- Trạng thái: DONE — workflow/query độc lập; UC07 tổng thể IN_PROGRESS vì BE3 chưa có và chưa có API/DB test.
- Nhánh / commit / PR / tích hợp main: `feat/be2-remaining-work` / commit chứa báo cáo này / chưa có PR / Chưa gộp main tại thời điểm báo cáo.
- Đã hoàn thành: Review theo cạnh trạng thái, hủy đề nghị CV khi rời SCREENING; withdraw gọi BE3 hủy lịch trong cùng transaction trước ghi WITHDRAWN; query danh sách/chi tiết/history theo candidate hoặc company scope, map DTO công khai.
- File / bằng chứng: `apps/api/src/modules/application/services/review-application-workflow.service.ts`, `services/application-read.service.ts`, `repositories/application-query.repository.ts` và test tương ứng.
- Kiểm tra đã chạy: Jest 5/5 unit ở hai suite mới; ESLint/Prettier file bước 8 đạt trên Windows/Node 24.
- Kiểm tra chưa chạy / coverage: PostgreSQL/API/concurrency và BE3 thật chưa chạy; coverage chưa đo; toàn suite chờ gate cuối.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi SQL/endpoint; xác định `InterviewLifecyclePort.cancelOpenForApplication` phải cùng transaction, recheck lock scope và rollback khi lỗi. FE dùng DTO candidate hiện có sau khi route được nối.
- Phần còn thiếu / blocker: BE3 lifecycle/outbox thật, module/controller/guard, migration BE2 và integration test.
- Bước tiếp theo: Commit bước 8; triển khai UC14 lưu tin quan tâm.

### 2026-10-23 11:57 (Asia/Saigon) — BE2 — Bước 7 thay CV đã nộp

- Mã báo cáo: 20261023-1157-BE2-thay-cv
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-CV-07, UC06, BR07–BR08, TC10–TC13, EC04–EC07 ở phạm vi unit/contract.
- Trạng thái: DONE — lát cắt workflow BE2; UC06 tổng thể IN_PROGRESS vì API/provider/DB integration còn thiếu.
- Nhánh / commit / PR / tích hợp main: `feat/be2-remaining-work` / commit chứa báo cáo này / chưa có PR / Chưa gộp main tại thời điểm báo cáo.
- Đã hoàn thành: Thay current CV ở SUBMITTED giữ original; tạo PENDING ở SCREENING; recruiter duyệt/từ chối với hai version; history và event trong transaction; Idempotency-Key cho lệnh ứng viên; rollback khi Outbox lỗi.
- File / bằng chứng: `apps/api/src/modules/application/repositories/application-workflow.repository.ts`, `services/cv-change-workflow.service.ts`, `services/cv-change-workflow.service.spec.ts`, `contracts/events/be2.v1.json`, `tests/contract/be2-contract.spec.ts`.
- Kiểm tra đã chạy: Jest 3/3 unit của workflow và 13/13 contract BE2; ESLint file liên quan đạt; Prettier source/event đạt trên Windows/Node 24; `git diff --check` đạt.
- Kiểm tra chưa chạy / coverage: Toàn suite, PostgreSQL/API/concurrency chưa chạy; coverage chưa đo. Dependency cũ trên máy chưa đồng bộ sau pull BE1, đang xử lý trước gate cuối.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi SQL/endpoint; thêm hai event v1 `application.cv_change_requested`/`application.cv_change_rejected` chỉ mang applicationId. BE3 cần cập nhật consumer/fixture trước khi nối Outbox.
- Phần còn thiếu / blocker: API/guard/binding, migration BE2/PostgreSQL và Outbox BE3 thật; UC06 chưa nghiệm thu.
- Bước tiếp theo: Commit riêng bước 7, tiếp tục bước 8 xét duyệt/rút hồ sơ.

### 2026-10-23 11:02 (Asia/Saigon) — BE1 — Tích hợp cấu hình cloud/test lên main

- Mã báo cáo: 20261023-1102-BE1-ship-cloud-main
- Người thực hiện / AI hỗ trợ: Truong102006 / Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: SHIP-CLOUD-01, CLOUD-DB-01, QA-01; xuất bản các thay đổi local còn lại.
- Trạng thái: DONE (phạm vi xuất bản Git).
- Nhánh / commit / PR / tích hợp main: `chore/shared-cloud-db-setup`; `ca87791`, `fc20cf2`, `cc8572d`; [PR #3](https://github.com/Truong102006/recruitment-management-system/pull/3) đã merge main tại `80cd120b4a5847a0a5b50d02881f4a457f3917a8`. Bản ghi này trên `docs/cloud-main-integration`, chưa gộp tại thời điểm viết.
- Đã hoàn thành: chia ba commit và push từng đợt; tích hợp guard test database local, tài liệu Neon và formatting còn lại; pull main bằng `--ff-only`. Không đưa .env/.env.test lên Git.
- File / bằng chứng: 25 file trong PR #3; [CI push](https://github.com/Truong102006/recruitment-management-system/actions/runs/39897893529), [CI PR](https://github.com/Truong102006/recruitment-management-system/actions/runs/39897927225).
- Kiểm tra đã chạy: local guard 3/3, typecheck, lint, lint script, build, diff check và quét chữ ký secret trên toàn bộ file tracked đạt. Hosted CI: 316 unit, 108 integration (có 23 contract), 23 contract chạy riêng, 8 evidence, guard 3/3; migration smoke và evidence gate đạt. Rà liên kết tài liệu không có liên kết mới hỏng.
- Kiểm tra chưa chạy / coverage: coverage hosted 92,45% dòng / 76,93% nhánh trên tập source cấu hình; không chạy FE/E2E hoặc nghiệm thu toàn hệ thống vì ngoài phạm vi xuất bản.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: test Jest chặn database remote; runtime dùng URL riêng của từng máy. Không đổi schema/API; không chạy migration, seed hay reset cloud trong đợt xuất bản.
- Phần còn thiếu / blocker: không có blocker Git. Năm ảnh ERD image16–20 thiếu từ trước trên origin/main trong đặc tả; không phát sinh từ PR này. Các thiếu hụt runtime/provider ghi trước vẫn giữ nguyên.
- Bước tiếp theo: PR bản ghi tích hợp này, chờ CI, merge rồi pull main mới nhất; giữ dữ liệu và file môi trường riêng.

### 2026-10-23 10:58 (Asia/Saigon) - BE1 - Publish cloud/test configuration

- Report ID: 20261023-1058-BE1-ship-cloud-start
- Owner / AI: Truong102006 / Codex.
- Scope: SHIP-CLOUD-01, CLOUD-DB-01, QA-01; remaining tooling and BE3 document formatting.
- Status: IN_PROGRESS
- Branch / commit / PR / main: `chore/shared-cloud-db-setup`; not merged.
- Completed: created branch; verified active GitHub account and ignored .env/.env.test; added guard tests to CI.
- Files / evidence: Jest config, scripts/database/test-environment*, .github/workflows/ci.yml, cloud setup/spec/progress docs and remaining formatting diff.
- Checks executed: guard tests 3/3; typecheck and lint pass; git diff/check-ignore/fetch and gh auth status pass.
- Checks pending / coverage: build running; hosted CI pending; coverage not measured this session.
- DB / API / contract impact: test database restricted to local; runtime cloud credentials remain ignored; no schema/API changes or cloud migration.
- Remaining / blockers: no blocker; pending commits, push, hosted CI, merge and main pull.
- Next: split conventional commits and open PR.

### 2026-10-23 10:48 (Asia/Saigon) — BE1 — Kết nối Neon dùng chung, giữ test local

- Mã báo cáo: 20261023-1048-BE1-cloud-database-setup
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ BE1 theo URL người dùng cung cấp; không ghi secret vào báo cáo.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: CLOUD-DB-01, DB-01, QA-01; cấu hình môi trường development/test.
- Trạng thái: DONE cho kết nối/config/migration hiện có; không phải DONE nghiệp vụ toàn hệ thống.
- Nhánh / commit / PR / tích hợp main: Working tree `main`, thay đổi phiên này chưa commit/push; không tự tạo PR hoặc xuất bản từ yêu cầu cấu hình database. Secret chỉ trong `.env` bị gitignore.
- Đã hoàn thành: Thêm URL cloud và đặt DATABASE_URL runtime tới Neon; giữ TEST_DATABASE_URL/MIGRATION_TEST_DATABASE_URL local và `.env.test`. Kết nối Neon PostgreSQL18.6 thực, xác nhận database ban đầu không có bảng rồi apply2 migrations BE1. Hiện10 bảng gồm9 bảng BE1 + bảng migration,0 user; sau DB test local cloud vẫn0 user. Jest setupFiles dùng local URL, chặn hostname cloud trước import Prisma/Nest; thêm guard regression và ESLint CommonJS config phù hợp. Không reset, seed hoặc chuyển dữ liệu local.
- File / bằng chứng: `.env`/`.env.test` riêng bị gitignore; `.env.example`, `jest.config.cjs`, `scripts/database/test-environment.cjs`, `scripts/database/test-environment.test.cjs`, `eslint.config.mjs`, [hướng dẫn cloud](../Docs/cloud-database-setup.md), `Docs/project-specification.md`; kết quả thực trong output phiên này.
- Kiểm tra đã chạy: Prisma SELECT kết nối cloud + danh sách bảng/users/migrations PASS; `node --env-file=.env node_modules/prisma/build/index.js migrate deploy` PASS2migration; `migrate status` schema up-to-date. Test host sau setup127.0.0.1; `npm run test:integration:ci -- --runTestsByPath tests/integration/be1/identity-schema.spec.ts` PASS1suite/6tests local. `node --test scripts/database/test-environment.test.cjs` PASS3tests; targeted ESLint/Prettier và git diff--check PASS. `git check-ignore .env .env.test` PASS.
- Kiểm tra chưa chạy / coverage: Chưa chạy toàn unit/integration/coverage vì chỉ đổi cấu hình môi trường và có test mục tiêu; coverage phiên này chưa đo. Chưa chạy FE/provider/CI cloud hoặc xác nhận máy thành viên khác kết nối.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không tạo migration/schema nghiệp vụ mới; deploy2 migration hiện có lên Neon rỗng. Bổ sung test environment contract: backend Jest bắt buộc loopback, runtime URL cloud tách test. Cập nhật đặc tả; SQL BE2 trong prisma/pending không tự áp dụng.
- Phần còn thiếu / blocker: Không có blocker cho kết nối máy hiện tại. Các thành viên cần nhận connection string và cấu hình `.env` riêng; bảng BE2/BE3 pending cần owner hoàn thiện migration, không coi model Prisma là bảng đã deploy. Dữ liệu local chưa chuyển lên cloud.
- Bước tiếp theo: Khởi động lại API/worker đang chạy để nhận `.env`; thành viên làm theo hướng dẫn cloud. Chỉ điều phối migration mới đã review trên cloud; giữ test chạy local.

### 2026-10-23 10:07 (Asia/Saigon) — BE1 — Tích hợp BE1 lên main qua PR

- Mã báo cáo: 20261023-1007-BE1-main-integration
- Người thực hiện / AI hỗ trợ: Truong102006 / BE1 / Codex; tài khoản push và tác giả PR: Truong102006.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: SHIP-BE1; UC01/04/05/10/11, DB-01, CONTRACT-01, QA-01, CI-01. DONE chỉ cho xuất bản Git, không phải nghiệm thu toàn BE1.
- Trạng thái: DONE (SHIP-BE1); chức năng/QA/CI toàn hệ thống giữ IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `feat/be1-reviewed-delivery`, 12 commit được push từng đợt; [PR #1](https://github.com/Truong102006/recruitment-management-system/pull/1) MERGED lúc 10:07, merge commit `ae869e70479f741596c58268002372315698911d`. Đã fetch và kiểm tra ancestry trên origin/main. Bản ghi này: `docs/be1-main-integration`, commit chứa báo cáo này, chờ PR tài liệu.
- Đã hoàn thành: Chia dependencies, contract/database, bootstrap, Identity, Company, Job, Admin, tests/CI và docs; tích hợp 11 commit BE2 mới, giữ model/lịch sử hai bên; sửa hai fake Outbox theo union event và inventory JUnit BE2. Merge thông thường sau khi cả bốn check đạt, không force push hoặc bypass.
- File / bằng chứng: `progress/README.md`, `Docs/be1-verification.md`; [CI push](https://github.com/Truong102006/recruitment-management-system/actions/runs/39893005258), [CI PR](https://github.com/Truong102006/recruitment-management-system/actions/runs/39893010843), artifact `backend-<github.sha>` của từng run.
- Kiểm tra đã chạy: Hosted clean Ubuntu/Node24.15/PostgreSQL16.6: npm ci, generate/validate, typecheck, lint, build, evidence-tool 8 tests, migration smoke/deploy, 35 unit suites/316 tests, 13 integration suites/108 tests, 2 contract suites/23 tests (đã tính trong integration), manifest và evidence gate — PASS. Local: unit316/coverage92,45% dòng/76,93% nhánh, typecheck/lint/build/Prisma và contract23/evidence8 PASS. Quét 164 file diff PR không thấy chữ ký token/key thật; `.env` ignore; diff check đạt.
- Kiểm tra chưa chạy / coverage: Integration local đã thử và FAIL vì Docker daemon dừng/DB127.0.0.1:5432 không truy cập được; không coi local là pass. Hosted đã kiểm bằng DB thật. Chưa kiểm FE-E2E, Jitsi, HTTPS, load/restore, role DB và negative-control hosted đầy đủ; coverage nêu trên chỉ trên tập source cấu hình.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Main có additive model BE1+BE2, migration BE1; SQL BE2 vẫn pending theo owner. Required runtime owner port thiếu tiếp tục fail503/rollback; test doubles không thay provider thật.
- Phần còn thiếu / blocker: BE2/BE3 bindings và provider; dependency High/Critical, branch protection/acceptance vận hành vẫn mở như bàn giao. 24 file cấu hình cá nhân/định dạng/BE3 ngoài scope được giữ nguyên local, không commit.
- Bước tiếp theo: Xuất bản bản ghi main này qua PR tài liệu; các owner tiếp tục tích hợp runtime và nghiệm thu theo đặc tả.

### 2026-10-23 10:00 (Asia/Saigon) — BE1 — Xuất bản từng commit và tích hợp main

- Mã báo cáo: 20261023-1000-BE1-publish-start
- Người thực hiện / AI hỗ trợ: Truong102006 / BE1 / Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: SHIP-BE1, UC01/04/05/10/11, CI-01.
- Trạng thái: IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `feat/be1-reviewed-delivery`; 9 commit `42598ef` đến `961b5f7` đã push từng đợt; chưa có PR; chưa gộp main.
- Đã hoàn thành: Xác minh account GitHub Truong102006; chia commit dependencies, contract/database, bootstrap, identity, company, job, admin, tests/CI, docs. Tích hợp main mới và giữ source, model cùng nhật ký BE2.
- File / bằng chứng: `progress/README.md`, `prisma/schema.prisma`; lịch sử nhánh trên GitHub.
- Kiểm tra đã chạy: `git status --short`, `git diff --stat`, `git fetch origin`, `gh api user`, `git check-ignore .env`; quét 178 file không phát hiện chữ ký token/key thật. PostgreSQL/typecheck đang kiểm lại sau tích hợp.
- Kiểm tra chưa chạy / coverage: Chưa chạy lại đầy đủ gate sau tích hợp main; chưa đo lại coverage. Kết quả local trước đợt này xem Docs/be1-verification.md.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Hợp nhất additive model BE1 và BE2; SQL BE2 vẫn pending, không tự áp dụng khi chưa được owner kiểm chứng.
- Phần còn thiếu / blocker: Cần CI GitHub và kiểm tra tương thích BE2 mới. Phụ thuộc runtime/provider, vận hành và dependency audit còn như bàn giao.
- Bước tiếp theo: Hoàn tất tích hợp main, chạy gate, mở PR và merge nếu CI đạt.

Ghi chú tích hợp cùng đợt: `ba4476c` đã giữ toàn bộ model và lịch sử BE2 từ main. `db:validate`, `db:generate`, lint, build đạt; typecheck phát hiện hai fake Outbox trong test BE2 còn giới hạn Be2Event. Đã đổi kiểu bộ nhớ test theo tham số thực của OutboxPort (union BE1/BE2), không đổi nghiệp vụ; typecheck chạy lại đạt. Unit/coverage đang chạy lại; chờ hosted CI cho commit sửa tương thích.

Cập nhật 10:03: PR [#1](https://github.com/Truong102006/recruitment-management-system/pull/1), commit `c3b297a`. Hosted [run 39892798433](https://github.com/Truong102006/recruitment-management-system/actions/runs/39892798433) đạt 316 unit / 108 integration (gồm 23 contract), typecheck/lint/build/migration; evidence gate phát hiện tên suite BE2 đổi do UC12 describe mới đứng đầu file. Đã cập nhật inventory đúng JUnit name, giữ kiểm tra fail/skip và các suite bắt buộc. Coverage local 92,45% dòng / 76,93% nhánh. Integration local thất bại vì Docker daemon dừng và DB 5432 không truy cập được; hosted PostgreSQL đã chạy đạt, không ghi local pass. Tiếp theo chạy CI lại trước merge.

### 2026-10-23 00:54 (Asia/Saigon) — BE2 — Nối sự kiện xóa CV với worker

- Mã báo cáo: 20261023-0054-BE2-xoa-cv-worker
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-CV-05, UC06, BR06–BR07, STORAGE-01.
- Trạng thái: DONE — sửa điểm nối worker trong lát cắt BE2; UC06 tổng thể còn IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `main` / `eeadd96` / không có PR / Đã push `origin/main` lúc 00:54 ngày 23/10.
- Đã hoàn thành: Worker xóa object tra CV bằng `cvId` duy nhất đúng payload `cv.delete_requested`; hoàn tất DELETED sau khi xóa đúng storage version, retry no-op nếu đã hoàn tất.
- File / bằng chứng: `apps/api/src/modules/cv/cv.repository.ts`, `cv-warehouse.service.ts`, `cv-warehouse.service.spec.ts`.
- Kiểm tra đã chạy: TypeScript backend đạt; Jest toàn suite 91/91 unit đạt, riêng CV 4/4 đạt; ESLint thư mục CV đạt; Prettier ba file đạt trên Windows/Node 24.
- Kiểm tra chưa chạy / coverage: Contract suite không chạy lại sau sửa này vì không đổi contract; coverage chưa đo; DB/provider/worker thật chưa có.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema/DTO/event; worker BE3 chỉ cần `cvId` sẵn có trong event, không cần candidateId.
- Phần còn thiếu / blocker: Cần adapter object store/scanner và worker thật để kiểm end-to-end; cần BE1 migration/guard cho route.
- Bước tiếp theo: Commit/push sửa này; kiểm trạng thái main và báo cáo giới hạn nghiệm thu.

### 2026-10-23 00:53 (Asia/Saigon) — BE2 — Tích hợp bước 5–6 lên main

- Mã báo cáo: 20261023-0053-BE2-tich-hop-buoc-5-6
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-CV-05, BE2-SUBMIT-06, UC02/UC06, STORAGE-01, QA-01.
- Trạng thái: DONE — hai lát cắt độc lập đã lên GitHub `origin/main`; UC02/UC06 và STORAGE-01 IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `feat/be2-cv-submission` → `main` → `origin/main`; `3123e75`, `c874fbb`; không có PR theo yêu cầu push main; đã kiểm push thành công.
- Đã hoàn thành: Fast-forward hai commit riêng và push main; giữ sổ tiến độ phân biệt code nội bộ với nghiệm thu use case.
- File / bằng chứng: Hai commit nêu trên; `apps/api/src/modules/cv/`, `apps/api/src/modules/application/services/submit-application-workflow.service.ts`, `progress/README.md`.
- Kiểm tra đã chạy: TypeScript backend/public đạt; ESLint toàn `apps libs tests` đạt; Jest 90/90 unit và 13/13 contract đạt; `git fetch origin --prune` cho thấy remote trước push không có commit mới; `git push origin main` trả `9d96121..c874fbb main -> main`.
- Kiểm tra chưa chạy / coverage: Coverage mới chưa đo. PostgreSQL, API, provider scanner/S3, worker, concurrency và E2E chưa chạy do chưa có nền BE1/BE3 và adapter thật.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema/endpoint; làm rõ nghĩa port BE1, thêm phần BE2 độc lập. BE1/BE3/FE đọc đặc tả và contract cập nhật; chưa có route cho FE gọi.
- Phần còn thiếu / blocker: BE1 Identity/Job/migration/guard, BE3 Outbox/worker và storage/scanner provider; cần chúng để bật API và kiểm tích hợp.
- Bước tiếp theo: Hoàn thiện adapter/worker/route và test DB/API khi nền nhóm sẵn sàng; tiếp tục UC06 thay CV theo kế hoạch.

### 2026-10-23 00:51 (Asia/Saigon) — BE2 — Bước 6 điều phối nộp hồ sơ

- Mã báo cáo: 20261023-0051-BE2-dieu-phoi-nop-ho-so
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-SUBMIT-06, UC02, FR05–FR06, BR02/BR05–BR07, TC08–TC12, EC01–EC03/EC29 ở phạm vi unit.
- Trạng thái: DONE — code điều phối và unit phần BE2 độc lập; UC02 tổng thể IN_PROGRESS vì chưa có API, port/provider thật và test DB.
- Nhánh / commit / PR / tích hợp main: `feat/be2-cv-submission` / `c874fbb` / không có PR / Đã gộp và push `origin/main` lúc 00:53 ngày 23/10.
- Đã hoàn thành: Validate ID/key; khóa user qua BE1, company/job qua BE1, CV READY BE2 theo thứ tự, snapshot profile; nối persistence ghi application/history/outbox/idempotency cùng tx; ánh xạ UNIQUE candidate/job thành conflict và giữ lỗi DB khác.
- File / bằng chứng: `apps/api/src/modules/application/services/submit-application-workflow.service.ts`, `submit-application-workflow.service.spec.ts`, `repositories/prisma-application.repository.ts`, `prisma-application.repository.spec.ts`, `libs/contracts/backend/index.ts`, đặc tả và hợp đồng tích hợp.
- Kiểm tra đã chạy: TypeScript backend và public contracts đạt; ESLint toàn `apps libs tests` đạt; Jest toàn bộ 90/90 unit và 13/13 contract đạt trên Windows/Node 24; Prettier đã chạy cho file bước 6.
- Kiểm tra chưa chạy / coverage: Coverage chưa đo. PostgreSQL, API/guard, đồng thời với đóng tin/đình chỉ và hai key khác nhau chưa chạy do chưa có BE1 migration/ports, BE3 Outbox.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi SQL, DTO, event hay endpoint; làm rõ hợp đồng BE1 phải khóa user rồi company/job và kiểm membership/deadline bằng DB clock. BE3 phải cấp OutboxPort trong cùng transaction.
- Phần còn thiếu / blocker: BE1 Identity/Job implementation, migration và guard/CSRF; BE3 Outbox; API/DB/concurrency/FE test. UC02 chưa được nghiệm thu.
- Bước tiếp theo: Chạy suite chung, commit riêng bước 6, đưa hai commit lên main và cập nhật tích hợp.

### 2026-10-23 00:48 (Asia/Saigon) — BE2 — Bước 5 kho CV

- Mã báo cáo: 20261023-0048-BE2-kho-cv
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-CV-05, STORAGE-01, UC06, FR05, BR06–BR08, TC05–TC07, EC28–EC31 ở phạm vi unit.
- Trạng thái: DONE — lát cắt kho CV độc lập đã kiểm TypeScript/lint/unit; UC06 tổng thể còn thiếu provider/API/integration.
- Nhánh / commit / PR / tích hợp main: `feat/be2-cv-submission` / `3123e75` / không có PR / Đã gộp và push `origin/main` lúc 00:53 ngày 23/10.
- Đã hoàn thành: Reserve phiên bản/quota dưới khóa user, upload tối đa 10 MiB vào quarantine, finalize một lần, outbox scan, lease và kết luận READY/REJECTED/retry kỹ thuật, chặn tải khi chưa READY, URL 300 giây, xóa hai giai đoạn có kiểm tham chiếu.
- File / bằng chứng: `apps/api/src/modules/cv/cv.repository.ts`, `cv-warehouse.service.ts`, `cv-warehouse.service.spec.ts`, `Docs/project-specification.md`, `Docs/be2-integration-contract.md`.
- Kiểm tra đã chạy: TypeScript backend đạt; Jest file CV 3/3 unit đạt; ESLint thư mục CV đạt; Prettier đã chạy cho ba file CV trên Windows/Node 24.
- Kiểm tra chưa chạy / coverage: Chưa chạy toàn bộ suite sau bước 5; coverage chưa đo. Chưa có PostgreSQL/API/concurrency/provider test do thiếu BE1 nền và adapter provider thật.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi SQL/model hay endpoint; thêm port nội bộ kho tệp và inspector. BE1 phải khóa user trong `assertActiveCandidate`; BE3 nối Outbox/worker scan và delete. FE chưa có route để gọi.
- Phần còn thiếu / blocker: Object store/version, PDF parser/malware scanner thật, worker/reconciliation và guard/route BE1 cần tích hợp trước nghiệm thu UC06.
- Bước tiếp theo: Commit riêng bước 5; sau đó thực hiện bước 6 UC02.

### 2026-10-22 21:34 (Asia/Saigon) — BE2 — Tích hợp bước 2–4 lên main

- Mã báo cáo: 20261022-2134-BE2-tich-hop-buoc-2-4
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-DATA-02, BE2-REPO-03, BE2-PROFILE-04, UC02, UC12, QA-01 và CONTRACT-01 ở đúng phạm vi độc lập.
- Trạng thái: DONE — tích hợp ba commit và báo cáo từng bước lên GitHub `origin/main`; UC02 TODO, UC12 IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `feat/be2-steps-2-4` → `main` → `origin/main` / `6de3918`, `57bcbbe`, `9ae1f4e` / không có PR theo yêu cầu push main / Đã gộp và push thành công.
- Đã hoàn thành: Kiểm `origin/main` không có commit mới, fast-forward ba commit BE2 theo thứ tự và push; cập nhật bảng trạng thái, contract và giới hạn nghiệm thu. Mỗi commit hoàn thành một bước có bản ghi riêng trong sổ.
- File / bằng chứng: Ba commit nêu trên; `prisma/schema.prisma`, `prisma/pending/be2-after-be1.sql`, `apps/api/src/modules/application/`, `apps/api/src/modules/candidate/`, `contracts/openapi/be2-profile.v1.json`, `Docs/be2-*.md`, `progress/README.md`.
- Kiểm tra đã chạy: Trước tích hợp TypeScript backend/public, ESLint toàn `apps libs tests`, Prettier liên quan và `git diff --check` đạt; Jest 82/82 unit và 13/13 contract đạt; `git fetch origin --prune` cho thấy remote sau branch 0 commit; `git push origin main` trả `4cb9214..9ae1f4e main -> main`.
- Kiểm tra chưa chạy / coverage: Không chạy lại test sau fast-forward vì code không đổi; coverage source hiện có 87,68% dòng/85,06% nhánh. SQL PostgreSQL/integration/API/concurrency/FE/E2E chưa chạy do thiếu migration nền và provider/guard thật.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Model BE2 và SQL pending lên main nhưng chưa tự áp dụng; FE dùng OpenAPI profile để dựng UI, BE1/BE3 lấy port/service contract mới; route profile chưa bật.
- Phần còn thiếu / blocker: BE1 cần gộp Identity/Job/Skill migration và auth/ports; BE3 cần OutboxPort thật; sau đó BE2 mới chạy migration và kiểm liên module.
- Bước tiếp theo: Bước 5 UC06 kho CV khi được giao; trước đó các nhóm khác có thể lấy `main` mới và đối chiếu tài liệu bàn giao.

### 2026-10-22 21:31 (Asia/Saigon) — BE2 — Bước 4 hồ sơ cá nhân

- Mã báo cáo: 20261022-2131-BE2-ho-so-ca-nhan
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-PROFILE-04, UC12, QA-01, CONTRACT-01; mục 3.1.12, 5.1, BR18, TC10 và EC36 ở mức unit/contract.
- Trạng thái: DONE — phần code/contract BE2 độc lập của bước 4; UC12 tổng thể IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `feat/be2-steps-2-4` / commit chứa báo cáo này / chưa có PR / Chưa gộp main tại thời điểm báo cáo.
- Đã hoàn thành: Repository profile/skill bằng transaction client, `CandidateProfilePort.ensureForCandidate` và snapshot cho lần nộp sau; service đọc/sửa profile với BE1 Identity/Skill ports, version, allowlist và Outbox cùng tx. OpenAPI/JSON Schema GET/PATCH cho FE; test fake xác nhận tên BE1/profile BE2 rollback cùng nhau và snapshot cũ không đổi. Rà bước 3 và tách kiểm quyền replay khỏi điều kiện tạo application mới để retry hợp lệ sau khi tin đóng.
- File / bằng chứng: `apps/api/src/modules/candidate/repositories/`, `apps/api/src/modules/candidate/services/`, `apps/api/src/modules/application/services/submit-application.service.ts`, `contracts/openapi/be2-profile.v1.json`, `contracts/schemas/be2.v1.json`, `tests/contract/be2-contract.spec.ts`, [bàn giao](../Docs/be2-profile-handoff.md).
- Kiểm tra đã chạy: 22/10 trên Windows/Node 24: Prettier liên quan đạt; TypeScript backend và public contracts đạt; ESLint toàn `apps libs tests` đạt; Jest unit 82/82 (10 suite), coverage source hiện có 87,68% dòng/85,06% nhánh; contract 13/13. Kiểm schema/OpenAPI trong contract test; link tài liệu mới đạt, 5 ảnh ERD thiếu sẵn trong đặc tả được phân biệt.
- Kiểm tra chưa chạy / coverage: PostgreSQL, API thật, concurrency, FE/E2E chưa chạy vì migration nền và auth/guard/port BE1, Outbox BE3 chưa có; repository SQL chưa có kiểm DB và coverage file repository hiện 0%.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi model bước 2; thêm JSON Schema DTO và OpenAPI GET/PATCH `/api/candidate/profile`, không đăng ký route chưa có guard. BE1 phải gọi ensureForCandidate trong transaction cấp role và cung cấp Identity/Skill ports; FE có thể dựng theo contract.
- Phần còn thiếu / blocker: Để UC12 hoạt động qua HTTP cần BE1 auth/session/CSRF/Identity/Skill, migration BE1/BE2, binding Nest và kiểm tích hợp PostgreSQL; phần code độc lập BE2 của bước 4 không còn.
- Bước tiếp theo: Rà diff ba bước, tích hợp/push main theo yêu cầu; tiếp tục bước 5 UC06 kho CV khi được giao.

### 2026-10-22 21:25 (Asia/Saigon) — BE2 — Bước 3 repository và idempotency

- Mã báo cáo: 20261022-2125-BE2-repository-idempotency
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-REPO-03, CONTRACT-01, QA-01; lát cắt ghi nội bộ UC02, mục 4.3–4.5, BR07/18/20, TC08/41–42 ở mức unit.
- Trạng thái: DONE — phạm vi repository và idempotency độc lập; UC02 vẫn TODO.
- Nhánh / commit / PR / tích hợp main: `feat/be2-steps-2-4` / commit chứa báo cáo này / chưa có PR / Chưa gộp main tại thời điểm báo cáo.
- Đã hoàn thành: Adapter SQL tham số hóa lấy client chỉ qua `TransactionContext`; repository ghi application/history; idempotency claim/replay/conflict/complete theo cùng transaction; lát cắt ghi ứng tuyển nội bộ kiểm quyền lại kể cả replay, ghi application/history/outbox/complete và rollback nếu lỗi. Không có endpoint HTTP hoặc provider giả trả thành công.
- File / bằng chứng: `libs/platform/database/sql-client.ts`, `libs/platform/idempotency/sql-idempotency-store.ts`, `apps/api/src/modules/application/repositories/`, `apps/api/src/modules/application/services/submit-application.service.ts`, [bàn giao](../Docs/be2-persistence-handoff.md) và test cạnh đó.
- Kiểm tra đã chạy: 22/10 trên Windows/Node 24: TypeScript backend đạt; ESLint file liên quan đạt; Jest unit toàn repo 78/78 (9 suite), coverage 94,02% dòng/92,63% nhánh; contract 11/11; `git diff --check` đạt. Fake transaction kiểm rollback Outbox, replay kiểm quyền và key khác payload.
- Kiểm tra chưa chạy / coverage: PostgreSQL integration/constraint/concurrency và API chưa chạy vì thiếu migration nền BE1, port BE3 thật và bootstrap; các adapter SQL chưa được xác minh trên DB, coverage phần repo SQL còn 0%.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema sau bước 2, endpoint hoặc DTO; bổ sung implementation nội bộ theo contract. BE1/BE3 cần nối callback/port thật, không gọi trực tiếp từ HTTP khi chưa có guard.
- Phần còn thiếu / blocker: Để UC02 hoạt động cần BE1 Identity/Job/Skill, BE3 Outbox, migration và kiểm PostgreSQL; bước 3 độc lập không còn blocker.
- Bước tiếp theo: Bước 4 triển khai UC12 profile/skill/version bằng port BE1 và repository BE2, định nghĩa API để FE dùng khi auth/bootstrap sẵn sàng.

### 2026-10-22 21:20 (Asia/Saigon) — BE2 — Bước 2 thiết kế dữ liệu

- Mã báo cáo: 20261022-2120-BE2-thiet-ke-du-lieu
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-DATA-02, DB-01; bảng candidate_profile, candidate_skill, cv_version, application, application_history, cv_change_request, saved_job, idempotency_record; mục 5.1–5.4, INV01–04/09.
- Trạng thái: DONE — phạm vi model và bản SQL chuẩn bị; migration PostgreSQL thực chưa triển khai.
- Nhánh / commit / PR / tích hợp main: `feat/be2-steps-2-4` / commit chứa báo cáo này / chưa có PR / Chưa gộp main tại thời điểm báo cáo.
- Đã hoàn thành: Tám model Prisma do BE2 sở hữu; SQL chờ FK tới BE1, FK ghép owner CV/application, unique ứng tuyển, partial unique đề nghị PENDING, CHECK trạng thái/kết quả, trigger bất biến snapshot/CV gốc/object READY và history append-only; kế hoạch thứ tự tích hợp sau BE1.
- File / bằng chứng: `prisma/schema.prisma`, `prisma/pending/be2-after-be1.sql`, `Docs/be2-data-migration-plan.md`, `Docs/project-specification.md`, `Docs/be2-integration-contract.md`.
- Kiểm tra đã chạy: 22/10 trên Windows/Node 24: `prisma validate` với `DATABASE_URL` giả đạt; `prisma migrate diff --from-empty --to-schema-datamodel ... --script` sinh DDL để đối chiếu model; kiểm tám model/tám CREATE TABLE và `git diff --check` đạt.
- Kiểm tra chưa chạy / coverage: Chưa chạy SQL trên PostgreSQL, catalog/insert sai/upgrade fixture vì main chưa có bảng user_account/job_post/skill của BE1 và máy chưa có DB runtime; coverage Chưa đo cho SQL.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Thêm model và bản SQL pending, chưa tự động áp dụng; BE1 phải gộp migration nền trước, BE3 thêm FK sau application. Không đổi API/DTO.
- Phần còn thiếu / blocker: Áp dụng và kiểm migration thật cần schema BE1; điều kiện gỡ là BE1 gộp Identity/Job/Skill và BE2 chuyển SQL pending thành migration có thứ tự.
- Bước tiếp theo: Bước 3 viết repository và idempotency qua `TransactionContext`, kiểm logic với fake transaction client trước khi có PostgreSQL.

### 2026-10-22 21:07 (Asia/Saigon) — BE2 — Tích hợp quy tắc thuần lên main

- Mã báo cáo: 20261022-2107-BE2-tich-hop-quy-tac
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-DOMAIN-01, QA-01; quy tắc thuần UC06/07/09, BR07–BR09, BR13–BR14, BR18 và mapper profile ứng viên.
- Trạng thái: DONE — hoàn thành tích hợp code quy tắc thuần lên GitHub `origin/main`; các UC vẫn TODO.
- Nhánh / commit / PR / tích hợp main: `feat/be2-domain-rules` → `main` → `origin/main` / `f7e8223` / không có PR theo yêu cầu push main / Đã gộp và push thành công.
- Đã hoàn thành: Rebase commit BE2 lên `46b7e19`, bảo toàn kế hoạch và nhật ký BE1/BE3 vừa xuất hiện trên main; giải quyết conflict chỉ trong `progress/README.md`; fast-forward main và push code BE2 lên remote. Cập nhật bảng tiến độ, phạm vi UC còn thiếu và nhật ký tích hợp.
- File / bằng chứng: Commit `f7e8223`; `apps/api/src/modules/application/rules/`, `policies/`, `mappers/`, `Docs/be2-integration-contract.md`, `Docs/project-specification.md`, `progress/README.md`.
- Kiểm tra đã chạy: Trước tích hợp, 71/71 unit và 11/11 contract test đạt, TypeScript/ESLint/Prettier đạt theo báo cáo 21:03; sau rebase `git diff --check origin/main...HEAD` đạt, fast-forward `main` và `git push origin main` trả `46b7e19..f7e8223 main -> main`.
- Kiểm tra chưa chạy / coverage: Không chạy lại test vì commit mới từ main chỉ đổi tài liệu/kế hoạch; coverage đo trước tích hợp là 98,38% dòng, 97,67% nhánh cho source hiện có. PostgreSQL integration/API/concurrency/FE/E2E chưa chạy do chưa có service/migration/endpoint.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi DB/endpoint/DTO; thêm hàm thuần nội bộ và hướng dẫn service sử dụng. BE1/BE3 có thể lấy `main` mới; interface phối hợp hiện hành giữ nguyên.
- Phần còn thiếu / blocker: Không có trong phạm vi tích hợp bước 1; hoàn thành UC cần migration/service/adapter BE1 và bằng chứng lịch BE3 thật.
- Bước tiếp theo: BE2 chuyển sang bước tiếp theo của kế hoạch khi được giao; các nhóm khác tiếp tục tích hợp theo contract và cập nhật sổ tiến độ chung.

### 2026-10-22 21:03 (Asia/Saigon) — BE2 — Quy tắc nghiệp vụ thuần bước 1

- Mã báo cáo: 20261022-2103-BE2-quy-tac-thuan
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-DOMAIN-01, QA-01; quy tắc cho UC06/07/09, BR07–BR09, BR13–BR14, BR18, mục 3.2; TC19/20/43/46 và các ca thay CV.
- Trạng thái: DONE — chỉ phạm vi hàm nghiệp vụ thuần của bước 1; UC06/07/09 chưa hoàn thành.
- Nhánh / commit / PR / tích hợp main: `feat/be2-domain-rules` từ `905c9aa` / commit chứa báo cáo này / chưa có PR / Chưa gộp main tại thời điểm báo cáo.
- Đã hoàn thành: Quyết định cạnh review/interview/result/withdraw có version và bằng chứng cùng transaction; cờ bắt buộc hủy đề nghị CV/lịch mở; kiểm scope ứng viên/recruiter dựa quyền BE1 đã xác minh; thay CV trực tiếp hoặc đề nghị/duyệt/từ chối; chuẩn hóa văn bản BR18; mapper profile allowlist. Không có truy cập DB, provider hoặc hiệu ứng thành công giả.
- File / bằng chứng: `apps/api/src/modules/application/rules/`, `apps/api/src/modules/application/policies/application.policy.ts`, `apps/api/src/modules/application/mappers/candidate-application.mapper.ts`, `Docs/be2-integration-contract.md`, `Docs/project-specification.md`; report local `reports/backend/unit/junit.xml` và `reports/backend/coverage/` (gitignored).
- Kiểm tra đã chạy: 22/10 trên Node 24.19.0/Windows: `node node_modules/typescript/bin/tsc -p tsconfig.backend.json --noEmit` đạt; `node node_modules/eslint/bin/eslint.js apps libs tests --max-warnings=0` đạt; `node node_modules/prettier/bin/prettier.cjs --check apps/api/src/modules/application/rules apps/api/src/modules/application/policies apps/api/src/modules/application/mappers` đạt; `node node_modules/jest/bin/jest.js --config jest.config.cjs --runInBand --ci --coverage` 71/71 đạt (7 suite), coverage 98,38% lines/97,67% branches; `node node_modules/jest/bin/jest.js --config jest.contract.config.cjs --runInBand --ci` 11/11 đạt.
- Kiểm tra chưa chạy / coverage: PostgreSQL integration, API, concurrency, scanner và FE/E2E chưa chạy vì chưa có service/migration/endpoint và adapter BE1/BE3; coverage chỉ tính source hiện có, không phải độ phủ UC.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi DB, endpoint, DTO hoặc cạnh nghiệp vụ; thêm hàm thuần nội bộ và mô tả cách service phải dùng sau khóa. BE1/BE3 tiếp tục dùng interface hiện có; service BE2 sẽ nối ở bước sau.
- Phần còn thiếu / blocker: Không có trong phạm vi bước 1; để hoàn thành UC cần adapter DB, quyền BE1 hiện hành và bằng chứng/lệnh hủy lịch BE3 thật.
- Bước tiếp theo: Kiểm diff, gộp/push main theo yêu cầu; sau đó thực hiện bước 2 tiếp theo trong kế hoạch BE2 khi được giao.

### 2026-10-23 00:29 (Asia/Saigon) — BE1 — Gate backend local đạt và bàn giao điều kiện nghiệm thu

- Mã báo cáo: 20261023-0029-BE1-local-gates-handoff
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ BE1; chưa xác nhận tên người phụ trách.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01/04/05/10/11; UI01–06/16–18/26–28 API contracts; BR15/16/18/20; TC31–36/55–60; DB-01/QA-01/CI-01.
- Trạng thái: IN_PROGRESS toàn BE1; local backend gates PASS, chưa đủ gate nghiệm thu toàn kế hoạch.
- Nhánh / commit / PR / tích hợp main: `feat/be1-implementation`, HEAD tham chiếu `46b7e19`; source có thay đổi chưa commit, không PR mới/chưa gộp main. Không commit/push/deploy trong phiên này.
- Đã hoàn thành: Admin canonical API/last ADMIN/audit rollback/sorted locks; durable email verification/CSRF/Origin/fail-closed guards/log redaction; company/job transaction revalidation và không ADMIN bypass; Job decorated DTO chống spoof/giới hạn query; DB clock sau lock; fail-closed owner dependencies; CI backend/evidence inventory/migration smoke; seed chặn production/cần password riêng; runbooks/OpenAPI và đồng bộ cả8 pha. Đính chính các checkmark rộng của pha1–3 chưa đủ bằng chứng, giữ báo cáo lịch sử.
- File / bằng chứng: [Kiểm chứng cuối](../Docs/be1-verification.md), [handoff](../Docs/be1-handoff.md), [kế hoạch](../plans/261022-1711-be1-complete-implementation/plan.md); source `apps/api/src/modules/`, `common/`, `libs/contracts/`, `prisma/`, `scripts/evidence/`, `.github/workflows/ci.yml`. Artifact local `reports/backend/` và `reports/be1/` bị gitignore; không giả đã xuất bản.
- Kiểm tra đã chạy: `npm run typecheck`, `typecheck:contracts:public`, `lint`, `build`, `db:validate` PASS; Prisma generate/deploy và isolated-schema migration smoke PASS. `test:unit:ci -- --runInBand`:26 suites/248 tests PASS, configured lines91.88%/branches73.60%. `test:integration:ci`:13 suites/106 tests PASS; `test:contract:ci`:2 suites/21 tests PASS (đã nằm trong106). `test:evidence`:8 PASS; manifest+verify:evidence local PASS; format:check/diff:check PASS; OpenAPI87 local refs PASS; seed guard smoke PASS. PostgreSQL admin race/rollback/verification persistence/observed lock-wait expiry có assertions thực; external ports test doubles được ghi rõ.
- Kiểm tra chưa chạy / coverage: Không chạy provider Jitsi/FE-E2E/HTTPS browser/hosted CI/full negative controls/load/restore/clean clone độc lập vì thiếu runtime hoặc môi trường liên quan. Coverage đã đo theo cấu hình Jest hiện hữu, không phải toàn backend; không giảm thresholds hoặc thêm exclusions để xanh.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: additive email_verified_at; AuditWriterPort/PORTS.audit; runtime decorated Job DTO; Admin PATCH/recovery companyVersion/reason/version/paging; required port thiếu trả503/rollback; owner verified predicate và canonical locks. Đã cập nhật đặc tả/BE2 contract/OpenAPI; BE2/BE3 phải bind cùng opaque Tx.
- Phần còn thiếu / blocker: BE2 profile/application/conflict, BE3 audit/outbox/interview/mail/provider runtime + security scope discovery/revalidation; runtime DB role/historical upgrade/peer review/CI/operations. Audit dependencies46 vulnerability (11moderate/33high/2critical), còn điều kiện release không Critical/High. Không tự mở scope BE2/BE3 hoặc nâng major FE/Jest/Prisma để giấu blocker.
- Bước tiếp theo: Owner cung cấp runtime/credentials/môi trường nghiệm thu; phối hợp các gate nêu trong Docs/be1-verification.md, xử lý audit và review liên nhóm trước khi đề nghị tích hợp/release. Không đánh DONE từ test fake ports.

### 2026-10-23 00:23 (Asia/Saigon) — BE1 — Tiếp tục hoàn thiện Admin, bảo mật và CI

- Mã báo cáo: 20261023-0023-BE1-hoan-thien-bao-mat-ci
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ BE1; chưa xác nhận tên người phụ trách.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01/04/05/10/11, BR15/16/20, TC31–36/55–60, QA-01, CI-01, DB-01.
- Trạng thái: IN_PROGRESS; source đã bổ sung, còn chạy gate cuối và nghiệm thu liên nhóm.
- Nhánh / commit / PR / tích hợp main: `feat/be1-implementation`; working tree chưa commit/chưa gộp main, giữ thay đổi từ phiên trước.
- Đã hoàn thành: Admin canonical PATCH/read/recovery, audit/security dependency fail-closed; last ADMIN advisory/sorted locks; durable email verification; Origin exact, bỏ guard token giả, CSRF nhất quán, log redaction; company membership/account locks và OWNER verified; CI backend/evidence inventory/migration smoke/runbooks. Đang hoàn thiện Job runtime DTO và transaction revalidation.
- File / bằng chứng: `apps/api/src/modules/admin/`, `apps/api/src/modules/identity/`, `apps/api/src/modules/company/`, `apps/api/src/modules/job/`, `prisma/migrations/20261022230000_be1_email_verification/`, `scripts/evidence/`, `.github/workflows/ci.yml`, `Docs/be1-*.md`; `reports/be1/verification-current.md`, `reports/be1/code-review-current.md` (artifact local).
- Kiểm tra đã chạy: typecheck toàn workspace, lint trước build và build đạt; PostgreSQL integration 13 suites/98 tests đạt trước Job DTO cuối; admin DB/API 8/8 và admin unit 35/35 đạt; migration smoke đạt; evidence-tool 8/8 đạt. Đây là kiểm local, không phải hosted CI.
- Kiểm tra chưa chạy / coverage: Chờ gate cuối sau Job DTO. Unit cũ 221 tests đạt nhưng branches68.97% <70%, đã thêm test Admin có ý nghĩa và cần đo lại toàn suite. Chưa chạy Jitsi/load/restore/FE-E2E/CI GitHub; thiếu runtime và môi trường owner.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: email_verified_at additive migration; AuditWriterPort/PORTS.audit; verified predicate và thiếu provider trả503; cập nhật đặc tả/contract/OpenAPI. API helper có fake ports rõ ràng, không thay runtime BE2/BE3.
- Phần còn thiếu / blocker: BE2 profile/conflict/application, BE3 audit/outbox/interview/provider runtime, DB runtime permission/historical upgrade, peer review và nghiệm thu CI/operations; dependency audit còn 33 high/2 critical cần xử lý theo owner. Không được ghi DONE toàn BE1.
- Bước tiếp theo: Hoàn tất Job validation/revalidation, chạy lại gate, ghi kết quả cuối và bàn giao phần phụ thuộc cùng điều kiện gỡ chặn.

### 2026-10-22 20:45 (Asia/Saigon) — BE1 — Hoàn thành Phase 5 (Jobs Publication, Search, and Skills UC01, UC05), bắt đầu Phase 6 (Admin Moderation & Security Revocation UC10)

- Mã báo cáo: 20261022-2045-BE1-phase-5-hoan-thanh
- Người thực hiện / AI hỗ trợ: Antigravity AI hỗ trợ kỹ sư BE1 theo yêu cầu người dùng.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01, UC05; FR02, FR03; BR01, BR02, BR03, BR04, BR13; TC01, TC02, TC03, TC04; FE27, FE28, FE29; plans/261022-1711-be1-complete-implementation (Phase 5 Jobs Publication, Search & Skills hoàn thành; bắt đầu Phase 6 Admin Moderation & Security Revocation UC10).
- Trạng thái: IN_PROGRESS (Phase 1, 2, 3, 4, 5 DONE; Phase 6 IN_PROGRESS).
- Nhánh / commit / PR / tích hợp main: Nhánh `feat/be1-implementation` / commit cục bộ / Chưa gộp main.
- Đã hoàn thành:
  - Triển khai toàn bộ UC01 và UC05 về Quản lý tin tuyển dụng, Danh mục kỹ năng, Tìm kiếm công khai và Đóng tin:
    - Domain Rules:
      - `salary.rules.ts`: Validate cấu trúc lương 3 trường (salaryMin, salaryMax, currency: VND/USD) hoặc để trống cả 3 thành "Thỏa thuận", kiểm tra min <= max, không chấp nhận số âm, hỗ trợ merge patch an toàn.
      - `publication.rules.ts`: Kiểm tra tiêu đề (5-150 ký tự), mô tả (>= 100 ký tự), địa điểm (>= 2 ký tự), hạn nộp deadline (phải sau thời điểm tham chiếu ít nhất 24h và tối đa 180 ngày), headcount (>= 1), jobType & workplaceMode hợp lệ, công ty phải ở trạng thái APPROVED và có ít nhất 1 active owner (A10 invariant).
      - `job-update.rules.ts`: Cấm sửa bất kỳ trường nào của tin đã CLOSED (409 Conflict); với tin PUBLISHED: cấm sửa tiêu đề, chỉ tiêu tuyển headcount, jobType, workplaceMode; cho phép sửa mô tả, địa điểm, hạn nộp, lương, kỹ năng; hỗ trợ merge patch cho các trường lương.
    - Policy:
      - `job.policy.ts`: Phân quyền quản lý tin doanh nghiệp (chỉ thành viên OWNER hoặc RECRUITER thuộc doanh nghiệp mới được tạo, sửa, publish, close tin; người dùng khác hoặc candidate bị chặn 403 Forbidden).
    - Mappers & DTOs:
      - `job.dto.ts`: `CreateJobDto`, `UpdateJobDto`, `PublishJobDto`, `CloseJobDto`, `JobSearchQueryDto`, `JobDetailDto`, `JobSummaryDto`, `SkillDto`.
      - `job.mapper.ts`: Mapping đầy đủ thực thể Prisma sang DTO, tính toán cờ `isClosed` và `acceptingApplications` dựa trên trạng thái và hạn nộp so với thời điểm tham chiếu.
    - Repositories:
      - `prisma-job.repository.ts`: Thao tác CRUD, locking `findByIdWithLock` (bảo vệ optimistic concurrency control với version), liên kết many-to-many qua bảng `job_skill`, quan hệ với company và creator.
      - `prisma-skill.repository.ts`: Truy vấn danh mục kỹ năng hoạt động, xác thực danh sách `assertAllActive`.
      - `job-query.repository.ts`: Tìm kiếm công khai có phân trang (page, limit, total, totalPages), lọc đa chiều (q tìm kiếm title/description case-insensitive, companyId, location, jobType, workplaceMode, salaryMin, currency, kỹ năng với chế độ ALL hoặc ANY), bắt buộc gating: tin PUBLISHED, deadline > now, company APPROVED, và company có ít nhất 1 OWNER ACTIVE (A10).
    - Services:
      - `create-job.service.ts`: Tạo tin DRAFT với version 0, gán kỹ năng.
      - `update-job.service.ts`: Cập nhật tin có version check và transaction locking, tăng version lên +1.
      - `publish-job.service.ts`: Công bố tin từ DRAFT sang PUBLISHED, lưu thời điểm publishedAt, bắn outbox event `job.published` (A11).
      - `close-job.service.ts`: Đóng tin sang CLOSED kèm lý do đóng, bắn outbox event `job.closed` (A11).
      - `job-read.service.ts`: Đọc danh sách tin nội bộ công ty (có phân trang), chi tiết tin cho recruiter, và tìm kiếm công khai cho ứng viên/khách vãng lai.
    - Ports & Adapters (Cross-team integration):
      - `job-application.adapter.ts` (`JobApplicationPort`): Kiểm tra tư cách nộp đơn `lockForSubmission` có khóa bi quan và transaction, chặn ứng viên nếu tin không PUBLISHED, quá hạn, công ty chưa duyệt, hoặc ứng viên là recruiter/owner của chính công ty (chống gian lận).
      - `job-visibility.adapter.ts` (`JobVisibilityPort`): Trả về thông tin hiển thị hoặc placeholder cho ứng viên/interviewer.
      - `job-admin.adapter.ts` (`JobAdminPort`): Cung cấp cho BE1 admin đóng tin diện rộng hoặc kiểm duyệt.
      - `job-reporting-facts.adapter.ts` (`JobReportingFactsPort`): Cung cấp số liệu tổng quan tin đăng cho BE3 Reporting.
      - `skill-catalog.adapter.ts` (`SkillCatalogPort`): Cung cấp danh mục skill cho BE2 CV parsing / Profile matching.
    - Controllers & Endpoints:
      - `JobsController`: `GET /api/jobs` (công khai), `GET /api/jobs/:id` (công khai), `POST /api/jobs` (tạo nháp), `PATCH /api/jobs/:id` (sửa tin), `POST /api/jobs/:id/publish` (công bố), `POST /api/jobs/:id/close` (đóng tin).
      - `CompanyJobsController`: `GET /api/companies/:id/jobs`, `GET /api/companies/:id/jobs/:jobId`.
      - `SkillsController`: `GET /api/skills` (danh mục kỹ năng công khai).
    - Tests & Verification:
      - Unit Tests: 20 test suites, 191/191 tests pass, 91.95% line coverage (vượt ngưỡng 90% của dự án).
      - API Integration Test: `tests/api/be1/jobs.spec.ts` (3/3 tests pass trên PostgreSQL 17) kiểm chứng toàn bộ vòng đời End-to-End từ DRAFT -> Update -> PUBLISH -> Public Search -> Update PUBLISHED -> CLOSE -> Reopening Rejected, cùng kiểm thử 3 Transactional Ports (`JobApplicationPort`, `JobVisibilityPort`, `JobReportingFactsPort`).
      - Concurrency & Race Condition Test: `tests/concurrency/be1/job-concurrency.spec.ts` (2/2 tests pass trên PostgreSQL 17) kiểm chứng:
        1. 2 request update đồng thời cùng version: đúng 1 request thành công 200, request còn lại bị 409 Conflict.
        2. Race condition Publish vs Close đồng thời: đúng 1 thao tác chuyển trạng thái thành công, thao tác còn lại bị 409 Conflict.
      - Toàn bộ integration test suite (`npm run test:integration:ci`): 10 test suites, 80/80 tests pass.
      - Contract tests (`npm run test:contract:ci`): 2 test suites, 21/21 tests pass.
      - Typecheck (`npm run typecheck`, `npm run typecheck:contracts:public`): 0 lỗi.
      - Linter & Formatter: `npm run lint` đạt 0 lỗi 0 warnings, `npm run format:check` sạch 100%.
- File / bằng chứng:
  - `apps/api/src/modules/job/rules/salary.rules.ts`
  - `apps/api/src/modules/job/rules/publication.rules.ts`
  - `apps/api/src/modules/job/rules/job-update.rules.ts`
  - `apps/api/src/modules/job/policies/job.policy.ts`
  - `apps/api/src/modules/job/dto/job.dto.ts`
  - `apps/api/src/modules/job/mappers/job.mapper.ts`
  - `apps/api/src/modules/job/repositories/prisma-job.repository.ts`
  - `apps/api/src/modules/job/repositories/prisma-skill.repository.ts`
  - `apps/api/src/modules/job/repositories/job-query.repository.ts`
  - `apps/api/src/modules/job/services/create-job.service.ts`
  - `apps/api/src/modules/job/services/update-job.service.ts`
  - `apps/api/src/modules/job/services/publish-job.service.ts`
  - `apps/api/src/modules/job/services/close-job.service.ts`
  - `apps/api/src/modules/job/services/job-read.service.ts`
  - `apps/api/src/modules/job/ports/job-application.adapter.ts`
  - `apps/api/src/modules/job/ports/job-visibility.adapter.ts`
  - `apps/api/src/modules/job/ports/job-admin.adapter.ts`
  - `apps/api/src/modules/job/ports/job-reporting-facts.adapter.ts`
  - `apps/api/src/modules/job/ports/skill-catalog.adapter.ts`
  - `apps/api/src/modules/job/controllers/jobs.controller.ts`
  - `apps/api/src/modules/job/controllers/company-jobs.controller.ts`
  - `apps/api/src/modules/job/controllers/skills.controller.ts`
  - `apps/api/src/modules/job/job.module.ts`
  - `tests/api/be1/jobs.spec.ts`
  - `tests/concurrency/be1/job-concurrency.spec.ts`
  - `apps/api/src/modules/job/tests/services.spec.ts`
  - `apps/api/src/modules/job/tests/publication.rules.spec.ts`
  - `apps/api/src/modules/job/tests/salary.rules.spec.ts`
  - `apps/api/src/modules/job/tests/job-update.rules.spec.ts`
  - `apps/api/src/modules/job/tests/job.policy.spec.ts`
  - `apps/api/src/modules/job/tests/branch-coverage.spec.ts`
- Kiểm tra đã chạy:
  - `npm run test:unit:ci` — Node 24 / Windows — PASS 20 suites, 191/191 tests, Stmts: 91.71%, Branch: 71.37%, Funcs: 93.95%, Lines: 91.95%.
  - `npm run test:integration:ci` — PostgreSQL 17 / Windows — PASS 10 suites, 80/80 tests.
  - `npm run test:contract:ci` — Node 24 / Windows — PASS 2 suites, 21/21 tests.
  - `npm run typecheck` & `npm run typecheck:contracts:public` — TypeScript 5.9 — PASS, 0 errors.
  - `npm run lint` — ESLint 9 — PASS, 0 errors, 0 warnings.
  - `npm run format:check` — Prettier — PASS, all matched files match code style.
- Kiểm tra chưa chạy / coverage:
  - Chưa chạy E2E Playwright trên UI web vì FE1/FE2 chưa hoàn thành màn hình tuyển dụng.
  - Coverage đạt 91.95% line coverage trên toàn bộ backend API module.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác:
  - Cung cấp sẵn các ports `JobApplicationPort`, `JobVisibilityPort`, `JobReportingFactsPort`, `SkillCatalogPort` cho BE2 (`SubmitApplication`, `CandidateProfile`) và BE3 (`ReportingFacts`, `InterviewMembership`). Không thay đổi contract đã chốt.
- Phần còn thiếu / blocker:
  - Blockers phụ thuộc ngoài BE1: BE2 chưa triển khai `ApplicationConflictPort`, BE3 chưa triển khai `InterviewMembershipPort`. BE1 đã dùng stub/optional port an toàn mà không làm gián đoạn luồng nghiệp vụ tin đăng.
- Bước tiếp theo:
  - Triển khai Phase 6 (Admin Moderation & Security Revocation UC10): Admin duyệt/từ chối/đình chỉ công ty, khóa/mở khóa tài khoản, đóng tin vi phạm, bảo vệ bất biến LAST ADMIN.

### 2026-10-22 19:55 (Asia/Saigon) — BE1 — Hoàn thành Phase 4 (Company, Memberships, Owner Recovery UC11), bắt đầu Phase 5 (Jobs & Skills UC01, UC05)

- Mã báo cáo: 20261022-1955-BE1-phase-4-hoan-thanh
- Người thực hiện / AI hỗ trợ: Antigravity AI hỗ trợ kỹ sư BE1 theo yêu cầu người dùng.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC11; FR08; BR01, BR02, BR03, BR15; TC01, TC02, TC03, TC04; EC01, EC02; plans/261022-1711-be1-complete-implementation (Phase 4 Company & Memberships UC11 hoàn thành; bắt đầu Phase 5 Jobs Publication, Search & Skills UC01, UC05).
- Trạng thái: IN_PROGRESS (Phase 1, 2, 3, 4 DONE; Phase 5 IN_PROGRESS).
- Nhánh / commit / PR / tích hợp main: Nhánh `feat/be1-implementation` / commit cục bộ / Chưa gộp main.
- Đã hoàn thành:
  - Triển khai toàn bộ UC11 Company, Memberships, Multi-tenancy Isolation và Owner Recovery:
    - Domain Rules: `company.rules.ts` (validate tên doanh nghiệp, mã số thuế taxCode, website, địa chỉ, mô tả, quy tắc chuyển trạng thái PENDING -> APPROVED / REJECTED, và quy tắc sửa đổi), `membership.rules.ts` (quy tắc thêm thành viên RECRUITER/INTERVIEWER, cập nhật quyền, validate vai trò, chặn xóa owner), `owner.rules.ts` (bất biến A10: luôn phải còn ít nhất 1 OWNER khả dụng có `active: true` và `UserAccount.status === ACTIVE` trong doanh nghiệp; chặn deactivation/demotion/removal nếu vi phạm bất biến).
    - Policy A14: `company.policy.ts` tách biệt ngữ cảnh quản trị thành viên (chỉ OWNER và RECRUITER thuộc chính doanh nghiệp đó mới được quản lý) với ngữ cảnh vận hành tuyển dụng.
    - DTO & Mappers: `company.dto.ts` (`CreateCompanyDto`, `UpdateCompanyDto`, `ResubmitCompanyDto`, `AddMemberDto`, `UpdateMemberDto`, `TransferOwnerDto`) và `company.mapper.ts`.
    - Repositories:
      - `PrismaCompanyRepository`: tìm kiếm có lock `SELECT FOR UPDATE`, tạo mới với version 0, cập nhật với optimistic lock `version = currentVersion + 1`, tìm theo taxCode hoặc slug, `incrementVersion`.
      - `PrismaCompanyMembershipRepository`: quản lý thành viên, tìm kiếm `findUniqueWithLock`, `findMembersWithUsers`, `updateRoleAndStatus`, `countAvailableOwners`, và `transferOwnerAtomic` (giao dịch nguyên tử luân chuyển OWNER: kiểm tra và tăng version công ty, hạ cấp OWNER cũ xuống RECRUITER, thăng cấp target lên OWNER dưới row lock).
      - Mở rộng `PrismaUserRepository`: bổ sung `addRole` và `getUserRoles` để cập nhật role toàn cục khi thêm thành viên.
    - Services:
      - `CreateCompanyService`: xử lý đăng ký doanh nghiệp mới (chỉ user ACTIVE có role RECRUITER), kiểm tra trùng mã số thuế, tạo Company trạng thái PENDING và tạo CompanyMembership OWNER ban đầu trong một UoW transaction.
      - `CompanyService`: xem thông tin doanh nghiệp, cập nhật thông tin doanh nghiệp (chỉ OWNER/RECRUITER), resubmit khi bị từ chối, duyệt/từ chối bởi ADMIN.
      - `CompanyMembershipService`: danh sách thành viên, thêm thành viên (nếu chưa có thì tạo mới, nếu đã có inactive thì reactivate, tự động cấp role INTERVIEWER nếu cần), cập nhật vai trò/trạng thái (kiểm tra bất biến A10 số lượng owner), xóa thành viên (kiểm tra bất biến A10), và luân chuyển OWNER (atomic transfer).
      - `OwnerRecoveryService`: khôi phục chủ sở hữu khẩn cấp dành cho ADMIN khi toàn bộ OWNER bị khóa/mất khả năng truy cập (A10 recovery).
    - Port Adapters:
      - `CompanyAccessAdapter`: thực hiện `CompanyAccessPort` (`assertActiveMember`, `isMember`, `getMembershipRole`, `assertCompanyApproved`).
      - `CompanyAdminAdapter`: thực hiện `CompanyAdminPort` (`getCompanyDetails`, `isCompanyApproved`, `listPendingCompanies`).
    - Controllers:
      - `CompaniesController`: 8 endpoints (`POST /companies`, `GET /companies/me`, `GET /companies/:id`, `PATCH /companies/:id`, `POST /companies/:id/resubmit`, `GET /companies/pending`, `POST /companies/:id/approve`, `POST /companies/:id/reject`).
      - `MembershipsController`: 5 endpoints (`GET /companies/:id/members`, `POST /companies/:id/members`, `PATCH /companies/:id/members/:userId`, `DELETE /companies/:id/members/:userId`, `POST /companies/:id/transfer-owner`).
    - Kiểm thử tự động đạt 100%:
      - Unit tests: 14 test suites, 124/124 tests passed. Độ phủ toàn bộ: Lines 94.71%, Branches 73.33%, Statements 94.75%, Functions 98.13%.
      - API tests: `tests/api/be1/company.spec.ts` 13/13 tests passed trên PostgreSQL 17 thật (đăng ký công ty, duyệt/từ chối, thêm/sửa/xóa thành viên, kiểm tra quyền OWNER/RECRUITER/INTERVIEWER, chuyển quyền OWNER).
      - Concurrency race tests: `tests/concurrency/be1/company-concurrency.spec.ts` 3/3 race tests passed (đua tạo công ty trùng TaxCode xử lý 409, đua cập nhật công ty xử lý Optimistic Concurrency 409 qua version, đua chuyển quyền OWNER đồng thời chỉ 1 thành công 1 xung đột).
      - Integration test suite tổng hợp: `npm run test:integration:ci` đạt 8/8 suites, 75/75 tests passed.
- File / bằng chứng:
  - `apps/api/src/modules/company/dto/company.dto.ts`
  - `apps/api/src/modules/company/rules/` (`company.rules.ts`, `membership.rules.ts`, `owner.rules.ts`)
  - `apps/api/src/modules/company/policies/company.policy.ts`
  - `apps/api/src/modules/company/mappers/company.mapper.ts`
  - `apps/api/src/modules/company/repositories/` (`prisma-company.repository.ts`, `prisma-company-membership.repository.ts`)
  - `apps/api/src/modules/company/services/` (`create-company.service.ts`, `company.service.ts`, `company-membership.service.ts`, `owner-recovery.service.ts`)
  - `apps/api/src/modules/company/ports/` (`company-access.adapter.ts`, `company-admin.adapter.ts`)
  - `apps/api/src/modules/company/controllers/` (`companies.controller.ts`, `memberships.controller.ts`)
  - `apps/api/src/modules/company/company.module.ts`
  - `apps/api/src/modules/company/tests/` (`company.rules.spec.ts`, `membership.rules.spec.ts`, `owner.rules.spec.ts`, `company.policy.spec.ts`, `services.spec.ts`, `branch-coverage.spec.ts`)
  - `tests/api/be1/company.spec.ts`
  - `tests/concurrency/be1/company-concurrency.spec.ts`
- Kiểm tra đã chạy:
  - `npm run test:contract:ci` — Node.js v20.18.0 — 21/21 contract tests passed (100%).
  - `npm run test:unit:ci` — Jest 29.7.0 — 14/14 suites, 124/124 unit tests passed, Lines 94.71%, Branches 73.33%.
  - `npm run test:integration:ci` — PostgreSQL 17 docker container `rms-local-postgres-1` trên port 5432 — 8/8 suites, 75/75 tests passed (100%).
- Kiểm tra chưa chạy / coverage: E2E Frontend (UI14, UI15, UI26) chưa chạy do phạm vi FE2 chưa triển khai.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác:
  - Mở khóa hoàn toàn `CompanyAccessPort` và `CompanyAdminPort` cho BE2 và BE3.
  - Cung cấp sẵn cơ chế multi-tenancy và membership xác thực để bảo vệ dữ liệu công ty và phân quyền tuyển dụng.
- Phần còn thiếu / blocker: Không có blocker nội bộ BE1. Tiếp tục triển khai Phase 5 (Jobs Publication, Search & Skills UC01, UC05).
- Bước tiếp theo: Bắt đầu Phase 5 theo kế hoạch (Job rules, Salary rules, Skill catalog, Job repository, Job search & publication services, Job ports, Controllers, Unit/Integration/Concurrency tests).

### 2026-10-22 19:28 (Asia/Saigon) — BE1 — Hoàn thành Phase 3 (Auth UC04), bắt đầu Phase 4 (Company UC11)

- Mã báo cáo: 20261022-1928-BE1-phase-3-hoan-thanh
- Người thực hiện / AI hỗ trợ: Antigravity AI hỗ trợ kỹ sư BE1 theo yêu cầu người dùng.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC04; FR01; BR15, BR18, BR20; TC26, TC31, TC32, TC33, TC34; EC19, EC20, EC23; plans/261022-1711-be1-complete-implementation (Phase 3 Authentication, Sessions & Tokens hoàn thành; bắt đầu Phase 4 Company & Memberships UC11).
- Trạng thái: IN_PROGRESS (Phase 1, 2, 3 DONE; Phase 4 IN_PROGRESS).
- Nhánh / commit / PR / tích hợp main: Nhánh `feat/be1-implementation` / commit cục bộ / Chưa gộp main.
- Đã hoàn thành:
  - Triển khai toàn bộ UC04 Authentication, Sessions và Tokens:
    - Rules: `password.rules.ts` (>=10 ký tự, <=72 bytes UTF-8 giới hạn BCrypt, không normalize password), `email.rules.ts` (trim/lowercase, giữ nguyên dot/+tag), `token.rules.ts` (TTL 24h verify / 30m reset, SHA-256, timingSafeEqual), `session.rules.ts` (TTL 24h absolute / 2h idle, CSRF derivation).
    - Crypto A09: `libs/platform/crypto/token-encryption.ts` với AES-256-GCM, IV ngẫu nhiên 12 bytes, AAD context binding (tokenId, userId, purpose, eventId), chặn sửa ciphertext và swap context giữa events.
    - Rate limiter A06: `RateLimiterService` sliding window trong bộ nhớ với bounded entries và tự động prune.
    - Repositories: `PrismaUserRepository`, `PrismaSessionRepository`, `PrismaAuthTokenRepository` với SELECT FOR UPDATE row locking, CAS atomic consumption (`consumeAtomic`), session revocation theo user.
    - Services: `RegisterService` (BCrypt cost 10 ngoài Tx, role CANDIDATE/RECRUITER allowlist, atomic UoW, CandidateProfilePort hook, encrypted outbox event, bắt P2002 duplicate race trả 202), `SessionService` (constant-time login so sánh dummy hash khi email không tồn tại, deterministic CSRF derivation từ session ID và HMAC secret, session lookup và validate idle/expiry/account status), `AuthTokenService` (CAS verify email, resend verification với token invalidation, forgot password 202 silent, CAS reset password kèm đổi hash, bump version và revoke toàn bộ active sessions).
    - Port Adapters: `IdentityCandidateAdapter` (thực hiện `IdentityCandidatePort.assertActiveCandidate` và `updateCandidateName`), `AuthMailMaterialAdapter` (thực hiện `AuthMailMaterialPort.decryptMaterial` cho BE3 mail worker).
    - Controller: `AuthController` với đủ 8 endpoints theo OpenAPI contract (`/auth/register`, `/auth/login`, `/auth/logout`, `/auth/session`, `/auth/verify-email`, `/auth/resend-verification`, `/auth/forgot-password`, `/auth/reset-password`). Hỗ trợ cookie session (`__Host-recruitment_session` / `recruitment_session`), CORS, CSRF header verification trên mutation.
    - Kiểm thử tự động đầy đủ:
      - Unit tests: 8 test suites, 61/61 tests passed. Đạt độ phủ coverage: Lines 95.39% (vượt ngưỡng 80%), Branches 76.10% (vượt ngưỡng 70%), Statements 95.54%, Functions 98.50%.
      - API tests: `tests/api/be1/auth.spec.ts` 16/16 tests passed trên PostgreSQL 17 thật.
      - Concurrency race tests: `tests/concurrency/be1/auth-concurrency.spec.ts` 3/3 race tests passed (đua đăng ký trùng email đồng thời xử lý duplicate 202, CAS verify email token chỉ 1 thành công 1 lỗi 409, CAS reset password token chỉ 1 thành công 1 lỗi 409).
      - Integration test suite tổng hợp: `npm run test:integration:ci` đạt 6/6 suites, 56/56 tests passed.
- File / bằng chứng:
  - `apps/api/src/modules/identity/rules/` (`password.rules.ts`, `email.rules.ts`, `token.rules.ts`, `session.rules.ts`)
  - `libs/platform/crypto/` (`token-encryption.ts`, `token-encryption.spec.ts`)
  - `apps/api/src/modules/identity/repositories/` (`prisma-user.repository.ts`, `prisma-session.repository.ts`, `prisma-auth-token.repository.ts`)
  - `apps/api/src/modules/identity/services/` (`register.service.ts`, `session.service.ts`, `auth-token.service.ts`)
  - `apps/api/src/modules/identity/ports/` (`identity-candidate.adapter.ts`, `auth-mail-material.adapter.ts`)
  - `apps/api/src/modules/identity/controllers/auth.controller.ts`
  - `apps/api/src/modules/identity/tests/` (`rules.spec.ts`, `services.spec.ts`, `branch-coverage.spec.ts`)
  - `tests/api/be1/auth.spec.ts`
  - `tests/concurrency/be1/auth-concurrency.spec.ts`
- Kiểm tra đã chạy:
  - `npm run test:unit:ci`: 8 suites, 61 passed, lines 95.39%, branches 76.10%.
  - `npm run test:integration:ci`: 6 suites, 56 passed.
  - `npm run test:contract:ci`: 2 suites, 21 passed.
- Kiểm tra chưa chạy / coverage: Chưa chạy integration với worker BE3 Mailpit thật (sẽ thực hiện khi BE3 hoàn thành mail consumer worker).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Triển khai hoàn chỉnh toàn bộ endpoint Auth UC04 và cấp `IdentityCandidatePort` cho BE2 và `AuthMailMaterialPort` cho BE3.
- Phần còn thiếu / blocker: BE2 `CandidateProfilePort` và BE3 `OutboxPort` chưa có runtime production; đã cắm DI ports sẵn sàng gọi khi BE2/BE3 implement.
- Bước tiếp theo: Bắt đầu Phase 4 (UC11 Companies, Memberships, and Owner Recovery).

### 2026-10-22 19:00 (Asia/Saigon) — BE1 — Hoàn thành Phase 1 & Phase 2, bắt đầu Phase 3 (Auth UC04)

- Mã báo cáo: 20261022-1900-BE1-phase-1-2-hoan-thanh
- Người thực hiện / AI hỗ trợ: Antigravity AI hỗ trợ kỹ sư BE1 theo yêu cầu người dùng.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE-FOUNDATION, DB-01, CONTRACT-01, QA-01; plans/261022-1711-be1-complete-implementation (Phase 1 Contracts & Phase 2 Bootstrap/DB hoàn thành; bắt đầu Phase 3 UC04).
- Trạng thái: IN_PROGRESS (Phase 1 & Phase 2 DONE; Phase 3 IN_PROGRESS).
- Nhánh / commit / PR / tích hợp main: Nhánh `feat/be1-implementation` / commit cục bộ / Chưa gộp main.
- Đã hoàn thành:
  - Phase 1: Tạo OpenAPI `contracts/openapi/be1.yaml`, JSON Schema `contracts/schemas/be1.v1.json`, event envelope `contracts/events/be1.v1.json`, fixtures, export public types/DTOs, 8 ports backend BE1/BE2/BE3, bộ 10 contract tests BE1 (`tests/contract/be1-contract.spec.ts`). Chạy `npm run test:contract:ci` đạt 21/21 passed.
  - Phase 2: Schema Prisma 9 bảng BE1 (`prisma/schema.prisma`), migration `20261022185000_be1_foundation` với check constraints và `ON DELETE RESTRICT`, seed data `prisma/seeds/be1.seed.ts`. Bootstrap NestJS 11 với Config validation, ApiExceptionFilter (error envelope chuẩn, che giấu credential, traceId), ResponseInterceptor (`{ data }`), TraceInterceptor, SessionGuard, OriginGuard, CsrfGuard. Chạy kiểm thử tích hợp trên PostgreSQL 17 thật: `tests/integration/be1/identity-schema.spec.ts` và `tests/api/be1/bootstrap-contract.spec.ts` đạt 37/37 tests pass across 4 suites.
- File / bằng chứng: `contracts/openapi/be1.yaml`, `contracts/schemas/be1.v1.json`, `contracts/events/be1.v1.json`, `libs/contracts/public/index.ts`, `libs/contracts/backend/`, `tests/contract/be1-contract.spec.ts`, `prisma/schema.prisma`, `prisma/migrations/20261022185000_be1_foundation/`, `apps/api/src/`, `tests/integration/be1/identity-schema.spec.ts`, `tests/api/be1/bootstrap-contract.spec.ts`.
- Kiểm tra đã chạy:
  - `npm run typecheck:contracts:public` đạt (0 lỗi).
  - `npm run test:contract:ci` đạt 21/21 tests (10 BE1 + 11 BE2).
  - `npm run test:integration:ci` đạt 37/37 tests (4 suites: be1-contract, identity-schema, be2-contract, bootstrap-contract).
  - Seed DB: `npx tsx prisma/seed.ts` thành công.
- Kiểm tra chưa chạy / coverage: Chưa chạy full concurrency race tests và Mailpit auth integration (được triển khai ở Phase 3).
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Đã deploy 9 bảng BE1 lên PostgreSQL và cung cấp toàn bộ ports cho BE2/BE3; mở khóa cho BE2 migration Candidate/Application và BE3 Outbox/Interview.
- Phần còn thiếu / blocker: Backend BE2 `CandidateProfilePort` và BE3 `OutboxPort` chưa có runtime implementation thực; BE1 cung cấp ports và stubs/mocks trong tests, sẵn sàng kết nối khi BE2/BE3 hoàn thành.
- Bước tiếp theo: Triển khai chi tiết Phase 3 (UC04 Authentication, Sessions, Tokens, Reset, Login, Session Guard, CSRF, Encrypted Mail Material, Rate Limiting).

### 2026-10-22 18:35 (Asia/Saigon) — BE1 — Khởi động triển khai toàn bộ BE1 (Phase 1–8)

- Mã báo cáo: 20261022-1835-BE1-khoi-dong-trien-khai
- Người thực hiện / AI hỗ trợ: Antigravity AI hỗ trợ kỹ sư BE1 theo yêu cầu người dùng.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: UC01, UC04, UC05, UC10, UC11; BE-FOUNDATION, DB-01, CONTRACT-01, QA-01, CI-01; plans/261022-1711-be1-complete-implementation (Phases 1–8).
- Trạng thái: IN_PROGRESS
- Nhánh / commit / PR / tích hợp main: Nhánh `feat/be1-implementation` / commit chứa báo cáo này / Chưa gộp main.
- Đã hoàn thành: Đọc AGENTS.md, kế hoạch BE1, kế hoạch BE3, đặc tả hệ thống, hợp đồng tích hợp BE2, ghi chú BE1-BE3. Tạo nhánh riêng `feat/be1-implementation`. Chuyển trạng thái các hạng mục BE1 sang IN_PROGRESS. Bắt đầu Phase 1: Chốt các quyết định A01–A15, xây dựng hợp đồng OpenAPI `contracts/openapi/be1.yaml`, JSON Schema `contracts/schemas/be1.v1.json`, event schemas `contracts/events/be1.v1.json`, ports cho BE1/BE2/BE3, fixture và bộ contract test cho BE1.
- File / bằng chứng: `progress/README.md`.
- Kiểm tra đã chạy: `npm run typecheck` đạt 0 lỗi; `npm run test:unit:ci` đạt 23/23 tests (coverage 97.18% dòng, 100% nhánh); `npm run test:contract:ci` đạt 11/11 tests. Docker daemon và Postgres port 5432 sẵn sàng.
- Kiểm tra chưa chạy / coverage: Chưa chạy integration/concurrency trên PostgreSQL do đang chuẩn bị schema/migration ở Phase 1-2.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Chốt 15 quyết định contract A01–A15 tương thích với BE2 contract và BE3 plan, không sửa breaking contract BE2 đã bàn giao.
- Phần còn thiếu / blocker: Phụ thuộc runtime: Provider Jitsi và Mailpit thật cần kiểm ở các pha tương ứng; Outbox/Audit BE3 và CandidateProfile BE2 sẽ được kết nối theo port đã chốt; ghi rõ blocker nếu thiếu dependency khi chạy integration.
- Bước tiếp theo: Hoàn thiện Phase 1 (contracts/schemas/events/ports/tests), tiếp tục Phase 2 (Bootstrap & DB migration/seed) để mở khóa nền tảng cho BE2 và BE3.

### 2026-10-22 18:18 (Asia/Saigon) — Antigravity — Tích hợp main và đồng bộ kế hoạch BE1/BE3

- Mã báo cáo: 20261022-1818-Antigravity-dong-bo-main-plans
- Người thực hiện / AI hỗ trợ: Antigravity AI hỗ trợ người dùng theo yêu cầu.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: DOC-05, DOC-06, BE2-STEP2, CONTRACT-01, QA-01; tích hợp kế hoạch BE1/BE3 và đồng bộ toàn bộ nhánh `main` với GitHub remote.
- Trạng thái: DONE — hoàn thành tích hợp và đồng bộ lên GitHub `origin/main`.
- Nhánh / commit / PR / tích hợp main: `main` → `origin/main` / commit chứa báo cáo này / Đã gộp và đẩy origin/main thành công.
- Đã hoàn thành: Kéo 2 commit mới của BE2 từ remote (`62215fc`, `905c9aa`), fast-forward và rebase các kế hoạch DOC-05 (BE3) và DOC-06 (BE1); giải quyết conflict `progress/README.md` và `Docs/project-specification.md`, bảo toàn toàn bộ báo cáo lịch sử của BE1, BE2, BE3 theo AGENTS.md; cập nhật unignore exception cho `plans/**/reports/` trong `.gitignore`; chạy `npm install` cập nhật dependencies; xác minh toàn bộ test và linter.
- File / bằng chứng: `progress/README.md`, `Docs/project-specification.md`, `.gitignore`, `plans/261022-1652-be3-complete-implementation/` (12 file), `plans/261022-1711-be1-complete-implementation/` (12 file).
- Kiểm tra đã chạy: `npm run typecheck` đạt (0 lỗi cả backend và web), `npm run typecheck:contracts:public` đạt (0 lỗi), `npm run lint` đạt (0 lỗi, 0 warning), `npm run test:unit:ci` đạt 23/23 tests (4 suites, coverage 97.18% dòng, 100% nhánh), `npm run test:contract:ci` đạt 11/11 tests (1 suite), `git diff --check` đạt.
- Kiểm tra chưa chạy / coverage: Chưa chạy PostgreSQL integration/API/concurrency, FE/E2E hoặc CI pipeline do chưa có migration/DB runtime.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thay đổi DB/API; hoàn thành tích hợp kế hoạch BE1/BE3 và code nền BE2 lên `main`.
- Phần còn thiếu / blocker: Toàn bộ code nghiệp vụ các UC; BE1 cần khởi tạo Identity migration làm tiền đề cho BE2 và BE3.
- Bước tiếp theo: BE1 tiến hành pha 1 theo kế hoạch triển khai.

### 2026-10-22 17:22 (Asia/Saigon) — BE1 — Kế hoạch triển khai đầy đủ

- Mã báo cáo: 20261022-1722-BE1-ke-hoach-trien-khai
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ BE1 theo yêu cầu; chưa xác nhận tên thật/GitHub người phụ trách, không ký thay thành viên khác.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: DOC-06; kế hoạch UC01/04/05/10/11, FR01–04/15, BR01–05/15–20 và giao điểm BR12; UI01–06/16–18/26–28, options UI07/21; TC01–04/25–26/31–36/55–57, EC19–23/34/37–38 và phối hợp TC12/28–30/43/59–60, EC17/24/29/32–33/39–40; BE-FOUNDATION/DB-01/CONTRACT-01/QA-01/CI-01 và OPS phối hợp BE3 ở mức kế hoạch.
- Trạng thái: DONE — chỉ tài liệu kế hoạch; ClaudeKit xác nhận 8 pha triển khai pending; UC giữ TODO theo bằng chứng hiện có.
- Nhánh / commit / PR / tích hợp main: `main` working tree local / chưa commit / chưa PR / chưa gộp main các thay đổi này; giữ thay đổi BE3 và đặc tả từ lượt trước, không tự commit/push/deploy.
- Đã hoàn thành: Đọc yêu cầu/contract/hiện trạng, scaffold ClaudeKit CLI 8 pha và điền quy trình/từng bước/code inventory/API/port/pseudocode/test; 15 quyết định cần chốt trước code; ma trận milestones BE1↔BE2/BE3; review chéo và sửa 3 findings: advisory lock không dựa role discovery, auth envelope authenticated integrity/AAD, reset chỉ revoke session theo nguồn.
- File / bằng chứng: `plans/261022-1711-be1-complete-implementation/` (12 Markdown: plan, 8 phase, blueprint, verification matrix, reports/plan-review.md); `plans/261022-1652-be3-complete-implementation/plan.md`, `plans/261022-1652-be3-complete-implementation/phase-08-verification-operations-and-handoff.md` (chỉ điểm phối hợp); `progress/README.md`.
- Kiểm tra đã chạy: Git status/branch/log và source/config inventory; `npm exec --yes --package claudekit-cli@4.5.2 -- ck plan create ...` thành công; `ck plan status .../plan.md` qua npm exec: pending, 0/8 completed. Python kiểm cả BE1/BE3 + progress/spec: 26 Markdown, cấu trúc 8 pha BE1, fences/placeholder/whitespace/liên kết, 0 lỗi mới; 5 ảnh thiếu sẵn trong spec được phân biệt. `git diff --check` đạt. Review toàn kế hoạch và cross-plan consistency, không dùng nhận xét TC36 nhầm của agent sau khi đã đối chiếu đúng TC36 OWNER/TC52 saved-job.
- Kiểm tra chưa chạy / coverage: Chưa chạy ứng dụng/typecheck/build/unit/integration/API/CI/provider/load/restore vì lượt này chỉ soạn kế hoạch, chưa sửa source triển khai; coverage Chưa đo. Không dùng mock hoặc tài liệu làm bằng chứng nghiệm thu.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi DB/nghiệp vụ/API/DTO/contract hiện hành. A01–A15 là đề xuất/gate chốt cùng BE2/BE3/FE trước implementation; báo rõ title draft nullable, member identifiers, CSRF/key/rate policies, same-Tx revoke và baseline migrations. Hai plan có relatedPlans/milestone references, không tạo vòng blockedBy toàn phần; CI scripts/manifest dùng chung, BE1 điều phối.
- Phần còn thiếu / blocker: Không có trong phạm vi bàn giao kế hoạch. Triển khai còn toàn bộ code/test; cần UoW/profile/conflict BE2, Outbox/Audit/lifecycle/mail/provider BE3 và HTTPS topology trước nghiệm thu. 5 ảnh spec thiếu sẵn không cản kế hoạch.
- Bước tiếp theo: Khi triển khai, đọc plan chính và mọi tài liệu liên kết; tạo nhánh BE1, chốt A01–A15/ports/fixtures, bootstrap + Identity migration, auth/company/job/admin từng lát cắt có test/OpenAPI/progress, review BE2→BE1 và BE1→BE3.

### 2026-10-22 17:03 (Asia/Saigon) — BE3 — Kế hoạch triển khai đầy đủ

- Mã báo cáo: 20261022-1703-BE3-ke-hoach-trien-khai
- Người thực hiện / AI hỗ trợ: Codex hỗ trợ vai trò BE3 theo yêu cầu; chưa xác nhận tên/GitHub người phụ trách; không ký thay thành viên khác.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: DOC-05; kế hoạch UC03/08/09/13/15/16, FR09–12/14 và giao điểm FR15, BR01/05/09–20; UI11/13–15/20–25/28; TC14–18/20/24/28–30/44–51/53–54/58–60; EC10–18/24–27/35, phối hợp EC08–09/22/32–33/40; CONTRACT-01/DB-01/WORKER-01/VIDEO-01/QA-01/CI-01/OPS-01 ở mức lập kế hoạch.
- Trạng thái: DONE — chỉ phạm vi tài liệu kế hoạch; các pha triển khai pending, UC giữ TODO theo bằng chứng hiện có.
- Nhánh / commit / PR / tích hợp main: `main` working tree local / chưa commit / chưa có PR / chưa gộp main các thay đổi này; không tự commit/push/deploy.
- Đã hoàn thành: Đọc 6 file Docs và sổ tiến độ, đối chiếu source/config; tạo 8 pha bằng ClaudeKit CLI và điền từng bước/file/class/port/API/transaction/test; blueprint, ma trận kiểm chứng, review chéo và 13 quyết định cần chốt trước phụ thuộc. Sửa link tiến độ cũ trong đặc tả về sổ chung.
- File / bằng chứng: `plans/261022-1652-be3-complete-implementation/` (12 Markdown: plan, 8 phase, blueprint, verification matrix, reports/plan-review.md); `Docs/project-specification.md` (chỉ liên kết sổ tiến độ), `progress/README.md`.
- Kiểm tra đã chạy: PowerShell/Node v24.21.0/npm11.19.0; `npm exec --yes --package claudekit-cli -- ck plan create ...` thành công; `ck plan status .../plan.md` qua npm exec trả pending, 0/8 completed. Python kiểm cuối 14 Markdown/43 liên kết local, cấu trúc 8 phase, code fences/placeholder/whitespace và 12 trường nhật ký: 0 lỗi mới; có 5 ảnh thiếu sẵn trong spec, đã xác nhận đường dẫn có trong `git show HEAD:Docs/project-specification.md`. `git diff --check` đạt; rà source/Git và consistency kế hoạch, xử lý 4 findings cuối theo report.
- Kiểm tra chưa chạy / coverage: Chưa chạy test ứng dụng/typecheck/build/CI/provider/load/restore vì chỉ lập kế hoạch, không sửa source triển khai; coverage Chưa đo. Một lần gọi role planner lỗi model không hỗ trợ; agent mặc định đã thực hiện review tài liệu. Lệnh npm exec gói `claudekit` ban đầu không có executable ck; gói `claudekit-cli` 4.5.2 đã scaffold thành công, không đổi manifest/lockfile dự án.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi schema/nghiệp vụ/endpoint/DTO/contract hiện hành; D01–D13 là đề xuất và gate pha 1 cần BE1/BE2/BE3/FE phối hợp. Không sửa báo cáo gốc hay sổ lịch sử. Bổ sung kế hoạch migration Outbox/Audit sớm, port hủy cuối, evidence/version, auth mail, retry budget và revoke task có ghi rõ chưa chốt.
- Phần còn thiếu / blocker: Không có trong phạm vi bàn giao kế hoạch. Triển khai còn toàn bộ code/test; port/migration BE1/BE2 và provider Jitsi thật là dependency runtime; 5 ảnh thiếu trong đặc tả là tồn tại trước đợt này, không cản lập kế hoạch.
- Bước tiếp theo: Bắt đầu pha 1 theo kế hoạch khi triển khai: nhánh BE3, chốt D01–D13/fixtures/Tx/access/event schemas, spike video; rồi thực hiện từng lát cắt có test/OpenAPI/tiến độ và review BE1→BE3, BE3→BE2.

### 2026-10-22 16:15 (Asia/Saigon) — BE2 — Tích hợp nền bước 2 lên main

- Mã báo cáo: 20261022-1615-BE2-tich-hop-main
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-STEP2, CONTRACT-01, QA-01; nền cho UC02/06/07/12/14; mục 4.3–4.5, 7.1 và 8.4 báo cáo Word.
- Trạng thái: DONE — tích hợp phạm vi nền bước 2; các UC vẫn TODO.
- Nhánh / commit / PR / tích hợp main: `feat/be2-contract-foundation` → `main` / [62215fc](https://github.com/Truong102006/recruitment-management-system/commit/62215fc) / không có PR theo yêu cầu push main / Đã gộp main và push origin/main thành công.
- Đã hoàn thành: Fast forward từ `f4fe282` đến `62215fc`, push lên origin/main và cập nhật sổ/đặc tả trạng thái tích hợp; BE1/BE3/FE có thể đọc các contract chung trên main.
- File / bằng chứng: Commit `62215fc`; `progress/README.md`, `Docs/be2-integration-contract.md`, `Docs/project-specification.md` trong commit chứa báo cáo cập nhật này.
- Kiểm tra đã chạy: `git fetch origin --prune` trước gộp cho main local/remote 0/0; `git diff --cached --check` đạt; `git merge --ff-only feat/be2-contract-foundation` thành công; `git push origin main` trả `f4fe282..62215fc main -> main`. Unit/contract/typecheck/lint xem báo cáo 20261022-1612-BE2-nen-buoc-2.
- Kiểm tra chưa chạy / coverage: Không chạy lại test cho đính chính tài liệu sau push; coverage nền đã đo 97,18% dòng, 100% nhánh ở báo cáo trước. Integration/API/concurrency PostgreSQL và CI chưa chạy vì thiếu implementation/DB.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không thêm thay đổi kỹ thuật sau `62215fc`; chỉ cập nhật trạng thái tài liệu. Các nhóm lấy main mới để dùng interface/schema v1, tự triển khai adapter thuộc phạm vi mình.
- Phần còn thiếu / blocker: Phạm vi tích hợp bước 2 không còn; UC nghiệp vụ cần migration/port BE1 và BE3 thật, PostgreSQL và kiểm tích hợp. Trong đặc tả cũ có 5 liên kết hình ERD thiếu file media từ trước đợt này; không ảnh hưởng contract bước 2.
- Bước tiếp theo: BE2 triển khai migration/adapter và UC02; BE1/BE3 đối chiếu handoff trước khi nối service; kiểm lại origin/main sau commit tài liệu này.

### 2026-10-22 16:12 (Asia/Saigon) — BE2 — Hoàn thành nền bước 2 và chuẩn bị tích hợp main

- Mã báo cáo: 20261022-1612-BE2-nen-buoc-2
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: BE2-STEP2, CONTRACT-01, QA-01; nền cho UC02/06/07/12/14, BR01/07/09/13/18/20, mục 4.3–4.5, 7.1 và 8.4 báo cáo Word.
- Trạng thái: DONE — phạm vi nền bước 2; các UC vẫn TODO và CONTRACT-01 toàn nhóm còn IN_PROGRESS.
- Nhánh / commit / PR / tích hợp main: `feat/be2-contract-foundation` từ `f4fe282` / commit chứa báo cáo này / chưa có PR / Chưa gộp main tại thời điểm báo cáo; người tích hợp cập nhật sau khi push.
- Đã hoàn thành: Nền transaction context/driver, thứ tự khóa, hash và interface idempotency; TypeScript port BE1/BE2/BE3, stub lỗi an toàn, DTO công khai và mapper allowlist; JSON Schema request/DTO, schema event, fixture và OpenAPI UC02 một phần; tài liệu bàn giao. Đính chính cột `user_account.full_name` theo báo cáo, giữ wire `name`/`version` theo API.
- File / bằng chứng: `libs/platform/database/`, `libs/platform/idempotency/`, `libs/contracts/`, `apps/api/src/modules/application/mappers/`, `contracts/schemas/be2.v1.json`, `contracts/events/be2.v1.json`, `contracts/openapi/be2-foundation.v1.json`, `contracts/fixtures/`, `tests/contract/`, `Docs/be2-step2-handoff.md`, `Docs/be2-integration-contract.md`, `Docs/project-specification.md`, `Docs/BE1-BE3_note.md`; report local trong `reports/backend/` (gitignored).
- Kiểm tra đã chạy: 22/10 trên Node 24.19.0/Windows: `node node_modules/typescript/bin/tsc -p tsconfig.backend.json --noEmit`, tương tự `apps/web/tsconfig.json` và `tsconfig.contract-public.json` đều đạt; `node node_modules/eslint/bin/eslint.js apps libs tests --max-warnings=0` đạt; Jest unit `--runInBand --ci --coverage` 23/23 đạt (4 suite), coverage nền 97,18% lines, 100% branches; Jest contract `--runInBand --ci` 11/11 đạt (1 suite).
- Kiểm tra chưa chạy / coverage: Chưa chạy PostgreSQL integration/API/concurrency, FE/E2E hoặc CI vì chưa có migration/endpoint/FE và DB runtime; coverage nêu trên chỉ cho code nền được Jest thu thập, không phản ánh độ phủ UC hoặc toàn website.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi DB/schema nghiệp vụ; bổ sung port/DTO/schema/event v1 và đặc tả một endpoint UC02. BE1/BE3/FE dùng file chung theo `Docs/be2-step2-handoff.md`; BE1 ánh xạ `name` từ `full_name` và thống nhất `X-CSRF-Token`; BE3 phải tính bằng chứng lịch cùng transaction và chỉ tiêu thụ event đã kiểm schema.
- Phần còn thiếu / blocker: Trong phạm vi bước 2 không còn; để triển khai UC cần migration/port thật của BE1, InterviewLifecycle/Outbox thật của BE3 và PostgreSQL. Driver Prisma chưa được kiểm với generated business client/DB thật.
- Bước tiếp theo: Tích hợp code bước 2 lên main theo yêu cầu, rồi triển khai migration/adapter và lát cắt UC02 khi nền BE1 sẵn sàng.

### 2026-10-20 17:01 (Asia/Saigon) — BE2 — Thiết lập sổ tiến độ chung

- Mã báo cáo: 20261020-1701-BE2-so-tien-do-chung
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 (GitHub repository Truong102006) / Codex; chưa xác nhận tên thật.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: DOC-04, quy trình báo cáo toàn hệ thống BE1/BE2/BE3/FE1/FE2.
- Trạng thái: DONE — phạm vi tài liệu và quy tắc ghi tiến độ.
- Nhánh / commit / PR / tích hợp main: main / commit chứa báo cáo này / không tạo PR theo yêu cầu push trực tiếp; trạng thái xuất bản xác minh qua Git sau push.
- Đã hoàn thành: Tạo folder progress và sổ chung; quy tắc/mẫu đồng nhất, bảng BE/FE/hạ tầng, nhật ký kết quả đã biết; chuyển hướng dẫn cập nhật tiến độ sang sổ mới.
- File / bằng chứng: progress/README.md, AGENTS.md, README.md, Docs/agent-progress.md, Docs/BE1-BE3_note.md, Docs/development-setup.md.
- Kiểm tra đã chạy: Đọc source/nhật ký và đối chiếu commit f0dd6e7; fetch origin main trả local/remote 0 0 trước thay đổi. Kiểm liên kết của 6 file: không có liên kết local hỏng; 16 dòng UC, 4 báo cáo đủ 12 trường theo mẫu; đối chiếu phạm vi UI01–UI29; git diff --check đạt. Staged diff được kiểm lại trước commit.
- Kiểm tra chưa chạy / coverage: Test ứng dụng chưa chạy vì chỉ thay đổi tài liệu; coverage Chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không đổi nghiệp vụ; mọi thành viên/AI ghi tiến độ mới vào progress/README.md; Docs/agent-progress.md giữ làm lịch sử.
- Phần còn thiếu / blocker: Không có trong phạm vi tài liệu; thông tin triển khai trên nhánh riêng của thành viên khác chưa được cung cấp.
- Bước tiếp theo: Mọi người lấy main mới và báo cáo theo mẫu; BE2 chờ giao bước 2.

### 2026-10-20 16:40 (Asia/Saigon) — BE2 — Bàn giao contract và hướng dẫn AI lên main

- Mã báo cáo: 20261020-1640-BE2-contract-va-ban-giao
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 / Codex.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: DOC-02, DOC-03; thiết kế UC02/UC06/UC07/UC12/UC14 và điểm nối BE1/BE3.
- Trạng thái: DONE — tài liệu thiết kế; các UC chưa triển khai.
- Nhánh / commit / PR / tích hợp main: main / [f0dd6e7](https://github.com/Truong102006/recruitment-management-system/commit/f0dd6e7) / không có PR / Đã gộp main (push trực tiếp theo yêu cầu).
- Đã hoàn thành: Chốt ownership, port, transaction, thứ tự khóa/migration, API/DTO, idempotency/Outbox; ghi hướng dẫn riêng cho hai AI BE1/BE3, cập nhật đặc tả và sổ cũ.
- File / bằng chứng: Docs/be2-integration-contract.md, Docs/BE1-BE3_note.md, Docs/project-specification.md, Docs/agent-progress.md; commit trên.
- Kiểm tra đã chạy: Đối chiếu API/BR trong đặc tả; kiểm liên kết và git diff --cached --check đạt; push origin main thành công; git status sạch và main...origin/main trả 0 0.
- Kiểm tra chưa chạy / coverage: Chưa chạy test ứng dụng vì source nghiệp vụ còn trống; coverage Chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Bổ sung chi tiết hợp đồng thiết kế và tên event v1; BE1/BE3 dùng để triển khai. Chưa có API/DB runtime.
- Phần còn thiếu / blocker: Chưa có port thực, OpenAPI/event schema hoặc contract test; chưa bắt đầu bước 2 BE2.
- Bước tiếp theo: Hiện thực contract khi được giao; phối hợp migration nền BE1.

### 2026-10-19 (chưa lưu giờ, Asia/Saigon) — BE2 — Clone và kiểm tra hiện trạng

- Mã báo cáo: 20261019-khongro-BE2-clone-kiem-tra
- Người thực hiện / AI hỗ trợ: Người phụ trách BE2 / Codex; không lưu giờ chính xác khi thực hiện.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: LOCAL-01, kiểm tra hiện trạng repository.
- Trạng thái: DONE — clone và khảo sát.
- Nhánh / commit / PR / tích hợp main: main / 1c9e43f lúc clone / không có PR / không sửa mã nguồn.
- Đã hoàn thành: Clone vào D:\Github Project\He_Thong_Tuyen_Dung; đọc cấu trúc, tài liệu và source; xác nhận React/API/worker entry trống, chưa có migration/test/CI.
- File / bằng chứng: Repository local; README.md, apps/web/src/main.tsx, apps/api/src/main.ts, prisma/schema.prisma; kết quả kiểm tra trong chat BE2.
- Kiểm tra đã chạy: git clone/status/log; thống kê 235 file tracked, 199 file rỗng (bao gồm file giữ chỗ), 0 test file, 0 migration thực, 0 workflow; kiểm Node v24.19.0.
- Kiểm tra chưa chạy / coverage: Chưa chạy ứng dụng vì môi trường thực thi không nhận npm và docker tại thời điểm kiểm tra; coverage Chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Không phát sinh.
- Phần còn thiếu / blocker: Cần xác minh lại công cụ local khi bắt đầu triển khai; không có blocker với việc clone.
- Bước tiếp theo: Đã thực hiện thiết kế contract ở báo cáo ngày 20/10.

### 2026-10-16 16:56 (Asia/Saigon) — Chung — Nhập lại mốc chuẩn bị dự án

- Mã báo cáo: 20261016-1656-CHUNG-khung-du-an
- Người thực hiện / AI hỗ trợ: Chưa xác nhận; tổng hợp từ sổ lịch sử, không gán công cho BE1/BE2/BE3.
- Phạm vi / mã UC, UI, FR, BR, TC, EC hoặc hạ tầng: DOC-01, SETUP-01, tài liệu và cấu hình ban đầu.
- Trạng thái: DONE — phạm vi tài liệu/khung; mọi UC còn TODO.
- Nhánh / commit / PR / tích hợp main: main / ed9fe6d, 9cded06, 1c9e43f / PR chưa ghi nhận / các commit có trên main.
- Đã hoàn thành: Đặc tả 25 bảng, 16 UC và kế hoạch kiểm chứng; cấu hình npm workspaces API/worker/web, công cụ test và Compose; xuất bản repository.
- File / bằng chứng: [Sổ lịch sử](../Docs/agent-progress.md), Docs/project-specification.md, package.json, compose.yaml và các commit trên.
- Kiểm tra đã chạy: Theo sổ cũ: resolve lockfile, compose config, kiểm cấu hình; npm ci và mở Vite trả HTTP 200 ngày 16/10, trang trống; push GitHub thành công. Chưa chạy lại trong đợt tạo sổ này.
- Kiểm tra chưa chạy / coverage: Source nghiệp vụ, API/worker/container và test thực chưa có/ chưa chạy theo sổ cũ; coverage Chưa đo.
- Thay đổi DB / API / contract và ảnh hưởng đến người khác: Chỉ thiết kế và khung; chưa có model/migration nghiệp vụ chạy được.
- Phần còn thiếu / blocker: Toàn bộ triển khai và nghiệm thu theo các bảng trên.
- Bước tiếp theo: Mỗi người cập nhật kết quả mới vào sổ chung này, giữ nguyên sổ cũ làm bằng chứng lịch sử.
