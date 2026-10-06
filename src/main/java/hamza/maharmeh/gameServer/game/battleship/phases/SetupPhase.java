package hamza.maharmeh.gameServer.game.battleship.phases;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import hamza.maharmeh.gameServer.game.Seat;
import hamza.maharmeh.gameServer.game.battleship.ships.Fleet;

public record SetupPhase(Map<Seat, Fleet> fleets, Seat firstTurn) implements BattleshipPhase {

    public SetupPhase {
        fleets = Map.copyOf(fleets);
        Objects.requireNonNull(firstTurn, "firstTurn");

        for (Seat seat : fleets.keySet()) {
            if (seat.index() > 1) {
                throw new IllegalArgumentException("Not a Battleship seat: " + seat);
            }
        }
        if (firstTurn.index() > 1) {
            throw new IllegalArgumentException("First turn is not a Battleship seat: " + firstTurn);
        }
    }

    public static SetupPhase start(Seat firstTurn) {
        return new SetupPhase(new HashMap<>(), firstTurn);
    }

    public boolean hasPlaced(Seat seat) {
        return fleets.containsKey(seat);
    }

    public SetupPhase withFleet(Seat seat, Fleet fleet) {
        Map<Seat, Fleet> newMap = new HashMap<>(fleets);
        newMap.put(seat, fleet);
        return new SetupPhase(newMap, firstTurn);
    }

    public boolean isComplete() {
        return fleets().values().size() == 2;
    }
}
