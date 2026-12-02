package framework.api.models.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Inline Swagger request schema for {@code PUT /messages/{messageId}/status} (ContactStatusRequest).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ContactStatusRequest {

    @JsonProperty("status")
    private String status;

    public ContactStatusRequest() {
    }

    public ContactStatusRequest(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
