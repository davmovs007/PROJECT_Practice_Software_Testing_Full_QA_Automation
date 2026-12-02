package framework.utils;

import framework.api.models.request.AddressRequest;
import framework.api.models.request.GuestInvoiceRequest;
import framework.api.models.schemas.BankTransferDetails;
import framework.api.models.schemas.BrandRequest;
import framework.api.models.schemas.BuyNowPayLaterDetails;
import framework.api.models.schemas.CashOnDeliveryDetails;
import framework.api.models.schemas.CategoryRequest;
import framework.api.models.schemas.ContactRequest;
import framework.api.models.schemas.CreditCardDetails;
import framework.api.models.schemas.GiftCardDetails;
import framework.api.models.schemas.InvoiceRequest;
import framework.api.models.schemas.UserRequest;
import framework.constants.PaymentMethod;
import net.datafaker.Faker;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

/**
 * Centralized synthetic test data generator powered by Datafaker.
 * Never produces real personal data or hardcoded private secrets.
 */
public final class TestDataGenerator {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    private TestDataGenerator() {
    }

    public static String uniqueEmail() {
        String shortUuid = UUID.randomUUID().toString().substring(0, 8);
        return "qa.auto." + shortUuid + "." + System.currentTimeMillis() + "@example.com";
    }

    public static String validPassword() {
        // Satisfies: >= 8 chars, upper, lower, number, symbol
        return "QaAuto@" + FAKER.number().digits(4) + "!";
    }

    public static String invalidShortPassword() {
        return "Qa@1a";
    }

    public static String invalidNoUpperPassword() {
        return "qaauto@1234";
    }

    public static String invalidNoNumberPassword() {
        return "QaAuto@Test!";
    }

    public static String invalidNoSymbolPassword() {
        return "QaAuto1234";
    }

    public static String validDob() {
        // Guaranteed between 20 and 60 years old (API requires 18..75 years ago)
        int yearsAgo = FAKER.number().numberBetween(20, 60);
        return LocalDate.now().minusYears(yearsAgo).format(ISO_DATE);
    }

    public static AddressRequest validNlAddress() {
        AddressRequest address = new AddressRequest();
        address.setStreet("Teststraat");
        address.setHouseNumber(String.valueOf(FAKER.number().numberBetween(1, 250)));
        address.setCity("Amsterdam");
        address.setState("Noord-Holland");
        address.setCountry("NL");
        address.setPostalCode("1012AB");
        return address;
    }

    public static UserRequest validUserRequest() {
        UserRequest user = new UserRequest();
        user.setFirstName(sanitizeAlpha(FAKER.name().firstName(), 2, 20));
        user.setLastName(sanitizeAlpha(FAKER.name().lastName(), 2, 18));
        user.setEmail(uniqueEmail());
        user.setPassword(validPassword());
        user.setPhone("06" + FAKER.number().digits(8));
        user.setDob(validDob());
        user.setAddress(validNlAddress());
        return user;
    }

    public static ContactRequest validContactRequest() {
        ContactRequest contact = new ContactRequest();
        contact.setName(sanitizeAlpha(FAKER.name().firstName(), 2, 20) + " " + sanitizeAlpha(FAKER.name().lastName(), 2, 20));
        contact.setEmail(uniqueEmail());
        contact.setSubject("website");
        contact.setMessage("Automated quality verification message regarding toolshop functionality: "
                + FAKER.lorem().sentence(8));
        return contact;
    }

    public static BrandRequest validBrandRequest() {
        String suffix = UUID.randomUUID().toString().substring(0, 6);
        String name = "QA Brand " + suffix;
        String slug = "qa-brand-" + suffix.toLowerCase();
        return new BrandRequest(name, slug);
    }

    public static CategoryRequest validCategoryRequest(String parentId) {
        String suffix = UUID.randomUUID().toString().substring(0, 6);
        String name = "QA Category " + suffix;
        String slug = "qa-category-" + suffix.toLowerCase();
        return new CategoryRequest(name, slug, parentId);
    }

    public static InvoiceRequest validCashOnDeliveryInvoice(String cartId) {
        InvoiceRequest req = new InvoiceRequest();
        req.setCartId(cartId);
        applyBillingAddress(req, validBillingAddress());
        req.setPaymentMethod(PaymentMethod.CASH_ON_DELIVERY.getApiValue());
        req.setPaymentDetails(new CashOnDeliveryDetails());
        return req;
    }

