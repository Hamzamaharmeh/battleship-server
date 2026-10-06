package hamza.maharmeh.gameServer.game.battleship.ships;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public record Board(Fleet fleet, Set<Cell> shots) {

    public Board {
        Objects.requireNonNull(fleet, "fleet");
        shots = Set.copyOf(shots);
    }

    public static Board of(Fleet fleet) {
        return new Board(fleet, new HashSet<>());
    }

    public boolean isShotAt(Cell cell) {
        return shots.contains(cell);
    }

    public boolean isHit(Cell cell) {
        return isShotAt(cell) && fleet.shipAt(cell).isPresent();
    }

    public boolean isSunk(ShipPlacement ship) {
        if (!fleet().ships().contains(ship))
            return false;
        for (Cell cell : ship.cells()) {
            if (!shots.contains(cell))
                return false;
        }
        return true;
    }

    public boolean allSunk() {

        for (ShipPlacement ship : fleet().ships()) {
            if (!isSunk(ship))
                return false;
        }
        return true;
    }

    public Board withShot(Cell c) {
        Set<Cell> newSet = new HashSet<>(shots);
        newSet.add(c);
        return new Board(fleet(), newSet);
    }
}
