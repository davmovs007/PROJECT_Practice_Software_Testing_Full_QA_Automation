package framework.api.clients;

import framework.api.models.schemas.FavoriteRequest;
import framework.api.specifications.RequestSpecFactory;
import framework.constants.ApiEndpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * API client for Favorite Swagger endpoints.
 */
public class FavoriteClient {

    @Step("API GET /favorites")
    public Response getFavorites(String token) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .when()
                .get(ApiEndpoints.FAVORITES);
    }

    @Step("API GET /favorites (unauthenticated)")
    public Response getFavoritesUnauthenticated() {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .when()
                .get(ApiEndpoints.FAVORITES);
    }

    @Step("API POST /favorites")
    public Response addFavorite(String token, String productId) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .body(new FavoriteRequest(productId))
                .when()
                .post(ApiEndpoints.FAVORITES);
    }

    @Step("API GET /favorites/{favoriteId}")
    public Response getFavoriteById(String token, String favoriteId) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("favoriteId", favoriteId)
                .when()
                .get(ApiEndpoints.FAVORITE_BY_ID);
    }

    @Step("API DELETE /favorites/{favoriteId}")
    public Response deleteFavorite(String token, String favoriteId) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("favoriteId", favoriteId)
                .when()
                .delete(ApiEndpoints.FAVORITE_BY_ID);
    }
}
