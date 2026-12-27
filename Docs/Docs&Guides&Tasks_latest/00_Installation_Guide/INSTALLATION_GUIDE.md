# HƯỚNG DẪN CÀI ĐẶT, CHẠY HỆ THỐNG & KIỂM THỬ (INSTALLATION & EXECUTION GUIDE)

- **Hệ thống:** Recruitment Management System (RMS) — Nhóm 4 (SE113)
- **Kiến trúc hiện tại (`main`):**
  - **Backend Java Spring Boot (`backend/` — Mục tiêu chính, `83/87` route):** Java 21 + **Spring Boot 4.2.0** (MVC, Security, Validation, JDBC, Actuator) + **Flyway (`V1–V7`)** gồm 4 module `core`, `adapters`, `api`, `worker`.
  - **Backend NestJS (`apps/api`, `apps/worker` — Đối chiếu song song, `87/87` route):** TypeScript + NestJS 11 + **Prisma 6.19.0** *(giữ song song cho tới khi port nốt 4 route `R53–R56` của Phân hệ D và hoàn tất đối chiếu parity)*.
  - **Frontend (`apps/web/`):** React 19.2 + TypeScript + Vite 7.1 + TanStack React Query 5.90.
  - **Hạ tầng & Kiểm thử:** PostgreSQL 17.6 (`btree_gist`, 26 bảng), MinIO S3 / Local / Postgres CV Storage, Mailpit SMTP, Jitsi Meet; **JUnit 5 + Testcontainers + JaCoCo** (`backend/`), **Java JUnit 5 Lab Suite** (`tests/junit/`), **Playwright E2E** (`tests/e2e/`), **Jest** & **Vitest**.
- **Ngày cập nhật:** *(Nhóm tự điền)*

---

## 1. Yêu cầu môi trường & Công cụ (Prerequisites)

Cài đặt đầy đủ các công cụ sau trên máy sạch (Windows 10/11 PowerShell hoặc macOS/Linux):

| Công cụ | Phiên bản yêu cầu | Lệnh kiểm tra | Mục đích |
| :--- | :--- | :--- | :--- |
| **Git** | Mới nhất | `git --version` | Clone & đồng bộ nhánh `main` |
| **OpenJDK 21** | **Java 21** (bắt buộc cho `backend/`); `17+` đủ cho `tests/junit/` | `java -version` | Build, chạy & verify **Backend Java Spring Boot 4.2.0** và bộ Lab JUnit 5 |
| **Apache Maven** | `3.9+` | `mvn -version` | Build/test đa module `backend/pom.xml` và `tests/junit/pom.xml` |
| **Node.js & npm** | Node `>=24.15 <25` (`.nvmrc`), npm `11.x` | `node -v && npm -v` | Chạy Frontend React/Vite, Playwright E2E, Vitest và NestJS đối chiếu |
| **Docker Desktop** | Docker Compose v2 | `docker compose version` | Bật PostgreSQL 17.6, MinIO S3, Mailpit SMTP (và Testcontainers) |
| **Trình duyệt E2E** | Chromium hoặc Microsoft Edge | `npx playwright --version` | Chạy **Playwright UI Automation** (`tests/e2e/`) |

---

## 2. Cài đặt từng bước từ máy sạch (Clean Machine Setup)

Mở PowerShell tại thư mục gốc repository (`He_Thong_Tuyen_Dung`):

### Bước 2.1 — Clone mã nguồn & Cài dependencies Frontend/Tooling
```powershell
git clone <URL_REPO_NHOM_4>
cd He_Thong_Tuyen_Dung
git checkout main
git pull origin main
npm ci
```

### Bước 2.2 — Cấu hình biến môi trường (`.env` và `apps/web/.env.local`)
```powershell
# 1. File .env dùng chung cho Backend, Docker Compose & Prisma đối chiếu
Copy-Item .env.example .env

# 2. File env cho Frontend React/Vite
Copy-Item apps/web/.env.example apps/web/.env.local
```

> **CỰC KỲ QUAN TRỌNG KHI KIỂM THỬ:** Mở `apps/web/.env.local` và bảo đảm `VITE_ENABLE_DEMO_MOCKS=false` để giao diện gọi **API + PostgreSQL thật**, tuyệt đối không dùng dữ liệu mock:
> ```env
> VITE_API_BASE_URL=http://127.0.0.1:3000
> VITE_ENABLE_DEMO_MOCKS=false
> ```

*(Tùy chọn cho bộ Playwright E2E `auth-roles.spec.ts` / `module-*.spec.ts`)*: Tạo thêm `.env.local-demo` ở gốc repo (bị Git bỏ qua) với `DATABASE_URL` trỏ vào `recruitment_demo` trên loopback và `SEED_DEMO_PASSWORD` (`10–72` UTF-8 bytes):
```env
NODE_ENV=development
DATABASE_URL=postgresql://rms:local_rms_password@127.0.0.1:5432/recruitment_demo?schema=public
SEED_DEMO_PASSWORD=DemoPassword123!
```

