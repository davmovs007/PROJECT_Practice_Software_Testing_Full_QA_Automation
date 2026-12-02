package framework.utils;

import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

/**
 * Helper for attaching diagnostic evidence (screenshots, DOM source, URL, browser console logs) to Allure reports.
 */
public final class AllureAttachmentUtils {

    private static final Logger LOG = LoggerFactory.getLogger(AllureAttachmentUtils.class);

    private AllureAttachmentUtils() {
    }

    public static void attachScreenshot(WebDriver driver, String name) {
        if (driver == null) {
            return;
        }
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(name, "image/png", new ByteArrayInputStream(screenshot), ".png");
        } catch (Exception e) {
            LOG.warn("Could not capture screenshot: {}", e.getMessage());
        }
    }

    public static void attachPageSource(WebDriver driver) {
        if (driver == null) {
            return;
        }
        try {
            String source = driver.getPageSource();
            if (source != null) {
                Allure.addAttachment("Page Source", "text/html",
                        new ByteArrayInputStream(source.getBytes(StandardCharsets.UTF_8)), ".html");
            }
        } catch (Exception e) {
            LOG.warn("Could not capture page source: {}", e.getMessage());
        }
    }

    public static void attachCurrentUrl(WebDriver driver) {
        if (driver == null) {
            return;
        }
        try {
            Allure.addAttachment("Current URL", "text/plain", driver.getCurrentUrl());
        } catch (Exception e) {
            LOG.warn("Could not capture current URL: {}", e.getMessage());
        }
    }

    public static void attachBrowserLogs(WebDriver driver) {
        if (driver == null) {
            return;
        }
        try {
            LogEntries logs = driver.manage().logs().get(LogType.BROWSER);
            String formatted = logs.getAll().stream()
                    .map(LogEntry::toString)
                    .collect(Collectors.joining("\n"));
            if (!formatted.isBlank()) {
                Allure.addAttachment("Browser Console Logs", "text/plain", formatted);
            }
        } catch (Exception e) {
            // Firefox/Edge/Safari may not support LogType.BROWSER via W3C WebDriver
            LOG.debug("Browser console logs unavailable: {}", e.getMessage());
        }
    }

    public static void attachText(String title, String content) {
        if (content != null) {
            Allure.addAttachment(title, "text/plain", content);
        }
    }
}
