package hamza.maharmeh.game;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import hamza.maharmeh.dto.Message;
import hamza.maharmeh.dto.MessageFactory;
import hamza.maharmeh.dto.MessageType;
import io.netty.channel.Channel;

public class Player {

    @JsonIgnore
    private final Channel channel;
    private Player opponent;
    private Game currentGame;
    private int wins = 0;
    private int losses = 0;
    private boolean inGame = false;
    private boolean inMatchMaking = false;
    private GameSymbol symbol;

    public Player(Channel channel) {
        this.channel = channel;
    }

    public void setOpponent(Player opponent) {
        this.opponent = opponent;
    }
    public void join(Game game) {
        currentGame = game;
        game.join(this);
        inGame = true;
        inMatchMaking = false;
    }
    public void leave() {
        currentGame = null;
        inGame = false;
    }
    public boolean isInGame() {
        return inGame;
    }
    public boolean isInMatchMaking() {
        return inMatchMaking;
    }
    public Player opponent() {
        return opponent;
    }
    public void inform(Message message) {
        channel.pipeline().fireUserEventTriggered(message);
    }

    public void setSymbol(GameSymbol symbol) {
        this.symbol = symbol;
    }
    public GameSymbol symbol() {
        return symbol;
    }

    public void play(Message msg) {
        int row = msg.get("row");

        currentGame.play(this,);
    }
}
