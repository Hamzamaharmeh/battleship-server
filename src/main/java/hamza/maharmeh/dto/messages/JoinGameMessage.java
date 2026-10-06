package hamza.maharmeh.dto.messages;

/**
 * Submitted to a room's inbox by the server (e.g. matchmaking) when a player joins.
 * Deliberately not registered in Message's @JsonSubTypes, so a client can't send it.
 */
public record JoinGameMessage() implements RoomMessage {

    @Override
    public MessageType type() {
        return MessageType.JOIN_GAME;
    }
}
