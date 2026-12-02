package framework.api.models.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import framework.api.models.schemas.InvoiceRequest;

/**
 * Inline Swagger request schema for {@code POST /invoices/guest} (allOf InvoiceRequest + guest fields).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GuestInvoiceRequest extends InvoiceRequest {

    @JsonProperty("guest_email")
    private String guestEmail;

    @JsonProperty("guest_first_name")
    private String guestFirstName;

    @JsonProperty("guest_last_name")
    private String guestLastName;

    public GuestInvoiceRequest() {
    }

    public String getGuestEmail() {
        return guestEmail;
    }

    public void setGuestEmail(String guestEmail) {
        this.guestEmail = guestEmail;
    }

    public String getGuestFirstName() {
        return guestFirstName;
    }

    public void setGuestFirstName(String guestFirstName) {
        this.guestFirstName = guestFirstName;
    }

    public String getGuestLastName() {
        return guestLastName;
    }

    public void setGuestLastName(String guestLastName) {
        this.guestLastName = guestLastName;
    }
}
