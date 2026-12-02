package framework.components;

import framework.config.FrameworkConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Wrapper around a single product card rendered in catalog/category/search views.
 */
public class ProductCardComponent {

    private static final By PRODUCT_NAME = By.cssSelector("[data-test='product-name']");
    private static final By PRODUCT_PRICE = By.cssSelector("[data-test='product-price']");
    private static final By OUT_OF_STOCK = By.cssSelector("[data-test='out-of-stock']");
    private static final By CO2_BADGE = By.cssSelector("[data-test='co2-rating-badge']");

    private final WebDriver driver;
    private final String rootSelector;

    private ProductCardComponent(WebDriver driver, String testId) {
        this.driver = driver;
        this.rootSelector = "a.card[data-test='" + testId + "']";
    }

    public static List<ProductCardComponent> findAll(WebDriver driver, By cardsLocator) {
        String locator = cardsLocator.toString();
        String cssPrefix = "By.cssSelector: ";
        if (!locator.startsWith(cssPrefix)) {
            throw new IllegalArgumentException("Product card locator must be a CSS selector: " + locator);
        }
        Object result = ((JavascriptExecutor) driver).executeScript(
                "return Array.from(document.querySelectorAll(arguments[0]))"
                        + ".map(card => card.getAttribute('data-test'));",
                locator.substring(cssPrefix.length()));
        if (!(result instanceof List<?> ids)) {
            throw new IllegalStateException("Product card query did not return a list of test IDs");
        }
        return ids.stream()
                .map(id -> {
                    if (!(id instanceof String testId) || testId.isBlank()) {
                        throw new IllegalStateException("Product card has no data-test identifier");
                    }
                    return new ProductCardComponent(driver, testId);
                })
                .toList();
    }

    public String getName() {
        return waitForChild(PRODUCT_NAME).getText().trim();
    }

    public double getPrice() {
        String raw = waitForChild(PRODUCT_PRICE).getText().replaceAll("[^0-9.]", "");
        return raw.isEmpty() ? 0.0 : Double.parseDouble(raw);
    }

    public boolean isOutOfStock() {
        List<WebElement> badges = driver.findElements(withinRoot(OUT_OF_STOCK));
        return !badges.isEmpty() && badges.get(0).isDisplayed();
    }

    public boolean hasCo2Badge() {
        return !driver.findElements(withinRoot(CO2_BADGE)).isEmpty();
    }

    public String getCo2Rating() {
        List<WebElement> badges = driver.findElements(withinRoot(CO2_BADGE));
        if (badges.isEmpty()) {
            return "";
        }
        List<WebElement> activeLetter = driver.findElements(withinRoot(
                By.cssSelector("[data-test='co2-rating-badge'] .co2-letter.active")));
        return activeLetter.isEmpty() ? badges.get(0).getText().trim() : activeLetter.get(0).getText().trim();
    }

    public void click() {
        new WebDriverWait(driver, Duration.ofSeconds(FrameworkConfig.getExplicitWaitSeconds()))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .until(d -> {
                    WebElement card = d.findElement(By.cssSelector(rootSelector));
                    return card.isDisplayed() && card.isEnabled() ? card : null;
                })
                .click();
    }

    private WebElement waitForChild(By child) {
        return new WebDriverWait(driver, Duration.ofSeconds(FrameworkConfig.getExplicitWaitSeconds()))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .until(d -> {
                    WebElement element = d.findElement(withinRoot(child));
                    return element.isDisplayed() ? element : null;
                });
    }

    private By withinRoot(By child) {
        return By.cssSelector(rootSelector + " " + child.toString().replace("By.cssSelector: ", ""));
    }
}
