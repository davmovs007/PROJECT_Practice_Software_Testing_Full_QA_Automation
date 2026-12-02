package tests.api.categories;

import com.fasterxml.jackson.core.type.TypeReference;
import framework.api.models.schemas.CategoryRequest;
import framework.api.models.schemas.CategoryResponse;
import framework.api.models.schemas.CategoryTreeResponse;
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
@Feature("Categories API")
public class CategoryApiTest extends BaseApiTest {

    @Test(groups = {"api", "smoke", "regression", "positive", "functional"})
    @Description("TC-API-034: Retrieve categories tree via GET /categories/tree")
    public void testGetCategoriesTree() {
        Response resp = categoryClient.getCategoriesTree();
        ApiAssertions.assertStatusCode(resp, 200);
        ApiAssertions.assertJsonContentType(resp);

        List<CategoryTreeResponse> tree = JsonUtils.fromJson(resp.asString(), new TypeReference<>() {});
        assertThat(tree).isNotEmpty();
        assertThat(tree).anyMatch(c -> "Hand Tools".equalsIgnoreCase(c.getName()));
    }

    @Test(groups = {"api", "regression", "positive", "functional"})
    @Description("TC-API-035: Retrieve flat categories list via GET /categories")
    public void testGetCategories() {
        Response resp = categoryClient.getCategories();
        ApiAssertions.assertStatusCode(resp, 200);

        List<CategoryResponse> categories = JsonUtils.fromJson(resp.asString(), new TypeReference<>() {});
        assertThat(categories).isNotEmpty();
    }

    @Test(groups = {"api", "regression", "positive"})
    @Description("TC-API-036: Retrieve specific category tree by ID via GET /categories/tree/{categoryId}")
    public void testGetCategoryTreeById() {
        List<CategoryTreeResponse> tree = JsonUtils.fromJson(
                categoryClient.getCategoriesTree().asString(), new TypeReference<>() {});
        String firstId = tree.get(0).getId();

        Response resp = categoryClient.getCategoryTreeById(firstId);
        ApiAssertions.assertStatusCode(resp, 200);
        ApiAssertions.assertMatchesSchema(resp, "schemas/category-schema.json");
        CategoryTreeResponse single = resp.as(CategoryTreeResponse.class);
        assertThat(single.getId()).isEqualTo(firstId);
    }

    @Test(groups = {"api", "regression", "positive"})
    @Description("TC-API-037: Search categories by query via GET /categories/search")
    public void testSearchCategories() {
        Response resp = categoryClient.searchCategories("Pliers");
        ApiAssertions.assertStatusCode(resp, 200);
        List<CategoryResponse> found = JsonUtils.fromJson(resp.asString(), new TypeReference<>() {});
        assertThat(found).anyMatch(c -> c.getName().toLowerCase().contains("pliers"));
    }

    @Test(groups = {"api", "regression", "negative"})
    @Description("TC-API-038: Creating category with empty body returns 422")
    public void testCreateCategoryEmptyValidation() {
        Response resp = categoryClient.createCategory(new CategoryRequest("", "", null));
        assertThat(resp.getStatusCode()).isIn(401, 422);
    }

    @Test(groups = {"api", "regression", "negative", "security"})
    @Description("TC-API-039: Deleting category without valid auth returns 401")
    public void testDeleteCategoryUnauthorized() {
        Response resp = categoryClient.deleteCategory("invalid-token", "01J00000000000000000000000");
        ApiAssertions.assertStatusCode(resp, 401);
    }
}
