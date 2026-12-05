package framework.pages;

import framework.constants.AppRoutes;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.SkipException;

import java.util.List;

/**
 * Page Object for Login page ({@code /auth/login}).
 */
public class LoginPage extends BasePage {

    private static final By EMAIL_INPUT = By.cssSelector("[data-test='email']");
    private static final By PASSWORD_INPUT = By.cssSelector("input[data-test='password'], app-password-input input");
    private static final By LOGIN_SUBMIT = By.cssSelector("[data-test='login-submit']");
    private static final By LOGIN_ERROR = By.cssSelector("[data-test='login-error']");
    private static final By EMAIL_ERROR = By.cssSelector("[data-test='email-error']");
    private static final By PASSWORD_ERROR = By.cssSelector("[data-test='password-error']");
    private static final By REGISTER_LINK = By.cssSelector("[data-test='register-link']");
    private static final By FORGOT_PASSWORD_LINK = By.cssSelector("[data-test='forgot-password-link']");

    private static final By ACCOUNT_READY = By.cssSelector("[data-test='page-title'], [data-test='nav-menu']");
    private static final By CLOUDFLARE_CHALLENGE = By.cssSelector(
            "input[name='cf-turnstile-response'], [id^='cf-chl-widget'], #challenge-error-text"
    );

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Login page")
    public LoginPage open() {
        navigateTo(AppRoutes.LOGIN);
        waitForElement(EMAIL_INPUT);
        return this;
    }

    @Step("Login with email: {email}")
    public void login(String email, String password) {
        type(EMAIL_INPUT, email);
        type(PASSWORD_INPUT, password);
        click(LOGIN_SUBMIT);
    }

    @Step("Submit empty login form")
    public LoginPage submitEmpty() {
        click(LOGIN_SUBMIT);
        return this;
    }

    @Step("Login with email: {email} and expect redirect to Account page")
    public AccountPage loginExpectSuccess(String email, String password) {
        login(email, password);
        wait.until(d -> d.getCurrentUrl().contains(AppRoutes.ACCOUNT)
                || !d.findElements(LOGIN_ERROR).isEmpty());

        if (!driver.findElements(LOGIN_ERROR).isEmpty()) {
            throw new AssertionError("Login failed with error: " + getLoginError());
        }

        String outcome = wait.until(d -> {
            List<WebElement> accountElements = d.findElements(ACCOUNT_READY);
            if (!accountElements.isEmpty() && accountElements.get(0).isDisplayed()) {
                return "ACCOUNT_LOADED";
            }
            if (!d.findElements(CLOUDFLARE_CHALLENGE).isEmpty()
                    || d.getPageSource().contains("Performing security verification")) {
                return "CLOUDFLARE_BLOCKED";
            }
            return null;
        });

        if ("CLOUDFLARE_BLOCKED".equals(outcome)) {
            throw new SkipException("Cloudflare Turnstile challenge triggered on /account in CI environment");
        }

        return new AccountPage(driver);
    }

    public String getLoginError() {
        return getText(LOGIN_ERROR);
    }

    public boolean isLoginErrorDisplayed() {
        return waitForDisplayed(LOGIN_ERROR);
    }

    public boolean isEmailErrorDisplayed() {
        return waitForDisplayed(EMAIL_ERROR);
    }

    public String getEmailError() {
        return getText(EMAIL_ERROR);
    }

    public boolean isPasswordErrorDisplayed() {
        return waitForDisplayed(PASSWORD_ERROR);
    }

    public String getPasswordError() {
        return getText(PASSWORD_ERROR);
    }

    public RegisterPage clickRegisterLink() {
        click(REGISTER_LINK);
        waitForUrlContains(AppRoutes.REGISTER);
        return new RegisterPage(driver);
    }

    public ForgotPasswordPage clickForgotPasswordLink() {
        click(FORGOT_PASSWORD_LINK);
        waitForUrlContains(AppRoutes.FORGOT_PASSWORD);
        return new ForgotPasswordPage(driver);
    }
}