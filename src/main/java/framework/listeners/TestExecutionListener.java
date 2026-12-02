package framework.listeners;

import framework.driver.DriverManager;
import framework.utils.AllureAttachmentUtils;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Global TestNG listener handling execution logging and automatic Allure failure evidence capture.
 */
public class TestExecutionListener implements ITestListener, ISuiteListener {

    private static final Logger LOG = LoggerFactory.getLogger(TestExecutionListener.class);

    @Override
    public void onStart(ISuite suite) {
        LOG.info("=== Starting Test Suite: {} ===", suite.getName());
    }

    @Override
    public void onFinish(ISuite suite) {
        LOG.info("=== Finished Test Suite: {} ===", suite.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info("[START] {}.{}", result.getTestClass().getName(), result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        long durationMs = result.getEndMillis() - result.getStartMillis();
        LOG.info("[PASS]  {}.{} ({} ms)", result.getTestClass().getName(), result.getMethod().getMethodName(), durationMs);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        long durationMs = result.getEndMillis() - result.getStartMillis();
        LOG.error("[FAIL]  {}.{} ({} ms) - {}",
                result.getTestClass().getName(),
                result.getMethod().getMethodName(),
                durationMs,
                result.getThrowable() != null ? result.getThrowable().getMessage() : "Unknown error");

        WebDriver driver = DriverManager.getDriver();
        if (driver != null) {
            AllureAttachmentUtils.attachScreenshot(driver, "Failure Screenshot - " + result.getMethod().getMethodName());
            AllureAttachmentUtils.attachCurrentUrl(driver);
            AllureAttachmentUtils.attachPageSource(driver);
            AllureAttachmentUtils.attachBrowserLogs(driver);
        }

        if (result.getThrowable() != null) {
            StringWriter sw = new StringWriter();
            result.getThrowable().printStackTrace(new PrintWriter(sw));
            AllureAttachmentUtils.attachText("Failure Stack Trace", sw.toString());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("[SKIP]  {}.{} - {}",
                result.getTestClass().getName(),
                result.getMethod().getMethodName(),
                result.getThrowable() != null ? result.getThrowable().getMessage() : "Skipped");
    }
}
