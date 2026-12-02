package tests.base;

import framework.api.clients.AuthClient;
import framework.api.clients.BrandClient;
import framework.api.clients.CartClient;
import framework.api.clients.CategoryClient;
import framework.api.clients.ContactClient;
import framework.api.clients.FavoriteClient;
import framework.api.clients.ImageClient;
import framework.api.clients.InvoiceClient;
import framework.api.clients.PaymentClient;
import framework.api.clients.PostcodeClient;
import framework.api.clients.ProductClient;
import framework.api.clients.ProductSpecClient;
import framework.api.clients.ReportClient;
import framework.api.clients.StreamClient;
import framework.api.models.schemas.UserRequest;
import framework.api.models.schemas.UserResponse;
import framework.utils.TestDataGenerator;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;

import java.util.List;

/**
 * Base class for Rest Assured API tests providing reusable client instances and isolated user provisioning.
 */
public abstract class BaseApiTest extends BaseTest {

    protected AuthClient authClient;
    protected ProductClient productClient;
    protected ProductSpecClient productSpecClient;
    protected CategoryClient categoryClient;
    protected BrandClient brandClient;
    protected CartClient cartClient;
    protected InvoiceClient invoiceClient;
    protected FavoriteClient favoriteClient;
    protected ContactClient contactClient;
    protected PaymentClient paymentClient;
    protected ImageClient imageClient;
    protected PostcodeClient postcodeClient;
    protected ReportClient reportClient;
    protected StreamClient streamClient;

    @BeforeClass(alwaysRun = true)
    public void initApiClients() {
        authClient = new AuthClient();
        productClient = new ProductClient();
        productSpecClient = new ProductSpecClient();
        categoryClient = new CategoryClient();
        brandClient = new BrandClient();
        cartClient = new CartClient();
        invoiceClient = new InvoiceClient();
        favoriteClient = new FavoriteClient();
        contactClient = new ContactClient();
        paymentClient = new PaymentClient();
        imageClient = new ImageClient();
        postcodeClient = new PostcodeClient();
        reportClient = new ReportClient();
        streamClient = new StreamClient();
    }

    protected RegisteredUserContext registerAndLoginFreshUser() {
        UserRequest req = TestDataGenerator.validUserRequest();
        Response regResp = authClient.register(req);
        if (regResp.getStatusCode() != 201) {
            throw new IllegalStateException("Failed to register test user: " + regResp.getStatusCode() + " " + regResp.asString());
        }
        UserResponse created = regResp.as(UserResponse.class);
        String token = authClient.loginAndGetToken(req.getEmail(), req.getPassword());
        return new RegisteredUserContext(req, created, token);
    }

    protected String getFirstInStockProductId() {
        Response resp = productClient.getProducts();
        List<String> ids = resp.jsonPath().getList("data.findAll { it.in_stock == true && it.is_rental == false }.id");
        if (ids == null || ids.isEmpty()) {
            throw new IllegalStateException("No in-stock non-rental product returned by GET /products");
        }
        return ids.get(0);
    }

    public record RegisteredUserContext(UserRequest request, UserResponse user, String token) {
    }
}
