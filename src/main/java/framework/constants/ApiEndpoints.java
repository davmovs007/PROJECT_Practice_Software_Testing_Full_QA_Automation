package framework.constants;

/**
 * Verified Swagger API endpoint paths for Practice Software Testing API.
 */
public final class ApiEndpoints {

    private ApiEndpoints() {
    }

    // Brands
    public static final String BRANDS = "/brands";
    public static final String BRAND_BY_ID = "/brands/{brandId}";
    public static final String BRANDS_SEARCH = "/brands/search";

    // Carts
    public static final String CARTS = "/carts";
    public static final String CART_BY_ID = "/carts/{cartId}";
    public static final String CART_ADD_ITEM = "/carts/{id}";
    public static final String CART_UPDATE_QUANTITY = "/carts/{cartId}/product/quantity";
    public static final String CART_DELETE_PRODUCT = "/carts/{cartId}/product/{productId}";

    // Categories
    public static final String CATEGORIES = "/categories";
    public static final String CATEGORIES_TREE = "/categories/tree";
    public static final String CATEGORY_TREE_BY_ID = "/categories/tree/{categoryId}";
    public static final String CATEGORY_BY_ID = "/categories/{categoryId}";
    public static final String CATEGORIES_SEARCH = "/categories/search";

    // Contact Messages
    public static final String MESSAGES = "/messages";
    public static final String MESSAGE_BY_ID = "/messages/{messageId}";
    public static final String MESSAGE_ATTACH_FILE = "/messages/{messageId}/attach-file";
    public static final String MESSAGE_REPLY = "/messages/{messageId}/reply";
    public static final String MESSAGE_STATUS = "/messages/{messageId}/status";

    // Favorites
    public static final String FAVORITES = "/favorites";
    public static final String FAVORITE_BY_ID = "/favorites/{favoriteId}";

    // Images
    public static final String IMAGES = "/images";

    // Invoices
    public static final String INVOICES = "/invoices";
    public static final String INVOICES_GUEST = "/invoices/guest";
    public static final String INVOICE_BY_ID = "/invoices/{invoiceId}";
    public static final String INVOICE_STATUS = "/invoices/{invoiceId}/status";
    public static final String INVOICE_DOWNLOAD_PDF = "/invoices/{invoice_number}/download-pdf";
    public static final String INVOICE_DOWNLOAD_PDF_STATUS = "/invoices/{invoice_number}/download-pdf-status";
    public static final String INVOICES_SEARCH = "/invoices/search";

    // Payment & Postcode
    public static final String PAYMENT_CHECK = "/payment/check";
    public static final String POSTCODE_LOOKUP = "/postcode-lookup";

    // Products & Specs
    public static final String PRODUCTS = "/products";
    public static final String PRODUCT_BY_ID = "/products/{productId}";
    public static final String PRODUCT_RELATED = "/products/{productId}/related";
    public static final String PRODUCTS_SEARCH = "/products/search";
    public static final String PRODUCT_SPECS = "/products/{productId}/specs";
    public static final String PRODUCT_SPEC_BY_ID = "/products/{productId}/specs/{specId}";
    public static final String PRODUCT_SPEC_NAMES = "/product-specs/names";

    // Reports
    public static final String REPORTS_TOTAL_SALES_PER_COUNTRY = "/reports/total-sales-per-country";
    public static final String REPORTS_TOP10_PURCHASED_PRODUCTS = "/reports/top10-purchased-products";
    public static final String REPORTS_TOP10_BEST_SELLING_CATEGORIES = "/reports/top10-best-selling-categories";
    public static final String REPORTS_TOTAL_SALES_OF_YEARS = "/reports/total-sales-of-years";
    public static final String REPORTS_AVG_SALES_PER_MONTH = "/reports/average-sales-per-month";
    public static final String REPORTS_AVG_SALES_PER_WEEK = "/reports/average-sales-per-week";
    public static final String REPORTS_CUSTOMERS_BY_COUNTRY = "/reports/customers-by-country";

    // Stream
    public static final String SALES_STREAM = "/sales-stream";

    // TOTP
    public static final String TOTP_SETUP = "/totp/setup";
    public static final String TOTP_VERIFY = "/totp/verify";

    // Users & Authentication
    public static final String USERS = "/users";
    public static final String USERS_REGISTER = "/users/register";
    public static final String USERS_LOGIN = "/users/login";
    public static final String USERS_FORGOT_PASSWORD = "/users/forgot-password";
    public static final String USERS_CHANGE_PASSWORD = "/users/change-password";
    public static final String USERS_ME = "/users/me";
    public static final String USERS_LOGOUT = "/users/logout";
    public static final String USERS_REFRESH = "/users/refresh";
    public static final String USER_BY_ID = "/users/{userId}";
    public static final String USERS_SEARCH = "/users/search";
}
