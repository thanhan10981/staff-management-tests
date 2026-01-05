# SMS – Automation Test (Java Selenium) – Module Báo cáo & Thống kê

Project này chứa **automation test bằng Java + Selenium + TestNG** cho các chức năng theo ticket:
- Trang **Báo cáo & Thống kê** (`/reports`)
- **Báo cáo nhân sự theo phòng ban** (popup)
- **Thống kê chấm công & đi trễ** (popup)
- **Báo cáo lịch trực** (popup)

## 1) Yêu cầu môi trường
- Java 17+
- Google Chrome (phiên bản phù hợp với ChromeDriver)
- Maven 3.9+ (hoặc cài Maven Wrapper nếu bạn muốn)
- Backend API đang chạy (mặc định FE gọi `http://localhost:9090`)
- Frontend Angular đang chạy (mặc định `http://localhost:4200`)

## 2) Cấu hình
Sửa file:
`src/test/resources/config.properties`

Ví dụ:
```
app.baseUrl=http://localhost:4200
app.username=admin
app.password=123456
headless=false
```

> Bạn cũng có thể override bằng JVM params:
`mvn test -Dapp.baseUrl=http://... -Dapp.username=... -Dapp.password=...`

## 3) Chạy test
Tại thư mục project:
```
mvn test
```

Test suite đang được khai báo ở:
`src/test/resources/testng.xml`

## 4) Output
Sau khi chạy, project tạo:
- Screenshot **PASS/FAIL**: `target/screenshots/PASS` và `target/screenshots/FAIL`
- File export (Excel) được download: `target/downloads`

## 5) Lưu ý
- Test export PDF sẽ mở **cửa sổ mới** (window/tab) và kiểm tra nội dung HTML.
- Nếu môi trường CI/headless chặn popup/print, hãy:
  - set `headless=false` hoặc
  - thêm flag Chrome phù hợp cho pipeline.

### Nếu bị popup "Change your password" của Chrome lặp lại
Chrome/Google Password Manager có thể tự bật cảnh báo **"Change your password"** khi mật khẩu của tài khoản test bị đánh dấu đã lộ.
Đây là **browser UI modal** (không phải DOM) nên Selenium không click được và sẽ làm test bị kẹt/lặp.

Project đã cấu hình ChromeOptions để tắt các prompt này:
- `--disable-features=PasswordLeakDetection,PasswordChange`
- prefs: `credentials_enable_service=false`, `profile.password_manager_enabled=false`

Nếu bạn vẫn gặp, xử lý thêm:
- Dùng 1 tài khoản test khác (mật khẩu mới, không phổ biến như `123456`).
- Xóa saved password của site trong Chrome Password Manager.
