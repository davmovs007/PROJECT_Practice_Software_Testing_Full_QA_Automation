package framework.pages;

import framework.components.HeaderComponent;
import framework.constants.AppRoutes;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for Customer Account Dashboard ({@code /account}).
 */
public class AccountPage extends BasePage {

    private static final By PAGE_TITLE = By.cssSelector("[data-test='page-title']");
    private static final By NAV_FAVORITES = By.cssSelector("[data-test='nav-favorites']");
    private static final By NAV_PROFILE = By.cssSelector("[data-test='nav-profile']");
    private static final By NAV_INVOICES = By.cssSelector("[data-test='nav-invoices']");
    private static final By NAV_MESSAGES = By.cssSelector("[data-test='nav-messages']");

    private final HeaderComponent header;

    public AccountPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
    }

    @Step("Open Account dashboard")
    public AccountPage open() {
        navigateTo(AppRoutes.ACCOUNT);
        return this;
    }

    public HeaderComponent header() {
        return header;
    }

    public String getPageTitleText() {
        return getText(PAGE_TITLE);
    }

    public boolean isPageContentDisplayed() {
        return isDisplayed(PAGE_TITLE);
    }

    public FavoritesPage openFavorites() {
        click(NAV_FAVORITES);
        waitForUrlContains(AppRoutes.ACCOUNT_FAVORITES);
        return new FavoritesPage(driver);
    }

    public ProfilePage openProfile() {
        click(NAV_PROFILE);
        waitForUrlContains(AppRoutes.ACCOUNT_PROFILE);
        return new ProfilePage(driver).waitForProfileLoaded();
    }

    public InvoicesPage openInvoices() {
        click(NAV_INVOICES);
        waitForUrlContains(AppRoutes.ACCOUNT_INVOICES);
        return new InvoicesPage(driver);
    }

    public MessagesPage openMessages() {
        click(NAV_MESSAGES);
        waitForUrlContains(AppRoutes.ACCOUNT_MESSAGES);
        return new MessagesPage(driver);
    }
}
