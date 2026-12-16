package hamza.maharmeh.gameServer.handlers;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Contains a set of all online player in the server
 */
public class OnlinePlayers {

    private final Set<String> players = ConcurrentHashMap.newKeySet();

    public boolean connect(String id) {
        return players.add(id);
    }
    public void disconnect(String id) {
        players.remove(id);
    }
}
