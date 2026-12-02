package tests.api.orders;

import com.fasterxml.jackson.core.type.TypeReference;
import framework.api.models.request.GuestInvoiceRequest;
import framework.api.models.response.CartCreatedResponse;
import framework.api.models.response.PaginatedResponse;
import framework.api.models.schemas.InvoiceRequest;
import framework.api.models.schemas.InvoiceResponse;
import framework.assertions.ApiAssertions;
import framework.utils.JsonUtils;
import framework.utils.KnownIssueReporter;
import framework.utils.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import tests.base.BaseApiTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("API Testing")
@Feature("Invoices & Orders API")
public class InvoiceApiTest extends BaseApiTest {

    @DataProvider(name = "invalidBillingAddressScenarios")
    public Object[][] invalidBillingAddressScenarios() {
        return new Object[][]{
                {"missing-city", "billing_city"},
                {"missing-state", "billing_state"},
                {"missing-postal-code", "billing_postal_code"},
                {"missing-country", "billing_country"},
                {"invalid-postal-code", "billing_country"},
                {"inconsistent-location", "billing_country"},
                {"empty-values", "billing_city"}
        };
    }

    @Test(groups = {"api", "regression", "positive", "functional"})
    @Description("TC-API-049: Create authenticated invoice, retrieve list & detail, and check PDF status")
    public void testCreateAndRetrieveAuthenticatedInvoice() {
        RegisteredUserContext ctx = registerAndLoginFreshUser();
        String productId = getFirstInStockProductId();

        String cartId = cartClient.createCart().as(CartCreatedResponse.class).getId();
        ApiAssertions.assertStatusCode(cartClient.addItemToCart(cartId, productId, 1), 200);

        InvoiceRequest req = TestDataGenerator.validCashOnDeliveryInvoice(cartId);
        Response createResp = invoiceClient.createInvoice(ctx.token(), req);
        assertThat(createResp.getStatusCode()).isIn(200, 201);
        ApiAssertions.assertMatchesSchema(createResp, "schemas/invoice-schema.json");

        InvoiceResponse created = createResp.as(InvoiceResponse.class);
        assertThat(created.getId()).isNotBlank();
        assertThat(created.getInvoiceNumber()).isNotBlank();
        assertThat(created.getTotal()).isGreaterThan(BigDecimal.ZERO);

        // Retrieve list of user's invoices
        Response listResp = invoiceClient.getInvoices(ctx.token(), 1);
        ApiAssertions.assertStatusCode(listResp, 200);
        PaginatedResponse<InvoiceResponse> invoices = JsonUtils.fromJson(listResp.asString(), new TypeReference<>() {});
        assertThat(invoices.getData()).anyMatch(inv -> inv.getId().equals(created.getId()));

        // Retrieve specific invoice by ID
        Response detailResp = invoiceClient.getInvoiceById(ctx.token(), created.getId());
        ApiAssertions.assertStatusCode(detailResp, 200);
        InvoiceResponse fetched = detailResp.as(InvoiceResponse.class);
        assertThat(fetched.getInvoiceNumber()).isEqualTo(created.getInvoiceNumber());

        // Check PDF generation status
        Response pdfStatusResp = invoiceClient.downloadPdfStatus(ctx.token(), created.getInvoiceNumber());
        assertThat(pdfStatusResp.getStatusCode()).isIn(200, 400);
        String pdfStatus = pdfStatusResp.jsonPath().getString("status");
        if (pdfStatusResp.getStatusCode() == 200) {
            assertThat(pdfStatus).isEqualTo("INITIATED");
        } else {
            assertThat(pdfStatus).isEqualTo("NOT_INITIATED");
        }
    }

