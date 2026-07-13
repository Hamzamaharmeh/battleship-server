package hamza.maharmeh.gameServer.game.battleship;

import hamza.maharmeh.gameServer.game.GameData;
import hamza.maharmeh.gameServer.game.Player;
import hamza.maharmeh.gameServer.game.battleship.ships.BattleshipBoard;

public record BattleshipGameData(BattleshipPlayer opponent,
                                 BattleshipGame currentGame,
                                 BattleshipBoard board) implements GameData<BattleshipGameData,BattleshipPlayer> {

}
