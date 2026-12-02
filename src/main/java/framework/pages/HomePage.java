package framework.pages;

import framework.components.FilterSidebarComponent;
import framework.components.FooterComponent;
import framework.components.HeaderComponent;
import framework.components.PaginationComponent;
import framework.components.ProductCardComponent;
import framework.constants.AppRoutes;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/**
 * Page Object for Toolshop Home / Product Catalog page ({@code /}).
 */
public class HomePage extends BasePage {

    private static final By PRODUCT_CARDS = By.cssSelector("a.card[data-test^='product-']");
    private static final By NO_RESULTS = By.cssSelector("[data-test='no-results']");
    private static final By SEARCH_CAPTION = By.cssSelector("[data-test='search-caption']");
    private static final By SEARCH_TERM = By.cssSelector("[data-test='search-term']");
    private static final By COMPARISON_BAR = By.cssSelector("[data-test='comparison-bar']");
    private static final By COMPARE_BTN = By.cssSelector("[data-test='compare-btn']");

    private final HeaderComponent header;
    private final FooterComponent footer;
    private final FilterSidebarComponent filters;
    private final PaginationComponent pagination;

    public HomePage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
        this.footer = new FooterComponent(driver);
        this.filters = new FilterSidebarComponent(driver);
        this.pagination = new PaginationComponent(driver);
    }

    @Step("Open Home page")
    public HomePage open() {
        navigateTo(AppRoutes.HOME);
        waitForNetworkIdle();
        waitForElement(PRODUCT_CARDS);
        return this;
    }

    public HeaderComponent header() {
        return header;
    }

    public FooterComponent footer() {
        return footer;
    }

    public FilterSidebarComponent filters() {
        return filters;
    }

    public PaginationComponent pagination() {
        return pagination;
    }

    public boolean isBannerDisplayed() {
        return wait.until(d -> Boolean.TRUE.equals(executeJs(
                "return Array.from(document.querySelectorAll('img, body *')).some(element => {"
                        + "const r = element.getBoundingClientRect();"
                        + "const style = getComputedStyle(element);"
                        + "const hasImage = element instanceof HTMLImageElement"
                        + " ? element.complete && element.naturalWidth > 0"
                        + " : style.backgroundImage !== 'none';"
                        + "return r.width >= 500 && r.height >= 150 && hasImage;"
                        + "});")));
    }

    public List<ProductCardComponent> getProductCards() {
        waitForNetworkIdle();
        return ProductCardComponent.findAll(driver, PRODUCT_CARDS);
    }

    public List<String> getProductNames() {
        return readProductCardValues("product-name").stream()
                .map(String::trim)
                .toList();
    }

    public List<Double> getProductPrices() {
        return readProductCardValues("product-price").stream()
                .map(value -> Double.parseDouble(value.replaceAll("[^0-9.]", "")))
                .toList();
    }

    private List<String> readProductCardValues(String attribute) {
        waitForNetworkIdle();
        Object result = executeJs(
                "return Array.from(document.querySelectorAll(arguments[0])).map(card => {"
                        + "const value=card.querySelector('[data-test=\"' + arguments[1] + '\"]');"
                        + "return value ? value.innerText.trim() : null;"
                        + "}).filter(value => value !== null);",
                "a.card[data-test^='product-']", attribute);
        if (!(result instanceof List<?> values)) {
            throw new IllegalStateException("Product card value query did not return a list");
        }
        return values.stream()
                .map(value -> {
                    if (!(value instanceof String text) || text.isBlank()) {
                        throw new IllegalStateException("Product card value is missing or not text");
                    }
                    return text;
                })
                .toList();
    }

    @Step("Open first in-stock product from catalog")
    public ProductDetailPage openFirstInStockProduct() {
        for (ProductCardComponent card : getProductCards()) {
            if (!card.isOutOfStock()) {
                card.click();
                waitForUrlContains("/product/");
                return new ProductDetailPage(driver).waitForProductLoaded();
            }
        }
        throw new IllegalStateException("No in-stock product found on current catalog page");
    }

    @Step("Open product by name: {productName}")
    public ProductDetailPage openProductByName(String productName) {
        for (ProductCardComponent card : getProductCards()) {
            if (card.getName().equalsIgnoreCase(productName)) {
                card.click();
                waitForUrlContains("/product/");
                return new ProductDetailPage(driver).waitForProductLoaded();
            }
        }
        throw new IllegalArgumentException("Product not found on current page: " + productName);
    }

    @Step("Open product at index {index}")
    public ProductDetailPage openProductByIndex(int index) {
        ProductCardComponent.findAll(driver, PRODUCT_CARDS).get(index).click();
        waitForUrlContains("/product/");
        return new ProductDetailPage(driver).waitForProductLoaded();
    }

    public boolean isNoResultsDisplayed() {
        return isDisplayed(NO_RESULTS);
    }

    public boolean isSearchCaptionDisplayed() {
        return isDisplayed(SEARCH_CAPTION);
    }

    public String getSearchTermText() {
        return getText(SEARCH_TERM);
    }

    public boolean isComparisonBarDisplayed() {
        return isDisplayed(COMPARISON_BAR);
    }

    public ComparisonPage clickCompareNow() {
        click(COMPARE_BTN);
        waitForUrlContains(AppRoutes.COMPARISON);
        return new ComparisonPage(driver);
    }
}
