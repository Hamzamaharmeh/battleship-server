package hamza.maharmeh.dto.messages;

public record QuitMessage() implements RoomMessage {

    @Override
    public MessageType type() {
        return MessageType.QUIT;
    }
}
