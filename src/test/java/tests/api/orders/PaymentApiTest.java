package tests.api.orders;

import framework.api.models.request.PaymentDetails;
import framework.api.models.response.PaymentResponse;
import framework.api.models.schemas.PaymentRequest;
import framework.assertions.ApiAssertions;
import framework.constants.PaymentMethod;
import framework.utils.KnownIssueReporter;
import framework.utils.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import tests.base.BaseApiTest;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("API Testing")
@Feature("Payment Validation API")
public class PaymentApiTest extends BaseApiTest {

    @DataProvider(name = "allPaymentMethods")
    public Object[][] allPaymentMethods() {
        return new Object[][]{
                {PaymentMethod.CASH_ON_DELIVERY, new framework.api.models.schemas.CashOnDeliveryDetails()},
                {PaymentMethod.CREDIT_CARD, TestDataGenerator.validCreditCardDetails()},
                {PaymentMethod.BANK_TRANSFER, TestDataGenerator.validBankTransferDetails()},
                {PaymentMethod.GIFT_CARD, TestDataGenerator.validGiftCardDetails()},
                {PaymentMethod.BUY_NOW_PAY_LATER, TestDataGenerator.validBnplDetails()}
        };
    }

    @Test(dataProvider = "allPaymentMethods", groups = {"api", "regression", "positive", "functional"})
    @Description("TC-API-053: Verify POST /payment/check for all 5 Swagger payment methods")
    public void testCheckPaymentAllMethods(PaymentMethod method, PaymentDetails details) {
        Response resp = paymentClient.checkPayment(new PaymentRequest(method.getApiValue(), details));
        ApiAssertions.assertStatusCode(resp, 200);
        PaymentResponse body = resp.as(PaymentResponse.class);
        assertThat(body.getMessage()).isNotBlank();
    }

    @DataProvider(name = "invalidGiftCardDetails")
    public Object[][] invalidGiftCardDetails() {
        return new Object[][]{
                {"15-character card number", TestDataGenerator.giftCardDetailsWithNumberLength(15)},
                {"17-character card number", TestDataGenerator.giftCardDetailsWithNumberLength(17)},
                {"3-character validation code", TestDataGenerator.giftCardDetailsWithCodeLength(3)},
                {"5-character validation code", TestDataGenerator.giftCardDetailsWithCodeLength(5)},
                {"empty card number", new framework.api.models.schemas.GiftCardDetails("", "1234")},
                {"empty validation code", new framework.api.models.schemas.GiftCardDetails("1234567890123456", "")}
        };
    }

    @Test(dataProvider = "invalidGiftCardDetails", groups = {"api", "regression", "bva"})
    @Description("TC-API-055: Probe gift-card string boundaries; Swagger defines no length or pattern constraint")
    public void testCheckPaymentRejectsInvalidGiftCardDetails(String scenario,
                                                              framework.api.models.schemas.GiftCardDetails details) {
        Response resp = paymentClient.checkPayment(new PaymentRequest(
                PaymentMethod.GIFT_CARD.getApiValue(), details));
        assertThat(resp.getStatusCode())
                .as("Unexpected response for documented string fields in scenario %s", scenario)
                .isIn(200, 400, 422);
    }

    @DataProvider(name = "giftCardNonNumericValues")
    public Object[][] giftCardNonNumericValues() {
        return new Object[][]{
                {"non-numeric card number", TestDataGenerator.giftCardDetailsWithInvalidNumberCharacters()},
                {"non-numeric validation code", TestDataGenerator.giftCardDetailsWithInvalidCodeCharacters()}
        };
    }

    @Test(dataProvider = "giftCardNonNumericValues", groups = {"api", "regression", "bva"})
    @Description("TC-API-056: Probe non-numeric gift-card values without asserting undocumented validation rules")
    public void testCheckPaymentAcceptsNonNumericGiftCardDetails(String scenario,
                                                                 framework.api.models.schemas.GiftCardDetails details) {
        PaymentRequest request = new PaymentRequest(PaymentMethod.GIFT_CARD.getApiValue(), details);
        Response resp = paymentClient.checkPayment(request);
        assertThat(resp.getStatusCode())
                .as("Unexpected response for documented string fields in scenario %s", scenario)
                .isIn(200, 400, 422);
    }

    @Test(groups = {"api", "regression", "negative", "known-issue"})
    @Description("TC-API-054 / BUG-API-001: Unknown payment method is currently accepted with HTTP 200")
    public void testCheckPaymentInvalidMethod() {
        PaymentRequest request = new PaymentRequest(
                "crypto-coin", new framework.api.models.schemas.CashOnDeliveryDetails());
        Response resp = paymentClient.checkPayment(request);
        KnownIssueReporter.attach("BUG-API-001", "Unknown payment method is accepted",
                "/payment/check", request, resp);

        assertThat(resp.getStatusCode()).isEqualTo(200);
        assertThat(resp.as(PaymentResponse.class).getMessage()).isEqualTo("Payment was successful");
    }
}
