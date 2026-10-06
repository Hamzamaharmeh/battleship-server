package hamza.maharmeh.dto.messages;

/**
 * A server message that is just a type and an optional text, e.g. WIN, LOSE, GAME_STARTED.
 */
public record SimpleMessage(MessageType type, String info) implements Message {

    public SimpleMessage(MessageType type) {
        this(type, null);
    }
}
