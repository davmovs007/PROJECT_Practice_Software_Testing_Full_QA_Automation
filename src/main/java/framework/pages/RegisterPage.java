package framework.pages;

import framework.api.models.schemas.UserRequest;
import framework.constants.AppRoutes;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for Customer Registration page ({@code /auth/register}).
 */
public class RegisterPage extends BasePage {

    private static final By FIRST_NAME = By.cssSelector("[data-test='first-name']");
    private static final By LAST_NAME = By.cssSelector("[data-test='last-name']");
    private static final By DOB = By.cssSelector("[data-test='dob']");
    private static final By STREET = By.cssSelector("[data-test='street']");
    private static final By HOUSE_NUMBER = By.cssSelector("[data-test='house_number']");
    private static final By POSTAL_CODE = By.cssSelector("[data-test='postal_code']");
    private static final By CITY = By.cssSelector("[data-test='city']");
    private static final By STATE = By.cssSelector("[data-test='state']");
    private static final By COUNTRY = By.cssSelector("[data-test='country']");
    private static final By PHONE = By.cssSelector("[data-test='phone']");
    private static final By EMAIL = By.cssSelector("[data-test='email']");
    private static final By PASSWORD = By.cssSelector("app-password-input input, input[data-test='password']");
    private static final By SUBMIT = By.cssSelector("[data-test='register-submit']");
    private static final By REGISTER_ERROR = By.cssSelector("[data-test='register-error']");

    private static final By FIRST_NAME_ERROR = By.cssSelector("[data-test='first-name-error']");
    private static final By LAST_NAME_ERROR = By.cssSelector("[data-test='last-name-error']");
    private static final By DOB_ERROR = By.cssSelector("[data-test='dob-error']");
    private static final By PHONE_ERROR = By.cssSelector("[data-test='phone-error']");
    private static final By EMAIL_ERROR = By.cssSelector("[data-test='email-error']");
    private static final By PASSWORD_ERROR = By.cssSelector("[data-test='password-error']");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Registration page")
    public RegisterPage open() {
        navigateTo(AppRoutes.REGISTER);
        waitForElement(FIRST_NAME);
        return this;
    }

    @Step("Fill registration form for email: {user.email}")
    public RegisterPage fillForm(UserRequest user) {
        typeAndBlur(FIRST_NAME, user.getFirstName());
        typeAndBlur(LAST_NAME, user.getLastName());
        typeAndBlur(DOB, user.getDob());
        if (user.getAddress() != null) {
            typeAndBlur(STREET, user.getAddress().getStreet());
            if (isDisplayed(HOUSE_NUMBER) && user.getAddress().getHouseNumber() != null) {
                typeAndBlur(HOUSE_NUMBER, user.getAddress().getHouseNumber());
            }
            typeAndBlur(POSTAL_CODE, user.getAddress().getPostalCode());
            typeAndBlur(CITY, user.getAddress().getCity());
            typeAndBlur(STATE, user.getAddress().getState());
            selectDropdownByValue(COUNTRY, user.getAddress().getCountry());
        }
        typeAndBlur(PHONE, user.getPhone());
        typeAndBlur(EMAIL, user.getEmail());
        typeAndBlur(PASSWORD, user.getPassword());
        return this;
    }

    @Step("Submit registration form")
    public void submit() {
        click(SUBMIT);
    }

    public LoginPage registerExpectSuccess(UserRequest user) {
        fillForm(user);
        submit();
        waitForUrlContains(AppRoutes.LOGIN);
        return new LoginPage(driver);
    }

    public boolean isRegisterErrorDisplayed() {
        return waitForDisplayed(REGISTER_ERROR);
    }

    public String getRegisterError() {
        return getText(REGISTER_ERROR);
    }

    public boolean isFirstNameErrorDisplayed() {
        return waitForDisplayed(FIRST_NAME_ERROR);
    }

    public boolean isLastNameErrorDisplayed() {
        return waitForDisplayed(LAST_NAME_ERROR);
    }

    public boolean isDobErrorDisplayed() {
        return waitForDisplayed(DOB_ERROR);
    }

    public boolean isPhoneErrorDisplayed() {
        return waitForDisplayed(PHONE_ERROR);
    }

    public boolean isEmailErrorDisplayed() {
        return waitForDisplayed(EMAIL_ERROR);
    }

    public boolean isPasswordErrorDisplayed() {
        return waitForDisplayed(PASSWORD_ERROR);
    }
}
