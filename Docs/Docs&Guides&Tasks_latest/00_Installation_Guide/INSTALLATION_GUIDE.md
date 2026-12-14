# HƯỚNG DẪN CÀI ĐẶT, CHẠY HỆ THỐNG & KIỂM THỬ (INSTALLATION & EXECUTION GUIDE)

- **Hệ thống:** Recruitment Management System (RMS) — Nhóm 4 (SE113)
- **Kiến trúc:** Monorepo npm workspaces (`apps/api` NestJS 11, `apps/worker` NestJS, `apps/web` React 19 + Vite 7), PostgreSQL 17 + Prisma 6.19.0, MinIO S3, Mailpit SMTP, Java JUnit 5 (`tests/junit/`), Playwright E2E (`tests/e2e/`).
- **Ngày cập nhật:** *(Nhóm tự điền)*

---

## 1. Yêu cầu môi trường & Công cụ (Prerequisites)

Cài đặt đầy đủ các công cụ sau trên máy sạch (Windows 10/11 PowerShell hoặc macOS/Linux):

| Công cụ | Phiên bản yêu cầu | Lệnh kiểm tra | Mục đích |
| :--- | :--- | :--- | :--- |
| **Git** | Mới nhất | `git --version` | Clone & đồng bộ nhánh `main` |
| **Node.js & npm** | Node `>=24.15 <25` (`.nvmrc`), npm `11.x` | `node -v && npm -v` | Chạy API, Worker, Web, Jest, Vitest, Playwright |
| **Docker Desktop** | Docker Compose v2 | `docker compose version` | Bật PostgreSQL 17.6, MinIO S3, Mailpit SMTP |
| **OpenJDK & Maven** | Java `17+` & Maven `3.9+` | `java -version && mvn -version` | Chạy bộ **Lab 3 Java JUnit 5** (`tests/junit/`) |
| **Trình duyệt E2E** | Chromium hoặc Microsoft Edge | `npx playwright --version` | Chạy **Playwright UI Automation** (`tests/e2e/`) |

---

## 2. Cài đặt từng bước từ máy sạch (Clean Machine Setup)

Mở PowerShell tại thư mục chứa project (ví dụ `D:\Github Project\He_Thong_Tuyen_Dung`):

### Bước 2.1 — Clone mã nguồn & Cài dependencies
```powershell
git clone <URL_REPO_NHOM_4>
cd He_Thong_Tuyen_Dung
git checkout main
git pull origin main
npm ci
```

### Bước 2.2 — Cấu hình biến môi trường (`.env` và `apps/web/.env.local`)
```powershell
# 1. File .env cho API, Worker & Prisma (cấu hình mặc định khớp compose.yaml)
Copy-Item .env.example .env

# 2. File env cho Frontend React/Vite
Copy-Item apps/web/.env.example apps/web/.env.local
```

> **CỰC KỲ QUAN TRỌNG KHI KIỂM THỬ:** Mở `apps/web/.env.local` và bảo đảm dòng sau là `false` để giao diện gọi **API + PostgreSQL thật**, tuyệt đối không dùng dữ liệu mock:
> ```env
> VITE_API_BASE_URL=http://127.0.0.1:3000
> VITE_ENABLE_DEMO_MOCKS=false
> ```

*(Tùy chọn cho bộ Playwright E2E `auth-roles.spec.ts` / `module-*.spec.ts`)*: Tạo thêm file `.env.local-demo` ở gốc repo (bị Git bỏ qua) với `DATABASE_URL` trỏ vào database `recruitment_demo` trên loopback và mật khẩu seed test (`10–72` UTF-8 bytes):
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
Bảng cổng dịch vụ local sau khi `docker compose up -d --wait` thành công:

| Dịch vụ | Địa chỉ / Cổng | Thông tin đăng nhập mặc định (`.env.example`) |
| :--- | :--- | :--- |
| **PostgreSQL 17.6** | `127.0.0.1:5432` | User: `rms` \| Password: `local_rms_password` \| DB: `recruitment` |
| **MinIO S3 API & Console** | API `http://127.0.0.1:9000` / UI `:9001` | User: `rms_local` \| Password: `local_minio_password` (tạo bucket private `rms-cv`) |
| **Mailpit SMTP & Web UI** | SMTP `127.0.0.1:1025` / UI `http://127.0.0.1:8025` | Không cần mật khẩu; xem email xác thực/đặt lại mật khẩu/thông báo |

### Bước 2.4 — Sinh Prisma Client & Áp dụng Database Migrations
```powershell
# BẮT BUỘC chạy db:generate trước khi typecheck hoặc chạy API/tests
npm run db:generate
npm run db:migrate:deploy
```

