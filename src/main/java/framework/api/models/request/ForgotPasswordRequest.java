package framework.api.models.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Inline Swagger request schema for {@code POST /users/forgot-password} (ForgotPasswordRequest).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ForgotPasswordRequest {

    @JsonProperty("email")
    private String email;

    public ForgotPasswordRequest() {
    }

    public ForgotPasswordRequest(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
