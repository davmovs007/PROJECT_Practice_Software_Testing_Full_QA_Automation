package tests.api.authentication;

import framework.api.models.schemas.UserResponse;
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
@Feature("User CRUD & Authorization")
public class UserCrudApiTest extends BaseApiTest {

    @Test(groups = {"api", "regression", "positive"})
    @Description("TC-API-014: Retrieve user by own ID via GET /users/{userId}")
    public void testGetOwnUserById() {
        RegisteredUserContext ctx = registerAndLoginFreshUser();
        Response resp = authClient.getUserById(ctx.token(), ctx.user().getId());
        ApiAssertions.assertStatusCode(resp, 200);
        UserResponse fetched = resp.as(UserResponse.class);
        assertThat(fetched.getId()).isEqualTo(ctx.user().getId());
        assertThat(fetched.getEmail()).isEqualTo(ctx.request().getEmail());
    }

    @Test(groups = {"api", "regression", "positive", "functional"})
    @Description("TC-API-015: Partially update own user via PATCH /users/{userId}")
    public void testPatchOwnUser() {
        RegisteredUserContext ctx = registerAndLoginFreshUser();
        Response resp = authClient.patchUser(ctx.token(), ctx.user().getId(),
                Map.of("first_name", "UpdatedName"));
        ApiAssertions.assertStatusCode(resp, 200);

        UserResponse me = authClient.getMe(ctx.token()).as(UserResponse.class);
        assertThat(me.getFirstName()).isEqualTo("UpdatedName");
    }

    @Test(groups = {"api", "regression", "negative", "security"})
    @Description("TC-API-016: Non-admin user cannot list all users via GET /users")
    public void testCustomerCannotListAllUsers() {
        RegisteredUserContext ctx = registerAndLoginFreshUser();
        Response resp = authClient.getUsers(ctx.token(), 1);
        assertThat(resp.getStatusCode()).isIn(401, 403);
    }

    @Test(groups = {"api", "regression", "negative", "security"})
    @Description("TC-API-017: Unauthenticated request to GET /users/{userId} returns 401")
    public void testGetUserByIdUnauthenticated() {
        Response resp = authClient.getUserById("invalid-token", "01J00000000000000000000000");
        ApiAssertions.assertStatusCode(resp, 401);
    }
}
