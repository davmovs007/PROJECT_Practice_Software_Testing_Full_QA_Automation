package framework.api.clients;

import framework.api.specifications.RequestSpecFactory;
import framework.constants.ApiEndpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * API client for Image Swagger endpoint.
 */
public class ImageClient {

    @Step("API GET /images")
    public Response getImages() {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .when()
                .get(ApiEndpoints.IMAGES);
    }
}
