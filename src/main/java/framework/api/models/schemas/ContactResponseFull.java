package framework.api.models.schemas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Swagger Schema: ContactResponseFull
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ContactResponseFull extends ContactResponseAuthenticated {

    @JsonProperty("user")
    private UserResponse user;

    @JsonProperty("replies")
    private List<ContactReplyResponse> replies;

    public ContactResponseFull() {
    }

    public UserResponse getUser() {
        return user;
    }

    public void setUser(UserResponse user) {
        this.user = user;
    }

    public List<ContactReplyResponse> getReplies() {
        return replies;
    }

    public void setReplies(List<ContactReplyResponse> replies) {
        this.replies = replies;
    }
}
