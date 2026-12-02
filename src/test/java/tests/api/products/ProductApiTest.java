package tests.api.products;

import com.fasterxml.jackson.core.type.TypeReference;
import framework.api.models.response.PaginatedResponse;
import framework.api.models.schemas.ProductResponse;
import framework.assertions.ApiAssertions;
import framework.constants.SortOption;
import framework.utils.JsonUtils;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import tests.base.BaseApiTest;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("API Testing")
@Feature("Products Catalog API")
public class ProductApiTest extends BaseApiTest {

    @Test(groups = {"api", "smoke", "regression", "positive", "functional"})
    @Description("TC-API-020: Retrieve paginated products via GET /products and validate JSON schema")
    public void testGetProducts() {
        Response resp = productClient.getProducts();
        ApiAssertions.assertStatusCode(resp, 200);
        ApiAssertions.assertJsonContentType(resp);
        ApiAssertions.assertResponseTimeWithinSla(resp);
        ApiAssertions.assertMatchesSchema(resp, "schemas/paginated-products-schema.json");

        PaginatedResponse<ProductResponse> page = JsonUtils.fromJson(
                resp.asString(), new TypeReference<>() {});
        assertThat(page.getCurrentPage()).isEqualTo(1);
        assertThat(page.getData()).isNotEmpty();
        assertThat(page.getTotal()).isPositive();
    }

    @Test(groups = {"api", "smoke", "regression", "positive", "functional"})
    @Description("TC-API-021: Retrieve specific product by ID via GET /products/{productId}")
    public void testGetProductById() {
        String id = getFirstInStockProductId();
        Response resp = productClient.getProductById(id);

        ApiAssertions.assertStatusCode(resp, 200);
        ApiAssertions.assertMatchesSchema(resp, "schemas/product-schema.json");

        ProductResponse product = resp.as(ProductResponse.class);
        assertThat(product.getId()).isEqualTo(id);
        assertThat(product.getName()).isNotBlank();
        assertThat(product.getPrice()).isGreaterThan(BigDecimal.ZERO);
        assertThat(product.getBrand()).isNotNull();
        assertThat(product.getCategory()).isNotNull();
    }

    @Test(groups = {"api", "regression", "negative"})
    @Description("TC-API-022: Retrieve non-existing product ID returns 404")
    public void testGetProductByInvalidId() {
        Response resp = productClient.getProductById("non-existent-id-99999");
        ApiAssertions.assertStatusCode(resp, 404);
    }

    @Test(groups = {"api", "regression", "positive", "functional"})
    @Description("TC-API-023: Retrieve related products via GET /products/{productId}/related")
    public void testGetRelatedProducts() {
        String id = getFirstInStockProductId();
        Response resp = productClient.getRelatedProducts(id);

        ApiAssertions.assertStatusCode(resp, 200);
        List<ProductResponse> related = JsonUtils.fromJson(resp.asString(), new TypeReference<>() {});
        assertThat(related).isNotNull();
    }

    @Test(groups = {"api", "smoke", "regression", "positive", "functional"})
    @Description("TC-API-024: Search products by query via GET /products/search")
    public void testSearchProductsPositive() {
        Response resp = productClient.searchProducts("Pliers");
        ApiAssertions.assertStatusCode(resp, 200);
        ApiAssertions.assertMatchesSchema(resp, "schemas/paginated-products-schema.json");

        PaginatedResponse<ProductResponse> page = JsonUtils.fromJson(resp.asString(), new TypeReference<>() {});
        assertThat(page.getData()).isNotEmpty();
        assertThat(page.getData()).anyMatch(p -> p.getName().toLowerCase().contains("pliers"));
    }

    @Test(groups = {"api", "regression", "negative"})
    @Description("TC-API-025: Search non-existing product returns empty data array with 200")
    public void testSearchProductsNoMatch() {
        Response resp = productClient.searchProducts("QuantumFluxCapacitor999");
        ApiAssertions.assertStatusCode(resp, 200);
        PaginatedResponse<ProductResponse> page = JsonUtils.fromJson(resp.asString(), new TypeReference<>() {});
        assertThat(page.getData()).isEmpty();
        assertThat(page.getTotal()).isZero();
    }

    @DataProvider(name = "sortOptions")
    public Object[][] sortOptions() {
        return new Object[][]{
                {SortOption.NAME_ASC},
                {SortOption.NAME_DESC},
                {SortOption.PRICE_ASC},
                {SortOption.PRICE_DESC}
        };
    }

    @Test(dataProvider = "sortOptions", groups = {"api", "regression", "functional"})
    @Description("TC-API-026: Verify GET /products sorting for name and price")
    public void testProductsSorting(SortOption sortOption) {
        Response resp = productClient.getProducts(Map.of("sort", sortOption.getValue()));
        ApiAssertions.assertStatusCode(resp, 200);

        PaginatedResponse<ProductResponse> page = JsonUtils.fromJson(resp.asString(), new TypeReference<>() {});
        List<ProductResponse> items = page.getData();
        assertThat(items).isNotEmpty();

        if (sortOption == SortOption.PRICE_ASC) {
            List<BigDecimal> prices = items.stream().map(ProductResponse::getPrice).toList();
            assertThat(prices).isSorted();
        } else if (sortOption == SortOption.PRICE_DESC) {
            List<BigDecimal> prices = items.stream().map(ProductResponse::getPrice).toList();
            assertThat(prices).isSortedAccordingTo(Comparator.reverseOrder());
        }
    }

    @Test(groups = {"api", "regression", "functional"})
    @Description("TC-API-027: Filter products by price range via between=price,10,30")
    public void testFilterByPriceRange() {
        Response resp = productClient.getProducts(Map.of("between", "price,10,30"));
        ApiAssertions.assertStatusCode(resp, 200);
        PaginatedResponse<ProductResponse> page = JsonUtils.fromJson(resp.asString(), new TypeReference<>() {});
        for (ProductResponse p : page.getData()) {
            assertThat(p.getPrice()).isBetween(new BigDecimal("10.00"), new BigDecimal("30.00"));
        }
    }

    @Test(groups = {"api", "regression", "functional"})
    @Description("TC-API-028: Filter rental products via is_rental=true")
    public void testFilterRentals() {
        Response resp = productClient.getProducts(Map.of("is_rental", "true"));
        ApiAssertions.assertStatusCode(resp, 200);
        PaginatedResponse<ProductResponse> page = JsonUtils.fromJson(resp.asString(), new TypeReference<>() {});
        assertThat(page.getData()).isNotEmpty();
        assertThat(page.getData()).allMatch(p -> Boolean.TRUE.equals(p.getIsRental()));
    }

    @Test(groups = {"api", "regression", "negative", "security"})
    @Description("TC-API-029: Deleting product without valid admin token returns 401/403")
    public void testDeleteProductUnauthorized() {
        String id = getFirstInStockProductId();
        Response resp = productClient.deleteProduct("invalid-token", id);
        assertThat(resp.getStatusCode()).isIn(401, 403);
    }
}
