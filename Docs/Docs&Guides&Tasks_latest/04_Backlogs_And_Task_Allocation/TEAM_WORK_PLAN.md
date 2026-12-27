# KẾ HOẠCH PHÂN CÔNG CÔNG VIỆC — NHÓM 4 (SE113)

> **Hệ thống:** Recruitment Management System (RMS) — **Backend chính: Java 21 + Spring Boot 4.2.0** (`backend/`, 83/87 routes, JDBC + Flyway V1–V7 + Testcontainers + JaCoCo) | **Đối chiếu (parity): NestJS 11 + TypeScript + Prisma 6.19.0** (`apps/api`, `apps/worker`, 87/87 routes) | **Frontend: React 19.2 + TypeScript + Vite 7** (`apps/web`) | **Java JUnit 5** (`tests/junit/`, 80/80 offline) + **Playwright UI E2E** (`tests/e2e/`).  
> **Nguyên tắc chung:** Không ai code đè file của người khác; tắt mock khi test tích hợp (`VITE_ENABLE_DEMO_MOCKS=false`); không sửa trực tiếp file Excel `.xlsx` chung trong `03_Labs/` mà ghi kết quả vào `03_Labs/results/Module_X/result_template.md`.

## 0. Cập nhật Giai đoạn 2 — Chuyển đổi Backend sang Java Spring Boot (PR #20, #21, #23)

- **Backend Java Spring Boot (`backend/`):** Đã triển khai **83/87 routes** (`core`, `adapters`, `api`, `worker`, `21` `*Test.java`). Chỉ còn thiếu **4 route cuối của Phân hệ D** (`R53–R56`: `GET /api/applications/:id/evaluations`, `POST /api/applications/:id/mark-interviewed`, `POST /api/applications/:id/result/preview`, `POST /api/applications/:id/result` — theo dõi tại `UT-DEF-05`).
- **Tích hợp UI còn chờ:** `ResultPublication` (UI23) đã có code & unit test nhưng chưa gắn vào màn hình chi tiết Recruiter (`ST-DEF-03`). `AdminStatisticsPage` đã được gắn route tại `/admin/statistics` (`ST-A-J02`).
- **Kết quả hợp nhất hiện tại:** Lab 1 Black-Box **37 Pass / 0 Fail / 11 Untested / 48 Total** (`77.08%`) | Lab 2 JUnit Offline **80/80 PASS** | Static/Code Review **8 DOC-REV + 32 CR-DEF/NEW Closed**.

## 1. Bảng phân công 5 thành viên & Trạng thái hoàn thành (Phương án 1)

