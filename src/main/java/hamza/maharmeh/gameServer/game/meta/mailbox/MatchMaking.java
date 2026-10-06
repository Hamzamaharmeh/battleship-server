package hamza.maharmeh.gameServer.game.meta.mailbox;

import hamza.maharmeh.gameServer.game.GameType;
import hamza.maharmeh.gameServer.game.meta.GameManager;
import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

public class MatchMaking {
    private final Map<GameType, ArrayDeque<PlayerSession>> queues = new HashMap<>();
    private final GameManager gameManager;
    public MatchMaking(GameManager gameManager) {
        this.gameManager = gameManager;
        for(GameType gameType : GameType.values()){
            queues.put(gameType, new ArrayDeque<>());
        }
    }

    // the queuing algorithm could be more sophisticated
    public synchronized void join(PlayerSession player, GameType gameType) {
        var queue = queues.get(gameType);
        if(!queue.isEmpty()) {
            PlayerSession player1 = queue.poll();
            var game = gameManager.create(gameType);
            player1.joinRoom(game);
            player.joinRoom(game);
        }else {
            queue.add(player);
        }
    }

    public synchronized void leave(PlayerSession player, GameType gameType) {
        queues.get(gameType).remove(player);
    }
}
