package framework.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Response item returned by {@code GET /product-specs/names}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductSpecNameResponse {

    @JsonProperty("name")
    private String name;

    @JsonProperty("values")
    private List<String> values;

    @JsonProperty("unit")
    private String unit;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getValues() {
        return values;
    }

    public void setValues(List<String> values) {
        this.values = values;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }
}