| Thành viên | MSSV | Phân hệ | Code & Static Review (`CR-DEF-*`) | Lab 1 (Black-Box) | Lab 2 & Lab 3A (Java JUnit 5) | Lab 3B (Playwright UI E2E) | Lab 4 (Ghi kết quả & Clean Code) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Lê Trần Quang Thắng** | 24521605 | **Lead / QA** | Đồng bộ `main`, quét `lint`/`typecheck`, lập & đồng bộ `INSTALLATION_GUIDE`, `SRS COS`, `Test Plan v2`, `Test_Case_Spec (BB+WB)`, `Static Defect List` *(không code tính năng)* | 48 ca (hợp nhất 37 Pass / 11 Untested) | 80 UTC (`tests/junit/` **80/80 PASS**) | Chuẩn hóa khung `module-a..d.spec.ts` | Đã hợp nhất Lab 1–4 Excel & Word |
| **Tô Quang Trường** | 24521900 | **Phân hệ A** *(Spring Boot — Done)* | PR #16, #23; sửa `CR-DEF-07,08,10` & `CR-A-J01..05`; Java backend A **29/29**, JaCoCo **88.61% L / 71.76% B** | **14/14 Pass** (`BB-A01..A14`, `BB-A01` 201/202) | `Fn1, Fn2`: 20/20 + `ModuleAApiTest` **5/5** (Spring Boot) | `module-a.spec.ts` **18/18** + `auth-roles` **9/9** | `Module_A_ToQuangTruong/result_template.md` (Done) |
| **Phan Viết Thiện** | 24521666 | **Phân hệ B** *(NestJS — Done\*)* | Đã bổ sung `CvController` + S3/LocalStorage + `PdfSafetyInspector`, sửa `CR-DEF-02,03,09` & `CR-B-NEW-01..07` (*chưa chạy lại trọn bộ trên Spring Boot*) | **12/12 Pass\*** (`BB-B01..B12`, NestJS) | `Fn3, Fn4`: 20/20 + `ModuleBApiTest` **5/5\*** (NestJS) | `module-b.spec.ts` **4/4\*** (NestJS) | `Module_B_PhanVietThien/result_template.md` (Done\*) |
| **Đặng Trần Thiện** | 24521657 | **Phân hệ C** *(Spring Boot — Done)* | PR #21; NestJS + Spring Boot (`R69–R71` & `R47–R52` UI22), sửa `CR-DEF-04,05` (`ttlSeconds<1`) & `CR-C-NEW-01..05` | **10/10 Pass** (`BB-C09` kiểm HTTP đúng biên bằng clock DB cố định + lượt live 27/12) | `Fn5, Fn6`: 20/20 + `ModuleCApiTest` **1/1** (Spring Boot) | `module-c.spec.ts` **4/4** (Spring Boot) | `Module_C_DangTranThien/result_template.md` (Done) |
| **Hồ Đình Phước Thịnh** | 24521679 | **Phân hệ D** *(NestJS Done / Spring còn R53–R56)* | Sửa `CR-DEF-01,06` & `CR-D-NEW-01..05`, `Evaluation`/`Reporting` NestJS; **Còn mở:** `UT-DEF-05` (`R53–R56` Spring) & `ST-DEF-03` (mount UI23) | **2 Pass** (`D09, D11`) / 10 Untested | `Fn7, Fn8`: 20/20 + `ModuleDApiTest` **5/5\*** (NestJS) | `module-d.spec.ts` **3 Pass / 2 pending** | `Module_D_HoDinhPhuocThinh/result_template.md` (In Progress) |

## 2. Lệnh khởi chạy & kiểm tra chuẩn (Xem chi tiết tại `00_Installation_Guide/INSTALLATION_GUIDE.md`)

```powershell
# 1. Bật PostgreSQL, MinIO, Mailpit local
docker compose up -d --wait

# 2A. Chạy Backend Java 21 Spring Boot (chính, yêu cầu JDK 21)
mvn -B -f backend/pom.xml test
# Chạy API / Worker Spring Boot cổng 3000 (chi tiết env trong INSTALLATION_GUIDE.md)

# 2B. Chạy Backend NestJS đối chiếu (parity 87/87 routes, yêu cầu Node 24)
npm run db:generate
npm run db:migrate:deploy
npm run lint
npm run typecheck
npm run build
npm run dev:api
npm run dev:worker

# 3. Chạy Frontend React 19 (tắt mock: VITE_ENABLE_DEMO_MOCKS=false)
npm run dev:web

# 4A. Chạy bộ Java JUnit 5 Unit + API Tests (Lab 3A — offline chạy được bằng JDK 17+)
mvn -B -f tests/junit/pom.xml test
mvn -B -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api

# 4B. Chạy Playwright UI E2E Automation (Lab 3B)
npx playwright test tests/e2e/module-a.spec.ts --project=desktop --workers=1
npx playwright show-report reports/e2e/html
```

## 3. Quy trình Git (Push PR -> Merge thẳng vào `main`)
1. `git checkout main && git pull origin main`
2. `git checkout -b feat/module-x` (chỉ sửa file thuộc phân hệ X + `tests/junit/` + `tests/e2e/module-x.spec.ts` + `results/Module_X/result_template.md` + `progress/README.md`)
3. Chạy xanh toàn bộ check ở Mục 2, ghi tiến độ vào `progress/README.md`.
4. `git push -u origin feat/module-x` -> Mở Pull Request trên GitHub -> kiểm tra không conflict -> Merge thẳng vào `main`.
