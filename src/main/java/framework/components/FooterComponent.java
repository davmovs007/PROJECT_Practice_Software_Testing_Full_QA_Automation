package framework.components;

import framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Shared footer component across Toolshop pages.
 */
public class FooterComponent extends BasePage {

    private static final By PRIVACY_LINK = By.cssSelector("a[routerlink='/privacy'], a[href='/privacy']");
    private static final By FOOTER = By.tagName("app-footer");

    public FooterComponent(WebDriver driver) {
        super(driver);
    }

    public boolean isFooterDisplayed() {
        return isDisplayed(FOOTER);
    }

    public void clickPrivacyPolicy() {
        click(PRIVACY_LINK);
    }
}
