package hamza.maharmeh.gameServer.game.session;

import hamza.maharmeh.gameServer.game.room.GameRoom;

import java.util.Optional;

public interface GameRepository {
     Optional<GameRoom> find(long id);
     Optional<GameRoom> findRoom(String playerId);
     void assignPlayer(String playerId, long roomId);
     void unassignPlayer(String playerId, long roomId);
}
