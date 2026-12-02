package framework.api.models.schemas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import framework.api.models.request.PaymentDetails;

/**
 * Swagger Schema: BuyNowPayLaterDetails
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BuyNowPayLaterDetails implements PaymentDetails {

    @JsonProperty("monthly_installments")
    private String monthlyInstallments;

    public BuyNowPayLaterDetails() {
    }

    public BuyNowPayLaterDetails(String monthlyInstallments) {
        this.monthlyInstallments = monthlyInstallments;
    }

    public String getMonthlyInstallments() {
        return monthlyInstallments;
    }

    public void setMonthlyInstallments(String monthlyInstallments) {
        this.monthlyInstallments = monthlyInstallments;
    }
}
