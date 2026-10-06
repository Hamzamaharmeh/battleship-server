package hamza.maharmeh.gameServer.game.battleship;

import hamza.maharmeh.gameServer.game.Game;
import hamza.maharmeh.gameServer.game.battleship.moves.BattleshipMove;
import hamza.maharmeh.gameServer.game.battleship.phases.BattleshipPhase;

import java.util.Optional;

public class BattleshipGame extends Game<BattleshipPhase, BattleshipMove> {

    public BattleshipGame() {
        super(new BattleshipRules());
    }
    public Optional<Integer> disconnectTime() {
        return Optional.of(20);
    }
    public int tickIntervalInSeconds() {
        return 1;
    }
    // I don't think this is used
    public boolean kickOnDisconnect() {
        return false;
    }

    public int maxPlayerCount() {
        return 2;
    }
    public int minPlayerCount() {
        return 2;
    }
}
