package framework.pages;

import framework.constants.AppRoutes;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for Product Comparison page ({@code /comparison}).
 */
public class ComparisonPage extends BasePage {

    private static final By COMPARISON_TITLE = By.cssSelector("[data-test='comparison-title']");
    private static final By COMPARISON_TABLE = By.cssSelector("[data-test='comparison-table']");
    private static final By COMPARISON_EMPTY = By.cssSelector("[data-test='comparison-empty']");
    private static final By CLEAR_COMPARISON = By.cssSelector("[data-test='clear-comparison']");
    private static final By SHOW_DIFFERENCES = By.cssSelector("[data-test='show-differences']");
    private static final By COMPARE_PRODUCT_NAMES = By.cssSelector("[data-test='comparison-table'] [data-test='product-name']");

    public ComparisonPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Product Comparison page")
    public ComparisonPage open() {
        navigateTo(AppRoutes.COMPARISON);
        wait.until(d -> d.findElements(COMPARISON_TABLE).stream().anyMatch(org.openqa.selenium.WebElement::isDisplayed)
                || d.findElements(COMPARISON_EMPTY).stream().anyMatch(org.openqa.selenium.WebElement::isDisplayed));
        return this;
    }

    public boolean isTitleDisplayed() {
        return isDisplayed(COMPARISON_TITLE);
    }

    public boolean isTableDisplayed() {
        return isDisplayed(COMPARISON_TABLE);
    }

    public boolean isEmptyStateDisplayed() {
        return isDisplayed(COMPARISON_EMPTY);
    }

    public int getComparedProductCount() {
        return getElements(COMPARE_PRODUCT_NAMES).size();
    }

    public ComparisonPage toggleShowDifferences() {
        click(SHOW_DIFFERENCES);
        return this;
    }

    public ComparisonPage clearComparison() {
        click(CLEAR_COMPARISON);
        return this;
    }
}
