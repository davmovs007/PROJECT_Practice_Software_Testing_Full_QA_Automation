package framework.pages;

import framework.components.FilterSidebarComponent;
import framework.components.HeaderComponent;
import framework.components.ProductCardComponent;
import framework.constants.AppRoutes;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object for Category Listing page ({@code /category/:name}).
 */
public class CategoryPage extends BasePage {

    private static final By PAGE_TITLE = By.cssSelector("[data-test='page-title']");
    private static final By PRODUCT_CARDS = By.cssSelector("a.card[data-test^='product-']");
    private static final By CATEGORY_EMPTY = By.cssSelector("[data-test='category-empty']");

    private final HeaderComponent header;
    private final FilterSidebarComponent filters;

    public CategoryPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
        this.filters = new FilterSidebarComponent(driver);
    }

    @Step("Open Category page for slug: {slug}")
    public CategoryPage open(String slug) {
        navigateTo(AppRoutes.CATEGORY + slug);
        waitForElement(PAGE_TITLE);
        waitForNetworkIdle();
        return this;
    }

    public HeaderComponent header() {
        return header;
    }

    public FilterSidebarComponent filters() {
        return filters;
    }

    public String getPageTitleText() {
        return getText(PAGE_TITLE);
    }

    public List<ProductCardComponent> getProductCards() {
        waitForNetworkIdle();
        wait.until(d -> !d.findElements(PRODUCT_CARDS).isEmpty()
                || d.findElements(CATEGORY_EMPTY).stream().anyMatch(WebElement::isDisplayed));
        return ProductCardComponent.findAll(driver, PRODUCT_CARDS);
    }

    public boolean isEmptyStateDisplayed() {
        return isDisplayed(CATEGORY_EMPTY);
    }
}
