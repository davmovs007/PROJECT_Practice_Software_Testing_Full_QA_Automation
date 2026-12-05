package framework.components;

import framework.constants.AppRoutes;
import framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Shared top navigation bar component present across Toolshop pages.
 */
public class HeaderComponent extends BasePage {

    private static final By NAV_HOME = By.cssSelector("[data-test='nav-home']");
    private static final By NAV_CATEGORIES = By.cssSelector("[data-test='nav-categories']");
    private static final By NAV_HAND_TOOLS = By.cssSelector("[data-test='nav-hand-tools']");
    private static final By NAV_POWER_TOOLS = By.cssSelector("[data-test='nav-power-tools']");
    private static final By NAV_OTHER = By.cssSelector("[data-test='nav-other']");
    private static final By NAV_SPECIAL_TOOLS = By.cssSelector("[data-test='nav-special-tools']");
    private static final By NAV_RENTALS = By.cssSelector("[data-test='nav-rentals']");
    private static final By NAV_CONTACT = By.cssSelector("[data-test='nav-contact']");
    private static final By NAV_SIGN_IN = By.cssSelector("[data-test='nav-sign-in']");
    private static final By NAV_MENU = By.cssSelector("[data-test='nav-menu'], a#menu, nav a.dropdown-toggle");
    private static final By NAV_MY_ACCOUNT = By.cssSelector("[data-test='nav-my-account']");
    private static final By NAV_MY_FAVORITES = By.cssSelector("[data-test='nav-my-favorites']");
    private static final By NAV_MY_INVOICES = By.cssSelector("[data-test='nav-my-invoices']");
    private static final By NAV_MY_MESSAGES = By.cssSelector("[data-test='nav-my-messages']");
    private static final By NAV_MY_PROFILE = By.cssSelector("[data-test='nav-my-profile']");
    private static final By NAV_SIGN_OUT = By.cssSelector("[data-test='nav-sign-out']");
    private static final By NAV_CART = By.cssSelector("[data-test='nav-cart']");
    private static final By CART_QUANTITY = By.cssSelector("[data-test='cart-quantity']");
    private static final By LANGUAGE_SELECT = By.cssSelector("[data-test='language-select']");
    private static final By NAVBAR_TOGGLER = By.cssSelector("button.navbar-toggler");

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    public void expandMobileMenuIfCollapsed() {
        if (isDisplayed(NAVBAR_TOGGLER)) {
            String expanded = getAttribute(NAVBAR_TOGGLER, "aria-expanded");
            if (!"true".equalsIgnoreCase(expanded)) {
                click(NAVBAR_TOGGLER);
            }
        }
    }

    public void clickHome() {
        expandMobileMenuIfCollapsed();
        click(NAV_HOME);
    }

    public void openCategoriesDropdown() {
        expandMobileMenuIfCollapsed();
        click(NAV_CATEGORIES);
    }

    public void clickHandToolsCategory() {
        openCategoriesDropdown();
        click(NAV_HAND_TOOLS);
    }

    public void clickPowerToolsCategory() {
        openCategoriesDropdown();
        click(NAV_POWER_TOOLS);
    }

    public void clickOtherCategory() {
        openCategoriesDropdown();
        click(NAV_OTHER);
    }

    public void clickSpecialToolsCategory() {
        openCategoriesDropdown();
        click(NAV_SPECIAL_TOOLS);
    }

    public void clickRentals() {
        openCategoriesDropdown();
        click(NAV_RENTALS);
    }

    public void clickContact() {
        expandMobileMenuIfCollapsed();
        click(NAV_CONTACT);
        waitForUrlContains(AppRoutes.CONTACT);
    }

    public void clickSignIn() {
        expandMobileMenuIfCollapsed();
        click(NAV_SIGN_IN);
        waitForUrlContains(AppRoutes.LOGIN);
    }

    public void clickCart() {
        expandMobileMenuIfCollapsed();
        click(NAV_CART);
        waitForUrlContains(AppRoutes.CHECKOUT);
    }

    public int getCartQuantity() {
        if (!isDisplayed(CART_QUANTITY)) {
            return 0;
        }
        String text = getText(CART_QUANTITY);
        return text.isEmpty() ? 0 : Integer.parseInt(text);
    }

    public boolean isSignInVisible() {
        return waitForDisplayed(NAV_SIGN_IN);
    }

    public boolean isUserMenuVisible() {
        boolean visible = waitForDisplayed(NAV_MENU);
        if (!visible) {
            String currentUrl = driver.getCurrentUrl();
            String bodyHtml = driver.findElements(By.tagName("body")).stream()
                    .findFirst()
                    .map(el -> el.getAttribute("innerHTML"))
                    .orElse("no <body> found");
            if (bodyHtml.length() > 1500) {
                bodyHtml = bodyHtml.substring(0, 1500);
            }
            throw new AssertionError("User menu not visible. URL=" + currentUrl + "\nBody HTML:\n" + bodyHtml);
        }
        return true;
    }

    public String getLoggedInUserName() {
        waitForElement(NAV_MENU);
        return getText(NAV_MENU);
    }

    public void openUserMenu() {
        expandMobileMenuIfCollapsed();
        click(NAV_MENU);
    }

    public void clickMyAccount() {
        openUserMenu();
        click(NAV_MY_ACCOUNT);
    }

    public void clickMyFavorites() {
        openUserMenu();
        click(NAV_MY_FAVORITES);
    }

    public void clickMyInvoices() {
        openUserMenu();
        click(NAV_MY_INVOICES);
    }

    public void clickMyMessages() {
        openUserMenu();
        click(NAV_MY_MESSAGES);
    }

    public void clickMyProfile() {
        openUserMenu();
        click(NAV_MY_PROFILE);
    }

    public void signOut() {
        openUserMenu();
        click(NAV_SIGN_OUT);
    }

    public void selectLanguage(String langCode) {
        expandMobileMenuIfCollapsed();
        click(LANGUAGE_SELECT);
        click(By.cssSelector("[data-test='lang-" + langCode.toLowerCase() + "']"));
    }

    public boolean isNavTogglerVisible() {
        return isDisplayed(NAVBAR_TOGGLER);
    }
}