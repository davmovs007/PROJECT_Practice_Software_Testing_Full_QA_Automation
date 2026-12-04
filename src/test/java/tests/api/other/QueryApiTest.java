package tests.api.other;

import framework.assertions.ApiAssertions;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import tests.base.BaseApiTest;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("API Testing")
@Feature("HTTP QUERY Operations")
public class QueryApiTest extends BaseApiTest {

    @Test(groups = {"api", "regression", "positive"})
    @Description("TC-API-075: Search brands using the documented HTTP QUERY method")
    public void testQueryBrandsSearch() {
        Response response = brandClient.querySearchBrands("Forge");

        ApiAssertions.assertStatusCode(response, 200);
        ApiAssertions.assertJsonContentType(response);
        assertThat(response.jsonPath().getList("$")).isNotNull();
    }

    @Test(groups = {"api", "regression", "positive"})
    @Description("TC-API-076: Retrieve the category tree using HTTP QUERY")
    public void testQueryCategoryTree() {
        Response response = categoryClient.queryCategoriesTree(Map.of("by_category_slug", "hand-tools"));

        ApiAssertions.assertStatusCode(response, 200);
        ApiAssertions.assertJsonContentType(response);
        assertThat(response.jsonPath().getList("$")).isNotNull();
    }

    @Test(groups = {"api", "regression", "positive"})
    @Description("TC-API-077: Search categories using HTTP QUERY")
    public void testQueryCategoriesSearch() {
        Response response = categoryClient.querySearchCategories("tools");

        ApiAssertions.assertStatusCode(response, 200);
        ApiAssertions.assertJsonContentType(response);
        assertThat(response.jsonPath().getList("$")).isNotNull();
    }

    @Test(groups = {"api", "regression", "positive"})
    @Description("TC-API-078: Search the authenticated user's invoices using HTTP QUERY")
    public void testQueryInvoicesSearch() {
        RegisteredUserContext user = registerAndLoginFreshUser();
        Response response = invoiceClient.querySearchInvoices(user.token(), "no-matching-invoice", 1);

        ApiAssertions.assertStatusCode(response, 200);
        ApiAssertions.assertJsonContentType(response);
    }

    @Test(groups = {"api", "regression", "positive"})
    @Description("TC-API-079: Filter products using the documented HTTP QUERY method")
    public void testQueryProductsFilter() {
        Response response = productClient.queryProducts(Map.of("sort", "price,asc", "page", "1"));

        ApiAssertions.assertStatusCode(response, 200);
        ApiAssertions.assertJsonContentType(response);
        assertThat(response.jsonPath().getList("data")).isNotEmpty();
    }

    @Test(groups = {"api", "regression", "positive"})
    @Description("TC-API-080: Search products using HTTP QUERY")
    public void testQueryProductsSearch() {
        Response response = productClient.querySearchProducts(Map.of("q", "Pliers", "page", "1"));

        ApiAssertions.assertStatusCode(response, 200);
        ApiAssertions.assertJsonContentType(response);
        assertThat(response.jsonPath().getList("data")).isNotEmpty();
    }

    @Test(groups = {"api", "regression", "negative", "security"})
    @Description("TC-API-081: Unauthenticated HTTP QUERY for user search is rejected")
    public void testQueryUsersSearchUnauthenticated() {
        Response response = authClient.querySearchUsersUnauthenticated("Jane");

        ApiAssertions.assertStatusCode(response, 401);
    }

    @Test(groups = {"api", "regression", "negative", "security"})
    @Description("TC-API-082: Unauthenticated HTTP QUERY for invoice search is rejected")
    public void testQueryInvoicesSearchUnauthenticated() {
        Response response = invoiceClient.querySearchInvoicesUnauthenticated("INV");

        ApiAssertions.assertStatusCode(response, 401);
    }
}
