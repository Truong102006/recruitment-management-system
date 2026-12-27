# Tự kiểm tra 4 Lab phân hệ A trên máy của Trường

Mốc so sánh là bộ [SpringBoot_Final ngày 24/12/2026](../outputs/Module_A_24521900_SpringBoot_Final/result_template.md). Số bên dưới là kết quả mốc. Chỉ đánh dấu đạt sau khi tự quan sát. Lab 1 làm trực tiếp trên web, Lab 2 đọc ma trận và chạy từng ca, Lab 3 tự khởi chạy automation, Lab 4 kiểm tra mã nguồn, lỗi và số liệu. Có thể bắt đầu với Lab 2 ngay khi Docker đang tắt.

## 0. Mở đúng môi trường

Mở thư mục recruitment-management-system trong VS Code. Chọn Terminal → New Terminal → PowerShell. Mỗi cửa sổ bắt đầu ở thư mục gốc có package.json và backend. Nếu cần, chạy

```powershell
Set-Location 'C:\Users\ASUS\Documents\Ki_5_UIT\SE113-TEST-PM\recruitment-management-system'
java -version
mvn -version
node -v
```

Dùng JDK 21, Maven 3.9 và Node đã cài trên máy. Bản ngày 24/12 dùng Spring Boot. Hướng dẫn NestJS cũ trong một số biểu mẫu sẽ khởi động backend khác. Máy này có sẵn hai JAR ngày 24/12 trong backend/api/target và backend/worker/target. Dùng chúng để so với bản bàn giao. Nếu build lại bằng mã mới, ghi rõ commit và ngày chạy. Kiểm tra bằng `git status -sb` và `git log -1 --oneline`. Workspace gốc lúc soạn có ba file Java phỏng vấn chưa được Git theo dõi sau lần merge trước, nên việc build lại ở đây có thể cho kết quả khác bản bàn giao.

1. Mở Docker Desktop, đợi Engine chạy. Tại terminal 1, kiểm tra hai container riêng của lần kiểm thử trước.
   
```powershell
docker ps -a --filter name=rms-a-java --format '{{.Names}} {{.Status}}'
docker start rms-a-java-roles rms-a-java-mail
docker port rms-a-java-roles
docker port rms-a-java-mail
docker exec rms-a-java-roles pg_isready -U rms -d recruitment_demo
docker exec rms-a-java-roles psql -U rms -d recruitment_demo -c "SELECT email FROM user_account WHERE email LIKE '%.demo@example.test' ORDER BY email"
```

Cần thấy PostgreSQL 55435, SMTP 1025, Mailpit 8025, accepting connections và 7 email demo. Nếu Docker báo thiếu container, kiểm tra đúng Docker context trên máy đã chạy Lab. Các lệnh bên dưới dành riêng cho hai container này. Không chọn database khác trong .env. Xem mật khẩu demo ở SEED_DEMO_PASSWORD trong .env.local-demo, không đưa giá trị này vào ảnh hoặc báo cáo.

2. Mở lần lượt 4 terminal. Mỗi terminal chạy **một dòng tương ứng**. Script [module-a-local.ps1](../scripts/module-a-local.ps1) nạp biến môi trường trong tiến trình hiện tại, trỏ API, worker và trình duyệt vào môi trường local. Nếu PowerShell chặn script, có thể mở terminal bằng `powershell.exe -NoProfile -ExecutionPolicy RemoteSigned` rồi chạy lệnh trong phiên đó.

| Terminal | Lệnh | Dấu hiệu sẵn sàng |
|---|---|---|
| 1 | `& .\scripts\module-a-local.ps1 api` | Spring báo Started. Mở http://127.0.0.1:3000/api/jobs thấy JSON |
| 2 | `& .\scripts\module-a-local.ps1 worker` | Worker báo Started, không lặp lỗi DB hoặc SMTP |
| 3 | `& .\scripts\module-a-local.ps1 web` | Mở http://127.0.0.1:5173 |
| 4 | `& .\scripts\module-a-local.ps1 test` | Thấy QA ready. Chạy JUnit live và Playwright ngay trong terminal này |

