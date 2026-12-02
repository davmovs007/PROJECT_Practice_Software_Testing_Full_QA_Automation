package framework.api.models.schemas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Swagger Schema: ContactRequestAuthenticated (required: name)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ContactRequestAuthenticated {

    @JsonProperty(value = "name", required = true)
    private String name;

    @JsonProperty("subject")
    private String subject;

    @JsonProperty("message")
    private String message;

    public ContactRequestAuthenticated() {
    }

    public ContactRequestAuthenticated(String name, String subject, String message) {
        this.name = name;
        this.subject = subject;
        this.message = message;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
