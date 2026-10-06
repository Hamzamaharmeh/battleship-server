package hamza.maharmeh.dto.messages;

public record CancelMatchmakingMessage() implements SessionMessage {

    @Override
    public MessageType type() {
        return MessageType.CANCEL_MATCHMAKING;
    }
}