Nếu DB còn mới và chưa có tài khoản, chỉ sau khi API đã tạo bảng và terminal 4 báo QA ready, chạy `node scripts/database/seed-role-demo.mjs` tại terminal 4. Nếu đã có đủ 7 email thì bỏ qua. Mailpit ở http://127.0.0.1:8025. Dùng 127.0.0.1 nhất quán cho web, kể cả các tab mới. Không đổi sang localhost giữa chừng vì cookie phiên có thể khác.

3. Mở Chrome hoặc Edge. Nhấn F12 → Network → Fetch/XHR, bật Preserve log, xóa danh sách request cũ. Bấm từng request, xem Headers → Status Code và Response. Tránh chụp cookie, token, mật khẩu hoặc URL chứa mã xác minh. Mỗi vai trò dùng một hồ sơ trình duyệt khác nhau. Hai cửa sổ ẩn danh cùng trình duyệt có thể dùng chung phiên.
4. Trong terminal 4 tạo chỗ lưu riêng. Thư mục này giữ ảnh và ghi chú của lần kiểm tra hiện tại.

```powershell
$final = 'outputs/Module_A_24521900_SpringBoot_Final'
$run = 'reports/manual-A-' + (Get-Date -Format 'yyyyMMdd-HHmmss')
New-Item -ItemType Directory -Path $run
Copy-Item "$final/Lab1*.xlsx" -Destination $run
Copy-Item "$final/Lab2*.xlsx" -Destination $run
Invoke-Item $run
```

Trên bản sao Lab 1 xóa kết quả cũ ở F10:H23 sau khi xem mẫu. Ghi ngày thực chạy, kết quả, HTTP, tên ảnh và điều kiện chưa xác minh. Lab 2 dùng bản sao, chỉ xóa F40:O41 của Function1 và Function2. Không ghi đè công thức hoặc bộ Final. Nếu chưa đủ dữ liệu thì ghi Chưa kiểm hoặc Blocked trong ghi chú. Nếu kết quả thực tế khác mong đợi thì ghi Fail và lưu bằng chứng.

## 1. Lab 1 — tự thao tác 14 ca

Mở [Excel Lab 1](../outputs/Module_A_24521900_SpringBoot_Final/Lab1_BlackBox_TestCases_RMS.xlsx) → Module_A, dòng 10–23. Đọc C (bước làm), D (mong đợi), E (phụ thuộc). Ảnh mốc nằm trong Evidence/Screenshots. Mỗi tên ngắn như owner ở dưới nghĩa là owner.demo@example.test. Mật khẩu dùng chung lấy từ cấu hình demo. Với tài khoản tự tạo dùng mật khẩu riêng.

**Thứ tự gợi ý** — A02 → A01 → A03 → A04 → A06 → A07 → A09 → A08 → A05 → A10 → A11 → A12–14. Cách này giữ tin còn mở trong lúc tìm kiếm và tránh nhầm công ty chờ duyệt với công ty demo đã duyệt.

