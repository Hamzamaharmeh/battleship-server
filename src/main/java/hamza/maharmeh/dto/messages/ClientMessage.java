package hamza.maharmeh.dto.messages;

/**
 * A message coming from a client, split by which level handles it.
 */
public sealed interface ClientMessage extends Message permits SessionMessage, RoomMessage, GameMessage {
}
