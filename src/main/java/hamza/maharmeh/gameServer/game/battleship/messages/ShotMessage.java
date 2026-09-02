package hamza.maharmeh.gameServer.game.battleship.messages;

import com.fasterxml.jackson.annotation.JsonProperty;
import hamza.maharmeh.dto.messages.PlayMessage;

public class ShotMessage extends PlayMessage {

    private final ShotResult result;
    private int row;
    private int col;
    public ShotMessage(@JsonProperty("result") ShotResult shotResult,
                       @JsonProperty("row") int row,
                       @JsonProperty("col") int col) {
        super();
        this.result = shotResult;
    }

    @JsonProperty("result")
    public ShotResult result() {
        return result;
    }

    @JsonProperty("row")
    public int row() {
        return row;
    }
    @JsonProperty("col")
    public int col() {
        return col;
    }
}
