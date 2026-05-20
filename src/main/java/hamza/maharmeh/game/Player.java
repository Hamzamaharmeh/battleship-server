package hamza.maharmeh.game;

import com.fasterxml.jackson.annotation.JsonIgnore;
import hamza.maharmeh.dto.*;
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
    public void playMade(PlayMessage msg) {
        informChannel(msg);
    }
    public void win() {
        wins++;
        //some duplication
        this.gameData = null;
        inGame = false;
        informChannel(new WinMessage());
    }
    public void lose() {
        losses++;
        //some duplication
        this.gameData = null;
        inGame = false;
        informChannel(new LoseMessage());
    }
    public void leaveGame() {
        if(inGame) {
            this.gameData.currentGame().quit(this);
        }
        //some duplication
        inGame = false;
        gameData = null;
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
