package framework.assertions;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Reusable UI assertions for navigation, layout, and DOM verification.
 */
public final class UiAssertions {

    private UiAssertions() {
    }

    public static void assertUrlContains(WebDriver driver, String expectedFragment) {
        assertThat(driver.getCurrentUrl())
                .as("Current browser URL")
                .contains(expectedFragment);
    }

    public static void assertNoHorizontalOverflow(WebDriver driver) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Long scrollWidth = (Long) js.executeScript("return document.documentElement.scrollWidth;");
        Long clientWidth = (Long) js.executeScript("return document.documentElement.clientWidth;");
        assertThat(scrollWidth)
                .as("Horizontal overflow check (scrollWidth <= clientWidth)")
                .isLessThanOrEqualTo(clientWidth);
    }
}
