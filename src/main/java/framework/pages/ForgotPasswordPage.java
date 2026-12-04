package framework.pages;

import framework.constants.AppRoutes;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for Forgot Password page ({@code /auth/forgot-password}).
 */
public class ForgotPasswordPage extends BasePage {

    private static final By EMAIL_INPUT = By.cssSelector("[data-test='email']");
    private static final By SUBMIT_BTN = By.cssSelector("[data-test='forgot-password-submit']");
    private static final By EMAIL_ERROR = By.cssSelector("[data-test='email-error']");
    private static final By SUCCESS_ALERT = By.cssSelector(".alert-success");
    private static final By DANGER_ALERT = By.cssSelector(".alert-danger");

    public ForgotPasswordPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Forgot Password page")
    public ForgotPasswordPage open() {
        navigateTo(AppRoutes.FORGOT_PASSWORD);
        waitForElement(EMAIL_INPUT);
        return this;
    }

    @Step("Request password reset for {email}")
    public ForgotPasswordPage submitEmail(String email) {
        type(EMAIL_INPUT, email);
        click(SUBMIT_BTN);
        return this;
    }

    public boolean isSuccessAlertDisplayed() {
        return waitForDisplayed(SUCCESS_ALERT);
    }

    public boolean isEmailErrorDisplayed() {
        return isDisplayed(EMAIL_ERROR);
    }

    public boolean isDangerAlertDisplayed() {
        return isDisplayed(DANGER_ALERT);
    }
}
