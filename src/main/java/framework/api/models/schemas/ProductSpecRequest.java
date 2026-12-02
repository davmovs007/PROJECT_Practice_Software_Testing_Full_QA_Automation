package framework.api.models.schemas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Swagger Schema: ProductSpecRequest (required: product_id, spec_name, spec_value; nullable: spec_unit)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductSpecRequest {

    @JsonProperty(value = "product_id", required = true)
    private String productId;

    @JsonProperty(value = "spec_name", required = true)
    private String specName;

    @JsonProperty(value = "spec_value", required = true)
    private String specValue;

    @JsonProperty("spec_unit")
    private String specUnit;

    public ProductSpecRequest() {
    }

    public ProductSpecRequest(String productId, String specName, String specValue, String specUnit) {
        this.productId = productId;
        this.specName = specName;
        this.specValue = specValue;
        this.specUnit = specUnit;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getSpecName() {
        return specName;
    }

    public void setSpecName(String specName) {
        this.specName = specName;
    }

    public String getSpecValue() {
        return specValue;
    }

    public void setSpecValue(String specValue) {
        this.specValue = specValue;
    }

    public String getSpecUnit() {
        return specUnit;
    }

    public void setSpecUnit(String specUnit) {
        this.specUnit = specUnit;
    }
}