| Ca | Thao tác cụ thể | Điều kiện đạt |
|---|---|---|
| BB-A01 | /register, điền họ tên, email mới như truong-2601@example.test, chọn ứng viên, nhập và xác nhận Abc12345. Gửi, kiểm tra Network, mở thư mới nhất đúng người nhận trên Mailpit và bấm link. Đăng nhập, thử vào /admin/users. Đăng xuất rồi đăng ký lại cùng email. | POST /api/auth/register mới 201, trang báo thành công, xác minh 200, vào /candidate/profile được, bị chặn ở /403 khi vào trang admin. Trùng email trả 202. D10 cá nhân dùng 201 theo đặc tả dòng 3074. |
| BB-A02 | /register, điền hợp lệ mọi ô khác. Thử Abc1234 rồi chuỗi 73 byte ở dưới, lặp đúng mật khẩu xác nhận. | Hiển thị lỗi tương ứng tối thiểu 8 ký tự và tối đa 72 byte. UI chặn trước khi gửi nên không có POST. JUnit gọi thẳng API thì mong đợi 400. |
| BB-A03 | /login, thử candidate với mật khẩu sai. Sau đó dùng locked với mật khẩu đúng. | Cả hai POST login trả 401, không vào được hồ sơ. Mở /api/auth/session cùng cửa sổ thấy 401. |
| BB-A04 | Giữ phiên đăng nhập của tài khoản tự tạo A01 ở cửa sổ thường. Mở ẩn danh /forgot-password, nhập email đó, gửi yêu cầu. Mở liên kết từ thư mới trong cửa sổ ẩn danh, đặt mật khẩu mới khác mật khẩu cũ. | Yêu cầu 202, lưu mật khẩu 200. Mở /api/auth/session ở cửa sổ thường thấy 401. Đăng nhập lại bằng mật khẩu mới thành công. Dùng tài khoản tự tạo để tránh đổi mật khẩu demo. |
| BB-A05 | recruiter → /recruiter/company → Tạo doanh nghiệp. Tên QA Truong 2601, mã thuế có khoảng trắng hai đầu như “  qa-2601  ”, địa chỉ 123 Local QA Address. Thay hậu tố mỗi lần. | POST trả 201. Response có taxCode QA-2601 và approvalStatus PENDING, UI báo chờ duyệt. Xem truy vấn bên dưới để xác minh đúng một OWNER là người tạo. |
| BB-A06 | owner → /recruiter/members, chọn DEMO-LOCAL-001. Kiểm tra nút vô hiệu hóa chính OWNER. Thêm một tài khoản thử đã xác minh chưa thuộc công ty, vô hiệu hóa rồi kích hoạt lại. Chuyển quyền cho recruiter và xác nhận. Đăng nhập bằng recruiter ở hồ sơ khác rồi chuyển lại owner. | Nút vô hiệu OWNER cuối bị khóa. Thêm thành viên trả 201, nút đổi trạng thái đúng. Sau mỗi lần chuyển, chỉ có một OWNER hoạt động. Kiểm tra đã trả quyền cho owner trước khi chạy tiếp. |
| BB-A07 | recruiter → /recruiter/jobs, chọn công ty đã duyệt DEMO-LOCAL-001, tạo tin. Thử tiêu đề 123456789 rồi công bố. Sửa thành QA Truong Frontend 2601, mô tả hơn 100 ký tự, địa điểm HCMC, số lượng 5, toàn thời gian, hạn sau 8 ngày. Lưu nháp rồi bấm công bố và xác nhận. | Tiêu đề ngắn bị chặn. Tạo nháp 201, công bố 200. Tìm thấy tin trên /jobs theo tiêu đề. Ghi lại ID tin. |
| BB-A08 | Sau A09, mở tin vừa tạo trong /recruiter/jobs. Chọn đóng, nhập lý do QA completed for this job, xác nhận. | Đóng trả 200. Tin đã đóng không sửa được. E2E-A02 kiểm tra thêm POST công bố lại với phiên bản mới nhất trả 409. Nếu UI ẩn nút, chỉ ghi nhận phần giao diện. |
| BB-A09 | /jobs, tìm từ khóa riêng của tin A07 trước. Để so đúng mốc, cần bộ dữ liệu 25 tin phù hợp cùng tiền tố, lọc lương 25000000–30000000 VND, 20 tin/trang. Xem trang sau và đối chiếu ID. | Không có tin ẩn, trang 1 có 20, trang 2 có 5, không trùng. Một tin A07 chỉ đủ thử tìm kiếm. Dùng E2E-A05 ở Lab 3 để tự tạo bộ dữ liệu tạm và kiểm đủ phân trang. |
| BB-A10 | admin → /admin/companies, tìm đúng công ty thử A05 và duyệt. Dùng tài khoản có quyền đăng một tin cho công ty đó, kiểm tra tin đang hiện ở /jobs. Admin đình chỉ kèm lý do, tìm lại tin, sau đó gỡ đình chỉ kèm lý do. Mở /admin/audit, lọc bằng ID công ty và COMPANY. | Tin đang hiện biến mất khi đình chỉ. Nhật ký có companies.approve, companies.suspend, companies.unsuspend. Nếu thiếu tin đang công bố, dùng E2E-A03 để kiểm đầy đủ. |
| BB-A11 | Cửa sổ 1 đăng nhập tài khoản thử A01. Cửa sổ 2 dùng admin vào /admin/users, tìm đúng email thử, khóa kèm lý do. Kiểm tra phiên cửa sổ 1. Sau đó mở khóa tài khoản thử. | Phiên cũ trả 401, có users.lock. Phần bảo vệ ADMIN cuối kiểm bằng bài Spring ở Lab 4 trên DB Testcontainers hoặc E2E-A03 trên DB demo, mong đợi 409. |
| BB-A12 | Trang chủ tiếng Việt, chuyển EN, mở /jobs và F5. Chuyển về VI. | Ngôn ngữ EN vẫn giữ khi tải lại. F12 → Elements xem thuộc tính lang của html từ en trở lại vi. |
| BB-A13 | /blog, bấm lần lượt Bí kíp tìm việc, Chế độ lương thưởng, Kiến thức chuyên ngành, Hành trang nghề nghiệp, Thị trường và xu hướng tuyển dụng, Định hướng nghề nghiệp. Mở bài “Nhân viên bán hàng là gì?”, đóng. F12 → Ctrl+Shift+M thử chiều rộng 1280 và 390 px. | Tiêu đề đổi đúng chuyên mục, hộp bài viết mở và đóng được ở cả hai kích thước. |
| BB-A14 | /tools/interview-questions chọn Frontend. Tới /tools/mbti-test chọn A cho tất cả câu và bấm xem kết quả. Tới /tools/skills chọn Frontend Engineer. | Có câu Virtual DOM và Real DOM, MBTI trả ESTJ cùng gợi ý nghề nghiệp, trang kỹ năng có React Ecosystem. |

