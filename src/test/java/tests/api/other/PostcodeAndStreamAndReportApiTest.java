package tests.api.other;

import framework.api.models.response.PostcodeLookupResponse;
import framework.assertions.ApiAssertions;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import tests.base.BaseApiTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("API Testing")
@Feature("Postcode, Sales Stream & Reports API")
public class PostcodeAndStreamAndReportApiTest extends BaseApiTest {

    @Test(groups = {"api", "regression", "positive", "functional"})
    @Description("TC-API-071: Lookup address by NL postcode via GET /postcode-lookup")
    public void testPostcodeLookupValid() {
        Response resp = postcodeClient.lookupPostcode("NL", "1012AB", "12");
        ApiAssertions.assertStatusCode(resp, 200);
        PostcodeLookupResponse body = resp.as(PostcodeLookupResponse.class);
        assertThat(body.getCountry()).isEqualTo("NL");
        assertThat(body.getPostcode()).isEqualTo("1012AB");
        assertThat(body.getCity()).isNotBlank();
    }

    @Test(groups = {"api", "regression", "negative"})
    @Description("TC-API-072: Postcode lookup with missing/invalid query returns 422")
    public void testPostcodeLookupInvalid() {
        Response resp = postcodeClient.lookupPostcode("", "", null);
        assertThat(resp.getStatusCode()).isIn(400, 422);
    }

    @Test(groups = {"api", "regression", "positive", "functional"})
    @Description("TC-API-073: Verify SSE live sales stream via GET /sales-stream")
    public void testSalesStreamSse() {
        Response resp = streamClient.getSalesStream(2, 100, 42);
        ApiAssertions.assertStatusCode(resp, 200);
        assertThat(resp.getContentType()).containsIgnoringCase("text/event-stream");
        String body = resp.asString();
        assertThat(body).contains("event: open");
        assertThat(body).contains("event: sale");
    }

    @Test(groups = {"api", "regression", "negative", "security"})
    @Description("TC-API-074: All 7 report endpoints require authentication (401 without token)")
    public void testReportsRequireAuthentication() {
        ApiAssertions.assertStatusCode(reportClient.getTotalSalesPerCountry(null), 401);
        ApiAssertions.assertStatusCode(reportClient.getTop10PurchasedProducts(null), 401);
        ApiAssertions.assertStatusCode(reportClient.getTop10BestSellingCategories(null), 401);
        ApiAssertions.assertStatusCode(reportClient.getTotalSalesOfYears(null, 1), 401);
        ApiAssertions.assertStatusCode(reportClient.getAverageSalesPerMonth(null, 2024), 401);
        ApiAssertions.assertStatusCode(reportClient.getAverageSalesPerWeek(null, 2024), 401);
        ApiAssertions.assertStatusCode(reportClient.getCustomersByCountry(null), 401);
    }
}
