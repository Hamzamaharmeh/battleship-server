package hamza.maharmeh.gameServer.game;

import java.util.List;

public sealed interface MoveResult<P extends GamePhase> {

    record Accepted<P extends GamePhase>(P next, List<GameEvent> events) implements MoveResult<P> {
        public Accepted {
            events = List.copyOf(events);
        }
    }

    record Rejected<P extends GamePhase>(String reason) implements MoveResult<P> {
    }

    static <P extends GamePhase> MoveResult<P> accept(P next) {
        return new Accepted<>(next, List.of());
    }

    static <P extends GamePhase> MoveResult<P> accept(P next, List<GameEvent> events) {
        return new Accepted<>(next, events);
    }

    static <P extends GamePhase> MoveResult<P> reject(String reason) {
        return new Rejected<>(reason);
    }
}
