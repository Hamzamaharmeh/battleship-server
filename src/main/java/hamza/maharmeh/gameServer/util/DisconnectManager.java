package hamza.maharmeh.gameServer.util;

import hamza.maharmeh.gameServer.game.Game;
import hamza.maharmeh.gameServer.game.meta.player.Player;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// The api for this class is very similar to the TimedTaskScheduler
// I will see if I will keep it or not
// But it's more specific and a better abstraction to use in the game objects
@Component
public class DisconnectManager {


    // I don't know if I need concurrentHashMap or not
    private final Map<Player,Long> playerIdMap = new ConcurrentHashMap<>();
    private final Map<Game,Integer> waitingCount = new ConcurrentHashMap<>();
    private final TimedTaskScheduler timedTaskScheduler = new TimedTaskScheduler();

    /**
     *
     * @param player The player that disconnected
     * @param timeInSeconds The wait time for the player
     * @param task The code to run if the player doesn't come back
     */

    public void disconnected(Game game, Player player, int timeInSeconds, Runnable task) {
        Runnable r = () -> {
            task.run();
            playerIdMap.remove(player);
            waitingCount.put(game, waitingCount.get(game) - 1);
            if(waitingCount.get(game) == 0) {
                waitingCount.remove(game);
            }
        };
        long id = timedTaskScheduler.schedule(timeInSeconds, r);
        playerIdMap.put(player, id);
        waitingCount.put(game, waitingCount.getOrDefault(game, 0) + 1);
    }

    public boolean reconnected(Game game,Player player){
        Long id = playerIdMap.remove(player);
        waitingCount.put(game, waitingCount.get(game) - 1);
        if(waitingCount.get(game) == 0) waitingCount.remove(game);
        if(id != null) {
            return timedTaskScheduler.cancel(id);
        }
        return false;
    }

    public int disconnectedCount(Game game) {
        return  waitingCount.getOrDefault(game, 0);
    }

}
