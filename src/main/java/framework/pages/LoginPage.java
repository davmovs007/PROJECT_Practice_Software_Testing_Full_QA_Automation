package framework.pages;

import framework.constants.AppRoutes;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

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

        try {
            waitForElement(By.cssSelector("[data-test='page-title'], [data-test='nav-menu'], app-overview, h1"));
        } catch (Exception e) {
            String pageSource = driver.getPageSource();
            String snippet = pageSource.length() > 1500 ? pageSource.substring(0, 1500) : pageSource;
            throw new AssertionError(
                    "Account page did not render expected elements. URL=" + driver.getCurrentUrl()
                            + ", Title=" + driver.getTitle()
                            + ", HTML snippet:\n" + snippet,
                    e
            );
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