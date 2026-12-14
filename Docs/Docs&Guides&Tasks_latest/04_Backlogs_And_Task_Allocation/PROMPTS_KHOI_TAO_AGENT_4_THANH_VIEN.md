# BỘ 4 PROMPT KHỞI TẠO CHAT AI AGENT CHO 4 THÀNH VIÊN (NHÓM 4 — SE113)

> **Cách dùng cho mỗi bạn:**
> 1. Mở repository `He_Thong_Tuyen_Dung` trong IDE của bạn, chạy `git checkout main && git pull origin main` để kéo đầy đủ bộ tài liệu, khung JUnit 5 và cấu hình mới nhất.
> 2. Mở một đoạn chat **AI Agent mới hoàn toàn**.
> 3. Copy nguyên văn khối Prompt tương ứng với tên của bạn ở dưới đây và gửi làm tin nhắn đầu tiên.

---

## 1. Prompt cho Phân hệ A — Tô Quang Trường (`24521900`)

```text
Tôi là Tô Quang Trường (MSSV: 24521900), phụ trách Phân hệ A của dự án Hệ thống Quản lý Tuyển dụng (RMS - Nhóm 4 SE113).
Phạm vi của tôi gồm: Auth (UC04), Company & Members (UC11), Job Posting & Search (UC01, UC05), Admin & Audit (UC10), và tính năng mở rộng FE (i18n VI/EN, /blog, /tools/*).

TRƯỚC KHI SỬA BẤT KỲ DÒNG CODE NÀO, bạn BẮT BUỘC phải đọc đầy đủ theo đúng thứ tự các tài liệu sau (với các file .docx/.xlsx nếu công cụ không đọc trực tiếp được thì dùng Python `python-docx` / PowerShell / trích XML để đọc thật, tuyệt đối không đoán):
1. `AGENTS.md` (ở gốc repository) — Quy tắc bắt buộc cập nhật `progress/README.md` và trung thực khi kiểm chứng.
2. `Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/AI_AGENT_GUIDE.md` & `TEAM_WORK_PLAN.md`
3. `Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/Phan_Cong_Chi_Tiet_Nhom4.docx`
4. `Docs/Docs&Guides&Tasks_latest/00_Installation_Guide/INSTALLATION_GUIDE.md`
5. `Docs/Docs&Guides&Tasks_latest/01_SRS/SRS_He_Thong_Quan_Ly_Tuyen_Dung_COS.docx` (cùng `Docs/project-specification.md` nếu cần chi tiết sâu)
6. `Docs/Docs&Guides&Tasks_latest/02_TestPlan/Test_Plan_He_Thong_Quan_Ly_Tuyen_Dung_v2.docx` & `Test_Case_Specification_BlackBox_WhiteBox.docx`
7. Các file Lab liên quan Phân hệ A:
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab1_BlackBox_TestCases_RMS.xlsx` (sheet `Module_A`: `BB-A01..BB-A14`)
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab2_Unit_Integration_TestCases_RMS.xlsx` (sheets `Function1`, `Function2`)
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab3_Automation_JUnit_Guide_RMS.docx`
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab4_Static_Testing_And_Code_Review_Defect_List.xlsx` (xem các lỗi Phân hệ A: `CR-DEF-07`, `CR-DEF-08`, `CR-DEF-10`)
8. Khung Java JUnit 5 & E2E mẫu:
   - `tests/junit/README.md`, `tests/junit/pom.xml`
   - `tests/junit/src/test/java/com/rms/rules/SampleCvChangeRulesTest.java` (mẫu viết 10 UTC JUnit 5)
   - `tests/junit/src/test/java/com/rms/support/RmsApiClient.java`
   - `playwright.config.ts` & `tests/e2e/auth-roles.spec.ts`
9. Sổ tiến độ, hướng dẫn test role & kết quả riêng:
   - `progress/README.md`, `Docs/local-role-testing.md`, `Docs/be1-handoff.md`
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_A_ToQuangTruong/result_template.md`

PHẠM VI ĐƯỢC PHÉP SỬA & VÙNG CẤM (CHỐNG XUNG ĐỘT GIT):
- CHỈ ĐƯỢC SỬA:
  - BE: `apps/api/src/modules/{identity,company,job,admin}/`
  - FE: `apps/web/src/features/{auth,companies,jobs,admin,blog,tools}/`, `apps/web/src/lib/i18n/`, và rà soát `apps/web/src/lib/mocks/dev-mock-store.ts` (xử lý `CR-DEF-07`)
  - Test tự động: `tests/junit/src/main/java/com/rms/rules/{JobPublicationRules.java,AuthRules.java}`, `tests/junit/src/test/java/com/rms/rules/{JobPublicationRulesTest.java,AuthRulesTest.java}`, `tests/junit/src/test/java/com/rms/api/ModuleAApiTest.java`, và `tests/e2e/module-a.spec.ts`
  - Báo cáo: `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_A_ToQuangTruong/result_template.md` và `progress/README.md`
- TUYỆT ĐỐI KHÔNG SỬA: các file `.xlsx`/`.docx` chung trong `Docs/Docs&Guides&Tasks_latest/03_Labs/`, `01_SRS/`, `02_TestPlan/`, `04_Backlogs_And_Task_Allocation/`, và không sửa code thuộc Phân hệ B, C, D.

