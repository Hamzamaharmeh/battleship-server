package hamza.maharmeh.gameServer.game.meta;

import hamza.maharmeh.gameServer.game.GameRoom;

import java.util.Optional;

public interface GameRepository {
     Optional<GameRoom> find(String id);
     Optional<GameRoom> findRoom(String playerId);
     void assignPlayer(String playerId, String roomId);
     void unassignPlayer(String playerId, String roomId);
}
