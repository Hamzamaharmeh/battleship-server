package hamza.maharmeh.gameServer.game;

import com.fasterxml.jackson.annotation.JsonIgnore;
import hamza.maharmeh.dto.messages.*;
import hamza.maharmeh.gameServer.game.battleship.BattleshipGame;
import hamza.maharmeh.model.PlayerData;
import io.netty.channel.Channel;

public class Player {

    public void receiveMessage(Message msg){
        switch(msg.type()) {
            case MessageType.JOIN -> joinMatchMaking();
            case MessageType.PLAY -> play((PlayMessage) msg);
            case MessageType.CANCEL_JOIN -> cancelMatchMaking();
            case MessageType.QUIT -> quitGame();
        }
    }
    public void sendMessage(Message msg) {

    }
    // Old methods
    @JsonIgnore
    private final Channel channel;
    private final PlayerData playerData;
    private boolean inGame = false;
    private boolean inMatchMaking = false;
    private GameData gameData;

    public Player(Channel channel,PlayerData playerData) {
        this.channel = channel;
        this.playerData = playerData;
    }

    public void join(BattleshipGame game) {
        game.join(this);
        inGame = true;
        inMatchMaking = false;
    }
    private void informChannel(Message message) {
        channel.pipeline().writeAndFlush(message);
    }


    private void joinMatchMaking() {
        if(!inMatchMaking){
            inMatchMaking = true;
            MatchMaking.join(this);
        }
    }
    private void play(PlayMessage msg) {
        this.gameData.currentGame().play(this,msg);
    }
    public void gameStarted(GameData data) {
        inMatchMaking = false;
        this.gameData = data;
        informChannel(new GameStartedMessage());
    }
    private void gameEnded() {
        inGame = false;
        this.gameData = null;
    }
    public void playMade(PlayMessage msg) {
        informChannel(msg);
    }
    public void win() {
        playerData.incrementWins();
        gameEnded();
        informChannel(new WinMessage());
    }
    public void lose() {
        playerData.incrementLosses();
        gameEnded();
        informChannel(new LoseMessage());
    }
    private void quitGame() {
        if(inGame) {
            this.gameData.currentGame().quit(this);
            gameEnded();
        }
    }

    private void cancelMatchMaking() {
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
}
