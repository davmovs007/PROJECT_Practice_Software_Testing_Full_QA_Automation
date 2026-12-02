package tests.api.other;

import com.fasterxml.jackson.core.type.TypeReference;
import framework.api.models.schemas.FavoriteResponse;
import framework.api.models.schemas.FavoriteWithProductResponse;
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
@Feature("Favorites API")
public class FavoriteApiTest extends BaseApiTest {

    @Test(groups = {"api", "regression", "positive", "functional"})
    @Description("TC-API-069: Add, list, retrieve, and delete favorite product")
    public void testFavoritesLifecycle() {
        RegisteredUserContext ctx = registerAndLoginFreshUser();
        String productId = getFirstInStockProductId();

        // Add favorite
        Response addResp = favoriteClient.addFavorite(ctx.token(), productId);
        assertThat(addResp.getStatusCode()).isIn(200, 201);
        FavoriteResponse created = addResp.as(FavoriteResponse.class);
        assertThat(created.getId()).isNotBlank();
        assertThat(created.getProductId()).isEqualTo(productId);

        // List favorites
        Response listResp = favoriteClient.getFavorites(ctx.token());
        ApiAssertions.assertStatusCode(listResp, 200);
        List<FavoriteWithProductResponse> favorites = JsonUtils.fromJson(
                listResp.asString(), new TypeReference<>() {});
        assertThat(favorites).anyMatch(f -> f.getId().equals(created.getId()) && f.getProduct() != null);

        // Get specific favorite
        Response getOne = favoriteClient.getFavoriteById(ctx.token(), created.getId());
        ApiAssertions.assertStatusCode(getOne, 200);

        // Delete favorite
        Response delResp = favoriteClient.deleteFavorite(ctx.token(), created.getId());
        ApiAssertions.assertStatusCode(delResp, 204);
    }

    @Test(groups = {"api", "regression", "negative", "security"})
    @Description("TC-API-070: Unauthenticated GET /favorites returns 401")
    public void testGetFavoritesUnauthenticated() {
        Response resp = favoriteClient.getFavoritesUnauthenticated();
        ApiAssertions.assertStatusCode(resp, 401);
    }
}
