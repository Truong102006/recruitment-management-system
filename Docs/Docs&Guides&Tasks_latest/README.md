# Docs & Guides & Tasks (Latest) — Nhóm 4 SE113

Thư mục này chứa toàn bộ bộ tài liệu chuẩn hóa, hướng dẫn cài đặt, kế hoạch & đặc tả kiểm thử, bộ 4 bài Lab (kèm Playwright E2E + Java JUnit 5 + Static/Code Review Defect List) và kế hoạch chia việc mới nhất cho Hệ thống Quản lý Tuyển dụng (RMS).

## Cấu trúc thư mục (Đáp ứng đủ 6/6 yêu cầu mới của Giảng viên)

- **`00_Installation_Guide/`** *(Yêu cầu #2: Source code program + installation)*
  - `INSTALLATION_GUIDE.md` & `INSTALLATION_GUIDE.docx`: Hướng dẫn cài đặt từ máy sạch (Docker PostgreSQL/MinIO/Mailpit, `.env`, `db:generate`, `migrate`, `seed-role-demo.mjs` với 7 tài khoản chuẩn) và các lệnh chạy Java JUnit 5 + Playwright UI E2E.
- **`01_SRS/`** *(Yêu cầu #1: Software Requirement Specification)*
  - `SRS_He_Thong_Quan_Ly_Tuyen_Dung_COS.docx`: Đặc tả yêu cầu phần mềm chuẩn mẫu COS SRS (Karl Wiegers), kèm Data Dictionary, Reports, Data Integrity, NFR tinh gọn, tính năng mở rộng (VI/EN, Blog, Tools) và Phụ lục Business Rules + Sơ đồ phân tích.
  - `diagrams/`: 5 sơ đồ Draw.io (`.drawio` + `.png` 2x): Context Diagram, Logical Data Model, Overview Use Case, State Diagram Hồ sơ ứng tuyển, State Diagram Lịch phỏng vấn.
- **`02_TestPlan/`** *(Yêu cầu #3 & #4: Test Plan + Test Case Specification Black-Box/White-Box)*
  - `Test_Plan_He_Thong_Quan_Ly_Tuyen_Dung_v2.docx`: Kế hoạch kiểm thử v2.0 gắn chặt 4 bài Lab, **Java JUnit 5** (`tests/junit/`), **Playwright UI E2E** (`tests/e2e/`), phân công đủ 5 thành viên Nhóm 4 và Ma trận truy vết (RTM).
  - `Test_Case_Specification_BlackBox_WhiteBox.docx`: Tài liệu đặc tả kỹ thuật thiết kế Test Case áp dụng rõ ràng **Black-Box** (EP, BVA, Decision Table, State Transition) và **White-Box** (McCabe Basis Path CFG $V(G)=E-N+2=P+1$, C1/C2/C3 Control Flow, Data Flow `DEF/USE/du-paths`).
- **`03_Labs/`** *(Yêu cầu #4, #5, #6: Labs 1–4 & Static/Code Review Defect List)*
  - `Lab1_BlackBox_TestCases_RMS.xlsx`: 48 Black-Box Test Cases chạy tay trên Webapp chính (`Module_A..Module_D`).
  - `Lab2_Unit_Integration_TestCases_RMS.xlsx`: 80 Unit/Function Test Cases cho 8 hàm nghiệp vụ (`Function1..Function8`).
  - `Lab3_Automation_JUnit_Guide_RMS.docx`: Hướng dẫn kiểm thử tự động hai trụ cột (**Java JUnit 5** tại `tests/junit/` + **Playwright UI E2E** tại `tests/e2e/module-a..d.spec.ts`).
  - `Lab4_Unit_Test_Defect_Log_RMS.xlsx` & `Lab4_System_Test_Defect_Log_RMS.xlsx`: Sổ theo dõi lỗi Unit & System Test.
  - `Lab4_Static_Testing_And_Code_Review_Defect_List.xlsx`: Sổ lỗi **Static Testing** gồm 8 lỗi Document Review (`DOC-REV-01..08` đã `Closed`) và 10 lỗi Static Analysis / Code Review / Clean Code (`CR-DEF-01..10`) phát hiện trên codebase.
  - `Lab4_Test_Report_And_RTM_RMS.docx`: Báo cáo tổng hợp Lab 4, tóm tắt White-Box/Automation/Static Testing và Master Test Catalog từ đầu đến cuối.
  - `results/`: Thư mục nộp kết quả riêng từng phân hệ (`Module_A..Module_D`) giúp 4 thành viên merge PR lên `main` không bị xung đột file nhị phân `.xlsx`.
- **`04_Backlogs_And_Task_Allocation/`**
  - `TaskSheet_Nhom4.docx`
  - `Product_Backlog_Nhom4.xlsx`
  - `Sprint_Backlog_Nhom4.xlsx`
  - `Phan_Cong_Chi_Tiet_Nhom4.docx`
  - `TEAM_WORK_PLAN.md`
  - `AI_AGENT_GUIDE.md` & `AI_AGENT_GUIDE.docx`
  - `PROMPTS_KHOI_TAO_AGENT_4_THANH_VIEN.md`: Bộ 4 prompt khởi tạo chat AI Agent đầy đủ nhất (copy-paste gửi thẳng cho 4 thành viên để bắt đầu làm việc đúng thứ tự file & phạm vi).
