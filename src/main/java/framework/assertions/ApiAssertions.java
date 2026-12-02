package framework.assertions;

import framework.config.FrameworkConfig;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Reusable Rest Assured & AssertJ assertions for API testing.
 */
public final class ApiAssertions {

    private ApiAssertions() {
    }

    public static void assertStatusCode(Response response, int expectedStatus) {
        assertThat(response.getStatusCode())
                .as("HTTP status code for response body: %s", response.getBody().asString())
                .isEqualTo(expectedStatus);
    }

    public static void assertJsonContentType(Response response) {
        assertThat(response.getContentType())
                .as("Content-Type header")
                .containsIgnoringCase("application/json");
    }

    public static void assertResponseTimeWithinSla(Response response) {
        assertResponseTimeWithin(response, FrameworkConfig.getMaxApiResponseTimeMs());
    }

    public static void assertResponseTimeWithin(Response response, long maxMillis) {
        long timeMs = response.getTimeIn(TimeUnit.MILLISECONDS);
        assertThat(timeMs)
                .as("API response time (ms)")
                .isLessThanOrEqualTo(maxMillis);
    }

    public static void assertMatchesSchema(Response response, String schemaClasspathPath) {
        response.then().assertThat().body(JsonSchemaValidator.matchesJsonSchemaInClasspath(schemaClasspathPath));
    }

    public static void assertHeaderPresent(Response response, String headerName) {
        assertThat(response.getHeader(headerName))
                .as("Response header '%s'", headerName)
                .isNotNull()
                .isNotBlank();
    }
}
