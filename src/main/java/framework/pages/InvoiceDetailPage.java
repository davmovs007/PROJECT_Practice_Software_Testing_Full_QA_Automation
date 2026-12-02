package framework.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for Customer Invoice Detail page ({@code /account/invoices/:id}).
 */
public class InvoiceDetailPage extends BasePage {

    private static final By INVOICE_NUMBER = By.cssSelector("[data-test='invoice-number']");
    private static final By INVOICE_DATE = By.cssSelector("[data-test='invoice-date']");
    private static final By TOTAL = By.cssSelector("[data-test='total']");
    private static final By PAYMENT_METHOD = By.cssSelector("[data-test='payment-method']");
    private static final By DOWNLOAD_INVOICE = By.cssSelector("[data-test='download-invoice']");

    public InvoiceDetailPage(WebDriver driver) {
        super(driver);
    }

    public String getInvoiceNumber() {
        return getAttribute(INVOICE_NUMBER, "value");
    }

    public String getTotal() {
        return getAttribute(TOTAL, "value");
    }

    public String getPaymentMethod() {
        return getAttribute(PAYMENT_METHOD, "value");
    }

    @Step("Check if Download Invoice button is displayed")
    public boolean isDownloadButtonDisplayed() {
        return isDisplayed(DOWNLOAD_INVOICE);
    }
}
