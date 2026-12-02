package framework.api.models.schemas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Swagger Schema: CartItemResponse
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CartItemResponse {

    @JsonProperty("id")
    private String id;

    public CartItemResponse() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
