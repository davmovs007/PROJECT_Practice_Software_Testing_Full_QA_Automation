package tests.performance;

import framework.config.FrameworkConfig;
import framework.utils.AllureAttachmentUtils;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import tests.base.BaseApiTest;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Single-request API latency checks.
 * Note: These are single-user SLA/latency checks, not concurrent multi-user load tests
 * (see src/test/resources/performance/toolshop_load_test.jmx for JMeter load scenarios).
 */
@Epic("Performance Checks")
@Feature("API Latency SLA")
public class PerformanceBenchmarkTest extends BaseApiTest {

    @Test(groups = {"performance", "api", "regression"})
    @Description("TC-PERF-001: Core catalog and reference API endpoints respond within SLA threshold")
    public void testCoreApiResponseTimeSla() {
        long maxMs = FrameworkConfig.getMaxApiResponseTimeMs();

        Response products = productClient.getProducts();
        Response categories = categoryClient.getCategoriesTree();
        Response brands = brandClient.getBrands();
        Response search = productClient.searchProducts("Pliers");

        long pTime = products.getTimeIn(TimeUnit.MILLISECONDS);
        long cTime = categories.getTimeIn(TimeUnit.MILLISECONDS);
        long bTime = brands.getTimeIn(TimeUnit.MILLISECONDS);
        long sTime = search.getTimeIn(TimeUnit.MILLISECONDS);

        AllureAttachmentUtils.attachText("API Latency Metrics (ms)",
                String.format("GET /products: %d ms%nGET /categories/tree: %d ms%nGET /brands: %d ms%nGET /products/search: %d ms",
                        pTime, cTime, bTime, sTime));

        assertThat(pTime).isLessThanOrEqualTo(maxMs);
        assertThat(cTime).isLessThanOrEqualTo(maxMs);
        assertThat(bTime).isLessThanOrEqualTo(maxMs);
        assertThat(sTime).isLessThanOrEqualTo(maxMs);
    }
}
