package framework.api.models.schemas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Swagger Schema: ContactResponseAuthenticated
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ContactResponseAuthenticated extends ContactResponse {

    @JsonProperty("user_id")
    private String userId;

    public ContactResponseAuthenticated() {
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
