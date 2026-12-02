package framework.pages;

import framework.constants.AppRoutes;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for Contact Us page ({@code /contact}).
 */
public class ContactPage extends BasePage {

    private static final By FIRST_NAME = By.cssSelector("[data-test='first-name']");
    private static final By LAST_NAME = By.cssSelector("[data-test='last-name']");
    private static final By EMAIL = By.cssSelector("[data-test='email']");
    private static final By SUBJECT = By.cssSelector("[data-test='subject']");
    private static final By MESSAGE = By.cssSelector("[data-test='message']");
    private static final By ATTACHMENT = By.cssSelector("[data-test='attachment']");
    private static final By SUBMIT = By.cssSelector("[data-test='contact-submit']");
    private static final By SUCCESS_ALERT = By.cssSelector(".alert-success");
    private static final By FIRST_NAME_ERROR = By.cssSelector("[data-test='first-name-error']");
    private static final By LAST_NAME_ERROR = By.cssSelector("[data-test='last-name-error']");
    private static final By EMAIL_ERROR = By.cssSelector("[data-test='email-error']");
    private static final By SUBJECT_ERROR = By.cssSelector("[data-test='subject-error']");
    private static final By MESSAGE_ERROR = By.cssSelector("[data-test='message-error']");

    public ContactPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Contact page")
    public ContactPage open() {
        navigateTo(AppRoutes.CONTACT);
        waitForElement(SUBJECT);
        return this;
    }

    @Step("Submit contact form")
    public ContactPage submitContactForm(String firstName, String lastName, String email, String subjectValue, String message) {
        if (isDisplayed(FIRST_NAME)) {
            type(FIRST_NAME, firstName);
        }
        if (isDisplayed(LAST_NAME)) {
            type(LAST_NAME, lastName);
        }
        if (isDisplayed(EMAIL)) {
            type(EMAIL, email);
        }
        selectDropdownByValue(SUBJECT, subjectValue);
        type(MESSAGE, message);
        click(SUBMIT);
        return this;
    }

    public ContactPage submitEmpty() {
        click(SUBMIT);
        return this;
    }

    public boolean isSuccessAlertDisplayed() {
        return waitForDisplayed(SUCCESS_ALERT);
    }

    public String getSuccessAlertText() {
        return getText(SUCCESS_ALERT);
    }

    public boolean isEmailErrorDisplayed() {
        return isDisplayed(EMAIL_ERROR);
    }

    public boolean isSubjectErrorDisplayed() {
        return isDisplayed(SUBJECT_ERROR);
    }

    public boolean isMessageErrorDisplayed() {
        return isDisplayed(MESSAGE_ERROR);
    }

    public boolean isFirstNameErrorDisplayed() {
        return isDisplayed(FIRST_NAME_ERROR);
    }

    public boolean isLastNameErrorDisplayed() {
        return isDisplayed(LAST_NAME_ERROR);
    }
}
