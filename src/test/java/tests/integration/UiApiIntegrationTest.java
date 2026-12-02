package tests.integration;

import com.fasterxml.jackson.core.type.TypeReference;
import framework.api.clients.AuthClient;
import framework.api.clients.CategoryClient;
import framework.api.clients.InvoiceClient;
import framework.api.clients.ProductClient;
import framework.api.models.response.PaginatedResponse;
import framework.api.models.schemas.CategoryTreeResponse;
import framework.api.models.schemas.InvoiceResponse;
import framework.api.models.schemas.ProductResponse;
import framework.api.models.schemas.UserRequest;
import framework.constants.PaymentMethod;
import framework.pages.CartCheckoutPage;
import framework.pages.HomePage;
import framework.pages.LoginPage;
import framework.pages.ProductDetailPage;
import framework.pages.ProfilePage;
import framework.utils.JsonUtils;
import framework.utils.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;
import tests.base.BaseUiTest;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Integration Testing")
@Feature("UI <-> API Data Consistency")
public class UiApiIntegrationTest extends BaseUiTest {

    @Test(groups = {"integration", "regression", "positive"})
    @Description("TC-INT-001: Product displayed in UI matches exact data returned by GET /products/{id}")
    public void testProductUiMatchesApi() {
        ProductClient productClient = new ProductClient();
        PaginatedResponse<ProductResponse> catalog = JsonUtils.fromJson(
                productClient.getProducts().asString(), new TypeReference<>() {});
        ProductResponse apiProduct = catalog.getData().get(0);

        ProductDetailPage detailPage = new ProductDetailPage(getDriver()).open(apiProduct.getId());
        assertThat(detailPage.getProductName()).isEqualTo(apiProduct.getName());
        assertThat(detailPage.getUnitPrice()).isCloseTo(
                apiProduct.getPrice().doubleValue(), org.assertj.core.data.Offset.offset(0.01));
    }

    @Test(groups = {"integration", "regression", "positive"})
    @Description("TC-INT-002: Search results in UI align with GET /products/search API")
    public void testSearchUiMatchesApi() {
        String query = "Pliers";
        ProductClient productClient = new ProductClient();
        PaginatedResponse<ProductResponse> firstPage = JsonUtils.fromJson(
                productClient.searchProducts(query).asString(), new TypeReference<>() {});
        assertThat(firstPage.getLastPage()).isNotNull();
        List<String> apiNames = new ArrayList<>(
                firstPage.getData().stream().map(ProductResponse::getName).toList());
        for (int page = 2; page <= firstPage.getLastPage(); page++) {
            PaginatedResponse<ProductResponse> apiPage = JsonUtils.fromJson(
                    productClient.searchProducts(query, page).asString(), new TypeReference<>() {});
            apiNames.addAll(apiPage.getData().stream().map(ProductResponse::getName).toList());
        }

        HomePage home = new HomePage(getDriver()).open();
        home.filters().search(query);
        List<String> uiNames = home.getProductNames();

        assertThat(uiNames).isNotEmpty();
        assertThat(apiNames).containsAll(uiNames);
    }

    @Test(groups = {"integration", "regression", "positive"})
    @Description("TC-INT-003: Categories tree from API matches sidebar filter categories in UI")
    public void testCategoriesUiMatchesApi() {
        List<CategoryTreeResponse> apiTree = JsonUtils.fromJson(
                new CategoryClient().getCategoriesTree().asString(), new TypeReference<>() {});
        assertThat(apiTree).isNotEmpty();

        HomePage home = new HomePage(getDriver()).open();
        assertThat(home.filters().getCategoryCheckboxes().size())
                .isGreaterThanOrEqualTo(apiTree.size());
    }

    @Test(groups = {"integration", "regression", "positive"})
    @Description("TC-INT-004: User registered via API displays matching profile data in UI")
    public void testUserProfileUiMatchesApi() {
        UserRequest user = TestDataGenerator.validUserRequest();
        AuthClient authClient = new AuthClient();
        assertThat(authClient.register(user).getStatusCode()).isEqualTo(201);

        new LoginPage(getDriver()).open().loginExpectSuccess(user.getEmail(), user.getPassword());
        ProfilePage profile = new ProfilePage(getDriver()).open();

        assertThat(profile.getFirstName()).isEqualTo(user.getFirstName());
        assertThat(profile.getLastName()).isEqualTo(user.getLastName());
        assertThat(profile.getEmail()).isEqualTo(user.getEmail());
    }

    @Test(groups = {"integration", "regression", "positive"})
    @Description("TC-INT-005: Order placed through UI checkout appears in GET /invoices API")
    public void testCheckoutOrderAppearsInApiInvoices() {
        UserRequest user = TestDataGenerator.validUserRequest();
        AuthClient authClient = new AuthClient();
        assertThat(authClient.register(user).getStatusCode()).isEqualTo(201);
        String token = authClient.loginAndGetToken(user.getEmail(), user.getPassword());

        HomePage home = new HomePage(getDriver()).open();
        ProductDetailPage detail = home.openFirstInStockProduct();
        detail.addToCart();
        detail.header().clickCart();

        CartCheckoutPage checkout = new CartCheckoutPage(getDriver());
        checkout.proceedStep1()
                .signInAtCheckout(user.getEmail(), user.getPassword())
                .proceedStep2()
                .fillBillingAddress(TestDataGenerator.validBillingAddress())
                .proceedStep3()
                .selectPaymentMethod(PaymentMethod.CASH_ON_DELIVERY)
                .confirmPaymentAndOrder();

        String confirmation = checkout.getOrderConfirmationText();

        PaginatedResponse<InvoiceResponse> invoices = JsonUtils.fromJson(
                new InvoiceClient().getInvoices(token, 1).asString(), new TypeReference<>() {});
        assertThat(invoices.getData()).isNotEmpty();
        assertThat(confirmation).contains(invoices.getData().get(0).getInvoiceNumber());
    }
}
