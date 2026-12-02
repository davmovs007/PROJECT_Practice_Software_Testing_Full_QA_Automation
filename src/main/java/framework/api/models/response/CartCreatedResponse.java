package framework.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Inline Swagger response schema for {@code POST /carts} (CartCreatedResponse).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CartCreatedResponse {

    @JsonProperty("id")
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
