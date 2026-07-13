package hamza.maharmeh.gameServer.game;

import com.fasterxml.jackson.annotation.JsonIgnore;
import hamza.maharmeh.dto.messages.*;
import hamza.maharmeh.model.PlayerData;
import io.netty.channel.Channel;
import lombok.Getter;
import lombok.Setter;

public abstract class Player<G extends GameData<G,P>,P extends Player<G,P>> {

    @JsonIgnore
    private final Channel channel;
    private final PlayerData playerData;
    @Getter
    private boolean inGame = false;
    @Getter
    private boolean inMatchMaking = false;
    @Setter
    protected G gameData;

    public Player(Channel channel,PlayerData playerData) {
        this.channel = channel;
        this.playerData = playerData;
    }


    public void receiveMessageFromClient(Message msg){
        switch(msg.type()) {
            case MessageType.JOIN -> joinMatchMaking();
            case MessageType.PLAY -> play((PlayMessage) msg);
            case MessageType.CANCEL_JOIN -> cancelMatchMaking();
            case MessageType.QUIT -> quitGame();
        }
    }
    public void receiveMessageFromGame(Message msg) {
        switch(msg.type()) {
            case MessageType.WIN: win();
            case MessageType.LOSE: lose();
        }
        channel.pipeline().writeAndFlush(msg);
    }

    public void join(TurnBasedTwoPlayersGame<G,P> game) {
        game.join(this.self());
        inGame = true;
        inMatchMaking = false;
    }

    protected abstract P self();
    private void joinMatchMaking() {
        if(!inMatchMaking){
            inMatchMaking = true;
            MatchMaking.join(this);
        }
    }
    private void play(PlayMessage msg) {
        this.gameData.currentGame().play(this.self(),msg);
    }
    private void gameEnded() {
        inGame = false;
        this.gameData = null;
    }
    private void win() {
        playerData.incrementWins();
        gameEnded();
    }
    private void lose() {
        playerData.incrementLosses();
        gameEnded();
    }
    private void quitGame() {
        if(inGame) {
            this.gameData.currentGame().quit(this.self());
            gameEnded();
        }
    }

    private void cancelMatchMaking() {
        MatchMaking.leave(this);
        inMatchMaking = false;
    }


    //getters

    public P opponent() {
        return this.gameData.opponent();
    }
}
