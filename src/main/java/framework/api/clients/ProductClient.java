package framework.api.clients;

import framework.api.models.schemas.ProductRequest;
import framework.api.specifications.RequestSpecFactory;
import framework.constants.ApiEndpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * API client for Product Swagger endpoints.
 */
public class ProductClient {

    @Step("API GET /products")
    public Response getProducts() {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .when()
                .get(ApiEndpoints.PRODUCTS);
    }

    @Step("API GET /products with query params")
    public Response getProducts(Map<String, ?> queryParams) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .queryParams(queryParams)
                .when()
                .get(ApiEndpoints.PRODUCTS);
    }

    @Step("API QUERY /products")
    public Response queryProducts(Map<String, ?> criteria) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(criteria)
                .request("QUERY", ApiEndpoints.PRODUCTS);
    }

    @Step("API GET /products/{productId}")
    public Response getProductById(String productId) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("productId", productId)
                .when()
                .get(ApiEndpoints.PRODUCT_BY_ID);
    }

    @Step("API POST /products")
    public Response createProduct(ProductRequest request) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(request)
                .when()
                .post(ApiEndpoints.PRODUCTS);
    }

    @Step("API PUT /products/{productId}")
    public Response updateProduct(String productId, ProductRequest request) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("productId", productId)
                .body(request)
                .when()
                .put(ApiEndpoints.PRODUCT_BY_ID);
    }

    @Step("API PATCH /products/{productId}")
    public Response patchProduct(String productId, Object partialPayload) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("productId", productId)
                .body(partialPayload)
                .when()
                .patch(ApiEndpoints.PRODUCT_BY_ID);
    }

    @Step("API DELETE /products/{productId}")
    public Response deleteProduct(String token, String productId) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("productId", productId)
                .when()
                .delete(ApiEndpoints.PRODUCT_BY_ID);
    }

    @Step("API GET /products/{productId}/related")
    public Response getRelatedProducts(String productId) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("productId", productId)
                .when()
                .get(ApiEndpoints.PRODUCT_RELATED);
    }

    @Step("API GET /products/search?q={query}")
    public Response searchProducts(String query) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .queryParam("q", query)
                .when()
                .get(ApiEndpoints.PRODUCTS_SEARCH);
    }

    @Step("API GET /products/search?q={query}&page={page}")
    public Response searchProducts(String query, int page) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .queryParam("q", query)
                .queryParam("page", page)
                .when()
                .get(ApiEndpoints.PRODUCTS_SEARCH);
    }

    @Step("API QUERY /products/search")
    public Response querySearchProducts(Map<String, ?> criteria) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(criteria)
                .request("QUERY", ApiEndpoints.PRODUCTS_SEARCH);
    }
}
