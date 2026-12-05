package com.crm.automation.pages;

import com.crm.automation.core.config.Config;
import com.crm.automation.core.ui.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class DashboardPage extends BasePage {

    public static final String PATH = "admin/";

    private static final By HEADING = By.xpath("//span[normalize-space()='Dashboard']");

    /** Waits up to the explicit timeout for the dashboard to appear; never throws. */
    @Step("Kiểm tra Dashboard hiển thị")
    public boolean isLoaded() {
        return isVisible(HEADING, Config.explicitWait());
    }

    public boolean isOnDashboardUrl() {
        String url = currentUrl();
        return url.startsWith(Config.baseUrl() + PATH) && !url.contains(LoginPage.PATH);
    }
}
