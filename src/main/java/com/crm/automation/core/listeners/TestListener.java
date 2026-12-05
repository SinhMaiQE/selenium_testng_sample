package com.crm.automation.core.listeners;

import com.crm.automation.core.config.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IExecutionListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Logging + Allure environment info. Evidence capture (screenshot/video) lives in BaseTest's
 * {@code @AfterMethod}, where the driver is guaranteed to still be alive.
 */
public class TestListener implements ITestListener, IExecutionListener {

    private static final Logger LOG = LoggerFactory.getLogger(TestListener.class);

    @Override
    public void onExecutionStart() {
        writeAllureEnvironment();
    }

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info("START  {}", name(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("PASS   {} ({} ms)", name(result), result.getEndMillis() - result.getStartMillis());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LOG.error("FAIL   {}", name(result), result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("SKIP   {}", name(result));
    }

    private static String name(ITestResult r) {
        return r.getTestClass().getRealClass().getSimpleName() + "." + r.getMethod().getMethodName()
                + (r.getParameters().length > 0 ? java.util.Arrays.toString(r.getParameters()) : "");
    }

    private static void writeAllureEnvironment() {
        Path dir = Paths.get(System.getProperty("allure.results.directory", "target/allure-results"));
        Properties p = new Properties();
        p.setProperty("Environment", Config.env());
        p.setProperty("Base URL", Config.baseUrl());
        p.setProperty("Browser", Config.browser());
        p.setProperty("Headless", String.valueOf(Config.headless()));
        p.setProperty("Grid", Config.gridUrl().orElse("local"));
        p.setProperty("OS", System.getProperty("os.name"));
        p.setProperty("Java", System.getProperty("java.version"));
        try {
            Files.createDirectories(dir);
            try (OutputStream out = Files.newOutputStream(dir.resolve("environment.properties"))) {
                p.store(out, "Allure environment");
            }
        } catch (IOException e) {
            LOG.warn("Could not write Allure environment.properties", e);
        }
    }
}
