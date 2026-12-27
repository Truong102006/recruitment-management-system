# Docs & Guides & Tasks (Latest) — Nhóm 4 SE113

Thư mục này chứa toàn bộ bộ tài liệu chuẩn hóa, hướng dẫn cài đặt, kế hoạch & đặc tả kiểm thử, bộ 4 bài Lab đã hợp nhất kết quả thực tế (kèm Java 21 Spring Boot Backend + Lab JUnit 5 + Playwright E2E + Static/Code Review Defect List) và kế hoạch chia việc cho Hệ thống Quản lý Tuyển dụng (RMS).

> **Kiến trúc thực tế (`main` @ `8dc61d3`):** Backend chính là **Java 21 + Spring Boot 4.2.0** (`backend/`, 83/87 routes, JDBC, Flyway `V1–V7`, Testcontainers, JaCoCo); bản đối chiếu là **NestJS 11 + TypeScript + Prisma 6.19.0** (`apps/api`, `apps/worker`, 87/87 routes); Frontend là **React 19.2 + TypeScript + Vite 7** (`apps/web`).

## Cấu trúc thư mục (Đáp ứng đủ 6/6 yêu cầu mới của Giảng viên)

- **`00_Installation_Guide/`** *(Yêu cầu #2: Source code program + installation)*
  - `INSTALLATION_GUIDE.md` & `INSTALLATION_GUIDE.docx`: Hướng dẫn cài đặt từ máy sạch (Docker PostgreSQL/MinIO/Mailpit, `.env`, backend Java 21 Spring Boot & NestJS parity, `seed-role-demo.mjs` với 7 tài khoản chuẩn), các lệnh chạy test và lưu ý JDK 17 vs 21 / Node 24 vs 26.
- **`01_SRS/`** *(Yêu cầu #1: Software Requirement Specification)*
  - `SRS_He_Thong_Quan_Ly_Tuyen_Dung_COS.docx`: Đặc tả yêu cầu phần mềm chuẩn mẫu COS SRS (Karl Wiegers), đồng bộ kiến trúc Java 21 Spring Boot + NestJS parity, 26 bảng DB, HTTP 201/202 đăng ký, BR15 email 254 / password 8–72B, Data Dictionary, Reports, Data Integrity, NFR tinh gọn, tính năng mở rộng (VI/EN, Blog, Tools) và Phụ lục Business Rules + Sơ đồ phân tích.
  - `diagrams/`: 5 sơ đồ Draw.io (`.drawio` + `.png` 2x): Context Diagram, Logical Data Model, Overview Use Case, State Diagram Hồ sơ ứng tuyển, State Diagram Lịch phỏng vấn.
- **`02_TestPlan/`** *(Yêu cầu #3 & #4: Test Plan + Test Case Specification Black-Box/White-Box)*
  - `Test_Plan_He_Thong_Quan_Ly_Tuyen_Dung_v2.docx`: Kế hoạch kiểm thử v2.0 cập nhật backend Java 21 Spring Boot (`83/87` routes) + NestJS parity (`87/87`), 3 tầng automation (Spring Boot Testcontainers/JaCoCo + `tests/junit/` + `tests/e2e/`), phân công 5 thành viên và Ma trận truy vết (RTM).
  - `Test_Case_Specification_BlackBox_WhiteBox.docx`: Tài liệu đặc tả kỹ thuật thiết kế Test Case **Black-Box** (EP, BVA, Decision Table, State Transition) và **White-Box** ánh xạ trực tiếp sang Java core (`JobRules.validateSalary` V(G)=7, `ApplicationRules.directCvReplace` V(G)=6, `InterviewRules.validateSchedule` V(G)=10, `InterviewRules.joinTtlSeconds` V(G)=4).
- **`03_Labs/`** *(Yêu cầu #4, #5, #6: Labs 1–4 & Static/Code Review Defect List — đã hợp nhất kết quả)*
  - `Lab1_BlackBox_TestCases_RMS.xlsx`: 48 Black-Box Test Cases (`Module_A..Module_D`) — **37 Pass / 0 Fail / 11 Untested (`77.08%`)**.
  - `Lab2_Unit_Integration_TestCases_RMS.xlsx`: 80 Unit/Function Test Cases (`Function1..Function8`) — **80/80 Passed (`100%`)**.
  - `Lab3_Automation_JUnit_Guide_RMS.docx`: Hướng dẫn & tổng hợp kiểm thử tự động 3 tầng (Spring Boot backend + `tests/junit/` **80/80 offline** + Playwright E2E).
  - `Lab4_Unit_Test_Defect_Log_RMS.xlsx` & `Lab4_System_Test_Defect_Log_RMS.xlsx`: Sổ theo dõi lỗi Unit (`UT-DEF-01..04`, `UT-A-J01..03` Closed; `UT-DEF-05` Closed trên `feat/module-d` sau khi bổ sung R53–R56) & System Test (`ST-DEF-01,02`, `DEF-A-12`, `ST-A-J01..03`, `CR-B-NEW-07` Closed; `ST-DEF-03` đến `ST-DEF-05` Closed trên `feat/module-d` sau khi kiểm UI23 và Mailpit).
  - `Lab4_Static_Testing_And_Code_Review_Defect_List.xlsx`: Sổ lỗi **Static Testing** gồm `DOC-REV-01..08` (Closed) và 32 mã `CR-DEF`/`CR-*-NEW`/`CR-A-J*` (Closed).
  - `Lab4_Test_Report_And_RTM_RMS.docx`: Báo cáo tổng hợp Lab 4 hợp nhất kết quả 4 Phân hệ, White-Box/Automation/Static Testing, giới hạn tồn đọng trung thực và Master Test Catalog.
  - `results/`: Bằng chứng gốc của từng phân hệ (`Module_A..Module_D/result_template.md`) giữ nguyên vẹn.
- **`04_Backlogs_And_Task_Allocation/`**
  - `TaskSheet_Nhom4.docx`
  - `Product_Backlog_Nhom4.xlsx`
  - `Sprint_Backlog_Nhom4.xlsx`
  - `Phan_Cong_Chi_Tiet_Nhom4.docx`
  - `TEAM_WORK_PLAN.md`
  - `AI_AGENT_GUIDE.md` & `AI_AGENT_GUIDE.docx`
  - `PROMPTS_KHOI_TAO_AGENT_4_THANH_VIEN.md`: Bộ 4 prompt khởi tạo chat AI Agent đầy đủ nhất (copy-paste gửi thẳng cho 4 thành viên để bắt đầu làm việc đúng thứ tự file & phạm vi).
