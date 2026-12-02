package framework.constants;

/**
 * Supported payment methods defined in Swagger InvoiceRequest/PaymentRequest enums.
 */
public enum PaymentMethod {
    BANK_TRANSFER("bank-transfer"),
    CASH_ON_DELIVERY("cash-on-delivery"),
    CREDIT_CARD("credit-card"),
    BUY_NOW_PAY_LATER("buy-now-pay-later"),
    GIFT_CARD("gift-card");

    private final String apiValue;

    PaymentMethod(String apiValue) {
        this.apiValue = apiValue;
    }

    public String getApiValue() {
        return apiValue;
    }
}
