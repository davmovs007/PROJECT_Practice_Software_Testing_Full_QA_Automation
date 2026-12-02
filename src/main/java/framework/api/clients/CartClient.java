package framework.api.clients;

import framework.api.models.request.AddCartItemRequest;
import framework.api.specifications.RequestSpecFactory;
import framework.constants.ApiEndpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * API client for Cart Swagger endpoints.
 */
public class CartClient {

    @Step("API POST /carts")
    public Response createCart() {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body("{}")
                .when()
                .post(ApiEndpoints.CARTS);
    }

    @Step("API POST /carts/{id}")
    public Response addItemToCart(String cartId, String productId, int quantity) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("id", cartId)
                .body(new AddCartItemRequest(productId, quantity))
                .when()
                .post(ApiEndpoints.CART_ADD_ITEM);
    }

    @Step("API GET /carts/{cartId}")
    public Response getCart(String cartId) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("cartId", cartId)
                .when()
                .get(ApiEndpoints.CART_BY_ID);
    }

    @Step("API PUT /carts/{cartId}/product/quantity")
    public Response updateItemQuantity(String cartId, String productId, int quantity) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("cartId", cartId)
                .body(new AddCartItemRequest(productId, quantity))
                .when()
                .put(ApiEndpoints.CART_UPDATE_QUANTITY);
    }

    @Step("API DELETE /carts/{cartId}/product/{productId}")
    public Response deleteProductFromCart(String cartId, String productId) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("cartId", cartId)
                .pathParam("productId", productId)
                .when()
                .delete(ApiEndpoints.CART_DELETE_PRODUCT);
    }

    @Step("API DELETE /carts/{cartId}")
    public Response deleteCart(String cartId) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("cartId", cartId)
                .when()
                .delete(ApiEndpoints.CART_BY_ID);
    }
}
