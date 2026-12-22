package hamza.maharmeh.gameServer.handlers;

import hamza.maharmeh.gameServer.game.session.PlayerSession;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Contains a set of all online player in the server
 */
public class OnlinePlayers {

    private final Map<String, PlayerSession> playerMap = new ConcurrentHashMap<>();

    public boolean isConnected(String id) {
        return playerMap.containsKey(id);
    }

    public void connect(PlayerSession session) {
        playerMap.put(session.id(), session);
    }

    public Optional<PlayerSession> getSession(String id) {
        return Optional.ofNullable(playerMap.get(id));
    }

    public void disconnect(String id) {
        playerMap.remove(id);
    }
}
