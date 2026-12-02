package framework.api.clients;

import framework.api.models.schemas.ProductSpecRequest;
import framework.api.specifications.RequestSpecFactory;
import framework.constants.ApiEndpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * API client for Product Spec Swagger endpoints.
 */
public class ProductSpecClient {

    @Step("API GET /products/{productId}/specs")
    public Response getSpecsForProduct(String productId) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("productId", productId)
                .when()
                .get(ApiEndpoints.PRODUCT_SPECS);
    }

    @Step("API POST /products/{productId}/specs")
    public Response addSpec(String token, String productId, ProductSpecRequest request) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("productId", productId)
                .body(request)
                .when()
                .post(ApiEndpoints.PRODUCT_SPECS);
    }

    @Step("API GET /products/{productId}/specs/{specId}")
    public Response getSpecById(String productId, String specId) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("productId", productId)
                .pathParam("specId", specId)
                .when()
                .get(ApiEndpoints.PRODUCT_SPEC_BY_ID);
    }

    @Step("API PUT /products/{productId}/specs/{specId}")
    public Response updateSpec(String token, String productId, String specId, ProductSpecRequest request) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("productId", productId)
                .pathParam("specId", specId)
                .body(request)
                .when()
                .put(ApiEndpoints.PRODUCT_SPEC_BY_ID);
    }

    @Step("API DELETE /products/{productId}/specs/{specId}")
    public Response deleteSpec(String token, String productId, String specId) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("productId", productId)
                .pathParam("specId", specId)
                .when()
                .delete(ApiEndpoints.PRODUCT_SPEC_BY_ID);
    }

    @Step("API GET /product-specs/names")
    public Response getDistinctSpecNames() {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .when()
                .get(ApiEndpoints.PRODUCT_SPEC_NAMES);
    }
}