    public static GuestInvoiceRequest validGuestInvoice(String cartId) {
        GuestInvoiceRequest req = new GuestInvoiceRequest();
        req.setCartId(cartId);
        applyBillingAddress(req, validBillingAddress());
        req.setPaymentMethod(PaymentMethod.CASH_ON_DELIVERY.getApiValue());
        req.setPaymentDetails(new CashOnDeliveryDetails());
        req.setGuestEmail(uniqueEmail());
        req.setGuestFirstName("Guest");
        req.setGuestLastName("Shopper");
        return req;
    }

    public static InvoiceRequest invalidCashOnDeliveryInvoice(String cartId, String scenario) {
        InvoiceRequest req = validCashOnDeliveryInvoice(cartId);
        applyBillingAddress(req, billingAddressForScenario(scenario));
        return req;
    }

    public static GuestInvoiceRequest invalidGuestInvoice(String cartId, String scenario) {
        GuestInvoiceRequest req = validGuestInvoice(cartId);
        applyBillingAddress(req, billingAddressForScenario(scenario));
        return req;
    }

    public static AddressRequest validBillingAddress() {
        return new AddressRequest("Lesingel", "12", "Steensel", "Noord-Holland", "NL", "1012AB");
    }

    public static CreditCardDetails validCreditCardDetails() {
        // Synthetic placeholder format matching UI placeholder (e.g. 1234-1234-1234-1234)
        return new CreditCardDetails("1234-1234-1234-1234", "12/2028", "123", "QA Automation");
    }

    public static BankTransferDetails validBankTransferDetails() {
        return new BankTransferDetails("QA Test Bank", "QA Automation", "1234567890");
    }

    public static GiftCardDetails validGiftCardDetails() {
        return new GiftCardDetails(FAKER.number().digits(16), FAKER.number().digits(4));
    }

    public static GiftCardDetails giftCardDetailsWithNumberLength(int length) {
        return new GiftCardDetails(FAKER.number().digits(length), FAKER.number().digits(4));
    }

    public static GiftCardDetails giftCardDetailsWithCodeLength(int length) {
        return new GiftCardDetails(FAKER.number().digits(16), FAKER.number().digits(length));
    }

    public static GiftCardDetails giftCardDetailsWithInvalidNumberCharacters() {
        return new GiftCardDetails("12345678901234A6", "1234");
    }

    public static GiftCardDetails giftCardDetailsWithInvalidCodeCharacters() {
        return new GiftCardDetails("1234567890123456", "12A4");
    }

    public static BuyNowPayLaterDetails validBnplDetails() {
        return new BuyNowPayLaterDetails("3");
    }

    public static String randomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        while (sb.length() < length) {
            sb.append("abcdefghij");
        }
        return sb.substring(0, length);
    }

    private static String sanitizeAlpha(String raw, int minLen, int maxLen) {
        String cleaned = raw.replaceAll("[^A-Za-z]", "");
        if (cleaned.length() < minLen) {
            cleaned = cleaned + "Tester";
        }
        return cleaned.length() > maxLen ? cleaned.substring(0, maxLen) : cleaned;
    }

    private static AddressRequest billingAddressForScenario(String scenario) {
        AddressRequest address = validBillingAddress();
        switch (scenario) {
            case "missing-city" -> address.setCity(null);
            case "missing-state" -> address.setState(null);
            case "missing-postal-code" -> address.setPostalCode(null);
            case "missing-country" -> address.setCountry(null);
            case "invalid-postal-code" -> address.setPostalCode("INVALID");
            case "inconsistent-location" -> address.setCity("Paris");
            case "empty-values" -> {
                address.setStreet("");
                address.setCity("");
                address.setState("");
                address.setPostalCode("");
                address.setCountry("");
            }
            default -> throw new IllegalArgumentException("Unknown billing address scenario: " + scenario);
        }
        return address;
    }

    private static void applyBillingAddress(InvoiceRequest request, AddressRequest address) {
        request.setBillingStreet(address.getStreet() == null
                ? null
                : (address.getHouseNumber() == null || address.getHouseNumber().isBlank()
                        ? address.getStreet()
                        : address.getStreet() + " " + address.getHouseNumber()));
        request.setBillingCity(address.getCity());
        request.setBillingState(address.getState());
        request.setBillingCountry(address.getCountry());
        request.setBillingPostalCode(address.getPostalCode());
    }
}
