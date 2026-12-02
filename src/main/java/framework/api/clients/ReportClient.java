package framework.api.clients;

import framework.api.specifications.RequestSpecFactory;
import framework.constants.ApiEndpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * API client for all 7 Report Swagger endpoints.
 */
public class ReportClient {

    @Step("API GET /reports/total-sales-per-country")
    public Response getTotalSalesPerCountry(String token) {
        return getReport(ApiEndpoints.REPORTS_TOTAL_SALES_PER_COUNTRY, token);
    }

    @Step("API GET /reports/top10-purchased-products")
    public Response getTop10PurchasedProducts(String token) {
        return getReport(ApiEndpoints.REPORTS_TOP10_PURCHASED_PRODUCTS, token);
    }

    @Step("API GET /reports/top10-best-selling-categories")
    public Response getTop10BestSellingCategories(String token) {
        return getReport(ApiEndpoints.REPORTS_TOP10_BEST_SELLING_CATEGORIES, token);
    }

    @Step("API GET /reports/total-sales-of-years")
    public Response getTotalSalesOfYears(String token, int years) {
        var spec = token == null
                ? given().spec(RequestSpecFactory.defaultSpec())
                : given().spec(RequestSpecFactory.authenticatedSpec(token));
        return spec.queryParam("years", years)
                .when()
                .get(ApiEndpoints.REPORTS_TOTAL_SALES_OF_YEARS);
    }

    @Step("API GET /reports/average-sales-per-month")
    public Response getAverageSalesPerMonth(String token, int year) {
        var spec = token == null
                ? given().spec(RequestSpecFactory.defaultSpec())
                : given().spec(RequestSpecFactory.authenticatedSpec(token));
        return spec.queryParam("year", year)
                .when()
                .get(ApiEndpoints.REPORTS_AVG_SALES_PER_MONTH);
    }

    @Step("API GET /reports/average-sales-per-week")
    public Response getAverageSalesPerWeek(String token, int year) {
        var spec = token == null
                ? given().spec(RequestSpecFactory.defaultSpec())
                : given().spec(RequestSpecFactory.authenticatedSpec(token));
        return spec.queryParam("year", year)
                .when()
                .get(ApiEndpoints.REPORTS_AVG_SALES_PER_WEEK);
    }

    @Step("API GET /reports/customers-by-country")
    public Response getCustomersByCountry(String token) {
        return getReport(ApiEndpoints.REPORTS_CUSTOMERS_BY_COUNTRY, token);
    }

    private Response getReport(String endpoint, String token) {
        var spec = token == null
                ? given().spec(RequestSpecFactory.defaultSpec())
                : given().spec(RequestSpecFactory.authenticatedSpec(token));
        return spec.when().get(endpoint);
    }
}
