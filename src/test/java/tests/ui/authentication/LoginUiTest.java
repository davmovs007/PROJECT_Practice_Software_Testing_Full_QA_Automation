package tests.ui.authentication;

import framework.api.clients.AuthClient;
import framework.api.models.schemas.UserRequest;
import framework.constants.AppRoutes;
import framework.pages.AccountPage;
import framework.pages.ForgotPasswordPage;
import framework.pages.LoginPage;
import framework.utils.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;
import tests.base.BaseUiTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("UI Testing")
@Feature("Authentication (Login, Logout, Forgot Password)")
public class LoginUiTest extends BaseUiTest {

    private UserRequest createFreshUserViaApi() {
        UserRequest req = TestDataGenerator.validUserRequest();
        int status = new AuthClient().register(req).getStatusCode();
        assertThat(status).isEqualTo(201);
        return req;
    }

    @Test(groups = {"ui", "smoke", "regression", "positive", "functional"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("TC-UI-007: Successful customer login redirects to Account page and displays user menu")
    public void testValidLoginAndLogout() {
        UserRequest user = createFreshUserViaApi();
        LoginPage loginPage = new LoginPage(getDriver()).open();
        AccountPage accountPage = loginPage.loginExpectSuccess(user.getEmail(), user.getPassword());

        assertThat(accountPage.getCurrentUrl()).contains(AppRoutes.ACCOUNT);
        assertThat(accountPage.header().isUserMenuVisible()).isTrue();
        assertThat(accountPage.header().getLoggedInUserName())
                .containsIgnoringCase(user.getFirstName());

        accountPage.header().signOut();
        assertThat(accountPage.header().isSignInVisible()).isTrue();
    }

    @Test(groups = {"ui", "regression", "negative", "functional"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-UI-008: Login with incorrect password displays error message and remains on login page")
    public void testLoginWrongPassword() {
        UserRequest user = createFreshUserViaApi();
        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.login(user.getEmail(), "WrongPassword@123!");

        assertThat(loginPage.isLoginErrorDisplayed()).isTrue();
        assertThat(loginPage.getLoginError()).isNotBlank();
        assertThat(loginPage.getCurrentUrl()).contains(AppRoutes.LOGIN);
    }

    @Test(groups = {"ui", "regression", "negative"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-UI-009: Login with non-existent email displays authentication error")
    public void testLoginNonExistentEmail() {
        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.login(TestDataGenerator.uniqueEmail(), TestDataGenerator.validPassword());

        assertThat(loginPage.isLoginErrorDisplayed()).isTrue();
    }

    @Test(groups = {"ui", "regression", "negative"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-UI-010: Submitting empty login form shows field validation errors")
    public void testLoginEmptyFields() {
        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.submitEmpty();

        assertThat(loginPage.isEmailErrorDisplayed()).isTrue();
        assertThat(loginPage.isPasswordErrorDisplayed()).isTrue();
    }

    @Test(groups = {"ui", "regression", "positive", "functional"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-UI-011: Forgot Password flow submits email and displays confirmation alert")
    public void testForgotPasswordFlow() {
        UserRequest user = createFreshUserViaApi();
        LoginPage loginPage = new LoginPage(getDriver()).open();
        ForgotPasswordPage forgotPage = loginPage.clickForgotPasswordLink();
        forgotPage.submitEmail(user.getEmail());

        assertThat(forgotPage.isSuccessAlertDisplayed()).isTrue();
    }
}
