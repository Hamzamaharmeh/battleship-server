package hamza.maharmeh.dto.messages;

/**
 * Handled by the game room itself, the same way for every game.
 */
public sealed interface RoomMessage extends ClientMessage
        permits QuitMessage, DisconnectedMessage, ReconnectedMessage, JoinGameMessage {
}
