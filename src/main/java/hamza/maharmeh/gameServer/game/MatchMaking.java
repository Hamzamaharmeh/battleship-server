package hamza.maharmeh.gameServer.game;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

public class MatchMaking {
    private final Map<GameType, ArrayDeque<Player>> queues = new HashMap<>();
    private final GameFactory gameFactory;
    public MatchMaking(GameFactory gameFactory){
        this.gameFactory = gameFactory;
        for(GameType gameType : GameType.values()){
            queues.put(gameType, new ArrayDeque<>());
        }
    }
    // the queuing algorithm could be more sophisticated
    public synchronized void join(Player player, GameType gameType) {
        var queue = queues.get(gameType);
        if(!queue.isEmpty()) {
            Player player1 = queue.poll();
            var game = gameFactory.getGame(gameType);
            player1.joinGame(game);
            player.joinGame(game);
            game.start();
        }else {
            queue.add(player);
        }
    }
    public synchronized void leave(Player player, GameType gameType) {
        queues.get(gameType).remove(player);
    }
}
