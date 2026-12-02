package framework.pages;

import framework.constants.AppRoutes;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object for Customer Invoices List page ({@code /account/invoices}).
 */
public class InvoicesPage extends BasePage {

    private static final By PAGE_TITLE = By.cssSelector("[data-test='page-title']");
    private static final By INVOICE_ROWS = By.cssSelector("table tbody tr");
    private static final By INVOICE_LINKS = By.cssSelector("table tbody tr td:first-child");

    public InvoicesPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Invoices page")
    public InvoicesPage open() {
        navigateTo(AppRoutes.ACCOUNT_INVOICES);
        waitForElement(PAGE_TITLE);
        return this;
    }

    public int getInvoiceCount() {
        wait.until(d -> !d.findElements(INVOICE_ROWS).isEmpty());
        return getElements(INVOICE_ROWS).size();
    }

    public List<String> getInvoiceNumbers() {
        return getElements(INVOICE_LINKS).stream()
                .map(el -> el.getText().trim())
                .collect(Collectors.toList());
    }

    public InvoiceDetailPage openFirstInvoice() {
        List<WebElement> rows = getElements(By.cssSelector("table tbody tr a.btn"));
        rows.get(0).click();
        waitForUrlContains("/account/invoices/");
        return new InvoiceDetailPage(driver);
    }
}