Tạo đúng chuỗi A02 bằng PowerShell, dán vào cả hai ô mật khẩu.

```powershell
$sample = ([string][char]0x1EA5) * 24 + 'x'
[Text.Encoding]::UTF8.GetByteCount($sample)
Set-Clipboard -Value $sample
```

Đối chiếu DB chỉ đọc, thay email và mã thuế bằng dữ liệu bạn vừa nhập. Sau khi xác minh, consumed_at có thời điểm sử dụng. Truy vấn công ty cần trả owners = 1 và creator_is_owner = t.

```powershell
docker exec rms-a-java-roles psql -U rms -d recruitment_demo -c "SELECT u.email, t.purpose, t.consumed_at FROM user_account u JOIN auth_token t ON t.user_id=u.id WHERE u.email='truong-2601@example.test' AND t.purpose='VERIFY_EMAIL'"
docker exec rms-a-java-roles psql -U rms -d recruitment_demo -c "SELECT c.tax_code, count(*) AS owners, bool_or(m.user_id=c.created_by) AS creator_is_owner FROM company c JOIN company_membership m ON c.id=m.company_id WHERE c.tax_code='QA-2601' AND m.active AND m.role='OWNER' GROUP BY c.tax_code"
```

## 2. Lab 2 — tự kiểm từng cột UTCID

Không cần Docker, API hoặc mật khẩu. Mở [Excel Lab 2](../outputs/Module_A_24521900_SpringBoot_Final/Lab2_Unit_Integration_TestCases_RMS.xlsx). Chọn Function1 hoặc Function2. Đọc dọc từng cột F–O, từ UTCID01 đến UTCID10. Dấu O chỉ điều kiện hoặc kết quả được chọn. Dòng 39 phân loại N thông thường, A bất thường, B biên. Dòng 40 ghi P hoặc F, dòng 41 ghi ngày. Dữ liệu không hợp lệ bị từ chối đúng yêu cầu vẫn là P.

