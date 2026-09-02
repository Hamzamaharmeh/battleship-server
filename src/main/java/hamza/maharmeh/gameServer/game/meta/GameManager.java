package hamza.maharmeh.gameServer.game.meta;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.gameServer.game.Game;
import hamza.maharmeh.gameServer.game.GameType;
import hamza.maharmeh.gameServer.game.TurnBasedTwoPlayersGame;
import hamza.maharmeh.gameServer.game.meta.player.Player;
import hamza.maharmeh.util.ThreadPool;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

public class GameManager implements GameRepository{

    private final Map<String, Game> games = new ConcurrentHashMap<>();
    private final Map<GameType, Supplier<Game>> registry = new HashMap<>();
    public void registerGame(GameType type, Supplier<Game> game){
        registry.put(type,game);
    }

    public Game get(String id) {
        return Optional.ofNullable(games.get(id))
                .orElseThrow(NoSuchElementException::new);
    }

    public Game create(GameType type) {
        var game = getInstance(type);
        games.put(game.getId(), game);
        return game;
    }
    public void remove(String id) {
        games.remove(id);
    }

    public boolean hasGame(String id) {
        return games.containsKey(id);
    }
    private Game getInstance(GameType type){
        if(registry.containsKey(type)){
            return registry.get(type).get();
        }else {
            throw new IllegalArgumentException("Game type: " + type + ". Does not exist");
        }
    }
}
