# SauceDemo Login — Bộ Kiểm Thử Selenium Java

Bộ test E2E tự động cho trang đăng nhập SauceDemo (`https://www.saucedemo.com/`).

## Mục lục

- [Cài đặt](#cài-đặt)
- [Cấu trúc dự án](#cấu-trúc-dự-án)
- [Chạy test](#chạy-test)
- [Ảnh chụp màn hình khi thất bại](#ảnh-chụp-màn-hình-khi-thất-bại)
- [Phạm vi kiểm thử](#phạm-vi-kiểm-thử)

---

## Cài đặt

### Yêu cầu

| Công cụ | Phiên bản |
|---|---|
| Java | 17+ |
| Maven | 3.8+ |
| Chrome / Chromium | *(tự động tải qua WebDriverManager)* |

### Cài Java và Maven (Ubuntu/Debian)

```bash
sudo apt-get update && sudo apt-get install -y openjdk-17-jdk maven

# Xác nhận
java -version
mvn -version
```

### Cài Java và Maven (Windows)

**Cách 1 — Dùng Chocolatey (khuyến nghị)**

```powershell
# Chạy PowerShell với quyền Admin
choco install openjdk17 maven -y

# Xác nhận
java -version
mvn -version
```

**Cách 2 — Cài tay từ trang chủ**

1. Tải **JDK 17** tại: https://www.oracle.com/java/technologies/downloads/#java17
2. Cài đặt JDK, đặt biến môi trường `JAVA_HOME`:
   ```
   JAVA_HOME = C:\Program Files\Java\jdk-17
   ```
3. Tải **Maven** tại: https://maven.apache.org/download.cgi
4. Giải nén, thêm `apache-maven\bin` vào biến `PATH`
5. Mở CMD mới, chạy `mvn -version`

---

### Cài dependencies

```bash
# Chạy trong thư mục dự án (cùng cấp với pom.xml)
mvn clean compile
```

Maven sẽ tự động tải Selenium WebDriver, WebDriverManager, và TestNG.

---

## Cấu trúc dự án

```
saucedemo.com/
├── pom.xml                                 # Cấu hình Maven & thư viện
├── README.md
├── screenshots/                            # Ảnh chụp tự động khi test thất bại
└── src/test/
    ├── java/com/saucedemo/
    │   ├── base/
    │   │   ├── BaseTest.java              # Khởi tạo WebDriver + chụp ảnh
    │   │   └── ScreenshotListener.java    # Listener TestNG — chụp ảnh tự động khi fail
    │   ├── pages/
    │   │   └── LoginPage.java             # Page Object cho trang đăng nhập
    │   ├── utils/
    │   │   └── Config.java                # Dữ liệu test & chuỗi kỳ vọng
    │   └── login/
    │       ├── ValidLoginTests.java       # TC-01 – TC-05
    │       ├── InvalidLoginTests.java      # TC-06 – TC-11
    │       ├── EdgeCaseTests.java          # TC-24 – TC-33, TC-41, TC-42, TC-44
    │       ├── InteractionTests.java       # TC-34 – TC-39
    │       ├── UITests.java                # TC-12 – TC-14, TC-16 – TC-17
    │       └── SessionTests.java          # TC-18 – TC-20, TC-43
    └── resources/
        └── testng.xml                     # Định nghĩa bộ test TestNG
```

---

## Chạy test

### Chạy tất cả test

```bash
# Mặc định: headless (không hiển thị trình duyệt)
mvn test

# Hiển thị trình duyệt Chrome (headed mode) — THƯỜNG DÙNG KHI DEBUG
mvn test -Dheadless=false

# Headless rõ ràng
mvn test -Dheadless=true
```

> **Windows:** dùng PowerShell hoặc CMD, giống nhau: `mvn test -Dheadless=false`

### Chạy một class test cụ thể

```bash
# Chạy class đăng nhập hợp lệ
mvn test -Dtest=ValidLoginTests

# Chạy class đăng nhập không hợp lệ
mvn test -Dtest=InvalidLoginTests

# Chạy class test edge case
mvn test -Dtest=EdgeCaseTests

# Chạy class test tương tác
mvn test -Dtest=InteractionTests

# Chạy class test giao diện
mvn test -Dtest=UITests

# Chạy class test session
mvn test -Dtest=SessionTests
```

### Chạy một test method cụ thể

```bash
mvn test -Dtest=ValidLoginTests#tc01_standardUserLogin
mvn test -Dtest=InvalidLoginTests#tc06_wrongPassword
```

### Chạy với TestNG XML tùy chỉnh

```bash
# headless
mvn test -Dsurefire.suiteXmlFiles=src/test/resources/testng.xml

# headed (trình duyệt hiển thị)
mvn test -Dsurefire.suiteXmlFiles=src/test/resources/testng.xml -Dheadless=false
```

### Chạy song song (parallel)

```bash
# Chạy 4 thread cùng lúc
mvn test -DthreadCount=4
```

> **Lưu ý:** `testng.xml` đã cấu hình `parallel="methods"` với 2 thread mặc định.

---

## Ảnh chụp màn hình khi thất bại

`ScreenshotListener` triển khai `ITestListener.onTestFailure()` của TestNG — **bất kỳ test nào throw exception đều tự động chụp ảnh PNG** và lưu vào thư mục:

```
screenshots/<TênTest>_<yyyyMMdd-HHmmss>.png
```

### Gọi chụp ảnh thủ công

```java
// Trong bất kỳ test method nào
captureScreenshot("tenTestCuaToi");
```

### Xem ảnh sau khi test chạy xong

```bash
# Liệt kê ảnh đã chụp
ls -lh screenshots/

# Mở ảnh bằng trình xem mặc định (Ubuntu)
xdg-open screenshots/
```

---

## Phạm vi kiểm thử

| Bộ test | Các test case |
|---|---|
| Đăng nhập hợp lệ | TC-01 – TC-05 |
| Đăng nhập không hợp lệ | TC-06 – TC-11 |
| Edge Case | TC-24 – TC-33, TC-41, TC-42, TC-44 |
| Tương tác / Keyboard | TC-34 – TC-39 |
| Giao diện người dùng | TC-12 – TC-14, TC-16 – TC-17 |
| Session / Auth | TC-18 – TC-20, TC-43 |
| **Tổng** | **36 test methods** |

---

## Đăng nhập mặc định (từ trang SauceDemo)

| Tài khoản | Mật khẩu |
|---|---|
| `standard_user` | `secret_sauce` |
| `locked_out_user` | `secret_sauce` |
| `problem_user` | `secret_sauce` |
| `performance_glitch_user` | `secret_sauce` |
| `error_user` | `secret_sauce` |
| `visual_user` | `secret_sauce` |

---

Kế hoạch kiểm thử chi tiết:
`plans/reports/test-plan-login-260403-0817-saucedemo-login.md`
