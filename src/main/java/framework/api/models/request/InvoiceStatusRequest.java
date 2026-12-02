package framework.api.models.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Inline Swagger request schema for {@code PUT /invoices/{invoiceId}/status} (InvoiceStatusRequest).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InvoiceStatusRequest {

    @JsonProperty("status")
    private String status;

    @JsonProperty("status_message")
    private String statusMessage;

    public InvoiceStatusRequest() {
    }

    public InvoiceStatusRequest(String status, String statusMessage) {
        this.status = status;
        this.statusMessage = statusMessage;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }
}
