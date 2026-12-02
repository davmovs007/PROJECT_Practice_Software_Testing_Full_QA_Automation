package framework.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Inline Swagger response schema for {@code POST /totp/setup} (TOTPSetupResponse).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TotpSetupResponse {

    @JsonProperty("secret")
    private String secret;

    @JsonProperty("qrCodeUrl")
    private String qrCodeUrl;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public String getQrCodeUrl() {
        return qrCodeUrl;
    }

    public void setQrCodeUrl(String qrCodeUrl) {
        this.qrCodeUrl = qrCodeUrl;
    }
}
