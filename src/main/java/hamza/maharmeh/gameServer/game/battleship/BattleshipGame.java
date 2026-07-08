package hamza.maharmeh.gameServer.game.battleship;

import hamza.maharmeh.dto.messages.PlayMessage;
import hamza.maharmeh.gameServer.game.GameData;
import hamza.maharmeh.gameServer.game.Player;
import hamza.maharmeh.gameServer.game.TurnBasedTwoPlayersGame;


public class BattleshipGame extends TurnBasedTwoPlayersGame {

    public BattleshipGame() {
    }

    @Override
    protected void initialSetup(Player player1, Player player2) {

    }
    @Override
    protected GameData createGameData(Player player) {
        return null;
    }
    @Override
    protected boolean isWinning(Player player,PlayMessage playMessage) {
        return false;
    }
    @Override
    protected boolean isMoveLegal(Player player, PlayMessage playMessage) {
        return false;
    }
    @Override
    protected void changeGameState(Player player, PlayMessage playMessage) {

    }
}
