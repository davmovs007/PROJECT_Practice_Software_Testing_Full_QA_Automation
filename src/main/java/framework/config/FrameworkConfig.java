package framework.config;

/**
 * Typed accessors for framework-wide configuration values.
 */
public final class FrameworkConfig {

    private FrameworkConfig() {
    }

    public static String getUiBaseUrl() {
        return ConfigManager.get("ui.base.url", "https://practicesoftwaretesting.com");
    }

    public static String getApiBaseUrl() {
        return ConfigManager.get("api.base.url", "https://api.practicesoftwaretesting.com");
    }

    public static String getBrowser() {
        return ConfigManager.get("browser", "chrome").toLowerCase();
    }

    public static boolean isHeadless() {
        return ConfigManager.getBoolean("headless", true);
    }

    public static String getDriverManagerType() {
        return ConfigManager.get("driver.manager", "selenium").toLowerCase();
    }

    public static int getExplicitWaitSeconds() {
        return ConfigManager.getInt("explicit.wait.seconds", 15);
    }

    public static int getPageLoadTimeoutSeconds() {
        return ConfigManager.getInt("page.load.timeout.seconds", 30);
    }

    public static int getScriptTimeoutSeconds() {
        return ConfigManager.getInt("script.timeout.seconds", 20);
    }

    public static long getMaxApiResponseTimeMs() {
        return ConfigManager.getLong("max.api.response.time.ms", 5000L);
    }

    public static long getMaxPageLoadTimeMs() {
        return ConfigManager.getLong("max.page.load.time.ms", 10000L);
    }

    public static String getDemoCustomerEmail() {
        return ConfigManager.get("demo.customer.email", "customer@practicesoftwaretesting.com");
    }
}
