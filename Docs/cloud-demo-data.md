# Dữ liệu demo trên database cloud

Bộ dữ liệu `rms-cloud-demo-v1` được tạo trên Neon trong database được chỉ định bởi `DATABASE_URL` của `.env`. API NestJS đang sử dụng bộ dữ liệu này. PostgreSQL local và MinIO local không được dùng để lưu dữ liệu của bộ demo này.

Các bản ghi có nhãn `[DEMO CLOUD]`, mã số thuế `DEMO-CLOUD-*` hoặc định danh UUID riêng. Đây là dữ liệu tổng hợp, không phải hồ sơ hay quyết định tuyển dụng thật. Các số liệu dưới đây được ghi sau lượt seed và kiểm tra ngày 21/12/2026, không thay cho nghiệm thu UC hoặc Lab.

## Tài khoản

Mật khẩu chung lấy từ `SEED_DEMO_PASSWORD` trong file riêng `.env.local-demo`. Script chỉ đọc mật khẩu từ file đó. Kết nối database của seed luôn lấy từ `.env`, không lấy kết nối local trong `.env.local-demo`. Không lưu mật khẩu vào báo cáo hoặc Git.

| Email | Dùng để demo |
|---|---|
| `admin.demo@example.test` | Duyệt doanh nghiệp, quản lý user/tin, audit và sự kiện |
| `owner.demo@example.test` | Chủ doanh nghiệp chính, quản lý thành viên |
| `recruiter.demo@example.test` | Tin tuyển dụng, hồ sơ, lịch, điểm danh, công bố kết quả và thống kê |
| `interviewer.demo@example.test` | Lời mời phỏng vấn, lịch và phiếu đánh giá được phân công |
| `interviewer2.demo@example.test` | Thêm người phỏng vấn vào một lịch mới |
| `candidate.demo@example.test` | CV, 19 hồ sơ nhiều trạng thái, lịch, thông báo và tin đã lưu |
| `candidate2.demo@example.test` | Ứng viên có CV sẵn để nộp hồ sơ mới |
| `candidate3.demo@example.test` | Upload, tải và xóa CV hoặc thử nộp hồ sơ mới |
| `outsider.demo@example.test` | Recruiter doanh nghiệp khác, kiểm tra giới hạn quyền |
| `locked.demo@example.test` | Tài khoản khóa, đăng nhập bị từ chối |
| `unverified.demo@example.test` | Tài khoản chưa xác minh, kiểm tra các hạn chế tương ứng |
| `ownerpending.demo@example.test` | Doanh nghiệp chờ duyệt |
| `ownerrejected.demo@example.test` | Doanh nghiệp bị từ chối, chỉnh sửa và gửi duyệt lại |
| `ownersuspended.demo@example.test` | Doanh nghiệp đình chỉ |
| `ownertransfer.demo@example.test` | Chủ doanh nghiệp dành riêng cho demo chuyển OWNER |
| `transfermember.demo@example.test` | Thành viên nhận quyền OWNER trong doanh nghiệp chuyển giao |

Nếu tài khoản có nhiều doanh nghiệp, chọn **[DEMO CLOUD] Talento Technology**, mã `DEMO-CLOUD-001`, tại bộ chọn doanh nghiệp ở thanh bên. Dữ liệu có sẵn ngoài namespace demo vẫn được giữ lại nên có thể còn các doanh nghiệp cũ trong danh sách.

## Dữ liệu có sẵn

- 16 tài khoản demo, các role và membership tương ứng. Một số tài khoản demo đã tồn tại trước khi seed nên tổng số user cloud tăng từ 14 lên 23.
- 6 doanh nghiệp demo gồm APPROVED, PENDING, REJECTED, SUSPENDED và doanh nghiệp riêng cho chuyển OWNER.
- 36 tin demo, gồm tin nháp, đóng, hết hạn và tin của doanh nghiệp đình chỉ. Tin công khai có nhiều địa điểm, loại hợp đồng, REMOTE/HYBRID/ON_SITE, VND/USD và lương thỏa thuận, đủ thử phân trang.
- 9 CV PDF READY cho 3 ứng viên, cộng bản chờ upload, bị từ chối và đã xóa. PDF READY có nội dung thật, checksum và byte được lưu ở cloud PostgreSQL. Chúng được tạo trực tiếp dưới dạng fixture, không tuyên bố đã qua dịch vụ quét virus bên ngoài.
- 19 hồ sơ ứng tuyển và lịch sử trạng thái, 3 yêu cầu thay CV, 5 tin đã lưu.
- 15 lịch phỏng vấn, participant, giữ chỗ và 4 phiếu đánh giá.
- 52 thông báo ban đầu gồm đã đọc/chưa đọc, audit có ghi rõ nguồn seed, sự kiện DONE và một sự kiện FAILED để thử chức năng retry. Email FAILED có nhãn `DEMO_NOT_SENT`, không có email seed nào bị ghi là đã giao thật.

Manifest tại `reports/cloud-demo/manifest.json` chứa ID và đường dẫn liên quan đến từng kịch bản, không có password hoặc cookie. File report bị Git bỏ qua. Các thao tác demo sau đó có thể làm thay đổi số lượng và trạng thái.

## Thứ tự demo các chức năng

