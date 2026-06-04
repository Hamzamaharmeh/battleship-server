package hamza.maharmeh.model.messages;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import hamza.maharmeh.game.GameSymbol;

public class GameStartedMessage extends Message {
    private final GameSymbol symbol;
    @JsonCreator
    public GameStartedMessage(@JsonProperty("symbol") GameSymbol symbol) {
        super(MessageType.GAME_STARTED);
        this.symbol = symbol;
    }

    @JsonProperty("symbol")
    public GameSymbol symbol() {
        return symbol;
    }
    public String toString() {
        return super.toString() + " symbol: " + symbol.toString();
    }
}