### Bước 2.5 — Nạp dữ liệu tài khoản Demo (7 tài khoản chuẩn)
Nếu dùng DB `recruitment_demo` cho kiểm thử phân quyền & Playwright E2E:
```powershell
# Tạo DB recruitment_demo nếu chưa có (chạy 1 lần trong container postgres)
docker compose exec postgres psql -U rms -d recruitment -c "CREATE DATABASE recruitment_demo;"
node --env-file=.env.local-demo ./node_modules/prisma/build/index.js migrate deploy
node --env-file=.env.local-demo scripts/database/seed-role-demo.mjs
```

Danh sách **7 tài khoản mẫu** do `seed-role-demo.mjs` tạo (dùng mật khẩu trong `SEED_DEMO_PASSWORD`):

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

## 3. Khởi chạy Webapp (3 Terminal riêng)

Mở 3 cửa sổ PowerShell tại gốc repository:

```powershell
# Terminal 1 — Backend API (http://127.0.0.1:3000)
npm run dev:api

# Terminal 2 — Background Worker (Outbox / Email / CV Scan)
npm run dev:worker

# Terminal 3 — Frontend React + Vite (http://127.0.0.1:5173)
npm run dev:web
```

Truy cập trình duyệt tại **`http://127.0.0.1:5173`** để kiểm thử thủ công (Lab 1 Black-Box).

---

## 4. Chạy Kiểm thử Tĩnh & Toàn bộ Test Suites (Lab 1–4)

### 4.1 — Static Testing (Lint, TypeScript Typecheck, Format)
```powershell
npm run lint
npm run typecheck
npm run format:check
```

### 4.2 — Unit & Frontend Tests có sẵn (Jest & Vitest)
```powershell
npm run test:unit:ci
npm run test:web:ci
```

### 4.3 — Lab 3 (Phần A): Java JUnit 5 — Unit & API Integration (`tests/junit/`)
```powershell
# Chạy Unit Tests Java Rules (không cần bật server, 80 UTCID khi hoàn thiện đủ 8 lớp)
mvn -f tests/junit/pom.xml test

# Chạy đầy đủ Unit + REST API Integration Tests vào API NestJS thật tại cổng 3000
mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api
```
- **Bằng chứng XML đầu ra:** `tests/junit/target/surefire-reports/TEST-*.xml`.

### 4.4 — Lab 3 (Phần B): Playwright UI Automation Testing Tool (`tests/e2e/`)
Cài browser cho Playwright (chỉ cần chạy 1 lần đầu trên máy sạch):
```powershell
npx playwright install chromium
```
Chạy bộ E2E trên UI thật (đã bật API + Web với `VITE_ENABLE_DEMO_MOCKS=false`):
```powershell
# Chạy toàn bộ test E2E desktop
node --env-file=.env.local-demo ./node_modules/@playwright/test/cli.js test --project=desktop

# Chạy riêng một phân hệ (ví dụ Phân hệ A)
npx playwright test tests/e2e/module-a.spec.ts --project=desktop

# Mở báo cáo HTML trực quan sau khi chạy xong
npx playwright show-report reports/e2e/html
```
- **Bằng chứng đầu ra:** `reports/e2e/html/index.html`, `reports/e2e/junit.xml` và thư mục `reports/e2e/artifacts/`.

---

## 5. Xử lý sự cố thường gặp (Troubleshooting)

1. **Lỗi `npm run typecheck` báo thiếu `auditLog`, `notification`, `outboxEvent` trên `PrismaClient`:**
   - **Nguyên nhân:** `node_modules/.prisma/client` chưa được tái sinh theo `prisma/schema.prisma` mới nhất.
   - **Cách sửa:** Chạy `npm run db:generate` rồi chạy lại `npm run typecheck`.
2. **Playwright báo thiếu binary `chrome-headless-shell` / Chromium:**
   - **Cách sửa:** Chạy `npx playwright install chromium`, hoặc trên Windows đã cài Microsoft Edge có thể truyền cấu hình `channel: 'msedge'` khi khởi tạo browser.
3. **`seed-role-demo.mjs` báo lỗi `Role demo seed requires the local recruitment_demo database`:**
   - **Nguyên nhân:** Chạy thiếu cờ `--env-file=.env.local-demo` hoặc tên DB khác `/recruitment_demo`.
   - **Cách sửa:** Kiểm tra chuỗi `DATABASE_URL` trong `.env.local-demo` và `SEED_DEMO_PASSWORD` dài 10–72 byte.
4. **Màn hình Web hiển thị dữ liệu giả dù Backend đang tắt:**
   - **Nguyên nhân:** `VITE_ENABLE_DEMO_MOCKS=true` đang bật trong `apps/web/.env.local`.
   - **Cách sửa:** Đặt `VITE_ENABLE_DEMO_MOCKS=false` và khởi động lại `npm run dev:web`.
