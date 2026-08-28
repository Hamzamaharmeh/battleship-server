package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.gameServer.game.meta.player.Player;

public interface GameData {
    Player opponent();
    TurnBasedTwoPlayersGame currentGame();
}
