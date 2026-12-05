package com.crm.automation.tests.login;

import com.crm.automation.core.testng.BaseTest;
import com.crm.automation.data.Credentials;
import com.crm.automation.data.LoginCase;
import com.crm.automation.data.LoginData;
import com.crm.automation.pages.DashboardPage;
import com.crm.automation.pages.LoginPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Iterator;

import static com.crm.automation.tests.Groups.REGRESSION;
import static com.crm.automation.tests.Groups.SECURITY;
import static com.crm.automation.tests.Groups.SMOKE;
import static com.crm.automation.tests.Groups.UI;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

@Epic("CRM Application")
@Feature("Login")
public class LoginTest extends BaseTest {

    private LoginPage openLoginPage() {
        return new LoginPage().open();
    }

    // ------------------------------------------------------------------ positive

    @Test(groups = {SMOKE, REGRESSION}, description = "TC01 - Đăng nhập thành công với thông tin hợp lệ")
    @Story("Đăng nhập thành công")
    @Severity(SeverityLevel.BLOCKER)
    public void loginWithValidCredentials() {
        DashboardPage dashboard = openLoginPage().loginAs(Credentials.admin());

        assertTrue(dashboard.isLoaded(), "Dashboard không hiển thị sau khi đăng nhập thành công");
        assertTrue(dashboard.isOnDashboardUrl(), "URL không chuyển đến Dashboard. Actual: " + dashboard.currentUrl());
    }

    @Test(groups = {REGRESSION}, description = "TC02 - Title trang Dashboard sau login thành công")
    @Story("Đăng nhập thành công")
    @Severity(SeverityLevel.NORMAL)
    public void dashboardTitleAfterLogin() {
        DashboardPage dashboard = openLoginPage().loginAs(Credentials.admin());

        assertTrue(dashboard.isLoaded(), "Dashboard không hiển thị");
        assertTrue(dashboard.title().contains("Dashboard"), "Title không chứa 'Dashboard'. Actual: " + dashboard.title());
    }

    // ------------------------------------------------------------------ negative (data-driven)

    @DataProvider(name = "invalidLogins", parallel = true)
    public Iterator<Object[]> invalidLogins() {
        return LoginData.invalidLogins().stream().map(c -> new Object[]{c}).iterator();
    }

    @Test(groups = {REGRESSION}, dataProvider = "invalidLogins",
            description = "TC03-TC08 - Đăng nhập thất bại (data-driven)")
    @Story("Đăng nhập thất bại")
    @Severity(SeverityLevel.CRITICAL)
    public void loginWithInvalidCredentials(LoginCase loginCase) {
        LoginPage page = openLoginPage().attemptLogin(loginCase.email(), loginCase.password());

        switch (loginCase.expected()) {
            case ERROR_MESSAGE -> assertTrue(page.isErrorDisplayed(),
                    "[" + loginCase.name() + "] Thông báo lỗi không hiển thị");
            case STAY_ON_LOGIN_PAGE -> assertTrue(page.isAt(),
                    "[" + loginCase.name() + "] Không còn ở trang Login. Actual URL: " + page.currentUrl());
        }
    }

    // ------------------------------------------------------------------ UI

    @Test(groups = {REGRESSION, UI}, description = "TC09 - Trường Password ẩn ký tự")
    @Story("Giao diện Login")
    @Severity(SeverityLevel.MINOR)
    public void passwordFieldIsMasked() {
        assertTrue(openLoginPage().isPasswordMasked(), "Trường Password không ẩn ký tự (type != password)");
    }

    @Test(groups = {SMOKE, REGRESSION, UI}, description = "TC10 - Nút Login hiển thị")
    @Story("Giao diện Login")
    @Severity(SeverityLevel.MINOR)
    public void loginButtonIsDisplayed() {
        assertTrue(openLoginPage().isLoginButtonDisplayed(), "Nút Login không hiển thị");
    }

    @Test(groups = {REGRESSION, UI}, description = "TC11 - Title trang Login")
    @Story("Giao diện Login")
    @Severity(SeverityLevel.MINOR)
    public void loginPageTitle() {
        String title = openLoginPage().title();
        assertFalse(title.isBlank(), "Title trang Login bị trống");
        assertTrue(title.contains("Login"), "Title không chứa 'Login'. Actual: " + title);
    }

    // ------------------------------------------------------------------ security (data-driven)

    @DataProvider(name = "maliciousInputs", parallel = true)
    public Iterator<Object[]> maliciousInputs() {
        return LoginData.maliciousInputs().stream().map(c -> new Object[]{c}).iterator();
    }

    @Test(groups = {REGRESSION, SECURITY}, dataProvider = "maliciousInputs",
            description = "TC12-TC13 - Payload độc hại không được đăng nhập")
    @Story("Bảo mật Login")
    @Severity(SeverityLevel.BLOCKER)
    public void maliciousInputIsRejected(LoginCase loginCase) {
        LoginPage page = openLoginPage().attemptLogin(loginCase.email(), loginCase.password());

        assertTrue(page.isAt(), "[" + loginCase.name() + "] Payload độc hại vượt qua màn Login. Actual URL: "
                + page.currentUrl());
    }
}
