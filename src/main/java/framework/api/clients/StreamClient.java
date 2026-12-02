package framework.api.clients;

import framework.api.specifications.RequestSpecFactory;
import framework.constants.ApiEndpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * API client for SSE Sales Stream endpoint.
 */
public class StreamClient {

    @Step("API GET /sales-stream?limit={limit}&interval={interval}&seed={seed}")
    public Response getSalesStream(int limit, int intervalMs, Integer seed) {
        var spec = given()
                .spec(RequestSpecFactory.sseSpec())
                .queryParam("limit", limit)
                .queryParam("interval", intervalMs);
        if (seed != null) {
            spec.queryParam("seed", seed);
        }
        return spec.when().get(ApiEndpoints.SALES_STREAM);
    }
}
