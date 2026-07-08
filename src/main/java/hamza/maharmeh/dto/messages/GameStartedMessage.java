package hamza.maharmeh.dto.messages;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import hamza.maharmeh.gameServer.game.GameSymbol;

public class GameStartedMessage extends Message {
    @JsonCreator
    public GameStartedMessage() {
        super(MessageType.GAME_STARTED);
    }
}
