package framework.pages;

import framework.constants.AppRoutes;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for Customer Profile & Change Password page ({@code /account/profile}).
 */
public class ProfilePage extends BasePage {

    private static final By FIRST_NAME = By.cssSelector("[data-test='first-name']");
    private static final By LAST_NAME = By.cssSelector("[data-test='last-name']");
    private static final By EMAIL = By.cssSelector("[data-test='email']");
    private static final By PHONE = By.cssSelector("[data-test='phone']");
    private static final By STREET = By.cssSelector("[data-test='street']");
    private static final By POSTAL_CODE = By.cssSelector("[data-test='postal_code']");
    private static final By CITY = By.cssSelector("[data-test='city']");
    private static final By STATE = By.cssSelector("[data-test='state']");
    private static final By COUNTRY = By.cssSelector("[data-test='country']");
    private static final By UPDATE_PROFILE_SUBMIT = By.cssSelector("[data-test='update-profile-submit']");

    private static final By CURRENT_PASSWORD = By.cssSelector("[data-test='current-password']");
    private static final By CHANGE_PASSWORD_SUBMIT = By.cssSelector("[data-test='change-password-submit']");
    private static final By SUCCESS_ALERT = By.cssSelector(".alert-success");

    public ProfilePage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Profile page")
    public ProfilePage open() {
        navigateTo(AppRoutes.ACCOUNT_PROFILE);
        return waitForProfileLoaded();
    }

    public ProfilePage waitForProfileLoaded() {
        waitForElement(FIRST_NAME);
        wait.until(d -> !d.findElement(FIRST_NAME).getAttribute("value").isBlank()
                && !d.findElement(LAST_NAME).getAttribute("value").isBlank()
                && !d.findElement(EMAIL).getAttribute("value").isBlank());
        return this;
    }

    public String getFirstName() {
        return getAttribute(FIRST_NAME, "value");
    }

    public String getLastName() {
        return getAttribute(LAST_NAME, "value");
    }

    public String getEmail() {
        return getAttribute(EMAIL, "value");
    }

    public String getPhone() {
        return getAttribute(PHONE, "value");
    }

    @Step("Update phone number to {newPhone}")
    public ProfilePage updatePhone(String newPhone) {
        type(PHONE, newPhone);
        click(UPDATE_PROFILE_SUBMIT);
        waitForElement(SUCCESS_ALERT);
        return this;
    }

    @Step("Update first name to {newFirstName}")
    public ProfilePage updateFirstName(String newFirstName) {
        type(FIRST_NAME, newFirstName);
        click(UPDATE_PROFILE_SUBMIT);
        waitForElement(SUCCESS_ALERT);
        return this;
    }

    public boolean isSuccessAlertDisplayed() {
        return isDisplayed(SUCCESS_ALERT);
    }
}
