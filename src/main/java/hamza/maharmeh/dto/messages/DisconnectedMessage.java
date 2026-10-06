package hamza.maharmeh.dto.messages;

/**
 * Created by the server when a channel closes. Deliberately not registered
 * in Message's @JsonSubTypes, so a client can't send it.
 */
public record DisconnectedMessage() implements RoomMessage {

    @Override
    public MessageType type() {
        return MessageType.DISCONNECTED;
    }
}
