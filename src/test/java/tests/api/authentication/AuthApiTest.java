package tests.api.authentication;

import framework.api.models.request.AccountRequest;
import framework.api.models.request.ChangePasswordRequest;
import framework.api.models.response.LogoutResponse;
import framework.api.models.response.TokenResponse;
import framework.api.models.schemas.UserRequest;
import framework.api.models.schemas.UserResponse;
import framework.assertions.ApiAssertions;
import framework.utils.KnownIssueReporter;
import framework.utils.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import tests.base.BaseApiTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("API Testing")
@Feature("Authentication & User Session")
public class AuthApiTest extends BaseApiTest {

    @Test(groups = {"api", "smoke", "regression", "positive", "functional"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("TC-API-001: Register a new user with valid data and verify 201 + UserResponse schema")
    public void testRegisterValidUser() {
        UserRequest req = TestDataGenerator.validUserRequest();
        Response resp = authClient.register(req);

        ApiAssertions.assertStatusCode(resp, 201);
        ApiAssertions.assertJsonContentType(resp);
        ApiAssertions.assertResponseTimeWithinSla(resp);
        ApiAssertions.assertMatchesSchema(resp, "schemas/user-schema.json");

        UserResponse created = resp.as(UserResponse.class);
        assertThat(created.getId()).isNotBlank();
        assertThat(created.getEmail()).isEqualTo(req.getEmail());
        assertThat(created.getFirstName()).isEqualTo(req.getFirstName());
        assertThat(created.getLastName()).isEqualTo(req.getLastName());
    }

    @Test(groups = {"api", "regression", "negative"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-API-002: Register with duplicate email returns conflict/validation error")
    public void testRegisterDuplicateEmail() {
        UserRequest req = TestDataGenerator.validUserRequest();
        ApiAssertions.assertStatusCode(authClient.register(req), 201);

        Response duplicate = authClient.register(req);
        assertThat(duplicate.getStatusCode()).isIn(409, 422);
    }

    @DataProvider(name = "invalidRegistrationPayloads")
    public Object[][] invalidRegistrationPayloads() {
        UserRequest shortPass = TestDataGenerator.validUserRequest();
        shortPass.setPassword(TestDataGenerator.invalidShortPassword());

        UserRequest missingFirstName = TestDataGenerator.validUserRequest();
        missingFirstName.setFirstName("");

        UserRequest underageDob = TestDataGenerator.validUserRequest();
        underageDob.setDob("2018-01-01");

        return new Object[][]{
                {"Too short password", shortPass},
                {"Empty first name", missingFirstName},
                {"Underage DOB (< 18 years)", underageDob}
        };
    }

    @Test(dataProvider = "invalidRegistrationPayloads", groups = {"api", "negative", "regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-API-003: Register with invalid/boundary payloads returns 422")
    public void testRegisterInvalidPayload(String scenario, UserRequest payload) {
        Response resp = authClient.register(payload);
        assertThat(resp.getStatusCode())
                .as("Expected validation rejection for scenario: %s", scenario)
                .isIn(400, 422);
    }

    @Test(groups = {"api", "negative", "regression", "known-issue"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-API-003E / BUG-API-002: Registration accepts a malformed email and creates a user")
    public void testRegisterAcceptsMalformedEmailKnownIssue() {
        UserRequest request = TestDataGenerator.validUserRequest();
        request.setEmail("not-an-email-" + java.util.UUID.randomUUID().toString().substring(0, 8));

        Response response = authClient.register(request);
        KnownIssueReporter.attach("BUG-API-002", "Registration accepts malformed email",
                "/users/register", request, response);

        assertThat(response.getStatusCode()).isEqualTo(201);
        UserResponse created = response.as(UserResponse.class);
        assertThat(created.getId()).isNotBlank();
        assertThat(created.getEmail()).isEqualTo(request.getEmail());
    }

    @Test(groups = {"api", "smoke", "regression", "positive", "functional"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("TC-API-004: Login with valid credentials returns JWT TokenResponse")
    public void testLoginSuccess() {
        UserRequest req = TestDataGenerator.validUserRequest();
        ApiAssertions.assertStatusCode(authClient.register(req), 201);

        Response resp = authClient.login(req.getEmail(), req.getPassword());
        ApiAssertions.assertStatusCode(resp, 200);
        ApiAssertions.assertJsonContentType(resp);
        ApiAssertions.assertMatchesSchema(resp, "schemas/token-schema.json");

        TokenResponse token = resp.as(TokenResponse.class);
        assertThat(token.getAccessToken()).isNotBlank();
        assertThat(token.getTokenType()).isEqualToIgnoringCase("bearer");
        assertThat(token.getExpiresIn()).isPositive();
    }

    @Test(groups = {"api", "regression", "negative"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-API-005: Login with wrong password returns 401")
    public void testLoginWrongPassword() {
        RegisteredUserContext ctx = registerAndLoginFreshUser();
        Response resp = authClient.login(ctx.request().getEmail(), "WrongPass@999!");
        ApiAssertions.assertStatusCode(resp, 401);
    }

    @Test(groups = {"api", "regression", "negative"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-API-006: Login with non-existent email returns 401")
    public void testLoginNonExistentEmail() {
        Response resp = authClient.login(TestDataGenerator.uniqueEmail(), TestDataGenerator.validPassword());
        ApiAssertions.assertStatusCode(resp, 401);
    }

    @Test(groups = {"api", "regression", "negative"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-API-007: Login with empty credentials returns 400/401/422")
    public void testLoginEmptyCredentials() {
        Response resp = authClient.login(new AccountRequest("", ""));
        assertThat(resp.getStatusCode()).isIn(400, 401, 422);
    }

    @Test(groups = {"api", "smoke", "regression", "positive", "functional"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-API-008: Retrieve current user profile via GET /users/me")
    public void testGetMeAuthenticated() {
        RegisteredUserContext ctx = registerAndLoginFreshUser();
        Response resp = authClient.getMe(ctx.token());

        ApiAssertions.assertStatusCode(resp, 200);
        ApiAssertions.assertMatchesSchema(resp, "schemas/user-schema.json");

        UserResponse me = resp.as(UserResponse.class);
        assertThat(me.getId()).isEqualTo(ctx.user().getId());
        assertThat(me.getEmail()).isEqualTo(ctx.request().getEmail());
    }

    @Test(groups = {"api", "regression", "negative", "security"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-API-009: GET /users/me without token returns 401 Unauthorized")
    public void testGetMeUnauthenticated() {
        Response resp = authClient.getMeUnauthenticated();
        ApiAssertions.assertStatusCode(resp, 401);
    }

    @Test(groups = {"api", "regression", "positive", "functional"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-API-010: Refresh JWT token via GET /users/refresh")
    public void testRefreshToken() {
        RegisteredUserContext ctx = registerAndLoginFreshUser();
        Response resp = authClient.refresh(ctx.token());
        ApiAssertions.assertStatusCode(resp, 200);
        TokenResponse refreshed = resp.as(TokenResponse.class);
        assertThat(refreshed.getAccessToken()).isNotBlank();
    }

    @Test(groups = {"api", "regression", "positive", "functional"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-API-011: Logout invalidates JWT token via GET /users/logout")
    public void testLogout() {
        RegisteredUserContext ctx = registerAndLoginFreshUser();
        Response logoutResp = authClient.logout(ctx.token());
        ApiAssertions.assertStatusCode(logoutResp, 200);
        LogoutResponse body = logoutResp.as(LogoutResponse.class);
        assertThat(body.getMessage()).containsIgnoringCase("logged out");

        Response meAfterLogout = authClient.getMe(ctx.token());
        ApiAssertions.assertStatusCode(meAfterLogout, 401);
    }

    @Test(groups = {"api", "regression", "positive"})
    @Severity(SeverityLevel.NORMAL)
    @Description("TC-API-012: Request forgot-password reset for registered email")
    public void testForgotPassword() {
        RegisteredUserContext ctx = registerAndLoginFreshUser();
        Response resp = authClient.forgotPassword(ctx.request().getEmail());
        assertThat(resp.getStatusCode()).isIn(200, 204);
    }

    @Test(groups = {"api", "regression", "positive", "functional"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("TC-API-013: Change password and login with new password")
    public void testChangePassword() {
        RegisteredUserContext ctx = registerAndLoginFreshUser();
        String newPassword = TestDataGenerator.validPassword();
        ChangePasswordRequest changeReq = new ChangePasswordRequest(
                ctx.request().getPassword(), newPassword, newPassword);

        Response resp = authClient.changePassword(ctx.token(), changeReq);
        ApiAssertions.assertStatusCode(resp, 200);

        Response loginNew = authClient.login(ctx.request().getEmail(), newPassword);
        ApiAssertions.assertStatusCode(loginNew, 200);
    }
}
