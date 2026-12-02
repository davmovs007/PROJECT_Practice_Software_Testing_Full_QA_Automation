package framework.api.models.schemas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * Swagger Schema: ProductResponse
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("description")
    private String description;

    @JsonProperty("price")
    private BigDecimal price;

    @JsonProperty("is_location_offer")
    private Boolean isLocationOffer;

    @JsonProperty("is_rental")
    private Boolean isRental;

    @JsonProperty("in_stock")
    private Boolean inStock;

    @JsonProperty("co2_rating")
    private String co2Rating;

    @JsonProperty("is_eco_friendly")
    private Boolean isEcoFriendly;

    @JsonProperty("brand")
    private BrandResponse brand;

    @JsonProperty("category")
    private CategoryResponse category;

    @JsonProperty("product_image")
    private ImageResponse productImage;

    public ProductResponse() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Boolean getIsLocationOffer() {
        return isLocationOffer;
    }

    public void setIsLocationOffer(Boolean isLocationOffer) {
        this.isLocationOffer = isLocationOffer;
    }

    public Boolean getIsRental() {
        return isRental;
    }

    public void setIsRental(Boolean isRental) {
        this.isRental = isRental;
    }

    public Boolean getInStock() {
        return inStock;
    }

    public void setInStock(Boolean inStock) {
        this.inStock = inStock;
    }

    public String getCo2Rating() {
        return co2Rating;
    }

    public void setCo2Rating(String co2Rating) {
        this.co2Rating = co2Rating;
    }

    public Boolean getIsEcoFriendly() {
        return isEcoFriendly;
    }

    public void setIsEcoFriendly(Boolean isEcoFriendly) {
        this.isEcoFriendly = isEcoFriendly;
    }

    public BrandResponse getBrand() {
        return brand;
    }

    public void setBrand(BrandResponse brand) {
        this.brand = brand;
    }

    public CategoryResponse getCategory() {
        return category;
    }

    public void setCategory(CategoryResponse category) {
        this.category = category;
    }

    public ImageResponse getProductImage() {
        return productImage;
    }

    public void setProductImage(ImageResponse productImage) {
        this.productImage = productImage;
    }
}
