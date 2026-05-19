package hamza.maharmeh.game;

import com.fasterxml.jackson.annotation.JsonIgnore;
import hamza.maharmeh.dto.*;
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

    public void join(Game game) {
        currentGame = game;
        game.join(this);
        inGame = true;
        inMatchMaking = false;
    }
    private void informChannel(Message message) {
        channel.pipeline().writeAndFlush(message);
    }


    public void joinMatchMaking() {
        inMatchMaking = true;
        MatchMaking.join(this);
    }
    public void play(PlayMessage msg) {
        currentGame.play(this,msg.row(),msg.col());
    }
    public void gameStarted() {
        inMatchMaking = false;
        informChannel(new GameStartedMessage());
    }
    public void playMade(PlayMessage msg) {
        informChannel(msg);
    }
    public void win() {
        wins++;
        informChannel(new WinMessage());
        leaveGame();
    }
    public void lose() {
        losses++;
        informChannel(new LoseMessage());
        leaveGame();
    }
    public void leaveGame() {
        if(inGame) {
            currentGame.quit(this);
        }
        inGame = false;
        currentGame = null;
        opponent = null;
        symbol = null;
    }

    public void leaveMatchMaking() {
        MatchMaking.leave(this);
        inMatchMaking = false;
    }
    //getters

    public Player opponent() {
        return opponent;
    }
    public boolean isInGame() {
        return inGame;
    }
    public boolean isInMatchMaking() {
        return inMatchMaking;
    }
    public GameSymbol symbol() {
        return symbol;
    }

    public Game currentGame() {
        return currentGame;
    }


    // setters

    public void setOpponent(Player opponent) {
        this.opponent = opponent;
    }

    public void setSymbol(GameSymbol symbol) {
        this.symbol = symbol;
    }
}
