package hamza.maharmeh.gameServer;

import hamza.maharmeh.gameServer.game.GameHooks;
import hamza.maharmeh.gameServer.game.RoomHooks;
import hamza.maharmeh.gameServer.game.meta.MatchMaking;
import hamza.maharmeh.gameServer.game.meta.MatchMakingManager;

public interface GameDefinition {
    String gameName();
    MatchMaking createMatchMaking(MatchMakingManager manager);
    GameHooks createGameHooks(RoomHooks roomHooks);
}
