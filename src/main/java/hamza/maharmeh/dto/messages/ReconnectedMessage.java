package hamza.maharmeh.dto.messages;

public record ReconnectedMessage() implements RoomMessage {

    @Override
    public MessageType type() {
        return MessageType.RE_CONNECTED;
    }
}
