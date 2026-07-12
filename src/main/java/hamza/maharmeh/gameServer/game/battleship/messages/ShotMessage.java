package hamza.maharmeh.gameServer.game.battleship.messages;

import com.fasterxml.jackson.annotation.JsonProperty;
import hamza.maharmeh.dto.messages.PlayMessage;

public class ShotMessage extends PlayMessage {

    private ShotResult result;
    public ShotMessage(@JsonProperty("result") ShotResult shotResult,
                       int row,
                       int col) {
        super(row,col);
        this.result = shotResult;
    }

    @JsonProperty("result")
    public ShotResult result() {
        return result;
    }
}
