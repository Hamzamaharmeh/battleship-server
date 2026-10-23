package hamza.maharmeh.dto.messages;

import com.fasterxml.jackson.annotation.JsonProperty;

public record JoinMatchmakingMessage(@JsonProperty("game_type") String gameType) implements SessionMessage {

    @Override
    public MessageType type() {
        return MessageType.JOIN_MATCHMAKING;
    }
}
