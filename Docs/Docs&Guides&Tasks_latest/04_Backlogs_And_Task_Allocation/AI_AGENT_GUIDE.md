# HƯỚNG DẪN LÀM VIỆC CHO AI AGENT (NHÓM 4 — SE113)

> Tài liệu này áp dụng cho AI Agent hỗ trợ 4 thành viên **Tô Quang Trường (A), Phan Viết Thiện (B), Đặng Trần Thiện (C), Hồ Đình Phước Thịnh (D)**. File bản Word tương ứng nằm tại `AI_AGENT_GUIDE.docx` trong cùng thư mục.
>
> **Kiến trúc hiện tại (`main` @ `8dc61d3`):** Backend chính là **Java 21 + Spring Boot 4.2.0** (`backend/`: `core`, `adapters`, `api`, `worker`, JDBC, Flyway V1–V7, Testcontainers, JaCoCo — **83/87 routes**). Backend đối chiếu (parity) là **NestJS 11 + TypeScript + Prisma 6.19.0** (`apps/api`, `apps/worker` — **87/87 routes**). Frontend là **React 19.2 + TypeScript + Vite 7** (`apps/web`). Chỉ còn thiếu 4 route cuối của Phân hệ D trên Spring Boot (`R53–R56`, `UT-DEF-05`) và việc mount UI23 `ResultPublication` (`ST-DEF-03`).

## 1. Thứ tự file BẮT BUỘC phải đọc trước khi sửa bất kỳ dòng code nào
1. `AGENTS.md` (ở gốc repository) — Quy tắc ghi tiến độ và trung thực kiểm chứng.
2. `Docs/Docs&Guides&Tasks_latest/00_Installation_Guide/INSTALLATION_GUIDE.md` & `01_SRS/SRS_He_Thong_Quan_Ly_Tuyen_Dung_COS.docx` — Cách dựng môi trường sạch và Đặc tả chuẩn COS mới nhất (`BR01–BR20`, `Data Dictionary`, `State Diagrams`, `NFR`).
3. `Docs/Docs&Guides&Tasks_latest/02_TestPlan/Test_Plan_He_Thong_Quan_Ly_Tuyen_Dung_v2.docx` & `Test_Case_Specification_BlackBox_WhiteBox.docx` — Kế hoạch kiểm thử (JUnit 5 + Playwright UI E2E) & Đặc tả kỹ thuật Black-Box / White-Box.
4. `Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/TEAM_WORK_PLAN.md` và `Phan_Cong_Chi_Tiet_Nhom4.docx` — Ranh giới việc của từng người.
5. `Docs/Docs&Guides&Tasks_latest/03_Labs/Lab1_BlackBox_TestCases_RMS.xlsx`, `Lab2_Unit_Integration_TestCases_RMS.xlsx` và `Lab4_Static_Testing_And_Code_Review_Defect_List.xlsx` — Bộ test cases thiết kế sẵn & danh sách lỗi Static/Code Review (`CR-DEF-*`) thuộc phân hệ mình.
6. `progress/README.md` và `Docs/local-role-testing.md` — Tài khoản demo & cách khởi động API/DB/FE local.

## 2. Bản đồ sở hữu File & Vùng CẤM sửa đồng thời