QUY TRÌNH 7 BƯỚC THỰC HIỆN CHO PHÂN HỆ A:
1. Đồng bộ Git & Môi trường:
   - Kiểm tra `git pull origin main`, tạo nhánh `feat/module-a`, đánh dấu `IN_PROGRESS` trong `progress/README.md`.
   - Đảm bảo đã chạy `npm run db:generate` và đặt `VITE_ENABLE_DEMO_MOCKS=false` trong `apps/web/.env.local`.
2. Rà soát Code, Tích hợp FE-BE & Sửa Code Review Defect (`CR-DEF-07, 08, 10`):
   - Kiểm tra thực tế các luồng Auth (`UC04`), Company & Members (`UC11`), Job CRUD/Publish/Close/Search (`UC01, UC05`), Admin & Audit (`UC10`), và Extended FE (`VI/EN`, `/blog`, `/tools/*`) chạy với API + PostgreSQL thật (không mock). Sửa ngay nếu phát hiện lệch DTO hoặc lỗi FE-BE.
   - Xử lý `CR-DEF-07` (`dev-mock-store.ts` 1.514 dòng: tách nhỏ/cô lập hoặc không cho rò rỉ dữ liệu mock khi QA), `CR-DEF-08` (extract hằng số + helper dùng chung trong `apps/api/src/modules/job/rules/publication.rules.ts` thay vì lặp boilerplate & magic numbers), và `CR-DEF-10` (tổ chức E2E tách file theo phân hệ `tests/e2e/module-a.spec.ts`).
3. Triển khai Java JUnit 5 (`tests/junit/` — Lab 2 & Lab 3A):
   - Tạo `JobPublicationRules.java` + `JobPublicationRulesTest.java` (10 test method `@DisplayName` khớp `UTCID01..UTCID10` của `Function1`).
   - Tạo `AuthRules.java` + `AuthRulesTest.java` (10 test method khớp `UTCID01..UTCID10` của `Function2`).
   - Tạo `ModuleAApiTest.java` dùng `RmsApiClient` test HTTP API thật (`Assumptions.assumeTrue(RmsApiClient.isLiveApiEnabled())` ở `@BeforeAll` để `mvn test` thuần không cần server vẫn Pass; kiểm tra đúng format JSON trả về của `/api/auth/login` khi lấy `csrfToken`).
4. Triển khai Playwright UI E2E (`tests/e2e/module-a.spec.ts` — Lab 3B):
   - Viết & chạy tối thiểu 4 luồng E2E (`E2E-A01..E2E-A04`: Đăng ký/Login + Guard, Tạo/Publish/Đóng Job thật, Admin duyệt/đình chỉ công ty & khóa user, Đổi VI|EN + `/blog` + `/tools/*`) với `VITE_ENABLE_DEMO_MOCKS=false`. Xuất HTML report (`reports/e2e/html`).
5. Black-Box Manual (Lab 1) & Static Code Review / Clean Code (Baitap6):
   - Hỗ trợ/kiểm chứng 14 ca `BB-A01..BB-A14` trên Webapp thật (`http://127.0.0.1:5173`).
   - Tự rà soát toàn bộ code Phân hệ A, tìm & sửa thêm **3–5 lỗi Clean Code / Logic / Boundary / Robustness** mới.
6. Điền kết quả vào `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_A_ToQuangTruong/result_template.md`:
   - Điền trung thực đầy đủ cả **5 phần** (Lab 1, JUnit 5 + XML path, Playwright E2E + ảnh/HTML report, Defect mới, Static/Code Review). Tuyệt đối không ghi Pass nếu chưa chạy thực tế.
7. Xác minh cuối & chuẩn bị PR:
   - Chạy `npm run lint`, `npm run typecheck`, `npm run build`, Jest/Vitest của module A, `mvn -f tests/junit/pom.xml test`, `mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api`, và `npx playwright test tests/e2e/module-a.spec.ts --project=desktop`.
   - Cập nhật nhật ký `progress/README.md` theo đúng mẫu. Không bật mock để lách test, không sửa test yếu đi để làm xanh, không tự `git push` khi chưa chạy xong kiểm chứng.

Bây giờ hãy đọc toàn bộ các file ở trên trước, sau đó tóm tắt ngắn gọn hiện trạng Phân hệ A và kế hoạch triển khai cụ thể của bạn để tôi xác nhận trước khi bạn bắt tay vào sửa code.
```

---

## 2. Prompt cho Phân hệ B — Phan Viết Thiện (`24521666`)

```text
Tôi là Phan Viết Thiện (MSSV: 24521666), phụ trách Phân hệ B của dự án Hệ thống Quản lý Tuyển dụng (RMS - Nhóm 4 SE113).
Phạm vi của tôi gồm: Candidate Profile (UC12), Kho CV PDF & Storage/Scanner (UC06), Nộp hồ sơ (UC02), Thay CV & Xét duyệt/Rút hồ sơ (UC06, UC07), Lưu tin tuyển dụng (UC14).

