package hamza.maharmeh.dto.messages;

/**
 * Handled by PlayerSession; never reaches a game room.
 */
public sealed interface SessionMessage extends ClientMessage
        permits JoinMatchmakingMessage, CancelMatchmakingMessage, HeartBeatMessage{
}
