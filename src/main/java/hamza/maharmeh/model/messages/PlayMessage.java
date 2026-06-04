package hamza.maharmeh.model.messages;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import hamza.maharmeh.game.GameSymbol;

public class PlayMessage extends Message {
    private final int row;
    private final int col;
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
    private final GameSymbol symbol;
    @JsonCreator
    public PlayMessage(@JsonProperty("row") int row,
                       @JsonProperty("col") int col,
                       @JsonProperty("symbol") GameSymbol symbol) {
        super(MessageType.PLAY);
        this.row = row;
        this.col = col;
        this.symbol = symbol;
    }

    @JsonProperty("row")
    public int row() {
        return row;
    }
    @JsonProperty("col")
    public int col() {
        return col;
    }
    public GameSymbol symbol() {
        return symbol;
    }
    @Override
    public String toString() {
        return super.toString() + String.format(" row: %d, col: %d symbol: %s", row, col,symbol.toString());
    }
}
