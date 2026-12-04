package framework.components;

import framework.constants.SortOption;
import framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Sidebar component containing Sort, Price Slider, Search, Category, Brand, and Eco-friendly filters.
 */
public class FilterSidebarComponent extends BasePage {

    private static final By FILTERS_PANEL = By.cssSelector("[data-test='filters']");
    private static final By SORT_SELECT = By.cssSelector("[data-test='sort']");
    private static final By SEARCH_INPUT = By.cssSelector("[data-test='search-query']");
    private static final By SEARCH_SUBMIT = By.cssSelector("[data-test='search-submit']");
    private static final By SEARCH_RESET = By.cssSelector("[data-test='search-reset']");
    private static final By EMPTY_RESULTS = By.cssSelector("[data-test='no-results'], [data-test='category-empty']");
    private static final By ECO_FRIENDLY_CHECKBOX = By.cssSelector("[data-test='eco-friendly-filter']");
    private static final By CATEGORY_CHECKBOXES = By.cssSelector("input[type='checkbox'][name='category_id']");
    private static final By BRAND_CHECKBOXES = By.cssSelector("input[type='checkbox'][name='brand_id']");
    private static final By SLIDER_MIN_POINTER = By.cssSelector("ngx-slider span.ngx-slider-pointer-min");
    private static final By SLIDER_MAX_POINTER = By.cssSelector("ngx-slider span.ngx-slider-pointer-max");

    public FilterSidebarComponent(WebDriver driver) {
        super(driver);
    }

    public boolean isFiltersPanelDisplayed() {
        return isDisplayed(FILTERS_PANEL) || (isDisplayed(SORT_SELECT) && isDisplayed(SEARCH_INPUT));
    }

    public void search(String query) {
        String previousResults = productCardSignature();
        submitSearch(query);
        wait.until(d -> !previousResults.equals(productCardSignature()) || isDisplayed(EMPTY_RESULTS));
        waitForNetworkIdle();
    }

    public void submitSearch(String query) {
        type(SEARCH_INPUT, query);
        click(SEARCH_SUBMIT);
    }

    public String getSearchQuery() {
        return getAttribute(SEARCH_INPUT, "value");
    }

    public void resetSearch() {
        String previousResults = productCardSignature();
        click(SEARCH_RESET);
        wait.until(d -> !previousResults.equals(productCardSignature()) || isDisplayed(EMPTY_RESULTS));
        waitForNetworkIdle();
    }

    public void sortBy(SortOption option) {
        String previousResults = productCardSignature();
        selectDropdownByValue(SORT_SELECT, option.getValue());
        wait.until(d -> option.getValue().equals(d.findElement(SORT_SELECT).getAttribute("value"))
                && (previousResults.isEmpty() || !previousResults.equals(productCardSignature())));
        waitForNetworkIdle();
    }

    public void toggleEcoFriendlyFilter() {
        click(ECO_FRIENDLY_CHECKBOX);
        waitForNetworkIdle();
    }

    public List<WebElement> getCategoryCheckboxes() {
        return getElements(CATEGORY_CHECKBOXES);
    }

    public List<WebElement> getBrandCheckboxes() {
        return getElements(BRAND_CHECKBOXES);
    }

    public void selectCategoryById(String categoryId) {
        click(By.cssSelector("input[type='checkbox'][name='category_id'][value='" + categoryId + "']"));
        waitForNetworkIdle();
    }

    public void selectBrandById(String brandId) {
        click(By.cssSelector("input[type='checkbox'][name='brand_id'][value='" + brandId + "']"));
        waitForNetworkIdle();
    }

    public void selectBrandByLabel(String brandName) {
        String previousResults = productCardSignature();
        click(By.xpath("//label[contains(normalize-space(),'" + brandName + "')]//input[@name='brand_id']"));
        wait.until(d -> !previousResults.equals(productCardSignature()) || isDisplayed(EMPTY_RESULTS));
        waitForNetworkIdle();
    }

    public void selectCategoryByLabel(String categoryName) {
        String previousResults = productCardSignature();
        click(By.xpath("//label[contains(normalize-space(),'" + categoryName + "')]//input[@name='category_id']"));
        wait.until(d -> !previousResults.equals(productCardSignature()) || isDisplayed(EMPTY_RESULTS));
        waitForNetworkIdle();
    }

    private String productCardSignature() {
        Object result = executeJs(
                "return Array.from(document.querySelectorAll(\"a.card[data-test^='product-']\"))"
                        + ".map(card => card.getAttribute('data-test')).join('|');");
        if (!(result instanceof String signature)) {
            throw new IllegalStateException("Product card signature query did not return text");
        }
        return signature;
    }

    public void dragMinPriceSlider(int xOffset) {
        WebElement minHandle = waitForElement(SLIDER_MIN_POINTER);
        scrollElementIntoView(minHandle);
        actions.dragAndDropBy(minHandle, xOffset, 0).perform();
        waitForNetworkIdle();
    }

    public void dragMaxPriceSlider(int xOffset) {
        WebElement maxHandle = waitForElement(SLIDER_MAX_POINTER);
        scrollElementIntoView(maxHandle);
        actions.dragAndDropBy(maxHandle, xOffset, 0).perform();
        waitForNetworkIdle();
    }
}
