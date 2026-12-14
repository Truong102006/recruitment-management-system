# RMS JUnit 5 Automation Suite (`tests/junit`)

Bộ kiểm thử tự động viết bằng **Java 17 + Apache Maven + JUnit 5** cho **Lab 3**, gắn kết trực tiếp với 8 Function trong `Lab2_Unit_Integration_TestCases_RMS.xlsx` và REST API thật của Webapp NestJS.

## 1. Cấu trúc thư mục
- `src/main/java/com/rms/rules/`: Các lớp Java phản ánh 1-1 các hàm quy tắc nghiệp vụ cốt lõi (Module A/B/C/D).
- `src/test/java/com/rms/rules/`: 8 bộ Unit Test JUnit 5 tương ứng `Function1..Function8` trong Lab 2.
- `src/test/java/com/rms/api/`: 4 bộ API Integration Test (`ModuleAApiTest..ModuleDApiTest`) gọi qua `RmsApiClient` tới `http://127.0.0.1:3000/api`.
- `src/test/java/com/rms/support/RmsApiClient.java`: Helper HTTP Client hỗ trợ session cookie, CSRF token & JSON.

## 2. Cách chạy

### Chạy toàn bộ Unit Test JUnit 5 (không cần bật server):
```powershell
mvn -f tests/junit/pom.xml test
```

### Chạy bao gồm cả REST API Integration Test vào Webapp NestJS thật:
1. Bật PostgreSQL & API server (`localhost:3000`) trước.
2. Chạy lệnh:
```powershell
mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api
```

## 3. Bằng chứng báo cáo Lab 3 & Lab 4
Sau khi chạy xong, toàn bộ báo cáo XML chuẩn JUnit được sinh tại:
- `tests/junit/target/surefire-reports/TEST-*.xml`
