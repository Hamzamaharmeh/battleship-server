package hamza.maharmeh.dto.messages;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import hamza.maharmeh.examples.battleship.messages.BattleshipRematchMessage;
import hamza.maharmeh.examples.battleship.messages.BoardSetupMessage;
import hamza.maharmeh.examples.battleship.messages.FireTorpedoMessage;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "type",
        visible = true
)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonSubTypes({
        @JsonSubTypes.Type(value = BoardSetupMessage.class, name = "BOARD_SETUP"),
        @JsonSubTypes.Type(value = FireTorpedoMessage.class, name = "FIRE_TORPEDO"),
        @JsonSubTypes.Type(value = BattleshipRematchMessage.class, name = "BATTLESHIP_REMATCH"),
        @JsonSubTypes.Type(value = JoinMatchmakingMessage.class, name = "JOIN_MATCHMAKING"),
        @JsonSubTypes.Type(value = CancelMatchmakingMessage.class, name = "CANCEL_MATCHMAKING"),
        @JsonSubTypes.Type(value = QuitMessage.class, name = "QUIT"),
        @JsonSubTypes.Type(value = ReconnectedMessage.class, name = "RE_CONNECTED"),
        @JsonSubTypes.Type(value = WaitMessage.class, name = "WAIT"),
        @JsonSubTypes.Type(value = OkMessage.class, name = "OK"),
        @JsonSubTypes.Type(value = NotOkMessage.class, name = "NOT_OK"),
        @JsonSubTypes.Type(value = StateUpdateMessage.class, name="STATE_UPDATE"),
        @JsonSubTypes.Type(value = HeartBeatMessage.class, name="HEART_BEAT")
})
public interface Message {

    @JsonProperty("type")
    MessageType type();
}
