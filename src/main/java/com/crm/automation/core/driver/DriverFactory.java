package com.crm.automation.core.driver;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/** Creates a configured WebDriver: local (Selenium Manager) or remote (Selenium Grid / cloud). */
public final class DriverFactory {

    private static final Logger LOG = LoggerFactory.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    public static WebDriver create(DriverSettings s) {
        Capabilities options = s.browser().options(s);

        WebDriver driver;
        if (s.gridUrl().isPresent()) {
            LOG.info("Starting REMOTE {} on {} (headless={})", s.browser(), s.gridUrl().get(), s.headless());
            driver = RemoteWebDriver.builder().oneOf(options).address(s.gridUrl().get()).build();
        } else {
            LOG.info("Starting LOCAL {} (headless={})", s.browser(), s.headless());
            driver = s.browser().createLocal(options);
        }

        // Explicit waits only: implicit wait mixed with explicit waits causes unpredictable timeouts.
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(s.pageLoadTimeout());
        return driver;
    }
}
