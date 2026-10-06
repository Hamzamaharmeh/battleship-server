package hamza.maharmeh.gameServer.game.battleship.moves;

import hamza.maharmeh.gameServer.game.battleship.ships.ShipPlacement;

import java.util.List;

public record BoardSetup(List<ShipPlacement> ships) implements BattleshipMove {

    public BoardSetup {
        ships = List.copyOf(ships);
    }
}
