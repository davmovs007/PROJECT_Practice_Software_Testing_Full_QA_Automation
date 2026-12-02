package tests.api.products;

import com.fasterxml.jackson.core.type.TypeReference;
import framework.api.models.response.ProductSpecNameResponse;
import framework.api.models.schemas.ProductSpecRequest;
import framework.api.models.schemas.ProductSpecResponse;
import framework.assertions.ApiAssertions;
import framework.utils.JsonUtils;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import tests.base.BaseApiTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("API Testing")
@Feature("Product Specifications API")
public class ProductSpecApiTest extends BaseApiTest {

    @Test(groups = {"api", "regression", "positive", "functional"})
    @Description("TC-API-030: Retrieve specs for a product via GET /products/{productId}/specs")
    public void testGetProductSpecs() {
        String productId = getFirstInStockProductId();
        Response resp = productSpecClient.getSpecsForProduct(productId);

        ApiAssertions.assertStatusCode(resp, 200);
        List<ProductSpecResponse> specs = JsonUtils.fromJson(resp.asString(), new TypeReference<>() {});
        assertThat(specs).isNotNull();
    }

    @Test(groups = {"api", "regression", "positive"})
    @Description("TC-API-031: Retrieve all distinct spec names via GET /product-specs/names")
    public void testGetDistinctSpecNames() {
        Response resp = productSpecClient.getDistinctSpecNames();
        ApiAssertions.assertStatusCode(resp, 200);
        List<ProductSpecNameResponse> names = JsonUtils.fromJson(resp.asString(), new TypeReference<>() {});
        assertThat(names).isNotEmpty();
        assertThat(names.get(0).getName()).isNotBlank();
    }

    @Test(groups = {"api", "regression", "negative", "security"})
    @Description("TC-API-032: Adding product spec without authentication returns 401")
    public void testAddSpecUnauthenticated() {
        String productId = getFirstInStockProductId();
        Response resp = productSpecClient.addSpec("invalid-token", productId,
                new ProductSpecRequest(productId, "Weight", "1.0", "kg"));
        ApiAssertions.assertStatusCode(resp, 401);
    }
}
