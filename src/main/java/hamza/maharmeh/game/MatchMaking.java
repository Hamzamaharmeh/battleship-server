package hamza.maharmeh.game;

import hamza.maharmeh.handlers.ChannelAttributes;
import io.netty.channel.Channel;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class MatchMaking {
    private final static Queue<Player> queue = new ArrayDeque<>();

    public static synchronized void join(Player player) {
        if(!queue.isEmpty()) {
            Player player1 = queue.poll();
            Game game =new Game();
            player.join(game);
            player1.join(game);
            game.start();
        }else {
            queue.add(player);
        }
    }
    public static synchronized void leave(Channel player) {
        queue.remove(player);
    }
}
