package hamza.maharmeh.dto.messages;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AuthenticationMessage extends Message {

    private final String token;
    public AuthenticationMessage(@JsonProperty("token") String token) {
        super(MessageType.AUTH);
        this.token = token;
    }

    @JsonProperty("token")
    public String getToken() {
        return token;
    }
}
