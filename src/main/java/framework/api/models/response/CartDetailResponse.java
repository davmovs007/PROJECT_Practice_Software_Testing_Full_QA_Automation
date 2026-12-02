package framework.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

/**
 * Full cart payload returned by live {@code GET /carts/{cartId}}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CartDetailResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("additional_discount_percentage")
    private BigDecimal additionalDiscountPercentage;

    @JsonProperty("lat")
    private Double lat;

    @JsonProperty("lng")
    private Double lng;

    @JsonProperty("cart_items")
    private List<CartItemDetailResponse> cartItems;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public BigDecimal getAdditionalDiscountPercentage() {
        return additionalDiscountPercentage;
    }

    public void setAdditionalDiscountPercentage(BigDecimal additionalDiscountPercentage) {
        this.additionalDiscountPercentage = additionalDiscountPercentage;
    }

    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
    }

    public Double getLng() {
        return lng;
    }

    public void setLng(Double lng) {
        this.lng = lng;
    }

    public List<CartItemDetailResponse> getCartItems() {
        return cartItems;
    }

    public void setCartItems(List<CartItemDetailResponse> cartItems) {
        this.cartItems = cartItems;
    }
}
