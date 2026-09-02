package hamza.maharmeh.dto.messages;

public enum MessageType {
    PLAY,
    WIN,
    LOSE,
    GAME_STARTED,
    JOIN_MATCHMAKING,
    CANCEL_MATCH_MAKING,
    JOIN_GAME,
    QUIT,
    OK, NOT_OK,
    DISCONNECTED,RE_CONNECTED,
    WAIT,


    // battle ship messages

    // I don't know if putting them here is a good idea
    BOARD_SETUP
}
