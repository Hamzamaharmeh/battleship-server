package hamza.maharmeh.gameServer.game.session;

import hamza.maharmeh.gameServer.game.room.GameRoom;
import hamza.maharmeh.gameServer.game.room.events.AttachListener;
import hamza.maharmeh.gameServer.game.room.events.DetachListener;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class GameManager implements GameRepository, AttachListener, DetachListener {

    private final Map<Long, GameRoom> games = new ConcurrentHashMap<>();
    private final Map<String,Long> playerRooms = new ConcurrentHashMap<>(); // playerId -> roomId
    private final Map<String, Supplier<GameRoom>> registry = new HashMap<>();

    public void registerGame(String type, Supplier<GameRoom> game){
        registry.put(type,game);
    }

    public Optional<GameRoom> find(long id) {
        return Optional.ofNullable(games.get(id));
    }
    public Optional<GameRoom> findRoom(String playerId) {
        return Optional.ofNullable(playerRooms.get(playerId)).flatMap(this::find);
    }

    @Override
    public void onAttach(String playerId, long roomId) {
        assignPlayer(playerId, roomId);
    }

    @Override
    public void onDetach(String playerId, long roomId) {
        unassignPlayer(playerId, roomId);
    }

    public void assignPlayer(String playerId, long roomId) {
        playerRooms.put(playerId, roomId);
    }

    public void unassignPlayer(String playerId, long roomId) {
        playerRooms.remove(playerId, roomId);
    }

    public GameRoom create(String type) {
        var game = getInstance(type);
        games.put(game.getId(), game);
        return game;
    }
    public void remove(long id) {
        games.remove(id);
        playerRooms.values().removeIf(roomId -> roomId == id);
    }

    private GameRoom getInstance(String type){
        if(registry.containsKey(type)){
            return registry.get(type).get();
        }else {
            throw new IllegalArgumentException("GameRoom type: " + type + ". Does not exist");
        }
    }
}
