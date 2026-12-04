package tests.ui.search;

import framework.pages.HomePage;
import framework.utils.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import tests.base.BaseUiTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("UI Testing")
@Feature("Product Search")
public class SearchUiTest extends BaseUiTest {

    @DataProvider(name = "validSearchTerms")
    public Object[][] validSearchTerms() {
        return new Object[][]{
                {"Pliers"},
                {"Hammer"},
                {"Wrench"}
        };
    }

    @Test(dataProvider = "validSearchTerms", groups = {"ui", "regression", "functional", "positive", "ep"})
    @Description("TC-UI-025: Search for existing products returns matching results")
    public void testSearchExistingProducts(String term) {
        HomePage home = new HomePage(getDriver()).open();
        home.filters().search(term);

        assertThat(home.isSearchCaptionDisplayed()).isTrue();
        assertThat(home.getSearchTermText()).containsIgnoringCase(term);
        assertThat(home.getProductNames()).isNotEmpty();
    }

    @Test(groups = {"ui", "regression", "negative", "ep"})
    @Description("TC-UI-026: Search for non-existing product displays no-results message")
    public void testSearchNonExistingProduct() {
        HomePage home = new HomePage(getDriver()).open();
        home.filters().search("NonExistingQuantumTool9999");

        assertThat(home.isNoResultsDisplayed()).isTrue();
        assertThat(home.getProductCards()).isEmpty();
    }

    @Test(groups = {"ui", "regression", "functional", "positive"})
    @Description("TC-UI-027: Reset search restores full catalog listing")
    public void testSearchReset() {
        HomePage home = new HomePage(getDriver()).open();
        int initialCount = home.getProductCards().size();

        home.filters().search("Pliers");
        int filteredCount = home.getProductCards().size();
        assertThat(filteredCount).isLessThanOrEqualTo(initialCount);

        home.filters().resetSearch();
        assertThat(home.getProductCards().size()).isEqualTo(initialCount);
    }

    @Test(groups = {"ui", "regression", "negative", "bva"})
    @Description("TC-UI-028: Boundary value check for very long search string (256 chars) does not crash UI")
    public void testLongSearchBoundary() {
        HomePage home = new HomePage(getDriver()).open();
        String query = TestDataGenerator.randomString(256);
        home.filters().submitSearch(query);

        assertThat(home.filters().getSearchQuery()).hasSize(query.length());
        assertThat(home.getPageTitle()).isNotBlank();
    }
}
