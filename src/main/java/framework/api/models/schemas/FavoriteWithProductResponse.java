package framework.api.models.schemas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Swagger Schema: FavoriteWithProductResponse
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class FavoriteWithProductResponse extends FavoriteResponse {

    @JsonProperty("product")
    private ProductResponse product;

    public FavoriteWithProductResponse() {
    }

    public ProductResponse getProduct() {
        return product;
    }

    public void setProduct(ProductResponse product) {
        this.product = product;
    }
}
