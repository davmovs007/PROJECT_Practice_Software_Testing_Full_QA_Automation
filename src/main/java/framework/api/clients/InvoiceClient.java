package framework.api.clients;

import framework.api.models.request.GuestInvoiceRequest;
import framework.api.models.request.InvoiceStatusRequest;
import framework.api.models.schemas.InvoiceRequest;
import framework.api.specifications.RequestSpecFactory;
import framework.constants.ApiEndpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * API client for Invoice Swagger endpoints.
 */
public class InvoiceClient {

    @Step("API GET /invoices")
    public Response getInvoices(String token, int page) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .queryParam("page", page)
                .when()
                .get(ApiEndpoints.INVOICES);
    }

    @Step("API GET /invoices (unauthenticated)")
    public Response getInvoicesUnauthenticated() {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .when()
                .get(ApiEndpoints.INVOICES);
    }

    @Step("API POST /invoices")
    public Response createInvoice(String token, InvoiceRequest request) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .body(request)
                .when()
                .post(ApiEndpoints.INVOICES);
    }

    @Step("API POST /invoices/guest")
    public Response createGuestInvoice(GuestInvoiceRequest request) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(request)
                .when()
                .post(ApiEndpoints.INVOICES_GUEST);
    }

    @Step("API GET /invoices/{invoiceId}")
    public Response getInvoiceById(String token, String invoiceId) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("invoiceId", invoiceId)
                .when()
                .get(ApiEndpoints.INVOICE_BY_ID);
    }

    @Step("API PUT /invoices/{invoiceId}")
    public Response updateInvoice(String token, String invoiceId, InvoiceRequest request) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("invoiceId", invoiceId)
                .body(request)
                .when()
                .put(ApiEndpoints.INVOICE_BY_ID);
    }

    @Step("API PATCH /invoices/{invoiceId}")
    public Response patchInvoice(String token, String invoiceId, Object partialPayload) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("invoiceId", invoiceId)
                .body(partialPayload)
                .when()
                .patch(ApiEndpoints.INVOICE_BY_ID);
    }

    @Step("API PUT /invoices/{invoiceId}/status")
    public Response updateInvoiceStatus(String token, String invoiceId, InvoiceStatusRequest request) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("invoiceId", invoiceId)
                .body(request)
                .when()
                .put(ApiEndpoints.INVOICE_STATUS);
    }

    @Step("API GET /invoices/{invoiceNumber}/download-pdf")
    public Response downloadPdf(String token, String invoiceNumber) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("invoice_number", invoiceNumber)
                .when()
                .get(ApiEndpoints.INVOICE_DOWNLOAD_PDF);
    }

    @Step("API GET /invoices/{invoiceNumber}/download-pdf-status")
    public Response downloadPdfStatus(String token, String invoiceNumber) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("invoice_number", invoiceNumber)
                .when()
                .get(ApiEndpoints.INVOICE_DOWNLOAD_PDF_STATUS);
    }

    @Step("API GET /invoices/search?q={query}")
    public Response searchInvoices(String token, String query) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .queryParam("q", query)
                .when()
                .get(ApiEndpoints.INVOICES_SEARCH);
    }

    @Step("API QUERY /invoices/search")
    public Response querySearchInvoices(String token, String query, int page) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .body(Map.of("q", query, "page", Integer.toString(page)))
                .request("QUERY", ApiEndpoints.INVOICES_SEARCH);
    }

    @Step("API QUERY /invoices/search (unauthenticated)")
    public Response querySearchInvoicesUnauthenticated(String query) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(Map.of("q", query))
                .request("QUERY", ApiEndpoints.INVOICES_SEARCH);
    }
}
