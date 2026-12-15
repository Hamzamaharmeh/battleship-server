package hamza.maharmeh.gameServer.game.meta;

import hamza.maharmeh.gameServer.game.PlayerInfo;

import java.util.Set;

/**
 * The matchmaking method are called only from the matchmaking manager's thread
 */
public interface MatchMaking {

    boolean cancel(PlayerInfo info);
    void submit(PlayerInfo info);

}
