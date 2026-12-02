package framework.api.models.schemas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Swagger Schema: CartResponse
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CartResponse {

    @JsonProperty("id")
    private String id;

    public CartResponse() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
