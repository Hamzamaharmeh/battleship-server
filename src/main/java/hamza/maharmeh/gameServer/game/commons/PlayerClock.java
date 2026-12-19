package hamza.maharmeh.gameServer.game.commons;

import hamza.maharmeh.gameServer.game.api.RoomHooks;
import hamza.maharmeh.gameServer.game.api.Seat;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * A chess-like clock capability
 */
public class PlayerClock {

    private final Map<Seat,Long> timeRemaining = new HashMap<>();
    private final Map<Seat,Long> startTick = new HashMap<>();
    private final Map<Seat,Integer> timeoutTasks = new HashMap<>();
    private final RoomHooks roomHooks;
    private final Consumer<Seat> onTimeout;
    private final Consumer<Exception> exceptionHandler;

    public PlayerClock(RoomHooks roomHooks, List<Seat> seats, long unifiedTime, Consumer<Seat> onTimeout, Consumer<Exception> exceptionHandler) {
        this(roomHooks, onTimeout, exceptionHandler);
        seats.forEach((s) -> timeRemaining.put(s,unifiedTime));
    }

    public PlayerClock(RoomHooks roomHooks, Map<Seat,Long> times, Consumer<Seat> onTimeout, Consumer<Exception> exceptionHandler) {
        this(roomHooks, onTimeout, exceptionHandler);
        timeRemaining.putAll(times);
    }

    private PlayerClock(RoomHooks roomHooks, Consumer<Seat> onTimeout, Consumer<Exception> exceptionHandler) {
        this.roomHooks = roomHooks;
        this.onTimeout = onTimeout;
        this.exceptionHandler = exceptionHandler;
    }

    public void startTimer(Seat seat) {
        var current = System.nanoTime();
        stopTimer(seat);
        startTick.put(seat,current);
        int id = roomHooks.runAfter(() -> timeout(seat), exceptionHandler, Duration.ofMillis(timeRemaining.get(seat)));
        timeoutTasks.put(seat, id);
    }

    /**
     * <p><b>Known limitation:</b> if the seat's timeout is due on the current tick,
     * {@code onTimeout} still runs after this call.
     */
    public void stopTimer(Seat seat) {
        var current = System.nanoTime();
        var task = timeoutTasks.remove(seat);
        if(task != null) roomHooks.cancel(task);
        var timeTaken = TimeUnit.NANOSECONDS.toMillis(current - startTick.getOrDefault(seat,current));
        timeRemaining.put(seat, timeRemaining.get(seat) - timeTaken);
        startTick.remove(seat);
    }

    public long timeRemaining(Seat seat) {
        var current = System.nanoTime();
        var timeTaken = TimeUnit.NANOSECONDS.toMillis(current - startTick.getOrDefault(seat,current));
        return timeRemaining.get(seat) - timeTaken;
    }

    private void timeout(Seat seat) {
        timeoutTasks.remove(seat);
        startTick.remove(seat);
        timeRemaining.put(seat, 0L);
        onTimeout.accept(seat);
    }

}
