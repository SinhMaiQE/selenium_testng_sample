package com.crm.automation.core.testng;

import com.crm.automation.core.config.Config;
import com.crm.automation.core.driver.DriverManager;
import com.crm.automation.core.reporting.AllureAttachments;
import com.crm.automation.core.reporting.VideoRecorder;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;

/**
 * Browser lifecycle per test method (thread-safe, parallel-ready) and failure evidence.
 * {@code alwaysRun = true} so it still runs when a suite filters by groups.
 */
public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void startBrowser(Method method) {
        DriverManager.start();
        if (videoEnabled()) {
            VideoRecorder.start(method.getName());
        }
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser(ITestResult result) {
        boolean failed = result.getStatus() == ITestResult.FAILURE;
        try {
            if (failed && Config.screenshotOnFail()) {
                DriverManager.current().ifPresent(d -> captureEvidence(d, result.getMethod().getMethodName()));
            }
            if (videoEnabled()) {
                VideoRecorder.stop(failed);
            }
        } finally {
            DriverManager.quit();
        }
    }

    private static void captureEvidence(WebDriver driver, String testName) {
        AllureAttachments.screenshot(driver, testName);
        AllureAttachments.currentUrl(driver);
        AllureAttachments.pageSource(driver);
    }

    /** Desktop recording only makes sense for a visible local browser. */
    private static boolean videoEnabled() {
        return Config.videoOnFail() && !Config.headless() && Config.gridUrl().isEmpty();
    }
}
