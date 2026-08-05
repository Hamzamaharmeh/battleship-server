package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.dto.messages.*;
import lombok.Getter;
import lombok.Setter;

public class Player {

    private final PlayerSession playerSession;
    @Getter
    private boolean inGame = false;
    @Getter
    @Setter
    private boolean inMatchMaking = false;

    @Setter
    @Getter
    protected GameData gameData;

    public Player(PlayerSession playerSession) {
        this.playerSession = playerSession;
    }

    public void receiveMessageFromGame(Message msg) {
        switch(msg.type()) {
            case MessageType.WIN:
            case MessageType.LOSE: {
                gameEnded();
                playerSession.receiveMessageFromPlayer(msg);
            }
        }
    }

    public void messageReceived(Message msg) {
        switch (msg.type()) {
            case PLAY -> play((PlayMessage)msg);
            case QUIT -> quitGame();
            default ->
                this.getGameData().currentGame().receiveMessageFromPlayer(this,msg);

        }
    }
    public void joinGame(TurnBasedTwoPlayersGame game) {
        game.join(this);
        inGame = true;
        inMatchMaking = false;
    }

    private void play(PlayMessage msg) {
        this.gameData.currentGame().play(this,msg);
    }

    private void gameEnded() {
        inGame = false;
        this.gameData = null;
    }
    private void quitGame() {
        if(inGame) {
            this.gameData.currentGame().quit(this);
            gameEnded();
        }
    }

    //getters
    public Player opponent() {
        return this.gameData.opponent();
    }
    public boolean inGame() {
        return this.inGame;
    }
}
