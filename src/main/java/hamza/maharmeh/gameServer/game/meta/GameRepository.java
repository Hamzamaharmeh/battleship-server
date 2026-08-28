package hamza.maharmeh.gameServer.game.meta;

import hamza.maharmeh.gameServer.game.Game;

public interface GameRepository {
     boolean hasGame(String id);
     Game get(String id);
}
