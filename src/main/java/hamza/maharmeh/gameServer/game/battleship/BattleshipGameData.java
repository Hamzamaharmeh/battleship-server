package hamza.maharmeh.gameServer.game.battleship;

import hamza.maharmeh.gameServer.game.GameData;
import hamza.maharmeh.gameServer.game.Player;

public record BattleshipGameData(Player opponent,BattleshipGame currentGame) implements GameData {

}
