package hamza.maharmeh.gameServer.game.battleship.messages;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import hamza.maharmeh.dto.messages.PlayMessage;

public class BattleshipPlayMessage extends PlayMessage {
    @JsonProperty("row")
    private final int row;
    @JsonProperty("col")
    private final int col;

    @JsonCreator
    public BattleshipPlayMessage(@JsonProperty("row") int row, @JsonProperty("col") int col) {
        this.row = row;
        this.col = col;
    }

    @JsonCreator
    public BattleshipPlayMessage(@JsonProperty("row") int row, @JsonProperty("col") int col,String info) {
        super(info);
        this.row = row;
        this.col = col;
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
