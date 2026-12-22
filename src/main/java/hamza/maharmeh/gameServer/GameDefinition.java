package hamza.maharmeh.gameServer;

import hamza.maharmeh.gameServer.game.api.GameHooks;
import hamza.maharmeh.gameServer.game.api.RoomHooks;
import hamza.maharmeh.gameServer.game.matchmaking.MatchMaking;
import hamza.maharmeh.gameServer.game.matchmaking.MatchMakingManager;

public interface GameDefinition {
    String gameName();
    MatchMaking createMatchMaking(MatchMakingManager manager);
    GameHooks createGameHooks(RoomHooks roomHooks);
}
