package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.exceptions.IllegalActionException;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class GameFactory {
    private final Map<GameType, Supplier<TurnBasedTwoPlayersGame>> registry = new HashMap<>();
    
    public void registerGame(GameType type, Supplier<TurnBasedTwoPlayersGame> game){
        registry.put(type,game);
    }

    public TurnBasedTwoPlayersGame getGame(GameType type){
        if(registry.containsKey(type)){
            return registry.get(type).get();
        }else {
            throw new IllegalActionException("Game " + type + " does not exist");
        }
    }
}