| Thành viên | Code BE / FE / JUnit 5 / Playwright E2E ĐƯỢC PHÉP sửa | File Kết quả Lab 4 ĐƯỢC PHÉP sửa |
| :--- | :--- | :--- |
| **Tô Quang Trường (A)** | `backend/{core,adapters,api,worker}/` (identity, company, jobs, admin)<br>`apps/api/src/modules/{identity,company,job,admin}/` (parity)<br>`apps/web/src/features/{auth,companies,jobs,admin,blog,tools}/`, `apps/web/src/lib/i18n/`<br>`tests/junit/.../{JobPublicationRules*,AuthRules*,ModuleAApiTest*}`<br>`tests/e2e/module-a.spec.ts` | `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_A_ToQuangTruong/result_template.md` |
| **Phan Viết Thiện (B)** | `backend/{core,adapters,api}/` (candidate, cv, application)<br>`apps/api/src/modules/{candidate,cv,application}/`, `libs/platform/{storage,scanner}/` (parity)<br>`apps/web/src/features/{profile,cv,applications,saved-jobs}/`<br>`tests/junit/.../{CvUploadRules*,CvChangeRules*,ModuleBApiTest*}`<br>`tests/e2e/module-b.spec.ts` | `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_B_PhanVietThien/result_template.md` |
| **Đặng Trần Thiện (C)** | `backend/{core,adapters,api}/` (interview, R69–R71, R47–R52)<br>`apps/api/src/modules/interview/` (parity)<br>`apps/web/src/features/interviews/`<br>`tests/junit/.../{InterviewScheduleRules*,JoinAccessRules*,ModuleCApiTest*}`<br>`tests/e2e/module-c.spec.ts` | `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_C_DangTranThien/result_template.md` |
| **Hồ Đình Phước Thịnh (D)** | `backend/{core,adapters,api,worker}/` (evaluation/result/reporting — **còn R53–R56**)<br>`apps/api/src/modules/{evaluation,reporting,notification}/` (parity)<br>`apps/web/src/features/{evaluations,results,statistics,notifications}/`<br>`tests/junit/.../{EvaluationRules*,CohortStatisticsRules*,ModuleDApiTest*}`<br>`tests/e2e/module-d.spec.ts` | `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md` |

> **CẤM SỬA ĐỒNG THỜI:** Không sửa trực tiếp các file `.xlsx`/`.docx` chung ở `03_Labs/*.xlsx`, `03_Labs/*.docx`, `01_SRS/`, `02_TestPlan/`, hay sửa code trong phân hệ của người khác. (Chỉ thêm import module mới vào `apps/api/src/app.module.ts` nếu cần thiết).

## 3. Quy trình thực thi 7 bước chuẩn (Phương án 1)
1. **Đồng bộ & Tiến độ:** `git pull origin main`, tạo nhánh mới `feat/<module>`, đánh dấu `IN_PROGRESS` trong `progress/README.md`.
2. **Khảo sát code & Static Defect List:** Kiểm tra code phân hệ mình và các mã `CR-DEF-*` đã ghi sẵn trong `Lab4_Static_Testing_And_Code_Review_Defect_List.xlsx`.
3. **Hoàn thiện Code, Sửa `CR-DEF-*` & Gỡ Mock:** Viết nốt Controller/Service/Module (theo `prisma/schema.prisma` và `BR01–BR20`), xử lý lỗi Static/Clean Code được giao, nối FE gọi API thật (`VITE_ENABLE_DEMO_MOCKS=false`), chạy `npm run typecheck && npm run lint && npm run build` và Jest/Vitest module.
4. **Triển khai Automation (Java JUnit 5 + Playwright UI E2E):**
   - **Java JUnit 5 (`tests/junit/`):** Viết 2 lớp Java Rules + 2 lớp JUnit 5 test khớp 1-1 với 20 `UTCID` trong Lab 2, và 1 lớp `*ApiTest.java` dùng `RmsApiClient` test endpoint thật. Chạy `mvn -f tests/junit/pom.xml test -Drms.api.enabled=true`.
   - **Playwright UI E2E (`tests/e2e/`):** Tạo file `tests/e2e/module-x.spec.ts` chứa 3–5 luồng giao diện người dùng thật (tắt mock), chạy `npx playwright test tests/e2e/module-x.spec.ts --project=desktop` và lưu báo cáo HTML.
5. **Chạy kiểm thử Black-Box (Lab 1) & Code Review Clean Code (Baitap6):** Chạy tay toàn bộ mã `BB-*` trên trình duyệt thật và tự rà soát phát hiện/sửa thêm **3–5 vấn đề Clean Code / Logic / Boundary / Robustness** trong module mình.
6. **Ghi đủ 5 phần kết quả vào `results/`:** Điền Pass/Fail Lab 1, JUnit XML, Playwright Report và bảng Defect / Code Review vào đúng `03_Labs/results/Module_X/result_template.md`.
7. **Cập nhật sổ & Merge:** Ghi báo cáo thực chạy vào đầu `progress/README.md` (tuyệt đối không bịa kết quả/SHA), push nhánh PR và merge vào `main`.

## 4. Mẫu Prompt sẵn sàng Copy-Paste cho từng thành viên

