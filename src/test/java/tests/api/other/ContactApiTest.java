package tests.api.other;

import framework.api.models.schemas.ContactRequest;
import framework.api.models.schemas.ContactRequestAuthenticated;
import framework.api.models.schemas.ContactResponse;
import framework.assertions.ApiAssertions;
import framework.utils.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import tests.base.BaseApiTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("API Testing")
@Feature("Contact Messages API")
public class ContactApiTest extends BaseApiTest {

    @Test(groups = {"api", "regression", "positive", "functional"})
    @Description("TC-API-065: Send guest contact message via POST /messages")
    public void testSendGuestContactMessage() {
        ContactRequest req = TestDataGenerator.validContactRequest();
        Response resp = contactClient.sendMessage(req);

        ApiAssertions.assertStatusCode(resp, 200);
        ApiAssertions.assertMatchesSchema(resp, "schemas/contact-schema.json");
        ContactResponse created = resp.as(ContactResponse.class);
        assertThat(created.getId()).isNotBlank();
        assertThat(created.getSubject()).isEqualTo(req.getSubject());
    }

    @Test(groups = {"api", "regression", "positive", "functional"})
    @Description("TC-API-066: Send authenticated contact message via POST /messages and list own messages")
    public void testSendAuthenticatedContactMessage() {
        RegisteredUserContext ctx = registerAndLoginFreshUser();
        ContactRequestAuthenticated req = new ContactRequestAuthenticated(
                ctx.request().getFirstName(),
                "warranty",
                "Testing authenticated contact message submission with valid body length.");

        Response resp = contactClient.sendMessageAuthenticated(ctx.token(), req);
        ApiAssertions.assertStatusCode(resp, 200);

        Response listResp = contactClient.getMessages(ctx.token(), 1);
        ApiAssertions.assertStatusCode(listResp, 200);
    }

    @Test(groups = {"api", "regression", "negative"})
    @Description("TC-API-067: Sending empty contact message returns 422 validation error")
    public void testSendInvalidContactMessage() {
        ContactRequest req = new ContactRequest("", "bad-email", "", "");
        Response resp = contactClient.sendMessage(req);
        assertThat(resp.getStatusCode()).isIn(400, 422);
    }

    @Test(groups = {"api", "regression", "negative", "security"})
    @Description("TC-API-068: Unauthenticated GET /messages returns 401")
    public void testGetMessagesUnauthenticated() {
        Response resp = contactClient.getMessagesUnauthenticated();
        ApiAssertions.assertStatusCode(resp, 401);
    }
}
