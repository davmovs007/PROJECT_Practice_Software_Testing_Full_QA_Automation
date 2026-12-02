package tests.api.authentication;

import framework.api.models.request.TotpVerifyRequest;
import framework.api.models.response.TotpErrorResponse;
import framework.api.models.response.TotpSetupResponse;
import framework.assertions.ApiAssertions;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import tests.base.BaseApiTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("API Testing")
@Feature("TOTP Two-Factor Authentication")
public class TotpApiTest extends BaseApiTest {

    @Test(groups = {"api", "regression", "positive", "functional"})
    @Description("TC-API-018: Setup TOTP for authenticated user returns secret and qrCodeUrl")
    public void testTotpSetup() {
        RegisteredUserContext ctx = registerAndLoginFreshUser();
        Response resp = authClient.setupTotp(ctx.token());
        ApiAssertions.assertStatusCode(resp, 200);
        TotpSetupResponse body = resp.as(TotpSetupResponse.class);
        assertThat(body.getSecret()).isNotBlank();
        assertThat(body.getQrCodeUrl()).isNotBlank();
    }

    @Test(groups = {"api", "regression", "negative"})
    @Description("TC-API-019: Verify TOTP with invalid 6-digit code returns 400 error")
    public void testTotpVerifyInvalidCode() {
        RegisteredUserContext ctx = registerAndLoginFreshUser();
        authClient.setupTotp(ctx.token());

        Response verifyResp = authClient.verifyTotp(ctx.token(), new TotpVerifyRequest(ctx.token(), "000000"));
        assertThat(verifyResp.getStatusCode()).isIn(400, 422);
        TotpErrorResponse err = verifyResp.as(TotpErrorResponse.class);
        assertThat(err.getError()).isNotBlank();
    }
}
