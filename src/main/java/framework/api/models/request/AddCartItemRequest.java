package framework.api.models.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Inline Swagger request payload for {@code POST /carts/{id}} and {@code PUT /carts/{cartId}/product/quantity}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AddCartItemRequest {

    @JsonProperty(value = "product_id", required = true)
    private String productId;

    @JsonProperty(value = "quantity", required = true)
    private Integer quantity;

    public AddCartItemRequest() {
    }

    public AddCartItemRequest(String productId, Integer quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
