package framework.api.clients;

import framework.api.models.schemas.BrandRequest;
import framework.api.specifications.RequestSpecFactory;
import framework.constants.ApiEndpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * API client for Brand Swagger endpoints.
 */
public class BrandClient {

    @Step("API GET /brands")
    public Response getBrands() {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .when()
                .get(ApiEndpoints.BRANDS);
    }

    @Step("API POST /brands")
    public Response createBrand(BrandRequest request) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(request)
                .when()
                .post(ApiEndpoints.BRANDS);
    }

    @Step("API GET /brands/{brandId}")
    public Response getBrandById(String brandId) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("brandId", brandId)
                .when()
                .get(ApiEndpoints.BRAND_BY_ID);
    }

    @Step("API PUT /brands/{brandId}")
    public Response updateBrand(String brandId, BrandRequest request) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("brandId", brandId)
                .body(request)
                .when()
                .put(ApiEndpoints.BRAND_BY_ID);
    }

    @Step("API PATCH /brands/{brandId}")
    public Response patchBrand(String brandId, Object partialPayload) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("brandId", brandId)
                .body(partialPayload)
                .when()
                .patch(ApiEndpoints.BRAND_BY_ID);
    }

    @Step("API DELETE /brands/{brandId}")
    public Response deleteBrand(String token, String brandId) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("brandId", brandId)
                .when()
                .delete(ApiEndpoints.BRAND_BY_ID);
    }

    @Step("API GET /brands/search?q={query}")
    public Response searchBrands(String query) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .queryParam("q", query)
                .when()
                .get(ApiEndpoints.BRANDS_SEARCH);
    }

    @Step("API QUERY /brands/search")
    public Response querySearchBrands(String query) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(Map.of("q", query))
                .request("QUERY", ApiEndpoints.BRANDS_SEARCH);
    }
}