### Bước 2.3 — Khởi động hạ tầng Docker (PostgreSQL, MinIO, Mailpit)
```powershell
npm run infra:config
npm run infra:up
```

| Dịch vụ | Địa chỉ / Cổng | Thông tin đăng nhập mặc định (`.env.example`) |
| :--- | :--- | :--- |
| **PostgreSQL 17.6** | `127.0.0.1:5432` | User: `rms` \| Password: `local_rms_password` \| DB: `recruitment` |
| **MinIO S3 API & Console** | API `http://127.0.0.1:9000` / UI `:9001` | User: `rms_local` \| Password: `local_minio_password` (bucket private `rms-cv`) |
| **Mailpit SMTP & Web UI** | SMTP `127.0.0.1:1025` / UI `http://127.0.0.1:8025` | Xem email xác thực / đặt lại mật khẩu / thông báo |

### Bước 2.4 — Database Migrations (Flyway `V1–V7` & Prisma đối chiếu)
- **Khi chạy Backend Java Spring Boot (`backend/`):** Flyway tự áp dụng 7 migration SQL (`V1__be1_foundation.sql` … `V7__cloud_cv_object_storage.sql`) trong `backend/adapters/src/main/resources/db/migration/`.
- **Khi chạy script seed/test hoặc Backend NestJS đối chiếu:**
```powershell
npm run db:generate
npm run db:migrate:deploy
```

### Bước 2.5 — Nạp 7 tài khoản Demo phục vụ E2E & Kiểm thử phân quyền
```powershell
docker compose exec postgres psql -U rms -d recruitment -c "CREATE DATABASE recruitment_demo;"
node --env-file=.env.local-demo ./node_modules/prisma/build/index.js migrate deploy
node --env-file=.env.local-demo scripts/database/seed-role-demo.mjs
```

| Key | Email | Vai trò (`UserRole`) | Công ty gắn kèm |
| :--- | :--- | :--- | :--- |
| `admin` | `admin.demo@example.test` | `ADMIN` | — |
| `owner` | `owner.demo@example.test` | `CANDIDATE`, `RECRUITER` | `DEMO-LOCAL-001` (`OWNER`) |
| `recruiter` | `recruiter.demo@example.test` | `CANDIDATE`, `RECRUITER` | `DEMO-LOCAL-001` (`RECRUITER`) |
| `interviewer` | `interviewer.demo@example.test` | `CANDIDATE`, `INTERVIEWER` | `DEMO-LOCAL-001` (`INTERVIEWER`) |
| `candidate` | `candidate.demo@example.test` | `CANDIDATE` | — |
| `outsider` | `outsider.demo@example.test` | `CANDIDATE`, `RECRUITER` | `DEMO-LOCAL-002` (`OWNER`) |
| `locked` | `locked.demo@example.test` | `CANDIDATE` (Status: `LOCKED`) | — |

---

## 3. Khởi chạy Hệ thống

### Cách A — Backend Java Spring Boot (`backend/` — 83/87 route) + Frontend React
```powershell
# Terminal 1 — Build & chạy Java Spring Boot API (cổng 3000)
mvn -B -f backend/pom.xml -pl api -am package -DskipTests
java -jar backend/api/target/*.jar

# Terminal 2 — Chạy Java Spring Boot Worker
mvn -B -f backend/pom.xml -pl worker -am package -DskipTests
java -jar backend/worker/target/*.jar

# Terminal 3 — Frontend React + Vite (http://127.0.0.1:5173)
npm run dev:web
```
*(Ghi chú: 4 route `R53–R56` của Phân hệ D — `evaluations`, `mark-interviewed`, `result/preview`, `result` — hiện vẫn chạy trên bản NestJS đối chiếu ở Cách B.)*

### Cách B — Backend NestJS Đối chiếu (`apps/api`, `apps/worker` — đủ 87/87 route) + Frontend React
```powershell
# Terminal 1 — NestJS API (http://127.0.0.1:3000)
npm run dev:api

# Terminal 2 — NestJS Worker
npm run dev:worker

# Terminal 3 — Frontend React + Vite (http://127.0.0.1:5173)
npm run dev:web
```

---

## 4. Chạy Kiểm thử Tĩnh & Toàn bộ Test Suites (Lab 1–4)

### 4.1 — Static Testing (Lint, TypeScript Typecheck, Format)
```powershell
npm run lint
npm run typecheck
npm run format:check
```

### 4.2 — Backend Java Spring Boot (`backend/` — JUnit 5 + Testcontainers + JaCoCo)
```powershell
# Yêu cầu OpenJDK 21 và Docker đang chạy (dùng Testcontainers PostgreSQL)
npm run backend:verify
# (tương đương: mvn -B -f backend/pom.xml verify)
```
- **Bằng chứng đầu ra:** `backend/*/target/surefire-reports/`, `backend/*/target/failsafe-reports/` và báo cáo coverage **JaCoCo** tại `backend/*/target/site/jacoco/`.

