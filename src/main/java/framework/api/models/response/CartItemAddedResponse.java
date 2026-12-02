package framework.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Inline Swagger response schema for {@code POST /carts/{id}} (CartItemAddedResponse).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CartItemAddedResponse {

    @JsonProperty("result")
    private String result;

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }
}
