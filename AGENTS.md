# Hướng dẫn agent trong repository

## Kế hoạch hoàn thiện & Bộ 4 bài Lab mới nhất (BẮT BUỘC ĐỌC TRƯỚC)

Trước khi bắt đầu công việc của từng phân hệ (A, B, C, D), mọi AI Agent hỗ trợ thành viên Nhóm 4 phải đọc theo thứ tự:
1. [Hướng dẫn AI Agent Nhóm 4](Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/AI_AGENT_GUIDE.md) (và bản Word `AI_AGENT_GUIDE.docx`)
2. [Kế hoạch phân công ngắn gọn](Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/TEAM_WORK_PLAN.md) & [Phân công chi tiết](Docs/Docs&Guides&Tasks_latest/04_Backlogs_And_Task_Allocation/Phan_Cong_Chi_Tiet_Nhom4.docx)
3. [Hướng dẫn cài đặt & chạy test](Docs/Docs&Guides&Tasks_latest/00_Installation_Guide/INSTALLATION_GUIDE.md), [SRS chuẩn COS v2.0](Docs/Docs&Guides&Tasks_latest/01_SRS/SRS_He_Thong_Quan_Ly_Tuyen_Dung_COS.docx), [Test Plan v2.0](Docs/Docs&Guides&Tasks_latest/02_TestPlan/Test_Plan_He_Thong_Quan_Ly_Tuyen_Dung_v2.docx) & [Đặc tả Black-Box / White-Box](Docs/Docs&Guides&Tasks_latest/02_TestPlan/Test_Case_Specification_BlackBox_WhiteBox.docx)
4. **Kiến trúc hiện tại (`main` @ `8dc61d3`):** Backend chính là **Java 21 + Spring Boot 4.2.0** (`backend/`, `core`/`adapters`/`api`/`worker`, JDBC, Flyway `V1–V7`, Testcontainers, JaCoCo — **83/87 routes**; thiếu 4 route Module D `R53–R56`, xem `UT-DEF-05`). Backend đối chiếu (parity) là **NestJS 11 + TypeScript + Prisma 6.19.0** (`apps/api`, `apps/worker` — **87/87 routes**). Frontend là **React 19.2 + TypeScript + Vite 7** (`apps/web`).
5. **Quy tắc chống xung đột Git & 3 tầng Automation:** Không sửa trực tiếp các file Excel/Word chung trong `Docs/Docs&Guides&Tasks_latest/03_Labs/*.xlsx`; chỉ ghi kết quả thực chạy, JUnit/Playwright report và Code Review/Defect của phân hệ mình vào `Docs/Docs&Guides&Tasks_latest/03_Labs/results/Module_X/result_template.md`, còn code kiểm thử đặt trong `backend/*/src/test/` (Spring Boot JUnit 5 + Testcontainers), `tests/junit/` (Lab 3A Java JUnit 5 — **80/80 offline**) và `tests/e2e/module-x.spec.ts` (Lab 3B Playwright UI E2E).

## Nguồn yêu cầu

Áp dụng cho toàn bộ repository. Trước khi sửa code, đọc [đặc tả](Docs/project-specification.md) và [tiến độ chung](progress/README.md); tra [báo cáo gốc](Docs/Bao_Cao_SE113_Final.md) khi cần ngữ cảnh. Không coi SQL mẫu, endpoint thiết kế hoặc test case trên giấy là phần mềm đã triển khai và kiểm chứng.

## Bắt buộc cập nhật tiến độ

1. Trước khi code, xác định UC/UI hoặc hạng mục hạ tầng liên quan và cập nhật thành `IN_PROGRESS` trong `progress/README.md`. Đây là sổ chung cho BE1/BE2/BE3/FE1/FE2 và mọi AI hỗ trợ; dùng đúng quy tắc và mẫu ở đầu file. `Docs/agent-progress.md` chỉ giữ lịch sử, không thêm báo cáo mới vào đó.
2. Sau mỗi đợt code có ý nghĩa (chức năng, sửa lỗi, refactor, migration), cập nhật tiến độ ngay trong lượt đó. Không cần ghi từng lần lưu file. Trước khi kết thúc lượt có sửa file, kể cả tài liệu, cấu hình hoặc test, phải ghi tiến độ tương ứng.
3. Cập nhật cả bảng trạng thái, công việc đang làm, blocker, bước tiếp theo và thêm nhật ký mới ở đầu phần nhật ký. Ghi người thực hiện/vai trò/AI, thời gian Asia/Saigon, mã FR/BR/UC/UI/TC/EC liên quan, hành vi thay đổi, file đã sửa, lệnh kiểm tra thực chạy, kết quả và đường dẫn bằng chứng nếu có. Phân biệt kết quả trên nhánh cá nhân với phần đã tích hợp main; giữ báo cáo của mọi người khi giải quyết conflict.
4. Chỉ ghi `DONE` khi đáp ứng tiêu chí hoàn thành áp dụng và có bằng chứng. Chưa chạy test phải ghi “chưa chạy” cùng lý do; chưa đo coverage phải ghi “chưa đo”. Mới hoàn thành một phần giữ `IN_PROGRESS` và ghi phần còn thiếu. `BLOCKED` phải có nguyên nhân cụ thể và điều kiện gỡ chặn.
5. Khi đổi schema, constraint, nghiệp vụ, endpoint, DTO, quyền hoặc test contract, cập nhật phần liên quan trong `Docs/project-specification.md`, ghi khác biệt với báo cáo và bổ sung test phù hợp. Không âm thầm thay quy tắc báo cáo gốc.
6. Giữ lịch sử, không xóa tiến độ của người/agent khác. Không tạo SHA, URL CI, kết quả pass hoặc số liệu giả. Phản hồi cuối phải nhất quán với sổ tiến độ.

## Xác minh

Chạy kiểm tra liên quan tới thay đổi khi có công cụ và source. Với thay đổi chỉ tài liệu, kiểm tra nội dung, liên kết và diff; không yêu cầu test ứng dụng chưa tồn tại. Không tự commit, push hoặc deploy chỉ để cập nhật tiến độ.
