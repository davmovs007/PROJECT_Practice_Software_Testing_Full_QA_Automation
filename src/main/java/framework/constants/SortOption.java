package framework.constants;

/**
 * Sort options supported by both UI sort dropdown and GET /products?sort=...
 */
public enum SortOption {
    NONE(""),
    NAME_ASC("name,asc"),
    NAME_DESC("name,desc"),
    PRICE_DESC("price,desc"),
    PRICE_ASC("price,asc"),
    CO2_RATING_ASC("co2_rating,asc"),
    CO2_RATING_DESC("co2_rating,desc");

    private final String value;

    SortOption(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