TRƯỚC KHI SỬA BẤT KỲ DÒNG CODE NÀO, bạn BẮT BUỘC phải đọc đầy đủ theo đúng thứ tự các tài liệu sau (với các file .docx/.xlsx nếu công cụ không đọc trực tiếp được thì dùng Python `python-docx` / PowerShell / trích XML để đọc thật, tuyệt đối không đoán):
1. `AGENTS.md` (ở gốc repository) — Quy tắc bắt buộc cập nhật `progress/README.md` và trung thực khi kiểm chứng.
2. `Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/AI_AGENT_GUIDE.md` & `TEAM_WORK_PLAN.md`
3. `Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/Phan_Cong_Chi_Tiet_Nhom4.docx`
4. `Docs/Docs&Guides&Tasks_latest/00_Installation_Guide/INSTALLATION_GUIDE.md`
5. `Docs/Docs&Guides&Tasks_latest/01_SRS/SRS_He_Thong_Quan_Ly_Tuyen_Dung_COS.docx` (đọc kỹ `BR05–BR09`, `Data Dictionary`, và `Docs/project-specification.md` / `Docs/be2-integration-contract.md`)
6. `Docs/Docs&Guides&Tasks_latest/02_TestPlan/Test_Plan_He_Thong_Quan_Ly_Tuyen_Dung_v2.docx` & `Test_Case_Specification_BlackBox_WhiteBox.docx`
7. Các file Lab liên quan Phân hệ B:
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab1_BlackBox_TestCases_RMS.xlsx` (sheet `Module_B`: `BB-B01..BB-B12`)
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab2_Unit_Integration_TestCases_RMS.xlsx` (sheets `Function3`, `Function4`)
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab3_Automation_JUnit_Guide_RMS.docx`
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab4_Unit_Test_Defect_Log_RMS.xlsx`, `Lab4_System_Test_Defect_Log_RMS.xlsx` (`UT-DEF-01`, `ST-DEF-01`)
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab4_Static_Testing_And_Code_Review_Defect_List.xlsx` (`CR-DEF-02`, `CR-DEF-03`, `CR-DEF-09`)
8. Khung Java JUnit 5 & Code mẫu Phân hệ B:
   - `tests/junit/README.md`, `tests/junit/pom.xml`
   - `tests/junit/src/main/java/com/rms/rules/CvChangeRules.java` & `tests/junit/src/test/java/com/rms/rules/SampleCvChangeRulesTest.java` (Function4 đã chạy mẫu 10/10 — tham khảo để làm Function3 & các test khác)
   - `tests/junit/src/test/java/com/rms/support/RmsApiClient.java`
   - `apps/api/src/modules/cv/cv-warehouse.service.ts` & `apps/api/src/modules/application/rules/cv-change.rules.ts`
9. Sổ tiến độ, hướng dẫn local & kết quả riêng:
   - `progress/README.md`, `Docs/local-role-testing.md`
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_B_PhanVietThien/result_template.md`

PHẠM VI ĐƯỢC PHÉP SỬA & VÙNG CẤM (CHỐNG XUNG ĐỘT GIT):
- CHỈ ĐƯỢC SỬA:
  - BE: `apps/api/src/modules/{candidate,cv,application}/`, `libs/platform/{storage,scanner}/` (và chỉ import `CvModule` vào `apps/api/src/app.module.ts` nếu chưa gắn)
  - FE: `apps/web/src/features/{profile,cv,applications,saved-jobs}/`
  - Test tự động: `tests/junit/src/main/java/com/rms/rules/CvUploadRules.java`, `tests/junit/src/test/java/com/rms/rules/CvUploadRulesTest.java` (giữ `SampleCvChangeRulesTest.java`), `tests/junit/src/test/java/com/rms/api/ModuleBApiTest.java`, và `tests/e2e/module-b.spec.ts`
  - Báo cáo: `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_B_PhanVietThien/result_template.md` và `progress/README.md`
- TUYỆT ĐỐI KHÔNG SỬA: các file `.xlsx`/`.docx` chung trong `Docs/Docs&Guides&Tasks_latest/03_Labs/`, `01_SRS/`, `02_TestPlan/`, `04_Backlogs_And_Task_Allocation/`, và không sửa code thuộc Phân hệ A, C, D.

QUY TRÌNH 7 BƯỚC THỰC HIỆN CHO PHÂN HỆ B:
1. Đồng bộ Git & Môi trường:
   - Kiểm tra `git pull origin main`, tạo nhánh `feat/module-b`, đánh dấu `IN_PROGRESS` trong `progress/README.md`.
   - Chạy `npm run db:generate`, kiểm tra MinIO (bucket `rms-cv`) & PostgreSQL qua `docker compose`, đặt `VITE_ENABLE_DEMO_MOCKS=false` trong `apps/web/.env.local`.
