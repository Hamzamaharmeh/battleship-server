package hamza.maharmeh.gameServer.game;

import lombok.Getter;

import java.util.Optional;
import java.util.Map;


public abstract class Game<P extends GamePhase, M extends GameMove> {
    private final GameRules<P,M> gameRules;

    private P currentPhase;
    @Getter
    private boolean started = false;
    public Game(GameRules<P,M> gameRules) {
        this.gameRules = gameRules;
    }

    public MoveResult<P> processMove(Seat actor, M move) {
        if(!started)
            throw new IllegalStateException("Game has not started");
        MoveResult<P> result = gameRules.apply(currentPhase, actor, move);
        if (result instanceof MoveResult.Accepted<P>(P next, var _)) {
            this.currentPhase = next;
        }
        return result;
    }
    public void start(int seatCount) {
        started = true;
        this.currentPhase = gameRules.initialPhase(seatCount);
    }
    public void leave(Seat leaver) {
        this.currentPhase = gameRules.leave(currentPhase,leaver);
    }

    public P getCurrentPhase() {
        return currentPhase;
    }

    public Optional<Map<Seat,Outcome>> getOutcome() {
        return gameRules.outcome(currentPhase);
    }
    public abstract Optional<Integer> disconnectTime();

    public abstract int tickIntervalInMillis();
    // I don't think this is used
    public abstract boolean kickOnDisconnect();
    public abstract int maxPlayerCount();
    public abstract int minPlayerCount();
}
