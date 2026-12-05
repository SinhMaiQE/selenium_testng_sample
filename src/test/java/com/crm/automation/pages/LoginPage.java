package com.crm.automation.pages;

import com.crm.automation.core.config.Config;
import com.crm.automation.core.ui.BasePage;
import com.crm.automation.data.Credentials;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class LoginPage extends BasePage {

    public static final String PATH = "admin/authentication";

    private static final By EMAIL = By.id("email");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By REMEMBER_ME = By.id("remember");
    private static final By ERROR_ALERT = By.cssSelector("div.alert-danger");

    @Step("Mở trang Login")
    public LoginPage open() {
        navigate(PATH);
        waitVisible(EMAIL);
        return this;
    }

    @Step("Nhập email: {email}")
    public LoginPage enterEmail(String email) {
        type(EMAIL, email);
        return this;
    }

    @Step("Nhập password")
    public LoginPage enterPassword(String password) {
        type(PASSWORD, password);
        return this;
    }

    @Step("Tick Remember Me")
    public LoginPage rememberMe(boolean checked) {
        check(REMEMBER_ME, checked);
        return this;
    }

    @Step("Click nút Login")
    public void submit() {
        click(LOGIN_BUTTON);
    }

    /** Happy path: returns the page the user lands on. */
    @Step("Đăng nhập với {credentials}")
    public DashboardPage loginAs(Credentials credentials) {
        enterEmail(credentials.email()).enterPassword(credentials.password()).submit();
        return new DashboardPage();
    }

    /** Negative path: the user is expected to stay on the login page. */
    @Step("Thử đăng nhập với email: {email}")
    public LoginPage attemptLogin(String email, String password) {
        enterEmail(email).enterPassword(password).submit();
        waitForPageLoad();
        return this;
    }

    public boolean isErrorDisplayed() {
        return isVisible(ERROR_ALERT, Config.shortWait());
    }

    public String errorMessage() {
        return text(ERROR_ALERT);
    }

    /** True when the browser is (still) on the login form. */
    public boolean isAt() {
        return currentUrl().contains(PATH) && isVisible(EMAIL, Config.shortWait());
    }

    public boolean isPasswordMasked() {
        return "password".equals(attribute(PASSWORD, "type"));
    }

    public boolean isLoginButtonDisplayed() {
        return isVisible(LOGIN_BUTTON, Config.shortWait());
    }
}
