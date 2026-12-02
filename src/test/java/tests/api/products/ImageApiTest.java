package tests.api.products;

import com.fasterxml.jackson.core.type.TypeReference;
import framework.api.models.schemas.ImageResponse;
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
@Feature("Images API")
public class ImageApiTest extends BaseApiTest {

    @Test(groups = {"api", "regression", "positive"})
    @Description("TC-API-033: Retrieve all product images via GET /images")
    public void testGetAllImages() {
        Response resp = imageClient.getImages();
        ApiAssertions.assertStatusCode(resp, 200);
        ApiAssertions.assertJsonContentType(resp);

        List<ImageResponse> images = JsonUtils.fromJson(resp.asString(), new TypeReference<>() {});
        assertThat(images).isNotEmpty();
        assertThat(images.get(0).getId()).isNotBlank();
        assertThat(images.get(0).getFileName()).isNotBlank();
    }
}
