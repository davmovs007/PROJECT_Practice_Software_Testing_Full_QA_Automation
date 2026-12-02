package tests.e2e;

import framework.api.models.schemas.UserRequest;
import framework.constants.AppRoutes;
import framework.constants.PaymentMethod;
import framework.constants.SortOption;
import framework.pages.AccountPage;
import framework.pages.CartCheckoutPage;
import framework.pages.HomePage;
import framework.pages.InvoicesPage;
import framework.pages.LoginPage;
import framework.pages.ProductDetailPage;
import framework.pages.ProfilePage;
import framework.pages.RegisterPage;
import framework.utils.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;
import tests.base.BaseUiTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("End-to-End Testing")
@Feature("Full Customer Journeys")
public class EndToEndTests extends BaseUiTest {

    @Test(groups = {"e2e", "regression", "positive"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("TC-E2E-001: Search -> Open product -> Add to Cart -> Update Qty -> Checkout -> Verify Invoice")
    public void testEndToEndPurchaseJourney() {
        // Pre-register isolated user via UI
        UserRequest user = TestDataGenerator.validUserRequest();
        new RegisterPage(getDriver()).open().registerExpectSuccess(user);

        // 1-4. Search and add product to cart
        HomePage home = new HomePage(getDriver()).open();
        home.filters().search("Pliers");
        ProductDetailPage detail = home.openFirstInStockProduct();
        String productName = detail.getProductName();
        double unitPrice = detail.getUnitPrice();
        detail.addToCart();

        // 5-7. Verify cart, update qty to 2, verify total
        detail.header().clickCart();
        CartCheckoutPage cart = new CartCheckoutPage(getDriver());
        assertThat(cart.getCartProductTitles()).contains(productName);
        cart.setFirstItemQuantity(2);
        assertThat(cart.getCartTotal()).isCloseTo(unitPrice * 2, org.assertj.core.data.Offset.offset(0.05));

        // 8-10. Proceed through checkout and complete order
        cart.proceedStep1()
                .signInAtCheckout(user.getEmail(), user.getPassword())
                .proceedStep2()
                .fillBillingAddress(TestDataGenerator.validBillingAddress())
                .proceedStep3()
                .selectPaymentMethod(PaymentMethod.CASH_ON_DELIVERY)
                .confirmPaymentAndOrder();

        String confirmation = cart.getOrderConfirmationText();
        assertThat(confirmation).contains("INV-");

        // 11. Verify invoice exists in Account -> Invoices
        InvoicesPage invoices = new InvoicesPage(getDriver()).open();
        assertThat(invoices.getInvoiceCount()).isPositive();
    }

    @Test(groups = {"e2e", "regression", "positive"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-E2E-002: Register -> Login -> Verify Profile -> Logout -> Verify Session Cleared")
    public void testEndToEndRegistrationAndAccountJourney() {
        UserRequest user = TestDataGenerator.validUserRequest();

        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        LoginPage loginPage = registerPage.registerExpectSuccess(user);
        assertThat(loginPage.getCurrentUrl()).contains(AppRoutes.LOGIN);

        AccountPage accountPage = loginPage.loginExpectSuccess(user.getEmail(), user.getPassword());
        ProfilePage profilePage = accountPage.openProfile();
        assertThat(profilePage.getFirstName()).isEqualTo(user.getFirstName());
        assertThat(profilePage.getLastName()).isEqualTo(user.getLastName());
        assertThat(profilePage.getEmail()).isEqualTo(user.getEmail());

        accountPage.header().signOut();
        assertThat(accountPage.header().isSignInVisible()).isTrue();
    }

    @Test(groups = {"e2e", "regression", "positive"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-E2E-003: Search -> Brand Filter -> Price Sort -> Open Product -> Verify Details & Specs")
    public void testEndToEndBrowseFilterSortAndInspect() {
        HomePage home = new HomePage(getDriver()).open();
        home.filters().selectBrandByLabel("ForgeFlex Tools");
        home.filters().sortBy(SortOption.PRICE_ASC);

        List<Double> prices = home.getProductPrices();
        assertThat(prices).isNotEmpty().isSorted();

        ProductDetailPage detail = home.openProductByIndex(0);
        assertThat(detail.getProductName()).isNotBlank();
        assertThat(detail.getDescription()).isNotBlank();
        assertThat(detail.getUnitPrice()).isPositive();
    }
}
