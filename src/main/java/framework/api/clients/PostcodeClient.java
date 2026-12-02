package framework.api.clients;

import framework.api.specifications.RequestSpecFactory;
import framework.constants.ApiEndpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * API client for Postcode Lookup Swagger endpoint.
 */
public class PostcodeClient {

    @Step("API GET /postcode-lookup")
    public Response lookupPostcode(String country, String postcode, String houseNumber) {
        var spec = given()
                .spec(RequestSpecFactory.defaultSpec())
                .queryParam("country", country)
                .queryParam("postcode", postcode);
        if (houseNumber != null && !houseNumber.isBlank()) {
            spec.queryParam("house_number", houseNumber);
        }
        return spec.when().get(ApiEndpoints.POSTCODE_LOOKUP);
    }
}
