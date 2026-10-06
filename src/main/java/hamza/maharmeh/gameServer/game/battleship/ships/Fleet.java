package hamza.maharmeh.gameServer.game.battleship.ships;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public record Fleet(List<ShipPlacement> ships) {

    public Fleet {
        Optional<String> reason = validate(ships);
        if (reason.isPresent()) {
            throw new IllegalArgumentException(reason.get());
        }
        ships = List.copyOf(ships);
    }

    public static Optional<String> validate(List<ShipPlacement> ships) {
        if (ships == null) {
            return Optional.of("No ships placed");
        }
        if (ships.size() != ShipType.values().length) {
            return Optional.of("All " + ShipType.values().length + " ships must be placed");
        }
        Set<ShipType> seenTypes = EnumSet.noneOf(ShipType.class);
        Set<Cell> occupied = new HashSet<>();

        for (ShipPlacement ship : ships) {
            if (ship == null || ship.type() == null) {
                return Optional.of("Invalid ship");
            }
            if (seenTypes.contains(ship.type())) {
                return Optional.of("Ship " + ship.type() + " is placed more than once");
            }
            seenTypes.add(ship.type());

            List<Cell> cells;
            try {
                cells = ship.cells();
            } catch (IllegalArgumentException e) {
                return Optional.of("Ship " + ship.type() + " goes off the board");
            }

            for (Cell cell : cells) {
                if (occupied.contains(cell)) {
                    return Optional.of("Ship overlap at cell " + cell);
                }
                occupied.add(cell);
            }
        }
        return Optional.empty();
    }

    public Optional<ShipPlacement> shipAt(Cell cell) {
        for (ShipPlacement ship : ships) {
            if (ship.cells().contains(cell))
                return Optional.of(ship);
        }
        return Optional.empty();
    }
}
