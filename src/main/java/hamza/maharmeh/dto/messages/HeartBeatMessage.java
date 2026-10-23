package hamza.maharmeh.dto.messages;

public record HeartBeatMessage() implements SessionMessage {

    @Override
    public MessageType type() {
        return MessageType.HEART_BEAT;
    }
}
