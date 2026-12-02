package tests.responsive;

import framework.assertions.UiAssertions;
import framework.constants.ViewportSize;
import framework.pages.HomePage;
import framework.pages.LoginPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.openqa.selenium.Dimension;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import tests.base.BaseUiTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Responsive Testing")
@Feature("Desktop, Laptop, Tablet & Mobile Viewports")
public class ResponsiveUiTest extends BaseUiTest {

    @DataProvider(name = "viewports")
    public Object[][] viewports() {
        return new Object[][]{
                {ViewportSize.DESKTOP},
                {ViewportSize.LAPTOP},
                {ViewportSize.TABLET},
                {ViewportSize.MOBILE}
        };
    }

    @Test(dataProvider = "viewports", groups = {"responsive", "ui", "regression"})
    @Description("TC-RESP-001: Verify catalog layout, no horizontal scroll, and navigation across all viewports")
    public void testHomeLayoutAcrossViewports(ViewportSize viewport) {
        getDriver().manage().window().setSize(new Dimension(viewport.getWidth(), viewport.getHeight()));

        HomePage home = new HomePage(getDriver()).open();
        assertThat(home.getProductCards()).isNotEmpty();
        UiAssertions.assertNoHorizontalOverflow(getDriver());

        if (viewport == ViewportSize.MOBILE || viewport == ViewportSize.TABLET) {
            assertThat(home.header().isNavTogglerVisible()).isTrue();
        }
    }

    @Test(dataProvider = "viewports", groups = {"responsive", "ui", "regression"})
    @Description("TC-RESP-002: Verify Login form renders without horizontal overflow across viewports")
    public void testLoginFormAcrossViewports(ViewportSize viewport) {
        getDriver().manage().window().setSize(new Dimension(viewport.getWidth(), viewport.getHeight()));

        LoginPage loginPage = new LoginPage(getDriver()).open();
        UiAssertions.assertNoHorizontalOverflow(getDriver());
        assertThat(loginPage.getCurrentUrl()).contains("/auth/login");
    }
}
