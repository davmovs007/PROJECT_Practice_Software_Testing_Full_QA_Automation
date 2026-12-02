package tests.ui.checkout;

import framework.api.clients.AuthClient;
import framework.api.models.schemas.UserRequest;
import framework.constants.PaymentMethod;
import framework.pages.CartCheckoutPage;
import framework.pages.HomePage;
import framework.pages.ProductDetailPage;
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
@Feature("Checkout & Payment")
public class CheckoutUiTest extends BaseUiTest {

    @Test(groups = {"ui", "regression", "functional", "positive"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-UI-033: Authenticated checkout completes order using Cash on Delivery")
    public void testAuthenticatedCheckoutCashOnDelivery() {
        UserRequest user = TestDataGenerator.validUserRequest();
        assertThat(new AuthClient().register(user).getStatusCode()).isEqualTo(201);

        HomePage home = new HomePage(getDriver()).open();
        ProductDetailPage detail = home.openFirstInStockProduct();
        detail.addToCart();
        detail.header().clickCart();

        CartCheckoutPage checkout = new CartCheckoutPage(getDriver());
        checkout.proceedStep1()
                .signInAtCheckout(user.getEmail(), user.getPassword())
                .proceedStep2()
                .fillBillingAddress(TestDataGenerator.validBillingAddress())
                .proceedStep3()
                .selectPaymentMethod(PaymentMethod.CASH_ON_DELIVERY)
                .confirmPaymentAndOrder();

        assertThat(checkout.isOrderConfirmationDisplayed()).isTrue();
        assertThat(checkout.getOrderConfirmationText()).contains("INV-");
    }

    @Test(groups = {"ui", "regression", "functional", "positive"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-UI-034: Guest checkout completes order using Credit Card")
    public void testGuestCheckoutCreditCard() {
        HomePage home = new HomePage(getDriver()).open();
        ProductDetailPage detail = home.openFirstInStockProduct();
        detail.addToCart();
        detail.header().clickCart();

        CartCheckoutPage checkout = new CartCheckoutPage(getDriver());
        checkout.proceedStep1()
                .continueAsGuest(TestDataGenerator.uniqueEmail(), "Guest", "Shopper")
                .fillBillingAddress(TestDataGenerator.validBillingAddress())
                .proceedStep3()
                .selectPaymentMethod(PaymentMethod.CREDIT_CARD)
                .fillCreditCard(TestDataGenerator.validCreditCardDetails())
                .confirmPaymentAndOrder();

        assertThat(checkout.isOrderConfirmationDisplayed()).isTrue();
        assertThat(checkout.getOrderConfirmationText()).contains("INV-");
    }

    @Test(groups = {"ui", "regression", "negative"})
    @Description("TC-UI-035: Invalid credentials at Checkout Step 2 displays login error")
    public void testCheckoutStep2InvalidLogin() {
        HomePage home = new HomePage(getDriver()).open();
        ProductDetailPage detail = home.openFirstInStockProduct();
        detail.addToCart();
        detail.header().clickCart();

        CartCheckoutPage checkout = new CartCheckoutPage(getDriver());
        checkout.proceedStep1();

        // Attempt sign-in with invalid password
        checkout.getCurrentUrl();
        new framework.pages.LoginPage(getDriver()).login(TestDataGenerator.uniqueEmail(), "WrongPass@123!");
        assertThat(checkout.isCheckoutLoginErrorDisplayed()).isTrue();
    }
}
