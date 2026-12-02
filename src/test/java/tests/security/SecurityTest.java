package tests.security;

import framework.api.models.schemas.ContactRequest;
import framework.assertions.ApiAssertions;
import framework.utils.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import tests.base.BaseApiTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Security Testing")
@Feature("Non-Destructive OWASP & Auth Checks")
public class SecurityTest extends BaseApiTest {

    @Test(groups = {"security", "api", "negative", "regression"})
    @Description("TC-SEC-001: SQL Injection strings in product search and login are safely handled")
    public void testSqlInjectionSafeHandling() {
        Response searchResp = productClient.searchProducts("' OR '1'='1");
        ApiAssertions.assertStatusCode(searchResp, 200);
        assertThat(searchResp.asString()).doesNotContainIgnoringCase("SQLSTATE");

        Response loginResp = authClient.login("' OR 1=1 --", "anything");
        ApiAssertions.assertStatusCode(loginResp, 401);
        assertThat(loginResp.asString()).doesNotContainIgnoringCase("SQLSTATE");
    }

    @Test(groups = {"security", "api", "negative", "regression"})
    @Description("TC-SEC-002: Forged / malformed JWT bearer tokens are rejected with 401")
    public void testForgedJwtRejected() {
        String forgedToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTYifQ.invalidSignature";
        Response meResp = authClient.getMe(forgedToken);
        ApiAssertions.assertStatusCode(meResp, 401);

        Response invResp = invoiceClient.getInvoices("not.a.jwt", 1);
        ApiAssertions.assertStatusCode(invResp, 401);
    }

    @Test(groups = {"security", "api", "negative", "regression"})
    @Description("TC-SEC-003: Cross-user (IDOR) access to another user's profile is denied")
    public void testIdorProtectionBetweenUsers() {
        RegisteredUserContext userA = registerAndLoginFreshUser();
        RegisteredUserContext userB = registerAndLoginFreshUser();

        Response resp = authClient.getUserById(userA.token(), userB.user().getId());
        assertThat(resp.getStatusCode()).isIn(401, 403, 404);
    }

    @Test(groups = {"security", "api", "regression"})
    @Description("TC-SEC-004: Verify API responses do not expose sensitive server stack traces")
    public void testErrorResponseNoStackTraceLeak() {
        Response resp = productClient.getProductById("invalid-id-check");
        ApiAssertions.assertStatusCode(resp, 404);
        assertThat(resp.asString())
                .doesNotContain("vendor/laravel")
                .doesNotContain("Stack trace:");
    }

    @Test(groups = {"security", "api", "negative", "regression"})
    @Description("TC-SEC-005: XSS payload in Contact message is stored/rejected safely without script execution")
    public void testXssPayloadInContactApi() {
        ContactRequest req = TestDataGenerator.validContactRequest();
        req.setSubject("website");
        req.setMessage("<script>alert('XSS')</script> Inquiry details for security validation.");
        Response resp = contactClient.sendMessage(req);
        assertThat(resp.getStatusCode()).isIn(200, 422);
    }
}
