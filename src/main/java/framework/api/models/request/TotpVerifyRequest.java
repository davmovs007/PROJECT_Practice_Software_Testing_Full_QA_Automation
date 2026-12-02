package framework.api.models.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Inline Swagger request schema for {@code POST /totp/verify} (TOTPVerifyRequest).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TotpVerifyRequest {

    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("totp")
    private String totp;

    public TotpVerifyRequest() {
    }

    public TotpVerifyRequest(String accessToken, String totp) {
        this.accessToken = accessToken;
        this.totp = totp;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTotp() {
        return totp;
    }

    public void setTotp(String totp) {
        this.totp = totp;
    }
}
