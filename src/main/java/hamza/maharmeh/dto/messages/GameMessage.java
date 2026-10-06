package hamza.maharmeh.dto.messages;

/**
 * Passed to the game's protocol and turned into a move.
 * Not sealed: every game adds its own messages.
 */
public non-sealed interface GameMessage extends ClientMessage {
}
