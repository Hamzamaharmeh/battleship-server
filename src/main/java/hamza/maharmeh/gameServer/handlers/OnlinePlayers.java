package hamza.maharmeh.gameServer.handlers;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Contains a set of all online player in the server
 */
@Component
public class OnlinePlayers {

    private final Set<String> players = ConcurrentHashMap.newKeySet();
    public boolean connect(String id) {
        return players.add(id);
    }
    public void disconnect(String id) {
        players.remove(id);
    }
}