| UTCID | Function1 – JobPublicationRulesTest | Function2 – AuthRulesTest | Kỳ vọng của cả hai |
|---|---|---|---|
| 01 | Tin hợp lệ | Chuẩn hóa email và mật khẩu 8 ký tự | Chấp nhận |
| 02 | Tiêu đề 9 ký tự | Email sai hoặc dài 255 ký tự | Từ chối |
| 03 | Mô tả 99 ký tự | Mật khẩu 7 ký tự | Từ chối |
| 04 | Số lượng 0 hoặc 101 | Mật khẩu 73 byte UTF-8 | Từ chối |
| 05 | Lương không hợp lệ | Chọn vai trò không cho đăng ký công khai | Từ chối |
| 06 | Hạn bằng thời điểm hiện tại | Tài khoản LOCKED | Từ chối |
| 07 | Công ty PENDING hoặc SUSPENDED | Email chưa xác minh | Từ chối |
| 08 | Địa điểm trống | Họ tên toàn khoảng trắng | Từ chối |
| 09 | Số lượng 1 | Mật khẩu đúng 72 byte | Chấp nhận |
| 10 | Số lượng 100 | Mật khẩu đủ 8 ký tự tính cả khoảng trắng đầu | Chấp nhận |

**Cách 1 — kiểm bằng tay và chạy từng ca trong IDE.** Mở tests/junit/pom.xml như dự án Maven trong IntelliJ hoặc dùng VS Code với Extension Pack for Java. Mở [JobPublicationRulesTest](../tests/junit/src/test/java/com/rms/rules/JobPublicationRulesTest.java) hoặc [AuthRulesTest](../tests/junit/src/test/java/com/rms/rules/AuthRulesTest.java). Ví dụ G9 là UTCID02. Xem utc02(), đặt breakpoint trong hàm validate của lớp tương ứng, bấm Debug Test ở utc02. Xem tham số, F10 để đi từng dòng, F5 để tiếp tục. Với tiêu đề 9 ký tự, hàm phải ném IllegalArgumentException và assertThrows phải bắt được. Ca xanh nghĩa là từ chối đúng. Với utc01 của AuthRulesTest, kiểm giá trị trả về user@mail.com. Ghi P hoặc F vào G40 cho ca 02, ngày vào G41.

**Cách 2 — gõ lệnh PowerShell.** Hai lệnh đầu chạy một ca mỗi lần. Lệnh cuối chạy cả hai lớp và cập nhật báo cáo XML đầy đủ.

```powershell
mvn -B -f tests/junit/pom.xml test "-Dtest=JobPublicationRulesTest#utc02"
mvn -B -f tests/junit/pom.xml test "-Dtest=AuthRulesTest#utc09"
mvn -B -f tests/junit/pom.xml test "-Dtest=JobPublicationRulesTest,AuthRulesTest"
```

Mốc 10 + 10 = 20, Failures 0, Errors 0, Skipped 0. Kiểm tra tests/junit/target/surefire-reports/TEST-*.xml và so với Evidence/JUnit. Chỉ đọc tệp tương ứng với lượt vừa chạy. Các hàm này mô phỏng quy tắc nghiệp vụ, không trả HTTP. Kiểm mã HTTP qua API ở Lab 3.

## 3. Lab 3 — khởi chạy và xem từng bài tự động

Mở [hướng dẫn Lab 3](../outputs/Module_A_24521900_SpringBoot_Final/Lab3_Automation_JUnit_Guide_RMS.pdf), đọc bảng phân hệ A và phần cuối. Dùng terminal 4 đã chạy script với test. Đóng các phiên thao tác thủ công có thể thay đổi cùng dữ liệu. Không chạy song song hai suite vì chúng dùng chung tài khoản, quyền OWNER và thư mục report.

### JUnit live

```powershell
mvn -B -f tests/junit/pom.xml test "-Drms.api.enabled=true" "-Drms.api.baseUrl=http://127.0.0.1:3000/api" "-Dtest=JobPublicationRulesTest,AuthRulesTest,ModuleAApiTest"
```