    @Test(groups = {"api", "regression", "positive", "functional"})
    @Description("TC-API-050: Create guest invoice via POST /invoices/guest")
    public void testCreateGuestInvoice() {
        String productId = getFirstInStockProductId();
        String cartId = cartClient.createCart().as(CartCreatedResponse.class).getId();
        ApiAssertions.assertStatusCode(cartClient.addItemToCart(cartId, productId, 1), 200);

        GuestInvoiceRequest req = TestDataGenerator.validGuestInvoice(cartId);
        Response resp = invoiceClient.createGuestInvoice(req);
        assertThat(resp.getStatusCode()).isIn(200, 201);
        ApiAssertions.assertMatchesSchema(resp, "schemas/invoice-schema.json");

        InvoiceResponse invoice = resp.as(InvoiceResponse.class);
        assertThat(invoice.getInvoiceNumber()).isNotBlank();
    }

    @Test(dataProvider = "invalidBillingAddressScenarios", groups = {"api", "negative", "regression"})
    @Description("TC-API-057: Probe POST /invoices billing address validation: {0}")
    public void testCreateInvoiceBillingAddressValidation(String scenario, String errorField) {
        RegisteredUserContext ctx = registerAndLoginFreshUser();
        String cartId = createCartWithOneProduct();
        InvoiceRequest request = TestDataGenerator.invalidCashOnDeliveryInvoice(cartId, scenario);
        Response response = invoiceClient.createInvoice(ctx.token(), request);
        assertBillingValidation(response, errorField, scenario, "/invoices", request);
    }

    @Test(dataProvider = "invalidBillingAddressScenarios", groups = {"api", "negative", "regression"})
    @Description("TC-API-058: Probe POST /invoices/guest billing address validation: {0}")
    public void testCreateGuestInvoiceBillingAddressValidation(String scenario, String errorField) {
        String cartId = createCartWithOneProduct();
        GuestInvoiceRequest request = TestDataGenerator.invalidGuestInvoice(cartId, scenario);
        Response response = invoiceClient.createGuestInvoice(request);
        assertBillingValidation(response, errorField, scenario, "/invoices/guest", request);
    }

    @Test(groups = {"api", "regression", "negative", "security"})
    @Description("TC-API-051: Retrieving invoices without token returns 401")
    public void testGetInvoicesUnauthenticated() {
        Response resp = invoiceClient.getInvoicesUnauthenticated();
        ApiAssertions.assertStatusCode(resp, 401);
    }

    @Test(groups = {"api", "regression", "negative"})
    @Description("TC-API-052: Creating invoice with non-existent cartId returns 404/422")
    public void testCreateInvoiceInvalidCart() {
        RegisteredUserContext ctx = registerAndLoginFreshUser();
        InvoiceRequest req = TestDataGenerator.validCashOnDeliveryInvoice("invalid-cart-id-999");
        Response resp = invoiceClient.createInvoice(ctx.token(), req);
        assertThat(resp.getStatusCode()).isIn(404, 422);
    }

    private String createCartWithOneProduct() {
        String productId = getFirstInStockProductId();
        String cartId = cartClient.createCart().as(CartCreatedResponse.class).getId();
        ApiAssertions.assertStatusCode(cartClient.addItemToCart(cartId, productId, 1), 200);
        return cartId;
    }

    private void assertBillingValidation(Response response, String errorField, String scenario,
                                         String endpoint, Object request) {
        if ("missing-state".equals(scenario) || "missing-postal-code".equals(scenario)) {
            KnownIssueReporter.attach("BUG-API-004", "Invoice creation accepts missing required billing fields",
                    endpoint, request, response);
            assertThat(response.getStatusCode())
                    .as("Expected the current missing-field acceptance to reproduce; body: %s", response.asString())
                    .isIn(200, 201);
            InvoiceResponse created = response.as(InvoiceResponse.class);
            assertThat(created.getId()).isNotBlank();
            assertThat(created.getInvoiceNumber()).isNotBlank();
            return;
        }

        assertThat(response.getStatusCode())
                .as("Expected billing address validation for %s; body: %s", scenario, response.asString())
                .isEqualTo(422);
        assertThat(response.asString())
                .as("Expected response to identify the invalid billing address; body: %s", response.asString())
                .contains(errorField);
    }
}
