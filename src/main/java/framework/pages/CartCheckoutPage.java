package framework.pages;

import framework.api.models.request.AddressRequest;
import framework.api.models.schemas.BankTransferDetails;
import framework.api.models.schemas.CreditCardDetails;
import framework.api.models.schemas.GiftCardDetails;
import framework.constants.AppRoutes;
import framework.constants.PaymentMethod;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object for the 4-step Cart and Checkout wizard ({@code /checkout}).
 */
public class CartCheckoutPage extends BasePage {

    // Step 1: Cart
    private static final By PRODUCT_TITLES = By.cssSelector("[data-test='product-title']");
    private static final By PRODUCT_QUANTITIES = By.cssSelector("[data-test='product-quantity']");
    private static final By REMOVE_BUTTONS = By.cssSelector("table a.btn.btn-danger");
    private static final By CART_TOTAL = By.cssSelector("[data-test='cart-total']");
    private static final By PROCEED_1 = By.cssSelector("[data-test='proceed-1']");
    private static final By CONTINUE_SHOPPING = By.cssSelector("[data-test='continue-shopping']");
    private static final By EMPTY_CART_MESSAGE = By.cssSelector("app-cart p");

    // Step 2: Sign in / Guest
    private static final By LOGIN_EMAIL = By.cssSelector("[data-test='email']");
    private static final By LOGIN_PASSWORD = By.cssSelector("input[data-test='password']");
    private static final By LOGIN_SUBMIT = By.cssSelector("[data-test='login-submit']");
    private static final By LOGIN_ERROR = By.cssSelector("[data-test='login-error']");
    private static final By PROCEED_2 = By.cssSelector("[data-test='proceed-2']");
    private static final By GUEST_TAB_LINK = By.cssSelector("a[href='#guest-tab']");
    private static final By GUEST_EMAIL = By.cssSelector("[data-test='guest-email']");
    private static final By GUEST_FIRST_NAME = By.cssSelector("[data-test='guest-first-name']");
    private static final By GUEST_LAST_NAME = By.cssSelector("[data-test='guest-last-name']");
    private static final By GUEST_SUBMIT = By.cssSelector("[data-test='guest-submit']");
    private static final By PROCEED_2_GUEST = By.cssSelector("[data-test='proceed-2-guest']");

    // Step 3: Billing Address
    private static final By STREET = By.cssSelector("[data-test='street']");
    private static final By CITY = By.cssSelector("[data-test='city']");
    private static final By STATE = By.cssSelector("[data-test='state']");
    private static final By COUNTRY = By.cssSelector("[data-test='country']");
    private static final By POSTAL_CODE = By.cssSelector("[data-test='postal_code']");
    private static final By HOUSE_NUMBER = By.cssSelector("[data-test='house_number']");
    private static final By PROCEED_3 = By.cssSelector("[data-test='proceed-3']");

    // Step 4: Payment
    private static final By PAYMENT_METHOD = By.cssSelector("[data-test='payment-method']");
    private static final By CREDIT_CARD_NUMBER = By.cssSelector("[data-test='credit_card_number']");
    private static final By EXPIRATION_DATE = By.cssSelector("[data-test='expiration_date']");
    private static final By CVV = By.cssSelector("[data-test='cvv']");
    private static final By CARD_HOLDER_NAME = By.cssSelector("[data-test='card_holder_name']");
    private static final By BANK_NAME = By.cssSelector("[data-test='bank_name']");
    private static final By ACCOUNT_NAME = By.cssSelector("[data-test='account_name']");
    private static final By ACCOUNT_NUMBER = By.cssSelector("[data-test='account_number']");
    private static final By GIFT_CARD_NUMBER = By.cssSelector("[data-test='gift_card_number']");
    private static final By VALIDATION_CODE = By.cssSelector("[data-test='validation_code']");
    private static final By MONTHLY_INSTALLMENTS = By.cssSelector("[data-test='monthly_installments']");
    private static final By FINISH_BUTTON = By.cssSelector("[data-test='finish']");
    private static final By PAYMENT_SUCCESS_MESSAGE = By.cssSelector("[data-test='payment-success-message']");
    private static final By PAYMENT_ERROR_MESSAGE = By.cssSelector("[data-test='payment-error-message']");
    private static final By ORDER_CONFIRMATION = By.id("order-confirmation");

