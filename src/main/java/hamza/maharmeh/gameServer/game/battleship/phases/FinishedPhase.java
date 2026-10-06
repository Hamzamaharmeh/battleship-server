package hamza.maharmeh.gameServer.game.battleship.phases;

import java.util.*;

import hamza.maharmeh.gameServer.game.Outcome;
import hamza.maharmeh.gameServer.game.Seat;

import static hamza.maharmeh.gameServer.game.Outcome.Result.DRAW;
import static hamza.maharmeh.gameServer.game.Outcome.Result.LOSS;
import static hamza.maharmeh.gameServer.game.Outcome.Result.WIN;

public record FinishedPhase(Map<Seat,Outcome> outcome, Set<Seat> rematchVotes) implements BattleshipPhase {

    public FinishedPhase {
        outcome = Map.copyOf(outcome);
        rematchVotes = Set.copyOf(rematchVotes);
    }

    public static FinishedPhase won(Seat winner) {
        return new FinishedPhase(Map.of(
                winner, new Outcome(WIN, 1),
                new Seat(1 - winner.index()), new Outcome(LOSS, 2)), Set.of());
    }

    public static FinishedPhase draw() {
        return new FinishedPhase(Map.of(
                new Seat(0), new Outcome(DRAW, 1),
                new Seat(1), new Outcome(DRAW, 1)), Set.of());
    }

    public FinishedPhase withVote(Seat seat) {
        if (rematchVotes().contains(seat))
            return this;
        Set<Seat> newSet = new HashSet<>(rematchVotes());
        newSet.add(seat);
        return new FinishedPhase(outcome, newSet);
    }

    public boolean rematchAgreed() {
        return rematchVotes().size() == 2;
    }
}
