package hamza.maharmeh.examples.battleship;

import hamza.maharmeh.gameServer.game.PlayerInfo;
import hamza.maharmeh.gameServer.game.meta.MatchMaking;
import hamza.maharmeh.gameServer.game.meta.MatchMakingManager;

import java.util.ArrayDeque;
import java.util.List;

public class BattleshipMatchMaking implements MatchMaking {

    private final MatchMakingManager manager;
    private final ArrayDeque<PlayerInfo> queue = new ArrayDeque<>();

    public BattleshipMatchMaking(MatchMakingManager manager) {
        this.manager = manager;
    }

    @Override
    public void submit(PlayerInfo info, String game) {
        queue.add(info);
        if (queue.size() >= 2) {
            manager.createGame(game, List.of(queue.poll(), queue.poll()));
        }
    }

    @Override
    public boolean cancel(PlayerInfo info) {
        return queue.remove(info);
    }
}
