package hamza.maharmeh.dto.messages;

import com.fasterxml.jackson.annotation.*;
import hamza.maharmeh.gameServer.game.battleship.messages.BoardSetupMessage;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "type",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = PlayMessage.class, name = "PLAY"),
        @JsonSubTypes.Type(value = BoardSetupMessage.class, name = "BOARD_SETUP"),
        @JsonSubTypes.Type(value = JoinMatchMakingMessage.class, name = "JOIN"),
        @JsonSubTypes.Type(value = WaitMessage.class, name = "WAIT"),
        @JsonSubTypes.Type(value = OkMessage.class, name = "OK"),
        @JsonSubTypes.Type(value = NotOkMessage.class, name = "NOT_OK")
})
public class Message {
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
    private final MessageType type;
    private final String info;
    @JsonCreator
    public Message(@JsonProperty("type")  MessageType type) {
        this.type = type;
        this.info = "";
    }

    @JsonCreator
    public Message(@JsonProperty("type") MessageType type,
                   @JsonProperty("info")  String info) {
        this.type = type;
        this.info = info;
    }

    public MessageType type() {
        return type;
    }
    public String toString() {
        return "Message of type " +  type;
    }

}