| Phạm vi | Tài khoản và dữ liệu nên chọn |
|---|---|
| UC01, UC05 tạo/sửa/công bố/đóng/tìm tin | Recruiter, tin nháp số 31 hoặc tạo tin mới. Candidate/khách tìm `[DEMO CLOUD]` và thử các bộ lọc |
| UC04 đăng ký/đăng nhập/reset | Tài khoản demo có sẵn để login. Dùng email thử riêng cho đăng ký; `locked` và `unverified` cho trường hợp bị giới hạn |
| UC10, UC11 quản trị/công ty/thành viên | Admin duyệt công ty PENDING. OWNER quản lý thành viên. `ownertransfer` chuyển quyền cho `transfermember` |
| UC06, UC12 profile và CV | Candidate cập nhật profile hoặc dùng `candidate3` upload/xóa CV không bị tham chiếu. Các CV v1 đang được hồ sơ dùng nên hệ thống phải chặn xóa |
| UC02 nộp hồ sơ mới | Candidate2 hoặc candidate3 chọn tin còn hạn và CV READY |
| UC07 xét duyệt/rút hồ sơ | Hồ sơ `submitted` để chuyển SCREENING, `cv-pending` để duyệt thay CV, `shortlisted` để tạo lịch mới |
| UC08 phản hồi/đổi/hủy lịch | `proposal` cho lời mời PENDING, `confirmed` cho đổi hoặc hủy, `replacement` cho đề xuất thay lịch cũ |
| UC03 vào phòng | `join-now` được tạo trong cửa sổ tham gia tại thời điểm seed. Sau khi cửa sổ đóng cần đặt lịch mới hoặc tạo bộ fixture mới, seed lặp giữ nguyên lịch đã có |
| UC13 điểm danh/đánh giá | Recruiter mở lịch `evaluation`, điểm danh ATTENDED. Interviewer mở màn hình đánh giá của cùng lịch. `ready-complete` có sẵn attendance và phiếu để recruiter hoàn tất |
| UC09 công bố kết quả | `interviewed` có lịch COMPLETED và phiếu đánh giá để preview/công bố. `hired` và `rejected` có kết quả công khai mẫu |
| UC14, UC15 lưu tin/thông báo | Candidate có 5 tin đã lưu và thông báo đã đọc/chưa đọc để mở chi tiết hoặc đánh dấu đã đọc |
| UC16 thống kê | Recruiter chọn công ty chính và khoảng thời gian 30 ngày gần nhất, có dữ liệu các giai đoạn và kết quả |
| Các trường hợp lịch khác | `expired`, `declined`, `cancelled`, `no-show`, `withdrawn` để xem dữ liệu và hành vi giới hạn theo trạng thái |
| Phân quyền | Outsider không được đọc hồ sơ riêng của công ty chính. Candidate không được xem ghi chú đánh giá nội bộ |
| VI/EN, Blog và Tools | Dữ liệu nội dung của các tiện ích này nằm trong frontend. Không có bảng database tương ứng để seed |

## Lưu PDF trên cloud

Migration `20261221162000_cloud_cv_object_storage` thêm bảng `cv_object` với khóa `(object_key, version_id)`, nội dung `bytea` từ 1 byte đến 10 MiB. `CV_STORAGE_DRIVER=postgres` trong `.env` chọn adapter này. Các driver local/S3 vẫn có thể được chọn cho môi trường riêng. Không có thay đổi chủ đích ở API upload/download, quyền sở hữu, thời hạn URL ký hoặc giới hạn dung lượng.

Driver PostgreSQL phù hợp bộ demo nhỏ. Cần theo dõi dung lượng và backup database khi dùng nhiều tệp. Java Spring Boot đang migration chưa hỗ trợ driver này. Runtime demo hiện tại dùng NestJS.

## Chạy và kiểm tra

Lệnh dưới dùng `.env` ở thư mục gốc. Không chạy các script reset database hoặc bộ E2E có cleanup local lên cloud dùng chung.

```powershell
# Xem kế hoạch và đếm dữ liệu, chưa ghi
node --env-file=.env scripts/database/seed-cloud-demo.mjs

# Chỉ định đúng hostname lấy từ DATABASE_URL trong .env
node --env-file=.env scripts/database/seed-cloud-demo.mjs --apply --host=<hostname-cloud>

# Sau khi seed hoàn tất và API/web đang chạy
node --env-file=.env scripts/database/verify-cloud-demo.mjs
node scripts/database/verify-cloud-demo-ui.mjs
```

Seed được chạy trong một transaction, có khóa chống hai lượt seed đồng thời. Chạy lại giữ các bản ghi demo đã có, không nhân đôi hoặc phục hồi trạng thái người demo đã thay đổi. Mật khẩu của đúng 16 email demo được đặt lại theo biến riêng khi chạy `--apply`. Nên chờ seed hoàn tất trước khi đăng nhập để tránh chờ khóa user trong transaction.

Kết quả API và kiểm tra trình duyệt nằm trong `reports/cloud-demo/verification.json`, `reports/cloud-demo/browser.json` cùng thư mục ảnh `screenshots/`. Lượt kiểm API bao gồm tạo, tải và xóa một CV kiểm tra qua API. Sau đó có thêm metadata của CV đã xóa và outbox phát sinh, không phải bản ghi seed trùng.

## Tác vụ nền và dịch vụ bên ngoài

Database và PDF của bộ demo nằm trên Neon. SMTP vẫn đang cấu hình Mailpit trên máy, Jitsi riêng chưa được cấu hình. Worker cloud hiện chưa chạy. Thông báo seed hiển thị được, còn thông báo/email phát sinh từ thao tác mới có thể chờ worker. Việc kiểm tra cấp token join không chứng minh truyền media hai chiều. Cần SMTP và Jitsi phù hợp trước khi nghiệm thu giao email và video thực tế.
