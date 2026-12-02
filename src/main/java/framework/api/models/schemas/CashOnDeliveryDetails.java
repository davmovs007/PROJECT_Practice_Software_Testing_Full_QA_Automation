package framework.api.models.schemas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import framework.api.models.request.PaymentDetails;

/**
 * Swagger Schema: CashOnDeliveryDetails
 * Placeholder object for Cash on Delivery payment method.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CashOnDeliveryDetails implements PaymentDetails {

    public CashOnDeliveryDetails() {
    }
}
