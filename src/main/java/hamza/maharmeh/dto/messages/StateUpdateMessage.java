package hamza.maharmeh.dto.messages;

public interface StateUpdateMessage extends Message {

    @Override
    default MessageType type() {
        return MessageType.STATE_UPDATE;
    }
}
