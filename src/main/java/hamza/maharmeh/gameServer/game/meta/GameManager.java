package hamza.maharmeh.gameServer.game.meta;

import hamza.maharmeh.gameServer.game.Game;
import hamza.maharmeh.gameServer.game.GameRoom;
import hamza.maharmeh.gameServer.game.GameType;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class GameManager implements GameRepository{

    private final Map<String, GameRoom<?,?>> games = new ConcurrentHashMap<>();
    private final Map<String,String> playerRooms = new ConcurrentHashMap<>(); // playerId -> roomId
    private final Map<GameType, Supplier<GameRoom<?,?>>> registry = new HashMap<>();
    public void registerGame(GameType type, Supplier<GameRoom<?,?>> game){
        registry.put(type,game);
    }

    public Optional<GameRoom<?,?>> find(String id) {
        return Optional.ofNullable(games.get(id));
    }
    public Optional<GameRoom<?,?>> findRoom(String playerId) {
        return Optional.ofNullable(playerRooms.get(playerId)).flatMap(this::find);
    }
    public void assignPlayer(String playerId, String roomId) {
        playerRooms.put(playerId, roomId);
    }

    public GameRoom<?,?> create(GameType type) {
        var game = getInstance(type);
        games.put(game.getId(), game);
        return game;
    }
    public void remove(String id) {
        games.remove(id);
        playerRooms.values().removeIf(id::equals);
    }

    public boolean hasGame(String id) {
        return games.containsKey(id);
    }
    private GameRoom<?,?> getInstance(GameType type){
        if(registry.containsKey(type)){
            return registry.get(type).get();
        }else {
            throw new IllegalArgumentException("GameRoom<?,?> type: " + type + ". Does not exist");
        }
    }
}
