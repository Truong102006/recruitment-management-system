# Bằng chứng Lab 3 — lượt chạy chung ngày 27/12/2026

Mã nguồn: commit `7d6ecee` (main `1606757` và PR #26 `e631d4a`). Mỗi lượt dùng PostgreSQL 17.6 tạm, API thật, tắt mock.

| Thư mục | Nội dung | Kết quả |
| --- | --- | --- |
| `JUnit-NestJS/` | JUnit cả nhóm, gồm 80 UTC và 16 ca API của A, B, C, D | 96/96 đạt |
| `JUnit-SpringBoot/` | Cùng bộ test, chạy với API Spring Boot | 96/96 đạt |
| `Playwright-B/` | `module-b.spec.ts`, Chromium desktop, NestJS | 4/4 đạt |
| `Playwright-D-HIRED/` | `module-d.spec.ts`, quyết định HIRED, NestJS | 6/6 đạt |
| `Playwright-D-REJECTED/` | `module-d.spec.ts`, quyết định REJECTED, NestJS | 6/6 đạt |

Đây là lượt chạy lại trên máy Tô Quang Trường, không phải log gốc của Phan Viết Thiện hay Hồ Đình Phước Thịnh.
XML đã bỏ thuộc tính môi trường và log chi tiết. Mở `index.html` trong từng thư mục Playwright để xem báo cáo.
