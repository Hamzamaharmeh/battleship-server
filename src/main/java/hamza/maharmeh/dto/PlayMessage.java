package hamza.maharmeh.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class PlayMessage extends Message {
    private final int row;
    private final int col;
    @JsonCreator
    public PlayMessage(@JsonProperty("row") int row, @JsonProperty("col") int col) {
        super(MessageType.PLAY);
        this.row = row;
        this.col = col;
    }

    public int row() {
        return row;
    }
    public int col() {
        return col;
    }
    @Override
    public String toString() {
        return super.toString() + String.format("row: %d, col: %d", row, col);
    }
}
