package framework.api.specifications;

import framework.config.FrameworkConfig;
import framework.utils.JsonUtils;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.ObjectMapperConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Factory for Rest Assured {@link RequestSpecification} instances with Jackson mapping and Allure reporting.
 */
public final class RequestSpecFactory {

    private static final RestAssuredConfig REST_ASSURED_CONFIG = RestAssuredConfig.config()
            .objectMapperConfig(new ObjectMapperConfig()
                    .jackson2ObjectMapperFactory((cls, charset) -> JsonUtils.getMapper()));

    private RequestSpecFactory() {
    }

    public static RequestSpecification defaultSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(FrameworkConfig.getApiBaseUrl())
                .setConfig(REST_ASSURED_CONFIG)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addHeader("User-Agent", "PracticeSoftwareTesting-QA-Framework/1.0")
                .addFilter(new AllureRestAssured())
                .build();
    }

    public static RequestSpecification authenticatedSpec(String bearerToken) {
        return new RequestSpecBuilder()
                .addRequestSpecification(defaultSpec())
                .addHeader("Authorization", "Bearer " + bearerToken)
                .build();
    }

    public static RequestSpecification multipartSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(FrameworkConfig.getApiBaseUrl())
                .setConfig(REST_ASSURED_CONFIG)
                .setAccept(ContentType.JSON)
                .addHeader("User-Agent", "PracticeSoftwareTesting-QA-Framework/1.0")
                .addFilter(new AllureRestAssured())
                .build();
    }

    public static RequestSpecification sseSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(FrameworkConfig.getApiBaseUrl())
                .setConfig(REST_ASSURED_CONFIG)
                .setAccept("text/event-stream")
                .addHeader("User-Agent", "PracticeSoftwareTesting-QA-Framework/1.0")
                .addFilter(new AllureRestAssured())
                .build();
    }
}