- **Phân hệ A (Tô Quang Trường):**  
  > Tôi là Tô Quang Trường (Phân hệ A). Hãy đọc `AGENTS.md` và `Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/AI_AGENT_GUIDE.md` trước. Rà soát tích hợp FE–BE cho Auth/Company/Job/Admin và kiểm tra VI/EN, `/blog`, `/tools` với mock tắt; xử lý `CR-DEF-07`, `CR-DEF-08`, `CR-DEF-10` và rà soát log thêm 3–5 mục Clean Code; viết `JobPublicationRulesTest` (Fn1), `AuthRulesTest` (Fn2) và `ModuleAApiTest` trong `tests/junit/`; viết `tests/e2e/module-a.spec.ts` (3–5 luồng Playwright UI E2E); chạy `mvn test`, `playwright test`, chạy tay `BB-A01..A14` rồi ghi đủ 5 phần kết quả vào `03_Labs/results/Module_A_ToQuangTruong/result_template.md`.

- **Phân hệ B (Phan Viết Thiện):**  
  > Tôi là Phan Viết Thiện (Phân hệ B). Hãy đọc `AGENTS.md` và `Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/AI_AGENT_GUIDE.md` trước. Bổ sung `CvController` + Storage/PDF validator adapter (`UT-DEF-01` / `CR-DEF-02`), sửa `CR-DEF-03`, `CR-DEF-09` trong `cv-warehouse.service.ts` và nối FE `/candidate/cvs`, `/candidate/applications`, `/recruiter/applications` với API thật (`ST-DEF-01`) + log 3–5 mục Clean Code; giữ `SampleCvChangeRulesTest` (Fn4), viết `CvUploadRulesTest` (Fn3) và `ModuleBApiTest` trong `tests/junit/`; viết `tests/e2e/module-b.spec.ts` (3–5 luồng Playwright UI E2E); chạy `mvn test`, `playwright test`, kiểm tra `BB-B01..B12` rồi ghi đủ 5 phần kết quả vào `03_Labs/results/Module_B_PhanVietThien/result_template.md`.

- **Phân hệ C (Đặng Trần Thiện):**  
  > Tôi là Đặng Trần Thiện (Phân hệ C). Hãy đọc `AGENTS.md` và `Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/AI_AGENT_GUIDE.md` trước. Viết `InterviewService` và `InterviewsController` dựa trên `PrismaInterviewRepository` & rules đã có (`UT-DEF-02` / `CR-DEF-04`), sửa lỗi biên `ttlSeconds=0` trong `join-access.rules.ts` (`CR-DEF-05`), nối FE `/interviews*` vào API thật bỏ mock (`ST-DEF-02`) + log 3–5 mục Clean Code; viết `InterviewScheduleRulesTest` (Fn5), `JoinAccessRulesTest` (Fn6) và `ModuleCApiTest` trong `tests/junit/`; viết `tests/e2e/module-c.spec.ts` (3–5 luồng Playwright UI E2E); chạy `mvn test`, `playwright test`, kiểm tra `BB-C01..C10` rồi ghi đủ 5 phần kết quả vào `03_Labs/results/Module_C_DangTranThien/result_template.md`.

- **Phân hệ D (Hồ Đình Phước Thịnh):**  
  > Tôi là Hồ Đình Phước Thịnh (Phân hệ D). Hãy đọc `AGENTS.md` và `Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/AI_AGENT_GUIDE.md` trước. Trước tiên chạy `npm run db:generate` và sửa 19 lỗi TypeScript ở Notification/Audit/Outbox (`CR-DEF-01`); triển khai `EvaluationModule` (`UT-DEF-03` / `CR-DEF-06`) và `ReportingModule` (`UT-DEF-04`), nối `Notification` và bỏ mock FE UI22–25 (`ST-DEF-03`) + log 3–5 mục Clean Code; viết `EvaluationRulesTest` (Fn7), `CohortStatisticsRulesTest` (Fn8) và `ModuleDApiTest` trong `tests/junit/`; viết `tests/e2e/module-d.spec.ts` (3–5 luồng Playwright UI E2E); chạy `mvn test`, `playwright test`, kiểm tra `BB-D01..D12` rồi ghi đủ 5 phần kết quả vào `03_Labs/results/Module_D_HoDinhPhuocThinh/result_template.md`.
