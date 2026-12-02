package framework.api.clients;

import framework.api.models.schemas.PaymentRequest;
import framework.api.specifications.RequestSpecFactory;
import framework.constants.ApiEndpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * API client for Payment Swagger endpoint.
 */
public class PaymentClient {

    @Step("API POST /payment/check")
    public Response checkPayment(PaymentRequest request) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(request)
                .when()
                .post(ApiEndpoints.PAYMENT_CHECK);
    }
}
