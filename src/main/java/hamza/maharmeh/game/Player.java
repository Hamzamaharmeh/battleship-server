package hamza.maharmeh.game;

import com.fasterxml.jackson.annotation.JsonIgnore;
import hamza.maharmeh.model.messages.*;
import hamza.maharmeh.exceptions.IllegalActionException;
import io.netty.channel.Channel;

public class Player {

    @JsonIgnore
    private final Channel channel;
    private int wins;
    private int losses;
    private boolean inGame = false;
    private boolean inMatchMaking = false;
    private GameData gameData;

    public Player(Channel channel) {
        this.channel = channel;
        wins = 0;
        losses = 0;
    }

    public void join(Game game) {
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
        if(!msg.symbol().equals(this.gameData.symbol()))
            throw new IllegalActionException();

        this.gameData.currentGame().play(this,msg.row(),msg.col());
    }
    public void gameStarted(GameData data) {
        inMatchMaking = false;
        this.gameData = data;
        informChannel(new GameStartedMessage(data.symbol()));
    }
    private void gameEnded() {
        inGame = false;
        this.gameData = null;
    }
    public void playMade(PlayMessage msg) {
        informChannel(msg);
    }
    public void win() {
        wins++;
        gameEnded();
        informChannel(new WinMessage());
    }
    public void lose() {
        losses++;
        gameEnded();
        informChannel(new LoseMessage());
    }
    public void leaveGame() {
        if(inGame) {
            this.gameData.currentGame().quit(this);
            gameEnded();
        }
    }

    public void leaveMatchMaking() {
        MatchMaking.leave(this);
        inMatchMaking = false;
    }

    //getters

    public Player opponent() {
        return this.gameData.opponent();
    }
    public boolean isInGame() {
        return inGame;
    }
    public boolean isInMatchMaking() {
        return inMatchMaking;
    }
    public GameSymbol symbol() {
        return this.gameData.symbol();
    }
}