2. Hoàn thiện Code BE/FE & Xử lý Defect (`UT-DEF-01`, `ST-DEF-01`, `CR-DEF-02, 03, 09`):
   - Giải quyết `UT-DEF-01` & `CR-DEF-02`: Tạo `CvController` (`apps/api/src/modules/cv/controllers/cv.controller.ts` với upload-init/upload/finalize hoặc multipart, list CVs, signed download, soft-delete theo BR06–07, kiểm tối đa 20 CV chưa xóa & chặn xóa CV đang gắn application non-terminal) và triển khai Storage (`MinIO` / local quarantine) + PDF Safety Inspector (`libs/platform/{storage,scanner}/`: kiểm `.pdf`, MIME `application/pdf`, magic bytes `%PDF-`, size `1 B..10 MiB`, không chấp nhận PDF rỗng/hỏng/mật khẩu). Gắn vào `CvModule` & `AppModule`.
   - Sửa `CR-DEF-03` trong `apps/api/src/modules/cv/cv-warehouse.service.ts`: (1) kiểm tra quyền sở hữu & trạng thái `PENDING_UPLOAD` hợp lệ trong DB trước khi `readBounded(chunks)` buffer 10 MiB vào RAM; (2) thay `cv.storageVersionId!` ở dòng 171 bằng guard kiểm tra `null` tường minh.
   - Sửa `CR-DEF-09` trong `cv-warehouse.service.ts:156-158`: bắt `catch (err)` và ghi structured warning log thay vì nuốt lỗi im lặng.
   - Giải quyết `ST-DEF-01`: Kiểm tra FE `/candidate/cvs`, `/candidate/applications`, `/recruiter/applications`, `/candidate/saved-jobs` nối 100% API thật, gỡ toàn bộ dev mock fallback.
3. Triển khai Java JUnit 5 (`tests/junit/` — Lab 2 & Lab 3A):
   - Giữ & chạy xanh `SampleCvChangeRulesTest.java` (`Function4` — 10 UTC).
   - Tạo `CvUploadRules.java` + `CvUploadRulesTest.java` (10 test method `@DisplayName` khớp `UTCID01..UTCID10` của `Function3`).
   - Tạo `ModuleBApiTest.java` dùng `RmsApiClient` test HTTP API thật (`Assumptions.assumeTrue(RmsApiClient.isLiveApiEnabled())` ở `@BeforeAll`; kiểm tra format JSON thực tế của `/api/auth/login` khi lấy `csrfToken`).
4. Triển khai Playwright UI E2E (`tests/e2e/module-b.spec.ts` — Lab 3B):
   - Viết & chạy tối thiểu 4 luồng E2E (`E2E-B01..E2E-B04`: Upload PDF hợp lệ & chặn sai định dạng/>10 MiB, Ứng tuyển & chống nộp đúp, Thay CV ở SUBMITTED & Đề nghị thay CV ở SCREENING, Xét duyệt/Rút hồ sơ/Lưu tin) với `VITE_ENABLE_DEMO_MOCKS=false`. Xuất HTML report (`reports/e2e/html`).
5. Black-Box Manual (Lab 1) & Static Code Review / Clean Code (Baitap6):
   - Thực thi/kiểm chứng 12 ca `BB-B01..BB-B12` trên Webapp thật (`http://127.0.0.1:5173`).
   - Tự rà soát code Phân hệ B, phát hiện & sửa thêm **3–5 lỗi Clean Code / Logic / Security / Robustness**.
6. Điền kết quả vào `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_B_PhanVietThien/result_template.md`:
   - Điền trung thực đầy đủ cả **5 phần** (Lab 1, JUnit 5 + XML path, Playwright E2E, cập nhật `UT-DEF-01` & `ST-DEF-01` sang `Fixed/Closed`, cập nhật `CR-DEF-02, 03, 09` + 3–5 phát hiện Clean Code mới). Không bịa kết quả.
7. Xác minh cuối & chuẩn bị PR:
   - Chạy `npm run lint`, `npm run typecheck`, `npm run build`, Jest/Vitest của module B, `mvn -f tests/junit/pom.xml test`, `mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api`, và `npx playwright test tests/e2e/module-b.spec.ts --project=desktop`.
   - Cập nhật `progress/README.md` theo đúng mẫu. Không tự `git push` khi chưa chạy xong kiểm chứng.

Bây giờ hãy đọc toàn bộ các file ở trên trước, sau đó tóm tắt ngắn gọn hiện trạng Phân hệ B (những gì đã có vs đang thiếu) và kế hoạch triển khai cụ thể của bạn để tôi xác nhận trước khi bạn bắt tay vào sửa code.
```

---

## 3. Prompt cho Phân hệ C — Đặng Trần Thiện (`24521657`)

```text
Tôi là Đặng Trần Thiện (MSSV: 24521657), phụ trách Phân hệ C của dự án Hệ thống Quản lý Tuyển dụng (RMS - Nhóm 4 SE113).
Phạm vi của tôi gồm: Đặt lịch, phản hồi, xác nhận, đổi/hủy lịch phỏng vấn (UC08, BR10–BR11) và Vào phòng phỏng vấn video Jitsi (UC03, BR12).

