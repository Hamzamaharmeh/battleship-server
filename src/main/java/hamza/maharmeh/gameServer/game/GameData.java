package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.gameServer.game.battleship.BattleshipGameData;

public interface GameData {
    Player opponent();
    TurnBasedTwoPlayersGame currentGame();
}
