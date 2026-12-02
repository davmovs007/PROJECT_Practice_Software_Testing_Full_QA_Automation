package framework.api.models.schemas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import framework.api.models.request.PaymentDetails;

/**
 * Swagger Schema: InvoiceRequest (all 8 fields are required in Swagger)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvoiceRequest {

    @JsonProperty(value = "billing_street", required = true)
    private String billingStreet;

    @JsonProperty(value = "billing_city", required = true)
    private String billingCity;

    @JsonProperty(value = "billing_state", required = true)
    private String billingState;

    @JsonProperty(value = "billing_country", required = true)
    private String billingCountry;

    @JsonProperty(value = "billing_postal_code", required = true)
    private String billingPostalCode;

    @JsonProperty(value = "payment_method", required = true)
    private String paymentMethod;

    @JsonProperty(value = "cart_id", required = true)
    private String cartId;

    @JsonProperty(value = "payment_details", required = true)
    private PaymentDetails paymentDetails;

    public InvoiceRequest() {
    }

    public String getBillingStreet() {
        return billingStreet;
    }

    public void setBillingStreet(String billingStreet) {
        this.billingStreet = billingStreet;
    }

    public String getBillingCity() {
        return billingCity;
    }

    public void setBillingCity(String billingCity) {
        this.billingCity = billingCity;
    }

    public String getBillingState() {
        return billingState;
    }

    public void setBillingState(String billingState) {
        this.billingState = billingState;
    }

    public String getBillingCountry() {
        return billingCountry;
    }

    public void setBillingCountry(String billingCountry) {
        this.billingCountry = billingCountry;
    }

    public String getBillingPostalCode() {
        return billingPostalCode;
    }

    public void setBillingPostalCode(String billingPostalCode) {
        this.billingPostalCode = billingPostalCode;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getCartId() {
        return cartId;
    }

    public void setCartId(String cartId) {
        this.cartId = cartId;
    }

    public PaymentDetails getPaymentDetails() {
        return paymentDetails;
    }

    public void setPaymentDetails(PaymentDetails paymentDetails) {
        this.paymentDetails = paymentDetails;
    }
}
