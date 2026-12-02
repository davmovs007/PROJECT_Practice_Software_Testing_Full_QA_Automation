package tests.accessibility;

import com.deque.html.axecore.results.Results;
import com.deque.html.axecore.results.Rule;
import com.deque.html.axecore.selenium.AxeBuilder;
import framework.constants.AppRoutes;
import framework.pages.HomePage;
import framework.utils.AllureAttachmentUtils;
import framework.utils.JsonUtils;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import tests.base.BaseUiTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Accessibility Testing")
@Feature("WCAG 2.1 Audit via axe-core")
public class AccessibilityUiTest extends BaseUiTest {

    @DataProvider(name = "auditRoutes")
    public Object[][] auditRoutes() {
        return new Object[][]{
                {AppRoutes.HOME},
                {AppRoutes.LOGIN},
                {AppRoutes.REGISTER},
                {AppRoutes.CONTACT},
                {AppRoutes.CHECKOUT}
        };
    }

    @Test(dataProvider = "auditRoutes", groups = {"accessibility", "ui", "regression"})
    @Description("TC-ACC-001: Run axe-core WCAG accessibility scan and fail on critical violations")
    public void testAxeAccessibilityAudit(String route) {
        HomePage page = new HomePage(getDriver());
        page.navigateTo(route);
        page.waitForNetworkIdle();

        Results results = new AxeBuilder().analyze(getDriver());
        List<Rule> violations = results.getViolations();
        AllureAttachmentUtils.attachText("axe-core violations for " + route, JsonUtils.toJson(violations));

        List<Rule> criticalViolations = violations.stream()
                .filter(v -> "critical".equalsIgnoreCase(v.getImpact()))
                .toList();

        assertThat(criticalViolations)
                .as("Critical WCAG violations on route %s: %s", route, JsonUtils.toJson(criticalViolations))
                .isEmpty();
    }
}
