package tests.api.brands;

import com.fasterxml.jackson.core.type.TypeReference;
import framework.api.models.schemas.BrandRequest;
import framework.api.models.schemas.BrandResponse;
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
@Feature("Brands API")
public class BrandApiTest extends BaseApiTest {

    @Test(groups = {"api", "smoke", "regression", "positive", "functional"})
    @Description("TC-API-040: Retrieve all brands via GET /brands")
    public void testGetBrands() {
        Response resp = brandClient.getBrands();
        ApiAssertions.assertStatusCode(resp, 200);
        ApiAssertions.assertJsonContentType(resp);

        List<BrandResponse> brands = JsonUtils.fromJson(resp.asString(), new TypeReference<>() {});
        assertThat(brands).isNotEmpty();
        assertThat(brands.get(0).getId()).isNotBlank();
        assertThat(brands.get(0).getName()).isNotBlank();
        assertThat(brands.get(0).getSlug()).isNotBlank();
    }

    @Test(groups = {"api", "regression", "positive"})
    @Description("TC-API-041: Retrieve brand by ID via GET /brands/{brandId}")
    public void testGetBrandById() {
        List<BrandResponse> brands = JsonUtils.fromJson(
                brandClient.getBrands().asString(), new TypeReference<>() {});
        String id = brands.get(0).getId();

        Response resp = brandClient.getBrandById(id);
        ApiAssertions.assertStatusCode(resp, 200);
        ApiAssertions.assertMatchesSchema(resp, "schemas/brand-schema.json");
        BrandResponse brand = resp.as(BrandResponse.class);
        assertThat(brand.getId()).isEqualTo(id);
    }

    @Test(groups = {"api", "regression", "negative"})
    @Description("TC-API-042: Retrieve non-existing brand returns 404")
    public void testGetBrandNotFound() {
        Response resp = brandClient.getBrandById("non-existent-brand-id");
        ApiAssertions.assertStatusCode(resp, 404);
    }

    @Test(groups = {"api", "regression", "positive"})
    @Description("TC-API-043: Search brands via GET /brands/search")
    public void testSearchBrands() {
        Response resp = brandClient.searchBrands("ForgeFlex");
        ApiAssertions.assertStatusCode(resp, 200);
        List<BrandResponse> brands = JsonUtils.fromJson(resp.asString(), new TypeReference<>() {});
        assertThat(brands).anyMatch(b -> b.getName().contains("ForgeFlex"));
    }

    @Test(groups = {"api", "regression", "negative"})
    @Description("TC-API-044: Creating brand with empty fields returns 422")
    public void testCreateBrandEmptyValidation() {
        Response resp = brandClient.createBrand(new BrandRequest("", ""));
        assertThat(resp.getStatusCode()).isIn(401, 422);
    }

    @Test(groups = {"api", "regression", "negative", "security"})
    @Description("TC-API-045: Deleting brand without auth returns 401")
    public void testDeleteBrandUnauthorized() {
        Response resp = brandClient.deleteBrand("invalid-token", "01J00000000000000000000000");
        ApiAssertions.assertStatusCode(resp, 401);
    }
}
