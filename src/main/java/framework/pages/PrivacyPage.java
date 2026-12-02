package framework.pages;

import framework.constants.AppRoutes;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for Privacy Policy page ({@code /privacy}).
 */
public class PrivacyPage extends BasePage {

    private static final By HEADING = By.cssSelector("h1");

    public PrivacyPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Privacy Policy page")
    public PrivacyPage open() {
        navigateTo(AppRoutes.PRIVACY);
        waitForElement(HEADING);
        return this;
    }

    public String getHeadingText() {
        return getText(HEADING);
    }
}