Mốc 25 đạt gồm lại 20 ca Lab 2 và 5 ca [ModuleAApiTest](../tests/junit/src/test/java/com/rms/api/ModuleAApiTest.java). Kiểm tên lớp trong console và Skipped = 0. Để chạy riêng đăng ký, thay đối số cuối bằng `"-Dtest=ModuleAApiTest#registrationPasswordBoundaries"`. Giữ hai cờ rms.api.

| Tên phương thức | Đối chiếu |
|---|---|
| loginAndReadSession | Login và session 200, có data.csrfToken |
| wrongPassword | Mật khẩu sai trả 401 |
| registrationPasswordBoundaries | 7 ký tự và 73 byte trả 400, mới 201, trùng 202 không có data.id |
| guestCannotReadMemberships | Khách GET /api/companies trả 401 |
| publicSearch | GET /api/jobs trả 200 và data là mảng |

Nếu cần chạy bộ offline cả nhóm, dùng `mvn -B -f tests/junit/pom.xml test`. Mốc 80 ca offline. Chạy riêng lệnh live ở trên sau đó để thấy 5 ca HTTP. Không cộng 80 và 25 vì trùng nhiều ca.

### Playwright có cửa sổ trình duyệt

Nếu thiếu Chromium, chạy `npx.cmd playwright install chromium`. Để tự xem từng bước BB-A09, chạy lệnh dưới. Bấm nút Step over trong Playwright Inspector, dừng ngay trước khi chuyển trang để xem 20 tin và sau khi chuyển để xem 5 tin. Bấm Resume cho chạy hết để khối dọn dữ liệu hoạt động.

```powershell
npx.cmd playwright test tests/e2e/module-a.spec.ts --project=desktop --workers=1 --debug -g "E2E-A05"
```

Đổi biểu thức sau -g theo bảng. Các tên dùng đúng tiêu đề trong [module-a.spec.ts](../tests/e2e/module-a.spec.ts).

| Cần kiểm | Biểu thức |
|---|---|
| A01, A02, A03, A04 | E2E-A01 hoặc BB-A03 hoặc UC04, chọn từng chuỗi |
| A05, A06 | UC11: recruiter hoặc UC11: member hoặc BB-A06 |
| A07, A08 | E2E-A02 |
| A09 | E2E-A05 |
| A10, A11 | E2E-A03 |
| A12–A14 | E2E-A04 hoặc Blog categories |
| Trang thống kê, lỗi API | UI25 hoặc CR-DEF-07 |

**Chạy đủ hai suite.** Tạo $run theo mục 0 nếu chưa có. Mỗi lệnh Playwright có thể ghi đè reports/e2e nên sao chép sau từng lượt. Xem kết quả ngay cả khi đỏ. Nếu vừa thử sai mật khẩu nhiều lần, chờ ít nhất 60 giây trước lượt mới.

```powershell
npx.cmd playwright test tests/e2e/auth-roles.spec.ts --project=desktop --workers=1 --timeout=60000 --headed
Copy-Item reports/e2e "$run/roles" -Recurse
Start-Sleep -Seconds 60
npx.cmd playwright test tests/e2e/module-a.spec.ts --project=desktop --workers=1 --timeout=60000 --headed
Copy-Item reports/e2e "$run/module-a" -Recurse
npx.cmd playwright show-report "$run/module-a/html"
```

Mốc roles 9/9, module-a 18/18. Bấm từng tên test xem các bước, thời gian và lỗi. Ctrl+C để đóng trình xem. Mở báo cáo cũ bằng `Invoke-Item "$final/Evidence/Playwright/index.html"`. So ảnh mới ở $run/module-a/artifacts với ảnh mốc. Các ID, email ngẫu nhiên và thời gian sẽ khác. --headed cho xem automation, chưa chứng minh đã tự bấm toàn bộ Lab 1.

## 4. Lab 4 — kiểm lại từng tài liệu

### 4.1 Static Testing and Code Review

