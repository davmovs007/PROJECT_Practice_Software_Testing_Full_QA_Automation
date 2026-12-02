package framework.pages;

import framework.components.HeaderComponent;
import framework.constants.AppRoutes;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object for Toolshop Product Detail page ({@code /product/:id}).
 */
public class ProductDetailPage extends BasePage {

    private static final By PRODUCT_NAME = By.cssSelector("[data-test='product-name']");
    private static final By UNIT_PRICE = By.cssSelector("[data-test='unit-price']");
    private static final By DESCRIPTION = By.cssSelector("[data-test='product-description']");
    private static final By QUANTITY_INPUT = By.cssSelector("[data-test='quantity']");
    private static final By INCREASE_QTY = By.cssSelector("[data-test='increase-quantity']");
    private static final By DECREASE_QTY = By.cssSelector("[data-test='decrease-quantity']");
    private static final By ADD_TO_CART = By.cssSelector("[data-test='add-to-cart']");
    private static final By ADD_TO_FAVORITES = By.cssSelector("[data-test='add-to-favorites']");
    private static final By ADD_TO_COMPARE = By.cssSelector("[data-test='add-to-compare']");
    private static final By OUT_OF_STOCK = By.cssSelector("[data-test='out-of-stock']");
    private static final By ECO_BADGE = By.cssSelector("[data-test='eco-badge']");
    private static final By SPECS_TABLE = By.cssSelector("[data-test='product-specs']");
    private static final By SPEC_ROWS = By.cssSelector("[data-test='spec-row']");
    private static final By TOAST_ALERT = By.cssSelector(".toast-message, .toast-body, #toast-container .ngx-toastr");
    private static final By RELATED_CARDS = By.cssSelector(".container .card");

    private final HeaderComponent header;

    public ProductDetailPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
    }

    @Step("Open Product Detail page for product ID {productId}")
    public ProductDetailPage open(String productId) {
        navigateTo(AppRoutes.PRODUCT_DETAIL + productId);
        return waitForProductLoaded();
    }

    public ProductDetailPage waitForProductLoaded() {
        waitForElement(PRODUCT_NAME);
        wait.until(d -> !d.findElements(ADD_TO_CART).isEmpty()
                || !d.findElements(OUT_OF_STOCK).isEmpty());
        return this;
    }

    public HeaderComponent header() {
        return header;
    }

    public String getProductName() {
        return getText(PRODUCT_NAME);
    }

    public double getUnitPrice() {
        String raw = getText(UNIT_PRICE).replaceAll("[^0-9.]", "");
        return Double.parseDouble(raw);
    }

    public String getDescription() {
        return getText(DESCRIPTION);
    }

    public int getQuantity() {
        return Integer.parseInt(getAttribute(QUANTITY_INPUT, "value"));
    }

    @Step("Set quantity to {quantity}")
    public ProductDetailPage setQuantity(int quantity) {
        clearAndType(QUANTITY_INPUT, String.valueOf(quantity));
        return this;
    }

    @Step("Click increase quantity")
    public ProductDetailPage increaseQuantity() {
        click(INCREASE_QTY);
        return this;
    }

    @Step("Click decrease quantity")
    public ProductDetailPage decreaseQuantity() {
        click(DECREASE_QTY);
        return this;
    }

    @Step("Click Add to Cart")
    public ProductDetailPage addToCart() {
        click(ADD_TO_CART);
        waitForElement(TOAST_ALERT);
        return this;
    }

    public boolean isAddToCartEnabled() {
        return waitForElement(ADD_TO_CART).isEnabled();
    }

    public boolean isOutOfStockDisplayed() {
        return isDisplayed(OUT_OF_STOCK);
    }

    public boolean isEcoBadgeDisplayed() {
        return isDisplayed(ECO_BADGE);
    }

    @Step("Click Add to Favorites")
    public ProductDetailPage addToFavorites() {
        click(ADD_TO_FAVORITES);
        waitForElement(TOAST_ALERT);
        return this;
    }

    @Step("Click Add to Compare")
    public ProductDetailPage addToCompare() {
        click(ADD_TO_COMPARE);
        return this;
    }

    public boolean isSpecsTableDisplayed() {
        return isDisplayed(SPECS_TABLE);
    }

    public int getSpecsRowCount() {
        return getElements(SPEC_ROWS).size();
    }

    public String getToastMessage() {
        return getText(TOAST_ALERT);
    }

    public List<WebElement> getRelatedProductCards() {
        return getElements(RELATED_CARDS);
    }
}
