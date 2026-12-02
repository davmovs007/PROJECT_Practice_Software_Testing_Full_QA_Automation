package framework.pages;

import framework.components.HeaderComponent;
import framework.constants.AppRoutes;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object for Toolshop Rentals page ({@code /rentals}).
 */
public class RentalsPage extends BasePage {

    private static final By PAGE_TITLE = By.cssSelector("[data-test='page-title']");
    private static final By RENTAL_CARDS = By.cssSelector(".card");

    private final HeaderComponent header;

    public RentalsPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
    }

    @Step("Open Rentals page")
    public RentalsPage open() {
        navigateTo(AppRoutes.RENTALS);
        waitForElement(PAGE_TITLE);
        return this;
    }

    public HeaderComponent header() {
        return header;
    }

    public String getPageTitleText() {
        return getText(PAGE_TITLE);
    }

    public List<WebElement> getRentalCards() {
        return getElements(RENTAL_CARDS);
    }
}
