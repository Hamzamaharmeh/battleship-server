package hamza.maharmeh.gameServer.game.meta.player;

import hamza.maharmeh.dto.messages.*;
import hamza.maharmeh.gameServer.game.Game;
import hamza.maharmeh.gameServer.game.GameData;
import lombok.Getter;
import lombok.Setter;

/**
 * This object is the link between the Game and the PlayerSession
 * It exists for one game only and then gets replaced when the user joins another game
 */
public class Player {

    @Getter
    private final PlayerSession playerSession;
    @Setter
    @Getter

    // The game data is given by the Game object
    // I know that it's not clear
    protected GameData gameData;

    @Getter
    private final String playerId;

    public Player(PlayerSession playerSession, String playerId) {
        this.playerSession = playerSession;
        this.playerId = playerId;
    }

    public void joinGame(Game game) {
        if(!playerSession.isDisconnected()) game.getInputMailBox().submit(this,new Message(MessageType.JOIN_GAME));
    }
    //getters
    public Game getCurrentGame() {
        return this.gameData.currentGame();
    }
    public Player opponent() {
        return this.gameData.opponent();
    }
    public boolean isInGame() {
        return this.gameData != null;
    }

    public boolean equals(Object o) {
        if(o == null) return false;
        if(o == this) return true;
        if(!(o instanceof Player p)) return false;
        return p.playerId.equals(this.playerId);
    }
    public int hashCode() {
        return this.playerId.hashCode();
    }
}