### 4.3 — Lab 3 (Phần A): Bộ Java JUnit 5 Automation (`tests/junit/`)
```powershell
# Chạy 80 Unit Test Rules offline (không cần server, tương thích Java 17+)
mvn -B -f tests/junit/pom.xml test

# Chạy kèm 4 bộ REST API Integration Test vào API thật đang chạy ở cổng 3000
mvn -B -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api
```
- **Bằng chứng XML đầu ra:** `tests/junit/target/surefire-reports/TEST-*.xml`.

### 4.4 — Lab 3 (Phần B): Playwright UI Automation (`tests/e2e/`)
```powershell
npx playwright install chromium   # 1 lần đầu
node --env-file=.env.local-demo ./node_modules/@playwright/test/cli.js test --project=desktop
# Hoặc chạy riêng từng phân hệ:
npx playwright test tests/e2e/module-a.spec.ts --project=desktop
npx playwright show-report reports/e2e/html
```

### 4.5 — Bộ Test TypeScript Đối chiếu (Jest & Vitest)
```powershell
npm run test:unit:ci
npm run test:integration:ci
npm run test:contract:ci
npm run test:web:ci
```

### 4.6 — Đo Hiệu năng, Độ trễ & UX Benchmark CI (`.github/workflows/benchmark.yml`)
- **Workflow GitHub Actions:** `Performance Benchmark CI` tự động chạy trên `push` / `pull_request` vào `main`, định kỳ hàng tuần (`cron: '0 2 * * 1'`) và chạy thủ công qua `workflow_dispatch` (có thể chỉnh `requests`, `concurrency`, `p95_limit_ms`, `run_web_vitals`).
- **3 job chính:** `api-benchmark-spring-boot` (10 kịch bản API Guest/Candidate/Recruiter/Admin gồm upload CV PDF 128 KiB), `web-vitals-benchmark` (Playwright đo `TTFB`, `FCP`, `LCP`, `DCL`, `Load`, `CLS` trên 4 luồng người dùng thật), và `benchmark-gate` (fail CI nếu không đạt ngưỡng tối thiểu).
- **Ngưỡng mặc định bám SRS:**
  - API chuẩn (`PER-2 / NFR02`): `p95 ≤ 1500 ms`, `p99 ≤ 2000 ms`, `errorRate ≤ 1%`, `RPS ≥ 5`.
  - Upload CV PDF (`PER-3 / NFR03`): `p95 ≤ 5000 ms`, `p99 ≤ 5000 ms`, `errorRate ≤ 1%`, `RPS ≥ 0.5`.
  - Web Vitals (React production build): `FCP ≤ 2500 ms`, `LCP ≤ 4000 ms`, `Load ≤ 5000 ms`, `CLS ≤ 0.25`, `JS errors = 0`, `HTTP 5xx = 0`.
- **Chạy local (PowerShell):**
```powershell
# 1. Unit test cho bộ tính toán & harness benchmark (không cần server)
npm run test:benchmark

# 2. Đo hiệu năng API (khi API cổng 3000 đã chạy & seed DB bằng prisma/seed.ts)
$env:SEED_DEMO_PASSWORD="DemoPassword123!"
npm run benchmark:api

# 3. Đo Web Vitals trên trình duyệt thật (khi Web cổng 5173 + API cổng 3000 đã chạy)
$env:SEED_DEMO_PASSWORD="DemoPassword123!"
npm run benchmark:web
```
- **Báo cáo đầu ra:** `reports/performance/api-benchmark.{json,md}` và `reports/performance/web-vitals.{json,md}` (trên CI được in thẳng ra **Job Summary** và lưu thành Artifact 14 ngày).

---

## 5. Xử lý sự cố thường gặp (Troubleshooting)

1. **`mvn -f backend/pom.xml verify` báo lỗi `invalid target release: 21`:**
   - **Nguyên nhân:** Máy đang dùng JDK 17 (đủ cho `tests/junit/` nhưng thiếu cho `backend/`).
   - **Cách sửa:** Cài **OpenJDK 21** và trỏ `JAVA_HOME` tới JDK 21 trước khi build `backend/`.
2. **Vitest lỗi `localStorage.clear` (`Cannot read properties of undefined`):**
   - **Nguyên nhân:** Máy đang chạy Node `v26.x` không khớp `engines` trong `package.json` (`>=24.15 <25`).
   - **Cách sửa:** Dùng **Node.js 24 LTS** (theo file `.nvmrc`).
3. **`npm run typecheck` hoặc Jest báo thiếu `auditLog`, `notification`, `outboxEvent`, `interview` trên `PrismaClient`:**
   - **Cách sửa:** Chạy `npm run db:generate` để tái sinh `node_modules/.prisma/client`.
4. **Playwright báo thiếu Chromium binary:**
   - **Cách sửa:** Chạy `npx playwright install chromium`, hoặc cấu hình `channel: 'msedge'` trên Windows.
5. **Web vẫn hiện dữ liệu giả dù tắt Backend:**
   - **Cách sửa:** Đặt `VITE_ENABLE_DEMO_MOCKS=false` trong `apps/web/.env.local` và restart `npm run dev:web`.
