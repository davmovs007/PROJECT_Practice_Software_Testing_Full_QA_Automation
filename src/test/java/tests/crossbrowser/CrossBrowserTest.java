package tests.crossbrowser;

import framework.driver.DriverFactory;
import framework.pages.HomePage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.openqa.selenium.WebDriver;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import tests.base.BaseTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Cross-Browser Testing")
@Feature("Chrome, Firefox, and Edge Compatibility")
public class CrossBrowserTest extends BaseTest {

    @DataProvider(name = "targetBrowsers")
    public Object[][] targetBrowsers() {
        return new Object[][]{
                {"chrome"},
                {"firefox"},
                {"edge"}
        };
    }

    @Test(dataProvider = "targetBrowsers", groups = {"crossbrowser", "ui", "regression"})
    @Description("TC-CB-001: Verify Home page and catalog load across Chrome, Firefox, and Edge")
    public void testCatalogLoadsAcrossBrowsers(String browser) {
        WebDriver driver = null;
        try {
            driver = DriverFactory.createDriver(browser);
        } catch (Exception e) {
            throw new SkipException("Browser '" + browser + "' is not installed/available in this environment: " + e.getMessage());
        }

        try {
            HomePage home = new HomePage(driver).open();
            assertThat(home.isBannerDisplayed()).isTrue();
            assertThat(home.getProductCards()).isNotEmpty();
        } finally {
            driver.quit();
        }
    }
}
