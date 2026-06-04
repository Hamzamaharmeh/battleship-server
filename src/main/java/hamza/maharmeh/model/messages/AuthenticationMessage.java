package hamza.maharmeh.model.messages;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.netty.channel.ChannelHandler;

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
