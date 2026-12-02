package framework.utils;

import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Attaches structured evidence when a test reproduces a known product defect.
 */
public final class KnownIssueReporter {

    private static final Logger LOG = LoggerFactory.getLogger(KnownIssueReporter.class);

    private KnownIssueReporter() {
    }

    public static void attach(String bugId, String title, String endpoint, Object request, Response response) {
        Map<String, Object> issue = new LinkedHashMap<>();
        issue.put("bug_id", bugId);
        issue.put("title", title);
        issue.put("module", "API");
        issue.put("endpoint", endpoint);
        issue.put("severity", "Medium");
        issue.put("priority", "High");
        issue.put("preconditions", "API is available; request contains the documented invalid value.");
        issue.put("steps_to_reproduce", "Submit the attached request to " + endpoint + ".");
        issue.put("request", JsonUtils.toJson(request));
        issue.put("expected_result", "The API rejects invalid input with a 4xx validation response.");
        issue.put("actual_result", "HTTP " + response.getStatusCode() + ": " + response.asString());
        issue.put("evidence", "Live response attached by AllureRestAssured; see the API request/response step.");
        issue.put("status", "Confirmed; open");

        Allure.addAttachment(bugId + " known issue", "application/json", JsonUtils.toJson(issue));
        LOG.warn("Known product issue reproduced: {} - {} (HTTP {})",
                bugId, title, response.getStatusCode());
    }
}
