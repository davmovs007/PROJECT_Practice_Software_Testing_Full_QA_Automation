package tests.ui.smoke;

import framework.constants.AppRoutes;
import framework.pages.CartCheckoutPage;
import framework.pages.CategoryPage;
import framework.pages.HomePage;
import framework.pages.LoginPage;
import framework.pages.ProductDetailPage;
import framework.pages.RegisterPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;
import tests.base.BaseUiTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("UI Testing")
@Feature("Smoke & Sanity Suite")
public class SmokeUiTest extends BaseUiTest {

    @Test(groups = {"ui", "smoke", "sanity", "regression", "positive"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("TC-UI-001: Home page loads with banner, filters, and product catalog")
    public void testHomePageAndCatalogLoad() {
        HomePage home = new HomePage(getDriver()).open();
        assertThat(home.isBannerDisplayed()).isTrue();
        assertThat(home.filters().isFiltersPanelDisplayed()).isTrue();
        assertThat(home.getProductCards()).isNotEmpty();
    }

    @Test(groups = {"ui", "smoke", "sanity", "regression", "positive"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("TC-UI-002: Opening a product card navigates to Product Detail page with price and Add to Cart")
    public void testOpenProductDetail() {
        HomePage home = new HomePage(getDriver()).open();
        ProductDetailPage detail = home.openFirstInStockProduct();
        assertThat(detail.getProductName()).isNotBlank();
        assertThat(detail.getUnitPrice()).isPositive();
        assertThat(detail.isAddToCartEnabled()).isTrue();
    }

    @Test(groups = {"ui", "smoke", "regression", "positive"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-UI-003: Search returns matching catalog items")
    public void testSearchSmoke() {
        HomePage home = new HomePage(getDriver()).open();
        home.filters().search("Pliers");
        assertThat(home.isSearchCaptionDisplayed()).isTrue();
        List<String> productNames = home.getProductNames();
        assertThat(productNames).isNotEmpty();
        assertThat(productNames).anyMatch(name -> name.toLowerCase().contains("pliers"));
    }

    @Test(groups = {"ui", "smoke", "regression", "positive"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-UI-004: Adding product updates cart badge and opens Cart page")
    public void testCartSmoke() {
        HomePage home = new HomePage(getDriver()).open();
        ProductDetailPage detail = home.openFirstInStockProduct();
        String productName = detail.getProductName();
        detail.addToCart();

        assertThat(detail.header().getCartQuantity()).isEqualTo(1);
        detail.header().clickCart();

        CartCheckoutPage cart = new CartCheckoutPage(getDriver());
        assertThat(cart.getCartProductTitles()).contains(productName);
    }

    @Test(groups = {"ui", "smoke", "regression", "positive"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-UI-005: Main header navigation reaches Categories, Contact, Login, and Register pages")
    public void testMainNavigationSmoke() {
        HomePage home = new HomePage(getDriver()).open();
        home.header().clickHandToolsCategory();
        CategoryPage category = new CategoryPage(getDriver());
        assertThat(category.getCurrentUrl()).contains("/category/hand-tools");

        home.header().clickSignIn();
        LoginPage login = new LoginPage(getDriver());
        assertThat(login.getCurrentUrl()).contains(AppRoutes.LOGIN);

        RegisterPage register = login.clickRegisterLink();
        assertThat(register.getCurrentUrl()).contains(AppRoutes.REGISTER);

        home.header().clickContact();
        assertThat(home.getCurrentUrl()).contains(AppRoutes.CONTACT);
    }

    @Test(groups = {"ui", "smoke", "regression", "positive"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-UI-006: Hand Tools category renders either returned products or the documented empty state")
    public void testHandToolsCategoryRendersAValidContentState() {
        HomePage home = new HomePage(getDriver()).open();
        home.header().clickHandToolsCategory();
        CategoryPage category = new CategoryPage(getDriver());
        var products = category.getProductCards();
        assertThat(products)
                .as("A category must show products or its explicit empty state (empty state displayed: %s)",
                        category.isEmptyStateDisplayed())
                .isNotNull();
        assertThat(!products.isEmpty() || category.isEmptyStateDisplayed())
                .as("The Hand Tools category must expose a deterministic content state")
                .isTrue();
    }
}