Mở [Excel kiểm thử tĩnh](../outputs/Module_A_24521900_SpringBoot_Final/Lab4_Static_Testing_And_Code_Review_Defect_List.xlsx) → Code_Review_CleanCode, lọc Module A. Với mỗi dòng, đọc mô tả và cách sửa rồi nhấn Ctrl+P trong VS Code tìm tệp. Có thể xem thay đổi trước và sau bằng `git diff 8677d8e^ 8677d8e -- backend/core/src/main/java/vn/rms/core/jobs/JobRules.java`. Đổi đường dẫn để xem lớp khác. Các đường dẫn NestJS trong mẫu cũ chỉ là lịch sử.

| Mã | Việc cần tự kiểm |
|---|---|
| CR-DEF-07 | Web đặt VITE_ENABLE_DEMO_MOCKS=false. F12 → Network request blocking, chặn */api/jobs*, tải /jobs. Phải báo lỗi, không hiện dữ liệu mẫu thay thế. Bỏ chặn, tải lại. Chạy CR-DEF-07 cho cả công ty, login và admin. Kho mock dùng chung vẫn tồn tại. |
| CR-DEF-08 | JobRules.java có các hằng giới hạn và hàm kiểm chuỗi. Đọc chỗ gọi khi tạo, công bố và đóng tin. |
| CR-DEF-10 | Xem playwright.config.ts và các file module-*.spec.ts. Chạy --list --reporter=list thay --headed trong lệnh module-a để liệt kê test. Danh sách không chứng minh các ca đã chạy. |
| CR-A-J01..05 | Theo thứ tự xem EmailDeliverySender.java, AdminManagementService.java, admin.routes.tsx, JobRules.java và AuthRules.java. Dùng các kiểm tra hai bảng lỗi dưới để xác minh hành vi. |

### 4.2 Unit Test Defect Log

Mở [sổ lỗi unit](../outputs/Module_A_24521900_SpringBoot_Final/Lab4_Unit_Test_Defect_Log_RMS.xlsx) → Defects dòng 8–10. Để kiểm backend từ mã đúng mốc mà không làm mất JAR đang dùng, có thể tạo thư mục Git riêng từ commit đã đóng gói A. Chạy ở terminal mới, Docker đang bật. Dùng một đường dẫn chưa tồn tại. Không cần chạy app trong thư mục này.

```powershell
git worktree add --detach ../rms-lab-a-check 8677d8e
Set-Location ../rms-lab-a-check
.\backend\mvnw.cmd -B -f backend/pom.xml verify
```

Xem từng file XML ở backend/{api,core,worker}/target/surefire-reports rồi đối chiếu 7 lớp trong Evidence/SpringBoot. Mốc 29 ca A gồm AdminApiIntegrationTest 6, CompanyApiIntegrationTest 2, AuthApiIntegrationTest 7, IdentityInputRulesTest 3, JobsApiIntegrationTest 7, JobRulesTest 3 và EmailDeliverySenderTest 1. Mốc toàn backend 63 đạt, 1 S3 CV bị bỏ qua khi chưa bật MinIO. BUILD SUCCESS vẫn có thể có ca bị bỏ qua.

- UT-A-J01. Tìm securityCancelReleasesReservationsAndFencesStaleUpdates trong AdminApiIntegrationTest. Xem hai lần chạy PROPOSED và CONFIRMED, so trạng thái trả về, reservation, audit và cập nhật phiên bản cũ. Đặc biệt lịch đề xuất đã thu hồi phải là REVOKED.
- UT-A-J02. Tìm 500 và 501 trong JobRulesTest. 500 hợp lệ, 501 phải báo quá dài. Lý do trống có thông báo riêng.
- UT-A-J03. Chạy lại AuthRulesTest#utc01 và #utc02 ở Lab 2. Email được chuẩn hóa, 255 ký tự bị từ chối. Đối chiếu thêm IdentityInputRulesTest của backend.

### 4.3 System Test Defect Log

Mở [sổ lỗi hệ thống](../outputs/Module_A_24521900_SpringBoot_Final/Lab4_System_Test_Defect_Log_RMS.xlsx) → Defects dòng 7–10. Đừng kết luận chỉ từ chữ Fixed.

