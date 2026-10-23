package hamza.maharmeh.gameServer.handlers.events;

import hamza.maharmeh.gameServer.game.PlayerInfo;
import lombok.Getter;

public class AuthSuccessEvent {
    @Getter
    private PlayerInfo playerInfo;
    public AuthSuccessEvent(PlayerInfo player)  {
        this.playerInfo = player;
    }
}
