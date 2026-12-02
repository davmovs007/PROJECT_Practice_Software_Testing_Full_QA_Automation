package tests.api.cart;

import framework.api.models.response.CartCreatedResponse;
import framework.api.models.response.CartDetailResponse;
import framework.api.models.response.CartItemAddedResponse;
import framework.assertions.ApiAssertions;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import tests.base.BaseApiTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("API Testing")
@Feature("Shopping Cart API")
public class CartApiTest extends BaseApiTest {

    @Test(groups = {"api", "smoke", "regression", "positive", "functional"})
    @Description("TC-API-046: Full Cart API CRUD lifecycle (create, add item, get, update qty, delete item, delete cart)")
    public void testCartLifecycle() {
        String productId = getFirstInStockProductId();

        // 1. Create cart
        Response createResp = cartClient.createCart();
        ApiAssertions.assertStatusCode(createResp, 201);
        String cartId = createResp.as(CartCreatedResponse.class).getId();
        assertThat(cartId).isNotBlank();

        // 2. Add item
        Response addResp = cartClient.addItemToCart(cartId, productId, 2);
        ApiAssertions.assertStatusCode(addResp, 200);
        assertThat(addResp.as(CartItemAddedResponse.class).getResult()).isNotBlank();

        // 3. Get cart
        Response getResp = cartClient.getCart(cartId);
        ApiAssertions.assertStatusCode(getResp, 200);
        CartDetailResponse cart = getResp.as(CartDetailResponse.class);
        assertThat(cart.getCartItems()).hasSize(1);
        assertThat(cart.getCartItems().get(0).getQuantity()).isEqualTo(2);

        // 4. Update quantity
        Response updateResp = cartClient.updateItemQuantity(cartId, productId, 4);
        ApiAssertions.assertStatusCode(updateResp, 200);
        CartDetailResponse updated = cartClient.getCart(cartId).as(CartDetailResponse.class);
        assertThat(updated.getCartItems().get(0).getQuantity()).isEqualTo(4);

        // 5. Delete product from cart
        Response delProdResp = cartClient.deleteProductFromCart(cartId, productId);
        ApiAssertions.assertStatusCode(delProdResp, 204);
        CartDetailResponse afterDel = cartClient.getCart(cartId).as(CartDetailResponse.class);
        assertThat(afterDel.getCartItems()).isEmpty();

        // 6. Delete cart
        Response delCartResp = cartClient.deleteCart(cartId);
        ApiAssertions.assertStatusCode(delCartResp, 204);
    }

    @Test(groups = {"api", "regression", "negative"})
    @Description("TC-API-047: Retrieve non-existent cart returns 404")
    public void testGetNonExistentCart() {
        Response resp = cartClient.getCart("non-existent-cart-id");
        ApiAssertions.assertStatusCode(resp, 404);
    }

    @Test(groups = {"api", "regression", "negative"})
    @Description("TC-API-048: Adding negative or zero quantity to cart is rejected")
    public void testAddInvalidQuantityToCart() {
        String productId = getFirstInStockProductId();
        String cartId = cartClient.createCart().as(CartCreatedResponse.class).getId();

        Response resp = cartClient.addItemToCart(cartId, productId, -1);
        assertThat(resp.getStatusCode()).isIn(400, 422);

        cartClient.deleteCart(cartId);
    }
}
