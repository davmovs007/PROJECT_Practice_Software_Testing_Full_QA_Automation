package framework.pages;

import framework.constants.AppRoutes;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object for Customer Favorites page ({@code /account/favorites}).
 */
public class FavoritesPage extends BasePage {

    private static final By FAVORITE_CARDS = By.cssSelector("div.card");
    private static final By PRODUCT_NAMES = By.cssSelector("[data-test='product-name']");
    private static final By DELETE_BUTTONS = By.cssSelector("[data-test='delete']");
    private static final By EMPTY_STATE = By.cssSelector("[data-test='no-favorites'], .alert-info");

    public FavoritesPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Favorites page")
    public FavoritesPage open() {
        navigateTo(AppRoutes.ACCOUNT_FAVORITES);
        waitForPageLoad();
        return this;
    }

    public List<String> getFavoriteProductNames() {
        wait.until(d -> d.findElements(PRODUCT_NAMES).stream().anyMatch(org.openqa.selenium.WebElement::isDisplayed)
                || d.findElements(EMPTY_STATE).stream().anyMatch(org.openqa.selenium.WebElement::isDisplayed));
        return getElements(PRODUCT_NAMES).stream()
                .map(el -> el.getText().trim())
                .collect(Collectors.toList());
    }

    public int getFavoritesCount() {
        return getElements(FAVORITE_CARDS).size();
    }

    @Step("Delete first favorite item")
    public FavoritesPage deleteFirstFavorite() {
        click(DELETE_BUTTONS);
        wait.until(d -> d.findElements(FAVORITE_CARDS).isEmpty()
                || d.findElements(PRODUCT_NAMES).isEmpty());
        return this;
    }
}