- DEF-A-12. So D10 bản cá nhân với [đặc tả](project-specification.md#L3074), Network của BB-A01 và JUnit đăng ký. Tài khoản mới 201, email trùng 202.
- ST-A-J01. Worker khởi động thành công. Dùng A01 và A04 kiểm thư xác minh và đặt lại mật khẩu đúng người nhận, mở link thành công.
- ST-A-J02. Admin vào /admin/companies, chọn thống kê trong menu. Kiểm đường dẫn /admin/statistics, GET /api/statistics trả 200 và có bảng dữ liệu.
- ST-A-J03. Ngay trước và sau suite auth-roles, chạy truy vấn dưới. Không còn email mới của lượt chạy, không có lỗi khóa ngoại ở afterAll và suite đạt 9/9. Có thể đã tồn tại dữ liệu cũ trước khi chạy.

```powershell
docker exec rms-a-java-roles psql -U rms -d recruitment_demo -c "SELECT count(*) AS browser_accounts, max(created_at) AS newest FROM user_account WHERE email LIKE 'browser-%'"
```

### 4.4 Test Report và RTM

Mở [PDF tổng kết](../outputs/Module_A_24521900_SpringBoot_Final/Lab4_Test_Report_And_RTM_RMS.pdf). Mục 1 đối chiếu dòng A với số ca thực chạy. Mục 3 chọn một yêu cầu và lần theo đến kết quả. Ví dụ đăng ký → BB-A01/A02 → Function2 → AuthRulesTest + ModuleAApiTest + E2E-A01 → XML, ảnh và Network. Nếu thiếu mắt xích, ghi rõ điều chưa chứng minh. Phần nghiệm thu toàn nhóm do trưởng nhóm tổng hợp. Những dòng lịch sử trong Markdown và file roles.txt cũ có thể ghi 8/9. Lượt sau sửa xem reroles.txt, replay.txt, relive.txt và reverify.txt.

Tính lại phần trăm của **CSV đã lưu** ở terminal 4, cộng số đã phủ rồi chia tổng, tránh lấy trung bình phần trăm từng lớp.

```powershell
$rows = Import-Csv "$final/Evidence/coverage-A.csv"
foreach ($metric in 'Lines','Branches') {
    $covered = ($rows | Measure-Object -Property ($metric+'Covered') -Sum).Sum
    $total = ($rows | Measure-Object -Property ($metric+'Total') -Sum).Sum
    "$metric $covered/$total = $([math]::Round(100*$covered/$total,2))%"
}
```

Mốc 2.008/2.266 dòng = 88,61%, 920/1.282 nhánh = 71,76%. CSV gộp dữ liệu Maven và API thật có JaCoCo trong phạm vi A. Lệnh trên kiểm số học. Maven verify riêng hay chạy JAR bình thường không tái tạo phép đo gộp.

## 5. Ghi kết quả và kết thúc

Ghi mỗi ca theo mẫu “BB-A01 | ngày giờ | email thử | mong đợi 201 | thực tế … | Pass/Fail/Chưa kiểm | ảnh …”. Nếu thấy 429, chờ hết giới hạn rồi chạy riêng lại. Nếu 401 bất ngờ, kiểm tra phiên, tài khoản demo, đúng profile và đúng DB. Nếu không có thư, kiểm worker, cổng 1025 và Mailpit. Nếu 500, xem terminal API trước khi kết luận lỗi giao diện. Tách lỗi môi trường khỏi sai nghiệp vụ.

Trả quyền OWNER, gỡ đình chỉ, mở khóa tài khoản thử, tắt chặn Network. Dừng web, worker, API bằng Ctrl+C ở từng terminal. Nếu chính bạn đã bật hai container cho lượt này, chạy `docker stop rms-a-java-roles rms-a-java-mail`. Đóng terminal 4 để kết thúc phiên cấu hình. Các bản ghi thử thủ công còn trong DB, dùng hậu tố mới ở lượt sau.

