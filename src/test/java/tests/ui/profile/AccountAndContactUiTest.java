package tests.ui.profile;

import framework.api.clients.AuthClient;
import framework.api.models.schemas.UserRequest;
import framework.pages.AccountPage;
import framework.pages.ContactPage;
import framework.pages.FavoritesPage;
import framework.pages.HomePage;
import framework.pages.LoginPage;
import framework.pages.ProductDetailPage;
import framework.pages.ProfilePage;
import framework.utils.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;
import tests.base.BaseUiTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("UI Testing")
@Feature("User Profile, Favorites & Contact Us")
public class AccountAndContactUiTest extends BaseUiTest {

    @Test(groups = {"ui", "regression", "functional", "positive"})
    @Description("TC-UI-036: User views and updates Profile information in Account dashboard")
    public void testViewAndUpdateProfile() {
        UserRequest user = TestDataGenerator.validUserRequest();
        assertThat(new AuthClient().register(user).getStatusCode()).isEqualTo(201);

        AccountPage account = new LoginPage(getDriver()).open()
                .loginExpectSuccess(user.getEmail(), user.getPassword());

        ProfilePage profile = account.openProfile();
        assertThat(profile.getEmail()).isEqualTo(user.getEmail());
        assertThat(profile.getFirstName()).isEqualTo(user.getFirstName());

        profile.updatePhone("0699887766");
        assertThat(profile.isSuccessAlertDisplayed()).isTrue();
    }

    @Test(groups = {"ui", "regression", "functional", "positive"})
    @Description("TC-UI-037: Authenticated user adds product to Favorites, verifies in Account, and removes it")
    public void testFavoritesAddAndDeleteUi() {
        UserRequest user = TestDataGenerator.validUserRequest();
        assertThat(new AuthClient().register(user).getStatusCode()).isEqualTo(201);

        new LoginPage(getDriver()).open().loginExpectSuccess(user.getEmail(), user.getPassword());
        HomePage home = new HomePage(getDriver()).open();
        ProductDetailPage detail = home.openFirstInStockProduct();
        String productName = detail.getProductName();
        detail.addToFavorites();

        FavoritesPage favorites = new FavoritesPage(getDriver()).open();
        assertThat(favorites.getFavoriteProductNames()).contains(productName);

        favorites.deleteFirstFavorite();
        getDriver().navigate().refresh();
        assertThat(favorites.getFavoritesCount()).isZero();
    }

    @Test(groups = {"ui", "regression", "functional", "positive"})
    @Description("TC-UI-038: Guest submits valid Contact form and sees confirmation alert")
    public void testContactFormPositive() {
        ContactPage contact = new ContactPage(getDriver()).open();
        contact.submitContactForm(
                "Jane",
                "Tester",
                TestDataGenerator.uniqueEmail(),
                "webmaster",
                "Testing contact form submission with a valid detailed inquiry message."
        );
        assertThat(contact.isSuccessAlertDisplayed()).isTrue();
    }

    @Test(groups = {"ui", "regression", "negative"})
    @Description("TC-UI-039: Submitting empty Contact form displays validation errors")
    public void testContactFormEmptyNegative() {
        ContactPage contact = new ContactPage(getDriver()).open();
        contact.submitEmpty();

        assertThat(contact.isFirstNameErrorDisplayed()).isTrue();
        assertThat(contact.isLastNameErrorDisplayed()).isTrue();
        assertThat(contact.isEmailErrorDisplayed()).isTrue();
        assertThat(contact.isSubjectErrorDisplayed()).isTrue();
        assertThat(contact.isMessageErrorDisplayed()).isTrue();
    }
}
