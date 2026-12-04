package tests.ui.negative;

import framework.constants.AppRoutes;
import framework.pages.AccountPage;
import framework.pages.LoginPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import tests.base.BaseUiTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("UI Testing")
@Feature("Negative & Access Control UI Scenarios")
public class NegativeUiTest extends BaseUiTest {

    @DataProvider(name = "protectedRoutes")
    public Object[][] protectedRoutes() {
        return new Object[][]{
                {AppRoutes.ACCOUNT},
                {AppRoutes.ACCOUNT_PROFILE},
                {AppRoutes.ACCOUNT_FAVORITES},
                {AppRoutes.ACCOUNT_INVOICES},
                {AppRoutes.ACCOUNT_MESSAGES}
        };
    }

    @Test(dataProvider = "protectedRoutes", groups = {"ui", "negative", "security", "regression"})
    @Description("TC-UI-040: Unauthenticated account routes do not render protected page content")
    public void testProtectedRoutesRequireLogin(String route) {
        LoginPage page = new LoginPage(getDriver());
        page.navigateTo(route);
        page.waitForPageLoad();
        AccountPage accountPage = new AccountPage(getDriver());
        assertThat(accountPage.isPageContentDisplayed()).isFalse();
    }
}
