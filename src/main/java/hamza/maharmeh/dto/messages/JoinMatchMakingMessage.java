package hamza.maharmeh.dto.messages;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import hamza.maharmeh.gameServer.game.GameType;

public class JoinMatchMakingMessage extends Message {
    @JsonProperty("game_type")
    private GameType gameType;

    @JsonCreator
    public JoinMatchMakingMessage(@JsonProperty("game_type")GameType gameType) {
        this.gameType = gameType;
        super(MessageType.JOIN_MATCHMAKING);
    }

    public  GameType gameType() {
        return gameType;
    }
}
