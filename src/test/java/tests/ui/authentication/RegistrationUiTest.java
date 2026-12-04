package tests.ui.authentication;

import framework.api.clients.AuthClient;
import framework.api.models.schemas.UserRequest;
import framework.constants.AppRoutes;
import framework.pages.LoginPage;
import framework.pages.RegisterPage;
import framework.utils.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import tests.base.BaseUiTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("UI Testing")
@Feature("Customer Registration")
public class RegistrationUiTest extends BaseUiTest {

    @Test(groups = {"ui", "smoke", "regression", "positive", "functional"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("TC-UI-012: Successful user registration redirects to Login page")
    public void testValidRegistration() {
        UserRequest user = TestDataGenerator.validUserRequest();
        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        LoginPage loginPage = registerPage.registerExpectSuccess(user);

        assertThat(loginPage.getCurrentUrl()).contains(AppRoutes.LOGIN);
    }

    @Test(groups = {"ui", "regression", "negative", "functional"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-UI-013: Registration with already registered email displays duplicate error")
    public void testDuplicateEmailRegistration() {
        UserRequest existing = TestDataGenerator.validUserRequest();
        assertThat(new AuthClient().register(existing).getStatusCode()).isEqualTo(201);

        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.fillForm(existing).submit();

        assertThat(registerPage.isRegisterErrorDisplayed()).isTrue();
        assertThat(registerPage.getRegisterError()).isNotBlank();
    }

    @Test(groups = {"ui", "regression", "negative"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-UI-014: Submitting empty registration form triggers required field errors")
    public void testEmptyRegistrationValidation() {
        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.submit();

        assertThat(registerPage.isFirstNameErrorDisplayed()).isTrue();
        assertThat(registerPage.isLastNameErrorDisplayed()).isTrue();
        assertThat(registerPage.isEmailErrorDisplayed()).isTrue();
        assertThat(registerPage.isPasswordErrorDisplayed()).isTrue();
    }

    @DataProvider(name = "invalidEmails")
    public Object[][] invalidEmails() {
        return new Object[][]{
                {"plainaddress"},
                {"@missinguser.com"},
                {"user@domain..com"},
                {"user@"},
                {"user name@example.com"}
        };
    }

    @Test(dataProvider = "invalidEmails", groups = {"ui", "negative", "regression", "ep"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-UI-015: Equivalence Partitioning for invalid email formats during registration")
    public void testInvalidEmailFormats(String badEmail) {
        UserRequest user = TestDataGenerator.validUserRequest();
        user.setEmail(badEmail);

        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.fillForm(user).submit();

        assertThat(registerPage.isEmailErrorDisplayed() || registerPage.isRegisterErrorDisplayed()).isTrue();
        assertThat(registerPage.getCurrentUrl()).contains(AppRoutes.REGISTER);
    }

    @DataProvider(name = "invalidPasswordsBva")
    public Object[][] invalidPasswordsBva() {
        return new Object[][]{
                {"Short7!", "7 chars (below min boundary 8)"},
                {"lowercase1!", "Missing uppercase"},
                {"NoNumber@Pass", "Missing digit"},
                {"NoSymbol1234", "Missing special character"}
        };
    }

    @Test(dataProvider = "invalidPasswordsBva", groups = {"ui", "negative", "regression", "bva", "ep"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-UI-016: Boundary Value & Equivalence Partitioning for invalid password policies")
    public void testInvalidPasswordPolicies(String badPassword, String reason) {
        UserRequest user = TestDataGenerator.validUserRequest();
        user.setPassword(badPassword);

        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.fillForm(user).submit();

        assertThat(registerPage.isPasswordErrorDisplayed())
                .as("Password error should display for: %s", reason)
                .isTrue();
    }
}
