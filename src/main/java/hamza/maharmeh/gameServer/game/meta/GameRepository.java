package hamza.maharmeh.gameServer.game.meta;

import hamza.maharmeh.gameServer.game.Game;
import hamza.maharmeh.gameServer.game.GameRoom;

import java.util.Optional;

public interface GameRepository {
     boolean hasGame(String id);
     Optional<GameRoom<?,?>> find(String id);
     Optional<GameRoom<?,?>> findRoom(String playerId);
     void assignPlayer(String playerId, String roomId);
}
