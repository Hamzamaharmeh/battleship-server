package hamza.maharmeh.gameServer.game.commons;

import hamza.maharmeh.gameServer.game.api.RoomHooks;

import java.time.Duration;
import java.util.function.Consumer;

public class TurnTimer {

    private final RoomHooks roomHooks;
    private int id;
    private int duration;
    private Runnable onFail;
    private Consumer<Exception> exceptionHandler;
    private boolean started = false;
    public TurnTimer(RoomHooks roomHooks) {
        this.roomHooks = roomHooks;
    }

    /**
     *
     * @param onFail what happens when the timer runs out
     * @param duration the duration of the turn in seconds
     */
    public void start(Runnable onFail,int duration) {
        this.start(onFail, (e) -> {}, duration);
    }

    /**
     *
     * @param onFail what happens when the timer runs out
     * @param duration the duration of the turn in seconds
     * @param exceptionHandler the handler in case an exception is thrown in the onFail
     */
    public void start(Runnable onFail, Consumer<Exception> exceptionHandler, int duration) {
        if(duration < 0) throw new IllegalArgumentException("Duration is negative");
        if(started) throw new IllegalStateException("Timer is started already");

        this.duration = duration;
        this.exceptionHandler = exceptionHandler;
        this.onFail = () -> {
            if(!started) return;
            started = false;
            onFail.run();
        };
        started = true;
        id = roomHooks.runAfter(this.onFail,exceptionHandler,Duration.ofSeconds(duration));
    }

    /**
     * Stops the timer. Does nothing if the timer is not running.
     *
     * <p><b>Known limitation:</b> if the timer is due on the current tick and {@code stop()}
     * is followed by {@link #start} on that same tick, the previous turn's {@code onFail}
     * still runs, and the new timer does nothing when it fires.
     */
    public void stop() {
        if(!started) return;
        started = false;
        roomHooks.cancel(id);
    }

    /**
     *
     * @return true if the turn was skipped in time
     */
    public boolean skipTurn() {
        if(!started) throw new IllegalStateException("Tried to cancel a turn while it has not started yet");
        boolean res = roomHooks.cancel(id);
        if(!res) return false;
        id = roomHooks.runAfter(onFail,exceptionHandler,Duration.ofSeconds(duration));
        return true;
    }

}
