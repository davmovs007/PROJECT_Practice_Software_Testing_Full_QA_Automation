package framework.api.clients;

import framework.api.models.request.ContactStatusRequest;
import framework.api.models.schemas.ContactRequest;
import framework.api.models.schemas.ContactRequestAuthenticated;
import framework.api.specifications.RequestSpecFactory;
import framework.constants.ApiEndpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.io.File;

import static io.restassured.RestAssured.given;

/**
 * API client for Contact Message Swagger endpoints.
 */
public class ContactClient {

    @Step("API GET /messages")
    public Response getMessages(String token, int page) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .queryParam("page", page)
                .when()
                .get(ApiEndpoints.MESSAGES);
    }

    @Step("API GET /messages (unauthenticated)")
    public Response getMessagesUnauthenticated() {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .when()
                .get(ApiEndpoints.MESSAGES);
    }

    @Step("API POST /messages (guest)")
    public Response sendMessage(ContactRequest request) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(request)
                .when()
                .post(ApiEndpoints.MESSAGES);
    }

    @Step("API POST /messages (authenticated)")
    public Response sendMessageAuthenticated(String token, ContactRequestAuthenticated request) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .body(request)
                .when()
                .post(ApiEndpoints.MESSAGES);
    }

    @Step("API POST /messages/{messageId}/attach-file")
    public Response attachFile(String messageId, File file) {
        return given()
                .spec(RequestSpecFactory.multipartSpec())
                .pathParam("messageId", messageId)
                .multiPart("file", file)
                .when()
                .post(ApiEndpoints.MESSAGE_ATTACH_FILE);
    }

    @Step("API GET /messages/{messageId}")
    public Response getMessageById(String token, String messageId) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("messageId", messageId)
                .when()
                .get(ApiEndpoints.MESSAGE_BY_ID);
    }

    @Step("API POST /messages/{messageId}/reply")
    public Response replyToMessage(String token, String messageId, ContactRequest request) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("messageId", messageId)
                .body(request)
                .when()
                .post(ApiEndpoints.MESSAGE_REPLY);
    }

    @Step("API PUT /messages/{messageId}/status")
    public Response updateMessageStatus(String token, String messageId, ContactStatusRequest request) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("messageId", messageId)
                .body(request)
                .when()
                .put(ApiEndpoints.MESSAGE_STATUS);
    }
}
