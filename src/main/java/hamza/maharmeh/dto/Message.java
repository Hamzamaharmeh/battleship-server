package hamza.maharmeh.dto;

import com.fasterxml.jackson.annotation.*;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonPOJOBuilder;

import java.util.HashMap;
import java.util.Map;
import static hamza.maharmeh.dto.MessageType.*;
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "type",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = CancelJoinMessage.class, name = "CANCEL_JOIN"),
        @JsonSubTypes.Type(value = GameStartedMessage.class, name = "GAME_STARTED"),
        @JsonSubTypes.Type(value = JoinMessage.class, name = "JOIN"),
        @JsonSubTypes.Type(value = LoseMessage.class, name = "LOSE"),
        @JsonSubTypes.Type(value = WinMessage.class, name = "WIN"),
        @JsonSubTypes.Type(value = PlayMessage.class, name = "PLAY"),
        @JsonSubTypes.Type(value = QuitMessage.class, name = "QUIT")
})
public class Message {
    @JsonProperty
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
    private final MessageType type;

    @JsonCreator
    protected Message(@JsonProperty("type")  MessageType type) {
        this.type = type;
    }

    public MessageType type() {
        return type;
    }
    public String toString() {
        return "Message of type " +  type;
    }

}
