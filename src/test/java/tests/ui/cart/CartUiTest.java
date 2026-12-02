package tests.ui.cart;

import framework.pages.CartCheckoutPage;
import framework.pages.HomePage;
import framework.pages.ProductDetailPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;
import tests.base.BaseUiTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("UI Testing")
@Feature("Shopping Cart Management")
public class CartUiTest extends BaseUiTest {

    @Test(groups = {"ui", "regression", "functional", "positive"})
    @Description("TC-UI-029: Add item, increase quantity in cart, and verify recalculated cart total")
    public void testAddToCartAndUpdateQuantity() {
        HomePage home = new HomePage(getDriver()).open();
        ProductDetailPage detail = home.openFirstInStockProduct();
        double unitPrice = detail.getUnitPrice();
        detail.addToCart();

        detail.header().clickCart();
        CartCheckoutPage cart = new CartCheckoutPage(getDriver());
        double initialTotal = cart.getCartTotal();
        assertThat(initialTotal).isCloseTo(unitPrice, org.assertj.core.data.Offset.offset(0.05));

        cart.setFirstItemQuantity(3);
        assertThat(cart.getFirstItemQuantity()).isEqualTo(3);
        assertThat(cart.getCartTotal()).isCloseTo(unitPrice * 3, org.assertj.core.data.Offset.offset(0.05));
    }

    @Test(groups = {"ui", "regression", "functional", "positive"})
    @Description("TC-UI-030: Remove item from cart transitions to empty cart state")
    public void testRemoveItemFromCart() {
        HomePage home = new HomePage(getDriver()).open();
        ProductDetailPage detail = home.openFirstInStockProduct();
        detail.addToCart();

        detail.header().clickCart();
        CartCheckoutPage cart = new CartCheckoutPage(getDriver());
        assertThat(cart.isCartEmpty()).isFalse();

        cart.removeFirstItem();
        assertThat(cart.isCartEmpty()).isTrue();
    }

    @Test(groups = {"ui", "regression", "negative"})
    @Description("TC-UI-031: Opening checkout with empty cart does not allow proceeding to checkout")
    public void testEmptyCartCheckoutState() {
        CartCheckoutPage cart = new CartCheckoutPage(getDriver()).open();
        assertThat(cart.isCartEmpty()).isTrue();
        assertThat(cart.isProceedToCheckoutDisplayed()).isFalse();
    }

    @Test(groups = {"ui", "regression", "functional", "bva"})
    @Description("TC-UI-032: Quantity controls respect minimum boundary (1) on Product Detail page")
    public void testProductQuantityMinimumBoundary() {
        HomePage home = new HomePage(getDriver()).open();
        ProductDetailPage detail = home.openFirstInStockProduct();
        assertThat(detail.getQuantity()).isEqualTo(1);
        detail.decreaseQuantity();
        assertThat(detail.getQuantity()).isGreaterThanOrEqualTo(1);
    }
}
