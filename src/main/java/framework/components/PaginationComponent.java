package framework.components;

import framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Reusable pagination component for catalog, invoices, and messages lists.
 */
public class PaginationComponent extends BasePage {

    private static final By PAGINATION_CONTAINER = By.cssSelector("app-pagination ul.pagination");
    private static final By ACTIVE_PAGE = By.cssSelector("app-pagination li.page-item.active button.page-link");
    private static final By PAGE_LINKS = By.cssSelector("app-pagination button.page-link[aria-label^='Page-']");
    private static final By NEXT_BUTTON = By.cssSelector("app-pagination a[aria-label='Next']");
    private static final By PREV_BUTTON = By.cssSelector("app-pagination a[aria-label='Previous']");

    public PaginationComponent(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return super.isDisplayed(PAGINATION_CONTAINER);
    }

    public int getCurrentPage() {
        String text = getText(ACTIVE_PAGE);
        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }

    public void goToPage(int pageNumber) {
        List<WebElement> links = getElements(PAGE_LINKS);
        for (WebElement link : links) {
            if (link.getAttribute("aria-label").equals("Page-" + pageNumber)) {
                scrollElementIntoView(link);
                link.click();
                waitForNetworkIdle();
                return;
            }
        }
        throw new IllegalArgumentException("Page number not found in pagination: " + pageNumber);
    }

    public void clickNext() {
        click(NEXT_BUTTON);
        waitForNetworkIdle();
    }

    public void clickPrevious() {
        click(PREV_BUTTON);
        waitForNetworkIdle();
    }
}
