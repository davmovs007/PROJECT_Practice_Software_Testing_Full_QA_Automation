package framework.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Inline Swagger response schema for TOTP error responses (TOTPErrorResponse).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TotpErrorResponse {

    @JsonProperty("error")
    private String error;

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
