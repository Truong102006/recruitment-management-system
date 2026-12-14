# Thư mục Kết quả Kiểm thử theo Phân hệ (Cơ chế chống xung đột Git)

> **Quy tắc bắt buộc:** 4 thành viên **KHÔNG sửa trực tiếp** vào 4 file Excel/Word chung nằm ở thư mục cha (`03_Labs/*.xlsx`, `03_Labs/*.docx`) khi đang làm việc song song trên nhánh riêng. Git không thể tự merge file nhị phân `.xlsx` / `.docx` — nếu 2 người cùng sửa sẽ bị ghi đè mất bài của nhau!

## Cách nộp kết quả của bạn
1. Mở đúng thư mục phân hệ của mình:
   - **Tô Quang Trường (`24521900`)** -> `Module_A_ToQuangTruong/result_template.md`
   - **Phan Viết Thiện (`24521666`)** -> `Module_B_PhanVietThien/result_template.md`
   - **Đặng Trần Thiện (`24521657`)** -> `Module_C_DangTranThien/result_template.md`
   - **Hồ Đình Phước Thịnh (`24521679`)** -> `Module_D_HoDinhPhuocThinh/result_template.md`
2. Điền đầy đủ 5 phần kết quả thực chạy vào file `result_template.md` đó (kèm file log/report **Java JUnit 5 XML**, **Playwright HTML Report / screenshot**, **Defect Log** và **Code Review / Clean Code** tìm thấy) rồi merge PR lên `main`.
3. Cuối đợt, Team Lead (**Lê Trần Quang Thắng**) sẽ tổng hợp 1 lần duy nhất từ 4 file này vào bộ file Lab chính thức (`Lab1..Lab4` + `Lab4_Static_Testing_And_Code_Review_Defect_List.xlsx`).