TRƯỚC KHI SỬA BẤT KỲ DÒNG CODE NÀO, bạn BẮT BUỘC phải đọc đầy đủ theo đúng thứ tự các tài liệu sau (với các file .docx/.xlsx nếu công cụ không đọc trực tiếp được thì dùng Python `python-docx` / PowerShell / trích XML để đọc thật, tuyệt đối không đoán):
1. `AGENTS.md` (ở gốc repository) — Quy tắc bắt buộc cập nhật `progress/README.md` và trung thực khi kiểm chứng.
2. `Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/AI_AGENT_GUIDE.md` & `TEAM_WORK_PLAN.md`
3. `Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/Phan_Cong_Chi_Tiet_Nhom4.docx`
4. `Docs/Docs&Guides&Tasks_latest/00_Installation_Guide/INSTALLATION_GUIDE.md`
5. `Docs/Docs&Guides&Tasks_latest/01_SRS/SRS_He_Thong_Quan_Ly_Tuyen_Dung_COS.docx` (đặc biệt State Diagram `05_state_interview`, `BR10–BR12`, `Data Dictionary`) và `Docs/project-specification.md`
6. `Docs/Docs&Guides&Tasks_latest/02_TestPlan/Test_Plan_He_Thong_Quan_Ly_Tuyen_Dung_v2.docx` & `Test_Case_Specification_BlackBox_WhiteBox.docx` (đọc kỹ `DT-02`, `ST-02`, `WB-03 ScheduleRules`, `WB-04 JoinAccessRules`, và phần `Data Flow DF-01`)
7. Các file Lab liên quan Phân hệ C:
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab1_BlackBox_TestCases_RMS.xlsx` (sheet `Module_C`: `BB-C01..BB-C10`)
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab2_Unit_Integration_TestCases_RMS.xlsx` (sheets `Function5`, `Function6`)
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab3_Automation_JUnit_Guide_RMS.docx`
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab4_Unit_Test_Defect_Log_RMS.xlsx`, `Lab4_System_Test_Defect_Log_RMS.xlsx` (`UT-DEF-02`, `ST-DEF-02`)
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab4_Static_Testing_And_Code_Review_Defect_List.xlsx` (`CR-DEF-04`, `CR-DEF-05`)
8. Code hiện có của Phân hệ C & Khung JUnit 5:
   - Toàn bộ file trong `apps/api/src/modules/interview/` (`rules/schedule.rules.ts`, `rules/join-access.rules.ts`, `policies/interview.policy.ts`, `repositories/prisma-interview.repository.ts`, `ports/`, v.v.)
   - `Docs/BE1-BE3_note.md`, `Docs/fe2-handoff.md`, `apps/web/src/features/interviews/`
   - `tests/junit/README.md`, `tests/junit/pom.xml`, `tests/junit/src/test/java/com/rms/rules/SampleCvChangeRulesTest.java`, `tests/junit/src/test/java/com/rms/support/RmsApiClient.java`
9. Sổ tiến độ, hướng dẫn local & kết quả riêng:
   - `progress/README.md`, `Docs/local-role-testing.md`
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_C_DangTranThien/result_template.md`

PHẠM VI ĐƯỢC PHÉP SỬA & VÙNG CẤM (CHỐNG XUNG ĐỘT GIT):
- CHỈ ĐƯỢC SỬA:
  - BE: `apps/api/src/modules/interview/` (và chỉ import `InterviewModule` vào `apps/api/src/app.module.ts` nếu chưa gắn)
  - FE: `apps/web/src/features/interviews/`
  - Test tự động: `tests/junit/src/main/java/com/rms/rules/{InterviewScheduleRules.java,JoinAccessRules.java}`, `tests/junit/src/test/java/com/rms/rules/{InterviewScheduleRulesTest.java,JoinAccessRulesTest.java}`, `tests/junit/src/test/java/com/rms/api/ModuleCApiTest.java`, và `tests/e2e/module-c.spec.ts`
  - Báo cáo: `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_C_DangTranThien/result_template.md` và `progress/README.md`
- TUYỆT ĐỐI KHÔNG SỬA: các file `.xlsx`/`.docx` chung trong `Docs/Docs&Guides&Tasks_latest/03_Labs/`, `01_SRS/`, `02_TestPlan/`, `04_Backlogs_And_Task_Allocation/`, và không sửa code thuộc Phân hệ A, B, D.

QUY TRÌNH 7 BƯỚC THỰC HIỆN CHO PHÂN HỆ C:
1. Đồng bộ Git & Môi trường:
   - Kiểm tra `git pull origin main`, tạo nhánh `feat/module-c`, đánh dấu `IN_PROGRESS` trong `progress/README.md`.
   - Chạy `npm run db:generate`, đảm bảo PostgreSQL có migration `btree_gist` chạy thật, đặt `VITE_ENABLE_DEMO_MOCKS=false` trong `apps/web/.env.local`.
