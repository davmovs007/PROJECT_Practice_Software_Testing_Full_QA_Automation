package framework.pages;

import framework.config.FrameworkConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Base Page Object providing centralized, synchronized Selenium interactions.
 * Strictly avoids Thread.sleep() and uses explicit/fluent WebDriverWait conditions.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final Actions actions;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(FrameworkConfig.getExplicitWaitSeconds()));
        this.actions = new Actions(driver);
    }

    public void navigateTo(String route) {
        String baseUrl = FrameworkConfig.getUiBaseUrl();
        String normalizedRoute = route.startsWith("/") ? route : "/" + route;
        driver.get(baseUrl + normalizedRoute);
        waitForPageLoad();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    protected WebElement waitForElement(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForElementClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected boolean waitForElementInvisible(By locator) {
        try {
            return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected boolean waitForDisplayed(By locator) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected void waitForUrlContains(String urlFragment) {
        wait.until(ExpectedConditions.urlContains(urlFragment));
    }

    protected void click(By locator) {
        FluentWait<WebDriver> fluentWait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(FrameworkConfig.getExplicitWaitSeconds()))
                .pollingEvery(Duration.ofMillis(250))
                .ignoring(StaleElementReferenceException.class);
        fluentWait.until(d -> {
            WebElement element = d.findElement(locator);
            if (!element.isDisplayed() || !element.isEnabled()) {
                return null;
            }
            scrollElementIntoView(element);
            element.click();
            return true;
        });
    }

    protected void type(By locator, String text) {
        WebElement element = waitForElement(locator);
        scrollElementIntoView(element);
        element.clear();
        if (text != null && !text.isEmpty()) {
            element.sendKeys(text);
        }
    }

    protected void typeAndBlur(By locator, String text) {
        WebElement element = waitForElement(locator);
        scrollElementIntoView(element);
        element.clear();
        if (text != null && !text.isEmpty()) {
            element.sendKeys(text);
        }
        element.sendKeys(Keys.TAB);
    }

    protected void clearAndType(By locator, String text) {
        WebElement element = waitForElement(locator);
        scrollElementIntoView(element);
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        element.clear();
        if (text != null && !text.isEmpty()) {
            element.sendKeys(text);
        }
    }

    protected String getText(By locator) {
        return wait.until(ExpectedConditions.refreshed(
                ExpectedConditions.visibilityOfElementLocated(locator))).getText().trim();
    }

    protected String getAttribute(By locator, String attribute) {
        return wait.until(ExpectedConditions.refreshed(
                ExpectedConditions.visibilityOfElementLocated(locator))).getAttribute(attribute);
    }

    protected boolean isDisplayed(By locator) {
        try {
            List<WebElement> elements = driver.findElements(locator);
            return !elements.isEmpty() && elements.get(0).isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    protected boolean isElementPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    protected List<WebElement> getElements(By locator) {
        return driver.findElements(locator);
    }

    protected void scrollToElement(By locator) {
        WebElement element = waitForElement(locator);
        scrollElementIntoView(element);
    }

    protected void scrollElementIntoView(WebElement element) {
        executeJs("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
    }

    protected void selectDropdownOption(By locator, String visibleText) {
        WebElement element = waitForElement(locator);
        scrollElementIntoView(element);
        new Select(element).selectByVisibleText(visibleText);
    }

    protected void selectDropdownByValue(By locator, String value) {
        WebElement element = waitForElement(locator);
        scrollElementIntoView(element);
        new Select(element).selectByValue(value);
    }

    protected void hover(By locator) {
        WebElement element = waitForElement(locator);
        actions.moveToElement(element).perform();
    }

    protected void pressKey(By locator, Keys key) {
        waitForElement(locator).sendKeys(key);
    }

    protected Object executeJs(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    public void waitForPageLoad() {
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    public void waitForNetworkIdle() {
        waitForPageLoad();
        wait.until(d -> Boolean.TRUE.equals(((JavascriptExecutor) d)
                .executeScript("return document.querySelectorAll('.skeleton').length === 0;")));
    }
}
