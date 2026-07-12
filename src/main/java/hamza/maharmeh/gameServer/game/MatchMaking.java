package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.gameServer.game.battleship.BattleshipGame;

import java.util.ArrayDeque;
import java.util.Queue;

public class MatchMaking {
    private final static Queue<Player> queue = new ArrayDeque<>();

    // the queuing algorithm could be more sophisticated
    public static synchronized void join(Player player) {
        if(!queue.isEmpty()) {
            Player player1 = queue.poll();
            BattleshipGame game =new BattleshipGame();
            player1.join(game);
            player.join(game);
            game.start();
        }else {
            queue.add(player);
        }
    }
    public static synchronized void leave(Player player) {
        queue.remove(player);
    }
}
