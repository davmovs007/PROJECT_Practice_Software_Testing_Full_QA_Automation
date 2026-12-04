package tests.base;

import framework.config.FrameworkConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

/**
 * Root TestNG base class defining suite-level lifecycle hooks.
 */
public abstract class BaseTest {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    @BeforeSuite(alwaysRun = true)
    public void beforeSuiteSetup() {
        log.info("Initializing QA Automation Framework | UI={} | API={} | Browser={} | Headless={}",
                FrameworkConfig.getUiBaseUrl(),
                FrameworkConfig.getApiBaseUrl(),
                FrameworkConfig.getBrowser(),
                FrameworkConfig.isHeadless());
    }

    @AfterClass(alwaysRun = true)
    public void afterClassTeardown() {
        log.info("Completed test class: {}", getClass().getSimpleName());
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuiteTeardown() {
        log.info("Test suite execution completed.");
    }
}
