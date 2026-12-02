package tests.performance;

import framework.config.FrameworkConfig;
import framework.pages.HomePage;
import framework.pages.ProductDetailPage;
import framework.utils.AllureAttachmentUtils;
import framework.utils.PerformanceTimer;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.annotations.Test;
import tests.base.BaseUiTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Performance Checks")
@Feature("UI Navigation Timing & Page Load Latency")
public class PerformanceUiBenchmarkTest extends BaseUiTest {

    @Test(groups = {"performance", "ui", "regression"})
    @Description("TC-PERF-002: Home catalog and Product Detail page load times stay within UI SLA")
    public void testUiPageLoadLatency() {
        long maxUiMs = FrameworkConfig.getMaxPageLoadTimeMs();

        PerformanceTimer homeTimer = PerformanceTimer.start();
        HomePage home = new HomePage(getDriver()).open();
        long homeLoadMs = homeTimer.elapsedMillis();

        Long navTimingMs = (Long) ((JavascriptExecutor) getDriver()).executeScript(
                "const nav = performance.getEntriesByType('navigation')[0];" +
                "return nav ? Math.round(nav.loadEventEnd - nav.startTime) : 0;");

        PerformanceTimer detailTimer = PerformanceTimer.start();
        ProductDetailPage detail = home.openFirstInStockProduct();
        detail.getProductName();
        long detailLoadMs = detailTimer.elapsedMillis();

        AllureAttachmentUtils.attachText("UI Load Timing Metrics (ms)",
                String.format("Home Ready: %d ms (Navigation Timing: %d ms)%nProduct Detail Ready: %d ms",
                        homeLoadMs, navTimingMs, detailLoadMs));

        assertThat(homeLoadMs).isLessThanOrEqualTo(maxUiMs);
        assertThat(detailLoadMs).isLessThanOrEqualTo(maxUiMs);
    }
}
