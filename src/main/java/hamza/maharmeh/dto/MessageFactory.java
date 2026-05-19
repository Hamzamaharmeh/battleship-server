package hamza.maharmeh.dto;

import hamza.maharmeh.game.GameSymbol;
import hamza.maharmeh.game.Player;
import io.netty.channel.Channel;

import java.util.HashMap;
import java.util.Map;

public class MessageFactory {

    public Message createPlayMessage(Player source, int row, int col) {
        Map<String,Object> attr = new HashMap<>();
        attr.put("row", row);
        attr.put("col", col);
        attr.put("symbol", source.symbol());
        return new Message(MessageType.PLAY,attr);
    }

    public Message createGameStartedMessage(Player source, GameSymbol symbol) {
        Map<String,Object> attr = new HashMap<>();
        attr.put("source", source);
        attr.put("symbol", symbol);
        attr.put("opponent", source.opponent());
        return new Message(MessageType.GAME_STARTED,attr);
    }
    public Message createLoseMessage() {
        return new LoseMessage();
    }
    public Message createWinMessage() {
        return new Message(MessageType.WIN,new HashMap<>());
    }
    public Message createQuitMessage() {
        return new Message(MessageType.QUIT,new HashMap<>());
    }
}
