package hamza.maharmeh.gameServer.game;

import java.util.Map;
import java.util.Optional;

public interface GameRules<P extends GamePhase, M extends GameMove> {

    P initialPhase(int seatCount);

    MoveResult<P> apply(P phase, Seat actor, M move);

    Optional<Map<Seat,Outcome>> outcome(P phase);

    P leave(P phase, Seat leaver);
}
