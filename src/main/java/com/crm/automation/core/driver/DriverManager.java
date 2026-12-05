package com.crm.automation.core.driver;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/** One WebDriver per thread, so tests can run in parallel safely. */
public final class DriverManager {

    private static final Logger LOG = LoggerFactory.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void start() {
        start(DriverSettings.fromConfig());
    }

    public static void start(DriverSettings settings) {
        if (DRIVER.get() == null) {
            DRIVER.set(DriverFactory.create(settings));
        }
    }

    /** The driver for the current thread; fails fast instead of silently opening a new browser. */
    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No WebDriver started on thread '"
                    + Thread.currentThread().getName() + "'. Call DriverManager.start() first.");
        }
        return driver;
    }

    public static Optional<WebDriver> current() {
        return Optional.ofNullable(DRIVER.get());
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            return;
        }
        try {
            driver.quit();
        } catch (RuntimeException e) {
            LOG.warn("Error while quitting driver", e);
        } finally {
            DRIVER.remove();
        }
    }
}
