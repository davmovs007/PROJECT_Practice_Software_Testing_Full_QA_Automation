package tests.ui.products;

import framework.components.ProductCardComponent;
import framework.constants.SortOption;
import framework.pages.CategoryPage;
import framework.pages.ComparisonPage;
import framework.pages.HomePage;
import framework.pages.ProductDetailPage;
import framework.pages.RentalsPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;
import tests.base.BaseUiTest;

import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("UI Testing")
@Feature("Catalog, Filtering, Sorting, Pagination & Comparison")
public class CatalogAndProductUiTest extends BaseUiTest {

    @Test(groups = {"ui", "regression", "functional", "positive"})
    @Description("TC-UI-017: Sort catalog by Price Low-to-High and High-to-Low")
    public void testSortByPrice() {
        HomePage home = new HomePage(getDriver()).open();
        home.filters().sortBy(SortOption.PRICE_ASC);
        List<Double> ascPrices = home.getProductPrices();
        assertThat(ascPrices).isNotEmpty().isSorted();

        home.filters().sortBy(SortOption.PRICE_DESC);
        List<Double> descPrices = home.getProductPrices();
        assertThat(descPrices).isNotEmpty().isSortedAccordingTo(Comparator.reverseOrder());
    }

    @Test(groups = {"ui", "regression", "functional", "positive"})
    @Description("TC-UI-018: Sort catalog alphabetically Name A-Z and Z-A")
    public void testSortByName() {
        HomePage home = new HomePage(getDriver()).open();
        home.filters().sortBy(SortOption.NAME_ASC);
        List<String> ascNames = home.getProductNames();
        assertThat(ascNames).isNotEmpty();

        home.filters().sortBy(SortOption.NAME_DESC);
        List<String> descNames = home.getProductNames();
        assertThat(descNames).isNotEmpty();
        assertThat(ascNames).isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER);
        assertThat(descNames).isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER.reversed());
    }

    @Test(groups = {"ui", "regression", "functional", "positive"})
    @Description("TC-UI-019: Pagination navigates from page 1 to page 2 and updates product list")
    public void testPagination() {
        HomePage home = new HomePage(getDriver()).open();
        assertThat(home.pagination().isDisplayed()).isTrue();
        List<String> page1Names = home.getProductNames();

        home.pagination().goToPage(2);
        assertThat(home.pagination().getCurrentPage()).isEqualTo(2);
        List<String> page2Names = home.getProductNames();
        assertThat(page2Names).isNotEmpty().isNotEqualTo(page1Names);
    }

    @Test(groups = {"ui", "regression", "functional", "positive"})
    @Description("TC-UI-020: Filter catalog by Brand checkbox")
    public void testFilterByBrand() {
        HomePage home = new HomePage(getDriver()).open();
        home.filters().selectBrandByLabel("ForgeFlex Tools");
        List<ProductCardComponent> filtered = home.getProductCards();
        assertThat(filtered).isNotEmpty();
    }

    @Test(groups = {"ui", "regression", "functional", "positive"})
    @Description("TC-UI-021: Filter catalog by Eco-friendly checkbox shows eco products")
    public void testFilterByEcoFriendly() {
        HomePage home = new HomePage(getDriver()).open();
        home.filters().toggleEcoFriendlyFilter();
        List<ProductCardComponent> ecoProducts = home.getProductCards();
        assertThat(ecoProducts).isNotEmpty();
    }

    @Test(groups = {"ui", "regression", "functional", "positive"})
    @Description("TC-UI-022: Category page loads products for Pliers")
    public void testCategoryNavigation() {
        CategoryPage categoryPage = new CategoryPage(getDriver()).open("pliers");
        assertThat(categoryPage.getPageTitleText()).containsIgnoringCase("Pliers");
        assertThat(categoryPage.getProductCards()).isNotEmpty();
    }

    @Test(groups = {"ui", "regression", "functional", "positive"})
    @Description("TC-UI-023: Rentals page displays rental tools")
    public void testRentalsPage() {
        RentalsPage rentalsPage = new RentalsPage(getDriver()).open();
        assertThat(rentalsPage.getPageTitleText()).containsIgnoringCase("Rentals");
        assertThat(rentalsPage.getRentalCards()).isNotEmpty();
    }

    @Test(groups = {"ui", "regression", "functional", "positive"})
    @Description("TC-UI-024: Product Comparison allows adding 2 products and viewing comparison table")
    public void testProductComparison() {
        HomePage home = new HomePage(getDriver()).open();
        ProductDetailPage first = home.openProductByIndex(0);
        first.addToCompare();

        home = new HomePage(getDriver()).open();
        ProductDetailPage second = home.openProductByIndex(1);
        second.addToCompare();

        ComparisonPage comparison = new ComparisonPage(getDriver()).open();
        assertThat(comparison.isTableDisplayed()).isTrue();
        assertThat(comparison.getComparedProductCount()).isEqualTo(2);

        comparison.clearComparison();
        assertThat(comparison.isEmptyStateDisplayed()).isTrue();
    }
}