    public CartCheckoutPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Checkout / Cart page")
    public CartCheckoutPage open() {
        navigateTo(AppRoutes.CHECKOUT);
        waitForPageLoad();
        return this;
    }

    public List<String> getCartProductTitles() {
        wait.until(d -> !d.findElements(PRODUCT_TITLES).isEmpty()
                || d.findElements(EMPTY_CART_MESSAGE).stream().anyMatch(WebElement::isDisplayed));
        return getElements(PRODUCT_TITLES).stream()
                .map(el -> el.getText().trim())
                .collect(Collectors.toList());
    }

    public int getFirstItemQuantity() {
        List<WebElement> inputs = getElements(PRODUCT_QUANTITIES);
        if (inputs.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(inputs.get(0).getAttribute("value"));
    }

    @Step("Update first cart item quantity to {quantity}")
    public CartCheckoutPage setFirstItemQuantity(int quantity) {
        String originalTotal = getText(CART_TOTAL);
        WebElement qtyInput = waitForElement(PRODUCT_QUANTITIES);
        String originalQuantity = qtyInput.getAttribute("value");
        qtyInput.clear();
        qtyInput.sendKeys(String.valueOf(quantity), Keys.ENTER);
        qtyInput.sendKeys(Keys.TAB);
        if (!String.valueOf(quantity).equals(originalQuantity)) {
            wait.until(d -> String.valueOf(quantity).equals(
                            d.findElement(PRODUCT_QUANTITIES).getAttribute("value"))
                    && !originalTotal.equals(d.findElement(CART_TOTAL).getText().trim()));
        }
        return this;
    }

    public double getCartTotal() {
        String raw = getText(CART_TOTAL).replaceAll("[^0-9.]", "");
        return raw.isEmpty() ? 0.0 : Double.parseDouble(raw);
    }

    @Step("Remove first item from cart")
    public CartCheckoutPage removeFirstItem() {
        int previousCount = getElements(PRODUCT_TITLES).size();
        click(REMOVE_BUTTONS);
        wait.until(d -> d.findElements(PRODUCT_TITLES).size() < previousCount);
        return this;
    }

    public boolean isCartEmpty() {
        getCartProductTitles();
        return getElements(PRODUCT_TITLES).isEmpty();
    }

    public String getEmptyCartText() {
        return getText(EMPTY_CART_MESSAGE);
    }

    public boolean isProceedToCheckoutDisplayed() {
        return isDisplayed(PROCEED_1);
    }

    @Step("Proceed from Cart step (Step 1)")
    public CartCheckoutPage proceedStep1() {
        waitForElementClickable(PROCEED_1);
        click(PROCEED_1);
        wait.until(d -> !d.findElements(LOGIN_EMAIL).isEmpty()
                || !d.findElements(GUEST_TAB_LINK).isEmpty());
        return this;
    }

    @Step("Click Continue Shopping")
    public HomePage continueShopping() {
        click(CONTINUE_SHOPPING);
        waitForUrlContains(AppRoutes.HOME);
        return new HomePage(driver);
    }

    @Step("Sign in during Checkout step 2")
    public CartCheckoutPage signInAtCheckout(String email, String password) {
        type(LOGIN_EMAIL, email);
        type(LOGIN_PASSWORD, password);
        click(LOGIN_SUBMIT);
        waitForElementClickable(PROCEED_2);
        return this;
    }

    public boolean isCheckoutLoginErrorDisplayed() {
        return waitForDisplayed(LOGIN_ERROR);
    }

    @Step("Proceed from Sign-In step (Step 2)")
    public CartCheckoutPage proceedStep2() {
        click(PROCEED_2);
        waitForElement(STREET);
        return this;
    }

    @Step("Continue as Guest during Checkout step 2")
    public CartCheckoutPage continueAsGuest(String email, String firstName, String lastName) {
        click(GUEST_TAB_LINK);
        type(GUEST_EMAIL, email);
        type(GUEST_FIRST_NAME, firstName);
        type(GUEST_LAST_NAME, lastName);
        click(GUEST_SUBMIT);
        waitForElementClickable(PROCEED_2_GUEST);
        click(PROCEED_2_GUEST);
        waitForElement(STREET);
        return this;
    }

    @Step("Fill billing address in Checkout step 3")
    public CartCheckoutPage fillBillingAddress(AddressRequest address) {
        selectDropdownByValue(COUNTRY, address.getCountry());
        type(POSTAL_CODE, address.getPostalCode());
        typeAndBlur(HOUSE_NUMBER, address.getHouseNumber());
        wait.until(d -> !d.findElement(STREET).getAttribute("value").isBlank()
                && !d.findElement(CITY).getAttribute("value").isBlank()
                && !d.findElement(STATE).getAttribute("value").isBlank());
        type(STREET, address.getStreet());
        type(CITY, address.getCity());
        type(STATE, address.getState());
        type(HOUSE_NUMBER, address.getHouseNumber());
        wait.until(d -> address.getStreet().equals(d.findElement(STREET).getAttribute("value"))
                && address.getCity().equals(d.findElement(CITY).getAttribute("value"))
                && address.getState().equals(d.findElement(STATE).getAttribute("value"))
                && address.getHouseNumber().equals(d.findElement(HOUSE_NUMBER).getAttribute("value"))
                && d.findElement(PROCEED_3).isEnabled());
        return this;
    }

    @Step("Proceed from Billing Address step (Step 3)")
    public CartCheckoutPage proceedStep3() {
        waitForElementClickable(PROCEED_3);
        click(PROCEED_3);
        waitForElement(PAYMENT_METHOD);
        return this;
    }

    public boolean isProceed3Enabled() {
        return waitForElement(PROCEED_3).isEnabled();
    }

    @Step("Select payment method: {method}")
    public CartCheckoutPage selectPaymentMethod(PaymentMethod method) {
        selectDropdownByValue(PAYMENT_METHOD, method.getApiValue());
        return this;
    }

    @Step("Fill Credit Card details")
    public CartCheckoutPage fillCreditCard(CreditCardDetails details) {
        type(CREDIT_CARD_NUMBER, details.getCreditCardNumber());
        type(EXPIRATION_DATE, details.getExpirationDate());
        type(CVV, details.getCvv());
        type(CARD_HOLDER_NAME, details.getCardHolderName());
        return this;
    }

    @Step("Fill Bank Transfer details")
    public CartCheckoutPage fillBankTransfer(BankTransferDetails details) {
        type(BANK_NAME, details.getBankName());
        type(ACCOUNT_NAME, details.getAccountName());
        type(ACCOUNT_NUMBER, details.getAccountNumber());
        return this;
    }

    @Step("Fill Gift Card details")
    public CartCheckoutPage fillGiftCard(GiftCardDetails details) {
        type(GIFT_CARD_NUMBER, details.getGiftCardNumber());
        type(VALIDATION_CODE, details.getValidationCode());
        return this;
    }

    @Step("Select BNPL installments: {months}")
    public CartCheckoutPage selectInstallments(String months) {
        selectDropdownByValue(MONTHLY_INSTALLMENTS, months);
        return this;
    }

    @Step("Confirm payment and place order")
    public CartCheckoutPage confirmPaymentAndOrder() {
        click(FINISH_BUTTON);
        waitForElement(PAYMENT_SUCCESS_MESSAGE);
        // Second click finalizes invoice creation once payment check state is validated
        click(FINISH_BUTTON);
        waitForElement(ORDER_CONFIRMATION);
        return this;
    }

    public boolean isPaymentSuccessDisplayed() {
        return isDisplayed(PAYMENT_SUCCESS_MESSAGE);
    }

    public boolean isPaymentErrorDisplayed() {
        return isDisplayed(PAYMENT_ERROR_MESSAGE);
    }

    public boolean isOrderConfirmationDisplayed() {
        return isDisplayed(ORDER_CONFIRMATION);
    }

    public String getOrderConfirmationText() {
        return getText(ORDER_CONFIRMATION);
    }
}