2. Hoàn thiện Code BE/FE & Xử lý Defect (`UT-DEF-02`, `ST-DEF-02`, `CR-DEF-04, 05`):
   - Giải quyết `UT-DEF-02` & `CR-DEF-04`: Triển khai DTO, `InterviewService` (`apps/api/src/modules/interview/services/`) và `InterviewsController` (`apps/api/src/modules/interview/controllers/`) nối trực tiếp vào `PrismaInterviewRepository`, `ScheduleRules`, `JoinAccessRules`, `InterviewPolicy`, `Application` ports và Outbox/Audit:
     * Đề xuất lịch `PROPOSED` (từ `SHORTLISTED`/`INTERVIEW_SCHEDULED`), phản hồi `ACCEPTED`/`DECLINED` (1 người `DECLINED` thì kết thúc proposal).
     * Xác nhận `CONFIRMED` khi tất cả `ACCEPTED` và tạo `InterviewSlotReservation` chống trùng lịch bằng `btree_gist` (`409 TIME_CONFLICT`, cho phép lịch nối tiếp nhau tại biên `end_at == next_start_at`).
     * Đổi lịch nguyên tử (`RESCHEDULED` + tạo lịch mới `replaces_interview_id`), hủy lịch (hủy lịch `CONFIRMED` cuối khi chưa có lịch `COMPLETED/NO_SHOW` thì lùi Application về `SHORTLISTED`).
     * API `join` phòng Jitsi (`UC03`, `BR12`): kiểm tra `CONFIRMED`, người tham gia hợp lệ, cửa sổ `[start_at - 10p, end_at + 30p)`, cấp `roomConfig` và token `ttlSeconds <= 300`. Đăng ký vào `InterviewModule` & `AppModule`.
   - Sửa `CR-DEF-05` trong `apps/api/src/modules/interview/rules/join-access.rules.ts:46-47` (lỗi biên phát hiện từ White-Box Data Flow): khi `0 < (windowEnd - now) < 1000ms`, `Math.floor` trả `ttlSeconds = 0`; phải từ chối với `TIME_CONFLICT` nếu `remainingSeconds < 1` (hoặc đảm bảo `ttlSeconds >= 1`) và cập nhật/bổ sung unit test Jest tương ứng.
   - Giải quyết `ST-DEF-02`: Kiểm tra `apps/web/src/features/interviews/api/interviews.api.ts` và các pages (`/interviews`, `/interviews/:id`, `/room`), gỡ bỏ hoàn toàn dev mock fallback để gọi API thật.
3. Triển khai Java JUnit 5 (`tests/junit/` — Lab 2 & Lab 3A):
   - Tạo `InterviewScheduleRules.java` + `InterviewScheduleRulesTest.java` (10 test method `@DisplayName` khớp `UTCID01..UTCID10` của `Function5`).
   - Tạo `JoinAccessRules.java` + `JoinAccessRulesTest.java` (10 test method khớp `UTCID01..UTCID10` của `Function6`, bao gồm cả biên `CR-DEF-05`).
   - Tạo `ModuleCApiTest.java` dùng `RmsApiClient` test luồng thật `propose -> respond -> confirm -> overlap 409 -> join window` (`Assumptions.assumeTrue(RmsApiClient.isLiveApiEnabled())` ở `@BeforeAll`).
4. Triển khai Playwright UI E2E (`tests/e2e/module-c.spec.ts` — Lab 3B):
   - Viết & chạy tối thiểu 4 luồng E2E (`E2E-C01..E2E-C04`: Đề xuất lịch & phản hồi ACCEPTED -> CONFIRMED, Cảnh báo 409 khi trùng slot, Đổi lịch nguyên tử & hủy lịch cuối lùi SHORTLISTED, Vào phòng Jitsi trong cửa sổ hợp lệ) với `VITE_ENABLE_DEMO_MOCKS=false`. Xuất HTML report (`reports/e2e/html`).
5. Black-Box Manual (Lab 1) & Static Code Review / Clean Code (Baitap6):
   - Thực thi/kiểm chứng 10 ca `BB-C01..BB-C10` trên Webapp thật (`http://127.0.0.1:5173`).
   - Tự rà soát code Phân hệ C, phát hiện & sửa thêm **3–5 lỗi Clean Code / Logic / Boundary / Robustness**.
6. Điền kết quả vào `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_C_DangTranThien/result_template.md`:
   - Điền trung thực đầy đủ cả **5 phần** (Lab 1, JUnit 5 + XML path, Playwright E2E, cập nhật `UT-DEF-02` & `ST-DEF-02` sang `Fixed/Closed`, cập nhật `CR-DEF-04, 05` + 3–5 phát hiện Clean Code mới). Không bịa kết quả.
7. Xác minh cuối & chuẩn bị PR:
   - Chạy `npm run lint`, `npm run typecheck`, `npm run build`, Jest/Vitest của module C, `mvn -f tests/junit/pom.xml test`, `mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api`, và `npx playwright test tests/e2e/module-c.spec.ts --project=desktop`.
   - Cập nhật `progress/README.md` theo đúng mẫu. Không tự `git push` khi chưa chạy xong kiểm chứng.

Bây giờ hãy đọc toàn bộ các file ở trên trước, sau đó tóm tắt ngắn gọn hiện trạng Phân hệ C (các file rules/policy/repo đã có vs phần service/controller/FE còn thiếu) và kế hoạch triển khai cụ thể của bạn để tôi xác nhận trước khi bạn bắt tay vào sửa code.
```

---

## 4. Prompt cho Phân hệ D — Hồ Đình Phước Thịnh (`24521679`)

```text
Tôi là Hồ Đình Phước Thịnh (MSSV: 24521679), phụ trách Phân hệ D của dự án Hệ thống Quản lý Tuyển dụng (RMS - Nhóm 4 SE113).
Phạm vi của tôi gồm: Điểm danh & Đánh giá phỏng vấn + chốt COMPLETED/NO_SHOW (UC13), Công bố kết quả HIRED/REJECTED (UC09), Thông báo (UC15), và Thống kê Cohort (UC16).

