package framework.api.models.schemas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import framework.api.models.request.PaymentDetails;

/**
 * Swagger Schema: GiftCardDetails
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class GiftCardDetails implements PaymentDetails {

    @JsonProperty("gift_card_number")
    private String giftCardNumber;

    @JsonProperty("validation_code")
    private String validationCode;

    public GiftCardDetails() {
    }

    public GiftCardDetails(String giftCardNumber, String validationCode) {
        this.giftCardNumber = giftCardNumber;
        this.validationCode = validationCode;
    }

    public String getGiftCardNumber() {
        return giftCardNumber;
    }

    public void setGiftCardNumber(String giftCardNumber) {
        this.giftCardNumber = giftCardNumber;
    }

    public String getValidationCode() {
        return validationCode;
    }

    public void setValidationCode(String validationCode) {
        this.validationCode = validationCode;
    }
}
