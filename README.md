# 🔐 CRM UI Automation (Selenium + TestNG + Allure)

Automation test cho hệ thống CRM ([crm.anhtester.com](https://crm.anhtester.com/admin/authentication)), tổ chức theo **Clean Architecture**: framework core tách khỏi test nghiệp vụ, cấu hình theo môi trường, dữ liệu theo JSON, chạy song song / Selenium Grid.

---

## 🛠 Yêu cầu

| Công cụ | Phiên bản |
|---------|-----------|
| Java JDK | 17+ |
| Maven | 3.8+ |
| Chrome / Edge / Firefox | Bản mới — Selenium Manager tự tải driver |

---

## 🚀 Chạy test

```bash
mvn clean test                                   # regression (mặc định), env=qa, chrome
mvn clean test -Dsuite=smoke                     # chỉ nhóm smoke
mvn clean test -Dbrowser=firefox -Dheadless=true # đổi browser, chạy ngầm
mvn clean test -Denv=staging                     # đổi môi trường (config/env/staging.properties)
mvn clean test -Dgrid.url=http://localhost:4444  # chạy trên Selenium Grid
mvn test -Dtest=LoginTest#loginWithValidCredentials
mvn allure:serve                                 # mở Allure report
```

Mọi key cấu hình đều override được theo thứ tự ưu tiên:

```
-Dkey=value  >  biến môi trường (KEY_VIẾT_HOA)  >  config/env/<env>.properties  >  config/default.properties
```

Ví dụ trên CI, truyền secret bằng biến môi trường `USER_ADMIN_EMAIL`, `USER_ADMIN_PASSWORD`, `BROWSER`, `HEADLESS`, `GRID_URL`… thay vì commit vào repo.

---

## 🏛 Kiến trúc

```text
src/
├── main/java/com/crm/automation/core/      ← FRAMEWORK: không biết gì về CRM, tái sử dụng được
│   ├── config/     Config               ← cấu hình phân lớp + typed settings + ${placeholder}
│   ├── driver/     BrowserType          ← strategy cho từng browser (thêm browser = thêm 1 enum)
│   │               DriverSettings       ← snapshot cấu hình driver (immutable record)
│   │               DriverFactory        ← tạo driver local hoặc RemoteWebDriver (Grid)
│   │               DriverManager        ← ThreadLocal, 1 browser / thread
│   ├── ui/         BasePage             ← thao tác DOM bọc explicit wait, locator dạng By
│   ├── data/       JsonDataReader       ← JSON → record/POJO, hỗ trợ ${config.key}
│   ├── reporting/  AllureAttachments    ← screenshot, URL, page source, video
│   │               VideoRecorder        ← quay màn hình (mỗi test 1 file, an toàn khi chạy song song)
│   ├── listeners/  TestListener         ← log + Allure environment
│   │               RetryAnalyzer / RetryTransformer
│   └── testng/     BaseTest             ← vòng đời browser + thu evidence khi fail
│
└── test/
    ├── java/com/crm/automation/          ← NGHIỆP VỤ CRM
    │   ├── pages/      LoginPage, DashboardPage   ← Page Object, trả về page kế tiếp (fluent)
    │   ├── data/       Credentials, LoginCase, LoginData ← model dữ liệu có kiểu
    │   └── tests/      Groups, login/LoginTest    ← chỉ chứa kịch bản + assertion
    └── resources/
        ├── config/default.properties            ← mặc định chung
        ├── config/env/qa.properties             ← base.url, account theo môi trường
        ├── testdata/login.json                  ← dữ liệu data-driven
        ├── suites/regression.xml, smoke.xml     ← suite theo group
        ├── logback-test.xml                     ← log console + target/logs/test-run.log
        └── allure.properties
```

**Quy tắc phụ thuộc:** `tests → pages → core`. `core` không bao giờ import từ `src/test`. Test không gọi `WebDriver` trực tiếp, chỉ gọi hành vi nghiệp vụ của page.

### Những điểm chính
- **Không còn implicit wait**: chỉ dùng explicit wait. Các kiểm tra phủ định (“không có dashboard”, “có lỗi”) dùng `short.wait` nên không phải chờ hết timeout.
- **Evidence khi fail**: screenshot + URL + page source được attach vào Allure trong `@AfterMethod` (lúc driver vẫn còn sống). Ảnh cũng được lưu ở `target/screenshots/`.
- **Video**: chỉ quay khi chạy local, không headless và có màn hình. Mỗi test ghi ra một file riêng.
- **Data-driven từ JSON**: thêm case mới chỉ cần thêm một dòng trong `testdata/login.json`, không phải sửa Java. Mật khẩu được che trong log/report.
- **Song song**: `parallel="methods"` + `data-provider-thread-count` trong suite XML.

---

## ➕ Thêm module / test mới

1. **Page**: `src/test/java/com/crm/automation/pages/CustomerPage.java` extends `BasePage`, khai báo locator `private static final By`, viết method nghiệp vụ có `@Step`.
2. **Data** (nếu có): `testdata/customer.json` + record model + class đọc bằng `JsonDataReader.read(...)`.
3. **Test**: `tests/customer/CustomerTest.java` extends `BaseTest`, gắn `groups = {Groups.REGRESSION, ...}`. Suite tự quét `com.crm.automation.tests.*`, không cần sửa XML.
4. **Môi trường mới**: tạo `config/env/<tên>.properties` rồi chạy `-Denv=<tên>`.
5. **Browser mới**: thêm một hằng vào `BrowserType`.

---

## 🧪 Test cases

| # | Test | Group | Severity |
|---|------|-------|----------|
| TC01 | `loginWithValidCredentials` | smoke, regression | Blocker |
| TC02 | `dashboardTitleAfterLogin` | regression | Normal |
| TC03–TC08 | `loginWithInvalidCredentials` (data-driven) | regression | Critical |
| TC09 | `passwordFieldIsMasked` | regression, ui | Minor |
| TC10 | `loginButtonIsDisplayed` | smoke, regression, ui | Minor |
| TC11 | `loginPageTitle` | regression, ui | Minor |
| TC12–TC13 | `maliciousInputIsRejected` (SQLi, XSS) | regression, security | Blocker |

Mô tả manual: [docs/login_test_cases.txt](docs/login_test_cases.txt).

---

## ⚙️ Cấu hình (`config/default.properties`)

| Key | Mặc định | Ý nghĩa |
|-----|----------|---------|
| `env` | `qa` | Nạp `config/env/<env>.properties` |
| `browser` | `chrome` | `chrome` \| `edge` \| `firefox` |
| `headless` | `false` | Chạy ngầm |
| `window.size` | `1920x1080` | Kích thước cửa sổ (cả headless) |
| `grid.url` | _(trống)_ | URL Selenium Grid; trống = chạy local |
| `explicit.wait` / `short.wait` / `page.load.timeout` | 15 / 3 / 30 | Giây |
| `retry.count` | `1` | Số lần retry test fail (0 = tắt) |
| `screenshot.on.fail` | `true` | Chụp ảnh khi fail |
| `video.on.fail` | `true` | Quay video (local, có màn hình) |

---

## 📦 Tech stack

Java 17 · Selenium 4.27 · TestNG 7.10 · Allure 2.29 · Gson 2.11 · SLF4J 2 + Logback 1.5 · Monte Screen Recorder 0.7.7
