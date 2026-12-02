package framework.pages;

import framework.constants.AppRoutes;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for Customer Messages page ({@code /account/messages}).
 */
public class MessagesPage extends BasePage {

    private static final By PAGE_TITLE = By.cssSelector("[data-test='page-title']");
    private static final By MESSAGE_ROWS = By.cssSelector("table tbody tr");

    public MessagesPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Account Messages page")
    public MessagesPage open() {
        navigateTo(AppRoutes.ACCOUNT_MESSAGES);
        waitForElement(PAGE_TITLE);
        return this;
    }

    public String getPageTitleText() {
        return getText(PAGE_TITLE);
    }

    public int getMessageRowCount() {
        return getElements(MESSAGE_ROWS).size();
    }
}
