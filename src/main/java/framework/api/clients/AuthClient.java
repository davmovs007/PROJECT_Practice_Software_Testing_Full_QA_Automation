package framework.api.clients;

import framework.api.models.request.AccountRequest;
import framework.api.models.request.ChangePasswordRequest;
import framework.api.models.request.ForgotPasswordRequest;
import framework.api.models.request.TotpVerifyRequest;
import framework.api.models.schemas.UserRequest;
import framework.api.specifications.RequestSpecFactory;
import framework.constants.ApiEndpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * API client covering User, Authentication, and TOTP Swagger endpoints.
 */
public class AuthClient {

    @Step("API POST /users/register")
    public Response register(UserRequest request) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(request)
                .when()
                .post(ApiEndpoints.USERS_REGISTER);
    }

    @Step("API POST /users/register (raw payload)")
    public Response registerRaw(Object payload) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(payload)
                .when()
                .post(ApiEndpoints.USERS_REGISTER);
    }

    @Step("API POST /users/login")
    public Response login(String email, String password) {
        return login(new AccountRequest(email, password));
    }

    @Step("API POST /users/login")
    public Response login(AccountRequest request) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(request)
                .when()
                .post(ApiEndpoints.USERS_LOGIN);
    }

    @Step("Login and extract Bearer token for {email}")
    public String loginAndGetToken(String email, String password) {
        return login(email, password)
                .then()
                .statusCode(200)
                .extract()
                .path("access_token");
    }

    @Step("API GET /users/me")
    public Response getMe(String token) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .when()
                .get(ApiEndpoints.USERS_ME);
    }

    @Step("API GET /users/me (unauthenticated)")
    public Response getMeUnauthenticated() {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .when()
                .get(ApiEndpoints.USERS_ME);
    }

    @Step("API GET /users/logout")
    public Response logout(String token) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .when()
                .get(ApiEndpoints.USERS_LOGOUT);
    }

    @Step("API GET /users/refresh")
    public Response refresh(String token) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .when()
                .get(ApiEndpoints.USERS_REFRESH);
    }

    @Step("API POST /users/forgot-password")
    public Response forgotPassword(String email) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(new ForgotPasswordRequest(email))
                .when()
                .post(ApiEndpoints.USERS_FORGOT_PASSWORD);
    }

    @Step("API POST /users/change-password")
    public Response changePassword(String token, ChangePasswordRequest request) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .body(request)
                .when()
                .post(ApiEndpoints.USERS_CHANGE_PASSWORD);
    }

    @Step("API GET /users")
    public Response getUsers(String token, int page) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .queryParam("page", page)
                .when()
                .get(ApiEndpoints.USERS);
    }

    @Step("API GET /users/{userId}")
    public Response getUserById(String token, String userId) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("userId", userId)
                .when()
                .get(ApiEndpoints.USER_BY_ID);
    }

    @Step("API PUT /users/{userId}")
    public Response updateUser(String token, String userId, UserRequest request) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("userId", userId)
                .body(request)
                .when()
                .put(ApiEndpoints.USER_BY_ID);
    }

    @Step("API PATCH /users/{userId}")
    public Response patchUser(String token, String userId, Object partialRequest) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("userId", userId)
                .body(partialRequest)
                .when()
                .patch(ApiEndpoints.USER_BY_ID);
    }

    @Step("API DELETE /users/{userId}")
    public Response deleteUser(String token, String userId) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("userId", userId)
                .when()
                .delete(ApiEndpoints.USER_BY_ID);
    }

    @Step("API GET /users/search")
    public Response searchUsers(String token, String query) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .queryParam("q", query)
                .when()
                .get(ApiEndpoints.USERS_SEARCH);
    }

    @Step("API QUERY /users/search")
    public Response querySearchUsers(String token, Map<String, ?> criteria) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .body(criteria)
                .request("QUERY", ApiEndpoints.USERS_SEARCH);
    }

    @Step("API QUERY /users/search (unauthenticated)")
    public Response querySearchUsersUnauthenticated(String query) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(Map.of("q", query))
                .request("QUERY", ApiEndpoints.USERS_SEARCH);
    }

    @Step("API POST /totp/setup")
    public Response setupTotp(String token) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .when()
                .post(ApiEndpoints.TOTP_SETUP);
    }

    @Step("API POST /totp/verify")
    public Response verifyTotp(String token, TotpVerifyRequest request) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .body(request)
                .when()
                .post(ApiEndpoints.TOTP_VERIFY);
    }
}
