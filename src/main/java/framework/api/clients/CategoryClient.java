package framework.api.clients;

import framework.api.models.schemas.CategoryRequest;
import framework.api.specifications.RequestSpecFactory;
import framework.constants.ApiEndpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * API client for Category Swagger endpoints.
 */
public class CategoryClient {

    @Step("API GET /categories/tree")
    public Response getCategoriesTree() {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .when()
                .get(ApiEndpoints.CATEGORIES_TREE);
    }

    @Step("API GET /categories/tree?by_category_slug={slug}")
    public Response getCategoriesTreeBySlug(String slug) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .queryParam("by_category_slug", slug)
                .when()
                .get(ApiEndpoints.CATEGORIES_TREE);
    }

    @Step("API GET /categories")
    public Response getCategories() {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .when()
                .get(ApiEndpoints.CATEGORIES);
    }

    @Step("API POST /categories")
    public Response createCategory(CategoryRequest request) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(request)
                .when()
                .post(ApiEndpoints.CATEGORIES);
    }

    @Step("API GET /categories/tree/{categoryId}")
    public Response getCategoryTreeById(String categoryId) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("categoryId", categoryId)
                .when()
                .get(ApiEndpoints.CATEGORY_TREE_BY_ID);
    }

    @Step("API GET /categories/search?q={query}")
    public Response searchCategories(String query) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .queryParam("q", query)
                .when()
                .get(ApiEndpoints.CATEGORIES_SEARCH);
    }

    @Step("API QUERY /categories/tree")
    public Response queryCategoriesTree(Map<String, ?> criteria) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(criteria)
                .request("QUERY", ApiEndpoints.CATEGORIES_TREE);
    }

    @Step("API QUERY /categories/search")
    public Response querySearchCategories(String query) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .body(Map.of("q", query))
                .request("QUERY", ApiEndpoints.CATEGORIES_SEARCH);
    }

    @Step("API PUT /categories/{categoryId}")
    public Response updateCategory(String categoryId, CategoryRequest request) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("categoryId", categoryId)
                .body(request)
                .when()
                .put(ApiEndpoints.CATEGORY_BY_ID);
    }

    @Step("API PATCH /categories/{categoryId}")
    public Response patchCategory(String categoryId, Object partialPayload) {
        return given()
                .spec(RequestSpecFactory.defaultSpec())
                .pathParam("categoryId", categoryId)
                .body(partialPayload)
                .when()
                .patch(ApiEndpoints.CATEGORY_BY_ID);
    }

    @Step("API DELETE /categories/{categoryId}")
    public Response deleteCategory(String token, String categoryId) {
        return given()
                .spec(RequestSpecFactory.authenticatedSpec(token))
                .pathParam("categoryId", categoryId)
                .when()
                .delete(ApiEndpoints.CATEGORY_BY_ID);
    }
}
