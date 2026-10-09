package hamza.maharmeh.dto.messages;

public enum MessageType {
    // client-server messages

    // Player sent messages
    QUIT,
    JOIN_MATCHMAKING,
    CANCEL_MATCHMAKING,
    // server sent messages
    WIN,
    LOSE,
    DRAW,
    GAME_STARTED,
    OK, NOT_OK,
    RE_CONNECTED,
    WAIT,
    STATE_UPDATE,
    TURN_CHANGE,
    INFO,


    // Inner messages in the server only
    JOIN_GAME,
    DISCONNECTED,


    // battleship messages
    BOARD_SETUP,
    FIRE_TORPEDO,
    BATTLESHIP_REMATCH
}