TRƯỚC KHI SỬA BẤT KỲ DÒNG CODE NÀO, bạn BẮT BUỘC phải đọc đầy đủ theo đúng thứ tự các tài liệu sau (với các file .docx/.xlsx nếu công cụ không đọc trực tiếp được thì dùng Python `python-docx` / PowerShell / trích XML để đọc thật, tuyệt đối không đoán):
1. `AGENTS.md` (ở gốc repository) — Quy tắc bắt buộc cập nhật `progress/README.md` và trung thực khi kiểm chứng.
2. `Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/AI_AGENT_GUIDE.md` & `TEAM_WORK_PLAN.md`
3. `Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/Phan_Cong_Chi_Tiet_Nhom4.docx`
4. `Docs/Docs&Guides&Tasks_latest/00_Installation_Guide/INSTALLATION_GUIDE.md`
5. `Docs/Docs&Guides&Tasks_latest/01_SRS/SRS_He_Thong_Quan_Ly_Tuyen_Dung_COS.docx` (đọc kỹ Reports `RMS-RPT-1`/`RMS-RPT-2`, `BR13–BR20`, `Data Dictionary`) và `Docs/project-specification.md`
6. `Docs/Docs&Guides&Tasks_latest/02_TestPlan/Test_Plan_He_Thong_Quan_Ly_Tuyen_Dung_v2.docx` & `Test_Case_Specification_BlackBox_WhiteBox.docx` (đọc kỹ `DT-03`, `ST-01`, `C3` và `DF-03` cho `PUBLISH_RESULT`)
7. Các file Lab liên quan Phân hệ D:
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab1_BlackBox_TestCases_RMS.xlsx` (sheet `Module_D`: `BB-D01..BB-D12`)
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab2_Unit_Integration_TestCases_RMS.xlsx` (sheets `Function7`, `Function8`)
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab3_Automation_JUnit_Guide_RMS.docx`
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab4_Unit_Test_Defect_Log_RMS.xlsx`, `Lab4_System_Test_Defect_Log_RMS.xlsx` (`UT-DEF-03`, `UT-DEF-04`, `ST-DEF-03`)
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab4_Static_Testing_And_Code_Review_Defect_List.xlsx` (`CR-DEF-01`, `CR-DEF-06`)
8. Code hiện có liên quan Phân hệ D & Khung JUnit 5:
   - `apps/api/src/modules/notification/repositories/{prisma-notification.repository.ts,prisma-outbox.repository.ts}`, `apps/api/src/modules/audit/repositories/prisma-audit.repository.ts`
   - `apps/api/src/modules/evaluation/` (đang trống), `apps/api/src/modules/reporting/` (đang trống)
   - `apps/api/src/modules/application/rules/application-transition.rules.ts` (xem logic `MARK_INTERVIEWED` & `PUBLISH_RESULT` để khớp đồng bộ)
   - `Docs/BE1-BE3_note.md`, `Docs/fe2-handoff.md`, `apps/web/src/features/{evaluations,results,statistics,notifications}/`
   - `tests/junit/README.md`, `tests/junit/pom.xml`, `tests/junit/src/test/java/com/rms/rules/SampleCvChangeRulesTest.java`, `tests/junit/src/test/java/com/rms/support/RmsApiClient.java`
9. Sổ tiến độ, hướng dẫn local & kết quả riêng:
   - `progress/README.md`, `Docs/local-role-testing.md`
   - `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md`

PHẠM VI ĐƯỢC PHÉP SỬA & VÙNG CẤM (CHỐNG XUNG ĐỘT GIT):
- CHỈ ĐƯỢC SỬA:
  - BE: `apps/api/src/modules/{evaluation,reporting,notification}/` (và chỉ sửa implicit `any`/Prisma type trong `prisma-audit.repository.ts` liên quan `CR-DEF-01`, cùng import `EvaluationModule`/`ReportingModule` vào `apps/api/src/app.module.ts` nếu chưa gắn)
  - FE: `apps/web/src/features/{evaluations,results,statistics,notifications}/`
  - Test tự động: `tests/junit/src/main/java/com/rms/rules/{EvaluationRules.java,CohortStatisticsRules.java}`, `tests/junit/src/test/java/com/rms/rules/{EvaluationRulesTest.java,CohortStatisticsRulesTest.java}`, `tests/junit/src/test/java/com/rms/api/ModuleDApiTest.java`, và `tests/e2e/module-d.spec.ts`
  - Báo cáo: `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md` và `progress/README.md`
- TUYỆT ĐỐI KHÔNG SỬA: các file `.xlsx`/`.docx` chung trong `Docs/Docs&Guides&Tasks_latest/03_Labs/`, `01_SRS/`, `02_TestPlan/`, `04_Backlogs_And_Task_Allocation/`, và không sửa code thuộc Phân hệ A, B, C.

QUY TRÌNH 7 BƯỚC THỰC HIỆN CHO PHÂN HỆ D:
1. Đồng bộ Git, Môi trường & Sửa ngay `CR-DEF-01`:
   - Kiểm tra `git pull origin main`, tạo nhánh `feat/module-d`, đánh dấu `IN_PROGRESS` trong `progress/README.md`.
   - Chạy `npm run db:generate` để tái sinh `@prisma/client` (khắc phục lỗi thiếu `auditLog`, `notification`, `outboxEvent`) và bổ sung kiểu tường minh cho `.map((r) => ...)` ở `prisma-notification.repository.ts:69` & `prisma-outbox.repository.ts:232` sao cho `npm run typecheck` thoát mã 0. Đặt `VITE_ENABLE_DEMO_MOCKS=false` trong `apps/web/.env.local`.
2. Hoàn thiện Code BE/FE & Xử lý Defect (`UT-DEF-03`, `UT-DEF-04`, `ST-DEF-03`, `CR-DEF-06`):
   - Triển khai `EvaluationModule` (`UT-DEF-03` & `CR-DEF-06`): Rules + Policy + Repository + Service + Controller cho phép ghi Attendance (`UNKNOWN`/`ATTENDED`/`ABSENT` bắt buộc lý do), nộp/sửa phiếu điểm số nguyên `1..5` + `recommendation` + `note` (`1..5000` ký tự, chỉ interviewer có `ATTENDED` trước khi buổi PV chuyển `COMPLETED`), chốt `COMPLETED` (đủ phiếu của các interviewer `ATTENDED`) hoặc `NO_SHOW` (chỉ được chốt khi `now >= end_at + 30p`), xem trước & công bố kết quả `HIRED`/`REJECTED` (bắt buộc `internalReason` khi `REJECTED`, ẩn tuyệt đối điểm số và `internalReason`/`note` nội bộ khỏi Candidate DTO), phát `OutboxEvent`.
   - Triển khai `ReportingModule` (`UT-DEF-04` & `CR-DEF-06`): Service + Controller thống kê cohort trong khoảng `[from, to)` tối đa `366` ngày (`from < to`), đếm `DISTINCT application_id` cho từng mốc (không nhân bản nếu 1 hồ sơ có nhiều buổi PV), trả tỷ lệ `null` khi mẫu số `= 0`, phân quyền RECRUITER (chỉ công ty mình) vs ADMIN (toàn hệ thống hoặc lọc công ty). Đăng ký cả 2 module vào `AppModule`.
   - Kiểm tra nối `Notification` (`UC15`: list, `unreadCount`, `markRead`, chặn đọc chéo user) và giải quyết `ST-DEF-03` bằng cách gỡ bỏ mock fallback trên FE UI22–UI25 (`/evaluations`, `/results`, `/statistics`, `/notifications`).
3. Triển khai Java JUnit 5 (`tests/junit/` — Lab 2 & Lab 3A):
   - Tạo `EvaluationRules.java` + `EvaluationRulesTest.java` (10 test method `@DisplayName` khớp `UTCID01..UTCID10` của `Function7`).
   - Tạo `CohortStatisticsRules.java` + `CohortStatisticsRulesTest.java` (10 test method khớp `UTCID01..UTCID10` của `Function8`).
   - Tạo `ModuleDApiTest.java` dùng `RmsApiClient` test HTTP API thật cho đánh giá, công bố kết quả (kiểm tra response Candidate không lộ điểm/note nội bộ), thông báo & thống kê cohort (`Assumptions.assumeTrue(RmsApiClient.isLiveApiEnabled())` ở `@BeforeAll`).
4. Triển khai Playwright UI E2E (`tests/e2e/module-d.spec.ts` — Lab 3B):
   - Viết & chạy tối thiểu 4 luồng E2E (`E2E-D01..E2E-D04`: Điểm danh & nộp phiếu 1–5 chốt COMPLETED, Công bố HIRED/REJECTED & kiểm UI ứng viên không lộ điểm nội bộ, Hiển thị/mark-read `/notifications`, Thống kê Cohort UI25 với DB thật) với `VITE_ENABLE_DEMO_MOCKS=false`. Xuất HTML report (`reports/e2e/html`).
5. Black-Box Manual (Lab 1) & Static Code Review / Clean Code (Baitap6):
   - Thực thi/kiểm chứng 12 ca `BB-D01..BB-D12` trên Webapp thật (`http://127.0.0.1:5173`).
   - Tự rà soát code Phân hệ D, phát hiện & sửa thêm **3–5 lỗi Clean Code / Type Safety / Logic / Boundary**.
6. Điền kết quả vào `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md`:
   - Điền trung thực đầy đủ cả **5 phần** (Lab 1, JUnit 5 + XML path, Playwright E2E, cập nhật `UT-DEF-03, UT-DEF-04, ST-DEF-03` sang `Fixed/Closed`, cập nhật `CR-DEF-01, 06` + 3–5 phát hiện Clean Code mới). Không bịa kết quả.
7. Xác minh cuối & chuẩn bị PR:
   - Chạy `npm run lint`, `npm run typecheck`, `npm run build`, Jest/Vitest của module D, `mvn -f tests/junit/pom.xml test`, `mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api`, và `npx playwright test tests/e2e/module-d.spec.ts --project=desktop`.
   - Cập nhật `progress/README.md` theo đúng mẫu. Không tự `git push` khi chưa chạy xong kiểm chứng.

Bây giờ hãy đọc toàn bộ các file ở trên trước, sau đó tóm tắt ngắn gọn hiện trạng Phân hệ D (lỗi typecheck `CR-DEF-01`, các module trống `Evaluation`/`Reporting`, phần Notification/FE đang có) và kế hoạch triển khai cụ thể của bạn để tôi xác nhận trước khi bạn bắt tay vào sửa code.
```
