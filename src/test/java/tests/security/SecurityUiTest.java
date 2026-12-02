package tests.security;

import framework.constants.AppRoutes;
import framework.pages.HomePage;
import framework.pages.LoginPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.openqa.selenium.Alert;
import org.openqa.selenium.NoAlertPresentException;
import org.testng.annotations.Test;
import tests.base.BaseUiTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Security Testing")
@Feature("UI XSS & Route Access Guard Checks")
public class SecurityUiTest extends BaseUiTest {

    @Test(groups = {"security", "ui", "negative", "regression"})
    @Description("TC-SEC-006: XSS payload in UI search does not trigger JavaScript alert execution and protected route redirects")
    public void testXssInUiSearchDoesNotExecute() {
        HomePage home = new HomePage(getDriver()).open();
        home.filters().search("<script>alert('XSS')</script>");

        boolean alertTriggered = false;
        try {
            Alert alert = getDriver().switchTo().alert();
            alertTriggered = (alert != null);
        } catch (NoAlertPresentException expected) {
            alertTriggered = false;
        }
        assertThat(alertTriggered).isFalse();

        // Verify protected route redirects unauthenticated user
        new LoginPage(getDriver()).navigateTo(AppRoutes.ACCOUNT_INVOICES);
        assertThat(getDriver().getCurrentUrl()).contains(AppRoutes.LOGIN);
    }
}
