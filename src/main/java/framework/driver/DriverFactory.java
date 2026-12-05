package framework.driver;

import framework.config.ConfigManager;
import framework.config.FrameworkConfig;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Factory responsible for instantiating local (Selenium Manager / WebDriverManager)
 * or remote (BrowserStack / Selenium Grid) WebDriver instances.
 */
public final class DriverFactory {

    private static final Logger LOG = LoggerFactory.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    public static WebDriver createDriver(String browserOverride) {
        String browser = (browserOverride != null && !browserOverride.isBlank())
                ? browserOverride.trim().toLowerCase()
                : FrameworkConfig.getBrowser();
        boolean headless = FrameworkConfig.isHeadless();
        boolean useWdm = "wdm".equalsIgnoreCase(FrameworkConfig.getDriverManagerType());

        String remoteUrl = ConfigManager.get("remote.grid.url");
        if (remoteUrl != null && !remoteUrl.isBlank()) {
            return createRemoteDriver(browser, remoteUrl);
        }

        String bsUser = ConfigManager.get("browserstack.username");
        String bsKey = ConfigManager.get("browserstack.accessKey");
        if (bsUser != null && !bsUser.isBlank() && bsKey != null && !bsKey.isBlank()) {
            return createBrowserStackDriver(browser, bsUser, bsKey);
        }

        LOG.info("Creating local WebDriver: browser={}, headless={}, manager={}",
                browser, headless, useWdm ? "WebDriverManager" : "SeleniumManager");

        WebDriver driver = switch (browser) {
            case "chrome" -> createChromeDriver(headless, useWdm);
            case "firefox" -> createFirefoxDriver(headless, useWdm);
            case "edge" -> createEdgeDriver(headless, useWdm);
            case "safari" -> new SafariDriver();
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        };

        configureTimeouts(driver, headless);
        return driver;
    }

    private static WebDriver createChromeDriver(boolean headless, boolean useWdm) {
        if (useWdm) {
            WebDriverManager.chromedriver().setup();
        }
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--disable-gpu");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.setExperimentalOption("excludeSwitches", java.util.Collections.singletonList("enable-automation"));
        options.setExperimentalOption("useAutomationExtension", false);
        options.addArguments("--window-size=1920,1080");

        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
            options.addArguments("--user-agent=Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36");
        } else {
            options.addArguments("--start-maximized");
        }

        WebDriver driver = new ChromeDriver(options);
        if (headless) {
            driver.manage().window().setSize(new org.openqa.selenium.Dimension(1920, 1080));
        }
        return driver;
    }

    private static WebDriver createFirefoxDriver(boolean headless, boolean useWdm) {
        if (useWdm) {
            WebDriverManager.firefoxdriver().setup();
        }
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless", "--width=1920", "--height=1080");
        }
        return new FirefoxDriver(options);
    }

    private static WebDriver createEdgeDriver(boolean headless, boolean useWdm) {
        if (useWdm) {
            WebDriverManager.edgedriver().setup();
        }
        EdgeOptions options = new EdgeOptions();
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        return new EdgeDriver(options);
    }

    private static WebDriver createRemoteDriver(String browser, String remoteUrl) {
        MutableCapabilities caps = switch (browser) {
            case "firefox" -> new FirefoxOptions();
            case "edge" -> new EdgeOptions();
            default -> new ChromeOptions();
        };
        try {
            WebDriver driver = new RemoteWebDriver(new URL(remoteUrl), caps);
            configureTimeouts(driver, true);
            return driver;
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid remote grid URL: " + remoteUrl, e);
        }
    }

    private static WebDriver createBrowserStackDriver(String browser, String user, String key) {
        MutableCapabilities capabilities = new MutableCapabilities();
        capabilities.setCapability("browserName", browser);
        Map<String, Object> bstackOptions = new HashMap<>();
        bstackOptions.put("os", ConfigManager.get("browserstack.os", "Windows"));
        bstackOptions.put("osVersion", ConfigManager.get("browserstack.osVersion", "11"));
        bstackOptions.put("projectName", "Practice Software Testing Automation");
        bstackOptions.put("buildName", ConfigManager.get("browserstack.build", "local-build"));
        capabilities.setCapability("bstack:options", bstackOptions);

        String hubUrl = String.format("https://%s:%s@hub-cloud.browserstack.com/wd/hub", user, key);
        try {
            WebDriver driver = new RemoteWebDriver(new URL(hubUrl), capabilities);
            configureTimeouts(driver, false);
            return driver;
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Failed to build BrowserStack hub URL", e);
        }
    }

    private static void configureTimeouts(WebDriver driver, boolean headless) {
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(FrameworkConfig.getPageLoadTimeoutSeconds()));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(FrameworkConfig.getScriptTimeoutSeconds()));
        if (!headless) {
            try {
                driver.manage().window().maximize();
            } catch (Exception e) {
                LOG.debug("Window maximize skipped: {}", e.getMessage());
            }
        }
    }
}
