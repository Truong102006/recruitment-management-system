# KẾ HOẠCH PHÂN CÔNG CÔNG VIỆC — NHÓM 4 (SE113)

> **Hệ thống:** Recruitment Management System (RMS) — Webapp NestJS + React + PostgreSQL + **Java JUnit 5** (`tests/junit/`) + **Playwright UI E2E** (`tests/e2e/`).  
> **Nguyên tắc chung:** Không ai code đè file của người khác; tắt mock khi test tích hợp (`VITE_ENABLE_DEMO_MOCKS=false`); không sửa trực tiếp file Excel `.xlsx` chung trong `03_Labs/` mà ghi kết quả vào `03_Labs/results/Module_X/result_template.md`.

## 1. Bảng phân công 5 thành viên (Phương án 1)

| Thành viên | MSSV | Phân hệ | Code & Static Review (`CR-DEF-*`) | Lab 1 (Black-Box) | Lab 2 & Lab 3A (Java JUnit 5) | Lab 3B (Playwright UI E2E) | Lab 4 (Ghi kết quả & Clean Code) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Lê Trần Quang Thắng** | 24521605 | **Lead / QA** | Đồng bộ `main`, quét `lint`/`typecheck`, lập `INSTALLATION_GUIDE`, `Test_Case_Spec (BB+WB)`, `Static Defect List` *(không code tính năng)* | Thiết kế sẵn 48 ca | Thiết kế sẵn 80 UTC & khung JUnit 5 (`tests/junit/`) | Cấu hình & chuẩn hóa `module-a..d.spec.ts` | Tổng hợp cuối từ 4 bạn vào bộ Lab 1–4 + Static List |
| **Tô Quang Trường** | 24521900 | **Phân hệ A** | Rà soát sửa lỗi FE–BE (`identity`, `company`, `job`, `admin`, `VI/EN`, `/blog`, `/tools`) + sửa `CR-DEF-07,08,10` | 14 ca `BB-A01..A14` | `Function1` (`JobPublicationRulesTest`)<br>`Function2` (`AuthRulesTest`) + `ModuleAApiTest` | `tests/e2e/module-a.spec.ts` (3–5 luồng) | `Module_A_ToQuangTruong/result_template.md` (+3–5 Clean Code) |
| **Phan Viết Thiện** | 24521666 | **Phân hệ B** | Bổ sung `CvController` + Storage/PDF Validator, sửa `CR-DEF-02,03,09`, bỏ mock FE Kho CV/Ứng tuyển | 12 ca `BB-B01..B12` | `Function3` (`CvUploadRulesTest`)<br>`Function4` (`SampleCvChangeRulesTest`) + `ModuleBApiTest` | `tests/e2e/module-b.spec.ts` (3–5 luồng) | `Module_B_PhanVietThien/result_template.md` (+3–5 Clean Code) |
| **Đặng Trần Thiện** | 24521657 | **Phân hệ C** | Triển khai `InterviewService` + `InterviewsController` + API `join` Jitsi, sửa `CR-DEF-04,05` (`ttlSeconds=0`), bỏ mock FE | 10 ca `BB-C01..C10` | `Function5` (`InterviewScheduleRulesTest`)<br>`Function6` (`JoinAccessRulesTest`) + `ModuleCApiTest` | `tests/e2e/module-c.spec.ts` (3–5 luồng) | `Module_C_DangTranThien/result_template.md` (+3–5 Clean Code) |
| **Hồ Đình Phước Thịnh** | 24521679 | **Phân hệ D** | Sửa `CR-DEF-01` (`db:generate` & typecheck), triển khai `EvaluationModule` + `ReportingModule` + nối `Notification`, bỏ mock FE | 12 ca `BB-D01..D12` | `Function7` (`EvaluationRulesTest`)<br>`Function8` (`CohortStatisticsRulesTest`) + `ModuleDApiTest` | `tests/e2e/module-d.spec.ts` (3–5 luồng) | `Module_D_HoDinhPhuocThinh/result_template.md` (+3–5 Clean Code) |

## 2. Lệnh khởi chạy & kiểm tra chuẩn (Xem chi tiết tại `00_Installation_Guide/INSTALLATION_GUIDE.md`)

```powershell
# 1. Bật PostgreSQL, MinIO, Mailpit local & sinh Prisma Client
docker compose up -d --wait
npm run db:generate
npm run db:migrate:deploy

# 2. Chạy kiểm tra tĩnh & build
npm run lint
npm run typecheck
npm run build

# 3. Chạy API, Worker và Web (3 terminal riêng, tắt mock: VITE_ENABLE_DEMO_MOCKS=false)
npm run dev:api
npm run dev:worker
npm run dev:web

# 4A. Chạy bộ Java JUnit 5 Unit + API Tests (Lab 3A)
mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api

# 4B. Chạy Playwright UI E2E Automation (Lab 3B)
npx playwright test tests/e2e/module-a.spec.ts --project=desktop
npx playwright show-report reports/e2e/html
```

## 3. Quy trình Git (Push PR -> Merge thẳng vào `main`)
1. `git checkout main && git pull origin main`
2. `git checkout -b feat/module-x` (chỉ sửa file thuộc phân hệ X + `tests/junit/` + `tests/e2e/module-x.spec.ts` + `results/Module_X/result_template.md` + `progress/README.md`)
3. Chạy xanh toàn bộ check ở Mục 2, ghi tiến độ vào `progress/README.md`.
4. `git push -u origin feat/module-x` -> Mở Pull Request trên GitHub -> kiểm tra không conflict -> Merge thẳng vào `main`.
