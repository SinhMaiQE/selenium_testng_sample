package com.crm.automation.core.reporting;

import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Attaches evidence to the current Allure test and optionally keeps a copy on disk. */
public final class AllureAttachments {

    private static final Logger LOG = LoggerFactory.getLogger(AllureAttachments.class);
    private static final Path SCREENSHOT_DIR = Paths.get("target", "screenshots");
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private AllureAttachments() {
    }

    public static void screenshot(WebDriver driver, String testName) {
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Screenshot - " + testName, "image/png", new ByteArrayInputStream(png), "png");

            Files.createDirectories(SCREENSHOT_DIR);
            Files.write(SCREENSHOT_DIR.resolve(safe(testName) + "_" + LocalDateTime.now().format(TS) + ".png"), png);
        } catch (Exception e) {
            LOG.warn("Could not capture screenshot for {}", testName, e);
        }
    }

    public static void pageSource(WebDriver driver) {
        try {
            text("Page source", driver.getPageSource(), "text/html", "html");
        } catch (Exception e) {
            LOG.warn("Could not capture page source", e);
        }
    }

    public static void currentUrl(WebDriver driver) {
        try {
            text("URL", driver.getCurrentUrl(), "text/plain", "txt");
        } catch (Exception e) {
            LOG.warn("Could not read current URL", e);
        }
    }

    public static void video(Path file) {
        try (InputStream in = Files.newInputStream(file)) {
            Allure.addAttachment("Video - " + file.getFileName(), "video/avi", in, "avi");
        } catch (IOException e) {
            LOG.warn("Could not attach video {}", file, e);
        }
    }

    private static void text(String name, String content, String mime, String ext) {
        Allure.addAttachment(name, mime,
                new ByteArrayInputStream(content == null ? new byte[0] : content.getBytes(StandardCharsets.UTF_8)), ext);
    }

    static String safe(String name) {
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
