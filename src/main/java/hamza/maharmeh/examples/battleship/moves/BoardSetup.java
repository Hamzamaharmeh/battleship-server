package hamza.maharmeh.examples.battleship.moves;

import hamza.maharmeh.examples.battleship.ships.ShipPlacement;

import java.util.List;

public record BoardSetup(List<ShipPlacement> ships) implements BattleshipMove {

    public BoardSetup {
        ships = List.copyOf(ships);
    }
}
