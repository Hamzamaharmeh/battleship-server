package hamza.maharmeh.dto.messages;

import com.fasterxml.jackson.annotation.JsonProperty;
import hamza.maharmeh.gameServer.game.GameType;

public record JoinMatchmakingMessage(@JsonProperty("game_type") GameType gameType) implements SessionMessage {

    @Override
    public MessageType type() {
        return MessageType.JOIN_MATCHMAKING;
    }
}
