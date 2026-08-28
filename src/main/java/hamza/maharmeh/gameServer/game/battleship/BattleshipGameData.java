package hamza.maharmeh.gameServer.game.battleship;

import hamza.maharmeh.gameServer.game.GameData;
import hamza.maharmeh.gameServer.game.meta.player.Player;
import hamza.maharmeh.gameServer.game.battleship.ships.BattleshipBoard;

public record BattleshipGameData(Player opponent,
                                 BattleshipGame currentGame,
                                 BattleshipBoard board) implements GameData {

}
